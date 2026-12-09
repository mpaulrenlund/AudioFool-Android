package com.mpaulrenlund.audiofool.core.equalizer

import kotlin.math.pow

/**
 * A preset worked out for one sample rate: the preamp as a plain gain and the filters it runs.
 * Immutable, so it can be built off the output thread and handed over whole. Bands that change
 * nothing (0 dB) are left out, as are bands the rate can't carry, so a flat preset designs to
 * [isIdentity].
 *
 * Ported from the desktop's AudioFool.Core/Equalizer/EqDesign.cs (session 79).
 */
class EqDesign private constructor(
    val name: String,
    val sampleRate: Int,
    val preampDb: Double,
    internal val filters: Array<Biquad>,
    /** Bands that change something but can't run at this rate (at or above half of it). */
    val skippedBands: Int,
    /**
     * The preset band each filter is, by its place in the preset (the phone's own): [EqProcessor]
     * keeps each band's memory with the band, so a slider dragged through 0 dB (its filter left
     * out for a moment) doesn't hand one band's memory to the next.
     */
    internal val bandOf: IntArray,
) {
    /** The preamp as a factor on each sample. */
    val preampGain: Double = 10.0.pow(preampDb / 20)

    /** b0, b1, b2, a1, a2 for each filter in turn: what [EqProcessor] reads, in one flat array (the phone's own). */
    internal val coefficients: DoubleArray = DoubleArray(filters.size * 5).also { c ->
        filters.forEachIndexed { i, f ->
            c[i * 5] = f.b0
            c[i * 5 + 1] = f.b1
            c[i * 5 + 2] = f.b2
            c[i * 5 + 3] = f.a1
            c[i * 5 + 4] = f.a2
        }
    }

    val filterCount: Int get() = filters.size

    /** Nothing to do: processing would hand every sample back unchanged. */
    val isIdentity: Boolean get() = filters.isEmpty() && preampDb == 0.0

    /** The whole preset's effect on a sine at [frequencyHz], preamp included, in dB. */
    fun gainDbAt(frequencyHz: Double): Double {
        var total = preampDb
        for (filter in filters) total += filter.gainDbAt(frequencyHz, sampleRate.toDouble())
        return total
    }

    companion object {
        /** The most filters one preset may run; [EqProcessor] sets its state aside for this many. */
        const val MAX_BANDS = 64

        /**
         * [preset] at [sampleRate]. Throws for a preset that isn't [EqPreset.isSupported]: half
         * a preset is not the preset.
         */
        fun forPreset(preset: EqPreset, sampleRate: Int): EqDesign {
            require(preset.isSupported) { "Preset '${preset.name}' uses things AudioFool doesn't run." }
            require(sampleRate > 0) { "sampleRate" }

            require(preset.bands.size <= MAX_BANDS) { "Preset '${preset.name}' has more than $MAX_BANDS bands." }
            val filters = ArrayList<Biquad>(preset.bands.size)
            val bandOf = ArrayList<Int>(preset.bands.size)
            var skipped = 0
            preset.bands.forEachIndexed { index, band ->
                if (band.gainDb == 0.0) return@forEachIndexed // a 0 dB peak or shelf is exactly a pass-through
                val filter = Biquad.design(band, sampleRate.toDouble())
                if (filter != null) {
                    filters.add(filter)
                    bandOf.add(index)
                } else {
                    skipped++
                }
            }

            val preamp = if (preset.preampDb.isFinite()) preset.preampDb else 0.0
            return EqDesign(preset.name, sampleRate, preamp, filters.toTypedArray(), skipped, bandOf.toIntArray())
        }
    }
}

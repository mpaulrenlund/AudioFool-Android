package com.mpaulrenlund.audiofool.core.equalizer

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow

/** One band as the graph lists it: its frequency and gain as text. */
data class EqGraphBand(val frequencyHz: Double, val gainDb: Double, val frequency: String, val gain: String)

/** A point on the graph: across, 0 to 1 on [EqGraph]'s log axis; up, in dB. */
data class EqGraphPoint(val x: Double, val db: Double)

/**
 * What an EQ graph draws for a preset: its real response, as Equalizer APO would run it, from
 * 10 Hz to 20 kHz on a log scale like Peace's, a dot on it at each band, a dB scale that grows to
 * fit, and each band's frequency and gain as text.
 *
 * The curve leaves the preamp out (the user's call on the desktop): it shows the shape the bands
 * make, and the preamp is shown as its own number. It is worked out at [CURVE_SAMPLE_RATE]; the
 * rate the device runs at bends only the top octave, and by a fraction of a dB.
 *
 * Ported from the desktop's AudioFool.Core/Equalizer/EqGraph.cs (session 80), where it draws the
 * album header's EQ panel; here it draws the Equalizer screen's curve.
 */
class EqGraph private constructor(
    val preset: EqPreset,
    /** The bands' response, preamp left out, left to right. */
    val curve: List<EqGraphPoint>,
    /** A dot on [curve] at each band's frequency, in [bands]' order. */
    val dots: List<EqGraphPoint>,
    /** The bands, lowest frequency first. */
    val bands: List<EqGraphBand>,
    /** The scale's top, and its bottom below 0: the smallest step of [SCALE_STEP_DB] the curve and the gains fit in. */
    val rangeDb: Double,
) {
    val name: String get() = preset.name

    /** "Preamp −9.8 dB"; "Preamp 0 dB" for none. */
    val preamp: String get() = "Preamp ${formatDb(preset.preampDb, signed = false)} dB"

    /** "+6", the label at the scale's top. */
    val topLabel: String get() = "+" + rangeDb.toLong()

    /** "−6", the label at the scale's bottom. */
    val bottomLabel: String get() = "−" + rangeDb.toLong()

    /** The highest point of the curve, in dB, preamp left out. */
    val peakDb: Double get() = curve.maxOf { it.db }

    /**
     * The graph's whole content for a screen reader: name, preamp and every band, frequencies in
     * whole hertz ("1000 Hz", not the label's "1k").
     */
    val automationText: String
        get() = "Equalizer $name, $preamp, " + bands.joinToString(", ") { "${formatNumber(it.frequencyHz)} Hz ${it.gain} dB" }

    companion object {
        /** The axis' ends, Peace's own. */
        const val LOWEST_HZ = 10.0
        const val HIGHEST_HZ = 20000.0

        /** The rate the curve is worked out at. */
        const val CURVE_SAMPLE_RATE = 48000

        /** Points along the curve. */
        const val CURVE_POINTS = 241

        /** The scale grows in steps of this many dB (±6, ±12, …). */
        const val SCALE_STEP_DB = 6.0

        /** The graph for [preset], one AudioFool plays ([EqPreset.isSupported]). */
        fun forPreset(preset: EqPreset): EqGraph {
            val design = EqDesign.forPreset(preset, CURVE_SAMPLE_RATE)
            fun bandsDbAt(hz: Double) = design.gainDbAt(hz) - design.preampDb

            val curve = List(CURVE_POINTS) { i ->
                val x = i.toDouble() / (CURVE_POINTS - 1)
                EqGraphPoint(x, bandsDbAt(frequencyAt(x)))
            }

            val sorted = preset.bands.filter { it.frequencyHz.isFinite() && it.gainDb.isFinite() }.sortedBy { it.frequencyHz }
            val bands = sorted.map { EqGraphBand(it.frequencyHz, it.gainDb, formatFrequency(it.frequencyHz), formatDb(it.gainDb, signed = true)) }
            val dots = sorted.filter { it.frequencyHz in LOWEST_HZ..HIGHEST_HZ }.map { EqGraphPoint(position(it.frequencyHz), bandsDbAt(it.frequencyHz)) }

            val peak = (curve.map { abs(it.db) } + sorted.map { abs(it.gainDb) }).maxOrNull() ?: 0.0
            return EqGraph(preset, curve, dots, bands, rangeFor(peak))
        }

        /** Where [hz] sits across the axis, 0 at 10 Hz and 1 at 20 kHz. */
        fun position(hz: Double): Double = ln(hz / LOWEST_HZ) / ln(HIGHEST_HZ / LOWEST_HZ)

        /** The frequency at [x] across the axis; the inverse of [position]. */
        fun frequencyAt(x: Double): Double = LOWEST_HZ * (HIGHEST_HZ / LOWEST_HZ).pow(x)

        /** The smallest multiple of [SCALE_STEP_DB], at least one step, that holds [peakDb]. */
        fun rangeFor(peakDb: Double): Double {
            // A hair of slack, so a curve that peaks at exactly +6.0 dB, give or take the
            // filters' rounding, stays on the ±6 scale.
            val steps = ceil((abs(peakDb) - 1e-6) / SCALE_STEP_DB)
            return max(1.0, steps) * SCALE_STEP_DB
        }

        /** "10", "577", "1k", "2.5k", "16k": as Peace's sliders are labelled, thousands as k. */
        fun formatFrequency(hz: Double): String =
            if (hz >= 1000) formatNumber(hz / 1000) + "k" else formatNumber(hz)

        /**
         * One decimal, a true minus sign: "+3.1", "−1.6", and "0" for anything that rounds to
         * it. [signed] puts the plus on gains; a preamp has none.
         */
        fun formatDb(db: Double, signed: Boolean): String {
            val rounded = BigDecimal(db).setScale(1, RoundingMode.HALF_UP).toDouble()
            if (rounded == 0.0) return "0"
            val digits = BigDecimal(abs(rounded)).setScale(1, RoundingMode.HALF_UP).toPlainString()
            return if (rounded < 0) "−$digits" else (if (signed) "+" else "") + digits
        }

        /** "0.#": at most one decimal, none when it's whole (C#'s format, as the desktop writes it). */
        internal fun formatNumber(value: Double): String {
            val text = BigDecimal(value).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
            return if (text == "-0") "0" else text
        }
    }
}

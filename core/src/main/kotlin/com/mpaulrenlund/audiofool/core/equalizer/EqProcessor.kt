package com.mpaulrenlund.audiofool.core.equalizer

import kotlin.math.abs

/**
 * Runs an [EqDesign] over interleaved float blocks, in place, keeping each filter's memory from
 * one block to the next so a block boundary (or a gapless join, or a seek) is inaudible.
 *
 * Made for the output thread: [process] allocates nothing, takes no lock and logs nothing. The
 * state is set aside here, once, for [EqDesign.MAX_BANDS] filters.
 *
 * Ported from the desktop's AudioFool.Core/Equalizer/EqProcessor.cs (session 79).
 */
class EqProcessor(val channels: Int) {
    // Transposed direct form II: two doubles per band per channel, laid out [channel][band][z1, z2].
    // By the band's place in the preset, not the filter's (the phone's own; the desktop's is by
    // filter): a band left out at 0 dB keeps the others' memory where it belongs.
    private val state: DoubleArray
    private var last: EqDesign? = null
    private val running = BooleanArray(EqDesign.MAX_BANDS)

    init {
        require(channels > 0) { "channels" }
        state = DoubleArray(channels * EqDesign.MAX_BANDS * 2)
    }

    /** Takes on [other]'s memory and the design it last ran, so a new design carries on from where it was. */
    fun copyFrom(other: EqProcessor) {
        require(other.channels == channels)
        System.arraycopy(other.state, 0, state, 0, state.size)
        last = other.last
    }

    /**
     * Runs [design] over [count] samples of [samples] from [offset] (whole frames of [channels]
     * interleaved samples) and returns how many came out past full scale. An identity design,
     * or null, leaves every sample untouched.
     */
    fun process(design: EqDesign?, samples: FloatArray, offset: Int = 0, count: Int = samples.size - offset): Int {
        if (design == null || design.isIdentity) {
            if (last != null) {
                state.fill(0.0)
                last = null
            }
            return 0
        }

        if (design !== last) {
            // A different set of filters: a band that no longer runs forgets what it heard, so
            // it starts from silence if it comes back. The bands both run carry their memory
            // over, which keeps a change of preset (or a slider moved) from starting every
            // filter from silence.
            running.fill(false)
            for (band in design.bandOf) running[band] = true
            for (c in 0 until channels) {
                for (band in 0 until EqDesign.MAX_BANDS) {
                    if (!running[band]) {
                        val s = (c * EqDesign.MAX_BANDS + band) * 2
                        state[s] = 0.0
                        state[s + 1] = 0.0
                    }
                }
            }
            last = design
        }

        val k = design.coefficients
        val bandOf = design.bandOf
        val filterCount = design.filterCount
        val preamp = design.preampGain
        val frames = count / channels
        var clipped = 0

        for (f in 0 until frames) {
            for (c in 0 until channels) {
                val i = offset + f * channels + c
                var x = samples[i] * preamp
                val base = c * EqDesign.MAX_BANDS
                var q = 0
                for (b in 0 until filterCount) {
                    val s = (base + bandOf[b]) * 2
                    val y = k[q] * x + state[s]
                    state[s] = k[q + 1] * x - k[q + 3] * y + state[s + 1]
                    state[s + 1] = k[q + 2] * x - k[q + 4] * y
                    x = y
                    q += 5
                }
                if (x > 1 || x < -1) clipped++
                samples[i] = x.toFloat()
            }
        }

        flushDenormals(bandOf)
        return clipped
    }

    /**
     * Filter memory decays towards zero in silence, and numbers that small are slow to work
     * with. Anything below -600 dB is nothing anyone can hear.
     */
    private fun flushDenormals(bandOf: IntArray) {
        for (c in 0 until channels) {
            for (band in bandOf) {
                val s = (c * EqDesign.MAX_BANDS + band) * 2
                if (abs(state[s]) < 1e-30) state[s] = 0.0
                if (abs(state[s + 1]) < 1e-30) state[s + 1] = 0.0
            }
        }
    }

    /** Forgets every filter's memory, as for a stream that starts from nothing. */
    fun reset() {
        state.fill(0.0)
        last = null
    }
}

package com.mpaulrenlund.audiofool.core.cast

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Divides interleaved float audio's rate by [factor] (2, 4 or 8), for a song above a Cast
 * device's 96 kHz (Play On, 2026-12-04): 192 kHz to 96, 176.4 to 88.2, 352.8 to 88.2. Each
 * halving is a low-pass FIR (a Blackman-windowed sinc, [TAPS] taps, cut off at 0.225 of the
 * input rate, so 21.6 kHz from 96 kHz) followed by keeping every other frame. Everything
 * audible passes unchanged within a few hundredths of a dB; the stopband is about 74 dB down.
 *
 * Streams: the filter's history carries over from one call to the next.
 */
class Decimator(val factor: Int, private val channels: Int) {
    init {
        require(factor == 2 || factor == 4 || factor == 8) { "factor must be 2, 4 or 8" }
    }

    private val stages = List(Integer.numberOfTrailingZeros(factor)) { HalfStage(channels) }

    /** [frames] frames of [input] (interleaved), divided down: a new array of whole frames. */
    fun process(input: FloatArray, frames: Int): FloatArray {
        var data = input
        var count = frames
        for (stage in stages) {
            data = stage.process(data, count)
            count = data.size / channels
        }
        return data
    }

    private class HalfStage(private val channels: Int) {
        /** The last TAPS - 1 input frames of each channel, oldest first. */
        private val history = Array(channels) { FloatArray(TAPS - 1) }

        /** Whether the next input frame is one that is kept. */
        private var keepNext = true

        fun process(input: FloatArray, frames: Int): FloatArray {
            val kept = if (keepNext) (frames + 1) / 2 else frames / 2
            val out = FloatArray(kept * channels)
            val work = FloatArray(TAPS - 1 + frames)
            for (c in 0 until channels) {
                val h = history[c]
                System.arraycopy(h, 0, work, 0, TAPS - 1)
                for (i in 0 until frames) work[TAPS - 1 + i] = input[i * channels + c]
                var keep = keepNext
                var o = 0
                for (i in 0 until frames) {
                    if (keep) {
                        // work[i + TAPS - 1] is this frame; the filter looks back TAPS - 1 frames.
                        var sum = 0.0
                        for (k in 0 until TAPS) sum += COEFFS[k] * work[i + TAPS - 1 - k]
                        out[o * channels + c] = sum.toFloat()
                        o++
                    }
                    keep = !keep
                }
                System.arraycopy(work, frames, h, 0, TAPS - 1)
            }
            if (frames % 2 == 1) keepNext = !keepNext
            return out
        }
    }

    companion object {
        const val TAPS = 95

        /** The cut-off, as a fraction of the input rate. */
        const val CUTOFF = 0.225

        /** The low-pass filter, normalised to a gain of exactly 1 at 0 Hz. */
        val COEFFS: DoubleArray = run {
            val m = TAPS - 1
            val raw = DoubleArray(TAPS) { n ->
                val x = n - m / 2.0
                val sinc = if (x == 0.0) 2 * CUTOFF else sin(2 * PI * CUTOFF * x) / (PI * x)
                val window = 0.42 - 0.5 * cos(2 * PI * n / m) + 0.08 * cos(4 * PI * n / m)
                sinc * window
            }
            val sum = raw.sum()
            DoubleArray(TAPS) { raw[it] / sum }
        }
    }
}

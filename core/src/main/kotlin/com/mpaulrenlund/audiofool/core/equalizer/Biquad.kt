package com.mpaulrenlund.audiofool.core.equalizer

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt

/**
 * One second-order filter's coefficients, normalised so a0 is 1. Worked out the way Equalizer
 * APO does (its BiQuad.cpp and BiQuadFilter.cpp, which are Robert Bristow-Johnson's *Audio EQ
 * Cookbook*), so a preset sounds the same here as there. Doubles throughout: a 10 Hz band at
 * 192 kHz is badly behaved in float.
 *
 * Ported from the desktop's AudioFool.Core/Equalizer/Biquad.cs (session 79).
 */
data class Biquad(val b0: Double, val b1: Double, val b2: Double, val a1: Double, val a2: Double) {

    private val isFinite: Boolean get() = b0.isFinite() && b1.isFinite() && b2.isFinite() && a1.isFinite() && a2.isFinite()

    /** How much the filter raises (or lowers) a sine at [frequencyHz], in dB. */
    fun gainDbAt(frequencyHz: Double, sampleRate: Double): Double {
        // H(z) at z^-1 = e^(-jw): (b0 + b1 z^-1 + b2 z^-2) / (1 + a1 z^-1 + a2 z^-2).
        val w = 2 * PI * frequencyHz / sampleRate
        val c1 = cos(w)
        val s1 = -sin(w)
        val c2 = cos(2 * w)
        val s2 = -sin(2 * w)
        val numerator = hypot(b0 + b1 * c1 + b2 * c2, b1 * s1 + b2 * s2)
        val denominator = hypot(1 + a1 * c1 + a2 * c2, a1 * s1 + a2 * s2)
        return 20 * log10(numerator / denominator)
    }

    companion object {
        /**
         * The filter for [band] at [sampleRate], or null when it can't run there: its frequency
         * is at or above half the rate (the highest a stream at that rate can carry), or its
         * numbers don't make a filter.
         */
        fun design(band: EqBand, sampleRate: Double): Biquad? {
            val nyquist = sampleRate / 2
            if (!(band.frequencyHz > 0) || !(band.width > 0) || !band.gainDb.isFinite() || band.frequencyHz >= nyquist) return null

            val shelf = band.kind == EqFilterKind.LowShelf || band.kind == EqFilterKind.HighShelf
            val a = 10.0.pow(band.gainDb / 40)
            var frequency = band.frequencyHz

            if (shelf && band.cornerFrequency) {
                var s = band.width
                if (band.widthKind == EqWidth.Q) {
                    val q = band.width
                    s = 1.0 / ((1.0 / (q * q) - 2.0) / (a + 1.0 / a) + 1.0)
                }
                val centreFactor = 10.0.pow(abs(band.gainDb) / 80.0 / s)
                frequency = if (band.kind == EqFilterKind.LowShelf) frequency * centreFactor else frequency / centreFactor
                if (!(frequency > 0) || frequency >= nyquist) return null
            }

            val omega = 2 * PI * frequency / sampleRate
            val sn = sin(omega)
            val cs = cos(omega)

            val alpha = when {
                band.widthKind == EqWidth.Q -> sn / (2 * band.width)
                band.widthKind == EqWidth.Slope && shelf -> sn / 2 * sqrt((a + 1 / a) * (1 / band.width - 1) + 2)
                band.widthKind == EqWidth.Bandwidth && !shelf -> sn * sinh(ln(2.0) / 2 * band.width * omega / sn)
                else -> Double.NaN
            }
            if (!alpha.isFinite() || alpha <= 0) return null

            val beta = 2 * sqrt(a) * alpha
            val b0: Double
            val b1: Double
            val b2: Double
            val a0: Double
            val a1: Double
            val a2: Double
            when (band.kind) {
                EqFilterKind.Peak -> {
                    b0 = 1 + alpha * a
                    b1 = -2 * cs
                    b2 = 1 - alpha * a
                    a0 = 1 + alpha / a
                    a1 = -2 * cs
                    a2 = 1 - alpha / a
                }
                EqFilterKind.LowShelf -> {
                    b0 = a * ((a + 1) - (a - 1) * cs + beta)
                    b1 = 2 * a * ((a - 1) - (a + 1) * cs)
                    b2 = a * ((a + 1) - (a - 1) * cs - beta)
                    a0 = (a + 1) + (a - 1) * cs + beta
                    a1 = -2 * ((a - 1) + (a + 1) * cs)
                    a2 = (a + 1) + (a - 1) * cs - beta
                }
                EqFilterKind.HighShelf -> {
                    b0 = a * ((a + 1) + (a - 1) * cs + beta)
                    b1 = -2 * a * ((a - 1) + (a + 1) * cs)
                    b2 = a * ((a + 1) + (a - 1) * cs - beta)
                    a0 = (a + 1) - (a - 1) * cs + beta
                    a1 = 2 * ((a - 1) - (a + 1) * cs)
                    a2 = (a + 1) - (a - 1) * cs - beta
                }
            }

            val filter = Biquad(b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
            return if (filter.isFinite) filter else null
        }
    }
}

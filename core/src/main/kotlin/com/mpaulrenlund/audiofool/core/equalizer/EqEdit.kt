package com.mpaulrenlund.audiofool.core.equalizer

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.round

/**
 * The Equalizer screen's edits to the preset in use (2026-12-08, the user's request: "mimicking
 * a lot of the same features as Peace APO"; the phone's own, as the desktop edits its presets in
 * Peace itself). Each returns a new preset, so the output stage sees a change by identity.
 * Numbers are kept to Peace's steps: gains and the preamp to 0.1 dB, frequencies to 0.1 Hz, Q to
 * 0.01, within Peace's own limits.
 */
object EqEdit {
    /** Peace's gain and preamp limits, ±30 dB. */
    const val MAX_DB = 30.0

    /** What the sliders on the screen cover, ±15 dB: finer under a finger; a band's box goes on to ±30. */
    const val SLIDER_DB = 15.0

    const val MIN_HZ = 1.0
    const val MAX_HZ = 40_000.0
    const val MIN_Q = 0.1
    const val MAX_Q = 20.0

    /** Peace's 13 sliders, as the user's own presets have them. */
    val PEACE_FREQUENCIES = listOf(10.0, 21.0, 42.0, 83.0, 166.0, 333.0, 577.0, 1000.0, 2000.0, 4000.0, 8000.0, 16000.0, 20000.0)
    private val PEACE_QUALITIES = listOf(1.41, 1.41, 1.41, 1.41, 1.41, 1.41, 1.64, 1.41, 1.41, 1.41, 1.41, 1.41, 2.99)

    /** A preset that changes nothing, on Peace's 13 sliders: where a new one starts when none is left. */
    fun flat(name: String = "Flat"): EqPreset =
        EqPreset(name, 0.0, PEACE_FREQUENCIES.zip(PEACE_QUALITIES) { f, q -> EqBand.peak(f, 0.0, q) }, emptyList(), EqPresetFormat.Peace)

    fun gainStep(db: Double): Double = round(db.coerceIn(-MAX_DB, MAX_DB) * 10) / 10

    fun withPreamp(preset: EqPreset, db: Double): EqPreset = preset.copy(preampDb = gainStep(db))

    fun withGain(preset: EqPreset, band: Int, db: Double): EqPreset =
        preset.copy(bands = preset.bands.mapIndexed { i, b -> if (i == band) b.copy(gainDb = gainStep(db)) else b })

    fun withFrequency(preset: EqPreset, band: Int, hz: Double): EqPreset =
        preset.copy(bands = preset.bands.mapIndexed { i, b -> if (i == band) b.copy(frequencyHz = round(hz.coerceIn(MIN_HZ, MAX_HZ) * 10) / 10) else b })

    fun withQ(preset: EqPreset, band: Int, q: Double): EqPreset =
        preset.copy(bands = preset.bands.mapIndexed { i, b -> if (i == band) b.copy(width = round(q.coerceIn(MIN_Q, MAX_Q) * 100) / 100) else b })

    /** Peace's Flatten: every slider to 0 dB, and the preamp with them, since it was there for the boosts. */
    fun flattened(preset: EqPreset): EqPreset = preset.copy(preampDb = 0.0, bands = preset.bands.map { it.copy(gainDb = 0.0) })

    /**
     * Peace's Prevent Clipping as a button: the preamp that takes the curve's highest point to
     * 0 dB, rounded down to Peace's 0.1 dB step so it never falls short; 0 when nothing is
     * boosted. The curve is the bands' real response ([EqGraph]), so neighbouring boosts that
     * add up are allowed for.
     */
    fun clipSafePreamp(preset: EqPreset): Double {
        val peak = if (preset.isSupported) EqGraph.forPreset(preset).peakDb else preset.bands.maxOfOrNull { it.gainDb } ?: 0.0
        if (peak <= 0) return 0.0
        return -ceil(peak * 10 - 1e-9) / 10
    }

    fun preventClipping(preset: EqPreset): EqPreset = preset.copy(preampDb = clipSafePreamp(preset))

    /** Whether the preset in use can push a full-scale sound past full scale: its curve plus its preamp above 0 dB. */
    fun mayClip(preset: EqPreset): Boolean = preset.preampDb > clipSafePreamp(preset) + 1e-9

    /** One step on a band's or the preamp's − and + : 0.1 dB. */
    const val DB_STEP = 0.1

    /** One step on a frequency's − and +: a twelfth of an octave, as Peace's arrows move by a ratio. */
    fun frequencyStep(hz: Double, up: Boolean): Double {
        val factor = Math.pow(2.0, 1.0 / 12)
        val next = if (up) hz * factor else hz / factor
        // Whole hertz from 100 Hz up, so the numbers stay readable.
        return if (next >= 100) round(next) else round(next * 10) / 10
    }

    /** One step on a Q's − and +: 0.01 below 1, 0.05 up to 5, 0.1 above. */
    fun qStep(q: Double, up: Boolean): Double {
        val step = when {
            q < 1 || (q == 1.0 && !up) -> 0.01
            q < 5 || (q == 5.0 && !up) -> 0.05
            else -> 0.1
        }
        return round(max(MIN_Q, if (up) q + step else q - step) * 100) / 100
    }
}

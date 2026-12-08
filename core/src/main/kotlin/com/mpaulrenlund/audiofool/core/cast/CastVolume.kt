package com.mpaulrenlund.audiofool.core.cast

import kotlin.math.roundToInt

/**
 * The Cast device's own volume on the phone's volume keys while Play On plays (2026-12-08, the
 * user's request: "adjust the volume of the music using the volume buttons on my phone").
 *
 * Cast gives a device's volume as 0.0 to 1.0; the keys move it in [STEPS] steps of 5 %, the
 * step Google Home uses. A level the device reports between two steps (its own remote, Google
 * Home) shows as the nearest step.
 */
object CastVolume {
    const val STEPS = 20

    /** The step a device's level shows as on the phone's volume slider. */
    fun stepOf(level: Double): Int = (level.coerceIn(0.0, 1.0) * STEPS).roundToInt()

    /** The level a step sends to the device; a step past either end stays at the end. */
    fun levelOf(step: Int): Double = step.coerceIn(0, STEPS).toDouble() / STEPS
}

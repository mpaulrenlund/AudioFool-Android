package com.mpaulrenlund.audiofool.core.playback

/**
 * Whether the music carries on by itself once another app's sound is over (audio focus, spec
 * 6.1): a call, an assistant, and with Bit-Perfect on a notification too.
 *
 * A second interruption can come while the first still has the music paused (a notification,
 * then a call). Until 0.33.3 the player asked "is it playing?" again at the second, heard no,
 * and forgot to carry on: the music stayed paused for good. Now only the user's own play or
 * pause, or another app taking the sound to keep, ends the wait. New here; the desktop has
 * no audio focus.
 */
class Interruptions {
    private var carryOn = false

    /** Paused for another app's sound, and to carry on after it. */
    val waiting: Boolean get() = carryOn

    /** Another app took the sound for a while. One that comes while already paused for another changes nothing. */
    fun began(playing: Boolean) {
        if (playing) carryOn = true
    }

    /** The sound is the app's again: true when the music was playing before the first interruption. */
    fun over(): Boolean = carryOn.also { carryOn = false }

    /**
     * The music was played or paused some other way, or the sound went for good: nothing to carry
     * on. True when it was waiting to. A Play that Android refuses (a call ringing) is not one.
     */
    fun settled(): Boolean = over()
}

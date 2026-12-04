package com.mpaulrenlund.audiofool.playback

import com.mpaulrenlund.audiofool.core.model.Track

/**
 * A device that plays the queue in the phone's place (Play On, 2026-12-04, the user's request:
 * "mimic Spotify Connect"): a Google Cast speaker or TV ([com.mpaulrenlund.audiofool.cast.CastOutput]).
 * [Player] keeps the queue and the play order and tells it one song at a time; it says back
 * when a song ended, failed, or the device went away. Main thread only.
 */
interface RemoteOutput {
    /** The device's name, as the readout and the Play On list give it ("Living Room"). */
    val name: String

    var listener: Listener?

    /** Plays [track] from [positionMs], or holds it there paused. */
    fun load(track: Track, positionMs: Long, play: Boolean)
    fun play()
    fun pause()
    fun seek(ms: Long)

    /** Where in the song the device is (its own estimate between status updates). */
    fun positionMs(): Long

    /** What the debug panel's Opened log says the last song went as ("FLAC as it is", "ALAC → WAV 24-Bit · 44.1 kHz"). */
    val lastSent: String

    interface Listener {
        /** The song came to its end. */
        fun onRemoteEnded()

        /** The device couldn't play the song (couldn't fetch it, or doesn't read it). */
        fun onRemoteFailed(why: String)

        /** The device was paused or played from elsewhere (its own remote, Google Home). */
        fun onRemotePlaying(playing: Boolean)
    }
}

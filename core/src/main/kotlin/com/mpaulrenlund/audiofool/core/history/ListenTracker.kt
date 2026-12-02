package com.mpaulrenlund.audiofool.core.history

import com.mpaulrenlund.audiofool.core.library.Paths
import com.mpaulrenlund.audiofool.core.model.Track

/**
 * Turns playback into [Listen]s: how long each song was heard, from the audio position,
 * not the clock. Only small forward steps count, so a seek forward is not listening and
 * a pause or the phone sleeping adds nothing; a jump back to the first seconds ends the
 * listen and starts another, which is how a Repeat One loop and a Previous that restarts
 * the song are recognised, since the player raises no event for either.
 *
 * Every listen of at least [ListenRules.MINIMUM_RECORDED_MS] is handed back when it
 * ends, played or not: skipped songs' seconds still count as minutes listened.
 * [snapshot] gives the listen so far, so a listen in progress can be saved before it ends.
 *
 * Pure and clock-free: every time comes in as an argument, in milliseconds. Ported from
 * the desktop's `AudioFool.Core/History/ListenTracker.cs`.
 */
class ListenTracker(private val device: String) {
    private var track: Track? = null
    private var lengthMs = 0L
    private var heard = 0L
    private var lastPositionMs = 0L
    private var startedAtMs = 0L

    val current: Track? get() = track

    val heardMs: Long get() = heard

    /**
     * A song began from the start. Returns the listen it ended, if any.
     *
     * The same file starting again before it has become a play carries on the listen:
     * switching Bit-Perfect reopens the song through the ordinary track-change path, and
     * that should not split the listen in two.
     */
    fun start(track: Track, lengthMs: Long, nowMs: Long): Listen? {
        val current = this.track
        if (current != null && Paths.same(current.filePath, track.filePath) && !ListenRules.isPlay(heard, positive(this.lengthMs))) {
            this.track = track
            this.lengthMs = lengthMs
            lastPositionMs = 0
            return null
        }

        val ended = snapshot()
        this.track = track
        this.lengthMs = lengthMs
        lastPositionMs = 0
        heard = 0
        startedAtMs = nowMs
        return ended
    }

    /** Playback stopped. Returns the listen it ended, if any. */
    fun stop(): Listen? {
        val ended = snapshot()
        track = null
        heard = 0
        return ended
    }

    /** The playing file's tags were saved mid-song: the listen carries the new ones. */
    fun retag(track: Track): Boolean {
        val current = this.track ?: return false
        if (!Paths.same(current.filePath, track.filePath)) return false
        this.track = track
        return true
    }

    /**
     * The heard position, a few times a second while playing. Returns the listen that
     * ended when the song jumped back to its start.
     */
    fun advance(positionMs: Long, nowMs: Long): Listen? {
        if (track == null) return null

        val step = positionMs - lastPositionMs
        var ended: Listen? = null

        if (step < 0) {
            if (positionMs < RESTART_WINDOW_MS && lastPositionMs >= RESTART_WINDOW_MS) {
                ended = snapshot()
                heard = positionMs
                startedAtMs = nowMs - positionMs
            }
        } else if (step <= MAX_STEP_MS) {
            heard += step
        }

        lastPositionMs = positionMs
        return ended
    }

    /** The listen so far, or null when too little has been heard to record. */
    fun snapshot(): Listen? {
        val track = this.track ?: return null
        if (heard < ListenRules.MINIMUM_RECORDED_MS) return null
        return Listen.from(track, device, startedAtMs, lengthMs, heard)
    }

    private fun positive(ms: Long) = if (ms > 0) ms else 0

    companion object {
        /**
         * The largest position step counted as listening. Ticks come every 250 ms; this
         * leaves room for a busy main thread while still treating a short skip forward
         * as a seek.
         */
        const val MAX_STEP_MS = 3_000L

        /** A jump back to before this point starts a new listen. */
        const val RESTART_WINDOW_MS = 3_000L
    }
}

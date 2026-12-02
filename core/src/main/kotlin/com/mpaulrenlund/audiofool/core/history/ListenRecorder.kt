package com.mpaulrenlund.audiofool.core.history

import com.mpaulrenlund.audiofool.core.library.Paths
import com.mpaulrenlund.audiofool.core.model.Track
import java.io.IOException

/**
 * Records playback into the [ListenLog]: feeds [ListenTracker], adds each listen when it
 * ends, and saves a listen in progress after every [CHECKPOINT_MS] heard, so Android
 * killing the app, or a crash, loses at most that much. Saves go to [background] and
 * never throw back into playback; a failed save is retried by the next one.
 *
 * Called from one thread (the main one). Ported from the desktop's
 * `AudioFool.Core/History/ListenRecorder.cs`.
 *
 * @param background runs a save off the calling thread (the app: the IO dispatcher).
 */
class ListenRecorder(
    private val log: ListenLog,
    device: String,
    private val clock: () -> Long = System::currentTimeMillis,
    private val background: (() -> Unit) -> Unit = { it() },
) {
    private val tracker = ListenTracker(device)
    private var checkpointedMs = 0L

    /** Called when a listen ended as a play: a moment to sync. */
    var onPlayRecorded: ((Listen) -> Unit)? = null

    fun trackStarted(track: Track, lengthMs: Long) = record(tracker.start(track, lengthMs, clock()))

    fun stopped() = record(tracker.stop())

    fun trackRetagged(track: Track) {
        tracker.retag(track)
    }

    /**
     * The heard position, with the track the player says is playing. A gapless
     * hand-over may tell of the track change a tick after the audio moved on; those
     * ticks are skipped rather than read as the old song jumping back.
     */
    fun advance(positionMs: Long, playing: Track? = null) {
        val current = tracker.current
        if (playing != null && current != null && !Paths.same(playing.filePath, current.filePath)) return

        record(tracker.advance(positionMs, clock()))

        if (tracker.heardMs - checkpointedMs >= CHECKPOINT_MS) {
            val sofar = tracker.snapshot() ?: return
            checkpointedMs = tracker.heardMs
            log.add(sofar)
            background(::trySave)
        }
    }

    /**
     * The app may be about to go (it went to the background): the listen so far is
     * added, and everything is saved through [background]. The desktop's `Flush`, which
     * waits for the save; Android gives no moment to wait in, so the 30 s checkpoints
     * are what keep a listen when the app is killed.
     */
    fun flush() {
        tracker.snapshot()?.let(log::add)
        background(::trySave)
    }

    private fun record(ended: Listen?) {
        if (tracker.heardMs < checkpointedMs) checkpointedMs = 0
        if (ended == null) return

        log.add(ended)
        background(::trySave)
        if (ended.isPlay) onPlayRecorded?.invoke(ended)
    }

    private fun trySave() {
        try {
            log.save()
        } catch (e: IOException) {
            // Kept as unsaved: the next save writes it.
        }
    }

    companion object {
        const val CHECKPOINT_MS = 30_000L
    }
}

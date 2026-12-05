package com.mpaulrenlund.audiofool.core.cast

/**
 * Play On riding out a dropped connection (2026-12-05, the user's report on 0.26.0: "after a
 * few minutes the song will either pause or skip to the next track").
 *
 * The phone's Wi-Fi naps with the screen off, and the Cast library then calls the session
 * *suspended* and reconnects on its own a moment later. In 0.26.0 that counted as the
 * device going away: the queue came back to the phone paused and the song server stopped,
 * so the device ran dry. Now the device is given [graceMs] to come back before Play On lets go,
 * and the song server keeps serving meanwhile, so the device plays on from what it fetches.
 */
class CastLink(private val graceMs: Long = GRACE_MS) {
    /** Whether the device is out of touch (suspended, not yet back). */
    var out = false
        private set
    private var outSince = 0L

    /** The connection dropped at [nowMs]; a second drop before it is back doesn't restart the wait. */
    fun lost(nowMs: Long) {
        if (out) return
        out = true
        outSince = nowMs
    }

    /** The device is back. */
    fun back() {
        out = false
    }

    /** True once the device has stayed out of touch for the grace period: Play On gives the queue back. */
    fun givenUp(nowMs: Long): Boolean = out && nowMs - outSince >= graceMs

    companion object {
        /** Long enough for a Wi-Fi nap and the Cast library's reconnect; short enough that a switched-off device lets go soon. */
        const val GRACE_MS = 60_000L
    }
}

/**
 * Whether a song the device stopped with an error goes again from where it got to, rather
 * than being passed over (2026-12-05). A song the device can't read fails at once; one that
 * fails after playing a while lost its stream (a Wi-Fi hiccup), so it is loaded again once
 * from where it was heard. A second error in the same song is passed over as before.
 */
object CastRetry {
    /** Heard at least this far into the song, an error is taken for a lost stream. */
    const val MIN_HEARD_MS = 5_000L

    fun afterError(heardMs: Long, alreadyRetried: Boolean): Boolean = !alreadyRetried && heardMs >= MIN_HEARD_MS
}

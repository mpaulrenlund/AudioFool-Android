package com.mpaulrenlund.audiofool.cast

import android.util.Log
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.MediaSeekOptions
import com.google.android.gms.cast.MediaStatus
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import com.mpaulrenlund.audiofool.core.cast.CastRetry
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.playback.RemoteOutput

/**
 * A Google Cast device playing in the phone's place (Play On, 2026-12-04): each song is
 * loaded into Google's Default Media Receiver by its address on the phone ([CastSongs]); the
 * device's status says when a song ends, fails, or is paused or played from elsewhere.
 *
 * It rides out a dropped connection (2026-12-05, core `cast/CastRecovery`): [reattach] picks
 * up the session's client again once the Cast library has reconnected, and catches up on what
 * the device did meanwhile. A song that stops with an error partway goes again once from
 * where it was heard ([CastRetry]). Main thread only, as the Cast library calls back.
 */
class CastOutput(private var session: CastSession, private val songs: CastSongs) : RemoteOutput {
    override val name: String = session.castDevice?.friendlyName?.takeIf { it.isNotBlank() } ?: "Cast device"
    override var listener: RemoteOutput.Listener? = null
    override var lastSent: String = ""
        private set

    private val client: RemoteMediaClient? get() = session.remoteMediaClient

    /** The client the status callback is on: the Cast library makes a new one when it reconnects. */
    private var attachedTo: RemoteMediaClient? = null

    /** The address of the song loaded last; status about any other is old news. */
    private var loadedUrl: String? = null

    /** The song loaded last, and whether it should be playing: what a lost song is loaded again as. */
    private var loadedTrack: Track? = null
    private var wantPlaying = false

    /** Where in the song the device was last known to be: where a lost song goes again from. */
    private var heardMs = 0L

    /** Whether this song's end (or failure) has been passed on: once per song. */
    private var reported = false

    /** Whether this song has been loaded again after an error partway: once per song ([CastRetry]). */
    private var retried = false

    /** The last state logged, so the log says each change once. */
    private var loggedState = ""

    private val callback = object : RemoteMediaClient.Callback() {
        override fun onStatusUpdated() = statusChanged()
    }

    init {
        attach()
    }

    /** The session has ended: no more news from it. */
    fun release() {
        attachedTo?.unregisterCallback(callback)
        attachedTo = null
        listener = null
    }

    /**
     * The Cast library has reconnected after a dropped connection: the status callback goes on
     * its (perhaps new) client, and the device's status is asked for, so a song that ended
     * meanwhile moves on, and one the device lost goes again from where it was heard.
     */
    fun reattach(session: CastSession) {
        this.session = session
        attach()
        val c = client ?: return
        c.requestStatus().setResultCallback { caughtUp() }
    }

    private fun attach() {
        val c = client
        if (c === attachedTo) return
        attachedTo?.unregisterCallback(callback)
        c?.registerCallback(callback)
        attachedTo = c
    }

    private fun caughtUp() {
        val track = loadedTrack ?: return
        if (client?.mediaStatus?.mediaInfo?.contentId == loadedUrl) {
            statusChanged()
            return
        }
        if (reported) return
        Log.i(TAG, "back in touch; the device no longer has ${track.displayTitle}: again from ${heardMs / 1000} s")
        send(track, heardMs, wantPlaying)
    }

    override fun load(track: Track, positionMs: Long, play: Boolean) {
        retried = false
        send(track, positionMs, play)
    }

    private fun send(track: Track, positionMs: Long, play: Boolean) {
        val c = client
        val offer = songs.offer(track)
        loadedTrack = track
        wantPlaying = play
        heardMs = positionMs.coerceAtLeast(0)
        if (c == null || offer == null) {
            lastSent = if (offer == null) "no Wi-Fi address to send from" else "no connection to the device"
            val why = lastSent
            loadedUrl = null
            val load = ++loads
            // After the player has finished starting the song, as a device's own answer would come; not if another was loaded since.
            android.os.Handler(android.os.Looper.getMainLooper()).post { if (load == loads) listener?.onRemoteFailed(why) }
            return
        }
        lastSent = songs.describe(offer)
        val meta = MediaMetadata(MediaMetadata.MEDIA_TYPE_MUSIC_TRACK).apply {
            putString(MediaMetadata.KEY_TITLE, track.displayTitle)
            if (track.artist.isNotBlank()) putString(MediaMetadata.KEY_ARTIST, track.artist)
            if (track.album.isNotBlank()) putString(MediaMetadata.KEY_ALBUM_TITLE, track.album)
            if (track.albumArtist.isNotBlank()) putString(MediaMetadata.KEY_ALBUM_ARTIST, track.albumArtist)
        }
        val info = MediaInfo.Builder(offer.url)
            .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
            .setContentType(offer.mime)
            .setMetadata(meta)
            .apply { if (track.durationMs > 0) setStreamDuration(track.durationMs) }
            .build()
        loads++
        loadedUrl = offer.url
        loadedAtMs = positionMs.coerceAtLeast(0)
        reported = false
        val request = MediaLoadRequestData.Builder()
            .setMediaInfo(info)
            .setAutoplay(play)
            .setCurrentTime(positionMs.coerceAtLeast(0))
            .build()
        c.load(request).setResultCallback { result ->
            if (!result.status.isSuccess && loadedUrl == offer.url && !reported) {
                reported = true
                listener?.onRemoteFailed("the device refused it (Cast status ${result.status.statusCode})")
            }
        }
    }

    override fun play() {
        wantPlaying = true
        client?.play()
    }

    override fun pause() {
        wantPlaying = false
        heardMs = positionMs()
        client?.pause()
    }

    override fun seek(ms: Long) {
        heardMs = ms.coerceAtLeast(0)
        client?.seek(MediaSeekOptions.Builder().setPosition(ms.coerceAtLeast(0)).build())
    }

    /** Until the device reports on the song just loaded, the place it was loaded at (not the last song's). */
    override fun positionMs(): Long {
        val c = client ?: return loadedAtMs
        if (c.mediaStatus?.mediaInfo?.contentId != loadedUrl) return loadedAtMs
        return c.approximateStreamPosition.also { if (it > 0) heardMs = it }
    }

    private var loadedAtMs = 0L

    /** Songs loaded so far: a failure found before reaching the device is passed on only if no other came after. */
    private var loads = 0

    private fun statusChanged() {
        val c = client ?: return
        val status = c.mediaStatus ?: return
        val url = status.mediaInfo?.contentId ?: return
        if (url != loadedUrl) return
        logState(status)
        when (status.playerState) {
            MediaStatus.PLAYER_STATE_PLAYING -> {
                c.approximateStreamPosition.takeIf { it > 0 }?.let { heardMs = it }
                listener?.onRemotePlaying(true)
            }
            MediaStatus.PLAYER_STATE_PAUSED -> {
                c.approximateStreamPosition.takeIf { it > 0 }?.let { heardMs = it }
                listener?.onRemotePlaying(false)
            }
            MediaStatus.PLAYER_STATE_IDLE -> when (status.idleReason) {
                MediaStatus.IDLE_REASON_FINISHED -> if (!reported) {
                    reported = true
                    listener?.onRemoteEnded()
                }
                MediaStatus.IDLE_REASON_ERROR -> if (!reported) {
                    val track = loadedTrack
                    if (track != null && CastRetry.afterError(heardMs, retried)) {
                        // Partway in, the stream was lost (a Wi-Fi hiccup), not a song the device can't read: again from there, once.
                        retried = true
                        Log.i(TAG, "the device stopped ${track.displayTitle} at ${heardMs / 1000} s with an error: again from there")
                        send(track, heardMs, wantPlaying)
                    } else {
                        reported = true
                        listener?.onRemoteFailed("the device couldn't play it")
                    }
                }
                // Interrupted (the next song loaded) or cancelled: nothing to pass on.
                else -> {}
            }
            else -> {}
        }
    }

    /** The device's state in the log at each change ("playing", "buffering", "idle (error)"), for a later look at what it did. */
    private fun logState(status: MediaStatus) {
        val state = when (status.playerState) {
            MediaStatus.PLAYER_STATE_PLAYING -> "playing"
            MediaStatus.PLAYER_STATE_PAUSED -> "paused"
            MediaStatus.PLAYER_STATE_BUFFERING -> "buffering"
            MediaStatus.PLAYER_STATE_LOADING -> "loading"
            MediaStatus.PLAYER_STATE_IDLE -> "idle (" + when (status.idleReason) {
                MediaStatus.IDLE_REASON_FINISHED -> "finished"
                MediaStatus.IDLE_REASON_ERROR -> "error"
                MediaStatus.IDLE_REASON_INTERRUPTED -> "interrupted"
                MediaStatus.IDLE_REASON_CANCELED -> "cancelled"
                else -> "no reason"
            } + ")"
            else -> "unknown"
        }
        if (state == loggedState) return
        loggedState = state
        Log.i(TAG, "$name: $state at ${heardMs / 1000} s")
    }

    private companion object {
        const val TAG = "AudioFoolCast"
    }
}

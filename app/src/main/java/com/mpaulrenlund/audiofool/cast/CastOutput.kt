package com.mpaulrenlund.audiofool.cast

import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.MediaSeekOptions
import com.google.android.gms.cast.MediaStatus
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.playback.RemoteOutput

/**
 * A Google Cast device playing in the phone's place (Play On, 2026-12-04): each song is
 * loaded into Google's Default Media Receiver by its address on the phone ([CastSongs]); the
 * device's status says when a song ends, fails, or is paused or played from elsewhere.
 * Main thread only, as the Cast library calls back.
 */
class CastOutput(private val session: CastSession, private val songs: CastSongs) : RemoteOutput {
    override val name: String = session.castDevice?.friendlyName?.takeIf { it.isNotBlank() } ?: "Cast device"
    override var listener: RemoteOutput.Listener? = null
    override var lastSent: String = ""
        private set

    private val client: RemoteMediaClient? get() = session.remoteMediaClient

    /** The address of the song loaded last; status about any other is old news. */
    private var loadedUrl: String? = null

    /** Whether this song's end (or failure) has been passed on: once per song. */
    private var reported = false

    private val callback = object : RemoteMediaClient.Callback() {
        override fun onStatusUpdated() = statusChanged()
    }

    init {
        client?.registerCallback(callback)
    }

    /** The session has ended: no more news from it. */
    fun release() {
        client?.unregisterCallback(callback)
        listener = null
    }

    override fun load(track: Track, positionMs: Long, play: Boolean) {
        val c = client
        val offer = songs.offer(track)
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
        client?.play()
    }

    override fun pause() {
        client?.pause()
    }

    override fun seek(ms: Long) {
        client?.seek(MediaSeekOptions.Builder().setPosition(ms.coerceAtLeast(0)).build())
    }

    /** Until the device reports on the song just loaded, the place it was loaded at (not the last song's). */
    override fun positionMs(): Long {
        val c = client ?: return loadedAtMs
        if (c.mediaStatus?.mediaInfo?.contentId != loadedUrl) return loadedAtMs
        return c.approximateStreamPosition
    }

    private var loadedAtMs = 0L

    /** Songs loaded so far: a failure found before reaching the device is passed on only if no other came after. */
    private var loads = 0

    private fun statusChanged() {
        val status = client?.mediaStatus ?: return
        val url = status.mediaInfo?.contentId ?: return
        if (url != loadedUrl) return
        when (status.playerState) {
            MediaStatus.PLAYER_STATE_PLAYING -> listener?.onRemotePlaying(true)
            MediaStatus.PLAYER_STATE_PAUSED -> listener?.onRemotePlaying(false)
            MediaStatus.PLAYER_STATE_IDLE -> when (status.idleReason) {
                MediaStatus.IDLE_REASON_FINISHED -> if (!reported) {
                    reported = true
                    listener?.onRemoteEnded()
                }
                MediaStatus.IDLE_REASON_ERROR -> if (!reported) {
                    reported = true
                    listener?.onRemoteFailed("the device couldn't play it")
                }
                // Interrupted (the next song loaded) or cancelled: nothing to pass on.
                else -> {}
            }
            else -> {}
        }
    }
}

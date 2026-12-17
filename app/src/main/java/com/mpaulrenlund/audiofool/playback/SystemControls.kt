package com.mpaulrenlund.audiofool.playback

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.media.VolumeProvider
import android.os.SystemClock
import android.view.KeyEvent
import com.mpaulrenlund.audiofool.MainActivity
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.core.playback.PauseLog
import com.mpaulrenlund.audiofool.library.CoverArt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The media session (spec 6.1): what the lock screen, the notification shade,
 * headset and Bluetooth buttons and watches talk to. Made once the player has a
 * queue (a restored one included, so a headset button resumes it), and kept up
 * to date from the [Player]; [PlaybackService] builds its notification on it.
 *
 * Android's own `MediaSession`, so no library comes in for it.
 */
class SystemControls(private val context: Context, private val player: Player, private val scope: CoroutineScope) {
    val session = MediaSession(context, "AudioFool").apply {
        setCallback(object : MediaSession.Callback() {
            // Keys, the lock screen and the notification: never started by a plug (0.2.3).
            override fun onPlay() = player.resumeFromSystem()
            override fun onPause() = player.pause(askedBy())
            override fun onSkipToNext() = player.next()
            override fun onSkipToPrevious() = player.previous()
            override fun onSeekTo(pos: Long) = player.seek(pos)
            override fun onStop() = player.pause(askedBy())

            // Seen on its way past, for Debug's Pauses (0.33.3): a DAC or headset can "press" Pause by itself.
            override fun onMediaButtonEvent(mediaButtonIntent: Intent): Boolean {
                mediaButtonIntent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)?.let { key ->
                    if (key.action == KeyEvent.ACTION_DOWN) {
                        lastKey = KeyEvent.keyCodeToString(key.keyCode).removePrefix("KEYCODE_")
                        lastKeyOn = key.device?.name
                        lastKeyAt = SystemClock.elapsedRealtime()
                    }
                }
                return super.onMediaButtonEvent(mediaButtonIntent)
            }
        })
        setSessionActivity(openAppIntent(context))
        isActive = true
    }

    // The last media key, its device's name if it has one, and when.
    private var lastKey: String? = null
    private var lastKeyOn: String? = null
    private var lastKeyAt = 0L

    /** Who asked for the pause now being carried out: only inside one of the session's callbacks. */
    private fun askedBy(): String {
        val by = runCatching { session.currentControllerInfo.packageName }.getOrNull()
        return PauseLog.outside(by, lastKey, lastKeyOn, SystemClock.elapsedRealtime() - lastKeyAt)
    }

    /** The volume keys while they move something other than Android's media volume, else null. */
    private var remoteVolume: VolumeProvider? = null
    private var remoteFor: KeyVolume? = null

    /**
     * Where Android's media volume doesn't reach the music, the volume keys move [target]'s own
     * volume instead, through the session: the USB DAC's while the app's own driver holds it
     * (0.4.0), the Cast device's while Play On plays (2026-12-08). Null: the keys are Android's
     * media volume again.
     */
    fun syncVolume(target: KeyVolume?) {
        if (target == null) {
            if (remoteVolume != null) {
                session.setPlaybackToLocal(OutputRoutes.MEDIA)
                remoteVolume = null
                remoteFor = null
            }
            return
        }
        val provider = remoteVolume?.takeIf { remoteFor === target && it.maxVolume == target.steps }
            ?: object : VolumeProvider(VOLUME_CONTROL_ABSOLUTE, target.steps, target.step) {
                override fun onSetVolumeTo(volume: Int) {
                    target.setStep(volume)
                    currentVolume = target.step
                }

                override fun onAdjustVolume(direction: Int) {
                    target.setStep(target.step + direction)
                    currentVolume = target.step
                }
            }.also {
                remoteVolume = it
                remoteFor = target
                session.setPlaybackToRemote(it)
            }
        provider.currentVolume = target.step
    }

    /** A volume the keys move in steps, in place of Android's media volume ([syncVolume]). */
    interface KeyVolume {
        val steps: Int
        val step: Int
        fun setStep(step: Int)
    }

    /** The cover for the lock screen and the notification, once read. */
    var art: Bitmap? = null
        private set
    private var artFor: Track? = null
    private var artJob: Job? = null

    /** Called when the cover arrives, so the notification can show it. */
    var onArt: () -> Unit = {}

    fun update() {
        val state = player.state
        // With the tags Edit Tags saved since it was queued (spec 5.4).
        val track = state.shownTrack ?: return
        val playing = state.isPlaying
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or
                        PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                        PlaybackState.ACTION_SEEK_TO or PlaybackState.ACTION_STOP,
                )
                .setState(if (playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED, player.positionMs(), if (playing) 1f else 0f, SystemClock.elapsedRealtime())
                .build(),
        )

        if (artFor !== track) loadArt(track)
        session.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, track.displayTitle)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, track.artist.ifBlank { track.groupingArtist })
                .putString(MediaMetadata.METADATA_KEY_ALBUM, track.album)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, track.durationMs)
                .putLong(MediaMetadata.METADATA_KEY_TRACK_NUMBER, (state.queueIndex + 1).toLong())
                .putLong(MediaMetadata.METADATA_KEY_NUM_TRACKS, state.queueSize.toLong())
                .apply { art?.let { putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, it) } }
                .build(),
        )
    }

    /** The full cover, decoded at a size the lock screen and notification use. */
    private fun loadArt(track: Track) {
        artFor = track
        art = null
        artJob?.cancel()
        artJob = scope.launch {
            val bitmap = withContext(Dispatchers.IO) { CoverArt.read(track)?.bytes?.let { decode(it, ART_PX) } }
            withContext(Dispatchers.Main) {
                if (artFor === track) {
                    art = bitmap
                    update()
                    onArt()
                }
            }
        }
    }

    companion object {
        private const val ART_PX = 512

        fun openAppIntent(context: Context): PendingIntent =
            PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra(MainActivity.EXTRA_NOW_PLAYING, true),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

        /** A cover decoded no smaller than [px] on its short side, in a power-of-two step. */
        fun decode(bytes: ByteArray, px: Int): Bitmap? {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0) return null
            val options = BitmapFactory.Options().apply {
                inSampleSize = Integer.highestOneBit(maxOf(1, minOf(bounds.outWidth, bounds.outHeight) / px))
            }
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        }
    }
}

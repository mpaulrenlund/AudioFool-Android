package com.mpaulrenlund.audiofool.core.history

import com.mpaulrenlund.audiofool.core.library.Paths
import com.mpaulrenlund.audiofool.core.model.Track
import kotlinx.serialization.Serializable

/**
 * One stretch of listening to one song, on one device: the record Listening History
 * is built from (the user's own replacement for Last.fm, 2026-12-02).
 *
 * Also the shape of the month files both apps write and sync, so the JSON names are
 * a format shared with the desktop: renaming one breaks the other app. The format is
 * written down in the desktop's `docs/listening-history.md`.
 *
 * Ported from the desktop's `AudioFool.Core/History/Listen.cs`.
 */
@Serializable
data class Listen(
    /** When the song started, in Unix milliseconds (UTC). With [device], what makes a listen unique. */
    val at: Long = 0,
    /** "desktop", "phone", "q2" (the Shanling Q2 player), or "lastfm" and "spotify" (the imported history). */
    val device: String = "",
    val title: String = "",
    /** The track artist, or the album artist when the track has none. */
    val artist: String = "",
    val album: String = "",
    val albumArtist: String = "",
    /** The song's length; 0 when unknown. */
    val lengthMs: Long = 0,
    /** The time actually heard: seeks and pauses add nothing. */
    val heardMs: Long = 0,
) {
    /** Counts as a play (a "scrobble"): [ListenRules]. */
    val isPlay: Boolean get() = ListenRules.isPlay(heardMs, lengthMs)

    val key: String get() = "$device\n$at"

    companion object {
        /**
         * The listen as a track describes it. A song with no title tag goes by its file
         * name, so its minutes still count.
         */
        fun from(track: Track, device: String, startedAtMs: Long, lengthMs: Long, heardMs: Long): Listen {
            val title = track.title.trim().ifEmpty { Paths.fileNameWithoutExtension(track.filePath) }
            return Listen(
                at = startedAtMs,
                device = device,
                title = title,
                artist = if (track.artist.isBlank()) track.albumArtist.trim() else track.artist.trim(),
                album = track.album.trim(),
                albumArtist = track.albumArtist.trim(),
                lengthMs = if (lengthMs > 0) lengthMs else 0,
                heardMs = heardMs,
            )
        }
    }
}

/**
 * When a listen counts as a play (the user's rule, 2026-12-02): a minute heard. A song
 * shorter than that counts when heard to the end, give or take the last two seconds
 * (the position is read four times a second, and a gapless hand-over skips a tick or
 * two), and never for less than half of it.
 */
object ListenRules {
    const val PLAY_MS = 60_000L
    const val END_SLACK_MS = 2_000L

    /** A listen shorter than this is not recorded at all. */
    const val MINIMUM_RECORDED_MS = 1_000L

    fun playThresholdMs(lengthMs: Long): Long =
        if (lengthMs > 0 && lengthMs - END_SLACK_MS < PLAY_MS) maxOf(lengthMs - END_SLACK_MS, lengthMs / 2) else PLAY_MS

    fun isPlay(heardMs: Long, lengthMs: Long): Boolean = heardMs >= playThresholdMs(lengthMs)
}

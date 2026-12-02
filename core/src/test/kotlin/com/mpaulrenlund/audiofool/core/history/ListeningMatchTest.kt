package com.mpaulrenlund.audiofool.core.history

import com.mpaulrenlund.audiofool.core.model.Track
import org.junit.Test
import kotlin.test.assertNull
import kotlin.test.assertSame

// Ported from the desktop's tests/AudioFool.Core.Tests/ListeningHistoryTests.cs (session 74):
// the matching, kept when Last.fm went (2026-12-02).

class ListeningMatchTest {
    private fun t(title: String, artist: String, album: String, albumArtist: String = "", path: String? = null) = Track(
        filePath = path ?: "/sdcard/Music/$artist/$album/$title.flac",
        title = title,
        artist = artist,
        albumArtist = albumArtist,
        album = album,
    )

    @Test
    fun `Names match without case accents punctuation or ampersands`() {
        val song = t("Déjà Vu", "Crosby, Stills, Nash & Young", "Déjà Vu")
        val match = ListeningMatch(listOf(song))

        assertSame(song, match.artist("crosby stills nash and young"))
        assertSame(song, match.album("Crosby, Stills, Nash and Young", "Deja vu"))
        assertSame(song, match.song("CROSBY STILLS NASH & YOUNG", "deja-vu"))
    }

    @Test
    fun `A trailing bracketed edition is tried without`() {
        val song = t("Tom Sawyer (2011 Remaster)", "Rush", "Moving Pictures [Deluxe Edition]")
        val match = ListeningMatch(listOf(song))

        assertSame(song, match.album("Rush", "Moving Pictures"))
        assertSame(song, match.song("Rush", "Tom Sawyer"))
        assertSame(song, match.album("Rush", "Moving Pictures (Remastered)"))
    }

    @Test
    fun `An artist goes to their own album before a compilation they are on`() {
        val guest = t("Closer to the Heart", "Rush", "Now That's What I Call Prog", "Various Artists", "/sdcard/Music/VA/01.flac")
        val own = t("Limelight", "Rush", "Moving Pictures", "Rush", "/sdcard/Music/Rush/02.flac")
        val match = ListeningMatch(listOf(guest, own))

        assertSame(own, match.artist("Rush"))
        assertSame(guest, match.album("Rush", "Now That's What I Call Prog"))
        assertSame(guest, match.album("Various Artists", "Now That's What I Call Prog"))
    }

    @Test
    fun `Nothing is matched on a different artist or an empty name`() {
        val match = ListeningMatch(listOf(t("Schism", "Tool", "Lateralus")))

        assertNull(match.song("Rush", "Schism"))
        assertNull(match.album("Tool", "Aenima"))
        assertNull(match.artist(""))
        assertNull(match.song("", "Schism"))
        assertNull(ListeningMatch.Empty.artist("Tool"))
    }
}

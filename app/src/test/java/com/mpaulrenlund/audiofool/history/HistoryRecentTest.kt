package com.mpaulrenlund.audiofool.history

import com.mpaulrenlund.audiofool.core.history.Listen
import com.mpaulrenlund.audiofool.core.history.ListeningMatch
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset

/**
 * Recently Played's second line (spec 4.7): "Artist · Album", and after it the device for a
 * phone's plays and the Shanling Q2's (2026-12-27), as the desktop's `MakeRecentRow`.
 */
class HistoryRecentTest {
    private val now = 1_798_000_000_000L

    private fun detail(device: String, artist: String = "Justice", album: String = "Hyperdrama") = HistoryRows.recent(
        Listen(at = now - 60_000, device = device, title = "Generator", artist = artist, album = album, lengthMs = 200_000, heardMs = 200_000),
        ListeningMatch.Empty, now, ZoneOffset.UTC,
    ).detail

    @Test fun the_phones_and_the_q2s_plays_are_named() {
        assertEquals("Justice · Hyperdrama · Phone", detail("phone"))
        assertEquals("Justice · Hyperdrama · Q2", detail("q2"))
    }

    @Test fun the_desktops_and_the_imported_plays_are_not() {
        for (device in listOf("desktop", "lastfm", "spotify", "something_new")) assertEquals(device, "Justice · Hyperdrama", detail(device))
    }

    @Test fun a_play_without_an_artist_or_album_still_says_where() {
        assertEquals("Justice · Q2", detail("q2", album = ""))
        assertEquals("Q2", detail("q2", artist = "", album = ""))
        assertEquals("Phone", detail("phone", artist = "", album = ""))
    }
}

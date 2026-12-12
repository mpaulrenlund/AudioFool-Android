package com.mpaulrenlund.audiofool.ui

import androidx.compose.runtime.saveable.SaverScope
import com.mpaulrenlund.audiofool.core.library.LibraryScanner
import com.mpaulrenlund.audiofool.theme.ThemeLabFixtures
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

// The back stack (spec 1): Artists at the bottom, back goes up one level, and the
// stack survives the activity being recreated.

class NavigatorTest {
    @Test fun it_starts_at_artists_and_cannot_go_back_from_there() {
        val nav = Navigator(emptyList())
        assertEquals(listOf<Route>(Route.Artists), nav.stack.toList())
        assertFalse(nav.canGoBack)
        nav.back()
        assertEquals(Route.Artists, nav.top)
    }

    @Test fun drilling_down_and_back_up() {
        val nav = Navigator(listOf(Route.Artists))
        nav.open(Route.Albums("Aphelion Drive"))
        nav.open(Route.Album("Aphelion Drive", "Second Sight"))
        assertTrue(nav.canGoBack)
        nav.back()
        assertEquals(Route.Albums("Aphelion Drive"), nav.top)
        nav.back()
        assertEquals(Route.Artists, nav.top)
    }

    @Test fun opening_the_screen_already_shown_does_nothing() {
        val nav = Navigator(listOf(Route.Artists))
        nav.open(Route.Search)
        nav.open(Route.Search)
        assertEquals(2, nav.stack.size)
    }

    @Test fun the_stack_is_saved_and_restored() {
        val nav = Navigator(listOf(Route.Artists))
        nav.open(Route.Search)
        nav.open(Route.Album("The Polygon Set", "Polygon Count"))
        nav.open(Route.TokenSheet(SheetPage.Surfaces))
        val saved = with(Navigator.saver) { SaverScope { true }.save(nav) }!!
        val restored = Navigator.saver.restore(saved)!!
        assertEquals(nav.stack.toList(), restored.stack.toList())
    }

    @Test fun replace_top_swaps_only_the_top_screen() {
        val nav = Navigator(listOf(Route.Artists, Route.Statistics, Route.TokenSheet(SheetPage.Colours1)))
        nav.replaceTop(Route.TokenSheet(SheetPage.Colours2))
        assertEquals(listOf(Route.Artists, Route.Statistics, Route.TokenSheet(SheetPage.Colours2)), nav.stack.toList())
    }

    // Now Playing's way back (spec 5, 2026-12-12): the song's album, its artist's albums, Artists.

    private val polygonCount = listOf(Route.Artists, Route.Albums("The Polygon Set"), Route.Album("The Polygon Set", "Polygon Count", "song.flac"))

    @Test fun the_way_back_replaces_whatever_was_under_now_playing() {
        val nav = Navigator(listOf(Route.Artists, Route.Settings, Route.Search, Route.NowPlaying))
        nav.setBelowTop(polygonCount)
        assertEquals(polygonCount + Route.NowPlaying, nav.stack.toList())
        nav.back()
        assertEquals(Route.Album("The Polygon Set", "Polygon Count", "song.flac"), nav.top)
        nav.back()
        assertEquals(Route.Albums("The Polygon Set"), nav.top)
        nav.back()
        assertEquals(Route.Artists, nav.top)
        assertFalse(nav.canGoBack)
    }

    @Test fun an_album_already_under_now_playing_stays_as_it_was_opened() {
        val came = listOf(Route.Artists, Route.Albums("The Polygon Set"), Route.Album("The Polygon Set", "Polygon Count"), Route.NowPlaying)
        val nav = Navigator(came)
        val album = nav.stack[2]
        nav.setBelowTop(polygonCount)
        assertEquals(came, nav.stack.toList())
        assertSame(album, nav.stack[2])
    }

    @Test fun an_album_set_with_a_song_chosen_follows_the_song_playing() {
        val nav = Navigator(listOf(Route.Artists, Route.Search, Route.NowPlaying))
        nav.setBelowTop(polygonCount)
        val later = listOf(Route.Artists, Route.Albums("The Polygon Set"), Route.Album("The Polygon Set", "Polygon Count", "later.flac"))
        nav.setBelowTop(later)
        assertEquals(later + Route.NowPlaying, nav.stack.toList())
    }

    @Test fun an_earlier_now_playing_and_what_it_opened_go_too() {
        val nav = Navigator(listOf(Route.Artists, Route.NowPlaying, Route.Albums("Scanline"), Route.Album("Scanline", "Interlaced"), Route.NowPlaying))
        nav.setBelowTop(polygonCount)
        assertEquals(polygonCount + Route.NowPlaying, nav.stack.toList())
    }

    @Test fun screens_opened_from_now_playing_still_come_back_to_it_first() {
        val nav = Navigator(listOf(Route.Artists, Route.Search, Route.NowPlaying))
        nav.setBelowTop(polygonCount)
        nav.open(Route.Lyrics)
        nav.back()
        assertEquals(Route.NowPlaying, nav.top)
        nav.back()
        assertEquals(Route.Album("The Polygon Set", "Polygon Count", "song.flac"), nav.top)
    }

    @Test fun the_way_back_is_the_album_the_song_is_on_with_the_song_chosen() {
        val song = ThemeLabFixtures.playing
        assertEquals(
            listOf(Route.Artists, Route.Albums("Aphelion Drive"), Route.Album("Aphelion Drive", "Second Sight", song.filePath)),
            nowPlayingWayBack(song, ThemeLabFixtures.library),
        )
    }

    @Test fun a_guest_goes_back_through_the_artist_the_album_is_under() {
        // A song by Scanline on Aphelion Drive's album: the artist line leads to Scanline,
        // but back goes through Aphelion Drive's albums, where the album is.
        val guest = ThemeLabFixtures.playing.copy(filePath = "guest.flac", artist = "Scanline", trackNumber = 11)
        val library = LibraryScanner.build(ThemeLabFixtures.tracks + guest)
        assertEquals(Route.Albums("Scanline"), artistRouteFor(guest, library))
        assertEquals(
            listOf(Route.Artists, Route.Albums("Aphelion Drive"), Route.Album("Aphelion Drive", "Second Sight", "guest.flac")),
            nowPlayingWayBack(guest, library),
        )
    }

    @Test fun a_song_the_library_does_not_hold_has_no_way_back() {
        assertNull(nowPlayingWayBack(ThemeLabFixtures.playing.copy(filePath = "elsewhere.flac"), ThemeLabFixtures.library))
        assertNull(nowPlayingWayBack(ThemeLabFixtures.playing, null))
    }
}

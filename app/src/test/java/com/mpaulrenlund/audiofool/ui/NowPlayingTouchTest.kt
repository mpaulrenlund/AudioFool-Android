package com.mpaulrenlund.audiofool.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.core.playback.AudioPathFacts
import com.mpaulrenlund.audiofool.core.playback.OutputPath
import com.mpaulrenlund.audiofool.core.playback.OutputRoute
import com.mpaulrenlund.audiofool.core.playback.QualityLines
import com.mpaulrenlund.audiofool.playback.NowPlaying
import com.mpaulrenlund.audiofool.theme.AppTheme
import com.mpaulrenlund.audiofool.theme.AppTokens
import com.mpaulrenlund.audiofool.theme.AudioFoolTheme
import com.mpaulrenlund.audiofool.theme.ThemeLabFixtures
import com.mpaulrenlund.audiofool.theme.ThemeLabTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Now Playing's touches (spec 5): the small buttons' touch areas, the buttons' names and places, the cover menu, and the artist and album lines. */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = ThemeLabTest.S24)
class NowPlayingTouchTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val tokens by lazy { AppTokens.get(ApplicationProvider.getApplicationContext<android.app.Application>().assets) }
    private val song = ThemeLabFixtures.nowPlayingTrack
    private val nowPlaying = NowPlaying().apply { showForPictures(song, index = 2, size = 10) }
    private val pressed = ArrayList<String>()
    private var liked by mutableStateOf(false)
    private var seeks = ArrayList<Long>()

    private fun show(cover: android.graphics.Bitmap? = null) {
        val actions = NowPlayingActions(
            playPause = { pressed += "play" },
            previous = { pressed += "previous" },
            next = { pressed += "next" },
            seek = { seeks += it },
            toggleLike = { pressed += "like ${it.title}" },
            isLiked = { liked },
            openLiked = { pressed += "open liked" },
            toggleShuffle = { pressed += "shuffle" },
            toggleBitPerfect = { pressed += "bp" },
            openArtist = { pressed += "artist ${it.artist}" },
            openAlbum = { pressed += "album ${it.album}" },
            openCover = { pressed += "cover ${it.title}" },
            lyrics = { pressed += "lyrics" },
            analyze = { pressed += "analyze ${it.title}" },
            genius = { pressed += "genius ${it.title}" },
        )
        compose.setContent {
            AudioFoolTheme(AppTheme(true, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp)) {
                    NowPlayingScreen(nowPlaying, actions, coverForPictures = cover)
                }
            }
        }
        compose.waitForIdle()
    }

    /** A tap [outside] dp straight above a button's face, or under it ([below]). */
    private fun tapOutside(button: String, outside: Int, below: Boolean = false) {
        compose.onNodeWithContentDescription(button).performTouchInput {
            val by = outside.dp.toPx()
            down(Offset(centerX, if (below) bottom + by else top - by))
            up()
        }
        compose.waitForIdle()
    }

    private fun bounds(name: String) = compose.onNodeWithContentDescription(name).fetchSemanticsNode().boundsInRoot

    private fun dp(px: Float) = with(compose.density) { px.toDp().value }

    /**
     * The heart and Shuffle are under the 48 dp a finger wants (44 dp on the S24, 35 on the
     * M21). Compose widens a small touch area to 48 dp itself, so a tap just outside
     * the face still presses the button and nothing on screen had to grow; this pins
     * that. Both are tried from above and from below.
     */
    @Test fun a_tap_just_outside_a_small_button_still_presses_it() {
        show()
        tapOutside("Like", 1)
        tapOutside("Like", 1, below = true)
        tapOutside("Shuffle", 1)
        tapOutside("Shuffle", 1, below = true)
        assertEquals(listOf("like ${song.title}", "like ${song.title}", "shuffle", "shuffle"), pressed)
    }

    @Test @Config(qualifiers = ThemeLabTest.M21)
    fun a_tap_just_outside_a_small_button_still_presses_it_on_the_m21() {
        show()
        tapOutside("Like", 5)
        tapOutside("Shuffle", 5, below = true)
        assertEquals(listOf("like ${song.title}", "shuffle"), pressed)
    }

    @Test fun a_tap_well_outside_a_small_button_does_nothing() {
        show()
        tapOutside("Like", 10)
        tapOutside("Shuffle", 10, below = true)
        assertEquals(emptyList(), pressed)
    }

    @Test fun every_button_has_a_name_for_a_screen_reader() {
        show()
        for (name in listOf("Previous", "Pause", "Next", "Like", "Shuffle")) compose.onNodeWithContentDescription(name).performClick()
        assertEquals(listOf("previous", "play", "next", "like ${song.title}", "shuffle"), pressed)
        compose.onNodeWithContentDescription("Bit-Perfect").assertDoesNotExist()
        compose.onNodeWithContentDescription("Repeat").assertDoesNotExist()
    }

    /** The heart (2026-11-12): says whether the song is liked, and a tap likes or unlikes the song playing. */
    @Test fun the_heart_says_whether_the_song_is_liked() {
        show()
        compose.onNodeWithContentDescription("Like").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Not liked"))
        liked = true
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Like").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Liked")).performClick()
        assertEquals(listOf("like ${song.title}"), pressed)
    }

    /** 2026-11-16, the user's request: a long-press on the heart opens Liked Songs and doesn't like or unlike the song. */
    @Test fun a_long_press_on_the_heart_opens_liked_songs() {
        show()
        compose.onNodeWithContentDescription("Like").performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals(listOf("open liked"), pressed)
    }

    // ---- the controls row (2026-11-10): the heart (Repeat until 2026-11-12) at the left, the transport centred, Shuffle at the right ----

    private fun checkControlsRow(modeSize: Float) {
        show()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val heart = bounds("Like")
        val shuffle = bounds("Shuffle")
        val play = bounds("Pause")
        val previous = bounds("Previous")
        val next = bounds("Next")
        assertEquals(screen.center.x, play.center.x, 1f, "Play/Pause in the screen's middle")
        assertEquals(dp(play.left - previous.right), dp(next.left - play.right), 0.5f, "Previous and Next the same way from it")
        assertEquals(modeSize, dp(heart.width), 0.5f)
        assertEquals(modeSize, dp(shuffle.width), 0.5f)
        assertEquals(20f, dp(heart.left), 0.5f, "The heart level with the cover's and the seekbar's left")
        assertEquals(20f, dp(screen.right - shuffle.right), 0.5f, "Shuffle level with their right")
        assertEquals(play.center.y, heart.center.y, 1f, "The heart level with Play/Pause's middle")
        assertEquals(play.center.y, shuffle.center.y, 1f, "Shuffle level with Play/Pause's middle")
        assertTrue(dp(previous.left - heart.right) >= 11.5f, "at least 12 dp between the heart and Previous")
        assertTrue(dp(shuffle.left - next.right) >= 11.5f, "at least 12 dp between Next and Shuffle")
    }

    @Test fun the_transport_is_centred_between_the_heart_and_shuffle() = checkControlsRow(44f)

    @Test @Config(qualifiers = ThemeLabTest.M21)
    fun the_transport_is_centred_between_the_heart_and_shuffle_on_the_m21() = checkControlsRow(35f)

    // ---- the cover menu (2026-11-10): a tap opens it, and Bit-Perfect is a row in it ----

    @Test fun a_tap_on_the_cover_opens_its_menu() {
        show()
        compose.onNodeWithText("Edit Tags").assertDoesNotExist()
        compose.onNodeWithContentDescription("Cover").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Edit Tags").assertExists()
        compose.onNodeWithText("Bit-Perfect").assertExists()
    }

    @Test fun the_cover_menu_keeps_theme_and_version_but_not_the_logo_menus_other_rows() {
        // 2026-11-10, the user's calls: Listening History, Rescan Library, Settings and Statistics are the logo menu's only.
        show()
        compose.onNodeWithContentDescription("Cover").performClick()
        compose.waitForIdle()
        for (row in listOf("Resolution", "Bit-Perfect", "Edit Tags", "Theme", "Version")) compose.onNodeWithText(row).assertExists()
        for (row in listOf("Library Statistics", "Listening History", "Rescan Library", "Settings", "Analyze", "Genius", "Lyrics")) compose.onNodeWithText(row).assertDoesNotExist()
    }

    // ---- Genius and Lyrics (2026-11-20): buttons beside the artist and album, out of the cover menu ----

    /** Each opens its screen on the song playing (Lyrics follows the song, so it is told none). */
    @Test fun genius_and_lyrics_are_buttons_that_open_their_screens() {
        show()
        for (name in listOf("Genius", "Lyrics")) compose.onNodeWithContentDescription(name).performClick()
        compose.waitForIdle()
        assertEquals(listOf("genius ${song.title}", "lyrics"), pressed)
    }

    /** 2026-11-23, the user's call: a tap on the quality line opens Analyze, in place of its button; the count isn't part of it. */
    @Test fun a_tap_on_the_quality_opens_analyze() {
        show()
        compose.onNodeWithContentDescription("Analyze").assertDoesNotExist()
        compose.onNodeWithText("3 / 10").performClick()
        compose.waitForIdle()
        assertEquals(emptyList<String>(), pressed)
        compose.onNodeWithText(QualityLines.of(song)).performClick()
        compose.waitForIdle()
        assertEquals(listOf("analyze ${song.title}"), pressed)
    }

    private val speakerPath = AudioPathFacts(
        format = "FLAC", channels = 2, bitrateKbps = 1140, songRate = 96000, songBits = 24, isDsd = false,
        bassVersion = "2.4.17.0", addOn = "BASSFLAC", decodedRate = 96000, dop = false,
        outputName = "Speaker", route = OutputRoute.Speaker, path = OutputPath.Shared, byDriver = false,
        sentRate = 96000, sentBits = 32, sentFloat = true, deviceRate = 48000, eqApps = true,
    )

    /**
     * 2026-11-23, the user's request: a tap on the output readout opens the audio path panel
     * (spec 6.5), which follows the output while open; a screen reader names the tap "Audio path".
     */
    @Test fun a_tap_on_the_readout_opens_the_audio_path() {
        nowPlaying.showForPictures(song, index = 2, size = 10, readout = "Speaker · 48 kHz", audioPath = speakerPath)
        show()
        compose.onNodeWithText("Audio Path").assertDoesNotExist()
        compose.onNodeWithText("Speaker · 48 kHz")
            .assert(SemanticsMatcher("named Audio path") { it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.OnClick) { null }?.label == "Audio path" })
            .performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Audio Path").assertExists()
        compose.onNodeWithText("Android resamples it to 48 kHz.").assertExists()
        compose.onNodeWithText("96 kHz → Android → 48 kHz").assertExists()
        // The output changes while it is open (Bit-Perfect on, a DAC through the driver): it follows.
        compose.runOnIdle {
            nowPlaying.audioPath = speakerPath.copy(
                outputName = "Shanling UA2 Plus", route = OutputRoute.Usb, path = OutputPath.BitPerfect, byDriver = true,
                sentBits = 24, sentFloat = false, deviceRate = 96000, eqApps = false,
            )
        }
        compose.waitForIdle()
        compose.onNodeWithText("AudioFool's own USB driver").assertExists()
        compose.onNodeWithText("Bit-perfect: the file's samples reach the DAC unchanged.").assertExists()
        // The queue cleared: the panel goes with the song.
        compose.runOnIdle { nowPlaying.audioPath = null }
        compose.waitForIdle()
        compose.onNodeWithText("Audio Path").assertDoesNotExist()
        assertEquals(emptyList<String>(), pressed)
    }

    @Test fun without_the_paths_facts_the_readout_does_nothing() {
        nowPlaying.showForPictures(song, index = 2, size = 10, readout = "Speaker · 48 kHz")
        show()
        compose.onNodeWithText("Speaker · 48 kHz").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Audio Path").assertDoesNotExist()
    }

    private fun textBounds(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot

    /**
     * The user's words: Genius then Lyrics, the same size as each other, not large; in
     * the same rows as the artist and album names, the title still the full width (2026-11-20).
     */
    private fun checkToolButtons() {
        show()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val genius = bounds("Genius")
        val lyrics = bounds("Lyrics")
        val title = textBounds(song.title)
        val artist = textBounds(song.artist)
        val album = textBounds(song.album)
        for (button in listOf(genius, lyrics)) {
            assertEquals(32f, dp(button.width), 0.5f)
            assertEquals(32f, dp(button.height), 0.5f)
            assertEquals(genius.center.y, button.center.y, 0.5f, "on one line")
        }
        assertEquals((artist.top + album.bottom) / 2, genius.center.y, with(compose.density) { 1.dp.toPx() }, "centred against the artist and album lines")
        assertTrue(genius.top >= title.bottom, "under the title, which keeps the full width")
        assertTrue(dp(genius.left - maxOf(artist.right, album.right)) >= 11.5f, "clear of the names")
        assertTrue(genius.right < lyrics.left, "Genius, Lyrics from the left")
        assertEquals(8f, dp(lyrics.left - genius.right), 0.5f)
        assertEquals(20f, dp(screen.right - lyrics.right), 0.5f, "Lyrics level with the cover's and the seekbar's right")
    }

    @Test fun the_two_buttons_sit_beside_the_artist_and_album() = checkToolButtons()

    @Test @Config(qualifiers = ThemeLabTest.M21)
    fun the_two_buttons_sit_beside_the_artist_and_album_on_the_m21() = checkToolButtons()

    /** Long names stop short of the buttons, with "…", rather than running under them. */
    @Test fun a_long_album_name_stops_short_of_the_buttons() {
        val long = song.copy(album = "A Very Long Album Name (Deluxe Remastered Anniversary Edition)")
        nowPlaying.showForPictures(long, index = 2, size = 10)
        show()
        assertTrue(dp(bounds("Genius").left - textBounds(long.album).right) >= 11.5f)
    }

    /**
     * The M21 has no height to spare: the readout stays on the screen, and the cover keeps the
     * 301 dp it had before the buttons (0.23.0's row above the quality line took 32 dp of it).
     */
    @Test @Config(qualifiers = ThemeLabTest.M21)
    fun the_readout_still_fits_on_the_m21() {
        nowPlaying.showForPictures(song, index = 2, size = 10, readout = "Speaker · 48 kHz")
        show()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val readout = textBounds("Speaker · 48 kHz")
        assertTrue(dp(screen.bottom - readout.bottom) >= 20f, "the readout above the 20 dp navigation bar")
        // A column out of room squeezes its last child to nothing rather than pushing it off the screen.
        assertTrue(dp(readout.height) >= 15f, "the readout drawn whole, not squeezed (${dp(readout.height)} dp)")
        assertEquals(301f, dp(bounds("Cover").width), 0.5f, "the M21's cover as before the buttons")
    }

    /** 2026-11-10, the user's call: the resolution opens the cover full screen (spec 5.3); with no cover it is information only, as before. */
    @Test fun the_resolution_opens_the_cover_full_screen() {
        show(cover = ThemeLabFixtures.coverYellow())
        compose.onNodeWithContentDescription("Cover").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Resolution").performClick()
        compose.waitForIdle()
        assertEquals(listOf("cover ${song.title}"), pressed)
        compose.onNodeWithText("Edit Tags").assertDoesNotExist()
    }

    @Test fun without_a_cover_the_resolution_does_nothing() {
        show()
        compose.onNodeWithContentDescription("Cover").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Resolution").performClick()
        compose.waitForIdle()
        assertEquals(emptyList(), pressed)
        compose.onNodeWithText("Edit Tags").assertExists()
    }

    @Test fun a_long_press_on_the_cover_still_opens_it() {
        show()
        compose.onNodeWithContentDescription("Cover").performTouchInput { longClick() }
        compose.waitForIdle()
        compose.onNodeWithText("Bit-Perfect").assertExists()
    }

    @Test fun bit_perfect_is_unchecked_while_off_and_a_tap_switches_it_keeping_the_menu_open() {
        show()
        compose.onNodeWithContentDescription("Cover").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Bit-Perfect").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Off")).performClick()
        compose.waitForIdle()
        assertEquals(listOf("bp"), pressed)
        compose.onNodeWithText("Bit-Perfect").assertExists()
    }

    @Test fun bit_perfect_is_checked_while_on() {
        nowPlaying.bitPerfect = true
        show()
        compose.onNodeWithContentDescription("Cover").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Bit-Perfect").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "On"))
    }

    @Test fun bit_perfect_cannot_be_switched_where_it_cannot_work() {
        nowPlaying.showForPictures(song, index = 2, size = 10, bitPerfectGreyed = true)
        show()
        compose.onNodeWithContentDescription("Cover").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Bit-Perfect").assertIsNotEnabled().performClick()
        compose.waitForIdle()
        assertEquals(emptyList(), pressed)
    }

    @Test fun the_artists_and_the_albums_names_open_them() {
        show()
        compose.onNodeWithText("Aphelion Drive").performClick()
        compose.onNodeWithText("Second Sight").performClick()
        assertEquals(listOf("artist Aphelion Drive", "album Second Sight"), pressed)
    }

    /** The finger ends just past the middle of the bar: 2:46 and a bit of 5:32. The time shows twice, in the bubble and as the elapsed time. */
    @Test fun dragging_the_seekbar_shows_the_time_under_the_finger_and_seeks_on_letting_go() {
        nowPlaying.showForPictures(song, playing = false, index = 2, size = 10)
        show()
        compose.onNodeWithText("0:00").assertExists()
        val bar = compose.onNodeWithContentDescription("Seek")
        bar.performTouchInput {
            down(Offset(width * 0.25f, centerY))
            repeat(10) { moveBy(Offset(width * 0.02515f, 0f), delayMillis = 16) }
        }
        compose.waitForIdle()
        assertEquals(2, compose.onAllNodes(hasText("2:46")).fetchSemanticsNodes().size, "the bubble and the elapsed time")
        assertEquals(emptyList(), seeks, "no seek while the finger is down")
        bar.performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(1, seeks.size)
        assertTrue(seeks.single() in 166_000L..166_999L, "sought to ${seeks.single()}")
        // This player doesn't move when asked to seek, so the elapsed time is back at 0:00 too.
        assertEquals(0, compose.onAllNodes(hasText("2:46")).fetchSemanticsNodes().size, "the bubble is gone")
    }

    // ---- where the lines lead ----

    private val library = ThemeLabFixtures.library

    @Test fun the_artist_line_leads_to_that_artists_albums() =
        assertEquals(Route.Albums("Aphelion Drive"), artistRouteFor(song, library))

    /** A guest on someone else's album isn't in the artists list: the album's artist is. */
    @Test fun a_guest_artist_leads_to_the_albums_artist() {
        val guest = song.copy(artist = "Somebody Else")
        assertEquals(Route.Albums("Aphelion Drive"), artistRouteFor(guest, library))
    }

    /** A song filed under another artist's album, by an artist the library lists too: that artist's own albums. */
    @Test fun an_artist_the_library_lists_leads_to_their_own_albums() {
        val guest = song.copy(artist = "Scanline")
        assertEquals(Route.Albums("Scanline"), artistRouteFor(guest, library))
    }

    @Test fun the_album_line_leads_to_the_album_with_the_song_chosen() =
        assertEquals(Route.Album("Aphelion Drive", "Second Sight", song.filePath), albumRouteFor(song, library))

    @Test fun a_song_the_library_does_not_hold_leads_nowhere() {
        val stray = Track(filePath = "/storage/emulated/0/Download/stray.flac", artist = "Aphelion Drive", album = "Second Sight")
        assertNull(artistRouteFor(stray, library))
        assertNull(albumRouteFor(stray, library))
        assertNull(artistRouteFor(song, null))
    }
}

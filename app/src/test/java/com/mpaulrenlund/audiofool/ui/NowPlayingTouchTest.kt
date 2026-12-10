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
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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
    private var eqOn by mutableStateOf(false)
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
            equalizerOn = { eqOn },
            openEqualizer = { pressed += "eq" },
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
     * The four buttons beside the transport are under the 48 dp a finger wants (44 dp on the
     * S24, 35 on the M21). Compose widens a small touch area to 48 dp itself, so a tap just
     * outside the face still presses the button and nothing on screen had to grow; this pins
     * that. The top ones are tried from above, the bottom ones from below, and the heart from
     * below too, in the gap over Lyrics.
     */
    @Test fun a_tap_just_outside_a_small_button_still_presses_it() {
        show()
        tapOutside("Like", 1)
        tapOutside("Like", 1, below = true)
        tapOutside("Lyrics", 1, below = true)
        tapOutside("Shuffle", 1)
        tapOutside("Equalizer", 1, below = true)
        assertEquals(listOf("like ${song.title}", "like ${song.title}", "lyrics", "shuffle", "eq"), pressed)
    }

    @Test @Config(qualifiers = ThemeLabTest.M21)
    fun a_tap_just_outside_a_small_button_still_presses_it_on_the_m21() {
        show()
        tapOutside("Like", 5)
        tapOutside("Lyrics", 5, below = true)
        tapOutside("Shuffle", 5)
        tapOutside("Equalizer", 5, below = true)
        assertEquals(listOf("like ${song.title}", "lyrics", "shuffle", "eq"), pressed)
    }

    /**
     * 2026-12-08: on the M21 the stacked buttons' widened touch areas overlap in the 8 dp
     * between them; a tap there goes to the nearer one.
     */
    @Test @Config(qualifiers = ThemeLabTest.M21)
    fun a_tap_between_two_stacked_buttons_presses_the_nearer_on_the_m21() {
        show()
        tapOutside("Like", 2, below = true)
        tapOutside("Lyrics", 2)
        tapOutside("Shuffle", 2, below = true)
        tapOutside("Equalizer", 2)
        assertEquals(listOf("like ${song.title}", "lyrics", "shuffle", "eq"), pressed)
    }

    @Test fun a_tap_well_outside_a_small_button_does_nothing() {
        show()
        tapOutside("Like", 10)
        tapOutside("Equalizer", 10, below = true)
        assertEquals(emptyList(), pressed)
    }

    @Test fun every_button_has_a_name_for_a_screen_reader() {
        show()
        for (name in listOf("Previous", "Pause", "Next", "Like", "Lyrics", "Shuffle", "Equalizer")) compose.onNodeWithContentDescription(name).performClick()
        assertEquals(listOf("previous", "play", "next", "like ${song.title}", "lyrics", "shuffle", "eq"), pressed)
        compose.onNodeWithContentDescription("Bit-Perfect").assertDoesNotExist()
        compose.onNodeWithContentDescription("Repeat").assertDoesNotExist()
        // Genius is a tap on the title, not a button (a long-press 2026-12-08, a tap since 2026-12-09).
        compose.onNodeWithContentDescription("Genius").assertDoesNotExist()
    }

    /** 2026-12-08: EQ says whether the equalizer is on, and follows it. */
    @Test fun the_eq_button_says_whether_the_equalizer_is_on() {
        show()
        compose.onNodeWithContentDescription("Equalizer").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Off"))
        compose.onNodeWithText("EQ").assertExists()
        eqOn = true
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Equalizer").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "On"))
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

    // ---- the controls row (2026-12-08): the heart over Lyrics at the left, the transport centred, Shuffle over EQ at the right ----

    /**
     * The user's words (2026-12-08): "the bottom of the Lyrics and EQ buttons match the bottom of the
     * Play Pause button. and the top of the Like button and the Shuffle button match the top of the
     * Play Pause button". Each pair is 8 dp apart, so each button is (Play/Pause - 8) / 2.
     */
    private fun checkControlsRow(modeSize: Float) {
        show()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val heart = bounds("Like")
        val lyrics = bounds("Lyrics")
        val shuffle = bounds("Shuffle")
        val eq = bounds("Equalizer")
        val play = bounds("Pause")
        val previous = bounds("Previous")
        val next = bounds("Next")
        assertEquals(screen.center.x, play.center.x, 1f, "Play/Pause in the screen's middle")
        assertEquals(dp(play.left - previous.right), dp(next.left - play.right), 0.5f, "Previous and Next the same way from it")
        for (button in listOf(heart, lyrics, shuffle, eq)) {
            assertEquals(modeSize, dp(button.width), 0.5f)
            assertEquals(modeSize, dp(button.height), 0.5f)
        }
        assertEquals(play.top, heart.top, 1f, "The heart's top level with Play/Pause's")
        assertEquals(play.top, shuffle.top, 1f, "Shuffle's top level with Play/Pause's")
        assertEquals(play.bottom, lyrics.bottom, 1f, "Lyrics' bottom level with Play/Pause's")
        assertEquals(play.bottom, eq.bottom, 1f, "EQ's bottom level with Play/Pause's")
        assertEquals(8f, dp(lyrics.top - heart.bottom), 0.5f)
        assertEquals(8f, dp(eq.top - shuffle.bottom), 0.5f)
        for (left in listOf(heart, lyrics)) assertEquals(20f, dp(left.left), 0.5f, "The left pair level with the cover's and the seekbar's left")
        for (right in listOf(shuffle, eq)) assertEquals(20f, dp(screen.right - right.right), 0.5f, "The right pair level with their right")
        assertTrue(dp(previous.left - heart.right) >= 11.5f, "at least 12 dp between the left pair and Previous")
        assertTrue(dp(shuffle.left - next.right) >= 11.5f, "at least 12 dp between Next and the right pair")
    }

    @Test fun the_transport_is_centred_between_the_two_pairs() = checkControlsRow(44f)

    @Test @Config(qualifiers = ThemeLabTest.M21)
    fun the_transport_is_centred_between_the_two_pairs_on_the_m21() = checkControlsRow(35f)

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
        // Equalizer: the EQ button under Shuffle took the row's place (2026-12-08, the user's call).
        for (row in listOf("Library Statistics", "Listening History", "Rescan Library", "Settings", "Analyze", "Genius", "Lyrics", "Equalizer")) compose.onNodeWithText(row).assertDoesNotExist()
    }

    // ---- Genius and Lyrics: a tap on the title (a long-press 2026-12-08, a tap since 2026-12-09), and a button under the heart ----

    /** "tapping on the song title opens the genius page. Long pressing is unnecessary" (the user, 2026-12-09). */
    @Test fun a_tap_on_the_title_opens_genius() {
        show()
        compose.onNodeWithText(song.title).performClick()
        compose.waitForIdle()
        assertEquals(listOf("genius ${song.title}"), pressed)
    }

    /**
     * The title has no long-press of its own any more: a finger held on it and let go is a tap,
     * as on the artist and album, so Genius opens once; a screen reader is offered no long-press.
     */
    @Test fun a_long_press_on_the_title_is_just_a_tap() {
        show()
        compose.onNodeWithText(song.title).performTouchInput { longClick() }
        compose.waitForIdle()
        assertEquals(listOf("genius ${song.title}"), pressed)
        compose.onNodeWithText(song.title)
            .assert(SemanticsMatcher("no long-press") { it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.OnLongClick) { null } == null })
    }

    /** A screen reader finds Genius as the title's tap. */
    @Test fun the_titles_tap_is_named_genius_for_a_screen_reader() {
        show()
        compose.onNodeWithText(song.title)
            .assert(SemanticsMatcher("tap named Genius") { it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.OnClick) { null }?.label == "Genius" })
    }

    /** Lyrics follows the song, so it is told none. */
    @Test fun lyrics_opens_its_screen() {
        show()
        compose.onNodeWithContentDescription("Lyrics").performClick()
        compose.waitForIdle()
        assertEquals(listOf("lyrics"), pressed)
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
     * 2026-12-08: with Genius and Lyrics gone from beside them, a long artist or album name runs
     * the full width, up to the cover's right edge, then ends in "…".
     */
    private fun checkLongNames() {
        val long = song.copy(artist = "An Artist With A Rather Long Name And Friends", album = "A Very Long Album Name (Deluxe Remastered Anniversary Edition)")
        nowPlaying.showForPictures(long, index = 2, size = 10)
        show()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        for (name in listOf(long.artist, long.album)) {
            val right = dp(screen.right - textBounds(name).right)
            assertTrue(right >= 19.5f && right <= 40f, "$name ends by the cover's right edge ($right dp from the screen's)")
        }
    }

    @Test fun long_names_take_the_full_width() = checkLongNames()

    @Test @Config(qualifiers = ThemeLabTest.M21)
    fun long_names_take_the_full_width_on_the_m21() = checkLongNames()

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

    /**
     * The next song starts mid-scrub (2026-12-10): the drag ends with the song it was on, and
     * letting go seeks nothing. The bar, the times and the bubble used to stay where the finger
     * was until the next drag.
     */
    @Test fun a_new_song_mid_scrub_ends_the_drag() {
        nowPlaying.showForPictures(song, playing = false, index = 2, size = 10)
        show()
        val bar = compose.onNodeWithContentDescription("Seek")
        bar.performTouchInput {
            down(Offset(width * 0.25f, centerY))
            repeat(10) { moveBy(Offset(width * 0.02515f, 0f), delayMillis = 16) }
        }
        compose.waitForIdle()
        assertEquals(2, compose.onAllNodes(hasText("2:46")).fetchSemanticsNodes().size, "scrubbing: the bubble and the elapsed time")
        nowPlaying.showForPictures(song.copy(title = "The Next Song", durationMs = 200_000L), playing = false, index = 3, size = 10)
        compose.waitForIdle()
        // Half of the new 3:20 would be 1:40: nothing is held where the finger is; the new song shows its own place.
        assertEquals(0, compose.onAllNodes(hasText("1:40")).fetchSemanticsNodes().size, "no bubble")
        compose.onNodeWithText("0:00").assertExists()
        bar.performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(emptyList(), seeks, "letting go seeks nothing")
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

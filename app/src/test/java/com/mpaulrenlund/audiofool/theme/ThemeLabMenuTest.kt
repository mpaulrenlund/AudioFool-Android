package com.mpaulrenlund.audiofool.theme

import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.mpaulrenlund.audiofool.core.playback.AudioPathFacts
import com.mpaulrenlund.audiofool.core.playback.OutputPath
import com.mpaulrenlund.audiofool.core.playback.OutputReadout
import com.mpaulrenlund.audiofool.core.playback.OutputRoute
import com.mpaulrenlund.audiofool.playback.NowPlaying
import com.mpaulrenlund.audiofool.ui.AppActions
import com.mpaulrenlund.audiofool.ui.ArtistsScreen
import com.mpaulrenlund.audiofool.ui.Browse
import com.mpaulrenlund.audiofool.ui.LocalBarInsets
import com.mpaulrenlund.audiofool.ui.NowPlayingActions
import com.mpaulrenlund.audiofool.ui.NowPlayingScreen
import com.mpaulrenlund.audiofool.ui.PlayOnDevice
import com.mpaulrenlund.audiofool.ui.PlayOnModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ThemeLab's picture of the logo menu (spec 4.1). The menu is a popup, a window of
 * its own, so the whole screen is captured, once per test (a test sets its content once).
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeLabMenuTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val tokens by lazy { AppTokens.get(ApplicationProvider.getApplicationContext<android.app.Application>().assets) }

    private fun menu(device: String, dark: Boolean) {
        val browse = Browse(ThemeLabFixtures.library, emptyList(), NowPlaying().apply { showForPictures(ThemeLabFixtures.playing) })
        compose.setContent {
            AudioFoolTheme(AppTheme(dark, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp)) {
                    ArtistsScreen(browse, AppActions(), initialMenuOpen = true, version = "0.7.0")
                }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/$device-${if (dark) "dark" else "light"}-menu.png")
    }

    @Test @Config(qualifiers = ThemeLabTest.S24) fun menu_s24_dark() = menu("s24", dark = true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun menu_s24_light() = menu("s24", dark = false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun menu_m21_dark() = menu("m21", dark = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun menu_m21_light() = menu("m21", dark = false)

    /**
     * Now Playing's cover menu (0.6.0; the logo menu's rows from 0.7.4), opened in the art's
     * middle on the mockup's song. Bit-Perfect is a row in it (2026-11-10): off on the
     * phone's speaker ("art-menu"), checked through a USB DAC's bit-perfect path
     * ("art-menu-bp-on"), and checked but greyed out over Bluetooth ("art-menu-bp-greyed").
     */
    private fun artMenu(
        device: String,
        dark: Boolean,
        name: String = "art-menu",
        bitPerfect: Boolean = false,
        greyed: Boolean = false,
        playOn: PlayOnModel? = null,
        playOnList: Boolean = false,
    ) {
        val casting = playOn?.playingOn
        val readout = when {
            casting != null -> "$casting · Google Cast"
            greyed ->OutputReadout.describe(OutputRoute.Bluetooth.label, OutputPath.Shared, 48000, 0, 96000, false)
            bitPerfect -> OutputReadout.describe("Shanling UA2 Plus", OutputPath.BitPerfect, 96000, 24, 96000, false)
            else -> OutputReadout.describe(OutputRoute.Speaker.label, OutputPath.Shared, 48000, 0, 96000, false)
        }
        val nowPlaying = NowPlaying().apply {
            showForPictures(ThemeLabFixtures.nowPlayingTrack, playing = true, index = 2, size = 10, positionMs = ThemeLabFixtures.NOW_PLAYING_POSITION_MS, waveform = ThemeLabFixtures.mockupWaveform,
                readout = readout, bitPerfect = bitPerfect, bitPerfectGreyed = greyed || casting != null, castingTo = casting)
        }
        compose.setContent {
            AudioFoolTheme(AppTheme(dark, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp)) {
                    NowPlayingScreen(nowPlaying, NowPlayingActions(playOn = playOn), AppActions(), version = "0.7.0", artMenuForPictures = "1200 × 1200", playOnListForPictures = playOnList)
                }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/$device-${if (dark) "dark" else "light"}-$name.png")
    }

    @Test @Config(qualifiers = ThemeLabTest.S24) fun art_menu_s24_dark() = artMenu("s24", dark = true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun art_menu_s24_light() = artMenu("s24", dark = false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun art_menu_m21_dark() = artMenu("m21", dark = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun art_menu_m21_light() = artMenu("m21", dark = false)

    /**
     * Play On (spec 6.6, 2026-12-04): the cover menu with its Play On row where Google Cast is
     * there, the phone playing ("art-menu-play-on"); and its list with two made-up devices, the
     * Living Room playing ("play-on-list"; the readout says so, Bit-Perfect greyed).
     */
    private class PictureDevices(override val playingOn: String?, override val devices: List<PlayOnDevice>) : PlayOnModel {
        override val available = true
        override val connectingTo: String? = null
        override val needsPermission = false
        override fun refreshPermission() {}
        override fun startLooking() {}
        override fun stopLooking() {}
        override fun choose(id: String) {}
        override fun choosePhone() {}
    }

    private val twoDevices = listOf(PlayOnDevice("1", "Living Room"), PlayOnDevice("2", "Office TV"))

    @Test @Config(qualifiers = ThemeLabTest.S24) fun art_menu_play_on_s24_dark() = artMenu("s24", true, "art-menu-play-on", playOn = PictureDevices(null, twoDevices))
    @Test @Config(qualifiers = ThemeLabTest.S24) fun art_menu_play_on_s24_light() = artMenu("s24", false, "art-menu-play-on", playOn = PictureDevices(null, twoDevices))
    @Test @Config(qualifiers = ThemeLabTest.M21) fun art_menu_play_on_m21_dark() = artMenu("m21", true, "art-menu-play-on", playOn = PictureDevices(null, twoDevices))
    @Test @Config(qualifiers = ThemeLabTest.M21) fun art_menu_play_on_m21_light() = artMenu("m21", false, "art-menu-play-on", playOn = PictureDevices(null, twoDevices))

    @Test @Config(qualifiers = ThemeLabTest.S24) fun play_on_list_s24_dark() = artMenu("s24", true, "play-on-list", playOn = PictureDevices("Living Room", twoDevices), playOnList = true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun play_on_list_s24_light() = artMenu("s24", false, "play-on-list", playOn = PictureDevices("Living Room", twoDevices), playOnList = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun play_on_list_m21_dark() = artMenu("m21", true, "play-on-list", playOn = PictureDevices("Living Room", twoDevices), playOnList = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun play_on_list_m21_light() = artMenu("m21", false, "play-on-list", playOn = PictureDevices("Living Room", twoDevices), playOnList = true)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun art_menu_bp_on_s24_dark() = artMenu("s24", dark = true, name = "art-menu-bp-on", bitPerfect = true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun art_menu_bp_on_s24_light() = artMenu("s24", dark = false, name = "art-menu-bp-on", bitPerfect = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun art_menu_bp_on_m21_dark() = artMenu("m21", dark = true, name = "art-menu-bp-on", bitPerfect = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun art_menu_bp_on_m21_light() = artMenu("m21", dark = false, name = "art-menu-bp-on", bitPerfect = true)

    /** Edit Tags' question at system back with something typed (spec 5.4): a dialog, a window of its own. */
    private fun unsavedPrompt(device: String, dark: Boolean) {
        val state = ThemeLabFixtures.editTags().apply { type(com.mpaulrenlund.audiofool.core.library.TagField.Title, "Polygon Weather (Live)") }
        compose.setContent {
            AudioFoolTheme(AppTheme(dark, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp)) {
                    com.mpaulrenlund.audiofool.ui.EditTagsScreen(state, com.mpaulrenlund.audiofool.ui.EditTagsActions(), promptForPictures = true)
                }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/$device-${if (dark) "dark" else "light"}-edit-tags-prompt.png")
    }

    @Test @Config(qualifiers = ThemeLabTest.S24) fun edit_tags_prompt_s24_dark() = unsavedPrompt("s24", dark = true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun edit_tags_prompt_s24_light() = unsavedPrompt("s24", dark = false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun edit_tags_prompt_m21_dark() = unsavedPrompt("m21", dark = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun edit_tags_prompt_m21_light() = unsavedPrompt("m21", dark = false)

    /**
     * The audio path panel (spec 6.5; 2026-11-23, the user's request, after Poweramp's Audio
     * Info), opened by a tap on the readout, on the mockup's 24/96 FLAC: the phone's speaker
     * ("audio-path", Android's mixer at 48 kHz), the S24's own USB driver to a DAC
     * ("audio-path-usb", and "audio-path-usb-end" scrolled to its end), the M21's 4.4 mm jack
     * at the song's rate ("audio-path-jack"), and Bluetooth ("audio-path-bluetooth").
     */
    private fun audioPath(device: String, dark: Boolean, name: String, facts: AudioPathFacts, readout: String, scroll: Int = 0) {
        val nowPlaying = NowPlaying().apply {
            showForPictures(ThemeLabFixtures.nowPlayingTrack, playing = true, index = 2, size = 10, positionMs = ThemeLabFixtures.NOW_PLAYING_POSITION_MS, waveform = ThemeLabFixtures.mockupWaveform,
                readout = readout, bitPerfect = facts.path == OutputPath.BitPerfect || facts.path == OutputPath.SourceRate, bitPerfectGreyed = facts.route == OutputRoute.Speaker || facts.route == OutputRoute.Bluetooth, audioPath = facts)
        }
        compose.setContent {
            AudioFoolTheme(AppTheme(dark, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp)) {
                    NowPlayingScreen(nowPlaying, NowPlayingActions(), AppActions(), version = "0.7.0", audioPathForPictures = scroll)
                }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/$device-${if (dark) "dark" else "light"}-$name.png")
    }

    private val speakerPath = AudioPathFacts(
        format = "FLAC", channels = 2, bitrateKbps = 1140, songRate = 96000, songBits = 24, isDsd = false,
        bassVersion = "2.4.17.0", addOn = "BASSFLAC", decodedRate = 96000, dop = false,
        outputName = OutputRoute.Speaker.label, route = OutputRoute.Speaker, path = OutputPath.Shared, byDriver = false,
        sentRate = 96000, sentBits = 32, sentFloat = true, deviceRate = 48000, eqApps = true,
    )
    private val speakerReadout = OutputReadout.describe(OutputRoute.Speaker.label, OutputPath.Shared, 48000, 0, 96000, false)
    private val usbPath = speakerPath.copy(
        outputName = "Shanling UA2 Plus", route = OutputRoute.Usb, path = OutputPath.BitPerfect, byDriver = true,
        sentBits = 24, sentFloat = false, deviceRate = 96000, eqApps = false,
    )
    private val usbReadout = OutputReadout.describe("Shanling UA2 Plus", OutputPath.BitPerfect, 96000, 24, 96000, false)
    private val jackPath = speakerPath.copy(
        outputName = "4.4mm", route = OutputRoute.Headphones, path = OutputPath.SourceRate,
        sentBits = 32, sentFloat = false, deviceRate = 96000, eqApps = false,
    )
    private val jackReadout = OutputReadout.describe("4.4mm", OutputPath.SourceRate, 96000, 24, 96000, false)
    private val bluetoothPath = speakerPath.copy(outputName = OutputRoute.Bluetooth.label, route = OutputRoute.Bluetooth)
    private val bluetoothReadout = OutputReadout.describe(OutputRoute.Bluetooth.label, OutputPath.Shared, 48000, 0, 96000, false)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_s24_dark() = audioPath("s24", true, "audio-path", speakerPath, speakerReadout)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_s24_light() = audioPath("s24", false, "audio-path", speakerPath, speakerReadout)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_m21_dark() = audioPath("m21", true, "audio-path", speakerPath, speakerReadout)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_m21_light() = audioPath("m21", false, "audio-path", speakerPath, speakerReadout)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_usb_s24_dark() = audioPath("s24", true, "audio-path-usb", usbPath, usbReadout)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_usb_s24_light() = audioPath("s24", false, "audio-path-usb", usbPath, usbReadout)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_usb_m21_dark() = audioPath("m21", true, "audio-path-usb", usbPath, usbReadout)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_usb_m21_light() = audioPath("m21", false, "audio-path-usb", usbPath, usbReadout)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_usb_end_s24_dark() = audioPath("s24", true, "audio-path-usb-end", usbPath, usbReadout, Int.MAX_VALUE)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_usb_end_s24_light() = audioPath("s24", false, "audio-path-usb-end", usbPath, usbReadout, Int.MAX_VALUE)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_usb_end_m21_dark() = audioPath("m21", true, "audio-path-usb-end", usbPath, usbReadout, Int.MAX_VALUE)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_usb_end_m21_light() = audioPath("m21", false, "audio-path-usb-end", usbPath, usbReadout, Int.MAX_VALUE)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_jack_s24_dark() = audioPath("s24", true, "audio-path-jack", jackPath, jackReadout)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_jack_s24_light() = audioPath("s24", false, "audio-path-jack", jackPath, jackReadout)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_jack_m21_dark() = audioPath("m21", true, "audio-path-jack", jackPath, jackReadout)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_jack_m21_light() = audioPath("m21", false, "audio-path-jack", jackPath, jackReadout)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_bluetooth_s24_dark() = audioPath("s24", true, "audio-path-bluetooth", bluetoothPath, bluetoothReadout)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun audio_path_bluetooth_s24_light() = audioPath("s24", false, "audio-path-bluetooth", bluetoothPath, bluetoothReadout)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_bluetooth_m21_dark() = audioPath("m21", true, "audio-path-bluetooth", bluetoothPath, bluetoothReadout)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun audio_path_bluetooth_m21_light() = audioPath("m21", false, "audio-path-bluetooth", bluetoothPath, bluetoothReadout)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun art_menu_bp_greyed_s24_dark() = artMenu("s24", dark = true, name = "art-menu-bp-greyed", bitPerfect = true, greyed = true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun art_menu_bp_greyed_s24_light() = artMenu("s24", dark = false, name = "art-menu-bp-greyed", bitPerfect = true, greyed = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun art_menu_bp_greyed_m21_dark() = artMenu("m21", dark = true, name = "art-menu-bp-greyed", bitPerfect = true, greyed = true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun art_menu_bp_greyed_m21_light() = artMenu("m21", dark = false, name = "art-menu-bp-greyed", bitPerfect = true, greyed = true)
}

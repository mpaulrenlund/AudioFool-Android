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
import com.mpaulrenlund.audiofool.art.CoverColors
import com.mpaulrenlund.audiofool.core.equalizer.EqEdit
import com.mpaulrenlund.audiofool.core.equalizer.EqPreset
import com.mpaulrenlund.audiofool.core.equalizer.PeacePresetReader
import com.mpaulrenlund.audiofool.ui.EqOpen
import com.mpaulrenlund.audiofool.ui.EqualizerActions
import com.mpaulrenlund.audiofool.ui.EqualizerScreen
import com.mpaulrenlund.audiofool.ui.EqualizerView
import com.mpaulrenlund.audiofool.ui.LocalBarInsets
import com.mpaulrenlund.audiofool.ui.LocalCoverColors
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ThemeLab's pictures of the Equalizer screen (spec 6.7, 2026-12-08): the user's bass boost
 * playing with a deep red cover's colour on the curve; off, with no cover; edited, with a
 * note; the preset menu, a band's box and the two prompts open; and at font size 1.3. Its
 * boxes are popups and dialogs, windows of their own, so the whole screen is captured, once
 * per test.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeLabEqualizerTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val tokens by lazy { AppTokens.get(app.assets) }

    private fun preset(name: String): EqPreset =
        PeacePresetReader.parse(name, app.assets.open("eq/$name.peace").use { it.readBytes().decodeToString() })

    private val names = listOf("HD650 Chat GPT", "IER-M9 ChatGPT", "Marcus Bass Boost", "Tin P1's")

    private fun shoot(device: String, dark: Boolean, name: String, view: EqualizerView, open: EqOpen? = null, cover: Boolean = true) {
        val colors = if (cover) CoverColors().apply { putForPictures(ThemeLabFixtures.playing, ThemeLabFixtures.coverDeepRed()) } else null
        compose.setContent {
            AudioFoolTheme(AppTheme(dark, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp), LocalCoverColors provides colors) {
                    EqualizerScreen(view, EqualizerActions(), curveTrack = ThemeLabFixtures.playing, openForPictures = open)
                }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/$device-${if (dark) "dark" else "light"}-$name.png")
    }

    private fun playing() = EqualizerView(on = true, preset = preset("Marcus Bass Boost"), edited = false, presets = names, source = "Marcus Bass Boost")

    private fun main(device: String, dark: Boolean) = shoot(device, dark, "equalizer", playing())

    private fun off(device: String, dark: Boolean) =
        shoot(device, dark, "equalizer-off", EqualizerView(on = false, preset = preset("IER-M9 ChatGPT"), edited = false, presets = names, source = "IER-M9 ChatGPT"), cover = false)

    private fun edited(device: String, dark: Boolean) {
        val tin = preset("Tin P1's")
        val view = EqualizerView(on = true, preset = EqEdit.withGain(EqEdit.withPreamp(tin, 2.0), 0, 12.5), edited = true, presets = names, source = "Tin P1's", note = "Imported Tin P1's.")
        shoot(device, dark, "equalizer-edited", view)
    }

    private fun presets(device: String, dark: Boolean) = shoot(device, dark, "equalizer-presets", playing(), EqOpen.Presets)
    private fun band(device: String, dark: Boolean) = shoot(device, dark, "equalizer-band", playing(), EqOpen.Band(2))
    private fun saveAs(device: String, dark: Boolean) = shoot(device, dark, "equalizer-save-as", playing(), EqOpen.SaveAs)
    private fun delete(device: String, dark: Boolean) = shoot(device, dark, "equalizer-delete", playing(), EqOpen.Delete)

    private fun font130(device: String, dark: Boolean) {
        RuntimeEnvironment.setFontScale(1.3f)
        shoot(device, dark, "font130-equalizer", playing())
    }

    @Test @Config(qualifiers = ThemeLabTest.S24) fun equalizer_s24_dark() = main("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun equalizer_s24_light() = main("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun equalizer_m21_dark() = main("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun equalizer_m21_light() = main("m21", false)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun off_s24_dark() = off("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun off_s24_light() = off("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun off_m21_dark() = off("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun off_m21_light() = off("m21", false)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun edited_s24_dark() = edited("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun edited_s24_light() = edited("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun edited_m21_dark() = edited("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun edited_m21_light() = edited("m21", false)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun presets_s24_dark() = presets("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun presets_s24_light() = presets("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun presets_m21_dark() = presets("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun presets_m21_light() = presets("m21", false)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun band_s24_dark() = band("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun band_s24_light() = band("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun band_m21_dark() = band("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun band_m21_light() = band("m21", false)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun save_as_s24_dark() = saveAs("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun save_as_s24_light() = saveAs("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun save_as_m21_dark() = saveAs("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun save_as_m21_light() = saveAs("m21", false)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun delete_s24_dark() = delete("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun delete_s24_light() = delete("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun delete_m21_dark() = delete("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun delete_m21_light() = delete("m21", false)

    @Test @Config(qualifiers = ThemeLabTest.S24) fun font130_s24_dark() = font130("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun font130_s24_light() = font130("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun font130_m21_dark() = font130("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun font130_m21_light() = font130("m21", false)
}

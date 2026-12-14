package com.mpaulrenlund.audiofool.theme

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.mpaulrenlund.audiofool.core.history.HistoryPeriod
import com.mpaulrenlund.audiofool.history.HistoryState
import com.mpaulrenlund.audiofool.ui.HistoryActions
import com.mpaulrenlund.audiofool.ui.ListeningHistoryScreen
import com.mpaulrenlund.audiofool.ui.LocalBarInsets
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ThemeLab's pictures of Listening History's Year menu open (spec 4.7, 2026-12-14): over
 * a year chosen (2021 checked), and over Last Year's slot (its year checked). The menu is
 * a popup, a window of its own, so the whole screen is captured, once per test.
 */
@OptIn(ExperimentalRoborazziApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeLabListeningHistoryTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val app get() = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val tokens by lazy { AppTokens.get(app.assets) }

    private fun shoot(device: String, dark: Boolean, name: String, state: HistoryState) {
        compose.setContent {
            AudioFoolTheme(AppTheme(dark, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp)) {
                    ListeningHistoryScreen(
                        state, ThemeLabFixtures.synced, HistoryActions(),
                        nowMs = ThemeLabFixtures.historyNowMs, zone = ThemeLabFixtures.historyZone, yearMenuForPictures = true,
                    )
                }
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("screenshots/$device-${if (dark) "dark" else "light"}-$name.png")
    }

    private fun year(device: String, dark: Boolean) = shoot(device, dark, "listening-history-year-menu", ThemeLabFixtures.history(year = 2021))
    private fun lastYear(device: String, dark: Boolean) = shoot(device, dark, "listening-history-year-menu-last-year", ThemeLabFixtures.history(HistoryPeriod.LastYear))

    @Test @Config(qualifiers = ThemeLabTest.S24) fun year_s24_dark() = year("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun year_s24_light() = year("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun year_m21_dark() = year("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun year_m21_light() = year("m21", false)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun last_year_s24_dark() = lastYear("s24", true)
    @Test @Config(qualifiers = ThemeLabTest.S24) fun last_year_s24_light() = lastYear("s24", false)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun last_year_m21_dark() = lastYear("m21", true)
    @Test @Config(qualifiers = ThemeLabTest.M21) fun last_year_m21_light() = lastYear("m21", false)
}

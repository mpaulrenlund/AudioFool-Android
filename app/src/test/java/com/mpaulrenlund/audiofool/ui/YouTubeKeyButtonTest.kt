package com.mpaulrenlund.audiofool.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mpaulrenlund.audiofool.theme.AppTheme
import com.mpaulrenlund.audiofool.theme.AppTokens
import com.mpaulrenlund.audiofool.theme.AudioFoolTheme
import com.mpaulrenlund.audiofool.theme.ThemeLabTest
import com.mpaulrenlund.audiofool.youtube.YouTubeSetup
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * The YouTube panel's Save (spec 4.5, 2026-12-09), as History Sync's Save and Sync: it
 * can't be pressed until the key is typed, and not while YouTube is being asked.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = ThemeLabTest.M21)
class YouTubeKeyButtonTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val tokens by lazy { AppTokens.get(ApplicationProvider.getApplicationContext<android.app.Application>().assets) }

    private var saved: String? = null

    private fun show(status: YouTubeSetup.Status) {
        compose.setContent {
            AudioFoolTheme(AppTheme(true, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp)) {
                    SettingsScreen(
                        folders = emptyList(),
                        actions = SettingsActions(),
                        youtube = status,
                        youtubeActions = YouTubeActions(save = { saved = it }),
                    )
                }
            }
        }
    }

    @Test fun save_can_be_pressed_once_the_key_is_typed() {
        show(YouTubeSetup.Status(settingUp = true))
        val save = compose.onNodeWithText("Save")
        save.assertHasNoClickAction()

        compose.onNode(hasSetTextAction()).performTextInput(" AIzaKey ")
        save.assertHasClickAction().performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("AIzaKey", saved)
    }

    @Test fun save_cannot_be_pressed_while_youtube_is_asked() {
        show(YouTubeSetup.Status(settingUp = true, checking = true))
        compose.onNode(hasSetTextAction()).performTextInput("AIzaKey")
        compose.onNodeWithText("Save").assertHasNoClickAction()
        compose.onNodeWithText("Checking…").assertExists()
        assertNull(saved)
    }

    @Test fun not_set_up_says_so() {
        show(YouTubeSetup.Status())
        compose.onNodeWithText(YOUTUBE_OFF).assertExists()
    }

    @Test fun set_up_offers_remove_key() {
        show(YouTubeSetup.Status(setUp = true))
        compose.onNodeWithText(YOUTUBE_ON).assertExists()
        compose.onNodeWithText("Remove Key").assertHasClickAction()
    }
}

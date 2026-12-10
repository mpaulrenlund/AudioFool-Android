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
import com.mpaulrenlund.audiofool.history.Listens
import com.mpaulrenlund.audiofool.theme.AppTheme
import com.mpaulrenlund.audiofool.theme.AppTokens
import com.mpaulrenlund.audiofool.theme.AudioFoolTheme
import com.mpaulrenlund.audiofool.theme.ThemeLabTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * History Sync's Save and Sync (spec 4.5, 2026-12-02; Last.fm's Connect before it, the
 * UI/UX review of 2026-11-22, finding 7): it can't be pressed, and is drawn faded (the
 * pictures), until the repository and the token are both filled in, and while the first
 * sync with them runs.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = ThemeLabTest.M21)
class HistorySyncButtonTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val tokens by lazy { AppTokens.get(ApplicationProvider.getApplicationContext<android.app.Application>().assets) }

    private var sent: Pair<String, String>? = null

    private fun show(status: Listens.SyncStatus) {
        compose.setContent {
            AudioFoolTheme(AppTheme(true, tokens)) {
                CompositionLocalProvider(LocalBarInsets provides WindowInsets(top = 28.dp, bottom = 20.dp)) {
                    SettingsScreen(
                        folders = emptyList(),
                        actions = SettingsActions(),
                        sync = status,
                        syncActions = HistorySyncActions(saveAndSync = { repo, token -> sent = repo to token }),
                    )
                }
            }
        }
    }

    @Test fun save_can_be_pressed_once_both_fields_are_filled() {
        show(Listens.SyncStatus(settingUp = true))
        val save = compose.onNodeWithText("Save and Sync")
        save.assertHasNoClickAction()

        val fields = compose.onAllNodes(hasSetTextAction())
        fields[0].performTextInput("me/listens")
        save.assertHasNoClickAction()
        fields[1].performTextInput("github_pat_x")
        // The form ends below the M21's screen: scrolled to, as a finger would.
        save.assertHasClickAction().performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("me/listens" to "github_pat_x", sent)
    }

    @Test fun save_cannot_be_pressed_while_the_first_sync_runs() {
        show(Listens.SyncStatus(settingUp = true, sending = true, repo = "me/listens"))
        compose.onAllNodes(hasSetTextAction())[1].performTextInput("github_pat_x")
        compose.onNodeWithText("Save and Sync").assertHasNoClickAction()
        assertNull(sent)
    }
}

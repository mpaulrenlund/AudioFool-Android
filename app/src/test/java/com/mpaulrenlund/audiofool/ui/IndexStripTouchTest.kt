package com.mpaulrenlund.audiofool.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mpaulrenlund.audiofool.core.library.ScrollIndex
import com.mpaulrenlund.audiofool.theme.AppTheme
import com.mpaulrenlund.audiofool.theme.AppTokens
import com.mpaulrenlund.audiofool.theme.AudioFoolTheme
import com.mpaulrenlund.audiofool.theme.ThemeLabTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * The index strip under a finger while the library changes (2026-12-10): a scan can bring a
 * new library, and a new index with it, at any moment. The touch went on being keyed to the
 * old index: it ended without clearing the bubble, which stayed on screen after the finger
 * left, or (with fewer labels) asked for a label the new index didn't have.
 */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = ThemeLabTest.S24)
class IndexStripTouchTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val tokens by lazy { AppTokens.get(ApplicationProvider.getApplicationContext<android.app.Application>().assets) }
    private val alphabet = ('A'..'Z').map { it.toString() }
    private val rows = alphabet.flatMap { letter -> (1..10).map { "$letter row $it" } }
    private var index by mutableStateOf(indexOf(alphabet))

    private fun indexOf(letters: List<String>) = ScrollIndex(letters.mapIndexed { i, l -> ScrollIndex.Section(l, i * 10) })

    private fun show() {
        compose.setContent {
            AudioFoolTheme(AppTheme(true, tokens)) {
                val list = rememberLazyListState()
                Box(Modifier.fillMaxSize()) {
                    LazyColumn(Modifier.fillMaxSize(), state = list) { items(rows) { BasicText(it) } }
                    IndexStrip(index, list)
                }
            }
        }
        compose.waitForIdle()
    }

    /** The label the bubble shows, or null: a label written twice, once on the strip and once in the bubble. */
    private fun bubble(): String? = index.sections.map { it.label }.singleOrNull { compose.onAllNodes(hasText(it)).fetchSemanticsNodes().size == 2 }

    private fun touchStrip(atHeight: Float) {
        compose.onRoot().performTouchInput { down(Offset(width - 4f, height * atHeight)) }
        compose.waitForIdle()
    }

    @Test fun a_finger_on_the_strip_shows_the_bubble_until_it_lifts() {
        show()
        touchStrip(0.5f)
        assertNotNull(bubble(), "a bubble under the finger")
        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
        assertNull(bubble(), "no bubble after the finger lifts")
    }

    @Test fun a_new_library_mid_touch_keeps_the_touch_and_its_bubble_goes_when_the_finger_lifts() {
        show()
        touchStrip(0.9f)
        assertNotNull(bubble(), "a bubble near the end of the alphabet")
        // A scan delivers a library with three letters while the finger is still down.
        index = indexOf(listOf("A", "B", "C"))
        compose.waitForIdle()
        assertEquals("C", bubble(), "the held label read within the new labels: the last")
        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
        assertNull(bubble(), "no bubble left behind")
    }
}

package com.mpaulrenlund.audiofool.theme

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.max
import kotlin.math.min
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * UI/UX review finding 4 (2026-12-10): what sits straight on the window reads at WCAG AA,
 * 4.5:1 for text, in both themes; the cover's colour too, whatever the cover's hue.
 * The `onWindow` colours are in `mobile-tokens.json`.
 */
@RunWith(AndroidJUnit4::class)
class OnWindowContrastTest {
    private val tokens = AppTokens.get(ApplicationProvider.getApplicationContext<Application>().assets)
    private val themes = listOf(AppTheme(false, tokens), AppTheme(true, tokens))

    private fun contrast(a: Color, b: Color): Double {
        val x = a.luminance().toDouble()
        val y = b.luminance().toDouble()
        return (max(x, y) + 0.05) / (min(x, y) + 0.05)
    }

    /** Every hue at 5° steps, at three saturations and three brightnesses, and the greys. */
    private val covers: List<Int> = buildList {
        for (hue in 0 until 360 step 5) for (s in listOf(0.3f, 0.6f, 1f)) for (v in listOf(0.3f, 0.6f, 1f)) {
            add(java.awt.Color.HSBtoRGB(hue / 360f, s, v))
        }
        for (v in 0..10) add(java.awt.Color.HSBtoRGB(0f, 0f, v / 10f))
    }

    @Test
    fun the_on_window_colours_read_on_the_window() {
        for (t in themes) {
            val window = t.color("color.window.bg")
            for (name in listOf("playback", "blue", "muted")) {
                val c = contrast(t.mobileColor("color.onWindow.$name"), window)
                assertTrue(c >= 4.5, "${t.name}: onWindow.$name is $c:1 on the window")
            }
        }
    }

    @Test
    fun dark_keeps_the_desktops_own_colours() {
        val dark = AppTheme(true, tokens)
        assertEquals(dark.color("color.accent.playback"), dark.mobileColor("color.onWindow.playback"))
        assertEquals(dark.color("color.accent.blue"), dark.mobileColor("color.onWindow.blue"))
        assertEquals(dark.color("color.text.muted"), dark.mobileColor("color.onWindow.muted"))
    }

    @Test
    fun any_covers_colour_reads_on_the_window() {
        for (t in themes) {
            val window = t.color("color.window.bg")
            val worst = covers.minOf { contrast(t.coverAccentOnWindow(it).toCompose(), window) }
            assertTrue(worst >= 4.5, "${t.name}: the lowest cover colour is $worst:1 on the window")
        }
    }

    @Test
    fun on_light_the_seekbars_played_part_stands_out_from_the_rest() {
        val light = AppTheme(false, tokens)
        val rest = light.color("color.slider.track")
        val worst = covers.minOf { contrast(light.coverAccentOnWindow(it).toCompose(), rest) }
        assertTrue(worst >= 3.0, "the lowest played part is $worst:1 against the rest")
        assertTrue(contrast(light.mobileColor("color.onWindow.playback"), rest) >= 3.0)
    }
}

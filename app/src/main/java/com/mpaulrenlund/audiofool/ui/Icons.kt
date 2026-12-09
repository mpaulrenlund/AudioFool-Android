package com.mpaulrenlund.audiofool.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * The mockups' icons (design/mockup), drawn on a 24-unit grid with round caps
 * and joins. Each part is stroked, filled, or both, as the mockup's SVG has it.
 * The stroke width is a token (`icon.strokeOn24Grid`, `icon.searchStrokeOn24Grid`,
 * the checkbox's `settings.checkStrokeOn24Grid`) and the colour is applied where
 * the icon is drawn.
 */
class AppIcon(val parts: List<Part>, val viewportWidth: Float = 24f, val viewportHeight: Float = 24f) {
    class Part(val pathData: String, val stroked: Boolean = true, val filled: Boolean = false)

    constructor(vararg parts: Part) : this(parts.toList())

    fun vector(strokeWidth: Double): ImageVector {
        val builder = ImageVector.Builder(
            defaultWidth = viewportWidth.dp,
            defaultHeight = viewportHeight.dp,
            viewportWidth = viewportWidth,
            viewportHeight = viewportHeight,
        )
        for (part in parts) {
            builder.addPath(
                pathData = PathParser().parsePathString(part.pathData).toNodes(),
                fill = if (part.filled) SolidColor(Color.Black) else null,
                stroke = if (part.stroked) SolidColor(Color.Black) else null,
                strokeLineWidth = strokeWidth.toFloat(),
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        return builder.build()
    }
}

object AppIcons {
    private const val HEART_PATH =
        "M12 20.5C12 20.5 3 14.8 3 8.9C3 6 5.2 3.8 7.9 3.8C9.6 3.8 11.1 4.7 12 6.1C12.9 4.7 14.4 3.8 16.1 3.8C18.8 3.8 21 6 21 8.9C21 14.8 12 20.5 12 20.5Z"

    private fun stroked(path: String) = AppIcon(AppIcon.Part(path))

    /** Settings > Appearance, PS2 Dark. */
    val MOON = stroked("M20 14.5A8 8 0 0 1 9.5 4a8 8 0 1 0 10.5 10.5z")

    /** Settings > Appearance, PS1 Light. */
    val SUN = stroked(
        "M8 12a4 4 0 1 0 8 0a4 4 0 1 0 -8 0" +
            "M12 2.5v2M12 19.5v2M4.6 4.6l1.4 1.4M18 18l1.4 1.4M2.5 12h2M19.5 12h2M4.6 19.4L6 18M18 6l1.4-1.4",
    )

    /** Settings > Music folders header. */
    val REFRESH = stroked("M20 12a8 8 0 1 1-2.34-5.66M20 4v5h-5")

    /** The folder checkbox. */
    val CHECK = stroked("M5 12.5l5 5 9-10.5")

    /** The search field and the top bars' search button (`icon.searchStrokeOn24Grid`). */
    val SEARCH = stroked("M4.5 11a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0 -13 0M16 16l4 4")

    /** Search's clear (x) button. */
    val CLEAR = stroked("M7 7l10 10M17 7L7 17")

    /** The Equalizer's − and + (2026-12-08): a step down or up on the preamp and a band's numbers. */
    val MINUS = stroked("M5.5 12h13")
    val PLUS = stroked("M12 5.5v13M5.5 12h13")

    /** The Equalizer's preset row (2026-12-08): a tap opens the presets. */
    val CHEVRON_DOWN = stroked("M6.5 9.5l5.5 5.5 5.5-5.5")

    val PREVIOUS = AppIcon(AppIcon.Part("M6 5v14"), AppIcon.Part("M18 5.5L8.5 12l9.5 6.5z", filled = true))

    val NEXT = AppIcon(AppIcon.Part("M18 5v14"), AppIcon.Part("M6 5.5L15.5 12L6 18.5z", filled = true))

    /** Two rounded bars, filled (the mockup's two `rect`s, rx 1.2). */
    val PAUSE = AppIcon(
        AppIcon.Part(
            "M7.7 5h1.6a1.2 1.2 0 0 1 1.2 1.2v11.6a1.2 1.2 0 0 1 -1.2 1.2h-1.6a1.2 1.2 0 0 1 -1.2 -1.2v-11.6a1.2 1.2 0 0 1 1.2 -1.2z" +
                "M14.7 5h1.6a1.2 1.2 0 0 1 1.2 1.2v11.6a1.2 1.2 0 0 1 -1.2 1.2h-1.6a1.2 1.2 0 0 1 -1.2 -1.2v-11.6a1.2 1.2 0 0 1 1.2 -1.2z",
            stroked = false,
            filled = true,
        ),
    )

    /**
     * Now Playing's heart (2026-11-12, the user's request, in Repeat's place): the
     * desktop's Like column heart (`theme.likeToggle`), outlined, or [HEART_FILLED]
     * while the song is liked.
     */
    val HEART = stroked(HEART_PATH)

    val HEART_FILLED = AppIcon(AppIcon.Part(HEART_PATH, filled = true))

    val SHUFFLE = stroked("M16 3h5v5M4 20L21 3M21 16v5h-5M15 15l6 6M4 4l5 5")

    /** No mockup shows it; the skip buttons' triangle, pointing right and centred. */
    val PLAY = AppIcon(AppIcon.Part("M8 5.5L18 12L8 18.5z", filled = true))

    /**
     * The Album table's now-playing triangle (8 x 10, its own grid): the mockup's
     * `M2.2 1.3v7.4L8.5 5z` in a 7.4-wide viewBox, centred in the 8-wide slot.
     */
    val TRIANGLE = AppIcon(listOf(AppIcon.Part("M0.9 1.3v7.4L7.2 5z", filled = true)), viewportWidth = 8f, viewportHeight = 10f)

    /**
     * Now Playing's Genius button (2026-11-20, the user's picture): a brain, two
     * mirrored halves of four lobes either side of a middle line, each with a fold
     * curling in from its side and one hanging from its top, none touching the line. Redrawn the same day (the user's call):
     * folds from the middle line, one each side at different heights, read as a "$".
     */
    val GENIUS = stroked(
        "M12 4.8C10.8 3.6 8.3 3.6 7.6 5.6C5 5.6 3.4 7.8 4.2 10.2C2.6 11.6 2.8 14.6 5 15.4C5.4 18.4 9.6 20 12 18.6" +
            "M12 4.8C13.2 3.6 15.7 3.6 16.4 5.6C19 5.6 20.6 7.8 19.8 10.2C21.4 11.6 21.2 14.6 19 15.4C18.6 18.4 14.4 20 12 18.6" +
            "M12 4.8V18.6" +
            "M4.2 10.2C5.8 10.6 7.4 11.6 8 13M19.8 10.2C18.2 10.6 16.6 11.6 16 13" +
            "M7.6 5.6C7.4 7 8 8 9.2 8.4M16.4 5.6C16.6 7 16 8 14.8 8.4",
    )

    /**
     * Now Playing's Lyrics button (2026-11-20, the user's picture): two beamed notes
     * over the top-left corner of a page of lines.
     */
    val LYRICS = AppIcon(
        AppIcon.Part("M5.2 10V4.2l5-1.2V9M13 6H19a1 1 0 0 1 1 1v13a1 1 0 0 1 -1 1H9a1 1 0 0 1 -1 -1v-6M14 10h3M14 13.5h3M11 17h6"),
        // The heads filled only: stroked too, they ran into the page at the M21's size.
        AppIcon.Part("M1.7 10a1.75 1.75 0 1 0 3.5 0a1.75 1.75 0 1 0 -3.5 0M6.7 9a1.75 1.75 0 1 0 3.5 0a1.75 1.75 0 1 0 -3.5 0", stroked = false, filled = true),
    )

    /**
     * The no-art placeholder (spec 2: the desktop's music note, `albums.placeholderIconSize`).
     * The desktop draws Fluent's MusicNote2 outline; this is the same two beamed
     * notes in this app's stroked style.
     */
    val MUSIC_NOTE = stroked("M9 17.5V6l10.5-2.5v12M4 17.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0M14.5 15.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0 -5 0")

    // The audio path panel's steps (spec 6.5, 2026-11-23): drawn for it in this set's stroked
    // style, in place of Poweramp's format and Android logos. The Track step uses MUSIC_NOTE.

    /** The decoder: a chip with two pins on each side. */
    val CHIP = stroked("M7 7h10v10H7zM10 4v3M14 4v3M10 17v3M14 17v3M4 10h3M4 14h3M17 10h3M17 14h3")

    /** Effects: three sliders, their knobs at different places. */
    val SLIDERS = stroked(
        "M4 6h9M17 6h3M13 6a2 2 0 1 0 4 0a2 2 0 1 0 -4 0" +
            "M4 12h3M11 12h9M7 12a2 2 0 1 0 4 0a2 2 0 1 0 -4 0" +
            "M4 18h11M19 18h1M15 18a2 2 0 1 0 4 0a2 2 0 1 0 -4 0",
    )

    /** Volume: a round knob with a notch at its rim, three marks round its top. */
    val KNOB = stroked("M5.5 13.5a6.5 6.5 0 1 0 13 0a6.5 6.5 0 1 0 -13 0M8.9 10.4l1.8 1.8M12 3v1.6M4.6 6.1l1.1 1.1M19.4 6.1l-1.1 1.1")

    /** The output: an arrow leaving a box. */
    val OUTPUT = stroked("M14 4h6v6M20 4l-8.5 8.5M18 13.5V19a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V7a1 1 0 0 1 1-1h5.5")

    /** The device, the phone's speaker: a speaker with two waves. */
    val SPEAKER = stroked("M4 9.5h3.5L12 5.5v13l-4.5-4H4zM15.5 9a4 4 0 0 1 0 6M18.2 6.5a7.5 7.5 0 0 1 0 11")

    /** The device, a headphone jack or a USB DAC: headphones. */
    val HEADPHONES = stroked(
        "M4 16v-4a8 8 0 0 1 16 0v4" +
            "M4 14.5h2.5a1 1 0 0 1 1 1V19a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1z" +
            "M20 14.5h-2.5a1 1 0 0 0-1 1V19a1 1 0 0 0 1 1H19a1 1 0 0 0 1-1z",
    )

    /** The device, over Bluetooth: its rune. */
    val BLUETOOTH = stroked("M7 7.5l10 9-5 4.5V3l5 4.5-10 9")
}

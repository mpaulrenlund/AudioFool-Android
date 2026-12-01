package com.mpaulrenlund.audiofool.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.mpaulrenlund.audiofool.core.playback.AudioPath
import com.mpaulrenlund.audiofool.core.playback.AudioPathFacts
import com.mpaulrenlund.audiofool.core.playback.OutputRoute
import com.mpaulrenlund.audiofool.core.playback.PathStep
import com.mpaulrenlund.audiofool.core.playback.PathStepKind
import com.mpaulrenlund.audiofool.theme.LocalAppTheme
import kotlin.math.roundToInt

/**
 * The audio path panel (spec 6.5; 2026-11-23, the user's request: "when I tap the
 * output audio info text, we can display the audio path like PowerAmp does"). A tap
 * on Now Playing's output readout opens it, from the cover's top to the bottom of the
 * seekbar's times, as wide as the seekbar, on the menus' surface ([MenuSurface]).
 * "Audio Path", then the steps core [AudioPath] gives, top to bottom, each with its
 * icon and a line with an arrow down to the next (Poweramp's layout), and at the end
 * the sentence on what happened to the music. It follows the song and the output
 * while open (it reads [facts] as they change), scrolls inside itself where it
 * doesn't fit (the M21), and system back or a tap outside closes it.
 *
 * [scrollForPictures] is ThemeLab's: where the panel is scrolled to (`Int.MAX_VALUE`, its end).
 */
@Composable
internal fun AudioPathPanel(facts: AudioPathFacts, width: Dp, height: Dp, scrollForPictures: Int = 0) {
    val t = LocalAppTheme.current
    MenuSurface(width, height) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState(scrollForPictures))
                .padding(t.dp("audioPath.padding")),
        ) {
            Line(
                "Audio Path",
                t.text("audioPath.headerSize", "color.text.heading", weight = t.number("audioPath.headerWeight").toInt()),
                Modifier.semantics { heading() },
            )
            Spacer(Modifier.height(t.dp("audioPath.headerToSteps")))
            val steps = AudioPath.steps(facts)
            steps.forEachIndexed { i, step -> StepRow(step, facts.route, last = i == steps.lastIndex) }
            AudioPath.verdict(facts)?.let {
                Line(
                    it,
                    t.text("audioPath.verdictSize", "color.text.heading", weight = t.number("audioPath.verdictWeight").toInt()),
                    Modifier.padding(start = t.dp("audioPath.iconColumn") + t.dp("audioPath.iconToText"), top = t.dp("audioPath.verdictTop")),
                    maxLines = 3,
                )
            }
        }
    }
}

/** One step: its icon over the line down to the next step's, and its title over its lines. */
@Composable
private fun StepRow(step: PathStep, route: OutputRoute, last: Boolean) {
    val t = LocalAppTheme.current
    // As tall as the text, so the line beside it reaches the next step's icon.
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.width(t.dp("audioPath.iconColumn")).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(iconOf(step.kind, route), t.dp("audioPath.icon"), "color.control.iconNeutral")
            if (!last) Connector(Modifier.weight(1f).fillMaxWidth())
        }
        Spacer(Modifier.width(t.dp("audioPath.iconToText")))
        Column(Modifier.weight(1f).padding(bottom = if (last) 0.dp else t.dp("audioPath.stepGap"))) {
            Line(step.title, t.text("audioPath.titleSize", "color.text.heading", weight = t.number("audioPath.titleWeight").toInt()))
            Spacer(Modifier.height(t.dp("audioPath.lineTop")))
            for (line in step.lines) Line(line, t.text("audioPath.lineSize", "color.text.primary"), maxLines = 2)
        }
    }
}

/** The line from one step's icon down to the next one's, ending in an arrowhead, in `text.muted`. */
@Composable
private fun Connector(modifier: Modifier) {
    val t = LocalAppTheme.current
    val color = t.color("color.text.muted")
    val width = t.dp("audioPath.connectorWidth")
    val gap = t.dp("audioPath.connectorGap")
    val head = t.dp("audioPath.arrowHead")
    Canvas(modifier) {
        val x = size.width / 2
        val top = gap.toPx()
        val bottom = size.height - gap.toPx()
        if (bottom - top < head.toPx() * 2) return@Canvas
        val stroke = width.toPx()
        drawLine(color, Offset(x, top), Offset(x, bottom), stroke, StrokeCap.Round)
        val h = head.toPx()
        drawLine(color, Offset(x - h, bottom - h), Offset(x, bottom), stroke, StrokeCap.Round)
        drawLine(color, Offset(x + h, bottom - h), Offset(x, bottom), stroke, StrokeCap.Round)
    }
}

/** Each step's icon; the device's by the route: the speaker, headphones (a jack or a USB DAC) or Bluetooth. */
private fun iconOf(kind: PathStepKind, route: OutputRoute): AppIcon = when (kind) {
    PathStepKind.Track -> AppIcons.MUSIC_NOTE
    PathStepKind.Decoder -> AppIcons.CHIP
    PathStepKind.Effects -> AppIcons.SLIDERS
    PathStepKind.Volume -> AppIcons.KNOB
    PathStepKind.Output -> AppIcons.OUTPUT
    PathStepKind.Device -> when (route) {
        OutputRoute.Usb, OutputRoute.Headphones -> AppIcons.HEADPHONES
        OutputRoute.Bluetooth -> AppIcons.BLUETOOTH
        OutputRoute.Speaker, OutputRoute.Other -> AppIcons.SPEAKER
    }
}

/**
 * The panel as a popup (a window of its own, as the cover menu is, so back and a tap
 * outside close it): from [top], the cover's top in the window, down to the bottom of
 * [seekBounds] (the quality line, seekbar and times, with [padX] each side), as wide
 * as the seekbar.
 */
@Composable
internal fun AudioPathPopup(facts: AudioPathFacts, top: Float, seekBounds: Rect, padX: Dp, scrollForPictures: Int, onClose: () -> Unit) {
    val density = LocalDensity.current
    val room = with(density) { menuShadowRoom().roundToPx() }
    val pad = with(density) { padX.toPx() }
    val left = seekBounds.left + pad
    val width = with(density) { (seekBounds.width - pad * 2).toDp() }
    val height = with(density) { (seekBounds.bottom - top).toDp() }
    val position = remember(left, top, room) { AtWindowPoint(IntOffset(left.roundToInt() - room, top.roundToInt() - room)) }
    Popup(popupPositionProvider = position, onDismissRequest = onClose, properties = PopupProperties(focusable = true)) {
        AudioPathPanel(facts, width, height, scrollForPictures)
    }
}

/** The panel's popup at [topLeft] in the window (its shadow's room already taken off). */
internal class AtWindowPoint(private val topLeft: IntOffset) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset = topLeft
}

package com.mpaulrenlund.audiofool.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.mpaulrenlund.audiofool.core.equalizer.EqBand
import com.mpaulrenlund.audiofool.core.equalizer.EqEdit
import com.mpaulrenlund.audiofool.core.equalizer.EqFilterKind
import com.mpaulrenlund.audiofool.core.equalizer.EqGraph
import com.mpaulrenlund.audiofool.core.equalizer.EqPreset
import com.mpaulrenlund.audiofool.core.equalizer.EqWidth
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.theme.LocalAppTheme
import com.mpaulrenlund.audiofool.theme.toCompose
import com.mpaulrenlund.audiofool.theme.tokenSurface
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/** What the Equalizer screen shows: the model's state ([com.mpaulrenlund.audiofool.equalizer.Equalizer]), or ThemeLab's. */
class EqualizerView(
    val on: Boolean,
    /** The preset in use, edits and all. */
    val preset: EqPreset,
    /** True while [preset] differs from its saved file, or was never saved. */
    val edited: Boolean,
    /** Every saved preset's name, A to Z. */
    val presets: List<String>,
    /** The saved preset in use, or null for one never saved. */
    val source: String?,
    /** A line after an import or an export, or null. */
    val note: String? = null,
)

/** What the Equalizer screen can ask for. A name problem comes back as words, null when it went through. */
class EqualizerActions(
    val turn: (Boolean) -> Unit = {},
    val choose: (String) -> Unit = {},
    val edit: (EqPreset) -> Unit = {},
    val save: () -> Unit = {},
    val saveAs: (String) -> String? = { null },
    val rename: (String) -> String? = { null },
    val delete: () -> Unit = {},
    /** Opens Android's file picker for a `.peace` or AutoEq file. */
    val import: () -> Unit = {},
    /** Opens Android's save dialog for the preset in use as a `.peace` file. */
    val export: () -> Unit = {},
    val nameProblem: (name: String, renaming: Boolean) -> String? = { _, _ -> null },
)

/** A box open over the screen: the preset menu, one band's box, or a prompt. ThemeLab opens one for its pictures. */
sealed interface EqOpen {
    data object Presets : EqOpen
    data class Band(val index: Int) : EqOpen
    data object SaveAs : EqOpen
    data object Rename : EqOpen
    data object Delete : EqOpen
}

/**
 * The Equalizer screen (spec 6.7; 2026-12-08, the user's request: "an EQ into
 * AudioFool-Android … mimicking a lot of the same features as Peace APO. 12 or 13 band eq.
 * Pre-amp gain setting. Saving presets"; layout A of two mock-ups, the user's pick: Peace's
 * sliders under the response curve). Opened from Now Playing's EQ button, under Shuffle
 * (the cover menu's Equalizer row until later that day); system back closes it.
 *
 * Top to bottom: the title and the On/Off chip; the preset (a tap opens the presets and Save
 * As, Rename, Delete, Import and Export) with the preamp under it; the response curve, as
 * the desktop's EQ panel draws it, in the seekbar's colour ([curveTrack]'s cover); a slider
 * for each band, Peace's, with its gain over it and its frequency under it (a tap on the
 * frequency opens the band's box: frequency, gain and Q, each with − and +); then Flatten,
 * Prevent Clipping and Save. Every change is heard at once and kept; Save writes it to the
 * preset's file. Where the screen is too short (the M21 at a large font) it scrolls, the
 * sliders never shorter than `equalizer.minBankHeight`.
 */
@Composable
fun EqualizerScreen(view: EqualizerView, actions: EqualizerActions, curveTrack: Track? = null, openForPictures: EqOpen? = null) {
    val t = LocalAppTheme.current
    var open by remember { mutableStateOf(openForPictures) }
    val main = if (curveTrack != null) rememberCoverColor(curveTrack) else null
    val curve = remember(t, main) { main?.let { t.coverAccent(it).toCompose() } } ?: t.color("color.accent.playback")
    val preset = view.preset

    ScreenFrame(
        topBar = {
            TopBar(t.dp("topBar.paddingStart"), t.dp("topBar.paddingStart"), t.dp("topBar.gap")) {
                Line("Equalizer", t.text("topBar.titleSize", "color.text.heading", weight = t.number("topBar.titleWeight").toInt()), Modifier.weight(1f))
                OnOffChip(view.on) { actions.turn(!view.on) }
            }
        },
    ) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val viewport = maxHeight
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                FillToHeight(
                    viewport,
                    t.dp("equalizer.minBankHeight"),
                    top = {
                        Column {
                            PresetPanel(view, actions, open == EqOpen.Presets, onOpen = { open = it })
                            GraphPanel(preset, curve)
                        }
                    },
                    middle = {
                        BandsPanel(preset, actions.edit, openBand = (open as? EqOpen.Band)?.index, onOpen = { open = it })
                    },
                    bottom = { ButtonRow(view, actions) },
                )
            }
        }
    }

    when (val now = open) {
        EqOpen.SaveAs -> NamePrompt("Save As", view.preset.name, renaming = false, actions, onClose = { open = null }) { actions.saveAs(it) }
        EqOpen.Rename -> NamePrompt("Rename", view.source ?: view.preset.name, renaming = true, actions, onClose = { open = null }) { actions.rename(it) }
        EqOpen.Delete -> DeletePrompt(view.source ?: view.preset.name, onDelete = {
            open = null
            actions.delete()
        }, onCancel = { open = null })
        else -> Unit
    }
}

/**
 * The top part, the middle and the bottom, the middle taking what [viewport] leaves of the
 * height and never less than [minMiddle], so the sliders fill a tall screen and the whole
 * scrolls on a short one.
 */
@Composable
private fun FillToHeight(viewport: Dp, minMiddle: Dp, top: @Composable () -> Unit, middle: @Composable () -> Unit, bottom: @Composable () -> Unit) {
    val density = LocalDensity.current
    val viewportPx = with(density) { viewport.roundToPx() }
    val minPx = with(density) { minMiddle.roundToPx() }
    Layout(contents = listOf(top, middle, bottom)) { (tops, middles, bottoms), constraints ->
        val width = constraints.maxWidth
        val loose = Constraints(maxWidth = width)
        val topPlaced = tops.map { it.measure(loose) }
        val bottomPlaced = bottoms.map { it.measure(loose) }
        val topHeight = topPlaced.sumOf { it.height }
        val bottomHeight = bottomPlaced.sumOf { it.height }
        val middleHeight = max(minPx, viewportPx - topHeight - bottomHeight)
        val middlePlaced = middles.map { it.measure(Constraints.fixed(width, middleHeight)) }
        layout(width, topHeight + middleHeight + bottomHeight) {
            var y = 0
            for (p in topPlaced) { p.place(0, y); y += p.height }
            for (p in middlePlaced) { p.place(0, y); y += p.height }
            for (p in bottomPlaced) { p.place(0, y); y += p.height }
        }
    }
}

/** On or Off, as Settings' Bit-Perfect chip: the desktop's EQ dot (`status.eqOn` / `status.eqOff`) and the word. */
@Composable
private fun OnOffChip(on: Boolean, toggle: () -> Unit) {
    Box(
        Modifier.semantics(mergeDescendants = true) {
            contentDescription = "Equalizer"
            role = Role.Switch
            toggleableState = ToggleableState(on)
            stateDescription = if (on) "On" else "Off"
        },
    ) {
        Chip(onClick = toggle) {
            StatusDot(if (on) "color.status.eqOn" else "color.status.eqOff")
            ChipText(if (on) "On" else "Off", Modifier.widthIn(min = chipTextWidth("On", "Off")))
        }
    }
}

// ---- the preset and the preamp ----

@Composable
private fun PresetPanel(view: EqualizerView, actions: EqualizerActions, menuOpen: Boolean, onOpen: (EqOpen?) -> Unit) {
    val t = LocalAppTheme.current
    PanelSurface {
        Box {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(t.dp("equalizer.rowHeight"))
                    .tappable(RoundedCornerShape(t.radius("radius.row")), "Presets") { onOpen(EqOpen.Presets) }
                    .padding(horizontal = t.dp("equalizer.paddingX")),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(t.dp("settings.dotGap")),
            ) {
                // The name has the whole row but for "Edited" and the chevron, which stays at the end.
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.dp("settings.dotGap"))) {
                    Line(view.preset.name, t.text("equalizer.nameSize", "color.text.primary", weight = t.number("equalizer.nameWeight").toInt()), Modifier.weight(1f, fill = false))
                    if (view.edited) Line("Edited", t.text("equalizer.editedSize", "color.text.muted"))
                }
                Icon(AppIcons.CHEVRON_DOWN, t.dp("equalizer.chevron"), "color.text.muted")
            }
            if (menuOpen) PresetMenu(view, actions, onOpen)
        }
        view.note?.let { note ->
            BasicText(
                note,
                Modifier.padding(start = t.dp("equalizer.paddingX"), end = t.dp("equalizer.paddingX"), bottom = t.dp("settings.rowPaddingY")),
                t.text("equalizer.noteSize", "color.text.secondary"),
            )
        }
        Divider(t)
        PreampRow(view.preset, actions.edit)
    }
}

/** The presets, the one in use checked (a choice: `control.iconNeutral`), then what can be done with it. */
@Composable
private fun PresetMenu(view: EqualizerView, actions: EqualizerActions, onOpen: (EqOpen?) -> Unit) {
    val t = LocalAppTheme.current
    val density = LocalDensity.current
    val below = with(density) { (t.dp("equalizer.rowHeight") - menuShadowRoom()).roundToPx() }
    val left = with(density) { (t.dp("equalizer.paddingX") - menuShadowRoom()).roundToPx() }
    Popup(alignment = Alignment.TopStart, offset = IntOffset(left, below), onDismissRequest = { onOpen(null) }, properties = PopupProperties(focusable = true)) {
        MenuSurface(t.dp("equalizer.menuWidth")) {
            Column(Modifier.heightIn(max = t.dp("equalizer.menuWidth") * 2).verticalScroll(rememberScrollState())) {
                for (name in view.presets) {
                    MenuCheckRow(name, checked = name.equals(view.source, ignoreCase = true), checkColorPath = "color.control.iconNeutral", onClick = {
                        onOpen(null)
                        actions.choose(name)
                    })
                }
                if (view.presets.isNotEmpty()) Divider(t)
                MenuRow("Save As…") { onOpen(EqOpen.SaveAs) }
                MenuRow("Rename…") { onOpen(EqOpen.Rename) }
                MenuRow("Delete…", onClick = if (view.source != null) ({ onOpen(EqOpen.Delete) }) else null)
                MenuRow("Import…") {
                    onOpen(null)
                    actions.import()
                }
                MenuRow("Export…") {
                    onOpen(null)
                    actions.export()
                }
            }
        }
    }
}

/** "Preamp", − and + a tenth of a dB, the value; the slider under them. */
@Composable
private fun PreampRow(preset: EqPreset, edit: (EqPreset) -> Unit) {
    val t = LocalAppTheme.current
    val current by rememberUpdatedState(preset)
    Column(Modifier.padding(horizontal = t.dp("equalizer.paddingX")).padding(bottom = t.dp("settings.rowPaddingY"))) {
        Row(Modifier.fillMaxWidth().height(t.dp("equalizer.preampRowHeight")), verticalAlignment = Alignment.CenterVertically) {
            Line("Preamp", t.text("equalizer.labelSize", "color.text.primary"), Modifier.weight(1f))
            StepButton(AppIcons.MINUS, "Preamp down") { edit(EqEdit.withPreamp(current, current.preampDb - EqEdit.DB_STEP)) }
            BasicText(
                dbText(preset.preampDb, signed = true) + " dB",
                Modifier.width(t.dp("equalizer.valueWidth")),
                t.text("equalizer.valueSize", "color.text.primary").copy(textAlign = TextAlign.Center),
            )
            StepButton(AppIcons.PLUS, "Preamp up") { edit(EqEdit.withPreamp(current, current.preampDb + EqEdit.DB_STEP)) }
        }
        HorizontalDbSlider(preset.preampDb, "Preamp") { edit(EqEdit.withPreamp(current, it)) }
    }
}

// ---- the curve ----

/** The bands' response, as the desktop's EQ panel draws it: preamp left out, ±15 dB (more if the curve needs), the seekbar's colour. */
@Composable
private fun GraphPanel(preset: EqPreset, curveColor: Color) {
    val t = LocalAppTheme.current
    val graph = remember(preset) { runCatching { EqGraph.forPreset(preset) }.getOrNull() }
    val range = graph?.let { max(EqEdit.SLIDER_DB, if (it.rangeDb > EqEdit.SLIDER_DB) it.rangeDb else 0.0) } ?: EqEdit.SLIDER_DB
    val measurer = rememberTextMeasurer()
    val axisStyle = t.text("equalizer.axisSize", "color.text.muted")
    val divider = t.color("color.panel.divider")
    val zero = t.color("color.panel.border")
    val density = LocalDensity.current
    val inset = with(density) { t.dp("equalizer.graphInsetY").toPx() }
    val axisWidth = with(density) { t.dp("equalizer.axisWidth").toPx() }
    val axisGap = with(density) { t.dp("equalizer.axisGap").toPx() }
    val thickness = with(density) { t.dp("equalizer.curveThickness").toPx() }
    val dot = with(density) { t.dp("equalizer.dotRadius").toPx() }
    val line = with(density) { t.dp("borderWidth").toPx() }
    val dash = with(density) { floatArrayOf(t.dp("equalizer.gridDash").toPx(), t.dp("equalizer.gridGap").toPx()) }
    val labels = listOf("+" + range.roundToInt(), "0", "−" + range.roundToInt())
    PanelSurface {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(t.dp("equalizer.graphHeight"))
                .padding(horizontal = t.dp("equalizer.paddingX"))
                .semantics { contentDescription = graph?.automationText ?: "Equalizer" },
        ) {
            val left = axisWidth + axisGap
            val width = size.width - left
            val top = inset
            val bottom = size.height - inset
            val mid = (top + bottom) / 2
            fun y(db: Double) = (mid - db / range * (mid - top)).toFloat()
            // The scale's labels, right-aligned in the axis column, centred on their lines.
            listOf(top, mid, bottom).zip(labels).forEach { (at, label) ->
                val laid = measurer.measure(label, axisStyle)
                drawText(laid, topLeft = Offset(axisWidth - laid.size.width, at - laid.size.height / 2f))
            }
            val dashed = PathEffect.dashPathEffect(dash)
            drawLine(divider, Offset(left, top), Offset(size.width, top), line, pathEffect = dashed)
            drawLine(divider, Offset(left, bottom), Offset(size.width, bottom), line, pathEffect = dashed)
            drawLine(zero, Offset(left, mid), Offset(size.width, mid), line)
            graph ?: return@Canvas
            val path = Path()
            graph.curve.forEachIndexed { i, p ->
                val x = left + (p.x * width).toFloat()
                if (i == 0) path.moveTo(x, y(p.db)) else path.lineTo(x, y(p.db))
            }
            drawPath(path, curveColor, style = Stroke(thickness, cap = StrokeCap.Round, join = StrokeJoin.Round))
            for (d in graph.dots) drawCircle(curveColor, dot, Offset(left + (d.x * width).toFloat(), y(d.db)))
        }
    }
}

// ---- the sliders ----

/** A slider for each band, Peace's: its gain over it, its frequency under it (a tap opens its box). */
@Composable
private fun BandsPanel(preset: EqPreset, edit: (EqPreset) -> Unit, openBand: Int?, onOpen: (EqOpen?) -> Unit) {
    val t = LocalAppTheme.current
    val current by rememberUpdatedState(preset)
    PanelSurface(Modifier.fillMaxHeight()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Every column's labels at one size, the widest no wider than its column less
            // `equalizer.labelGap`: at a large font they shrink together rather than run into one.
            val column = (maxWidth - t.dp("equalizer.bankPaddingX") * 2) / preset.bands.size.coerceAtLeast(1) - t.dp("equalizer.labelGap")
            val gainStyle = fitted(t.text("equalizer.gainSize", "color.text.secondary"), preset.bands.map { dbText(it.gainDb, signed = true) }, column)
            val labelStyle = fitted(t.text("equalizer.bandLabelSize", "color.text.muted"), preset.bands.map { EqGraph.formatFrequency(it.frequencyHz) }, column)
            Row(Modifier.fillMaxSize().padding(horizontal = t.dp("equalizer.bankPaddingX"), vertical = t.dp("equalizer.bankPaddingY"))) {
                preset.bands.forEachIndexed { i, band ->
                    BandColumn(
                        band,
                        Modifier.weight(1f).fillMaxHeight(),
                        gainStyle,
                        labelStyle,
                        onGain = { db -> edit(EqEdit.withGain(current, i, db)) },
                        onOpen = { onOpen(EqOpen.Band(i)) },
                    )
                }
            }
            if (openBand != null && openBand in preset.bands.indices) BandBox(preset, openBand, edit, onClose = { onOpen(null) })
        }
    }
}

@Composable
private fun BandColumn(band: EqBand, modifier: Modifier, gainStyle: TextStyle, labelStyle: TextStyle, onGain: (Double) -> Unit, onOpen: () -> Unit) {
    val t = LocalAppTheme.current
    val frequency = EqGraph.formatFrequency(band.frequencyHz)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(t.dp("equalizer.gainHeight")), contentAlignment = Alignment.Center) {
            BasicText(dbText(band.gainDb, signed = true), Modifier.wrapContentWidth(unbounded = true), gainStyle, maxLines = 1, softWrap = false)
        }
        VerticalDbSlider(band.gainDb, "$frequency Hz", Modifier.weight(1f).fillMaxWidth(), onGain)
        Box(
            Modifier
                .fillMaxWidth()
                .height(t.dp("equalizer.labelHeight"))
                .tappable(RoundedCornerShape(t.radius("radius.row")), "$frequency Hz band", onOpen),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(frequency, Modifier.wrapContentWidth(unbounded = true), labelStyle, maxLines = 1, softWrap = false)
        }
    }
}

/** [style], made smaller just enough for the widest of [texts] to fit in [room]; as it is when they all fit. */
@Composable
private fun fitted(style: TextStyle, texts: List<String>, room: Dp): TextStyle {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val roomPx = with(density) { room.toPx() }
    return remember(style, texts, roomPx) {
        val widest = texts.maxOfOrNull { measurer.measure(it, style, maxLines = 1, softWrap = false).size.width } ?: 0
        if (widest <= roomPx || widest == 0 || roomPx <= 0) style else style.copy(fontSize = style.fontSize * (roomPx / widest))
    }
}

/**
 * Peace's slider, standing: a track (`slider.track`) filled from 0 dB to the thumb
 * (`slider.volumeFill`, the desktop volume slider's), a 0 dB line across (`panel.divider`, so
 * the columns' lines make one), the thumb a short bar (`slider.thumb`, `slider.thumbBorder`).
 * It covers ±15 dB; a band set further in its box sits at the end. A drag moves it by how
 * far the finger goes, not to where it is, so a touch never jumps a band.
 */
@Composable
private fun VerticalDbSlider(db: Double, label: String, modifier: Modifier, onChange: (Double) -> Unit) {
    val t = LocalAppTheme.current
    val density = LocalDensity.current
    val current by rememberUpdatedState(db)
    val change by rememberUpdatedState(onChange)
    val colors = SliderColors.of(t)
    val track = with(density) { t.dp("equalizer.trackThickness").toPx() }
    val thumbW = with(density) { t.dp("equalizer.thumbLong").toPx() }
    val thumbH = with(density) { t.dp("equalizer.thumbShort").toPx() }
    val radius = with(density) { t.dp("equalizer.thumbRadius").toPx() }
    val line = with(density) { t.dp("borderWidth").toPx() }
    Canvas(
        modifier
            .dbSemantics(db, label, onChange)
            .pointerInput(Unit) {
                var start = 0.0
                var moved = 0f
                detectVerticalDragGestures(
                    onDragStart = {
                        start = current
                        moved = 0f
                    },
                ) { input, dy ->
                    input.consume()
                    moved += dy
                    val usable = size.height - thumbH
                    if (usable > 0) {
                        val wanted = EqEdit.gainStep(start - moved / usable * 2 * EqEdit.SLIDER_DB)
                        if (wanted != current) change(wanted)
                    }
                }
            },
    ) {
        val usable = size.height - thumbH
        val centreX = size.width / 2
        fun y(value: Double) = thumbH / 2 + ((EqEdit.SLIDER_DB - value.coerceIn(-EqEdit.SLIDER_DB, EqEdit.SLIDER_DB)) / (2 * EqEdit.SLIDER_DB) * usable).toFloat()
        drawRect(colors.track, Offset(centreX - track / 2, thumbH / 2), Size(track, usable))
        val zeroY = y(0.0)
        drawLine(colors.zero, Offset(0f, zeroY), Offset(size.width, zeroY), line)
        val at = y(db)
        drawRect(colors.fill, Offset(centreX - track / 2, minOf(at, zeroY)), Size(track, abs(at - zeroY)))
        val thumbLeft = centreX - thumbW / 2
        drawRoundRect(colors.thumb, Offset(thumbLeft, at - thumbH / 2), Size(thumbW, thumbH), CornerRadius(radius))
        drawRoundRect(colors.thumbBorder, Offset(thumbLeft, at - thumbH / 2), Size(thumbW, thumbH), CornerRadius(radius), style = Stroke(line))
    }
}

/** The preamp's slider: Peace's, lying down, the same parts as a band's. */
@Composable
private fun HorizontalDbSlider(db: Double, label: String, onChange: (Double) -> Unit) {
    val t = LocalAppTheme.current
    val density = LocalDensity.current
    val current by rememberUpdatedState(db)
    val change by rememberUpdatedState(onChange)
    val colors = SliderColors.of(t)
    val track = with(density) { t.dp("equalizer.trackThickness").toPx() }
    val thumbW = with(density) { t.dp("equalizer.thumbShort").toPx() }
    val thumbH = with(density) { t.dp("equalizer.thumbLong").toPx() }
    val radius = with(density) { t.dp("equalizer.thumbRadius").toPx() }
    val line = with(density) { t.dp("borderWidth").toPx() }
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(t.dp("equalizer.hSliderHeight"))
            .dbSemantics(db, label, onChange)
            .pointerInput(Unit) {
                var start = 0.0
                var moved = 0f
                detectHorizontalDragGestures(
                    onDragStart = {
                        start = current
                        moved = 0f
                    },
                ) { input, dx ->
                    input.consume()
                    moved += dx
                    val usable = size.width - thumbW
                    if (usable > 0) {
                        val wanted = EqEdit.gainStep(start + moved / usable * 2 * EqEdit.SLIDER_DB)
                        if (wanted != current) change(wanted)
                    }
                }
            },
    ) {
        val usable = size.width - thumbW
        val centreY = size.height / 2
        fun x(value: Double) = thumbW / 2 + ((value.coerceIn(-EqEdit.SLIDER_DB, EqEdit.SLIDER_DB) + EqEdit.SLIDER_DB) / (2 * EqEdit.SLIDER_DB) * usable).toFloat()
        drawRect(colors.track, Offset(thumbW / 2, centreY - track / 2), Size(usable, track))
        val zeroX = x(0.0)
        drawLine(colors.zero, Offset(zeroX, centreY - thumbH / 2), Offset(zeroX, centreY + thumbH / 2), line)
        val at = x(db)
        drawRect(colors.fill, Offset(minOf(at, zeroX), centreY - track / 2), Size(abs(at - zeroX), track))
        drawRoundRect(colors.thumb, Offset(at - thumbW / 2, centreY - thumbH / 2), Size(thumbW, thumbH), CornerRadius(radius))
        drawRoundRect(colors.thumbBorder, Offset(at - thumbW / 2, centreY - thumbH / 2), Size(thumbW, thumbH), CornerRadius(radius), style = Stroke(line))
    }
}

/** The desktop's slider colours, read from the theme as it is drawn. */
private class SliderColors(val track: Color, val fill: Color, val thumb: Color, val thumbBorder: Color, val zero: Color) {
    companion object {
        fun of(t: com.mpaulrenlund.audiofool.theme.AppTheme) = SliderColors(
            t.color("color.slider.track"),
            t.color("color.slider.volumeFill"),
            t.color("color.slider.thumb"),
            t.color("color.slider.thumbBorder"),
            t.color("color.panel.divider"),
        )
    }
}

/** A slider for a screen reader: its name, the value in words, and a step up or down when it asks. */
private fun Modifier.dbSemantics(db: Double, label: String, onChange: (Double) -> Unit): Modifier = semantics {
    contentDescription = label
    stateDescription = dbText(db, signed = true) + " dB"
    progressBarRangeInfo = ProgressBarRangeInfo(db.toFloat().coerceIn(-EqEdit.MAX_DB.toFloat(), EqEdit.MAX_DB.toFloat()), -EqEdit.MAX_DB.toFloat()..EqEdit.MAX_DB.toFloat(), steps = 0)
    setProgress { onChange(EqEdit.gainStep(it.toDouble())); true }
}

// ---- one band's box ----

/**
 * A band's frequency, gain and Q (Peace's boxes), each with − and +, at the foot of the screen
 * (`artMenu.edgeMargin` above the bars), over the buttons and the frequencies, so the curve and
 * the sliders' upper half stay in sight.
 */
@Composable
private fun BandBox(preset: EqPreset, index: Int, edit: (EqPreset) -> Unit, onClose: () -> Unit) {
    val t = LocalAppTheme.current
    val current by rememberUpdatedState(preset)
    val band = preset.bands[index]
    val density = LocalDensity.current
    val room = with(density) { menuShadowRoom().roundToPx() }
    val margin = with(density) { t.dp("artMenu.edgeMargin").roundToPx() }
    val bars = barInsets()
    val bottom = bars.getBottom(density)
    val position = remember(room, margin, bottom) { AtFoot(room, margin, bottom) }
    Popup(popupPositionProvider = position, onDismissRequest = onClose, properties = PopupProperties(focusable = true)) {
        MenuSurface(t.dp("equalizer.bandBoxWidth")) {
            Row(
                Modifier.fillMaxWidth().height(t.dp("equalizer.bandRowHeight")).padding(horizontal = t.dp("menu.rowPaddingX")),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Line("Band ${index + 1}", t.text("equalizer.bandTitleSize", "color.text.heading", weight = 600), Modifier.weight(1f))
                Line(kindName(band.kind), t.text("menu.valueSize", "color.text.muted"))
            }
            Divider(t)
            StepRow("Frequency", "${EqGraph.formatFrequency(band.frequencyHz).let { if (it.endsWith("k")) it.dropLast(1) + " kHz" else "$it Hz" }}",
                down = { edit(EqEdit.withFrequency(current, index, EqEdit.frequencyStep(current.bands[index].frequencyHz, up = false))) },
                up = { edit(EqEdit.withFrequency(current, index, EqEdit.frequencyStep(current.bands[index].frequencyHz, up = true))) })
            StepRow("Gain", dbText(band.gainDb, signed = true) + " dB",
                down = { edit(EqEdit.withGain(current, index, current.bands[index].gainDb - EqEdit.DB_STEP)) },
                up = { edit(EqEdit.withGain(current, index, current.bands[index].gainDb + EqEdit.DB_STEP)) })
            StepRow(widthName(band.widthKind), number(band.width, 2),
                down = { edit(EqEdit.withQ(current, index, EqEdit.qStep(current.bands[index].width, up = false))) },
                up = { edit(EqEdit.withQ(current, index, EqEdit.qStep(current.bands[index].width, up = true))) })
        }
    }
}

/** Centred across the window, its box's foot [margin] above the bottom bar ([bottom]); [room] is the shadow's, round the box. */
private class AtFoot(private val room: Int, private val margin: Int, private val bottom: Int) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset =
        IntOffset(
            (windowSize.width - popupContentSize.width) / 2,
            (windowSize.height - bottom - margin - popupContentSize.height + room).coerceAtLeast(0),
        )
}

@Composable
private fun StepRow(label: String, value: String, down: () -> Unit, up: () -> Unit) {
    val t = LocalAppTheme.current
    Row(
        Modifier.fillMaxWidth().height(t.dp("equalizer.bandRowHeight")).padding(horizontal = t.dp("menu.rowPaddingX")),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Line(label, t.text("menu.textSize", "color.text.primary"), Modifier.weight(1f))
        StepButton(AppIcons.MINUS, "$label down", down)
        BasicText(value, Modifier.width(t.dp("equalizer.bandValueWidth")), t.text("equalizer.valueSize", "color.text.primary").copy(textAlign = TextAlign.Center), maxLines = 1)
        StepButton(AppIcons.PLUS, "$label up", up)
    }
}

/** A − or + : a step at the touch, and again and again while held (after `repeatDelayMs`, every `repeatEveryMs`). */
@Composable
private fun StepButton(icon: AppIcon, label: String, onStep: () -> Unit) {
    val t = LocalAppTheme.current
    val step by rememberUpdatedState(onStep)
    var pressed by remember { mutableStateOf(false) }
    val overlay = t.color("color.state.hoverOverlay")
    val wait = t.number("equalizer.repeatDelayMs").toLong()
    val every = t.number("equalizer.repeatEveryMs").toLong()
    Box(
        Modifier
            .size(t.dp("equalizer.stepButton"))
            .semantics {
                contentDescription = label
                role = Role.Button
                onClick { step(); true }
            }
            .pointerInput(Unit) {
                detectTapGestures(onPress = {
                    pressed = true
                    step()
                    coroutineScope {
                        val repeat = launch {
                            delay(wait)
                            while (isActive) {
                                step()
                                delay(every)
                            }
                        }
                        tryAwaitRelease()
                        repeat.cancel()
                    }
                    pressed = false
                })
            }
            .drawWithContent {
                drawContent()
                if (pressed) drawCircle(overlay)
            },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, t.dp("equalizer.stepIcon"), "color.text.status") }
}

// ---- the buttons and the prompts ----

@Composable
private fun ButtonRow(view: EqualizerView, actions: EqualizerActions) {
    val t = LocalAppTheme.current
    val preset = view.preset
    Row(
        Modifier.fillMaxWidth().padding(horizontal = t.dp("panel.marginX"), vertical = t.dp("equalizer.buttonsPaddingY")),
        horizontalArrangement = Arrangement.spacedBy(t.dp("equalizer.buttonsGap"), Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Each greyed while it would change nothing (ChipButton greys itself).
        ChipButton("Flatten", onClick = if (!preset.isFlat) ({ actions.edit(EqEdit.flattened(preset)) }) else null)
        ChipButton("Prevent Clipping", onClick = if (EqEdit.mayClip(preset)) ({ actions.edit(EqEdit.preventClipping(preset)) }) else null)
        ChipButton("Save", onClick = if (view.edited) actions.save else null)
    }
}

/** Save As and Rename: the name, its problem in words while there is one, then Save (or Rename) and Cancel. */
@Composable
private fun NamePrompt(title: String, start: String, renaming: Boolean, actions: EqualizerActions, onClose: () -> Unit, submit: (String) -> String?) {
    val t = LocalAppTheme.current
    var name by remember { mutableStateOf(start) }
    var problem by remember { mutableStateOf<String?>(null) }
    val focus = remember { FocusRequester() }
    val shape = RoundedCornerShape(t.radius("radius.surface"))
    val unchanged = renaming && name.trim() == start
    fun go() {
        if (unchanged) return onClose()
        problem = submit(name)
        if (problem == null) onClose()
    }
    Dialog(onDismissRequest = onClose) {
        PromptBox {
            Line(title, t.text("update.titleSize", "color.text.heading", weight = t.desktopNumber("dialog.emphasisWeight").toInt()))
            BasicTextField(
                value = name,
                onValueChange = {
                    name = it
                    problem = null
                },
                modifier = Modifier.fillMaxWidth().height(t.dp("form.fieldHeight")).focusRequester(focus),
                singleLine = true,
                textStyle = t.text("form.fieldTextSize", "color.text.primary"),
                cursorBrush = SolidColor(t.color("color.accent.playback")),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { go() }),
                decorationBox = { field ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .tokenSurface(shape, t.color("color.panel.bg"), t.shadow("shadow.searchInset"), t.color("color.panel.border"), t.dp("borderWidth"))
                            .padding(horizontal = t.dp("form.fieldPaddingX")),
                        contentAlignment = Alignment.CenterStart,
                    ) { field() }
                },
            )
            val shown = problem ?: actions.nameProblem(name, renaming).takeUnless { unchanged || name.isBlank() }
            if (shown != null) BasicText(shown, style = t.text("form.messageSize", "color.text.secondary"))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(t.dp("update.buttonGap"), Alignment.End)) {
                ChipButton(if (renaming) "Rename" else "Save", onClick = if (shown == null && name.isNotBlank()) ({ go() }) else null)
                ChipButton("Cancel", onClick = onClose)
            }
        }
    }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
}

@Composable
private fun DeletePrompt(name: String, onDelete: () -> Unit, onCancel: () -> Unit) {
    val t = LocalAppTheme.current
    Dialog(onDismissRequest = onCancel) {
        PromptBox {
            Line("Delete Preset", t.text("update.titleSize", "color.text.heading", weight = t.desktopNumber("dialog.emphasisWeight").toInt()))
            BasicText("Delete $name from this phone?", style = t.text("update.textSize", "color.text.secondary"))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(t.dp("update.buttonGap"), Alignment.End)) {
                ChipButton("Delete", onClick = onDelete)
                ChipButton("Cancel", onClick = onCancel)
            }
        }
    }
}

/** The update pop-up's box (spec 9), `equalizer.promptWidth` wide. */
@Composable
private fun PromptBox(content: @Composable ColumnScope.() -> Unit) {
    val t = LocalAppTheme.current
    val shape = RoundedCornerShape(t.radius("radius.surface"))
    Column(
        Modifier
            .width(t.dp("equalizer.promptWidth"))
            .tokenSurface(shape, t.color("color.panel.bg"), t.shadow("shadow.headerArt") + t.shadow("shadow.panelHighlight"), t.color("color.panel.border"), t.dp("borderWidth"))
            .padding(t.dp("update.promptPadding")),
        verticalArrangement = Arrangement.spacedBy(t.dp("update.promptGap")),
        content = content,
    )
}

// ---- words ----

/** "+8.2", "−6.1", "0": the desktop's EQ panel's one decimal and true minus ([EqGraph.formatDb]). */
private fun dbText(db: Double, signed: Boolean): String = EqGraph.formatDb(db, signed)

private fun number(value: Double, decimals: Int): String =
    BigDecimal(value).setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString().let { if (it.contains('.')) it else "$it.0" }

private fun kindName(kind: EqFilterKind): String = when (kind) {
    EqFilterKind.Peak -> "Peak"
    EqFilterKind.LowShelf -> "Low shelf"
    EqFilterKind.HighShelf -> "High shelf"
}

private fun widthName(kind: EqWidth): String = when (kind) {
    EqWidth.Q -> "Q"
    EqWidth.Slope -> "Slope"
    EqWidth.Bandwidth -> "Octaves"
}

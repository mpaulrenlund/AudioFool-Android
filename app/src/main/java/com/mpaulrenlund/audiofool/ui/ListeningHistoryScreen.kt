package com.mpaulrenlund.audiofool.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.mpaulrenlund.audiofool.core.history.HistoryPeriod
import com.mpaulrenlund.audiofool.core.history.HistoryWords
import com.mpaulrenlund.audiofool.history.HistoryRow
import com.mpaulrenlund.audiofool.history.HistoryState
import com.mpaulrenlund.audiofool.history.Listens
import java.time.ZoneId
import com.mpaulrenlund.audiofool.theme.LocalAppTheme

/** What Listening History can ask for. */
class HistoryActions(
    val choose: (HistoryPeriod) -> Unit = {},
    /** A year picked from the Year menu (2026-12-14). */
    val chooseYear: (Int) -> Unit = {},
    /** A row the library holds: its artist's albums, its album, or its album with the song chosen. */
    val go: (HistoryRow) -> Unit = {},
    /** Not set up: Settings, where History Sync is set up. */
    val openSettings: () -> Unit = {},
)

/**
 * Listening History (spec 4.7), from the logo menu: plays and minutes from AudioFool's
 * own record, this phone's and the desktop's (2026-12-02, in Last.fm's place), as the
 * desktop's Listening History window, built from Statistics' parts in one column. The
 * period switch first, since the totals follow it too; TOTALS, TOP ARTISTS, TOP ALBUMS
 * and TOP TRACKS for that period; RECENTLY PLAYED; and how the sync with GitHub went
 * ([sync]). A row the library holds can be tapped; one it doesn't looks the same and
 * does nothing, as on the desktop.
 */
@Composable
fun ListeningHistoryScreen(
    state: HistoryState,
    sync: Listens.SyncStatus,
    actions: HistoryActions,
    scroll: ScrollState = rememberScrollState(),
    nowMs: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault(),
    /** ThemeLab: the Year menu drawn open. */
    yearMenuForPictures: Boolean = false,
) {
    TitledScreen("Listening History", scroll) {
        PeriodSwitch(state, actions, yearMenuForPictures)
        // Added up off the main thread: until then (a moment) the panels wait rather than say "nothing".
        if (state.ready) {
            Panel("Totals") {
                // Statistics' two rows: plays and minutes, then the three counts; centred,
                // as two over three can't line up on the left (2026-12-20, the user's call).
                Figures(state.tiles.take(2), state.tiles.drop(2), centred = true)
            }
            HistoryPanel("Top Artists", state.topArtists, state.topEmptyText, actions.go)
            HistoryPanel("Top Albums", state.topAlbums, state.topEmptyText, actions.go)
            HistoryPanel("Top Tracks", state.topTracks, state.topEmptyText, actions.go)
            HistoryPanel("Recently Played", state.recent, "Nothing played yet.", actions.go)
        }
        Panel("History Sync") {
            val line = HistoryWords.syncLine(sync.setUp, sync.syncing, sync.error, sync.syncedAtMs, nowMs, zone)
            SettingRow(line, onClick = actions.openSettings.takeUnless { sync.setUp })
        }
    }
}

/**
 * The period the page covers: the phone's five short words (the user's call, 2026-12-02:
 * 1W · 1M · 3M · YTD · All; Last Year's slot went on 2026-12-15, the menu holding that
 * year already), then the Year menu (2026-12-14, as the desktop's Year
 * word), in equal slots, so the row doesn't shift when the choice moves. As the desktop's
 * switch: the chosen one in `text.heading` at the dialogs' emphasis weight, the rest
 * `onWindow.muted` (`text.muted` until 2026-12-10). While a year from the menu is shown,
 * its slot reads it in the chosen look and no period looks chosen.
 */
@Composable
private fun PeriodSwitch(state: HistoryState, actions: HistoryActions, yearMenuForPictures: Boolean) {
    val t = LocalAppTheme.current
    val shape = RoundedCornerShape(t.radius("radius.row"))
    Row(Modifier.fillMaxWidth().padding(horizontal = t.dp("panel.marginX"))) {
        for ((i, period) in HistoryWords.slots.withIndex()) {
            val on = state.year == null && period == state.period
            Box(
                Modifier
                    .weight(1f)
                    .height(t.dp("listeningHistory.periodHeight"))
                    .tappable(shape, if (on) null else ({ actions.choose(period) })),
                contentAlignment = Alignment.Center,
            ) {
                Line(state.periodLabels.getOrElse(i) { "" }, periodStyle(on).copy(textAlign = TextAlign.Center))
            }
        }
        YearSlot(state, actions.chooseYear, yearMenuForPictures, shape)
    }
}

/** A period word's look, chosen or not; the Year slot's chevron takes its colour. */
@Composable
private fun periodStyle(on: Boolean): TextStyle {
    val t = LocalAppTheme.current
    return t.text(
        "listeningHistory.periodTextSize",
        if (on) "color.text.heading" else "color.text.muted",
        weight = if (on) t.desktopNumber("dialog.emphasisWeight").toInt() else 400,
    ).copy(
        // On the window, not a panel: `onWindow.muted` (2026-12-10, UI/UX finding 4).
        color = if (on) t.color("color.text.heading") else t.mobileColor("color.onWindow.muted"),
    )
}

/**
 * The Year menu's slot (2026-12-14, the user's request, as the desktop's Year word):
 * "Year" and a chevron, or the year chosen in the chosen look. A tap opens the years
 * holding a play, newest first, in the logo menu's look, hanging from the slot's right
 * edge (in line with the panels), the year shown checked as the EQ's preset is
 * (`control.iconNeutral`). No tooltip; a screen reader reads the slot's word.
 */
@Composable
private fun RowScope.YearSlot(state: HistoryState, chooseYear: (Int) -> Unit, openForPictures: Boolean, shape: RoundedCornerShape) {
    val t = LocalAppTheme.current
    var open by remember { mutableStateOf(openForPictures) }
    val style = periodStyle(state.year != null)
    Box(
        Modifier
            .weight(1f)
            .height(t.dp("listeningHistory.periodHeight"))
            .tappable(shape, if (state.years.isEmpty()) null else ({ open = true })),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.dp("listeningHistory.yearChevronGap"))) {
            Line(state.yearLabel, style)
            Icon(AppIcons.CHEVRON_DOWN, t.dp("listeningHistory.yearChevronSize"), style.color)
        }
        if (open && state.years.isNotEmpty()) YearMenu(state, onClose = { open = false }, choose = {
            open = false
            chooseYear(it)
        })
    }
}

@Composable
private fun YearMenu(state: HistoryState, onClose: () -> Unit, choose: (Int) -> Unit) {
    val t = LocalAppTheme.current
    val density = LocalDensity.current
    val room = menuShadowRoom()
    val offset = with(density) { IntOffset(room.roundToPx(), (t.dp("listeningHistory.periodHeight") - room).roundToPx()) }
    Popup(alignment = Alignment.TopEnd, offset = offset, onDismissRequest = onClose, properties = PopupProperties(focusable = true)) {
        MenuSurface(t.dp("listeningHistory.yearMenuWidth")) {
            Column(Modifier.heightIn(max = t.dp("listeningHistory.yearMenuMaxHeight")).verticalScroll(rememberScrollState())) {
                for (year in state.years) {
                    MenuCheckRow(year.toString(), checked = year == state.year, checkColorPath = "color.control.iconNeutral", onClick = { choose(year) })
                }
            }
        }
    }
}

/** A panel of rows, or the line it says when it has none. */
@Composable
private fun HistoryPanel(label: String, rows: List<HistoryRow>, empty: String, go: (HistoryRow) -> Unit) {
    val t = LocalAppTheme.current
    Panel(label) {
        if (rows.isEmpty()) {
            SettingRow(empty)
        } else {
            Column(Modifier.padding(horizontal = t.dp("panel.listPadding"), vertical = t.dp("statistics.listPaddingY"))) {
                for (row in rows) HistoryLine(row, if (row.target == null) null else ({ go(row) }))
            }
        }
    }
}

/**
 * One row, as the desktop's: the label and its figure ("866 plays", "2 hours ago") on a
 * line, the bar for a top list, then the artist (or "Artist · Album") in grey. Its
 * text sits where Statistics' rows put theirs; the press shows inside the list padding.
 */
@Composable
private fun HistoryLine(row: HistoryRow, onClick: (() -> Unit)?) {
    val t = LocalAppTheme.current
    Column(
        Modifier
            .fillMaxWidth()
            .tappable(RoundedCornerShape(t.radius("radius.row")), onClick)
            .padding(horizontal = t.dp("statistics.rowPaddingX") - t.dp("panel.listPadding"), vertical = t.dp("statistics.rowPaddingY")),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(t.dp("settings.rowGap")), verticalAlignment = Alignment.CenterVertically) {
            Line(row.label, t.text("statistics.rowLabelSize", "color.text.primary"), Modifier.weight(1f))
            Line(row.value, t.text("statistics.rowValueSize", "color.text.muted"))
        }
        row.fill?.let {
            Spacer(Modifier.height(t.dp("statistics.barGap")))
            StatBar(it)
        }
        row.detail?.let {
            Spacer(Modifier.height(t.dp("listeningHistory.detailGap")))
            Line(it, t.text("listeningHistory.detailSize", "color.text.muted"))
        }
    }
}

package com.mpaulrenlund.audiofool.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.mpaulrenlund.audiofool.core.history.HistoryPeriod
import com.mpaulrenlund.audiofool.core.history.HistoryPeriods
import com.mpaulrenlund.audiofool.core.history.HistoryWords
import com.mpaulrenlund.audiofool.history.HistoryRow
import com.mpaulrenlund.audiofool.history.HistoryState
import com.mpaulrenlund.audiofool.history.Listens
import java.time.ZoneId
import com.mpaulrenlund.audiofool.theme.LocalAppTheme

/** What Listening History can ask for. */
class HistoryActions(
    val choose: (HistoryPeriod) -> Unit = {},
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
) {
    TitledScreen("Listening History", scroll) {
        PeriodSwitch(state.period, state.periodLabels, actions.choose)
        // Added up off the main thread: until then (a moment) the panels wait rather than say "nothing".
        if (state.ready) {
            Panel("Totals") {
                // Statistics' two rows: plays and minutes, then the three counts.
                Figures(state.tiles.take(2), state.tiles.drop(2))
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
 * The period the page covers: the phone's six short words (the user's call, 2026-12-02:
 * 1W · 1M · 3M · YTD · 2025 · All) in equal slots, so the row doesn't shift when the
 * choice moves. As the desktop's switch: the chosen one in `text.heading` at the dialogs'
 * emphasis weight, the rest `onWindow.muted` (`text.muted` until 2026-12-10).
 */
@Composable
private fun PeriodSwitch(chosen: HistoryPeriod, labels: List<String>, choose: (HistoryPeriod) -> Unit) {
    val t = LocalAppTheme.current
    val shape = RoundedCornerShape(t.radius("radius.row"))
    Row(Modifier.fillMaxWidth().padding(horizontal = t.dp("panel.marginX"))) {
        for ((i, period) in HistoryPeriods.all.withIndex()) {
            val on = period == chosen
            Box(
                Modifier
                    .weight(1f)
                    .height(t.dp("listeningHistory.periodHeight"))
                    .tappable(shape, if (on) null else ({ choose(period) })),
                contentAlignment = Alignment.Center,
            ) {
                Line(
                    labels.getOrElse(i) { "" },
                    t.text(
                        "listeningHistory.periodTextSize",
                        if (on) "color.text.heading" else "color.text.muted",
                        weight = if (on) t.desktopNumber("dialog.emphasisWeight").toInt() else 400,
                    ).copy(
                        // On the window, not a panel: `onWindow.muted` (2026-12-10, UI/UX finding 4).
                        color = if (on) t.color("color.text.heading") else t.mobileColor("color.onWindow.muted"),
                        textAlign = TextAlign.Center,
                    ),
                )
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

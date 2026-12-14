package com.mpaulrenlund.audiofool.history

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.mpaulrenlund.audiofool.core.history.HistoryEntry
import com.mpaulrenlund.audiofool.core.history.HistoryPeriod
import com.mpaulrenlund.audiofool.core.history.HistoryPeriods
import com.mpaulrenlund.audiofool.core.history.HistoryTime
import com.mpaulrenlund.audiofool.core.history.HistoryWords
import com.mpaulrenlund.audiofool.core.history.Listen
import com.mpaulrenlund.audiofool.core.history.ListenStats
import com.mpaulrenlund.audiofool.core.library.MusicLibrary
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.core.history.ListeningMatch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.ZoneId

/** Which of Listening History's rows leads where: an artist, an album, or a song in its album. */
enum class HistoryKind { Artist, Album, Song }

/**
 * One Listening History row: a top-list line with a bar ([fill] 0 to 1), or a recent
 * play without one ([fill] null). It can be tapped when the library holds what it
 * names: [target] is the library's song it leads to. Ported from the desktop's
 * `ListeningRow` (`ListeningHistoryViewModel.cs`).
 */
class HistoryRow(
    val label: String,
    val value: String,
    detail: String?,
    fill: Double?,
    val kind: HistoryKind,
    val target: Track?,
) {
    val detail: String? = detail?.takeIf { it.isNotBlank() }
    val fill: Double? = fill?.let { if (it.isFinite()) it.coerceIn(0.0, 1.0) else 0.0 }
}

/** What the Listening History screen draws (spec 4.7), for one period or one year. */
class HistoryState(
    val period: HistoryPeriod = ListeningHistory.FIRST_PERIOD,
    /** The period switch's six words, in [HistoryPeriods.all]'s order. */
    val periodLabels: List<String> = emptyList(),
    /**
     * A calendar year chosen from the Year menu (2026-12-14), or null. While one is, no
     * period is chosen and [period] is only what a sync adds up again if the year goes.
     * Never Last Year's: picking that year chooses Last Year's slot (the user's call).
     */
    val year: Int? = null,
    /** The Year menu's years: those holding a play, newest first. */
    val years: List<Int> = emptyList(),
    /** The year the Year menu ticks: [year], or Last Year's while that slot is chosen. */
    val tickedYear: Int? = null,
    /** False until the record has been added up once: the panels wait rather than say "nothing". */
    val ready: Boolean = false,
    /** The period's figures: value and label, as Statistics' tiles. */
    val tiles: List<Pair<String, String>> = emptyList(),
    val topArtists: List<HistoryRow> = emptyList(),
    val topAlbums: List<HistoryRow> = emptyList(),
    val topTracks: List<HistoryRow> = emptyList(),
    /** What the three top panels say when they have no rows. */
    val topEmptyText: String = "",
    val recent: List<HistoryRow> = emptyList(),
) {
    /** The slot after All: "Year", or the year chosen. */
    val yearLabel: String get() = HistoryWords.yearLabel(year)

    /** The same figures with the switch moved to [period] and [year], until they are added up again. */
    fun switchedTo(period: HistoryPeriod, year: Int?, nowMs: Long, zone: ZoneId) = HistoryState(
        period, periodLabels, year, years, tickedYear(period, year, nowMs, zone),
        ready, tiles, topArtists, topAlbums, topTracks, topEmptyText, recent,
    )

    companion object {
        /**
         * The screen for [period], or for [year] when one is chosen, built as the desktop's
         * view model builds it. Also how ThemeLab draws it, from made-up listens.
         */
        fun of(
            listens: List<Listen>,
            period: HistoryPeriod,
            match: ListeningMatch,
            nowMs: Long,
            zone: ZoneId,
            year: Int? = null,
            /** Throws to stop a sum overtaken by a newer one ([ListenStats.summarize]'s). */
            checkpoint: () -> Unit = {},
        ): HistoryState {
            val range = if (year != null) HistoryPeriods.yearRange(year, zone) else HistoryPeriods.range(period, nowMs, zone)
            val summary = ListenStats.summarize(listens, range.fromMs, range.toMs, ListeningHistory.TOP_COUNT, checkpoint = checkpoint)
            checkpoint()
            val t = summary.totals
            return HistoryState(
                period = period,
                periodLabels = HistoryPeriods.all.map { HistoryWords.shortLabel(it, nowMs, zone) },
                year = year,
                years = HistoryPeriods.years(listens, zone),
                tickedYear = tickedYear(period, year, nowMs, zone),
                ready = true,
                tiles = listOf(
                    HistoryWords.count(t.plays) to "Plays",
                    HistoryWords.count(t.minutes) to "Minutes",
                    HistoryWords.count(t.artists.toLong()) to "Artists",
                    HistoryWords.count(t.albums.toLong()) to "Albums",
                    HistoryWords.count(t.songs.toLong()) to "Songs",
                ),
                topArtists = HistoryRows.top(summary.artists) { HistoryKind.Artist to match.artist(it.name) },
                topAlbums = HistoryRows.top(summary.albums) { HistoryKind.Album to match.album(it.artist ?: "", it.name) },
                topTracks = HistoryRows.top(summary.songs) { HistoryKind.Song to match.song(it.artist ?: "", it.name) },
                topEmptyText = if (year != null) HistoryWords.yearEmptyText(year) else HistoryWords.emptyText(period),
                recent = ListenStats.recent(listens, ListeningHistory.RECENT_COUNT).map { HistoryRows.recent(it, match, nowMs, zone) },
            )
        }

        /**
         * What a year picked from the Year menu shows: Last Year's slot when it is that
         * year, as the phone's Last Year slot already reads it ("2025"; the user's call,
         * 2026-12-14, so the row never shows one year twice), otherwise the year itself,
         * with the period kept for when the year goes.
         */
        fun pick(year: Int, period: HistoryPeriod, nowMs: Long, zone: ZoneId): Pair<HistoryPeriod, Int?> =
            if (year == HistoryPeriods.lastYear(nowMs, zone)) HistoryPeriod.LastYear to null else period to year

        private fun tickedYear(period: HistoryPeriod, year: Int?, nowMs: Long, zone: ZoneId): Int? =
            year ?: HistoryPeriods.lastYear(nowMs, zone).takeIf { period == HistoryPeriod.LastYear }
    }
}

/** How the record becomes rows: the desktop's `ListeningHistoryViewModel`, ported. */
object HistoryRows {
    /** Each row's bar measured against the first (the most played). */
    fun top(entries: List<HistoryEntry>, find: (HistoryEntry) -> Pair<HistoryKind, Track?>): List<HistoryRow> {
        val most = if (entries.isEmpty()) 1 else maxOf(1, entries.maxOf { it.plays })
        return entries.map { e ->
            val (kind, track) = find(e)
            HistoryRow(e.name, HistoryWords.figure(e), e.artist, e.plays.toDouble() / most, kind, track)
        }
    }

    /** A recent play: when, and "Artist · Album", with "· Phone" on the phone's own (as the desktop marks them). */
    fun recent(play: Listen, match: ListeningMatch, nowMs: Long, zone: ZoneId): HistoryRow {
        var detail = if (play.album.isEmpty()) play.artist else "${play.artist} · ${play.album}"
        if (play.device == Listens.DEVICE) detail = if (detail.isEmpty()) "Phone" else "$detail · Phone"
        return HistoryRow(play.title, HistoryTime.ago(play.at, nowMs, zone), detail, null, HistoryKind.Song, match.song(play.artist, play.title))
    }
}

/**
 * Listening History (spec 4.7): plays and minutes from AudioFool's own record, this
 * phone's and the desktop's (2026-12-02, replacing Last.fm's). The chosen period's
 * totals and top lists, and the latest plays. Ported from the desktop's
 * `ListeningHistoryViewModel`. Read-only.
 *
 * What the phone holds shows at once (added up off the main thread); opening also
 * starts a sync, and whatever it brings is added up again, as is each listen saved
 * while the screen shows. Held by the app, not the screen, so it is still there when
 * the user comes back from a row they opened. Main thread only.
 */
@Stable
class ListeningHistory(
    private val listens: Listens,
    /** What the rows are matched against: the library as shown. */
    private val library: () -> MusicLibrary?,
    private val clock: () -> Long = System::currentTimeMillis,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) {
    private val scope = MainScope()
    private var job: Job? = null
    private var watching: Job? = null
    /** [Listens.changes] when the page was last added up. */
    private var shownChanges = -1
    @Volatile private var matched: Pair<MusicLibrary, ListeningMatch>? = null

    var state: HistoryState by mutableStateOf(HistoryState())
        private set

    /** Opened from a menu: added up afresh, on the first period, and a sync started. */
    fun open() {
        state = HistoryState(periodLabels = HistoryPeriods.all.map { HistoryWords.shortLabel(it, clock(), zone()) })
        show(FIRST_PERIOD, null)
        listens.syncNow()
        watch()
    }

    /**
     * The screen is showing: adds up unless it has (after Android restored the screen, say),
     * or again if the record changed while it was under another screen.
     */
    fun showing() {
        when {
            job == null -> open()
            listens.changes != shownChanges -> show(state.period, state.year)
        }
        watch()
    }

    /** The screen went (another over it, or back): no adding up while nobody sees it. */
    fun hidden() {
        watching?.cancel()
    }

    /** A period chosen on the switch; it leaves a year chosen from the Year menu. */
    fun choose(period: HistoryPeriod) {
        if (period != state.period || state.year != null) show(period, null)
    }

    /** A year picked from the Year menu (2026-12-14): that calendar year, or Last Year's slot when it is that year. */
    fun chooseYear(year: Int) {
        val (period, chosen) = HistoryState.pick(year, state.period, clock(), zone())
        if (period != state.period || chosen != state.year) show(period, chosen)
    }

    /**
     * Each change to the record (a sync's listens, a listen saved) is added up again, for
     * the period or year shown, once the changes have stopped for [SETTLE_MS]: a sync
     * bringing many months (the Spotify import's 92) changes the record once per file,
     * and adding up after each kept dozens of sums going at once (2026-12-14). A period
     * or year chosen is added up at once, as before.
     */
    private fun watch() {
        if (watching?.isActive == true) return
        watching = scope.launch {
            snapshotFlow { listens.changes }.drop(1).collectLatest {
                delay(SETTLE_MS)
                show(state.period, state.year)
            }
        }
    }

    private fun show(period: HistoryPeriod, year: Int?) {
        job?.cancel()
        // The switch moves at once; the figures follow when added up.
        if (state.ready) state = state.switchedTo(period, year, clock(), zone())
        shownChanges = listens.changes
        job = scope.launch {
            val all = listens.log.all()
            // Cancelled when a newer sum starts: the checkpoint stops this one partway.
            val next = withContext(Dispatchers.Default) { HistoryState.of(all, period, matchFor(library()), clock(), zone(), year) { ensureActive() } }
            state = next
        }
    }

    /** The library's match index, built once per library (a rescan makes a new one), off the main thread. */
    private fun matchFor(library: MusicLibrary?): ListeningMatch {
        if (library == null) return ListeningMatch.Empty
        matched?.let { (of, index) -> if (of === library) return index }
        return ListeningMatch(library.allTracks).also { matched = library to it }
    }

    companion object {
        const val TOP_COUNT = 10
        const val RECENT_COUNT = 20

        /** How long the record must stay unchanged before the page is added up again. */
        const val SETTLE_MS = 500L

        /** The desktop opens on Year to Date. */
        val FIRST_PERIOD = HistoryPeriod.YearToDate
    }
}

/** Where a row leads in the app, given the library: its artist's albums, its album, or its album with the song chosen. */
fun historyTarget(row: HistoryRow, library: MusicLibrary?): HistoryDestination? {
    val track = row.target ?: return null
    val album = library?.albumHolding(track.filePath) ?: return null
    return when (row.kind) {
        HistoryKind.Artist -> HistoryDestination(album.artistName, null, null)
        HistoryKind.Album -> HistoryDestination(album.artistName, album.title, null)
        HistoryKind.Song -> HistoryDestination(album.artistName, album.title, track.filePath)
    }
}

/** An artist's Albums screen ([album] null), an Album screen, or an Album screen with [song] chosen. */
data class HistoryDestination(val artist: String, val album: String?, val song: String?)

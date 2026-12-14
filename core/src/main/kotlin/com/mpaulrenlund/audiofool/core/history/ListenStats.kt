package com.mpaulrenlund.audiofool.core.history

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Ported from the desktop's `AudioFool.Core/History/ListenStats.cs`.

/** The periods Listening History offers (the user's list, 2026-12-02). */
enum class HistoryPeriod { LastWeek, LastMonth, LastThreeMonths, YearToDate, LastYear, AllTime }

/** A span of time, start included, end not, in Unix milliseconds. No start: All Time. */
data class HistoryRange(val fromMs: Long?, val toMs: Long)

object HistoryPeriods {
    val all: List<HistoryPeriod> = HistoryPeriod.entries

    fun label(period: HistoryPeriod): String = when (period) {
        HistoryPeriod.LastWeek -> "Last Week"
        HistoryPeriod.LastMonth -> "Last Month"
        HistoryPeriod.LastThreeMonths -> "Last 3 Months"
        HistoryPeriod.YearToDate -> "Year to Date"
        HistoryPeriod.LastYear -> "Last Year"
        HistoryPeriod.AllTime -> "All Time"
    }

    /**
     * The span a period covers. The rolling ones count back from now: a week is 7
     * days, a month 30, three months 90. Year to Date starts at midnight on 1 January
     * in [zone]; Last Year is the previous calendar year there (the user's call,
     * 2026-12-02). All Time has no start.
     */
    fun range(period: HistoryPeriod, nowMs: Long, zone: ZoneId): HistoryRange {
        val year = Instant.ofEpochMilli(nowMs).atZone(zone).year
        return when (period) {
            HistoryPeriod.LastWeek -> HistoryRange(nowMs - days(7), nowMs)
            HistoryPeriod.LastMonth -> HistoryRange(nowMs - days(30), nowMs)
            HistoryPeriod.LastThreeMonths -> HistoryRange(nowMs - days(90), nowMs)
            HistoryPeriod.YearToDate -> HistoryRange(newYear(year, zone), nowMs)
            HistoryPeriod.LastYear -> HistoryRange(newYear(year - 1, zone), newYear(year, zone))
            HistoryPeriod.AllTime -> HistoryRange(null, nowMs)
        }
    }

    /**
     * One calendar year in [zone], as the Year menu offers (the user's request,
     * 2026-12-14, with the Spotify history going back to 2019): from midnight on
     * 1 January to midnight on the next, measured as Last Year is. The desktop's
     * `HistoryPeriods.YearRange`.
     */
    fun yearRange(year: Int, zone: ZoneId): HistoryRange = HistoryRange(newYear(year, zone), newYear(year + 1, zone))

    /** The calendar years in [zone] that hold a play, newest first: the Year menu's list. The desktop's `HistoryPeriods.Years`. */
    fun years(listens: Iterable<Listen>, zone: ZoneId): List<Int> =
        listens.asSequence()
            .filter { it.isPlay }
            .map { Instant.ofEpochMilli(it.at).atZone(zone).year }
            .distinct()
            .sortedDescending()
            .toList()

    /** The calendar year Last Year covers at [nowMs]: the one before now's, in [zone]. */
    fun lastYear(nowMs: Long, zone: ZoneId): Int = Instant.ofEpochMilli(nowMs).atZone(zone).year - 1

    private fun days(n: Long) = Duration.ofDays(n).toMillis()

    private fun newYear(year: Int, zone: ZoneId): Long = LocalDate.of(year, 1, 1).atStartOfDay(zone).toInstant().toEpochMilli()
}

/** A period's totals. Minutes count every second heard; plays only listens that made one. */
data class HistoryTotals(val plays: Long, val heardMs: Long, val artists: Int, val albums: Int, val songs: Int) {
    val minutes: Long get() = heardMs / 60_000
}

/** One line of a top list. [artist] is null on the artists list itself. */
data class HistoryEntry(val name: String, val artist: String?, val plays: Long, val heardMs: Long) {
    val minutes: Long get() = heardMs / 60_000
}

enum class HistoryOrder { Plays, Minutes }

data class HistorySummary(
    val totals: HistoryTotals,
    val artists: List<HistoryEntry>,
    val albums: List<HistoryEntry>,
    val songs: List<HistoryEntry>,
)

/**
 * Adds up listens for Listening History. Names are grouped loosely, as
 * [ListeningMatch.key] compares them (case, accents and punctuation don't count), so
 * the phone's and the desktop's spellings of one artist are one line; each line shows
 * the spelling of its latest listen.
 */
object ListenStats {
    fun summarize(
        listens: Iterable<Listen>,
        fromMs: Long?,
        toMs: Long,
        top: Int,
        order: HistoryOrder = HistoryOrder.Plays,
        /**
         * Called every [CHECK_EVERY] listens, and before and after the sort: the phone
         * throws from it to stop a sum nobody will see (a newer one started; 2026-12-14).
         */
        checkpoint: () -> Unit = {},
    ): HistorySummary {
        val from = fromMs ?: Long.MIN_VALUE
        checkpoint()
        val inRange = listens.filter { it.at in from until toMs }
        checkpoint()
        val sorted = inRange.sortedBy { it.at }
        checkpoint()
        return add(sorted, top, order, checkpoint)
    }

    /** How often [summarize] calls its checkpoint: a few ms of work on a phone. */
    const val CHECK_EVERY = 4_096

    private fun add(inRange: List<Listen>, top: Int, order: HistoryOrder, checkpoint: () -> Unit): HistorySummary {
        val artists = Tally()
        val albums = Tally()
        val songs = Tally()
        var plays = 0L
        var heard = 0L

        for ((i, l) in inRange.withIndex()) {
            if (i % CHECK_EVERY == CHECK_EVERY - 1) checkpoint()
            val played = l.isPlay
            if (played) plays++
            heard += l.heardMs

            val artistKey = ListeningMatch.key(l.artist)
            artists.add(artistKey, name(l.artist, "Unknown Artist"), null, played, l.heardMs)

            if (l.album.isNotEmpty()) {
                val albumArtist = l.albumArtist.ifEmpty { l.artist }
                albums.add(
                    "${ListeningMatch.key(albumArtist)}\n${ListeningMatch.key(l.album)}",
                    l.album, name(albumArtist, "Unknown Artist"), played, l.heardMs,
                )
            }

            songs.add(
                "$artistKey\n${ListeningMatch.key(l.title)}",
                name(l.title, "Unknown Song"), name(l.artist, "Unknown Artist"), played, l.heardMs,
            )
        }

        return HistorySummary(
            HistoryTotals(plays, heard, artists.playedCount, albums.playedCount, songs.playedCount),
            artists.top(top, order),
            albums.top(top, order),
            songs.top(top, order),
        )
    }

    /** The latest plays, newest first. Listens that didn't make a play are left out. */
    fun recent(listens: Iterable<Listen>, count: Int): List<Listen> =
        listens.filter { it.isPlay }.sortedByDescending { it.at }.take(count)

    private fun name(value: String, fallback: String) = value.ifEmpty { fallback }

    private class Line(val name: String, val artist: String?, val plays: Long, val heardMs: Long)

    private class Tally {
        private val lines = HashMap<String, Line>()

        /** Listens are added oldest first, so the name kept is the latest one's. */
        fun add(key: String, name: String, artist: String?, played: Boolean, heardMs: Long) {
            val have = lines[key]
            lines[key] = Line(name, artist, (have?.plays ?: 0) + (if (played) 1 else 0), (have?.heardMs ?: 0) + heardMs)
        }

        val playedCount: Int get() = lines.values.count { it.plays > 0 }

        /**
         * The top lines by plays (minutes break a tie) or by minutes (plays break one).
         * A line with no minutes, or ranked by plays with none, is left out.
         */
        fun top(count: Int, order: HistoryOrder): List<HistoryEntry> {
            val byOrder = when (order) {
                HistoryOrder.Plays -> compareByDescending<Line> { it.plays }.thenByDescending { it.heardMs }
                HistoryOrder.Minutes -> compareByDescending<Line> { it.heardMs }.thenByDescending { it.plays }
            }
            return lines.values
                .filter { if (order == HistoryOrder.Plays) it.plays > 0 else it.heardMs >= 60_000 }
                .sortedWith(byOrder.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name })
                .take(count)
                .map { HistoryEntry(it.name, it.artist, it.plays, it.heardMs) }
        }
    }
}

/** How Listening History words a time: "12 min ago", "Yesterday", "Oct 30". */
object HistoryTime {
    private val sameYear = DateTimeFormatter.ofPattern("MMM d", Locale.US)
    private val otherYear = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

    fun ago(atMs: Long, nowMs: Long, zone: ZoneId): String {
        val gap = nowMs - atMs
        if (gap < 60_000) return "Just now"
        if (gap < 3_600_000) return "${gap / 60_000} min ago"

        val day = Instant.ofEpochMilli(atMs).atZone(zone).toLocalDate()
        val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        val hours = gap / 3_600_000
        if (day == today) return if (hours == 1L) "1 hour ago" else "$hours hours ago"
        if (day == today.minusDays(1)) return "Yesterday"

        return (if (day.year == today.year) sameYear else otherYear).format(day)
    }
}

package com.mpaulrenlund.audiofool.core.history

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * How Listening History and Settings' History Sync panel word things: the desktop's
 * `ListeningHistoryViewModel` and `HistorySyncViewModel` (2026-12-02), with the
 * phone's own words where the desktop's name the PC or don't fit a phone.
 */
object HistoryWords {
    private val clock = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    private val date = DateTimeFormatter.ofPattern("MMM d", Locale.US)

    /**
     * The period switch's five slots, before the Year menu's. Not Last Year, which the
     * desktop offers: the Year menu holds that year (the user's call, 2026-12-15).
     */
    val slots: List<HistoryPeriod> = HistoryPeriods.all - HistoryPeriod.LastYear

    /**
     * A slot's word (the user's call, 2026-12-02: full words don't fit one row on a
     * phone): 1W · 1M · 3M · YTD · All. Last Year has no slot, so it keeps its full name.
     */
    fun shortLabel(period: HistoryPeriod): String = when (period) {
        HistoryPeriod.LastWeek -> "1W"
        HistoryPeriod.LastMonth -> "1M"
        HistoryPeriod.LastThreeMonths -> "3M"
        HistoryPeriod.YearToDate -> "YTD"
        HistoryPeriod.LastYear -> HistoryPeriods.label(period)
        HistoryPeriod.AllTime -> "All"
    }

    /**
     * The Year menu's slot after All (2026-12-14, as the desktop's Year word): "Year",
     * or the year chosen from the menu ("2021").
     */
    fun yearLabel(year: Int?): String = year?.toString() ?: "Year"

    /** What the three top lists say for a year chosen from the Year menu, as the desktop's. */
    fun yearEmptyText(year: Int): String = "Nothing played in $year."

    /** What the three top lists say with nothing in them. */
    fun emptyText(period: HistoryPeriod): String = when (period) {
        HistoryPeriod.LastWeek -> "Nothing played in the last week."
        HistoryPeriod.LastMonth -> "Nothing played in the last month."
        HistoryPeriod.LastThreeMonths -> "Nothing played in the last 3 months."
        HistoryPeriod.YearToDate -> "Nothing played this year yet."
        HistoryPeriod.LastYear -> "Nothing played last year."
        HistoryPeriod.AllTime -> "Nothing played yet."
    }

    /** "312 plays · 1,040 min". */
    fun figure(e: HistoryEntry): String = "${plays(e.plays)} · ${count(e.minutes)} min"

    fun plays(n: Long): String = if (n == 1L) "1 play" else "${count(n)} plays"

    /** 12,880. */
    fun count(n: Long): String = "%,d".format(Locale.US, n)

    /**
     * Listening History's line about the sync. Not set up: where the PC's plays would
     * come from (a tap opens Settings).
     */
    fun syncLine(setUp: Boolean, syncing: Boolean, error: String?, syncedAtMs: Long?, nowMs: Long, zone: ZoneId): String {
        if (!setUp) return "Recorded on this phone only. To add the PC's plays, set up History Sync in Settings."
        if (syncing) return "Syncing with GitHub…"
        if (error != null) return "Couldn't sync with GitHub. $error"
        if (syncedAtMs == null) return "Not synced with GitHub yet."

        val ago = HistoryTime.ago(syncedAtMs, nowMs, zone)
        return when {
            ago == "Just now" -> "Synced with GitHub just now."
            ago == "Yesterday" -> "Synced with GitHub yesterday."
            ago.first().isDigit() -> "Synced with GitHub $ago."
            else -> "Synced with GitHub on $ago."
        }
    }

    /** Settings' status line beside the dot: the desktop's History Sync window's. */
    fun syncStatus(setUp: Boolean, syncing: Boolean, syncedAtMs: Long?, nowMs: Long, zone: ZoneId): String {
        if (!setUp) return "Not set up: your listens are kept on this phone only."
        if (syncing) return "Syncing with GitHub…"
        if (syncedAtMs == null) return "Not synced yet."

        val at = Instant.ofEpochMilli(syncedAtMs).atZone(zone)
        val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
        return if (at.toLocalDate() == today) "Last synced at ${clock.format(at)}."
        else "Last synced on ${date.format(at)} at ${clock.format(at)}."
    }
}

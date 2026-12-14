package com.mpaulrenlund.audiofool.history

import com.mpaulrenlund.audiofool.core.history.HistoryPeriod
import com.mpaulrenlund.audiofool.core.history.Listen
import com.mpaulrenlund.audiofool.core.history.ListeningMatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Listening History's Year menu (2026-12-14, the desktop's `SelectYear`): a year chosen
 * shows that calendar year, the period words go unchosen, Recently Played stays, and
 * Last Year's own year chooses Last Year's slot (the user's call: it already reads it).
 */
class HistoryYearTest {
    private val zone = ZoneOffset.UTC
    private fun utc(y: Int, mo: Int, d: Int, h: Int = 12) = LocalDateTime.of(y, mo, d, h, 0).toInstant(zone).toEpochMilli()
    private val now = utc(2026, 11, 4, 15)

    private fun play(at: Long, title: String, heardMs: Long = 200_000) =
        Listen(at = at, device = "spotify", title = title, artist = "Opeth", album = "Damnation", albumArtist = "Opeth", lengthMs = 200_000, heardMs = heardMs)

    private val listens = listOf(
        play(utc(2026, 10, 1), "Windowpane"),
        play(utc(2025, 3, 1), "In My Time of Need"),
        play(utc(2021, 1, 1, 0), "Death Whispered a Lullaby"),
        play(utc(2021, 12, 31, 23), "Closure"),
        play(utc(2021, 6, 1), "Hope Leaves"),
        play(utc(2020, 6, 1), "To Rid the Disease", heardMs = 5_000), // a skip: 2020 holds no play
    )

    private fun of(period: HistoryPeriod, year: Int? = null) = HistoryState.of(listens, period, ListeningMatch.Empty, now, zone, year)

    @Test fun a_year_shows_that_calendar_year_and_no_period_word_is_chosen() {
        val s = of(HistoryPeriod.YearToDate, 2021)
        assertEquals(2021, s.year)
        assertEquals("2021", s.yearLabel)
        assertEquals(2021, s.tickedYear)
        assertEquals("3" to "Plays", s.tiles[0])
        assertEquals(listOf("Closure", "Hope Leaves", "Death Whispered a Lullaby").sorted(), s.topTracks.map { it.label }.sorted())
        assertEquals("Nothing played in 2019.", of(HistoryPeriod.YearToDate, 2019).topEmptyText)
    }

    @Test fun the_menu_lists_years_with_a_play_newest_first() {
        assertEquals(listOf(2026, 2025, 2021), of(HistoryPeriod.YearToDate).years)
    }

    @Test fun recently_played_does_not_follow_the_year() {
        assertEquals(of(HistoryPeriod.YearToDate).recent.map { it.label }, of(HistoryPeriod.YearToDate, 2021).recent.map { it.label })
    }

    @Test fun last_years_own_year_chooses_its_slot_and_is_ticked_there() {
        assertEquals(HistoryPeriod.LastYear to null, HistoryState.pick(2025, HistoryPeriod.YearToDate, now, zone))
        assertEquals(HistoryPeriod.AllTime to 2021, HistoryState.pick(2021, HistoryPeriod.AllTime, now, zone))
        assertEquals(HistoryPeriod.YearToDate to 2026, HistoryState.pick(2026, HistoryPeriod.YearToDate, now, zone))

        val last = of(HistoryPeriod.LastYear)
        assertEquals("Year", last.yearLabel)
        assertEquals(2025, last.tickedYear)
        assertNull(of(HistoryPeriod.YearToDate).tickedYear)
    }

    @Test fun a_sum_overtaken_by_a_newer_one_stops() {
        // The page passes `ensureActive()`; a cancelled sum throws from it (2026-12-14).
        var calls = 0
        org.junit.Assert.assertThrows(kotlinx.coroutines.CancellationException::class.java) {
            HistoryState.of(listens, HistoryPeriod.AllTime, ListeningMatch.Empty, now, zone) {
                if (++calls == 2) throw kotlinx.coroutines.CancellationException("a newer sum started")
            }
        }
        assertEquals(2, calls)
    }

    @Test fun the_switch_moves_at_once_and_a_period_leaves_the_year() {
        val ytd = of(HistoryPeriod.YearToDate)
        val moved = ytd.switchedTo(HistoryPeriod.YearToDate, 2021, now, zone)
        assertEquals(2021, moved.year)
        assertEquals(2021, moved.tickedYear)
        assertEquals(ytd.tiles, moved.tiles) // the figures follow once added up

        val back = moved.switchedTo(HistoryPeriod.LastYear, null, now, zone)
        assertNull(back.year)
        assertEquals("Year", back.yearLabel)
        assertEquals(2025, back.tickedYear)
    }
}

package com.mpaulrenlund.audiofool.core.history

import com.mpaulrenlund.audiofool.core.model.Track
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import kotlinx.serialization.json.put
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.net.URLDecoder
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Base64
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

// Ported from the desktop's tests/AudioFool.Core.Tests/HistoryTests.cs (2026-12-02):
// the rules, the tracker, the log, the totals and the GitHub sync. The Last.fm import
// stays on the desktop. Times are milliseconds; the desktop's 0.25 s ticks are 250 ms ones.

class HistoryTest {
    @get:Rule val temp = TemporaryFolder()

    private val dir: File get() = temp.root

    private fun utc(y: Int, mo: Int, d: Int, h: Int = 0, mi: Int = 0) =
        LocalDateTime.of(y, mo, d, h, mi).toInstant(ZoneOffset.UTC).toEpochMilli()

    private val t0 = utc(2026, 12, 2, 20)
    private val minute = 60_000L
    private val hour = 60 * minute
    private val day = 24 * hour

    private fun song(title: String, artist: String = "Opeth", album: String = "Damnation", path: String = "", seconds: Long = 240) = Track(
        filePath = path.ifEmpty { "/storage/Music/$artist/$album/$title.flac" },
        title = title,
        artist = artist,
        albumArtist = artist,
        album = album,
        durationMs = seconds * 1000,
    )

    private fun l(
        at: Long,
        heardMs: Long,
        title: String = "Windowpane",
        artist: String = "Opeth",
        album: String = "Damnation",
        device: String = "desktop",
        lengthMs: Long = 240_000,
    ) = Listen(at, device, title, artist, album, artist, lengthMs, heardMs)

    /** A clock that [play] moves on, as the desktop's `ref now`. */
    private class Clock(var now: Long)

    /** Plays a track from [fromS] to [toS] seconds in 250 ms ticks; returns the first listen ended. */
    private fun play(tracker: ListenTracker, fromS: Double, toS: Double, clock: Clock): Listen? {
        var ended: Listen? = null
        var s = fromS
        while (s <= toS + 1e-9) {
            clock.now += 250
            val result = tracker.advance((s * 1000).toLong(), clock.now)
            if (ended == null) ended = result
            s += 0.25
        }
        return ended
    }

    // ------------------------------------------------------------ the rules

    @Test fun a_play_is_a_minute_or_a_short_song_to_its_end() {
        val cases = listOf(
            Triple(59_999L, 240_000L, false),
            Triple(60_000L, 240_000L, true),
            Triple(60_000L, 0L, true), // length unknown: the minute rule
            Triple(28_000L, 30_000L, true), // a short song heard to its last two seconds
            Triple(27_999L, 30_000L, false),
            Triple(60_000L, 61_000L, true),
            Triple(59_000L, 61_000L, true), // just over a minute: the end still counts
            Triple(1_500L, 3_000L, true), // never less than half
            Triple(1_499L, 3_000L, false),
        )
        for ((heard, length, isPlay) in cases)
            assertEquals(isPlay, ListenRules.isPlay(heard, length), "$heard of $length")
    }

    // ------------------------------------------------------------ the tracker

    @Test fun a_listen_ends_when_the_next_song_starts_and_carries_the_time_heard() {
        val tracker = ListenTracker("phone")
        val clock = Clock(t0)
        assertNull(tracker.start(song("Windowpane"), 4 * minute, clock.now))
        play(tracker, 0.0, 70.0, clock)

        val ended = tracker.start(song("In My Time of Need"), 6 * minute, clock.now)

        assertNotNull(ended)
        assertEquals("Windowpane", ended.title)
        assertEquals(t0, ended.at)
        assertTrue(ended.heardMs in 69_500..70_500)
        assertTrue(ended.isPlay)
        assertEquals("phone", ended.device)
    }

    @Test fun a_skipped_song_is_recorded_for_its_seconds_but_is_no_play() {
        val tracker = ListenTracker("phone")
        val clock = Clock(t0)
        tracker.start(song("Windowpane"), 4 * minute, clock.now)
        play(tracker, 0.0, 20.0, clock)

        val ended = tracker.stop()

        assertNotNull(ended)
        assertFalse(ended.isPlay)
        assertTrue(ended.heardMs in 19_500..20_500)
    }

    @Test fun under_a_second_is_not_recorded() {
        val tracker = ListenTracker("phone")
        val clock = Clock(t0)
        tracker.start(song("Windowpane"), 4 * minute, clock.now)
        play(tracker, 0.0, 0.5, clock)

        assertNull(tracker.stop())
    }

    @Test fun a_seek_forward_is_not_listening() {
        val tracker = ListenTracker("phone")
        val clock = Clock(t0)
        tracker.start(song("Windowpane"), 4 * minute, clock.now)
        play(tracker, 0.0, 10.0, clock)
        play(tracker, 200.0, 210.0, clock)

        assertTrue(tracker.heardMs in 19_000..21_000)
    }

    @Test fun a_jump_back_to_the_start_ends_the_listen_and_begins_another() {
        val tracker = ListenTracker("phone")
        val clock = Clock(t0)
        tracker.start(song("Windowpane"), 4 * minute, clock.now)
        play(tracker, 0.0, 90.0, clock)

        val ended = play(tracker, 0.0, 5.0, clock)

        assertNotNull(ended)
        assertTrue(ended.isPlay)
        val next = tracker.stop()
        assertNotNull(next)
        assertNotEquals(ended.at, next.at)
        assertTrue(next.heardMs in 4_500..5_500)
    }

    @Test fun the_same_file_starting_again_before_a_play_carries_on_the_listen() {
        // Switching Bit-Perfect reopens the song through the track-change path.
        val tracker = ListenTracker("phone")
        val clock = Clock(t0)
        tracker.start(song("Windowpane"), 4 * minute, clock.now)
        play(tracker, 0.0, 40.0, clock)

        assertNull(tracker.start(song("Windowpane"), 4 * minute, clock.now))
        play(tracker, 0.0, 30.0, clock)

        val ended = tracker.stop()
        assertNotNull(ended)
        assertEquals(t0, ended.at)
        assertTrue(ended.isPlay)
    }

    @Test fun a_retag_mid_song_is_what_the_listen_carries() {
        val tracker = ListenTracker("phone")
        val clock = Clock(t0)
        tracker.start(song("Windowpain"), 4 * minute, clock.now)
        play(tracker, 0.0, 10.0, clock)

        assertTrue(tracker.retag(song("Windowpane", path = "/storage/Music/Opeth/Damnation/Windowpain.flac")))

        assertEquals("Windowpane", tracker.stop()!!.title)
    }

    @Test fun a_song_without_tags_goes_by_its_file_name() {
        val listen = Listen.from(Track(filePath = "/storage/Music/x/03 Untitled.mp3"), "phone", t0, 0, 5_000)

        assertEquals("03 Untitled", listen.title)
        assertEquals("", listen.artist)
        assertEquals(0, listen.lengthMs)
    }

    // ------------------------------------------------------------ the log

    @Test fun a_longer_copy_of_a_listen_replaces_a_shorter_one_and_never_the_reverse() {
        val log = ListenLog.load(dir.path, t0)
        log.add(l(t0, 30_000))
        log.add(l(t0, 90_000))
        log.add(l(t0, 45_000))

        assertEquals(90_000, log.all().single().heardMs)
    }

    @Test fun listens_are_filed_by_device_and_utc_month() {
        assertEquals("desktop-2026-12.json", ListenLog.fileNameFor(l(t0, 1_000)))
        assertEquals("phone-2026-11.json", ListenLog.fileNameFor(l(utc(2026, 11, 30, 23, 59), 1_000, device = "phone")))
        assertTrue(ListenLog.isFileName("phone-2026-11.json"))
        assertTrue(ListenLog.isFileName("lastfm-2025-12.json"))
        assertFalse(ListenLog.isFileName("README.md"))
        assertFalse(ListenLog.isFileName("../desktop-2026-11.json"))
    }

    @Test fun the_log_reads_back_what_it_saved() {
        val log = ListenLog.load(dir.path, t0)
        log.add(l(t0, 70_000))
        log.add(l(utc(2026, 11, 2, 20), 80_000, title = "Death Whispered a Lullaby"))
        log.save()

        assertFalse(log.hasUnsaved)
        assertTrue(File(dir, "desktop-2026-12.json").exists())
        assertTrue(File(dir, "desktop-2026-11.json").exists())

        val again = ListenLog.load(dir.path, t0)
        assertEquals(2, again.all().size)
        assertFalse(again.hasUnsaved)
        assertTrue(again.all().any { it.title == "Death Whispered a Lullaby" && it.heardMs == 80_000L })
    }

    @Test fun the_file_format_is_the_one_both_apps_share() {
        val json = ListenLog.serialize(listOf(l(1764705600000, 70_000))).toString(Charsets.UTF_8)
        val root = Json.parseToJsonElement(json).jsonObject

        assertEquals(1, root["version"]!!.jsonPrimitive.int)
        val listen = (root["listens"] as JsonArray)[0].jsonObject
        assertEquals(1764705600000, listen["at"]!!.jsonPrimitive.long)
        assertEquals("desktop", listen["device"]!!.jsonPrimitive.content)
        assertEquals("Windowpane", listen["title"]!!.jsonPrimitive.content)
        assertEquals("Opeth", listen["artist"]!!.jsonPrimitive.content)
        assertEquals("Damnation", listen["album"]!!.jsonPrimitive.content)
        assertEquals("Opeth", listen["albumArtist"]!!.jsonPrimitive.content)
        assertEquals(240_000, listen["lengthMs"]!!.jsonPrimitive.long)
        assertEquals(70_000, listen["heardMs"]!!.jsonPrimitive.long)
        assertEquals(8, listen.size)
    }

    @Test fun a_file_the_desktop_wrote_is_read() {
        // System.Text.Json's way: CRLF, two-space indent, non-ASCII escaped, a blank album artist.
        val desktop = "{\r\n  \"version\": 1,\r\n  \"listens\": [\r\n    {\r\n      \"at\": 1764705600000,\r\n" +
            "      \"device\": \"lastfm\",\r\n      \"title\": \"Beyonc\\u00E9\",\r\n      \"artist\": \"A\",\r\n" +
            "      \"album\": \"\",\r\n      \"albumArtist\": \"\",\r\n      \"lengthMs\": 200000,\r\n      \"heardMs\": 200000\r\n    }\r\n  ]\r\n}"

        val listen = ListenLog.parse(desktop.toByteArray()).single()

        assertEquals("Beyoncé", listen.title)
        assertEquals("lastfm", listen.device)
        assertTrue(listen.isPlay)
    }

    @Test fun the_same_listens_give_the_same_bytes_whatever_the_order() {
        val a = ListenLog.serialize(listOf(l(3, 1_000), l(1, 1_000), l(2, 1_000)))
        val b = ListenLog.serialize(listOf(l(2, 1_000), l(3, 1_000), l(1, 1_000)))

        assertContentEquals(a, b)
    }

    @Test fun a_merge_says_what_each_side_lacked() {
        val log = ListenLog.load(dir.path, t0)
        log.add(l(1_000, 70_000))
        log.add(l(2_000, 70_000))
        val name = "desktop-1970-01.json"

        var result = log.merge(name, listOf(l(1_000, 70_000), l(3_000, 70_000)))
        assertTrue(result.gained)
        assertTrue(result.otherLacks)
        assertEquals(3, log.all().size)

        result = log.merge(name, listOf(l(1_000, 70_000), l(2_000, 70_000), l(3_000, 70_000)))
        assertFalse(result.gained)
        assertFalse(result.otherLacks)

        // The other copy heard less of a listen: it lacks the longer one.
        result = log.merge(name, listOf(l(1_000, 10_000), l(2_000, 70_000), l(3_000, 70_000)))
        assertFalse(result.gained)
        assertTrue(result.otherLacks)
    }

    @Test fun a_listen_added_before_the_files_are_read_is_kept_with_them() {
        // The app's start: playback may add while the files are still being read.
        ListenLog.load(dir.path, t0).apply { add(l(t0, 70_000, device = "phone")); save() }
        val log = ListenLog.open(dir.path)
        log.add(l(t0 + hour, 70_000, device = "phone"))

        log.save() // before the read: nothing is written over the file
        assertEquals(1, ListenLog.load(dir.path, t0).all().size)

        log.readSaved(t0)
        assertTrue(log.hasUnsaved)
        log.save()
        assertEquals(2, ListenLog.load(dir.path, t0).all().size)
    }

    @Test fun a_damaged_file_is_skipped_not_fatal() {
        File(dir, "phone-2026-12.json").writeText("{ not json")
        File(dir, "notes.json").writeText("{}")

        val log = ListenLog.load(dir.path, t0)

        assertTrue(log.all().isEmpty())
    }

    // ------------------------------------------------------------ the periods and totals

    @Test fun year_to_date_and_last_year_are_calendar_years_in_the_local_zone() {
        val zone = ZoneOffset.ofHours(-5)
        val now = utc(2026, 1, 1, 3) // still 31 Dec 2025 there

        val ytd = HistoryPeriods.range(HistoryPeriod.YearToDate, now, zone)
        assertEquals(utc(2025, 1, 1, 5), ytd.fromMs)
        assertEquals(now, ytd.toMs)

        val last = HistoryPeriods.range(HistoryPeriod.LastYear, now, zone)
        assertEquals(utc(2024, 1, 1, 5), last.fromMs)
        assertEquals(utc(2025, 1, 1, 5), last.toMs)
    }

    // Ported from the desktop's HistoryTests.A_year_is_a_calendar_year_in_the_local_zone_and_the_menu_lists_years_with_a_play.
    @Test fun a_year_is_a_calendar_year_in_the_local_zone_and_the_menu_lists_years_with_a_play() {
        val zone = ZoneOffset.ofHours(-5)

        val y = HistoryPeriods.yearRange(2023, zone)
        assertEquals(utc(2023, 1, 1, 5), y.fromMs)
        assertEquals(utc(2024, 1, 1, 5), y.toMs)

        val years = HistoryPeriods.years(
            listOf(
                l(utc(2024, 1, 1, 3), 200_000), // still 2023 there
                l(utc(2019, 6, 1), 200_000),
                l(utc(2025, 6, 1), 200_000),
                l(utc(2021, 6, 1), 5_000), // a skip only: no play that year
            ),
            zone,
        )

        assertEquals(listOf(2025, 2023, 2019), years)
    }

    @Test fun a_year_is_measured_as_last_year_is_and_counts_only_its_own_listens() {
        val zone = ZoneOffset.ofHours(-5)
        val now = utc(2026, 12, 2, 20)
        assertEquals(2025, HistoryPeriods.lastYear(now, zone))
        assertEquals(HistoryPeriods.range(HistoryPeriod.LastYear, now, zone), HistoryPeriods.yearRange(2025, zone))
        assertEquals(2025, HistoryPeriods.lastYear(utc(2026, 1, 1, 3), ZoneOffset.UTC))
        assertEquals(2024, HistoryPeriods.lastYear(utc(2026, 1, 1, 3), zone)) // still 2025 there

        val listens = listOf(
            l(utc(2023, 1, 1, 4), 200_000), // 23:00 on 31 Dec 2022 there
            l(utc(2023, 1, 1, 5), 200_000), // midnight there: in
            l(utc(2023, 7, 1), 100_000),
            l(utc(2024, 1, 1, 4, 59), 200_000), // a minute before midnight there: in
            l(utc(2024, 1, 1, 5), 200_000), // the next year
        )
        val range = HistoryPeriods.yearRange(2023, zone)
        val totals = ListenStats.summarize(listens, range.fromMs, range.toMs, top = 10).totals
        assertEquals(3, totals.plays)
        assertEquals(500_000, totals.heardMs)
    }

    @Test fun a_sum_calls_its_checkpoint_as_it_goes_and_stops_when_it_throws() {
        val listens = (1..10_000).map { l(t0 - it * minute, 200_000, title = "Song $it") }

        var calls = 0
        val full = ListenStats.summarize(listens, null, t0, top = 10, checkpoint = { calls++ })
        assertEquals(10_000, full.totals.plays)
        assertTrue(calls >= 3 + 10_000 / ListenStats.CHECK_EVERY, "checkpoint called $calls times")

        // A newer sum started: the phone's checkpoint throws, and this one goes no further.
        class Overtaken : RuntimeException()
        var seen = 0
        assertFailsWith<Overtaken> {
            ListenStats.summarize(listens, null, t0, top = 10, checkpoint = { if (++seen == 4) throw Overtaken() })
        }
        assertEquals(4, seen)
    }

    @Test fun the_rolling_periods_count_back_from_now() {
        val utc = ZoneOffset.UTC
        assertEquals(t0 - 7 * day, HistoryPeriods.range(HistoryPeriod.LastWeek, t0, utc).fromMs)
        assertEquals(t0 - 30 * day, HistoryPeriods.range(HistoryPeriod.LastMonth, t0, utc).fromMs)
        assertEquals(t0 - 90 * day, HistoryPeriods.range(HistoryPeriod.LastThreeMonths, t0, utc).fromMs)
        assertNull(HistoryPeriods.range(HistoryPeriod.AllTime, t0, utc).fromMs)
    }

    @Test fun totals_count_plays_and_every_second_heard() {
        val listens = listOf(
            l(t0 - hour, 120_000),
            l(t0 - 2 * hour, 30_000), // a skip: minutes, no play
            l(t0 - 3 * hour, 90_000, title = "Ending Credits", device = "phone"),
            l(t0 - 10 * day, 600_000), // outside the week
        )

        val week = ListenStats.summarize(listens, t0 - 7 * day, t0, top = 10)

        assertEquals(2, week.totals.plays)
        assertEquals(240_000, week.totals.heardMs)
        assertEquals(4, week.totals.minutes)
        assertEquals(1, week.totals.artists)
        assertEquals(1, week.totals.albums)
        assertEquals(2, week.totals.songs)

        val all = ListenStats.summarize(listens, null, t0, top = 10)
        assertEquals(3, all.totals.plays)
        assertEquals(14, all.totals.minutes)
    }

    @Test fun spellings_that_differ_only_loosely_are_one_line_named_as_last_heard() {
        val listens = listOf(
            l(1_000, 70_000, artist = "Beyonce & Jay-Z", title = "Drunk in Love"),
            l(2_000, 70_000, artist = "Beyoncé and JAY-Z", title = "Drunk In Love", device = "phone"),
        )

        val summary = ListenStats.summarize(listens, null, t0, top = 10)

        val artist = summary.artists.single()
        assertEquals("Beyoncé and JAY-Z", artist.name)
        assertEquals(2, artist.plays)
        val song = summary.songs.single()
        assertEquals("Drunk In Love", song.name)
        assertEquals("Beyoncé and JAY-Z", song.artist)
    }

    @Test fun top_lists_rank_by_plays_or_by_minutes() {
        val listens = listOf(
            l(1_000, 61_000, artist = "Short Songs"),
            l(2_000, 61_000, artist = "Short Songs"),
            l(3_000, 61_000, artist = "Short Songs"),
            l(4_000, 1_200_000, artist = "Long Songs", lengthMs = 1_300_000),
        )

        val byPlays = ListenStats.summarize(listens, null, t0, top = 10, order = HistoryOrder.Plays)
        assertEquals(listOf("Short Songs", "Long Songs"), byPlays.artists.map { it.name })

        val byMinutes = ListenStats.summarize(listens, null, t0, top = 10, order = HistoryOrder.Minutes)
        assertEquals(listOf("Long Songs", "Short Songs"), byMinutes.artists.map { it.name })
        assertEquals(20, byMinutes.artists[0].minutes)
    }

    @Test fun recent_lists_plays_newest_first() {
        val listens = listOf(l(1_000, 70_000, title = "A"), l(2_000, 5_000, title = "B"), l(3_000, 70_000, title = "C"))

        assertEquals(listOf("C", "A"), ListenStats.recent(listens, 10).map { it.title })
    }

    @Test fun times_are_worded_as_listening_history_shows_them() {
        val zone = ZoneId.of("UTC")
        assertEquals("Just now", HistoryTime.ago(t0 - 30_000, t0, zone))
        assertEquals("12 min ago", HistoryTime.ago(t0 - 12 * minute, t0, zone))
        assertEquals("1 hour ago", HistoryTime.ago(t0 - 90 * minute, t0, zone))
        assertEquals("5 hours ago", HistoryTime.ago(t0 - 5 * hour, t0, zone))
        assertEquals("Yesterday", HistoryTime.ago(t0 - day, t0, zone))
        assertEquals("Oct 30", HistoryTime.ago(utc(2026, 10, 30, 12), t0, zone))
        assertEquals("Dec 7, 2025", HistoryTime.ago(utc(2025, 12, 7, 12), t0, zone))
    }

    @Test fun the_period_switch_has_six_short_words_last_year_as_the_year() {
        val zone = ZoneId.of("UTC")
        assertEquals(
            listOf("1W", "1M", "3M", "YTD", "2025", "All"),
            HistoryPeriods.all.map { HistoryWords.shortLabel(it, t0, zone) },
        )
    }

    @Test fun rows_and_lines_are_worded_as_the_desktop_words_them() {
        val zone = ZoneId.of("UTC")
        assertEquals("312 plays · 1,040 min", HistoryWords.figure(HistoryEntry("Opeth", null, 312, 1_040 * minute + 59_000)))
        assertEquals("1 play · 4 min", HistoryWords.figure(HistoryEntry("Opeth", null, 1, 4 * minute)))
        assertEquals("Nothing played this year yet.", HistoryWords.emptyText(HistoryPeriod.YearToDate))
        assertEquals("Nothing played in 2025.", HistoryWords.yearEmptyText(2025))
        assertEquals("Year", HistoryWords.yearLabel(null))
        assertEquals("2021", HistoryWords.yearLabel(2021))

        assertEquals("Synced with GitHub 12 min ago.", HistoryWords.syncLine(true, false, null, t0 - 12 * minute, t0, zone))
        assertEquals("Synced with GitHub yesterday.", HistoryWords.syncLine(true, false, null, t0 - day, t0, zone))
        assertEquals("Synced with GitHub on Oct 30.", HistoryWords.syncLine(true, false, null, utc(2026, 10, 30, 12), t0, zone))
        assertEquals("Couldn't sync with GitHub. No internet connection.", HistoryWords.syncLine(true, false, "No internet connection.", null, t0, zone))
        assertTrue(HistoryWords.syncLine(false, false, null, null, t0, zone).startsWith("Recorded on this phone only."))

        assertEquals("Last synced at 19:48.", HistoryWords.syncStatus(true, false, t0 - 12 * minute, t0, zone))
        assertEquals("Last synced on Dec 1 at 20:00.", HistoryWords.syncStatus(true, false, t0 - day, t0, zone))
        assertEquals("Not set up: your listens are kept on this phone only.", HistoryWords.syncStatus(false, false, null, t0, zone))
    }

    // ------------------------------------------------------------ the recorder

    @Test fun the_recorder_saves_a_listen_in_progress_and_the_finished_one() {
        var now = t0
        val log = ListenLog.load(dir.path, t0)
        val recorder = ListenRecorder(log, "phone", clock = { now })
        val plays = ArrayList<Listen>()
        recorder.onPlayRecorded = { plays.add(it) }

        val track = song("Windowpane")
        recorder.trackStarted(track, track.durationMs)
        var ms = 250L
        while (ms <= 31_000) {
            now += 250
            recorder.advance(ms, track)
            ms += 250
        }

        val sofar = ListenLog.load(dir.path, t0).all().single()
        assertTrue(sofar.heardMs in 30_000..31_000)
        assertTrue(plays.isEmpty())

        while (ms <= 75_000) {
            now += 250
            recorder.advance(ms, track)
            ms += 250
        }
        recorder.stopped()
        recorder.flush()

        val done = ListenLog.load(dir.path, t0).all().single()
        assertTrue(done.heardMs in 74_500..75_500)
        assertEquals("phone-2026-12.json", dir.list()!!.single { it.endsWith(".json") })
        assertEquals(1, plays.size)
    }

    @Test fun the_recorder_skips_ticks_of_the_next_song_before_its_track_change() {
        val log = ListenLog.load(dir.path, t0)
        val recorder = ListenRecorder(log, "phone", clock = { t0 })
        val first = song("Windowpane")
        recorder.trackStarted(first, first.durationMs)
        var ms = 250L
        while (ms <= 70_000) {
            recorder.advance(ms, first)
            ms += 250
        }

        // Gapless: the audio is already on the next song, the change not yet told.
        recorder.advance(250, song("In My Time of Need"))
        recorder.advance(500, song("In My Time of Need"))
        recorder.stopped()

        assertTrue(log.all().single().isPlay)
    }

    @Test fun the_recorder_saves_through_the_background_it_is_given() {
        val log = ListenLog.load(dir.path, t0)
        val queued = ArrayList<() -> Unit>()
        val recorder = ListenRecorder(log, "phone", clock = { t0 }, background = { queued.add(it) })
        val track = song("Windowpane")
        recorder.trackStarted(track, track.durationMs)
        var ms = 250L
        while (ms <= 10_000) {
            recorder.advance(ms, track)
            ms += 250
        }
        recorder.stopped()

        assertFalse(File(dir, "phone-2026-12.json").exists())
        queued.forEach { it() }
        assertTrue(File(dir, "phone-2026-12.json").exists())
    }

    // ------------------------------------------------------------ the sync

    @Test fun two_devices_see_each_others_listens_through_the_repository() = runBlocking {
        val github = FakeGitHub()
        val (desktop, desktopSync) = device("desktop", github)
        val (phone, phoneSync) = device("phone", github)

        desktop.add(l(t0, 70_000))
        phone.add(l(t0 + 5 * minute, 80_000, device = "phone", title = "Ending Credits"))

        desktopSync.sync(t0)
        phoneSync.sync(t0)
        desktopSync.sync(t0)

        assertEquals(2, desktop.all().size)
        assertEquals(2, phone.all().size)
        assertEquals(listOf("desktop-2026-12.json", "phone-2026-12.json"), github.files.keys.sorted())
    }

    @Test fun a_sync_with_nothing_new_is_one_request() = runBlocking {
        val github = FakeGitHub()
        val (desktop, sync) = device("desktop", github)
        desktop.add(l(t0, 70_000))
        sync.sync(t0)
        github.requests.clear()

        val result = sync.sync(t0)

        assertEquals(listOf("GET listens"), github.requests)
        assertEquals(0, result.downloaded)
        assertEquals(0, result.uploaded)
    }

    @Test fun a_listen_added_since_the_last_sync_is_uploaded() = runBlocking {
        val github = FakeGitHub()
        val (desktop, sync) = device("desktop", github)
        desktop.add(l(t0, 70_000))
        sync.sync(t0)

        desktop.add(l(t0 + 10 * minute, 70_000))
        val result = sync.sync(t0)

        assertEquals(1, result.uploaded)
        assertEquals(2, ListenLog.parse(github.files.getValue("desktop-2026-12.json")).size)
    }

    @Test fun a_device_that_lost_its_files_gets_them_back_and_adds_to_them() = runBlocking {
        val github = FakeGitHub()
        val (old, oldSync) = device("phone", github)
        old.add(l(t0, 70_000, device = "phone"))
        oldSync.sync(t0)

        // Reinstalled: an empty folder, and a new listen before the first sync.
        val (fresh, freshSync) = device("phone", github, "fresh")
        fresh.add(l(t0 + hour, 70_000, device = "phone"))
        freshSync.sync(t0)

        assertEquals(2, fresh.all().size)
        assertEquals(2, ListenLog.parse(github.files.getValue("phone-2026-12.json")).size)
    }

    @Test fun a_file_written_meanwhile_by_the_other_side_is_merged_on_the_next_sync() = runBlocking {
        val github = FakeGitHub()
        val (a, aSync) = device("desktop", github, "a")
        a.add(l(t0, 70_000))
        aSync.sync(t0)

        val (b, bSync) = device("desktop", github, "b")
        b.add(l(t0 + minute, 70_000))
        github.conflictOnce = true

        val e = assertFailsWith<GitHubException> { bSync.sync(t0) }
        assertTrue(e.isConflict)

        // Theirs, ours, and the one the other write added.
        bSync.sync(t0)
        assertEquals(3, ListenLog.parse(github.files.getValue("desktop-2026-12.json")).size)
        assertEquals(3, b.all().size)
    }

    @Test fun files_the_phone_does_not_know_are_left_alone() = runBlocking {
        val github = FakeGitHub()
        github.files["README.md"] = "hello".toByteArray()
        github.files["lastfm-2025-12.json"] = ListenLog.serialize(listOf(l(utc(2025, 12, 7), 200_000, device = "lastfm")))
        val (phone, sync) = device("phone", github)

        sync.sync(t0)

        assertEquals("lastfm", phone.all().single().device)
        assertEquals(listOf("GET listens", "GET listens/lastfm-2025-12.json"), github.requests)
    }

    @Test fun a_rejected_token_is_said_plainly() = runBlocking {
        val github = FakeGitHub(status = 401)
        val (_, sync) = device("desktop", github)

        val e = assertFailsWith<GitHubException> { sync.sync(t0) }

        assertTrue(e.isAuthFailure)
        assertTrue("token" in e.message!!)
    }

    @Test fun the_token_is_sent_only_in_the_authorization_header() = runBlocking {
        val github = FakeGitHub()
        val (desktop, sync) = device("desktop", github)
        desktop.add(l(t0, 70_000))

        sync.sync(t0)

        assertTrue(github.seen.isNotEmpty())
        for (request in github.seen) {
            assertEquals("Bearer secret-token", request.authorization)
            assertFalse("secret-token" in request.url)
            assertFalse("secret-token" in (request.body ?: ""))
            assertFalse("secret-token" in request.toString())
        }
    }

    @Test fun the_blob_sha_is_gits() {
        // git hash-object of a file holding "hello\n".
        assertEquals("ce013625030ba8dba906f756967f9e9ca394464a", GitHubContents.blobSha("hello\n".toByteArray()))
    }

    @Test fun a_repository_is_owner_slash_name() {
        assertTrue(GitHubContents.isRepoName("mpaulrenlund/audiofool-listens"))
        assertTrue(GitHubContents.isRepoName(" owner/name "))
        assertFalse(GitHubContents.isRepoName("owner"))
        assertFalse(GitHubContents.isRepoName("https://github.com/owner/name"))
        assertFalse(GitHubContents.isRepoName("owner/name/extra"))
    }

    @Test fun a_pasted_address_gives_the_repository() {
        assertEquals("me/listens", GitHubContents.repoFromInput("me/listens"))
        assertEquals("me/listens", GitHubContents.repoFromInput("https://github.com/me/listens"))
        assertEquals("me/listens", GitHubContents.repoFromInput("https://github.com/me/listens.git"))
        assertEquals("me/listens", GitHubContents.repoFromInput(" github.com/me/listens/ "))
        assertNull(GitHubContents.repoFromInput("https://gitlab.com/me/listens"))
        assertNull(GitHubContents.repoFromInput("listens"))
        assertNull(GitHubContents.repoFromInput(""))
    }

    private fun device(device: String, github: FakeGitHub, folder: String? = null): Pair<ListenLog, ListenSync> {
        val root = File(dir, folder ?: device)
        val log = ListenLog.load(File(root, "listens").path, t0)
        val remote = GitHubContents("me/listens", "secret-token", github)
        return log to ListenSync(log, remote, File(root, "sync.json").path)
    }

    /** GitHub's contents API for one folder, in memory, refusing a write over a stale sha as GitHub does. */
    private inner class FakeGitHub(val status: Int = 200) : GitHubTransport {
        val files = HashMap<String, ByteArray>()
        val requests = ArrayList<String>()
        val seen = ArrayList<GitHubRequest>()
        var conflictOnce = false

        override fun send(request: GitHubRequest): GitHubAnswer {
            seen.add(request)
            assertTrue(request.authorization.startsWith("Bearer "))
            if (status != 200) return GitHubAnswer(status, "{}".toByteArray())

            val prefix = "https://api.github.com/repos/me/listens/contents/"
            assertTrue(request.url.startsWith(prefix))
            val path = URLDecoder.decode(request.url.removePrefix(prefix), "UTF-8")
            requests.add("${request.method} $path")

            if (request.method == "GET" && path == "listens") {
                if (files.isEmpty()) return GitHubAnswer(404, ByteArray(0))
                val list = buildJsonArray {
                    for ((name, bytes) in files)
                        add(buildJsonObject { put("name", name); put("sha", GitHubContents.blobSha(bytes)); put("type", "file") })
                }
                return json(list.toString())
            }

            val name = path.removePrefix("listens/")
            if (request.method == "GET") {
                assertTrue("raw" in request.accept)
                val bytes = files[name] ?: return GitHubAnswer(404, ByteArray(0))
                return GitHubAnswer(200, bytes)
            }

            val body = Json.parseToJsonElement(request.body!!).jsonObject
            val sha = (body["sha"] as? JsonPrimitive)?.content
            val have = files[name]
            val current = have?.let(GitHubContents::blobSha)
            if (conflictOnce || sha != current) {
                if (conflictOnce && have != null) {
                    // Someone else's write lands first.
                    val theirs = ListenLog.parse(have) + l(t0 + 30 * minute, 70_000, title = "Theirs")
                    files[name] = ListenLog.serialize(theirs)
                }
                conflictOnce = false
                return GitHubAnswer(409, "{}".toByteArray())
            }

            val content = Base64.getDecoder().decode(body["content"]!!.jsonPrimitive.content)
            files[name] = content
            return json(buildJsonObject { put("content", buildJsonObject { put("sha", GitHubContents.blobSha(content)) }) }.toString())
        }

        private fun json(text: String) = GitHubAnswer(200, text.toByteArray())
    }
}

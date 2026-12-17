package com.mpaulrenlund.audiofool.core.playback

import org.junit.Test
import java.util.TimeZone
import kotlin.test.assertEquals

// Debug's list of why the music stopped (0.33.3). New: the desktop has none.

class PauseLogTest {
    private val utc = TimeZone.getTimeZone("UTC")

    @Test fun newest_first_and_only_the_last_few() {
        val log = PauseLog(size = 2)
        log.add(1, "one")
        log.add(2, "two")
        log.add(3, "three")
        assertEquals(listOf("three", "two"), log.entries.map { it.text })
    }

    @Test fun saved_and_read_back() {
        val log = PauseLog()
        log.add(1_000, "unplugged · “Song” at 1:23")
        log.add(2_000, "a driver's note\nover two lines\tand a tab")
        assertEquals(log.entries, PauseLog.decode(log.encode()))
        assertEquals("a driver's note over two lines and a tab", log.entries.first().text)
    }

    @Test fun damaged_lines_are_left_out() {
        assertEquals(listOf(PauseLog.Entry(5, "fine")), PauseLog.decode("what\n5\tfine\nx\ty\n\n".toByteArray()))
        assertEquals(emptyList(), PauseLog.decode(ByteArray(0)))
    }

    @Test fun what_was_saved_goes_under_what_happened_since() {
        val log = PauseLog(size = 3)
        log.add(10, "new")
        log.addOlder(listOf(PauseLog.Entry(3, "c"), PauseLog.Entry(2, "b"), PauseLog.Entry(1, "a")))
        assertEquals(listOf("new", "c", "b"), log.entries.map { it.text })
    }

    @Test fun a_line_has_the_day_and_the_time() {
        assertEquals("17 Dec 14:03:22 · unplugged", PauseLog.line(PauseLog.Entry(1_797_516_202_000, "unplugged"), utc))
    }

    @Test fun a_pause_from_outside_names_the_button_then_the_app() {
        assertEquals("a media button (MEDIA_PAUSE) on \"UA2 Plus\"", PauseLog.outside("android", "MEDIA_PAUSE", "UA2 Plus", 300))
        assertEquals("a media button (MEDIA_PAUSE) through com.android.bluetooth", PauseLog.outside("com.android.bluetooth", "MEDIA_PAUSE", null, 0))
        assertEquals("Pause in the notification shade or on the lock screen", PauseLog.outside("com.android.systemui", "MEDIA_PAUSE", "UA2 Plus", 60_000))
        assertEquals("another app asked for a pause (com.example)", PauseLog.outside("com.example", null, null, 0))
        assertEquals("something outside the app asked for a pause", PauseLog.outside(null, null, null, 0))
    }

    @Test fun why_the_app_ended() {
        assertEquals("Android closed it to free memory · while playing", PauseLog.exit(3, null, true))
        assertEquals("closed by you (swiped away, or Force stop) (remove task) · while paused", PauseLog.exit(10, "remove task", false))
        assertEquals("Android closed it (reason 99)", PauseLog.exit(99, " ", null))
    }
}

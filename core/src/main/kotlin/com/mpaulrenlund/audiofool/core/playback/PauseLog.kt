package com.mpaulrenlund.audiofool.core.playback

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Why the music stopped, each time, for Statistics > Debug (0.33.3: it paused often through a
 * USB DAC on the S24, and nothing said which of a dozen causes it was). Newest first, the last
 * [size] kept, and saved, since one of the causes is Android ending the app. New here.
 */
class PauseLog(private val size: Int = SIZE) {
    data class Entry(val atMs: Long, val text: String)

    var entries: List<Entry> = emptyList()
        private set

    /** Text goes on one line: the file holds an entry a line. */
    fun add(atMs: Long, text: String) {
        entries = (listOf(Entry(atMs, text.replace(BREAKS, " ").trim())) + entries).take(size)
    }

    /** What was saved before this start, read a moment after it: goes under what has happened since. */
    fun addOlder(saved: List<Entry>) {
        entries = (entries + saved).take(size)
    }

    fun encode(): ByteArray = entries.joinToString("") { "${it.atMs}\t${it.text}\n" }.toByteArray()

    companion object {
        const val SIZE = 30

        /** A media button's pause reaches the app as a plain one up to a double-tap's wait later. */
        const val KEY_WINDOW_MS = 1_500L

        private val BREAKS = Regex("[\\r\\n\\t]+")

        /** The saved entries; a line that isn't one is left out. */
        fun decode(bytes: ByteArray): List<Entry> = String(bytes).lines().mapNotNull { line ->
            val at = line.substringBefore('\t', "").toLongOrNull() ?: return@mapNotNull null
            Entry(at, line.substringAfter('\t'))
        }

        /** "17 Dec 14:03:22", on the phone's clock. */
        fun time(atMs: Long, zone: TimeZone = TimeZone.getDefault()): String =
            SimpleDateFormat("d MMM HH:mm:ss", Locale.ENGLISH).apply { timeZone = zone }.format(Date(atMs))

        fun line(entry: Entry, zone: TimeZone = TimeZone.getDefault()): String = "${time(entry.atMs, zone)} · ${entry.text}"

        /**
         * A pause that came through the media session, in words: the [key] if one was pressed just
         * before ([keyAgoMs]), on [device] if it has a name; else the app that asked ([by]).
         */
        fun outside(by: String?, key: String?, device: String?, keyAgoMs: Long): String = when {
            key != null && keyAgoMs in 0..KEY_WINDOW_MS ->
                "a media button ($key)" + (device?.takeIf { it.isNotBlank() }?.let { " on \"$it\"" } ?: by?.let { " through $it" } ?: "")
            by == "com.android.systemui" -> "Pause in the notification shade or on the lock screen"
            by == "com.android.bluetooth" -> "a Bluetooth device asked for a pause"
            by != null -> "another app asked for a pause ($by)"
            else -> "something outside the app asked for a pause"
        }

        /**
         * Why Android says the app ended, from `ApplicationExitInfo`: its [reason] number, the
         * [description] if it gave one, and whether the music was playing ([playing]: null when
         * not known, a build before 0.33.3).
         */
        fun exit(reason: Int, description: String?, playing: Boolean?): String {
            val words = when (reason) {
                1 -> "the app closed itself"
                2 -> "Android killed it (a signal)"
                3 -> "Android closed it to free memory"
                4 -> "the app crashed"
                5 -> "the app crashed in native code"
                6 -> "the app stopped answering"
                7 -> "the app couldn't start"
                8 -> "a permission changed"
                9 -> "Android closed it for using too much power or processor"
                10 -> "closed by you (swiped away, or Force stop)"
                11 -> "the phone's user was switched or stopped"
                12 -> "something it depends on ended"
                14 -> "Android closed it while frozen in the background"
                15 -> "the app was turned off or changed"
                16 -> "the app was updated"
                else -> "Android closed it (reason $reason)"
            }
            val said = description?.replace(BREAKS, " ")?.trim()?.takeIf { it.isNotEmpty() }?.let { " ($it)" } ?: ""
            return words + said + when (playing) {
                true -> " · while playing"
                false -> " · while paused"
                null -> ""
            }
        }
    }
}

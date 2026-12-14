package com.mpaulrenlund.audiofool.core.history

import com.mpaulrenlund.audiofool.core.library.SafeFile
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * Every listen this phone knows of, its own and the other devices', kept as one JSON
 * file per device and month: `desktop-2026-12.json`, `phone-2026-12.json`,
 * `lastfm-2026-01.json`. A device only ever adds to its own files; the others' arrive
 * through [ListenSync]. The same names are used in the GitHub repository, so a file is
 * the unit of sync.
 *
 * Two copies of one file are put together by [merge]: every listen in either, and for a
 * listen in both (same device and start), the one heard longer. So no copy ever loses a
 * listen, and merging in any order gives the same result.
 *
 * Thread-safe: playback adds on the main thread while a sync runs in the background.
 * Ported from the desktop's `AudioFool.Core/History/ListenLog.cs`; files are saved with
 * [SafeFile] (`.bak` beside each), as the desktop's `SafeJsonFile`.
 */
class ListenLog private constructor(val folder: String) {
    private val gate = Any()
    private val saveGate = Any()
    private val files = HashMap<String, HashMap<String, Listen>>()
    private val unsaved = HashSet<String>()

    /** The files on disk have been read: until then [save] writes nothing, so a file is never saved over unread. */
    @Volatile
    var isLoaded = false
        private set

    /** Called, on whichever thread made the change, when listens were added or changed. */
    @Volatile
    var onChanged: (() -> Unit)? = null

    fun all(): List<Listen> = synchronized(gate) { files.values.flatMap { it.values } }

    fun fileNames(): List<String> = synchronized(gate) { files.keys.toList() }

    /**
     * Adds a listen, or updates one already there (a listen in progress is saved as it
     * goes). A shorter copy never replaces a longer one.
     */
    fun add(listen: Listen) {
        val changed = synchronized(gate) { mergeInto(fileNameFor(listen), listOf(listen)) }
        if (changed) onChanged?.invoke()
    }

    /** What [merge] found: whether this log gained anything, and whether the other copy lacks anything this log has. */
    data class MergeResult(val gained: Boolean, val otherLacks: Boolean)

    /**
     * Puts another copy of a file (from the repository) together with this one. The
     * other copy lacking something means it needs uploading.
     */
    fun merge(fileName: String, other: List<Listen>): MergeResult {
        val result = synchronized(gate) {
            val gained = mergeInto(fileName, other)
            val theirs = HashMap<String, Long>()
            for (l in other) theirs.merge(l.key, l.heardMs, ::maxOf)
            val otherLacks = files[fileName]?.values?.any { l -> (theirs[l.key] ?: -1) < l.heardMs } == true
            MergeResult(gained, otherLacks)
        }
        if (result.gained) onChanged?.invoke()
        return result
    }

    /** One file's listens as JSON: oldest first, so the same listens always give the same bytes. */
    fun serialize(fileName: String): ByteArray = synchronized(gate) { serialize(files[fileName]?.values ?: emptyList()) }

    /**
     * Writes every file changed since the last save. Throws as file calls do; a file
     * that failed stays unsaved for the next call.
     */
    fun save() {
        // Only a copy of the listens is taken under the log's lock; the bytes are made and
        // written outside it, so playback adding a listen (and Listening History reading
        // them) never waits on JSON or the disk. A first sync bringing 92 months of an
        // import made the bytes for ~65,000 listens under the lock: 45 to 98 ms on the PC,
        // up to ~0.4 s on a phone (2026-12-14).
        synchronized(saveGate) {
            if (!isLoaded) return
            val copies = synchronized(gate) {
                unsaved.map { it to files.getValue(it).values.toList() }.also { unsaved.clear() }
            }
            val pending = copies.map { (name, listens) -> name to serialize(listens) }
            for ((i, item) in pending.withIndex()) {
                try {
                    SafeFile.write(File(folder, item.first).path) { it.write(item.second) }
                } catch (e: IOException) {
                    synchronized(gate) { pending.drop(i).forEach { unsaved.add(it.first) } }
                    throw e
                }
            }
        }
    }

    val hasUnsaved: Boolean get() = synchronized(gate) { unsaved.isNotEmpty() }

    /**
     * Reads every month file in [folder] into this log, once. Never throws; a damaged
     * file is moved aside by [SafeFile]. Listens added before it are kept, and saved by
     * the next [save] together with what was read.
     */
    fun readSaved(nowUtcMs: Long) {
        synchronized(saveGate) {
            if (isLoaded) return
            val names = File(folder).list()?.filter(::isFileName)?.sorted() ?: emptyList()
            for (name in names) {
                val (listens, _) = SafeFile.read(File(folder, name).path, nowUtcMs, ::parse)
                if (listens == null) continue
                synchronized(gate) {
                    // What was just read is what is on disk, unless playback added to it meanwhile.
                    val pending = name in unsaved
                    mergeInto(name, listens)
                    if (!pending) unsaved.remove(name)
                }
            }
            isLoaded = true
        }
        onChanged?.invoke()
    }

    private fun mergeInto(fileName: String, listens: Iterable<Listen>): Boolean {
        val file = files.getOrPut(fileName) { HashMap() }
        var changed = false
        for (listen in listens) {
            if (listen.at <= 0 || listen.heardMs < 0 || listen.device.isEmpty()) continue

            val have = file[listen.key]
            if (have != null && have.heardMs >= listen.heardMs) continue

            file[listen.key] = listen
            changed = true
        }
        if (changed) unsaved.add(fileName)
        return changed
    }

    @Serializable
    private class ListenFile(val version: Int = 0, val listens: List<Listen>? = null)

    companion object {
        const val FORMAT_VERSION = 1

        private val fileNamePattern = Regex("^[a-z0-9_]+-\\d{4}-\\d{2}\\.json$")
        private val month = DateTimeFormatter.ofPattern("yyyy-MM").withZone(ZoneOffset.UTC)

        @OptIn(ExperimentalSerializationApi::class)
        private val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            encodeDefaults = true
            prettyPrint = true
            prettyPrintIndent = "  "
        }

        /** Reads every month file in [folder]. Never throws; a damaged file is moved aside by [SafeFile]. */
        fun load(folder: String, nowUtcMs: Long): ListenLog = open(folder).also { it.readSaved(nowUtcMs) }

        /**
         * A log for [folder] with nothing read yet: playback can add to it at once while
         * [readSaved] reads the files in the background (the app's start). Saves wait
         * for that read.
         */
        fun open(folder: String): ListenLog = ListenLog(folder)

        /** The month file a listen belongs in: its device and its UTC month. */
        fun fileNameFor(listen: Listen): String = "${listen.device}-${month.format(Instant.ofEpochMilli(listen.at))}.json"

        /** A name this log would write: device, year and month. Anything else in the folder or the repository is left alone. */
        fun isFileName(name: String): Boolean = fileNamePattern.matches(name)

        fun serialize(listens: Iterable<Listen>): ByteArray {
            val sorted = listens.sortedWith(compareBy<Listen> { it.at }.thenBy { it.device })
            return json.encodeToString(ListenFile.serializer(), ListenFile(FORMAT_VERSION, sorted)).toByteArray(Charsets.UTF_8)
        }

        /** A file's listens; throws [SerializationException] (an [IllegalArgumentException]) when it isn't one. */
        fun parse(bytes: ByteArray): List<Listen> =
            json.decodeFromString(ListenFile.serializer(), bytes.toString(Charsets.UTF_8).removePrefix("\uFEFF")).listens
                ?: throw SerializationException("Not a listens file.")
    }
}

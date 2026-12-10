package com.mpaulrenlund.audiofool.library

import android.os.SystemClock
import com.mpaulrenlund.audiofool.core.library.LibraryCache
import com.mpaulrenlund.audiofool.core.library.LibraryRelocator
import com.mpaulrenlund.audiofool.core.library.LibraryScanner
import com.mpaulrenlund.audiofool.core.library.MusicLibrary
import com.mpaulrenlund.audiofool.core.library.Paths
import com.mpaulrenlund.audiofool.core.library.RescanOutcome
import com.mpaulrenlund.audiofool.core.library.SafeFile
import com.mpaulrenlund.audiofool.core.library.ScanProgress
import com.mpaulrenlund.audiofool.core.library.ScanSummary
import com.mpaulrenlund.audiofool.core.library.TagReader
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.settings.MusicFolder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedQueue
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/** What the screens show of the library. */
data class LibraryState(
    /** Null until the cache (or the first scan) has given a library. */
    val library: MusicLibrary? = null,
    /** Included folders the last scan couldn't reach; their tracks are kept, shown as unavailable. */
    val unavailableFolders: List<String> = emptyList(),
    val scanning: Boolean = false,
    val progress: ScanProgress? = null,
    /** The running scan is one the user asked for (Rescan Library, Settings' refresh), so the headers show it from the start (0.7.0). */
    val asked: Boolean = false,
    /** How the last rescan the user asked for ended, shown in the headers for a few seconds (0.7.0). */
    val outcome: RescanOutcome? = null,
    val stats: LibraryStats = LibraryStats(),
) {
    /** Whether a track sits on a folder that can't be reached right now (a removed SD card). */
    fun isUnavailable(track: Track): Boolean = unavailableFolders.any { LibraryRelocator.isUnder(track.filePath, it) }
}

/** The numbers the debug screen shows, for the user to report back from the phone. */
data class LibraryStats(
    /** Reading the cache and building the library from it (ms); null without a cache. */
    val cacheLoadMs: Long? = null,
    val cacheTracks: Int = 0,
    val cacheBytes: Long = 0,
    val lastScanMs: Long? = null,
    val lastScanSummary: ScanSummary? = null,
    val scans: Int = 0,
)

/**
 * Loads the library from the cache at once, then rescans in the background and
 * saves the cache when something changed: the desktop's start-up, from its
 * `LibraryCache` and `LibraryScanner`. A folder that can't be reached keeps its
 * tracks, carried over from the cache; a folder left out of the list keeps them
 * too, hidden, so ticking it again needs no scan.
 */
class LibraryRepository(
    private val cachePath: String,
    private val scope: CoroutineScope,
    private val folders: () -> List<MusicFolder>,
) {
    private val scanner = LibraryScanner(TagReader(TagLibNative), parallelism = 4)
    private val scanLock = Mutex()
    private var scanJob: Job? = null

    private val _state = MutableStateFlow(LibraryState())
    val state: StateFlow<LibraryState> = _state.asStateFlow()

    /** Every track the library knows, shown or not, for the next scan to reuse. */
    @Volatile private var known: List<Track> = emptyList()

    /**
     * Rescans the user asked for, and the last one a finished scan answered. A
     * scan replaced by another (a card mounted meanwhile) leaves its ask to the next.
     */
    @Volatile private var asks = 0
    @Volatile private var answered = 0
    private var outcomeJob: Job? = null

    private fun included() = folders().filter { it.included }.map { it.path }

    /** Reads the cache (on the caller's thread, so call it off the main one), then starts a rescan. */
    fun start() {
        val began = SystemClock.uptimeMillis()
        val cache = LibraryCache.load(cachePath)
        if (cache != null) {
            known = cache.tracks
            val library = LibraryScanner.build(shown(cache.tracks))
            _state.update {
                it.copy(
                    library = library,
                    stats = it.stats.copy(
                        cacheLoadMs = SystemClock.uptimeMillis() - began,
                        cacheTracks = cache.tracks.size,
                        cacheBytes = File(cachePath).length(),
                    ),
                )
            }
        }
        rescan(rereadTags = cache?.needsReread == true)
    }

    /**
     * Scans the included folders again; tags are reused for files whose size and date haven't changed.
     * One the user [asked] for shows in the headers from the start, and how it ended after (0.7.0).
     */
    fun rescan(rereadTags: Boolean = false, asked: Boolean = false) = startScan(rereadTags, asked, showKnownFirst = false)

    private fun startScan(rereadTags: Boolean, asked: Boolean, showKnownFirst: Boolean) {
        if (asked) asks++
        scanJob?.cancel()
        scanJob = scope.launch {
            scanLock.withLock {
                // The folder list changed: what is already known for the new list first. Built here,
                // off the main thread (27,000 songs on the M21), and under the lock, so it can't land
                // after a scan's own result (the code review of 2026-12-09).
                if (showKnownFirst) {
                    val library = LibraryScanner.build(shown(known))
                    _state.update { it.copy(library = library) }
                }
                val ask = asks
                val showing = ask > answered
                val included = included()
                val all = folders().map { it.path }
                val shownBefore = if (showing) shown(known) else emptyList()
                if (showing) outcomeJob?.cancel()
                _state.update { it.copy(scanning = true, progress = null, asked = showing, outcome = if (showing) null else it.outcome) }
                val began = SystemClock.uptimeMillis()
                try {
                    // A first scan (no cache) shows the library as it is found; later
                    // scans show the cached library until they finish.
                    val found = if (known.isEmpty()) ConcurrentLinkedQueue<Track>() else null
                    val result = coroutineScope {
                        val asFound = found?.let { launch { showAsFound(it) } }
                        try {
                            scanner.scan(
                                rootFolders = included,
                                known = known.associateBy { Paths.key(it.filePath) },
                                progress = { p -> _state.update { it.copy(progress = p) } },
                                rereadTags = rereadTags,
                                onRead = found?.let { q -> { t: Track -> q.add(t) } },
                            )
                        } finally {
                            // Stopped before the result is shown, so a late partial can't replace it.
                            asFound?.cancelAndJoin()
                        }
                    }
                    // Tracks of folders that are listed but left out stay known; tracks
                    // of folders no longer listed at all are dropped (MusicFolderList).
                    val leftOut = known.filter { t ->
                        included.none { LibraryRelocator.isUnder(t.filePath, it) } &&
                            all.any { LibraryRelocator.isUnder(t.filePath, it) }
                    }
                    val before = known.size
                    known = result.library.allTracks + leftOut
                    if (com.mpaulrenlund.audiofool.BuildConfig.DEBUG && result.library.allTracks.size <= 200) {
                        // For checking tags on the emulator: one line per track in logcat.
                        for (t in result.library.allTracks) android.util.Log.d("AudioFoolScan", t.toCheckLine())
                    }
                    if (result.summary.anyChanges || known.size != before || !File(cachePath).exists()) {
                        LibraryCache.from(all, known, System.currentTimeMillis()).save(cachePath)
                    }
                    val outcome = if (showing) {
                        answered = ask
                        RescanOutcome.of(shownBefore, result.library.allTracks, result.summary.read, result.unavailableFolders.size)
                    } else {
                        null
                    }
                    _state.update {
                        it.copy(
                            library = result.library,
                            unavailableFolders = result.unavailableFolders,
                            scanning = false,
                            progress = null,
                            asked = false,
                            outcome = outcome ?: it.outcome,
                            stats = it.stats.copy(
                                lastScanMs = SystemClock.uptimeMillis() - began,
                                lastScanSummary = result.summary,
                                scans = it.stats.scans + 1,
                                cacheBytes = File(cachePath).length(),
                            ),
                        )
                    }
                    if (outcome != null) {
                        outcomeJob = scope.launch {
                            delay(OUTCOME_SHOWN_MS)
                            _state.update { if (it.outcome === outcome) it.copy(outcome = null) else it }
                        }
                    }
                } finally {
                    _state.update { it.copy(scanning = false, progress = null, asked = false) }
                }
            }
        }
    }

    /**
     * While a first scan reads tags, shows what it has read so far, rebuilt every
     * [AS_FOUND_MS] or so: less often when a rebuild takes long, as it does with
     * tens of thousands of tracks on the M21.
     */
    private suspend fun showAsFound(found: Collection<Track>) {
        var count = 0
        var wait = AS_FOUND_MS
        while (true) {
            delay(wait)
            val tracks = found.toList()
            if (tracks.size == count) continue
            val began = SystemClock.uptimeMillis()
            val library = LibraryScanner.build(tracks)
            count = tracks.size
            _state.update { it.copy(library = library) }
            wait = maxOf(AS_FOUND_MS, 4 * (SystemClock.uptimeMillis() - began))
        }
    }

    /**
     * The folder list changed: show what is already known for the new list at
     * once, then scan for the rest.
     */
    fun foldersChanged() = startScan(rereadTags = false, asked = false, showKnownFirst = true)

    /**
     * Edit Tags saved [track]'s file (spec 5.4): the library holds it as read again,
     * the screens show it and the cache keeps it, with no rescan (the desktop's
     * `ReplaceTracksInLibrary`). After a running scan, which may have read the file
     * before the save: the scan's result is then corrected, as the desktop keeps the
     * edits it made during one.
     */
    fun retagged(track: Track) {
        scope.launch {
            scanLock.withLock {
                val key = Paths.key(track.filePath)
                if (known.none { Paths.key(it.filePath) == key }) return@withLock
                known = known.map { if (Paths.key(it.filePath) == key) track else it }
                val library = LibraryScanner.build(shown(known))
                _state.update { it.copy(library = library) }
                LibraryCache.from(folders().map { it.path }, known, System.currentTimeMillis()).save(cachePath)
            }
        }
    }

    /** Forgets the cache, so the next start reads every tag (the debug screen's way to time a full scan). */
    fun deleteCache() {
        File(cachePath).delete()
        File(SafeFile.backupPathFor(cachePath)).delete()
        known = emptyList()
    }

    private companion object {
        const val AS_FOUND_MS = 1500L

        /** How long the headers show how a rescan the user asked for ended. */
        const val OUTCOME_SHOWN_MS = 4000L
    }

    private fun shown(tracks: List<Track>): List<Track> {
        val included = included()
        return tracks.filter { t -> included.any { LibraryRelocator.isUnder(t.filePath, it) } }
    }
}

/** Every field a scan read, on one line, for the emulator check. */
private fun Track.toCheckLine(): String =
    "${Paths.fileName(filePath)} | kind=$kind | title=$title | artist=$artist | albumArtist=$albumArtist | album=$album | " +
        "track=$trackNumber/$trackCount | disc=$discNumber/$discCount | year=$year | date=$releaseDate | ms=$durationMs | " +
        "rate=$sampleRate | bits=$bitDepth | kbps=$bitrate | folderArt=${folderArtPath?.let(Paths::fileName)}"

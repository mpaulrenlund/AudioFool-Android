package com.mpaulrenlund.audiofool

import android.app.Application
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mpaulrenlund.audiofool.core.genius.GeniusClient
import com.mpaulrenlund.audiofool.core.genius.GeniusLookup
import com.mpaulrenlund.audiofool.core.youtube.YouTubeClient
import com.mpaulrenlund.audiofool.core.youtube.YouTubeLookup
import com.mpaulrenlund.audiofool.core.library.DriveChange
import com.mpaulrenlund.audiofool.core.net.NetworkError
import com.mpaulrenlund.audiofool.equalizer.Equalizer
import com.mpaulrenlund.audiofool.genius.Genius
import com.mpaulrenlund.audiofool.youtube.YouTubeSetup
import com.mpaulrenlund.audiofool.youtube.YouTubeStore
import com.mpaulrenlund.audiofool.core.lyrics.LrcLibClient
import com.mpaulrenlund.audiofool.core.lyrics.OnlineLyrics
import com.mpaulrenlund.audiofool.lyrics.SongLyrics
import com.mpaulrenlund.audiofool.history.HistoryStore
import com.mpaulrenlund.audiofool.history.Listens
import com.mpaulrenlund.audiofool.history.ListeningHistory
import com.mpaulrenlund.audiofool.library.LibraryRepository
import com.mpaulrenlund.audiofool.playlists.Playlists
import com.mpaulrenlund.audiofool.settings.AppSettings
import com.mpaulrenlund.audiofool.settings.MusicFolder
import com.mpaulrenlund.audiofool.storage.Leftovers
import com.mpaulrenlund.audiofool.storage.Storage
import com.mpaulrenlund.audiofool.theme.AppTokens
import com.mpaulrenlund.audiofool.art.CoverColors
import com.mpaulrenlund.audiofool.art.Thumbnails
import com.mpaulrenlund.audiofool.cast.Casting
import com.mpaulrenlund.audiofool.core.playback.ResumePoint
import com.mpaulrenlund.audiofool.playback.AppExits
import com.mpaulrenlund.audiofool.playback.Listening
import com.mpaulrenlund.audiofool.playback.NowPlaying
import com.mpaulrenlund.audiofool.playback.OutputRoutes
import com.mpaulrenlund.audiofool.playback.PlaybackService
import com.mpaulrenlund.audiofool.playback.Player
import com.mpaulrenlund.audiofool.playback.SystemControls
import com.mpaulrenlund.audiofool.playback.TrackAnalyzer
import com.mpaulrenlund.audiofool.playback.UsbDac
import com.mpaulrenlund.audiofool.playback.UsbDriver
import com.mpaulrenlund.audiofool.playback.WaveformReader
import com.mpaulrenlund.audiofool.ui.ArtSources
import com.mpaulrenlund.audiofool.core.updates.ApkDownload
import com.mpaulrenlund.audiofool.core.updates.GitHubReleases
import com.mpaulrenlund.audiofool.updates.Updates
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File

/**
 * The process: settings, tokens and the library, made once. The library cache
 * starts loading here, before the first screen, so a cold start can show it at once.
 */
class AudioFoolApp : Application() {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var settings: AppSettings
        private set
    lateinit var library: LibraryRepository
        private set
    val tokens: AppTokens by lazy { AppTokens.get(assets) }
    val startTimes = StartTimes()
    val nowPlaying = NowPlaying()

    // Before `player`, which delegates to it; kept so a volume's eject can ask whether there is a player yet.
    private val playerLazy = lazy {
        Player(
            context = this,
            state = nowPlaying,
            scope = scope,
            resumePath = File(noBackupFilesDir, "resume.json").path,
            pausesPath = File(noBackupFilesDir, "pauses.txt").path,
            waveforms = WaveformReader(File(noBackupFilesDir, WAVEFORMS)),
            routes = OutputRoutes(this, usbDriver),
            settings = settings,
        ).also { p ->
            usbDriver.onChange = {
                p.usbChanged()
                syncVolumeKeys()
                // Taken or given back: the service stays in the foreground while the DAC is held (0.4.7).
                PlaybackService.running?.update()
            }
            usbDriver.onAllowed = p::usbAllowed
            // The built-in equalizer (2026-12-08): what it plays from the first song on, and every change after.
            p.setEqualizer(equalizer.heard)
            equalizer.onChange = p::setEqualizer
            p.watchers.add(listening)
            p.watchers.add(listens)
            p.onChange = {
                systemControls.update()
                PlaybackService.sync(this, p.state.isPlaying)
                // Play On: the Wi-Fi and the CPU stay awake while a Cast device plays.
                casting.playbackChanged()
            }
        }
    }

    /** The queue and playback (spec 6.1); the output stage starts on the first play. */
    val player: Player by playerLazy

    /**
     * The built-in equalizer (2026-12-08, spec 6.7): its presets in `no_backup/eq/` (the user's
     * four Peace presets copied in the first time), the preset in use and on/off in
     * SharedPreferences `equalizer`.
     */
    val equalizer: Equalizer by lazy {
        Equalizer(File(noBackupFilesDir, "eq"), getSharedPreferences(Equalizer.PREFS, MODE_PRIVATE), assets, scope)
    }

    /** Play On (spec 6.6, 2026-12-04): Google Cast devices on the Wi-Fi, and the one the queue plays on. */
    val casting: Casting by lazy { Casting(this, { player }, nowPlaying).also { it.onKeysChanged = ::syncVolumeKeys } }

    /** True Bit-Perfect on the S24: the app's own driver for the USB DAC (0.4.0), made with the player. */
    val usbDriver: UsbDriver by lazy { UsbDriver(this) }

    /** The USB DAC as Statistics > Debug shows it (0.3.0), with what the driver is doing. */
    val usbDac: UsbDac by lazy { UsbDac(this, driverStatus = { if (playerLazy.isInitialized()) usbDriver.status() else listOf("not started yet (starts with the player)") }) }

    /** The listening time Statistics shows (spec 4.6), counted from the first run of this version on. */
    val listening: Listening by lazy { Listening(File(noBackupFilesDir, "listening.json").path, scope) }

    /**
     * AudioFool's own listening record (2026-12-02): every listen, in `no_backup/listens/`, synced
     * with the desktop's through the user's GitHub repository once Settings has its token.
     */
    val listens: Listens by lazy { Listens(noBackupFilesDir, HistoryStore(this), scope) }

    /** Listening History (spec 4.7): the record added up, kept while its screen is under another. */
    val history: ListeningHistory by lazy { ListeningHistory(listens, library = { library.state.value.library }) }

    /** Settings' YouTube key (spec 4.5, 2026-12-09), which the Genius screen's YouTube comments need. Made in the background at start. */
    val youtube: YouTubeSetup by lazy { YouTubeSetup(YouTubeStore(this), YouTubeClient(), scope) }

    /**
     * The Genius screen (spec 5.2): what genius.com has on a song, and the YouTube comments on the
     * video it links (2026-12-09), each song's kept for the run (nothing saved).
     */
    val genius: Genius by lazy { Genius(GeniusLookup(GeniusClient()), YouTubeLookup(YouTubeClient()), youtubeKey = { youtube.key }) }

    /** Playlists and Liked (2026-11-12): the desktop's store, in `no_backup/playlists.json` (+ `.bak`). */
    val playlists: Playlists by lazy { Playlists(File(noBackupFilesDir, "playlists.json").path, scope) }

    /** The Lyrics screen (spec 5.5): the song's own lyrics, else LRCLIB's, LRCLIB's kept for the run (nothing saved). */
    val lyrics: SongLyrics by lazy { SongLyrics(OnlineLyrics(LrcLibClient())) }

    /**
     * The update check (spec 9): the repo's releases on GitHub, read when the menus' Version
     * row is tapped. A throwaway emulator build can point it elsewhere (`-Paudiofool.updates.url`).
     */
    val updates: Updates by lazy {
        Updates(this, GitHubReleases(BuildConfig.UPDATES_URL.ifEmpty { GitHubReleases.RELEASES_API }), ApkDownload(), BuildConfig.VERSION_NAME)
    }

    /** The media session (lock screen, notification, headset buttons), made with the first queue. */
    private val systemControlsLazy = lazy {
        SystemControls(this, player, scope).also {
            it.onArt = { PlaybackService.running?.update() }
            it.syncVolume(volumeKeys())
        }
    }
    val systemControls: SystemControls by systemControlsLazy

    /** What the volume keys move: the Cast device while Play On plays (2026-12-08), else a held USB DAC, else (null) Android's media volume. */
    private fun volumeKeys(): SystemControls.KeyVolume? = casting.keys ?: usbDriver.keys

    private fun syncVolumeKeys() {
        if (systemControlsLazy.isInitialized()) systemControls.syncVolume(volumeKeys())
    }

    /**
     * Cover thumbnails (spec 8), kept in the app's own storage: the lists' size
     * (`albums.thumb`, which Artists and the mini player shrink from) and the
     * album header's (`album.art`), in pixels for this screen.
     */
    val art: ArtSources by lazy {
        val density = resources.displayMetrics.density
        fun px(path: String) = (tokens.mobile.number(path) * density).roundToInt()
        val folder = File(noBackupFilesDir, "art")
        ArtSources(Thumbnails(folder, px("albums.thumb"), scope), Thumbnails(folder, px("album.art"), scope))
    }

    /** Each song's cover colour, worked out once, for Now Playing and the mini player (2026-11-10). */
    val coverColors = CoverColors()

    private var libraryStarted = false

    override fun onCreate() {
        super.onCreate()
        // Java's own text for a failed request (the screens say it in plain words): logcat only.
        NetworkError.log = { Log.w(NET_TAG, it) }
        settings = AppSettings(this)
        library = LibraryRepository(
            cachePath = File(noBackupFilesDir, "library.bin").path,
            scope = scope,
            folders = { settings.folders.value },
        )
        scope.launch(Dispatchers.IO) { tokens }
        // The YouTube key is read (and opened with the Keystore) off the main thread.
        scope.launch(Dispatchers.IO) { youtube }
        // How Android says the app ended lately, for Debug (0.33.3).
        scope.launch(Dispatchers.IO) {
            val exits = AppExits.read(this@AudioFoolApp)
            withContext(Dispatchers.Main) { nowPlaying.exitLog = exits }
        }
        // What older builds left that nothing reads: 0.2.4's waveforms, Last.fm's settings and queue.
        scope.launch(Dispatchers.IO) { Leftovers.clear(this@AudioFoolApp) }
        startLibrary()
        prefillCovers()
        restoreQueue()
        // Play On: Google Cast starts in the background where Google Play services are there.
        casting.start()
        // A USB DAC the driver held when Android ended the app is silent until given back (0.4.7).
        // Android 14+ only, where the driver plays: the M21 never makes it.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) scope.launch(Dispatchers.IO) { usbDriver.repairIfLeftHeld() }

        Storage.watchVolumes(this, onEjecting = { root ->
            if (playerLazy.isInitialized()) player.letGoOf(root)
            casting.letGoOf(root)
            TrackAnalyzer.letGoOf(root)
        }) { arrived ->
            val folders = settings.folders.value.filter { it.included }.map { it.path }
            val unavailable = library.state.value.unavailableFolders
            if (DriveChange.worthRefresh(folders, unavailable, arrived) { File(it).isDirectory }) library.rescan()
        }
    }

    /**
     * After each scan, makes the small cover copies the lists will need, newest
     * albums first (what Artists shows), then the rest; and once a run, drops
     * copies unused for 90 days (the desktop's ArtDiskCache.Prune).
     */
    private fun prefillCovers() {
        scope.launch {
            art.list.prune()
            library.state
                .filter { !it.scanning && it.library != null }
                .map { it.library!! }
                .distinctUntilChanged { a, b -> a === b }
                .collect { lib ->
                    val newest = lib.artists.mapNotNull { it.newestAlbum }
                    val seen = newest.toHashSet()
                    art.list.prefill(newest + lib.artists.flatMap { it.albums }.filter { it !in seen })
                }
        }
    }

    /**
     * Reopens to last time's queue, paused where it was (spec 6.1, Resume), once the
     * first library (the cache, usually) is there to find its songs in.
     */
    private fun restoreQueue() {
        scope.launch {
            // Made on the main thread, where it lives (2026-12-10): this was often the first to
            // touch it, and made it on an IO thread while the routes' news came in on main.
            val player = withContext(Dispatchers.Main) { player }
            val point = withContext(Dispatchers.IO) { player.readResumePoint() } ?: return@launch
            val lib = library.state.filter { it.library?.allTracks?.isNotEmpty() == true }.map { it.library!! }.first()
            // Found off the main thread: a shuffled library is 27,000 paths (0.9.0).
            val restored = point.resolve(ResumePoint.lookupIn(lib.allTracks)) ?: return@launch
            withContext(Dispatchers.Main) { player.restore(restored) }
        }
    }

    /**
     * Starts the library once there is something to read: all-files access, and
     * a folder list (the volumes' Music folders until the user picks others).
     */
    fun startLibrary() {
        if (libraryStarted || !Storage.hasAllFilesAccess()) return
        libraryStarted = true
        if (!settings.foldersChosen) {
            settings.setFolders(Storage.defaultMusicFolders(this).map { MusicFolder(it) })
        }
        scope.launch(Dispatchers.IO) { library.start() }
    }

    private companion object {
        /** In `no_backup`: the seekbar's waveforms, 600 columns each (0.2.4). */
        const val WAVEFORMS = "waveforms-600"

        /** Logcat's tag for requests that failed: `adb logcat -s AudioFoolNet:W`. */
        const val NET_TAG = "AudioFoolNet"
    }
}

/**
 * Start-up times for the debug screen, on the uptime clock. Cold: the process
 * started and the first frame showed the library. Warm: the process was already
 * running when the screen was created.
 */
class StartTimes {
    // Compose state, so the debug screen shows them as soon as they are known.
    var coldStartMs: Long? by mutableStateOf(null)
        private set
    var warmStartMs: Long? by mutableStateOf(null)
        private set
    var warmStarts: Int by mutableIntStateOf(0)
        private set
    @Volatile private var activityCreatedAt: Long = 0
    @Volatile private var coldPending = true

    fun activityCreated() {
        activityCreatedAt = SystemClock.uptimeMillis()
    }

    /** The user had to grant access first, so this process's start says nothing about speed. */
    fun noColdStart() {
        coldPending = false
    }

    /** The first frame with a library on it has been drawn. */
    fun libraryShown() {
        val now = SystemClock.uptimeMillis()
        if (coldPending) {
            coldPending = false
            coldStartMs = now - android.os.Process.getStartUptimeMillis()
        } else if (activityCreatedAt != 0L) {
            warmStartMs = now - activityCreatedAt
            warmStarts++
        }
        activityCreatedAt = 0
    }
}

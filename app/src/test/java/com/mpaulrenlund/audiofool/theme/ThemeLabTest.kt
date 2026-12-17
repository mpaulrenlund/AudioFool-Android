package com.mpaulrenlund.audiofool.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.mpaulrenlund.audiofool.core.updates.AppRelease
import com.mpaulrenlund.audiofool.core.updates.AppVersion
import com.mpaulrenlund.audiofool.ui.UpdateActions
import com.mpaulrenlund.audiofool.ui.UpdateBox
import com.mpaulrenlund.audiofool.ui.UpdateNoteBox
import com.mpaulrenlund.audiofool.updates.Updates
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.mpaulrenlund.audiofool.StartTimes
import com.mpaulrenlund.audiofool.core.library.LibraryScanner
import com.mpaulrenlund.audiofool.core.library.MusicLibrary
import com.mpaulrenlund.audiofool.core.library.RescanOutcome
import com.mpaulrenlund.audiofool.core.library.ScanProgress
import com.mpaulrenlund.audiofool.core.library.TagField
import com.mpaulrenlund.audiofool.library.LibraryState
import com.mpaulrenlund.audiofool.playback.NowPlaying
import com.mpaulrenlund.audiofool.settings.MusicFolder
import com.mpaulrenlund.audiofool.core.analysis.QualityClaim
import com.mpaulrenlund.audiofool.core.analysis.QualityOpinion
import com.mpaulrenlund.audiofool.ui.AlbumScreen
import com.mpaulrenlund.audiofool.ui.AnalysisScreen
import com.mpaulrenlund.audiofool.ui.AnalysisState
import com.mpaulrenlund.audiofool.ui.AlbumsScreen
import com.mpaulrenlund.audiofool.ui.AppActions
import com.mpaulrenlund.audiofool.ui.ArtistsScreen
import com.mpaulrenlund.audiofool.ui.PlaylistScreen
import com.mpaulrenlund.audiofool.ui.Browse
import com.mpaulrenlund.audiofool.ui.DebugActions
import com.mpaulrenlund.audiofool.ui.DebugScreen
import com.mpaulrenlund.audiofool.ui.PlaybackNumbers
import com.mpaulrenlund.audiofool.ui.DebugNumbers
import com.mpaulrenlund.audiofool.ui.FolderLine
import com.mpaulrenlund.audiofool.ui.IndexPreview
import com.mpaulrenlund.audiofool.ui.LocalBarInsets
import com.mpaulrenlund.audiofool.ui.LocalCoverColors
import com.mpaulrenlund.audiofool.art.CoverColors
import com.mpaulrenlund.audiofool.ui.SearchScreen
import com.mpaulrenlund.audiofool.ui.SettingsActions
import com.mpaulrenlund.audiofool.ui.SettingsScreen
import com.mpaulrenlund.audiofool.ui.scanHeaderText
import com.mpaulrenlund.audiofool.ui.SheetPage
import com.mpaulrenlund.audiofool.ui.StatisticsScreen
import com.mpaulrenlund.audiofool.ui.TokenSheet
import com.mpaulrenlund.audiofool.ui.CoverViewerScreen
import com.mpaulrenlund.audiofool.ui.NowPlayingActions
import com.mpaulrenlund.audiofool.ui.NowPlayingScreen
import com.mpaulrenlund.audiofool.core.playback.OutputPath
import com.mpaulrenlund.audiofool.core.playback.OutputReadout
import com.mpaulrenlund.audiofool.core.playback.OutputRoute
import com.mpaulrenlund.audiofool.core.playback.ListeningTime
import com.mpaulrenlund.audiofool.core.history.HistoryPeriod
import com.mpaulrenlund.audiofool.history.Listens
import com.mpaulrenlund.audiofool.ui.HistoryActions
import com.mpaulrenlund.audiofool.ui.GeniusActions
import com.mpaulrenlund.audiofool.ui.GeniusScreen
import com.mpaulrenlund.audiofool.ui.EditTagsActions
import com.mpaulrenlund.audiofool.ui.EditTagsScreen
import com.mpaulrenlund.audiofool.genius.GeniusNote
import com.mpaulrenlund.audiofool.genius.GeniusRows
import com.mpaulrenlund.audiofool.genius.GeniusState
import com.mpaulrenlund.audiofool.core.genius.GeniusException
import com.mpaulrenlund.audiofool.core.lyrics.LyricsException
import com.mpaulrenlund.audiofool.lyrics.LyricsNote
import com.mpaulrenlund.audiofool.lyrics.LyricsRows
import com.mpaulrenlund.audiofool.lyrics.LyricsState
import com.mpaulrenlund.audiofool.ui.LyricsActions
import com.mpaulrenlund.audiofool.ui.LyricsScreen
import com.mpaulrenlund.audiofool.ui.ListeningHistoryScreen
import androidx.compose.foundation.rememberScrollState
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * ThemeLab: renders composables in both themes at both device sizes, the
 * S24 Ultra (384 x 832 dp) and the M21 (375 x 667 dp). `recordRoborazziDebug`
 * writes the pictures to app/screenshots/; `verifyRoborazziDebug` compares
 * against them. The screens use the mockups' sample library and the mockups'
 * 28 dp status row and 20 dp handle as system bars, so each picture can be laid
 * beside its design/screens PNG.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeLabTest {
    private val tokens by lazy { AppTokens.get(ApplicationProvider.getApplicationContext<android.app.Application>().assets) }

    /** The mockups' bars: a 28 dp status row and a 20 dp gesture handle. */
    private val mockupBars = WindowInsets(top = 28.dp, bottom = 20.dp)

    internal fun browse(playing: Boolean = true, unavailable: List<String> = emptyList(), paused: Boolean = false) = Browse(
        library = ThemeLabFixtures.library,
        unavailableFolders = unavailable,
        nowPlaying = NowPlaying().apply { if (playing) showForPictures(ThemeLabFixtures.playing, playing = !paused) },
    )

    /** The playing song's cover colour as if read from [cover] (ThemeLab can't read one, nor show it in the mini player's thumbnail). */
    @Composable
    private fun withCoverColour(cover: android.graphics.Bitmap, content: @Composable () -> Unit) {
        val colors = CoverColors().apply { putForPictures(ThemeLabFixtures.playing, cover) }
        CompositionLocalProvider(LocalCoverColors provides colors) { content() }
    }

    private fun shoot(device: String, name: String, content: @Composable () -> Unit) {
        for (dark in listOf(true, false)) {
            val themeName = if (dark) "dark" else "light"
            captureRoboImage("screenshots/$device-$themeName-$name.png") {
                AudioFoolTheme(AppTheme(dark, tokens)) {
                    CompositionLocalProvider(LocalBarInsets provides mockupBars) { content() }
                }
            }
        }
    }

    private fun tokenSheet(device: String) {
        for (page in SheetPage.entries) shoot(device, "tokens-${page.name.lowercase()}") { TokenSheet(page) }
    }

    /** Now Playing's actions with the song in Liked: the heart filled (2026-11-12). */
    private val liked = NowPlayingActions(isLiked = { true })

    private fun screens(device: String) {
        val actions = AppActions()
        shoot(device, "artists") { ArtistsScreen(browse(), actions, initialSelected = "Aphelion Drive") }
        shoot(device, "albums") { AlbumsScreen("Aphelion Drive", browse(), actions, initialSelected = "Second Sight") }
        shoot(device, "album") { AlbumScreen("Aphelion Drive", "Second Sight", browse(), actions) }
        shoot(device, "search") { SearchScreen(browse(), actions, initialQuery = "polygon") }
        shoot(device, "settings") {
            SettingsScreen(
                folders = listOf(
                    FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false),
                    FolderLine(MusicFolder(ThemeLabFixtures.SD_CARD), "SD card · Music", unavailable = false),
                ),
                actions = SettingsActions(),
            )
        }
        // Playlists (2026-11-12, the user's request; no mockup): the Playlists tab, Liked, Recently Added, and Liked empty.
        shoot(device, "artists-playlists") { ArtistsScreen(browse(), actions, playlists = ThemeLabFixtures.playlistRows(), initialPlaylistsShown = true) }
        shoot(device, "playlist-liked") { PlaylistScreen(ThemeLabFixtures.likedPlaylist(), browse(), actions) }
        shoot(device, "playlist-recently-added") { PlaylistScreen(ThemeLabFixtures.recentlyAddedPlaylist(), browse(), actions) }
        shoot(device, "playlist-liked-empty") { PlaylistScreen(ThemeLabFixtures.emptyLikedPlaylist(), browse(), actions) }
        // Not in the mockups: nothing played yet, and the SD card taken out.
        shoot(device, "artists-nothing-played") { ArtistsScreen(browse(playing = false), actions) }
        // A first scan (no cache): the artists read so far, and the count in the header.
        shoot(device, "artists-first-scan") {
            val partial = Browse(LibraryScanner.build(ThemeLabFixtures.tracks.take(60)), emptyList(), NowPlaying())
            ArtistsScreen(partial, actions, scanning = true, scanText = scanHeaderText(LibraryState(scanning = true, progress = ScanProgress(filesFound = 27115, filesRead = 12000))))
        }
        shoot(device, "artists-first-scan-starting") {
            ArtistsScreen(
                Browse(MusicLibrary.Empty, emptyList(), NowPlaying()), actions, scanning = true,
                scanText = scanHeaderText(LibraryState(scanning = true, progress = ScanProgress(filesFound = 27115, filesRead = 0))),
            )
        }
        // Before the library is read at a cold start (2026-11-22, the UI/UX review's finding 8; no mockup).
        shoot(device, "artists-loading") { ArtistsScreen(Browse(MusicLibrary.Empty, emptyList(), NowPlaying(), loaded = false), actions) }
        // A rescan the user asked for (0.7.0, no mockup): checking, then how it ended (a long one, to see it fit).
        shoot(device, "artists-rescan-checking") {
            ArtistsScreen(browse(), actions, scanning = true, scanText = scanHeaderText(LibraryState(scanning = true, asked = true)))
        }
        shoot(device, "artists-rescan-done") {
            ArtistsScreen(browse(), actions, scanText = scanHeaderText(LibraryState(outcome = RescanOutcome(1234, 56, 7, 1))))
        }
        shoot(device, "settings-rescan-done") {
            SettingsScreen(
                folders = listOf(
                    FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false),
                    FolderLine(MusicFolder(ThemeLabFixtures.SD_CARD), "SD card · Music", unavailable = false),
                ),
                actions = SettingsActions(),
                scanText = scanHeaderText(LibraryState(outcome = RescanOutcome(3, 0, 1, 0))),
            )
        }
        // The letter strip (0.2.0, no mockup) with a finger on H; the other Artists pictures show it at rest.
        shoot(device, "artists-index-pressed") { ArtistsScreen(browse(), actions, initialSelected = "Aphelion Drive", indexPreview = IndexPreview("H")) }
        shoot(device, "artists-sd-card-out") { ArtistsScreen(browse(unavailable = listOf(ThemeLabFixtures.SD_CARD)), actions) }
        shoot(device, "settings-sd-card-out") {
            SettingsScreen(
                folders = listOf(
                    FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false),
                    FolderLine(MusicFolder(ThemeLabFixtures.SD_CARD), "SD card · Music", unavailable = true),
                ),
                actions = SettingsActions(),
            )
        }
        // No mockup (spec 4.6): figures the size of the M21's library, to see the widest numbers fit.
        shoot(device, "statistics") {
            StatisticsScreen(
                LibraryState(library = ThemeLabFixtures.library),
                DebugNumbers(StartTimes()),
                actions = DebugActions(),
                stats = ThemeLabFixtures.fullLibraryStats,
                listening = ListeningTime(totalMs = 51_720_000, sinceUtc = 1_792_800_000_000),
            )
        }
        // 0.2.2: the Debug screen, reached from Statistics' last row (no playback numbers in ThemeLab).
        shoot(device, "debug") {
            DebugScreen(LibraryState(library = ThemeLabFixtures.library), DebugNumbers(StartTimes()), DebugActions())
        }
        // 0.33.3: the Playback panel with Pauses and App ended, its longest lines wrapping.
        shoot(device, "debug-playback") {
            val np = nowPlaying().apply {
                pauseLog = listOf(
                    "17 Dec 14:03:22 · unplugged: Android said the DAC, the headphones or Bluetooth went away · “Black” at 2:31",
                    "17 Dec 13:58:07 · carried on: the other app's sound is over",
                    "17 Dec 13:58:02 · another app took the sound for a while (a call, an assistant, a voice message) · “Alive” at 0:48",
                )
                exitLog = listOf("16 Dec 22:10:41 · Android closed it to free memory · while playing")
            }
            val playback = PlaybackNumbers(np, bass = { "BASS 2.4.17.0" }, formats = { "MP3, FLAC" }, missing = { "" })
            DebugScreen(LibraryState(library = ThemeLabFixtures.library), DebugNumbers(StartTimes(), playback = playback), DebugActions())
        }
        shoot(device, "statistics-empty") {
            StatisticsScreen(LibraryState(library = MusicLibrary.Empty), DebugNumbers(StartTimes()), actions = DebugActions(), listening = ListeningTime(sinceUtc = 1_792_800_000_000))
        }
        // As the mockup: playing, Shuffle off; the song liked (the heart took Repeat's place, 2026-11-12; the mockup's Repeat is on).
        shoot(device, "now-playing") { NowPlayingScreen(nowPlaying(), liked) }
        // Not in the mockups: the song not liked and Shuffle on, paused, the waveform not worked out yet.
        shoot(device, "now-playing-modes") {
            val np = nowPlaying(playing = false, waveform = null).apply {
                shuffle = true
            }
            NowPlayingScreen(np, NowPlayingActions())
        }
        // Artists' shuffle button (0.9.0): the whole library shuffled, to see the widest count fit by the title.
        shoot(device, "now-playing-library-shuffle") {
            val np = NowPlaying().apply {
                showForPictures(
                    ThemeLabFixtures.nowPlayingTrack, index = 12_344, size = 27_115, positionMs = ThemeLabFixtures.NOW_PLAYING_POSITION_MS,
                    waveform = ThemeLabFixtures.mockupWaveform,
                    readout = OutputReadout.describe(OutputRoute.Speaker.label, OutputPath.Shared, 48000, 0, 96000, false),
                )
                shuffle = true
            }
            NowPlayingScreen(np, NowPlayingActions())
        }
        // BP's states are pictured in the cover menu since it moved there (2026-11-10): ThemeLabMenuTest's art-menu-bp-*.
        // The cover's colour (2026-11-09, no mockup), on made-up covers: the seekbar, Play/Pause with its
        // ring and glow, Shuffle when on, and the artist's name; the heart keeps the like colour.
        // A deep red (made lighter on Dark), liked and Shuffle on.
        val deepRed = ThemeLabFixtures.coverDeepRed()
        shoot(device, "now-playing-cover-red") {
            val np = nowPlaying().apply {
                shuffle = true
            }
            NowPlayingScreen(np, liked, coverForPictures = deepRed)
        }
        // A bright yellow (made darker on Light), paused: the Play triangle and the ring without the glow, liked.
        val yellow = ThemeLabFixtures.coverYellow()
        shoot(device, "now-playing-cover-yellow") {
            NowPlayingScreen(nowPlaying(playing = false), liked, coverForPictures = yellow)
        }
        // Several colours (the sky wins), not liked and Shuffle off.
        val landscape = ThemeLabFixtures.coverLandscape()
        shoot(device, "now-playing-cover-landscape") { NowPlayingScreen(nowPlaying(), NowPlayingActions(), coverForPictures = landscape) }
        // Black and white: no colour to take, so everything keeps the theme's, Shuffle's own included.
        val blackAndWhite = ThemeLabFixtures.coverBlackAndWhite()
        shoot(device, "now-playing-cover-grey") {
            val np = nowPlaying().apply {
                shuffle = true
            }
            NowPlayingScreen(np, liked, coverForPictures = blackAndWhite)
        }
        // The mini player's buttons follow Now Playing's (2026-11-10, no mockup): the cover's colour, playing, so
        // the glow is in it too; paused in another, the ring alone; and paused with no colour, the theme's ring and
        // no glow. The thumbnail stays the placeholder here.
        shoot(device, "mini-player-cover-red") { withCoverColour(deepRed) { ArtistsScreen(browse(), actions) } }
        shoot(device, "mini-player-cover-yellow-paused") { withCoverColour(yellow) { ArtistsScreen(browse(paused = true), actions) } }
        shoot(device, "mini-player-paused") { ArtistsScreen(browse(paused = true), actions) }
        // A finger dragging the seekbar, 62% along: the time bubble over it, and the same time at the left.
        shoot(device, "now-playing-scrub") { NowPlayingScreen(nowPlaying(), NowPlayingActions(), coverForPictures = landscape, scrubForPictures = 0.62f) }
        // The bubble kept inside the bar's end, with no cover.
        shoot(device, "now-playing-scrub-end") { NowPlayingScreen(nowPlaying(), NowPlayingActions(), scrubForPictures = 0.99f) }
        // Analyze (0.6.0): finished on a 24/96 FLAC made from a lossy file, the file being read, and one that couldn't be.
        shoot(device, "analysis") {
            val track = ThemeLabFixtures.nowPlayingTrack
            val analysis = ThemeLabFixtures.spectrum()
            AnalysisScreen(track, AnalysisState.Done(analysis, QualityOpinion.form(analysis, QualityClaim.from(track))))
        }
        shoot(device, "analysis-reading") { AnalysisScreen(ThemeLabFixtures.nowPlayingTrack, AnalysisState.Reading(0.42)) }
        shoot(device, "analysis-error") {
            AnalysisScreen(ThemeLabFixtures.nowPlayingTrack, AnalysisState.Failed("The file isn't there. Is the SD card in?"))
        }
        // The cover full screen (spec 5.3; 2026-11-10, no mockup): fitted, and zoomed in 2.5 times about the middle.
        shoot(device, "cover-viewer") { CoverViewerScreen(ThemeLabFixtures.nowPlayingTrack, ThemeLabFixtures.coverYellow()) }
        shoot(device, "cover-viewer-zoomed") { CoverViewerScreen(ThemeLabFixtures.nowPlayingTrack, ThemeLabFixtures.coverLandscape(), zoomForPictures = 2.5f) }
        shoot(device, "settings-bp-on") {
            SettingsScreen(
                folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                actions = SettingsActions(),
                readout = OutputReadout.describe("Shanling UA2 Plus", OutputPath.RateMatched, 96000, 24, 96000, false),
                bitPerfect = true,
            )
        }
        shoot(device, "settings-bp-greyed") {
            SettingsScreen(
                folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                actions = SettingsActions(),
                readout = OutputReadout.describe(OutputRoute.Bluetooth.label, OutputPath.Shared, 48000, 0, 44100, false),
                bitPerfect = true,
                bitPerfectGreyed = true,
            )
        }
        // History Sync (spec 4.5, 2026-12-02, in Last.fm's place): set up and synced; Set Up tapped
        // (the repository and token fields); and a token GitHub turned down, the reason over the fields.
        shoot(device, "settings-history-sync") {
            SettingsScreen(
                folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                actions = SettingsActions(),
                sync = ThemeLabFixtures.synced,
                nowMs = ThemeLabFixtures.historyNowMs,
                zone = ThemeLabFixtures.historyZone,
            )
        }
        shoot(device, "settings-history-setup") {
            SettingsScreen(
                folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                actions = SettingsActions(),
                sync = Listens.SyncStatus(settingUp = true),
                scroll = rememberScrollState(Int.MAX_VALUE),
            )
        }
        // YouTube (spec 4.5, 2026-12-09): a key saved; Set Up tapped (the key field); and a key YouTube turned down.
        shoot(device, "settings-youtube") {
            SettingsScreen(
                folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                actions = SettingsActions(),
                youtube = com.mpaulrenlund.audiofool.youtube.YouTubeSetup.Status(setUp = true),
                scroll = rememberScrollState(Int.MAX_VALUE),
            )
        }
        shoot(device, "settings-youtube-setup") {
            SettingsScreen(
                folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                actions = SettingsActions(),
                youtube = com.mpaulrenlund.audiofool.youtube.YouTubeSetup.Status(settingUp = true),
                scroll = rememberScrollState(Int.MAX_VALUE),
            )
        }
        shoot(device, "settings-youtube-setup-failed") {
            SettingsScreen(
                folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                actions = SettingsActions(),
                youtube = com.mpaulrenlund.audiofool.youtube.YouTubeSetup.Status(settingUp = true, formError = "YouTube didn't accept the key."),
                scroll = rememberScrollState(Int.MAX_VALUE),
            )
        }
        shoot(device, "settings-history-setup-failed") {
            val refused = "GitHub didn't accept the token. It may have expired: make a new one."
            SettingsScreen(
                folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                actions = SettingsActions(),
                sync = Listens.SyncStatus(setUp = true, repo = "mpaulrenlund/audiofool-listens", error = refused, settingUp = true, formError = refused),
                scroll = rememberScrollState(Int.MAX_VALUE),
            )
        }
        // The update pop-up (spec 9, no mockup), over Settings: the offer, the download under way,
        // and Android wanting the user's OK. The box only; Android dims the screen behind it.
        val release = AppRelease(AppVersion.parse("0.19.0")!!, "https://example.invalid/AudioFool-0.19.0.apk", 27_123_325, null)
        for ((name, prompt) in listOf(
            "update-offer" to Updates.Prompt.Offer(release, "0.18.1"),
            "update-downloading" to Updates.Prompt.Downloading(release, 12_400_000),
            "update-permission" to Updates.Prompt.NeedsPermission(release),
        )) {
            shoot(device, name) {
                Box(Modifier.fillMaxSize()) {
                    SettingsScreen(
                        folders = listOf(FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false)),
                        actions = SettingsActions(),
                    )
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { UpdateBox(prompt, UpdateActions()) }
                }
            }
        }
        // The note a tap on Version shows (spec 9, 2026-11-12, no mockup), over Artists, where the
        // logo menu is: looking, nothing newer, and GitHub out of reach. The box only (the app's is
        // in a popup window); nothing behind it is dimmed.
        for ((name, note) in listOf(
            "update-checking" to Updates.Note.Checking,
            "update-none" to Updates.Note.UpToDate,
            "update-check-failed" to Updates.Note.CheckFailed("No internet connection."),
        )) {
            shoot(device, name) {
                Box(Modifier.fillMaxSize()) {
                    ArtistsScreen(browse(), actions)
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { UpdateNoteBox(note) }
                }
            }
        }
        // Listening History (spec 4.7, no mockup): made-up listens over the sample library, synced;
        // the top, then scrolled to the end (TOP TRACKS, RECENTLY PLAYED, the sync line).
        val now = ThemeLabFixtures.historyNowMs
        val zone = ThemeLabFixtures.historyZone
        shoot(device, "listening-history") {
            ListeningHistoryScreen(ThemeLabFixtures.history(), ThemeLabFixtures.synced, HistoryActions(), nowMs = now, zone = zone)
        }
        shoot(device, "listening-history-end") {
            ListeningHistoryScreen(ThemeLabFixtures.history(), ThemeLabFixtures.synced, HistoryActions(), rememberScrollState(Int.MAX_VALUE), now, zone)
        }
        // Last week chosen: fewer plays; and the sync that failed, at the end.
        shoot(device, "listening-history-week-sync-failed") {
            ListeningHistoryScreen(
                ThemeLabFixtures.history(HistoryPeriod.LastWeek),
                Listens.SyncStatus(setUp = true, repo = "mpaulrenlund/audiofool-listens", error = "No internet connection."),
                HistoryActions(),
                rememberScrollState(Int.MAX_VALUE),
                now,
                zone,
            )
        }
        // A year picked from the Year menu (2026-12-14): the slot reads it, no period word chosen;
        // and a year with no top lists' plays can't be picked, so the empty words show for none.
        shoot(device, "listening-history-year") {
            ListeningHistoryScreen(ThemeLabFixtures.history(year = 2021), ThemeLabFixtures.synced, HistoryActions(), nowMs = now, zone = zone)
        }
        // A first run: nothing recorded yet, History Sync not set up.
        shoot(device, "listening-history-empty") {
            ListeningHistoryScreen(ThemeLabFixtures.history(listens = emptyList()), Listens.SyncStatus(), HistoryActions(), nowMs = now, zone = zone)
        }
        // A Listening History song row opens its album with the song chosen.
        shoot(device, "album-chosen-song") { AlbumScreen("Aphelion Drive", "Second Sight", browse(), actions, chosenSong = ThemeLabFixtures.secondSightPath("Startup Chime")) }

        // Genius (spec 5.2, no mockup): a made-up page for the song playing; the top, then
        // scrolled to the end (CONNECTIONS, COMMENTS, "Show 50 more"), and each state.
        val song = ThemeLabFixtures.nowPlayingTrack
        val album = ThemeLabFixtures.nowPlayingAlbum
        shoot(device, "genius") { GeniusScreen(ThemeLabFixtures.genius(), album, GeniusActions()) }
        shoot(device, "genius-end") { GeniusScreen(ThemeLabFixtures.genius(), album, GeniusActions(), rememberScrollState(Int.MAX_VALUE)) }
        shoot(device, "genius-looking-up") { GeniusScreen(GeniusState(song, GeniusNote(GeniusRows.LOOKING_UP)), album, GeniusActions()) }
        shoot(device, "genius-no-match") {
            GeniusScreen(GeniusState(song, GeniusNote(GeniusRows.NO_MATCH), suggestions = ThemeLabFixtures.geniusSuggestions), album, GeniusActions())
        }
        shoot(device, "genius-failed") {
            GeniusScreen(
                GeniusState(song, GeniusRows.failed(GeniusException("Couldn't make a secure connection to Genius."))),
                album,
                GeniusActions(),
            )
        }
        // A page without the comments Genius didn't send.
        shoot(device, "genius-missing") { GeniusScreen(ThemeLabFixtures.genius(missing = listOf("comments")), album, GeniusActions()) }
        // YOUTUBE COMMENTS (2026-12-09) without a key: the hint pointing to Settings; and a failure.
        shoot(device, "genius-youtube-no-key") {
            GeniusScreen(ThemeLabFixtures.genius(youtube = ThemeLabFixtures.youtube(hasKey = false)), album, GeniusActions(), rememberScrollState(Int.MAX_VALUE))
        }
        shoot(device, "genius-youtube-failed") {
            val failed = com.mpaulrenlund.audiofool.genius.YouTubeRows.failed(
                ThemeLabFixtures.GENIUS_VIDEO,
                com.mpaulrenlund.audiofool.core.youtube.YouTubeException("The key's YouTube requests for today are used up.", com.mpaulrenlund.audiofool.core.youtube.YouTubeException.Problem.Quota),
            )
            GeniusScreen(ThemeLabFixtures.genius(youtube = failed), album, GeniusActions(), rememberScrollState(Int.MAX_VALUE))
        }

        // Lyrics (spec 5.5, no mockup): made-up timed lyrics at 2:18, the line being sung in a
        // deep red cover's colour, then with no cover (the theme's); plain lyrics; each note.
        val red = ThemeLabFixtures.coverDeepRed()
        shoot(device, "lyrics") { withCoverColour(red) { LyricsScreen(ThemeLabFixtures.lyrics(), nowPlaying(), LyricsActions()) } }
        shoot(device, "lyrics-no-cover") { LyricsScreen(ThemeLabFixtures.lyrics(), nowPlaying(), LyricsActions()) }
        shoot(device, "lyrics-plain") { LyricsScreen(ThemeLabFixtures.lyrics(synced = false), nowPlaying(), LyricsActions()) }
        shoot(device, "lyrics-looking") { LyricsScreen(LyricsState(song, note = LyricsNote(LyricsRows.LOOKING)), nowPlaying(), LyricsActions()) }
        shoot(device, "lyrics-none") { LyricsScreen(LyricsState(song, note = LyricsNote(LyricsRows.NONE)), nowPlaying(), LyricsActions()) }
        shoot(device, "lyrics-failed") {
            LyricsScreen(
                LyricsState(song, note = LyricsRows.failed(LyricsException("No internet connection."))),
                nowPlaying(),
                LyricsActions(),
            )
        }

        // Edit Tags (spec 5.4, no mockup): the song playing; scrolled to its end; and boxes
        // that can't be saved, with a detail cleared by its button.
        shoot(device, "edit-tags") { EditTagsScreen(remember { ThemeLabFixtures.editTags() }, EditTagsActions()) }
        shoot(device, "edit-tags-end") { EditTagsScreen(remember { ThemeLabFixtures.editTags() }, EditTagsActions(), rememberScrollState(Int.MAX_VALUE)) }
        shoot(device, "edit-tags-problem") {
            val state = remember {
                ThemeLabFixtures.editTags().apply {
                    type(TagField.TrackNumber, "-3")
                    clear(TagField.Publisher)
                }
            }
            EditTagsScreen(state, EditTagsActions())
        }
    }

    /**
     * Edge cases (session 5): very long names, a 120-song album, an empty
     * library, and the main screens at a font scale of 1.3.
     */
    private fun edgeCases(device: String) {
        val actions = AppActions()
        val long = ThemeLabFixtures.LONG_ARTIST
        fun edge(track: com.mpaulrenlund.audiofool.core.model.Track = ThemeLabFixtures.longPlaying) = Browse(
            library = ThemeLabFixtures.edgeLibrary,
            unavailableFolders = emptyList(),
            nowPlaying = NowPlaying().apply { showForPictures(track) },
        )
        shoot(device, "edge-artists-long") { ArtistsScreen(edge(), actions, initialSelected = long) }
        shoot(device, "edge-albums-long") { AlbumsScreen(long, edge(), actions, initialSelected = ThemeLabFixtures.LONG_ALBUM) }
        shoot(device, "edge-album-long") { AlbumScreen(long, ThemeLabFixtures.LONG_ALBUM, edge(), actions) }
        shoot(device, "edge-album-120") {
            val big = ThemeLabFixtures.edgeLibrary.allTracks.first { it.album == ThemeLabFixtures.BIG_ALBUM && it.trackNumber == 3 }
            AlbumScreen("Aphelion Drive", ThemeLabFixtures.BIG_ALBUM, edge(big), actions)
        }
        shoot(device, "edge-search-long") { SearchScreen(edge(), actions, initialQuery = "symphon") }
        shoot(device, "edge-now-playing-long") {
            NowPlayingScreen(
                NowPlaying().apply {
                    showForPictures(ThemeLabFixtures.longPlaying, index = 0, size = 7, positionMs = 754_000, waveform = ThemeLabFixtures.mockupWaveform,
                        readout = OutputReadout.describe(OutputRoute.Speaker.label, OutputPath.Shared, 48000, 0, 44100, false))
                },
                NowPlayingActions(),
            )
        }
        // Every entry the strip can hold, to see 28 letters fit the M21's list.
        shoot(device, "edge-artists-index-full") {
            ArtistsScreen(Browse(ThemeLabFixtures.alphabetLibrary, emptyList(), NowPlaying()), actions, indexPreview = IndexPreview("M"))
        }
        // Albums' year strip (0.11.0): albums that don't fit, a finger on ’99, a song playing.
        fun years() = Browse(
            ThemeLabFixtures.yearsLibrary,
            emptyList(),
            NowPlaying().apply { showForPictures(ThemeLabFixtures.yearsLibrary.allTracks.first { it.year == 1999 }) },
        )
        shoot(device, "edge-albums-years") { AlbumsScreen(ThemeLabFixtures.YEARS_ARTIST, years(), actions, indexPreview = IndexPreview("’99")) }
        // Sixty years: more than the strip can write, so every few is written.
        shoot(device, "edge-albums-years-full") { AlbumsScreen(ThemeLabFixtures.CAREER_ARTIST, years(), actions, indexPreview = IndexPreview("’80")) }
        shoot(device, "edge-artists-empty") { ArtistsScreen(Browse(MusicLibrary.Empty, emptyList(), NowPlaying()), actions) }
        shoot(device, "edge-search-empty") { SearchScreen(Browse(MusicLibrary.Empty, emptyList(), NowPlaying()), actions, initialQuery = "polygon") }
    }

    /** The main screens with Android's font size at 1.3. */
    private fun fontScale(device: String) {
        RuntimeEnvironment.setFontScale(1.3f)
        val actions = AppActions()
        shoot(device, "font130-artists") { ArtistsScreen(browse(), actions, initialSelected = "Aphelion Drive") }
        shoot(device, "font130-albums") { AlbumsScreen("Aphelion Drive", browse(), actions, initialSelected = "Second Sight") }
        shoot(device, "font130-album") { AlbumScreen("Aphelion Drive", "Second Sight", browse(), actions) }
        shoot(device, "font130-search") { SearchScreen(browse(), actions, initialQuery = "polygon") }
        shoot(device, "font130-now-playing") { NowPlayingScreen(nowPlaying(), liked) }
        shoot(device, "font130-settings") {
            SettingsScreen(
                folders = listOf(
                    FolderLine(MusicFolder(ThemeLabFixtures.INTERNAL), "Internal storage · Music", unavailable = false),
                    FolderLine(MusicFolder(ThemeLabFixtures.SD_CARD), "SD card · Music", unavailable = false),
                ),
                actions = SettingsActions(),
                sync = ThemeLabFixtures.synced,
                nowMs = ThemeLabFixtures.historyNowMs,
                zone = ThemeLabFixtures.historyZone,
            )
        }
        shoot(device, "font130-statistics") {
            StatisticsScreen(LibraryState(library = ThemeLabFixtures.library), DebugNumbers(StartTimes()), actions = DebugActions(),
                stats = ThemeLabFixtures.fullLibraryStats, listening = ListeningTime(totalMs = 51_720_000, sinceUtc = 1_792_800_000_000))
        }
        // The period switch's six slots, to see them fit.
        shoot(device, "font130-listening-history") {
            ListeningHistoryScreen(ThemeLabFixtures.history(), ThemeLabFixtures.synced, HistoryActions(), nowMs = ThemeLabFixtures.historyNowMs, zone = ThemeLabFixtures.historyZone)
        }
        // The header, the entries' right-hand notes and the credit column, to see them fit.
        shoot(device, "font130-genius") { GeniusScreen(ThemeLabFixtures.genius(), ThemeLabFixtures.nowPlayingAlbum, GeniusActions()) }
        // The lines wrapping, and the line being sung grown inside the padding.
        shoot(device, "font130-lyrics") { LyricsScreen(ThemeLabFixtures.lyrics(), nowPlaying(), LyricsActions()) }
        // The label column ("Album Artist" on two lines if it must) and the footer, to see them fit.
        shoot(device, "font130-edit-tags") { EditTagsScreen(remember { ThemeLabFixtures.editTags() }, EditTagsActions()) }
        shoot(device, "font130-edit-tags-problem") {
            EditTagsScreen(remember { ThemeLabFixtures.editTags().apply { type(TagField.DiscCount, "two") } }, EditTagsActions(), rememberScrollState(Int.MAX_VALUE))
        }
    }

    /** Now Playing's mockup state: third of ten, 2:18 in, its waveform and the readout the shared output gives. */
    private fun nowPlaying(
        playing: Boolean = true,
        waveform: FloatArray? = ThemeLabFixtures.mockupWaveform,
        readout: String = OutputReadout.describe(OutputRoute.Speaker.label, OutputPath.Shared, 48000, 0, 96000, false),
    ) = NowPlaying().apply {
        showForPictures(
            ThemeLabFixtures.nowPlayingTrack,
            playing = playing,
            index = 2,
            size = 10,
            positionMs = ThemeLabFixtures.NOW_PLAYING_POSITION_MS,
            waveform = waveform,
            readout = readout,
        )
    }


    @Test
    @Config(qualifiers = S24)
    fun token_sheet_s24() = tokenSheet("s24")

    @Test
    @Config(qualifiers = M21)
    fun token_sheet_m21() = tokenSheet("m21")

    @Test
    @Config(qualifiers = S24)
    fun screens_s24() = screens("s24")

    @Test
    @Config(qualifiers = M21)
    fun screens_m21() = screens("m21")

    @Test
    @Config(qualifiers = S24)
    fun edge_cases_s24() = edgeCases("s24")

    @Test
    @Config(qualifiers = M21)
    fun edge_cases_m21() = edgeCases("m21")

    @Test
    @Config(qualifiers = S24)
    fun font_scale_s24() = fontScale("s24")

    @Test
    @Config(qualifiers = M21)
    fun font_scale_m21() = fontScale("m21")

    companion object {
        /** Galaxy S24 Ultra: 1440 x 3120 px, shown at 384 x 832 dp. */
        const val S24 = "w384dp-h832dp-port-xxhdpi"

        /** FiiO M21: 750 x 1334 px, shown at 375 x 667 dp. */
        const val M21 = "w375dp-h667dp-port-xhdpi"
    }
}

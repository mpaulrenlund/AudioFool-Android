# Code review, 2026-12-09 (0.30.0)

The user asked on 2026-12-09 for "an app review for any cleanup or technical debt". Four
reviewers read the code (playback and output; the UI; data, storage and network; the repo,
tests, docs and build), and Kotlin's warnings and Android lint were run. Everything here was
found by reading the code; none of it was seen on a phone. The user chose **the bugs first**
(over the quick cleanup): they went out in **0.30.1** (decision of 2026-12-10 in
`design/progress.md`). **The rest is not done**: the user picks what to build next. When an
item is done, mark it here (✅ and the version or commit) and record the decision in
`design/progress.md` as usual. Line numbers drift; the names are what to search for.

Checked and clean: no hex colours or magic sizes in screens, colours read from the theme at
draw time, no scrollbars, no on-screen back buttons, no TODO/FIXME, no orphaned screenshot
(122 names × 4 = 488), every catalog dependency used by a build file and pinned, no Last.fm
code left (comments only), every manifest permission used, secrets only in headers.

## Fixed in 0.30.1 ✅

The index strip's crash when a scan lands mid-touch; the seekbar frozen by a new song
mid-scrub; the waveform holding an ejected SD card's file; the player's start order (fields read
before set, made on an IO thread); the update pop-up's Cancel; `KeystoreSecret.open` reading any
failure as null; the C++ tag reader's exception guard.

## Done on 2026-12-10, after 0.30.1 ✅ (in the next build)

The user's pick after 0.30.1: the quick cleanup and decisions 1–4 below. Decision of 2026-12-10
(the second) in `design/progress.md`.

- **Dead code** removed: `AppIcons.GENIUS`, `VerticalGap`, `AppActions.back`, `FormField`'s
  `contentType`, `Player.hasQueue`, `HeardPoint.describe`, `WaveformReader.cached`,
  `UsbStream.LIBUSB_ERROR_NOT_FOUND`, `AppSettings.removeFolder`, `EqGraph.topLabel`/`bottomLabel`
  (AudioFool's own, not ported). Kept: `HearingTimeline.markSeek` and `PlayOrder.isShuffled`,
  ported desktop code with its tests.
- **Token keys** removed: `search.albumRowHeight`, `artists.rowPaddingY`, `albums.rowPaddingY`,
  the `album.columns` aligns, the song column (only its `flex`), `font.tabularFigures`.
  Kept: `font.family` (ThemeTokensTest checks it against the spec).
- **Libraries** removed: `lifecycle-viewmodel-compose`, `compose-ui-tooling-preview`
  (`compose-ui-tooling`, debug only, kept).
- **Comments** brought up to date (Genius from the title, Lyrics and EQ buttons, the cover menu's
  Bit-Perfect row, no lit Repeat, YouTube in the manifest and the HTTP comments, `CoverArt`).
- **Lint** in `tools/build.sh` (`:app:lintDebug`), with `app/lint-baseline.xml` (24 findings of
  2026-12-10, `NotificationPermission` the one error); the byte-order mark written `\uFEFF`.
- **Compiler warnings**: 0 (were 29): the test rule moved to `junit4.v2`, Roborazzi's opt-ins,
  `CastTest`'s `URL(String)`, three needless `!!`, `AnalysisScreen`'s `else`.
- **Main thread**: `foldersChanged` builds the library on the scan's thread, under its lock;
  `Equalizer.keep` 300 ms after the slider rests; Settings' folder descriptions remembered.
- **`.gitignore`**: `.claude/settings.local.json`, `.claude/worktrees/`.
- **Decisions 1–4** (below): Repeat no longer saved in `resume.json`; Last.fm's leftovers and 0.2.4's
  waveforms deleted at start (`storage/Leftovers`); R8 on for release; `build.sh`'s wording; `dist/`
  pruned to 0.30.1's APK.

Still open from the quick cleanup (not in the user's list): Repeat's plumbing in `Player` (kept:
the ported Next/Previous rules), `ListeningHistory`'s and `Player.save`'s copies on main, the
deprecated or ignored APIs, the file-writing items and the run-long caches.

## Bugs and risks still open

- **Play On's Wi-Fi lock** (`Casting.kt`, `wifiLock`, `WIFI_MODE_FULL_HIGH_PERF`): by Android's
  docs, from Android 14 it is replaced by the low-latency lock, which works only with the screen
  on and the app in front. So on the S24 nothing keeps the Wi-Fi awake with the screen off, the
  case `Casting.kt` names as the cause of drops. May be behind the soundbar's pauses: read
  `adb logcat -s AudioFoolCast` on the S24 before changing anything. Not checked on a device.
- **`KeystoreSecret.seal` failing at Save** ends the app (`YouTubeStore.save`,
  `HistoryStore.save`). Needs a form error: wording to agree with the user. S.
- **The USB driver's lock**: `UsbDriver.open()`/`take()` are `@Synchronized` across a 150/500 ms
  sleep and 1 s control transfers; `setVolumeStep` (the volume keys, main thread) waits on the
  same lock, so a key press during a song change with the driver can freeze the screen ~0.5 s.
  A separate lock for the volume, sleeps outside the lock. M; needs the S24 and a DAC.
- **`OutputStage.closeAll`** gives the DAC back (up to 8 s) before closing the decoders. Latent:
  needs the driver and removable storage (the S24 has no card). Close the decoders first. S.
- **`usbaudio_driver.cpp`**: the diagnostic heartbeat thread (nice -19, wakes every 5 ms) runs
  as long as the DAC is held, paused included (left from 0.5.0's investigation); `onData` reads
  `generation` without the lock (make it atomic); `stopStream`'s leak path then `nativeClose`
  closes libusb with transfers pending. S.
- **The notification's own buttons** (`PlaybackService`) send Play to `playPause()` → `resume()`,
  skipping the plug guard (`docs/traps.md`). On Android 13+ the system draws media controls from
  the session, so these may never fire; check on the M21, then route Play through
  `resumeFromSystem` or remove them. S.
- **No size cap on any HTTP answer** (`readBytes()` in all five clients): a Wi-Fi login page
  that never stops sending could run the app out of memory. Goes with the HTTP refactor below.
- **No exception handler** on the app's scope or the private `MainScope()`s (`Genius`,
  `SongLyrics`, `ListeningHistory`, `Updates`): an unexpected exception in a background job ends
  the app. One scope with a handler that logs. S–M.
- ✅ 2026-12-10. **Lint has never been in the loop** and `:app:lintDebug` fails with 2 errors: a literal
  byte-order mark inside a string in `EqualizerFiles.kt` (write `"\uFEFF"`), and
  `NotificationPermission` at `PlaybackService`'s fallback `notify` (likely a false alarm for a
  media notification). Fix the first, baseline the rest, add lint to `tools/build.sh`. S.

## Quick cleanup (nothing on screen changes)

- **Dead code** (grep-checked): `AppIcons.GENIUS`, `VerticalGap` (Parts), `AppActions.back`
  (Browse), `FormField`'s `contentType` (SettingsScreen, Last.fm's autofill), `Player.hasQueue`,
  `HeardPoint.describe`, `WaveformReader.cached`, `UsbStream.LIBUSB_ERROR_NOT_FOUND`,
  `AppSettings.removeFolder`. Used only by tests: `HearingTimeline.markSeek`,
  `PlayOrder.isShuffled`, `EqGraph.topLabel`/`bottomLabel`. (Ported desktop code used only by
  tests is deliberate: port with its tests.)
- **Repeat's plumbing**, dead since the heart: `NowPlaying.repeat` only ever Off, `Player`'s
  All/One branches, `ResumePoint` still writes it. Stored data: see the decisions below.
- **Token keys no code reads**: `search.albumRowHeight`, `artists.rowPaddingY`,
  `albums.rowPaddingY`, `album.columns.{number,song,time}.align`, `album.columns.song.flex`,
  `font.tabularFigures`, `font.family`. (`color.bpLabel.*` is kept on purpose.)
- **Unused libraries**: `lifecycle-viewmodel-compose`, `compose-ui-tooling-preview` (no
  `@Preview` anywhere); `compose-ui-tooling` (debug only) optional.
- **Comments describing the old app**: screens "opened from the cover menu" and its Equalizer row
  (`Navigation`, `EqualizerScreen`, `GeniusScreen`, `LyricsScreen`), Genius "on a long-press"
  (`NowPlayingScreen`), "the BP button" (`Parts`), "the lit Repeat" (`AppTheme`), `LogoMenu`'s
  KDoc (Version opens the releases page), Last.fm in `NetworkError` and `Display`, `HttpAnswer`
  and the manifest not naming YouTube, `library/CoverArt.kt`'s "Session 2 adds…".
- **Work on the main thread**: `LibraryRepository.foldersChanged` builds the whole library on
  main inside `_state.update`; `Equalizer.keep` writes the whole preset on every slider move
  (debounce); `AppRoot` calls `Storage.describe` for every folder at every recomposition
  (`remember`); `ListeningHistory` copies `log.all()` on main at every change; `Player`'s save
  copies `order.order` (27,000 boxed numbers) on main.
- **Compiler warnings** (29): 22 are the deprecated `createAndroidComposeRule` in 14 test files and
  Roborazzi's opt-ins; `OutputStage`'s needless `!!` on `EqStage`; `AnalysisScreen`'s redundant
  `else`.
- **Deprecated or ignored APIs**: `CastSongs`' `allNetworks`; `UsbDac.share`'s
  `getExternalStoragePublicDirectory` (and `runCatching` hides a failed write);
  `UsbDriver.dacDevice()` duplicates `UsbDac.device()`; `AnalysisScreen`'s
  `LocalConfiguration.screenHeightDp`; `themes.xml`'s `statusBarColor`/`navigationBarColor`
  (ignored from target 35).
- **Files**: `WaveformReader.save` ignores `renameTo`'s result; the equalizer's preset write has
  no fsync. Run-long caches with no limit: `GeniusLookup`, `OnlineLyrics`, `YouTubeLookup`.
- **`.gitignore`**: add `.claude/settings.local.json` and `.claude/worktrees/`.
- `AudioFoolApp` deletes 0.2.4's `waveforms/` at every start: can go with the Last.fm leftovers'
  cleanup (waits on the user).

## Refactors (one session each; the pictures should stay pixel-identical)

- **One HTTP helper** in `core/net` for the five near-identical clients (`GeniusClient`,
  `LrcLib`, `YouTubeClient`, `GitHubReleases`, `GitHubContents`; `ApkDownload` close), with
  timeouts and a size cap, keeping each service's fake for tests. Also copied: `escape` (Genius,
  LRCLIB), `USER_AGENT` (two pairs), the JSON `text()` helper (5×), the hex digest (5×).
- **One BASS open/free** in `BassRuntime` for `Decoder.open`, `WaveformReader.read` and
  `TrackAnalyzer`.
- **One cover decoder** in `art/` (`Thumbnails`, `SystemControls`, `StatisticsScreen`,
  `CoverViewerScreen`), and **one atomic write** beside `SafeFile` (`ArtDiskCache`,
  `WaveformReader`, `Equalizer`).
- **Player's copies**: the end-of-queue reset in `onFinished` and `advanceRemote`; `letGoOf`'s
  two branches.
- **UI parts**: the lifted surface (7×), the prompt box (3×: `UpdateBox`, Equalizer's
  `PromptBox`, Edit Tags' `UnsavedPrompt`), the token text field (4×), one `ArtHeader` for
  `AlbumHeader`/`PlaylistHeader`/Genius' `SongHeader`, the song rows' shared cells,
  `artist.ifBlank { groupingArtist }` (6×) as `Track.shownArtist`, `HistorySyncPanel`/`YouTubePanel`
  and `SetUpForm`/`YouTubeKeyForm`, `AppRoot`'s browser intent (3×).
- **Split the big files**: `Player.kt` (the FiiO signals, the readout/audio path/Debug report,
  focus and unplug), `NowPlayingScreen.kt` (`Seekbar.kt`, `ArtMenu.kt`, the controls),
  `EqualizerScreen.kt` (sliders, prompts), `LibraryScreens.kt` (playlists), `UsbDriver.kt` (UAC
  requests and volume, the report); shared parts out of screen files into `Parts.kt` and a
  `Menus.kt`.
- **Drawing cost**: the seekbar recomposes every frame while playing (read the place in the
  draw; the times through `derivedStateOf`); `tokenSurface` makes its paths, paints and blur on
  every draw (`drawWithCache`); `Modifier.tappable` is a `@Composable` factory (low value).
- Core's `UsbFeedback`/`PacketSizer` are tested twins of the C++ that ships: say in both files
  that they change together.
- **Tests**: one shared test-utility file (`waitFor` 3×, `FakeYouTube` 3×, `FakeGenius` 2×, the
  theme setup in 17 files, ThemeLab's `FolderLine` 13×; `YouTubeSetupTest` never cancels its
  scope). No tests yet: `ListeningHistory`'s rows, `EqualizerFiles.text`, `AppSettings`' folder
  JSON, core's `SpectrumScale`. Four S24 "-end" pictures are identical to their base.

## Docs drift

- `design/progress.md` (234 KB) holds 34 unticked device items for features gone (Last.fm, the
  Last.fm-era Listening History, the pre-0.20 update pop-up, the buttons beside the names,
  Repeat): close them and move them to the archive.
- `README.md`: "version 1 (0.1.5)", the logo menu's rows, and nothing on Play On, the
  equalizer, Edit Tags, YouTube or the update check; Google Play services missing from the
  licences.
- `docs/code-map.md` names `LastFmApi` (gone), leaves out `YouTubeClient`/`GitHubContents`, and
  says `Controls` lights Repeat. `HANDOFF.md` names `updateCheckedAt`/`updateSkipped` (stored
  nowhere), its package lists miss several folders, and it has no row for the equalizer's
  storage (`no_backup/eq/`, SharedPreferences `equalizer`).
- The release skill points to HANDOFF's *This PC's quirks* (now in `docs/build-and-emulator.md`);
  `CLAUDE.md`, the skill and `tools/build.sh` say the user types the Last.fm key "spec 7".
- `docs/listening-history-plan.md`, `design/session-prompts.md` and `START-HERE.md` are history.
- `docs/build-and-emulator.md` says `adb push <folder> /sdcard/`; `make-sample-music.sh` writes
  `<folder>/Music`. (Its logo position was fixed on 2026-12-10.)
- Build config: `robolectric.properties` at `sdk=36` with no reason given (compile/target 37);
  the wrapper has no `distributionSha256Sum`.

## Waiting on the user's decision

1. ✅ 2026-12-10, removed (the user's call). **Repeat in `resume.json`**: remove it (old files still load), or leave it. Recommended:
   remove, together with the Last.fm leftovers on the phones.
2. ✅ 2026-12-10, on (the user's call): 32.7 MB → 10.8 MB. **Shrinking the release build (R8)**: the APK is 32.7 MB, 24.4 MB of it code. Needs keep
   rules for `com.un4seen.bass` and an emulator pass. Worth doing, not urgent.
3. ✅ 2026-12-10, kept and reworded (the user's call). **`tools/build.sh`'s Last.fm key check**: it requires the old key in `gradle.properties`
   though no build reads it (question 4 of `docs/listening-history-plan.md` was never asked).
   Recommended: keep the check while the key is there; reword "spec 7".
4. ✅ 2026-12-10, pruned to 0.30.1's APK (the user's pick). **`dist/` on this PC**: 2 GB of old builds; the 0.8.1–0.18.0 APKs carry the Last.fm key.
   Not in git.
5. **Git LFS** for the screenshots' history (`.git` 203 MB): a new tool; not recommended.

# AudioFool Android — Progress

Update this at the end of every session: tick off what's finished, note anything left open, and record every decision that changed or filled in the spec.

## Sessions

- [x] **1. Project, theme and library** (spec §1, §2, §8) — 2026-10-24
- [x] **2. Library screens, navigation and search** (§2, §3, §4) — 2026-10-24
- [x] **3. Playback** (§3, §5, §6.1, §6.3) — 2026-10-24
- [x] **4. Bit-Perfect, DSD over DoP, and an M21 test build** (§6) — 2026-10-24
- [x] **5. Last.fm, Statistics, polish and release** (§4.5, §4.6, §7) — 2026-10-24, released as v0.1.0
- [x] **0.1.1 fixes** from the first device reports — 2026-10-25
- [x] **0.1.2**: the M21's headphone out — 2026-10-25 (didn't take: 0.1.3)
- [x] **0.1.3**: the M21 recognised by its speaker's name; unplug from the jack — 2026-10-25
- [x] **0.1.4**: no click at a restart or a tap (the desktop's seek fade) — 2026-10-25
- [x] **0.1.5**: unplug pauses on the M21; its readout goes by FiiO's reported rate (both checked on the M21 over adb) — 2026-10-25
- [x] **0.34.0** (versionCode 95): "· Q2" on the Shanling Q2 player's plays in Listening History's Recently Played (the user's request) — 2026-12-27, released as pre-release [`v0.34.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.34.0) (APK SHA-256 `24804c74…0ab45b`, the uploaded copy and GitHub's digest checked). Core 756 and app 287 tests, 500 pictures (8 re-recorded); checked on the emulator (installs over 0.33.5 with library and history kept, "· Phone" still right, plays, no crash). A Q2 play itself was only seen in the pictures: the emulator can't reach the sync repository.
- [x] **0.33.5** (versionCode 94): Listening History's TOTALS and Library Statistics' LIBRARY and LISTENING cards centre their figures (the user's report and pick) — 2026-12-20, released as pre-release [`v0.33.5`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.5) (APK SHA-256 `d0c80413…4620fbfd`, the uploaded copy and GitHub's digest checked). Core 756 and app 284 tests, 500 pictures (32 re-recorded); checked on the emulator (installs over 0.33.4, the cards centred, plays, no crash).
- [x] **0.33.4** (versionCode 93): the two call bugs, a song or Shuffle tapped during a ring and an unplug during a call — 2026-12-17, released as pre-release [`v0.33.4`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.4) (APK SHA-256 `4dac53e1…efc5f195`, the uploaded copy checked). Core 756 and app 284 tests, 500 pictures unchanged; checked on the emulator, unplugs aside.
- [x] **0.33.3** (versionCode 91): Debug's Pauses and App ended, to find why the music pauses through a USB DAC on the S24 (cause still open), and music carrying on after two interruptions in a row — 2026-12-17, released as pre-release [`v0.33.3`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.3) (APK SHA-256 `68bc6df6…91b1181d`, the uploaded copy checked). Core 756 and app 276 tests, 500 pictures (4 new); checked on the emulator (installed over 0.33.2, the library kept).
- [x] **0.33.2** (versionCode 89): Listening History without its 2025 slot, the Year menu holding last year as any other (the user's request) — 2026-12-15, released as pre-release [`v0.33.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.2) (APK SHA-256 `8c74d40d…43648ca1`, the uploaded copy checked). Core 744 and app 276 tests, 496 pictures (20 re-recorded, 4 gone); checked on the emulator (installed over 0.33.1, the library kept).
- [x] **0.33.1** (versionCode 88): the first sync's stutter, the log's save serializing outside its lock and Listening History adding up once a sync settles (the user's "look into the first-sync stutter", then "Fix both") — 2026-12-14, released as pre-release [`v0.33.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.1) (APK SHA-256 `cb886cee…6202156f`, the uploaded copy checked). Core 744 and app 280 tests, 500 pictures unchanged; timed on the real record; checked on the emulator (installed over 0.33.0, the library kept).
- [x] **0.33.0** (versionCode 87): Listening History's Year menu, the years holding a play after All, Last Year's own year lighting its slot (the user's request, after the Spotify history was imported on the desktop) — 2026-12-14, released as pre-release [`v0.33.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.0) (APK SHA-256 `6beb9cec…8abd256`, the uploaded copy checked). Core 743 and app 279 tests, 500 pictures (12 new); checked on the emulator (installed over 0.32.0, the library kept).
- [x] **0.32.0** (versionCode 86): back from Now Playing always goes to the song's album, then that artist's albums, then Artists on its ARTISTS tab, wherever Now Playing was opened from (the user's request) — 2026-12-12, released as pre-release [`v0.32.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.32.0) (APK SHA-256 `2d135ad3…fead85e2`, the uploaded copy checked). Core 741 and app 266 tests, 488 pictures unchanged; checked on the emulator (installed over 0.31.0, the library kept).
- [x] **0.31.0** (versionCode 85): UI/UX review finding 4, Light contrast on the window: mobile `color.onWindow.*` for text and the seekbar straight on the window grey, darker in Light (WCAG AA 4.5:1), Dark unchanged (the user's pick, "Yes, build it") — 2026-12-10, released as pre-release [`v0.31.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.31.0) (APK SHA-256 `e8268a79…5297b5a38dd4`, the uploaded copy checked; commit `8e9b10e`, bump `ac8eb9c`). Core 741 and app 258 tests, 98 of 488 screenshots re-recorded (every other Dark picture unchanged), lint clean. On the emulator (subagent): installed over 0.30.2 with the library kept; in Light the artist and seekbar #0E5048 with Play/Pause #15786C (with a blue cover, a darker and a lighter shade of it), times and readout #4A4744; Dark as before; playback, Next, Lyrics, Analyze, no crash; the emulator shut down after.
- [x] **0.30.2** (versionCode 84): the code review's quick cleanup: R8 on for release (32.7 → 10.8 MB), lint in `tools/build.sh`, dead code, unread tokens and two libraries out, 0 compiler warnings, three jobs off the main thread, Repeat out of `resume.json`, Last.fm's leftovers deleted at start, `dist/` pruned (the user's "move forward with cleaning these up") — 2026-12-10, released as pre-release [`v0.30.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.30.2) (APK SHA-256 `39f7c901…f4467e927eb`, the uploaded copy checked). Core 741 and app 254 tests, 488 screenshots unchanged, lint against the new baseline. On the emulator (subagents): a full pass on the first R8 build, then 0.30.2 itself over 0.30.1: Version 0.30.2, tags, FLAC and Gapless (2 joins, 0 underruns, 11.94/12.00 s), Now Playing, media keys, Statistics and Debug, the queue reopened paused; no crash; the emulator shut down after.
- [x] **0.30.1** (versionCode 83): the code review's bug fixes: the index strip's crash when a scan lands mid-touch, the seekbar frozen by a new song mid-scrub, the waveform holding an ejected SD card's file, the player's start order, the update pop-up's Cancel, guards for the Keystore and the C++ tag reader (the user asked for an app review, then "Fix the bugs first") — 2026-12-10, released as pre-release [`v0.30.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.30.1) (APK SHA-256 `d87e98df…b12ee41da`, the uploaded copy and GitHub's digest checked). Core 740 and app 252 tests, 488 screenshots (one full run failed Search's six cursor pictures, the known trap; the rerun passed); two new touch tests fail on the old code. On the emulator (subagent): installs over 0.30.0 keeping the library, cold start 1.5 s, Version reads 0.30.1, plays, an SD card ejected with a card song shown (also 180 ms after a new one) leaves the app running; the emulator shut down after.
- [x] **0.30.0** (versionCode 82): YouTube comments on the Genius screen, after Genius's sections, the 20 most-liked of the video's top 100 comments, with the user's own key in Settings › YouTube (the user's request and picks) — 2026-12-09, released as pre-release [`v0.30.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.30.0) (APK SHA-256 `93cc3535…a236b3633`, the uploaded copy checked). Core 740 and app 249 tests, 488 screenshots; on the emulator (subagent): installs over 0.29.1 with the library kept (901 tracks), no crash; Settings' YouTube panel and form, the wrong-shaped key refused, and a made-up key turned down by the real YouTube ("YouTube didn't accept the key.": the emulator reaches googleapis.com through Zscaler); History Sync was never set up there, so a saved token opening after `KeystoreSecret` is for the S24; Genius itself can't load there (Zscaler), so the comments are untried. Commits `e56db82` (feature), `71727e0` (bump), `0ad7b0e` (docs); after it, spec 5.2's opening line fixed to the title's tap (`c236211`, the user's OK). The user's calls: the own-key official API, the 20 most-liked of 100, no panel without Genius's video, the hint before a key; turned down: reading YouTube without a key (posing as a browser), YouTube's own top 20, a YouTube search when Genius has no video, no panel before a key (Decisions, 2026-12-09)
- [x] **0.29.1** (versionCode 81): a tap on Now Playing's title opens Genius, no long-press (the user's request) — 2026-12-09, released as pre-release [`v0.29.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.29.1) (APK SHA-256 `ebf2bd8f…e71a720b`, the uploaded copy checked). Core 727 and app 231 tests, 468 screenshots; on the emulator (subagent): installs over 0.29.0 with the library kept; a tap on the title opens Genius, a long hold opens it once, a swipe on it skips both ways and opens nothing; no crash; shut down
- [x] **0.29.0** (versionCode 80): Now Playing's heart over Lyrics and Shuffle over a new EQ button, each pair as tall as Play/Pause; Genius on a long-press of the title; the cover menu's Equalizer row gone (the user's request) — 2026-12-08, released as pre-release [`v0.29.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.29.0) (APK SHA-256 `13a1081b…a048c85`, the uploaded copy checked). Core 727 and app 230 tests, 468 screenshots; on the emulator (subagent): installs over 0.28.0 with the library kept; the four buttons' tops and bottoms level with Play/Pause's (within 1 px); no Genius button; no Equalizer row in the cover menu; Lyrics and EQ open their screens; EQ's letters #8C93A0 off, #598AFF (the cover's blue) on, the readout "Speaker · 48 kHz · EQ"; a long-press on the title opens Genius, a tap does nothing, a swipe on it skips; no crash; left with the EQ off, shut down
- [x] **0.28.0** (versionCode 79): the built-in equalizer, Peace's 13 bands, the preamp and presets, from the cover menu (spec 6.7) — 2026-12-08, released as pre-release [`v0.28.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.28.0) (APK SHA-256 `7e582bc3…62fa85e`, the uploaded copy and GitHub's digest checked). Core 727 and app 226 tests, 468 screenshots; on the emulator: installs over 0.27.0 with the library kept (901 tracks), the row and the screen, "Speaker · 48 kHz · EQ", gapless, "USB · 24-Bit · 96 kHz · Exclusive · EQ", DoP untouched ("DoP left alone" in Debug), kept across a restart, no crash
- [x] **0.27.0** (versionCode 78): Play On's volume keys, the phone's keys set the Cast device's volume (the user's request) — 2026-12-08, released as pre-release [`v0.27.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.27.0) (APK SHA-256 `a6ccf8ce…6ae763`, the uploaded copy checked). Core 660 and app 183 tests, 436 screenshots; on the emulator: installs over 0.26.1 with the library kept, the media session's volume local while not casting (a key moved the media volume 5 → 4 and back), the Play On row and list, no crash. The keys on the soundbar wait on the S24. Seen once in the check and not again: a tap on Now Playing's cover 2 s after the 4-second sample song ended opened Audio Path, not the cover menu (likely the tap landing as the screen changed; not chased, unrelated to this build)
- [x] **0.26.1** (versionCode 77): Play On rides out a dropped Cast connection and retries a song lost partway (the user's report on 0.26.0: a pause or a skip after a few minutes) — 2026-12-07, released as pre-release [`v0.26.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.26.1) (APK SHA-256 `df561aef…f8c4ad`, the uploaded copy checked). Core 656 and app 183 tests, 436 screenshots; on the emulator: installs over 0.25.0 with the library kept, the Play On row and list, This Phone, playing on in the background, no crash. The fix itself waits on the soundbar
- [x] **0.26.0** (versionCode 76): Play On, Google Cast from Now Playing's cover menu (spec 6.6) — 2026-12-04, released as pre-release [`v0.26.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.26.0) (APK SHA-256 `554d0f3d…98b3bd00`, the uploaded copy checked). Core 649 and app 183 tests, 436 screenshots; on the emulator: the Play On row, Android's local-network question, the list with This Phone and "Looking for devices…", back to This Phone, no crash. Not yet on a real Cast device
- [x] **0.25.0** (versionCode 75): Last.fm replaced by AudioFool's own listening record, synced with the desktop's through the user's GitHub repository; Settings' History Sync panel; Listening History rebuilt on the record (spec 4.5, 4.7, 7) — 2026-12-02, released as pre-release [`v0.25.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.25.0) (APK SHA-256 `b2003df8…98cbc53`, the uploaded copy checked). Core 637 and app 175 tests, 428 screenshots; on the emulator: a 84 s play recorded and shown with "· Phone", a short listen counted as minutes only, the Set Up form, installs over 0.24.1, no crash. The real sync waits on the token typed on a phone
- [x] **0.24.1** (versionCode 74): the audio path panel, a tap on Now Playing's output readout (spec 6.5); the track count in the quality line's grey (spec 5) — 2026-12-01, released as pre-release [`v0.24.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.24.1). A new feature in a last-number build: the user chose 0.24.1 over 0.25.0. On the emulator: installs over 0.24.0, the panel opens and closes, the count and quality the same grey in both themes, no crash
- [x] **0.24.0** (versionCode 73): EQ apps such as Wavelet reach the shared output; the Bit-Perfect ways stay out of their session (spec 6.1) — 2026-11-23, released as pre-release [`v0.24.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.24.0)
- [x] **0.23.4** (versionCode 72): a tap on Now Playing's quality line opens Analyze; no Analyze button (spec 5, 5.1) — 2026-11-23, released as pre-release [`v0.23.4`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.4)
- [x] **0.23.3** (versionCode 71): the UI/UX review's quick wins: network errors in plain words, Bit-Perfect "On"/"Off" in Settings, "Loading the library…", a faded Connect and the Last.fm field clear of the keyboard, Search's "No matches" (spec 2, 4.1, 4.4, 4.5) — 2026-11-22, released as pre-release [`v0.23.3`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.3)
- [x] **0.23.2** (versionCode 70): Now Playing's title 18 instead of 22 (spec 5) — 2026-11-20, released as pre-release [`v0.23.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.2)
- [x] **0.23.1** (versionCode 69): Analyze, Genius and Lyrics beside the artist and album; only the cover moves on a swipe (spec 5) — 2026-11-20, released as pre-release [`v0.23.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.1)
- [x] **0.23.0** (versionCode 68): Analyze, Genius and Lyrics as buttons above Now Playing's quality line, out of the cover menu (spec 5) — 2026-11-20, released as pre-release [`v0.23.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.0)
- [x] **0.22.1** (versionCode 67): the output row no longer says "Resampled" ("Speaker · 48 kHz"; spec 5, 6.2, 6.3) — 2026-11-18, released as pre-release [`v0.22.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.22.1)
- [x] **0.22.0** (versionCode 66): a long-press on Now Playing's heart opens Liked Songs; Liked renamed "Liked Songs" (spec 4.8, 5) — 2026-11-16, released as pre-release [`v0.22.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.22.0)
- [x] **0.21.0** (versionCode 65): Playlists (the ARTISTS / PLAYLISTS tabs, Liked and Recently Added, a playlist's screen) and a heart in place of Repeat on Now Playing (spec 4.1, 4.8, 5) — 2026-11-12, released as pre-release [`v0.21.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.21.0)
- [x] **0.20.0** (versionCode 64; 63 went to the emulator's test build 0.19.9): a tap on Version checks for updates; the app no longer looks by itself (spec 9, 4.1) — 2026-11-12, released as pre-release [`v0.20.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.20.0)
- [x] **0.19.1** (versionCode 62): Now Playing's track count at the quality's size (spec 5, item 4); the update pop-up's first offer on the phones — 2026-11-12, released as pre-release [`v0.19.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.19.1)
- [x] **0.19.0** (versionCode 61; 58 to 60 went to the emulator's test builds): the update pop-up (spec 9) — 2026-11-12, released as pre-release [`v0.19.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.19.0)
- [x] **0.18.1**: no Last.fm key in the APK; Connect asks for the API key and shared secret while the phone has none saved (spec 7), so the repo can be public again — 2026-11-12, released as pre-release [`v0.18.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.18.1)
- [x] **0.18.0**: Edit Tags from the cover menu, the desktop's Edit Track Tags window for the song playing (spec 5.4); Lyrics from the cover menu, the line being sung lit as it plays, from the song's files or LRCLIB (spec 5.5) — 2026-11-11, released as pre-release [`v0.18.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.18.0)
- [x] **0.17.2**: the output row shows the music's depth, not the slot's (a 24-bit song on the M21 reads "24-Bit", not "32-Bit"; `OutputReadout.shownBits`) — 2026-11-11, released as pre-release [`v0.17.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.2)
- [x] **0.17.1**: Now Playing's swipe made easier (56 dp, 500 dp/s) and a swipe right always going back a song (`Player.stepBack`); the Previous button keeps its 3 s rule — 2026-11-11, released as pre-release [`v0.17.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.1)
- [x] **0.16.0**: Repeat at the left of the transport and Shuffle at the right; the cover full screen from the cover menu's Resolution row (pinch, drag and double tap to zoom) — 2026-11-10, released as pre-release [`v0.16.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.16.0)
- [x] **0.15.1**: the cover menu keeps only Theme and Version of the logo menu's rows (Listening History, Rescan Library, Settings and Statistics are the logo menu's only) — 2026-11-10, released as pre-release [`v0.15.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.15.1)
- [x] **0.15.0**: Version opens the releases page (the logo menu's and the cover menu's Version row, in the default browser); the mini player's buttons follow Now Playing's (the cover's colour on the three icons and Play/Pause's ring and glow; the glow only while playing); no glow at the top of the screen in Dark (every screen, Now Playing's cover-coloured one too) — 2026-11-10, released as pre-release [`v0.15.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.15.0). It replaces 0.14.1 (versionCode 49), built the same day without the Version change and never published
- [x] **0.14.0**: five layout requests (Artists' logo at the right of the search field; a shuffle button on Albums for the artist; the cover menu opened by a tap, with Bit-Perfect in it in place of the BP button; Repeat over Shuffle at the left and the transport centred; Previous and Next in the cover's colour) — 2026-11-10, released as pre-release [`v0.14.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.14.0)
- [x] **0.13.0**: Now Playing's ideas (the cover's colour on Repeat, Shuffle, the artist's name and the top glow; the glow only while playing; a time bubble while scrubbing; a ring in Light; the cover kept between songs; a press shown on the round buttons; the artist's and album's names open them; screen reader names) — 2026-11-09, released as pre-release [`v0.13.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.13.0)
- [x] **0.12.0**: Now Playing's cover colour (the seekbar, Play/Pause's icon and the ring and glow round it take the cover's main colour) — 2026-11-09, released as pre-release [`v0.12.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.12.0)
- [x] **0.11.0**: Albums' year strip (Artists' letter strip on Albums, holding release years, when the albums don't fit) — 2026-11-09, released as pre-release [`v0.11.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.11.0)
- [x] **0.10.1**: the Album page's track numbers (left-aligned at the row's start, ▶ in the playing song's number place) — 2026-11-06, released as pre-release [`v0.10.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.10.1)
- [x] **0.10.0**: Genius (the desktop's Genius window as a screen, from the cover menu) — 2026-11-05, released as pre-release [`v0.10.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.10.0)
- [x] **0.9.0**: a shuffle button on Artists plays the whole library shuffled — 2026-11-05, released as pre-release [`v0.9.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.9.0), the first from the private repo (the APK carries AudioFool's Last.fm key)
- [x] **0.8.1**: Last.fm sign-in with the username and password (AudioFool's own key built in) — 2026-11-05, installed on the S24 and the M21 over USB; not on GitHub (the APK carries the key)
- [x] **0.8.0**: Listening History (the desktop's, from Last.fm) in the logo menu and the cover menu — 2026-11-04, released as a pre-release
- [x] **0.7.4**: Now Playing's cover menu ends with the logo menu's rows (Rescan Library, Settings, Statistics, Theme, the version) — 2026-11-03, released as a pre-release
- [x] **0.7.3**: a longer mute at the first Play through a cold USB DAC (S24, BP); FiiO's jack type read strictly, and Debug shows what FiiO last sent (M21) — 2026-11-03, released as a pre-release
- [x] **0.7.2**: no molded lip at the bottom of the round buttons (Now Playing, the mini player) — 2026-11-02, released as a pre-release
- [x] **0.7.1**: the logo menu in alphabetical order with the version at the foot; the S24's Now Playing readout higher — 2026-11-02, released as a pre-release
- [x] **0.7.0**: Rescan progress: a rescan you start shows "Checking for changes…", then how it ended ("Up to date · 3 new, 1 removed") in the headers — 2026-11-02, released as a pre-release
- [x] **0.6.0**: Now Playing's cover menu (the cover's resolution, Analyze); Analyze, the desktop's spectrogram and quality opinion; the readout's bit depth before the rate — 2026-11-02, released as a pre-release
- [x] **0.5.1**: a silent `AudioTrack` plays while the BP driver plays, so Android doesn't stop the app at an app switch — 2026-10-30, released as a pre-release
- [x] **0.5.0**: Rescan Library in the logo menu; Debug says where the 1.3 s stalls at an app switch go (the app stopped, a send to the DAC, or waiting for samples) — 2026-10-28, released as a pre-release
- [x] **0.4.9**: less stutter at an app switch with BP on (128 ms sent ahead to the DAC, a 1 s ring); Debug counts the gaps by cause — 2026-10-28, released as a pre-release
- [x] **0.4.8**: paused and out of sight, the DAC goes back to Android at once (Samsung ends the app at a swipe from recents) — 2026-10-28, released as a pre-release
- [x] **0.4.7**: no silent DAC after Android ends the app while BP holds it (foreground while the DAC is held; a DAC left held repaired at the next start) — 2026-10-28, released as a pre-release
- [x] **0.4.6**: the DAC muted from the moment BP takes it until its new stream has settled: no pop — 2026-10-28, released as a pre-release
- [x] **0.4.5**: given back, the DAC returns to 0 dB with Android's media volume lowered to 1; the report counts failed packets and reads the volume back — 2026-10-28, released as a pre-release
- [x] **0.4.4**: the DAC's volume from the user only (quietest first, then where the keys left it; every volume control set); BP off and plugging in pause — 2026-10-28, released as a pre-release
- [x] **0.4.3**: never louder when the DAC changes hands (BP off came back far too loud in 0.4.2) — 2026-10-27, released as a pre-release
- [x] **0.4.2**: the DAC's volume kept across hand-backs (and Android's media volume kept with it); 64 ms in flight to the DAC so the background keeps up; refill timing in the report — 2026-10-27, released as a pre-release
- [x] **0.4.1**: the seekbar no longer flashes back after a seek; the driver's Debug row keeps its last eight notes — 2026-10-27, released as a pre-release
- [x] **0.4.0**: true Bit-Perfect on the S24: the app's own USB Audio driver (libusb), the DAC's hardware volume on the volume keys, given back with a reset — 2026-10-27, released as a pre-release
- [x] **0.3.1**: true Bit-Perfect on the S24, a test build: two ways of giving the DAC back (a USB reset; waiting for Android to close its output first) — 2026-10-27, released as a pre-release
- [x] **0.3.0**: true Bit-Perfect on the S24, step 1: the USB DAC read directly (look only, Debug) — 2026-10-27, released as a pre-release
- [x] **0.2.6**: the M21 unplugged says "No Output"; the S24's buttons higher again — 2026-10-26, released as a pre-release
- [x] **0.2.5**: the readout names the output (the DAC's name, the M21's 3.5mm / 4.4mm jack), "Exclusive" and dots; the S24's buttons higher — 2026-10-26, released as a pre-release
- [x] **0.2.4**: a smooth waveform seekbar (the desktop's 600 columns); the S24's Now Playing buttons higher — 2026-10-26, released as a pre-release
- [x] **0.2.3**: Now Playing's spacing on the S24; plugging in a USB DAC or adapter never starts the music — 2026-10-26, released as a pre-release
- [x] **0.2.2**: Statistics' Playback and Debug panels moved to a Debug screen; no border round covers; one quality line; the readout without "Shared", capitalised; Now Playing's new controls layout and a bigger cover on the M21 — 2026-10-25, released as a pre-release
- [x] **0.2.1**: the letter strip always shown; swipe-to-skip no longer leaves the art off the screen — 2026-10-25, released as a pre-release (the stuck art still to confirm on the S24)
- [x] **0.2.0**: the Artists letter strip; Now Playing swipes sideways to skip (no swipe down); the seekbar glides — 2026-10-25, released as a pre-release

## Decisions made in the design

The user made these while the mockups were designed (October 2026). The spec already reflects them.

- **Faithful layout**, not the bolder variant: the desktop's panels, rows and molded round buttons, scaled for touch.
- **No on-screen back buttons** anywhere, including Now Playing's close arrow. System back and swipe-down do it.
- **The logo is the menu button** (Settings, Theme, Statistics). No ⋮ menu; the search field takes the space.
- **Artists show their newest album's art.**
- **No library sizes in GB** on Artists, Albums or Search. Statistics shows the total size.
- **Album table is # · Song · Time.** No Kind or Disc columns.
- **Search songs show no format column.**
- **Now Playing:** no Like button and no "Hi-Res Lossless" label. The track count reads "3 / 10", right of the title. Quality is two right-aligned lines: format · sample rate, then bit depth · bitrate. The output readout sits centred under the controls.
- **Controls for a right thumb:** Repeat, Shuffle and BP stacked on the left (34 dp, smaller than the transport); Previous, Play/Pause and Next on the right, centred on Shuffle and sized to the screen height.
- **BP** replaces the Bit-Perfect chip at the top: same size as Repeat and Shuffle, labelled "BP", green when on and red when off (Light's red is the mobile token `#B3261E`, since the desktop's Light "off" is yellow and unreadable on the button face). Greyed out and not tappable on Bluetooth and the speaker.
- **Mini player** has Previous, Play/Pause and Next.
- **Theme** defaults to Dark and switches by hand.

## Decisions made for the build

2026-12-27, 0.34.0 (versionCode 95; released the same day as pre-release [`v0.34.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.34.0), the user's "prepare 0.34.0", then "Publish it"): **Recently Played says "· Q2" on the Shanling Q2 player's plays** (the user's
"Build it", after a written plan), as "· Phone" on the phones'. Spec §4.7 item 5 and §7's record.
- The user's new Q2 (Q2 Pod firmware) has an AudioFool app of its own, `C:\AudioFool-Q2`, that uploads its
  plays to the same repository as device `q2` (`q2-<yyyy-MM>.json`; 171 plays on the first day). This app
  read and merged such files already, so only the name was missing and they looked like the desktop's.
- `HistoryRows.deviceNames` holds the two names; every other device goes unnamed, a new one too. Same
  text, no colour or icon. Totals, top lists and Statistics count the Q2's plays without any change.
- The desktop gets the same label, in a session of its own in `C:\MusicPlayer`.
- Known, as with "Phone": the line is cut at its end, so a very long artist and album take the name with them.
- `HistoryRecentTest`; ThemeLab's 18th recent play ("Track 2", Memory Card Club) is now the Q2's,
  in view in the pictures scrolled to the end.

2026-12-20, 0.33.5 (versionCode 94; released the same day as pre-release [`v0.33.5`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.5), the user's "build 0.33.5", then "Publish it"): **Listening History's TOTALS and Library Statistics'
LIBRARY card centre their figures** (the user: "This listening history screen is oddly formatted,
specifically the tops cards", then confirmed they meant TOTALS). Spec §4.7 item 3 and §4.6.
- **The cause:** both cards hold two rows with different counts (TOTALS two over three, LIBRARY three
  over two), each row sharing the width equally, so with left-aligned figures the halves' and the
  thirds' left edges staggered. Offered centred (each figure and its label centred in its slot), two tiers
  (the three counts as one smaller line under Plays and Minutes) or one three-column grid (the top-right
  slot empty); **chose centred**, and **for both screens** (asked, since `Figures` draws both).
- `Figures(…, centred = true)`; the default stays left-aligned. Library Statistics' LISTENING card (one
  figure, "Listened since …") was left as it was at first (not two rows); once the screenshots showed it
  left-aligned under a centred LIBRARY, the user asked for it centred too, so all three cards are.
- **Not chosen:** asked which cards were meant, the user picked TOTALS over the TOP ARTISTS / ALBUMS / TRACKS
  lists (offered: the artist line sits under the bar, away from its album or song); don't offer new layouts
  for those lists unasked. Two tiers and one grid (above) not chosen. **Offered, no answer:** centring
  LIBRARY's Scan / "Up to date" row too (a plain row, left-aligned under the centred figures).
- Verified: 284 app tests, 32 pictures re-recorded and compared pixel by pixel with the old ones (only the
  three cards moved); on the emulator, the cards centred with its own listens and library.

2026-12-17, 0.33.4 (versionCode 93, 92 went to a first build never published; released the same day as pre-release [`v0.33.4`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.4), the user's "publish it once the emulator check passes"): **the two older call bugs found with 0.33.3**
(the user: "fix the two call bugs for 0.33.4"). Spec §6.1.
- **The session's calls (2026-12-17, 0.33.3 and 0.33.4)**: asked whether the code changed to cause the DAC
  pauses: no (above, 0.33.3). Offered plugging the S24 in after a pause or a pause log; **chose the log**
  (0.33.3). Offered fixing the two call bugs before publishing 0.33.3; **chose to publish first**, then asked
  for them in 0.33.4, and "publish it once the emulator check passes" (published with the unplug unchecked
  there: the emulator has none to make, the same as CLAUDE.md's phone-only list). The DAC-gone check as the
  call ends was my addition, to the user's "unplug the DAC" bug. Offered at the end, not answered: a DAC or
  headphones plugged *in* during a call.
- **A song picked while Android refuses the sound (a call ringing) changes nothing.** `Player.play` asks
  for the sound before it replaces the queue, not after. Artists' and Albums' shuffle buttons had the same
  bug, and turned Shuffle on though nothing started: they go the same way now (`shuffleAll` is `play` with
  shuffle on), and say they started only if they did, so Now Playing doesn't open.
- **An unplug while the music waits for a call to end keeps it paused.** The unplug receiver stays
  registered while the player waits to carry on (`followUnplugs`, `Interruptions.waiting`), not only while
  it plays; Pauses says "won't carry on after the other app's sound: unplugged…". Not always registered, on
  purpose: Android can hold a broadcast back from a sleeping app and deliver it at the next Play. To watch:
  a Bluetooth headset that Android reports as gone when a call starts would now leave the music paused.
- **And when the sound comes back, a look at what is plugged in** (`pluggedWhenInterrupted`,
  `OutputRoutes.pluggedIn`): a DAC or headphones there as the call began and gone at its end means an unplug,
  signal or not. With Bit-Perfect on the driver hands the DAC back as a call covers the app, and for 12 s an
  unplug signal counts as that hand-back's own: pulled out then, the DAC's music came back on the speaker.
  The price: an interruption that ends in the second or so while the DAC is being handed back leaves the music
  paused (Pauses says so).
- **Seen, not changed**: headphones or a DAC plugged *in* during a call. The music carries on through them
  after it, though plugging in while it plays pauses it (0.4.4).
- `BassRuntime.initialise` takes any failure to load BASS as "missing from this build"; a second try used to
  throw. The new player tests need it, on a PC without BASS.
- **Checked**: `PlayerInterruptionTest` (8 tests, the first of the player itself; 4 of them failed
  before their fix: the queue, Shuffle, the unplug, the DAC gone with no signal). Core 756 and app 284 tests, 0 failures; lint, nothing new; 500 pictures unchanged. On the
  emulator (release builds 92 and 93, a subagent; emulator shut down after): a song tapped during a ring with an
  album playing, Shuffle on and off: the album carries on, Next follows it, it ends; Artists' and Albums' shuffle
  during a ring start nothing and leave Shuffle as it was, and work without a call; Play tapped during a ring
  carries on after; a plain call carries on; the unplug receiver is registered while playing and while waiting,
  not when paused by hand; Gapless Live 2 joins, 0 underruns; no crash. **Not checked there: any unplug** (the
  emulator has no wired or USB output; its test devices never reach the app's list), so the new rule rests on
  `PlayerInterruptionTest` and the S24.

2026-12-17, 0.33.3 (versionCode 91, 90 went to a first build replaced before anyone had it; released the same day as pre-release [`v0.33.3`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.3), the notes taken as shown): **Debug says why the music stopped, and two
interruptions in a row no longer leave it paused** (the user: "Using a usb-c dac and the s24u, the audio
is getting paused or stopped quite often. Did something change in the code to make this happen?"; "let's
go the 0.33.3 route" to a pause log and the fix). Spec §4.6, §6.1.
- **What the code says about the pauses themselves**: nothing that pauses changed. The USB driver's
  streaming is as of 0.5.1 to 0.7.3, the pause rules of October; Play On (0.26.0) only added "not while
  casting" to them. Not ruled out: R8 (0.30.2) with the driver, never tried on the S24. **The cause is
  still open**: this build is to name it.
- **Pauses** (Debug's Playback panel, under Output; my call: near the top, it is what's asked for now):
  day, time, reason, song and place, the last 30. Saved in a new file, `no_backup/pauses.txt` (+ `.bak`),
  since Android ending the app is one of the suspects. `Player.setPaused(why)` is the only way to stop,
  so a new way can't be added without a reason. Also listed: music carrying on after an interruption,
  Android refusing the sound at Play, and Android refusing to keep the service in the foreground.
- **App ended**: Android's own record (`getHistoricalProcessExitReasons`, the last 10), with
  `setProcessStateSummary` telling it whether music was playing; nothing of it is stored by the app.
- **A pause through the media session names its source**: the media key and its device if one came within
  1.5 s, else the app that asked (the shade, Bluetooth, another app). A DAC's or cable's button can press
  Pause by itself.
- **The interruption fix**: at each interruption the player asked "is it playing?" to decide whether to
  carry on; at a second one, already paused for the first, the answer was no. Core `Interruptions` keeps the
  first answer. **The user's own Pause or Play meanwhile now ends the wait** (my call): before, a
  Pause pressed during a call was undone when the call ended. A Play that Android refuses (a call
  ringing) doesn't end it: the first build got that wrong, found on the emulator. Music that was waiting and
  now won't carry on says so in Pauses.
- **Seen, not changed (to ask)**: headphones or a DAC pulled out *during* an interruption aren't noticed
  (the unplug receiver is off while paused), so the music carries on through the speaker after the call
  (from the code, not tried). And **another song picked while a call rings**: Android refuses it, but
  `Player.play` has already swapped the queue, so after the call the old song carries on against the new
  queue: it can loop its album with Next dead, until a song is tapped (seen on the emulator; 0.33.2's
  code has the same order).
- **Checked**: core 756 and app 276 tests, 0 failures; lint, nothing new; 500 pictures, 4 of them new
  (`debug-playback`), the rest unchanged. On the emulator
  (release builds, a subagent; emulator shut down after): installed over 0.33.2 with the library kept; the app's
  Pause, a media key, the shade, a ringing call (paused, then carried on), another app taking the sound, the queue's
  end and an ejected card each gave their own line; Pause during another app's sound stayed paused; the lines
  survived a force-stop, and App ended told "while playing" from "while paused" and named a forced crash; Gapless
  Live 2 joins, 0 underruns; no crash of its own. **Not checked**: two interruptions in a row on a device
  (Android there turns a notification down by itself; `InterruptionsTest` covers the rule), an answered call,
  a real unplug, Bluetooth, anything through a DAC.

2026-12-15, 0.33.2 (versionCode 89; released the same day as pre-release [`v0.33.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.2)): **Listening History's 2025 slot is gone** (the user's
request: "It's already in the Year dropdown, so I don't think we need it twice"; "Yes, remove it" to
the plan). Spec §4.7.
- **The row** is 1W · 1M · 3M · YTD · All · Year⌄, six equal slots instead of seven (59.8 dp each on
  the M21, 51 before). Last year picked from the menu now lights the Year slot ("2025"), as any year;
  this replaces 0.33.0's rule that it lit the Last Year slot. Same figures either way.
- **Code**: core `HistoryWords.slots` (the desktop's periods without Last Year) and `shortLabel`
  without a date; `HistoryPeriods.lastYear`, `HistoryState.pick` and `tickedYear` removed.
  `HistoryPeriod.LastYear` stays in the core, as the desktop's.
- **Checked**: core 744 and app 276 tests, 0 failures; lint, nothing new; `verifyRoborazziDebug`.
  Pictures (a subagent, both themes, both phones): 20 re-recorded, nothing changed outside the
  switch row, no label cut off; the 4 `-year-menu-last-year` pictures deleted with their tests. The
  M21's tightest label is "2021⌄" at 47.0 of 59.8 dp, and at font size 1.3 "Year⌄" at 51.5. On the
  emulator (0.33.2, a subagent; emulator shut down after): installed over 0.33.1 with the library
  kept (901 tracks); every period and the Year menu worked, no crash; with the clock set to January
  2027, so 2026 was last year, the row had no slot for it and picking it lit the Year slot with its
  764 plays. Not checked: a chosen year at font size 1.3 (no picture; estimated to fit).

2026-12-14, 0.33.1 (versionCode 88; released the same day as pre-release [`v0.33.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.1), the user named the number and took the notes as shown): **the first sync's stutter** (the
user's "look into the first-sync stutter", then "Fix both" to the two causes found). Nothing seen
changes. `docs/` and the spec say nothing about either, so neither changes.
- **The save no longer makes the files' bytes under the log's lock** (`ListenLog.save`): it copies
  the unsaved files' listens under the lock and serializes and writes them outside it. With a first
  sync's 92 months of the Spotify import, making the bytes under the lock took 45 to 98 ms on the
  PC (up to ~0.4 s on a phone), during which playback's `add` and Listening History's `all()`, both
  on the main thread, waited.
- **Listening History adds up again once the record has stopped changing for `SETTLE_MS` (0.5 s)**
  (`ListeningHistory.watch`, `collectLatest` and a delay): a sync changes the record once per file
  it merges, and each change started a new sum, dozens running at once. A period or year chosen, and
  the screen coming back, still add up at once. A listen saved while the screen shows appears half
  a second later.
- **A sum overtaken by a newer one stops**: `ListenStats.summarize` calls a `checkpoint` every
  `CHECK_EVERY` (4,096) listens and around the sort; `HistoryState.of` passes it on, and the page
  gives it `ensureActive()`. Cancelling the old sum already happened; it just ran to the end.
- **Checked**: `HistoryTest.a_sum_calls_its_checkpoint_as_it_goes_and_stops_when_it_throws`,
  `HistoryYearTest.a_sum_overtaken_by_a_newer_one_stops`. On the real synced record (a subagent's
  probe, removed after: 107 files merged as a first sync does, 78,655 listens, `onChanged` 107 times,
  then `save()` while another thread called `add` and `all()`, 5 rounds): `add` waited at most
  2.0 ms (median longest 0.06 ms) during the save, `all()` at most 8.7 ms, no more than it takes with
  no save running (copying 78,655 listens, up to 19 ms); the old way made the bytes under the lock for
  55 ms (59 max). `save()` itself takes about 0.5 s, nearly all writing the files and their `.bak`,
  now outside the lock. On the emulator (0.33.1, a subagent; emulator shut down after): installed
  over 0.33.0 with the library kept; periods and a year switched at once; with the page open, three
  12 s songs played to their end took Plays from 761 to 764 one by one, "Just now" in Recently
  Played; no crash. Not checked: a first sync on a phone (they may have done theirs already).

2026-12-14, 0.33.0 (versionCode 87; released the same day as pre-release [`v0.33.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.0), the user named the number and took the notes as shown): **Listening History's Year menu** (the user's request,
relayed from the desktop session that imported their Spotify history, 2019 to 2026: "We'll probably
need a year dropdown", as the desktop got in its commit `401e6dc`; the plan approved as offered).
Spec §4.7.
- **The slot**: a seventh slot after All, "Year" and `AppIcons.CHEVRON_DOWN` in the word's colour
  (`listeningHistory.yearChevronSize` 12, `yearChevronGap` 4, the desktop's numbers, new in
  `mobile-tokens.json`). A year picked: the slot reads it in the chosen look, no period word is
  chosen; a period word tapped leaves it. Empty words "Nothing played in 2021.". No tooltip.
- **The menu**: the logo menu's look (`MenuSurface`, `MenuCheckRow`), `yearMenuWidth` 128 wide,
  hanging from the slot's right edge (in line with the panels), scrolling past ten rows
  (`yearMenuMaxHeight` 492, no scrollbar); the year shown checked in `control.iconNeutral`, as the
  EQ's preset menu checks a choice.
- **Last Year's own year picked chooses the Last Year slot** (the user's call, over the desktop's
  way of showing it in the Year word: the phone's Last Year slot already reads "2025", so the row
  would show it twice); the menu checks 2025 while that slot is chosen. YTD checks nothing (my call:
  a period, not a year; open to change).
- **Code**: core `HistoryPeriods.yearRange`, `years` and `lastYear` (ported from the desktop's
  `YearRange` and `Years`), `HistoryWords.yearLabel` and `yearEmptyText`; the app's
  `HistoryState` (`year`, `years`, `tickedYear`, `yearLabel`, `switchedTo`, `pick`),
  `ListeningHistory.chooseYear` (the desktop's `SelectYear`), `ListeningHistoryScreen`'s
  `YearSlot` and `YearMenu`. ThemeLab's made-up listens gained plays in 2025, 2023, 2021 and 2019.
- **Checked**: `:core:test` and `:app:testDebugUnitTest` (1,022 tests together, 0 failures; new:
  2 in `HistoryTest`, one the desktop's year test ported, and 5 in `HistoryYearTest`), lint (nothing
  new), `:app:verifyRoborazziDebug`. Pictures (a subagent, both themes, both phones): only the switch
  row moved in `listening-history`, `-empty` and `font130-listening-history` (0 pixels changed
  outside it); new `listening-history-year`, `-year-menu` and `-year-menu-last-year` (the last two
  in `ThemeLabListeningHistoryTest`, a popup needing a screen capture). Every label is whole and none
  is cut short with "…"; the M21's tightest is "2021⌄" at 92% of its 51 dp slot. **At font size 1.3
  the word and chevron fill the slot** (96% on the M21) and the M21's chevron draws at about 80%
  of its size; nothing is cut. The menu's right edge lines up with the panels (0 px), its surface
  is the EQ menu's pixel for pixel, and the right year is checked. On the emulator (0.33.0, release build, a subagent; emulator shut
  down after): installed over 0.32.0 with the library kept; the menu listed 2026 (the emulator's only
  year), checked it once picked; from 1W, picking 2026 took Plays from 41 to 761 and changed the top
  artist; Recently Played stayed; YTD, All and the 2025 slot brought "Year" back; back and a tap
  outside closed the menu; no crash. Not seen there: picking Last Year's own year (no 2025 plays).
- **Responsive with the Spotify history** (a subagent timed the real synced record on this PC:
  107 files, 78,650 listens, 51,417 plays): the record loads in the background at start (about 0.1 to
  0.2 s here); a tap's only main-thread work is `log.all()`, about 1 ms here; the adding up runs in
  the background: YTD about 22 ms, All Time about 66 ms, a single year about 7 ms, `years` about 9 ms. On
  a phone 2 to 4 times slower, All Time on the M21 reaches about 0.3 s. Seen, then fixed after the
  release (the decision above, "The first sync's stutter"): the first sync that brings the 92
  Spotify files added the page up again once per file if it was open, and saving them held the
  log's lock for roughly 0.1 to 0.4 s on a phone.

2026-12-12, 0.32.0 (versionCode 86; released the same day as pre-release [`v0.32.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.32.0), the user took the number and the notes as shown): **back from Now Playing always goes to the song's
album, then that artist's albums, then Artists** (the user's request: "From the now playing screen,
when swiping back, can we make it so it always goes back to the album, then that Artist's albums,
then all artists?"; "Go ahead" to the plan). Spec §1 and §5; §4.1's and §4.2's shuffle buttons now
go back that way too (back went straight to Artists and to Albums until then, decisions of 0.9.0
and 2026-11-10).
- **How**: while Now Playing is on top, `AppRoot` sets the screens under it to
  `nowPlayingWayBack` (Artists, `Albums(album.artistName)`, `Album(…, song)`) with
  `Navigator.setBelowTop`, and again when the song changes, so predictive back shows the album
  during the gesture. Whatever was under Now Playing (Search, Settings, a playlist, Listening
  History, an earlier Now Playing) is dropped, as back could no longer reach it.
- **The song playing when back is pressed** decides the album (my call: the music may have moved on
  to another album since Now Playing opened).
- **The album opens scrolled to the song, drawn chosen**, as the album name's tap opens it (my
  call). A screen already in its place stays as it was (its scroll position): coming from that
  album, the usual Artists → artist → album path, it is as it was left. Reached through Search, the
  album was one level deeper, so it opens fresh, scrolled to the song. An album under Now Playing
  with a song chosen (the way back's own, a Listening History row's) is set again when the song
  moves on within it, so the song chosen is the one playing.
- **The artist is the one the album is under**, not the guest a song's artist line leads to
  (`artistRouteFor`), so the album is in the list back goes to.
- **Artists ends on its ARTISTS tab** even if it was left on PLAYLISTS (the plan said so; "Go
  ahead"): the tab's state moved from `ArtistsScreen` up to `AppRoot` (`playlistsTab`), set to
  ARTISTS when the way back is set.
- The screens Now Playing opens still come back to it first. A song the library doesn't hold (not
  read yet at start-up) leaves the stack as it was.
- **Checked**: `:core:test` (741), `:app:testDebugUnitTest` (266; `NavigatorTest` 13, 8 new:
  the way back, an album kept, one following the song, an earlier Now Playing dropped, Lyrics
  first, a guest, a song not held), `:app:verifyRoborazziDebug` (no picture changed), lint (nothing
  new). On the emulator (release build, a subagent; emulator shut down after): back ×3 from Now
  Playing opened from Search, from Settings (by the notification: Settings has no mini player),
  from Liked Songs and Recently Added left on PLAYLISTS (ended on the ARTISTS tab), from Artists'
  shuffle, and the usual path (the artist's albums and Artists kept their scroll) all went album →
  artist's albums → Artists; a song played on into another album went back to the new one;
  Lyrics, the EQ and Genius came back to Now Playing first; the predictive-back preview showed the
  album; no crash. Not seen there: an album long enough to scroll (the samples have ≤ 6 songs), so
  "scrolled to the song" is on the phone lists; the follow-the-song fix came after the emulator run
  and is checked by its test only.

2026-12-10, after 0.31.0: **UI/UX review finding 5, the screen-reader gaps, skipped** (the user's
call, "I think we can skip fixing this", on seeing the plan). The plan, not built: headings on
panel headers and screen titles, the music folder rows as checkboxes, Listening History's period
switch as named tabs ("Last Week, selected"), names for the top bars' search button and Music
folders' refresh, the theme chip hidden behind its row, labels on Search's and Settings' fields,
the seekbar's time ("1:23 of 4:56"), chips and menu rows as buttons. Since the review, Search's ×
got its name ("Clear") and Last.fm's field went. Don't offer it again unasked.

2026-12-10, 0.31.0 (versionCode 85; released the same day as pre-release [`v0.31.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.31.0), the user took the number and the notes as shown): **UI/UX review finding 4, Light contrast on the
window** (the user's pick from the outstanding list, and "Yes, build it" to the plan, the seekbar
included). In Light, text and the seekbar that sit straight on the window grey (#BAB7B3) were under
WCAG AA: `accent.playback` 2.67:1 (Now Playing's artist name, the seekbar's played part, the Lyrics
line being sung; the cover's colour was fitted to it, so the same), `accent.blue` 3.98 (an artist's
albums' top-bar name), `text.muted` 4.34. The desktop colour files can't change, so:
- **Mobile `color.onWindow`** (`mobile-tokens.json`): `playback` #0E5048 (4.65), `blue` #004888
  (4.61), `muted` #4A4744 (4.62) in Light; in Dark the desktop's own `accent.playback`,
  `accent.blue`, `text.muted`, so Dark doesn't change. Spec §2, *On the window*.
- **The cover's colour** for those three is fitted to `onWindow.playback`
  (`AppTheme.coverAccentOnWindow`): in Light a shade darker than Play/Pause's, the same hue (my
  plan, the user's OK). Play/Pause, Shuffle, Previous/Next, the mini player and everything in a panel
  keep their colours. Spec §5, *Cover colour*.
- **Where**: Now Playing (artist, seekbar, times, readout), Lyrics (lit line, lines sung, source,
  subtitle), Analyze (subtitle, the notes under the spectrum), the top bars of an artist's albums
  (name, count), an album and a playlist (parent label), Listening History's period switch. Looked
  through every `text.muted` and `accent.blue`: the rest are in panels or on button faces.
- **`OnWindowContrastTest`**: the three pairs at 4.5 in both themes, Dark equal to the desktop's,
  every cover hue (5° steps, 3 saturations × 3 brightnesses, and the greys) at 4.5 on the window in
  both themes, and in Light the played part at 3:1 against the rest. All pass.
- **Pictures**: 98 of 488 re-recorded (49 per size): the screens above and the token sheet (three
  new rows, Light and Dark); every other Dark picture byte-identical. On Now Playing only the
  artist, waveform, times and readout bands changed; the controls row not at all.
- Left as it is: the seekbar's unplayed part against the window stays 1.16 (a darker one would cost
  the played part its 3:1). In Lyrics the lines sung (#4A4744) and to come (#3E3B38) are a little
  closer than before; not changed unasked.

2026-12-10, 0.30.2 (versionCode 84; released the same day as pre-release [`v0.30.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.30.2), the user took the number and the notes as shown): **the code
review's quick cleanup and its four decisions** (the user's pick: "We can move forward with
cleaning these up, too"). Nothing on screen changes: the 488 pictures are unchanged. What was done
and what is left: `design/code-review-2026-12-09.md`, *Done on 2026-12-10*.
- **R8 on for the release build** (decision 2): the APK went from 32.7 MB to 10.8 MB (code 24 MB →
  3.4 MB). `app/proguard-rules.pro` keeps BASS's Java bindings whole (its libraries fill fields and
  call back by name) and the Cast options provider (named only in the manifest's meta-data); the
  JNI bridges are kept by the default rules (their C++ passes only byte arrays and numbers). The
  mapping for a crash's stack trace is `app/build/outputs/mapping/release/mapping.txt`, rebuilt each
  build: keep the one of a build that goes out beside its APK in `dist/` (`mapping-<version>.txt`).
  Debug builds and the tests are not shrunk, so only the emulator pass and the phones can show a
  missing rule. **Emulator pass on the R8 APK** (2026-12-10, installed over 0.30.1): tags read, Vorbis,
  FLAC, MP3 and DSF played through BASS, Gapless Live 2 joins and 0 underruns with the songs 11.95
  and 11.99 s apart, the waveform, media keys and session, the EQ, Genius and Lyrics screens (their
  Zscaler errors only), a folder ticked off and on, Statistics and Debug ("BASS 2.4.18.3"), the
  queue reopened paused at 4.17 s; cold start 1.1–1.8 s; no crash or missing-class line in logcat.
- **Repeat no longer saved** in `resume.json` (decision 1): a file written before still loads, its
  `repeat` passed over (`a_file_saved_with_repeat_still_loads`). `Player`'s Repeat branches stay:
  they are the desktop's Next/Previous rules, ported.
- **Leftovers deleted at start** (decision 1; `storage/Leftovers`, off the main thread): Last.fm's
  SharedPreferences `lastfm`, its Keystore key `audiofool.lastfm`, `no_backup/scrobbles.json` (+
  `.bak`), and 0.2.4's `no_backup/waveforms` (moved there from `AudioFoolApp`). `LeftoversTest`.
- **`tools/build.sh`** runs lint (`:app:lintDebug`); only what isn't in `app/lint-baseline.xml`
  fails it (24 findings of 2026-12-10; the one error, `NotificationPermission` at
  `PlaybackService`'s fallback `notify`, is a media notification, which needs no permission).
  After fixing a baselined one, `:app:updateLintBaseline`. The Last.fm key check stays (decision 3)
  while the key is in `gradle.properties`; its comment no longer says the user types it (spec 7).
- **Off the main thread**: ticking a folder builds the library on the scan's thread, under the
  scan lock so it can't land after the scan's own result; the equalizer keeps a slider's edits
  300 ms after it rests (`aSlidersEditsAreKeptOnceItRestsNotAtEachMove`), anything else at once;
  Settings asks Android's storage service about the folders once per folder list.
- **Byte-order marks** written `\uFEFF` in `EqualizerFiles` (lint's error) and in core's `Lyrics`
  and its test (lint doesn't read `core/`).
- **`dist/`** pruned to 0.30.1's APK (decision 4, the user's pick over keeping the last three): the
  0.8.1–0.18.0 APKs with the Last.fm key are gone from this PC; notes, pictures, logs and presets stay.

2026-12-10, 0.30.1 (versionCode 83; released the same day as pre-release [`v0.30.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.30.1), the user took
the number and the notes as shown): **the code review's bug fixes** (the user asked for an app review for cleanup and technical debt on 2026-12-09, four
reviewers over the code plus a compile and lint run, then chose "Fix the bugs first"). Found by
reading the code; none was seen on a phone.
- **The index strip** (Artists' letters, Albums' years): a scan bringing a new library while a
  finger was on the strip ended the touch (the gesture was keyed on the index) and left the bubble
  on screen; with fewer labels than the one held it asked for a label that wasn't there and
  **crashed** (`IndexStripTouchTest` showed it on the old code: index 25 of 3). The touch now reads
  the labels and their places as they are, and the held label within them.
- **Now Playing's seekbar**: the next song starting mid-scrub ended the drag without
  `onDragCancel`, and the bar, the times and the bubble stayed where the finger was until the next
  drag. The drag now ends with its song, and letting go seeks nothing (`NowPlayingTouchTest`).
- **An SD card ejected**: the seekbar's waveform, decoded from the file on its own BASS stream,
  wasn't let go (only a playing or decoding song was), so a just-shown song from the card could
  get the app ended by Android on the M21. `Player.letGoOf` cancels it; the reader stops at its
  next block and frees the stream.
- **The player's start**: its `init` ran above fields it reads (the FiiO jack read as 0, a null
  runnable posted for the readout's second look), and `restoreQueue` often made the player on an
  IO thread. The start is now below every field, and the player made on the main thread.
- **The update pop-up's Cancel** during "Installing" brought it back as "Failed: … was
  cancelled"; an install resumed after Settings couldn't be cancelled at all. Both fixed.
- **Hardening**: `KeystoreSecret.open` reads any failure as null (a `ProviderException` there
  would have ended the app at every start); the C++ tag reader catches any C++ exception, the
  song reading as unparsed, instead of ending the app mid-scan (as `tagedit_jni.cpp` already did).

Left for later, found by the same review: Play On's Wi-Fi lock (`WIFI_MODE_FULL_HIGH_PERF`) does
nothing with the screen off from Android 14 on, by Android's docs, which may be behind the
soundbar's drops (check `adb logcat -s AudioFoolCast` on the S24 before changing anything);
`KeystoreSecret.seal` failing at Save still ends the app (it needs a form error, wording to agree);
the USB driver holds its lock across sleeps, so a volume key can wait about 0.5 s during a song
change with the driver; lint has never been in the loop and fails with 2 errors (a literal
byte-order mark in `EqualizerFiles.kt`, a notification-permission complaint). The review's
cleanup, refactor and docs items wait on the user's pick: all in `design/code-review-2026-12-09.md`.

2026-12-09, 0.30.0 (versionCode 82; released the same day as pre-release [`v0.30.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.30.0), the user took the number and the notes as shown): **YouTube comments on the
Genius screen** (the user's request: "on our genius screen, can we show the top 20 highest rated
Youtube comments from the official video of the song? It can just be added after all of the Genius
sections"; spec 5.2 and 4.5 changed, with the user's OK). Checked first, on the live sites: Genius's
song answer names the song's video (`youtube_url`, and a YouTube entry in `media`), its official
video as a rule (Radiohead's Karma Police: Radiohead's own), on 11 of 12 songs tried; YouTube's
comments API answers "Permission denied" without a key. Asked as four short choices, the user took
each recommended one: **the official YouTube Data API v3 with their own key**, typed in Settings on
each phone (over reading YouTube's website unofficially, which means posing as a browser, against
YouTube's terms and this project's rule); **the 20 most-liked of YouTube's 100 "Top comments"**
(YouTube can't sort by likes; over its top 20 as they come); **no panel when Genius links no video**
(over a YouTube search: 100 units a search and maybe a fan's upload); **a one-line hint until a key
is set** (over no panel). My calls, open to change: the hint and a key YouTube turns down open
Settings on a tap, and back from Settings with a key saved, the comments load; "Open on YouTube"
ends the panel in every state; "Top 20" at the header's right ("3 comments" with fewer); Save
checks the key's shape ("AIza" + 35) and then with YouTube (`i18nLanguages`, 1 unit), keeping it
only once YouTube took it (a key whose day is used up counts); the key goes in the `X-Goog-Api-Key`
header, never in an address; HTML entities YouTube has been seen to leave in plain text (`&#39;`)
are turned back into characters. History Sync's Keystore encryption moved unchanged into
`KeystoreSecret`, shared by both (same alias, same stored form: a saved token still opens; not
checked on a phone). Never run against the real YouTube API (no key on this PC); the answers in
the tests are in the shape YouTube sent for a made-up key and in its documented shape.
Verified here: core 740 tests and app 249 pass (new: `YouTubeTest`, `YouTubeSetupTest`,
`YouTubeKeyButtonTest`, 7 in the app's `GeniusTest`); ThemeLab has 20 new pictures
(`genius-youtube-no-key`, `genius-youtube-failed`, `settings-youtube`, `-setup`, `-setup-failed`)
and 44 changed, each only by the new panel (at the Genius screen's end; at the foot of Settings,
its top 37 dp on the M21), checked against COMMENTS and HISTORY SYNC to the pixel. The first
status line ("…each song's top YouTube comments.") was cut off beside Remove Key, so it became
"Set up: Genius shows YouTube comments.", up to three lines. Not checked on the emulator (no key).

2026-12-09, 0.29.1 (versionCode 81; released the same day as pre-release [`v0.29.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.29.1), the user took the
number and the notes as shown): **a tap on Now Playing's title opens Genius** (the user's request:
"tapping on the song title opens the genius page. Long pressing is unnecessary"; spec 5 changed). The
title uses `tappable`, as the artist and album do, in place of 0.29.0's long-press (`longPressable`, now
gone, and its buzz with it); the press shows while the finger is down. A finger held and let go is a
tap, so it opens Genius once; a screen reader finds the tap as "Genius" and no long-press. A sideways
swipe on it still skips. Tests: `NowPlayingTouchTest` (a tap opens Genius, a long-press is just a tap,
the tap's name) and the rest of the app's tests and pictures passing.

2026-12-08, 0.29.0 (versionCode 80; released the same day as pre-release
[`v0.29.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.29.0), the user took the
number and the notes as shown): **Now Playing's EQ and Lyrics buttons; Genius on the title** (the user's request: "Can we add an eq button on the Now Playing screen? … long
pressing the song title opens the genius screen. and remove the genius brain icon. … move the Lyrics
button below the like button. … a button that says EQ below the Shuffle button. … the bottom of the
Lyrics and EQ buttons match the bottom of the Play Pause button. and the top of the Like button and the
Shuffle button match the top of the Play Pause button"; spec 5, 2 and 8, the cover menu, 5.2, 5.5 and
6.7 changed). The plan was shown first and taken. **The controls row** has a pair each side of the
transport: the heart over Lyrics, Shuffle over EQ, each pair as tall as Play/Pause with `modeGap` (8 dp)
between, so each button is exactly (Play/Pause − 8) / 2. That is the size the heart and Shuffle already
had, 44 dp on the S24 and 35 on the M21 (the rule dates from Repeat over Shuffle, 2026-11-10), so
nothing grew or shrank and the row kept its height: nothing else on the screen moved. `modeButton`'s 34 to
44 dp limit went, so the edges line up on any screen; `eqLabelOfButton` (0.36) and `eqLabelWeight` (600)
are new; `toolButton`, `toolGap`, `toolIconOfButton` and `namesToTools` went with the buttons beside the
names. **The user's calls** (two questions, each with a recommendation): **EQ's letters light up while the
equalizer is on** in the cover's colour, as Shuffle's icon (recommended; `control.iconOff` while off);
**the cover menu's Equalizer row went** (not recommended: I offered keeping it, as it named the preset in
use; the user chose one way in). **My calls, open to change:** EQ on without a cover is `status.eqOn`, the
desktop's EQ-on colour (Shuffle's `control.shuffleOn` names another role); the letters are sized in dp like
the icons, so Android's font size can't push them out of the circle; EQ can be pressed with no song (the
Equalizer screen needs none), Lyrics can't (as before); Lyrics' icon is the heart's size
(`modeIconOfButton`, 19 dp on the S24, 15 on the M21; 18 dp beside the names). **Genius** is a long-press
on the title, with the heart's long-press buzz; the title shows the press (`state.hoverOverlay`) while the
finger is down, as the names do; a tap on it does nothing; a screen reader finds the long-press as
"Genius"; a swipe started on it skips and opens nothing (tested, also slower than a long press). The
artist and album lines take the full width. On the M21 a pair's widened 48 dp touch areas overlap in the 8 dp
between the buttons: a touch there goes to the nearer one (tested). Tests: `NowPlayingTouchTest` 34
(the pairs' edges level with Play/Pause's on both phones, the four buttons' touch areas, the gap, EQ's
state, the title's long-press and its name, long names to the cover's edge) and `SwipeToSkipTest` 13
(a swipe on the title), all passing; 84 pictures re-recorded, Now Playing's and what is drawn over it
only, the edges measured level to 0 dp. On the emulator: Sessions, 0.29.0.

2026-12-08, 0.28.0 (versionCode 79; released the same day as pre-release
[`v0.28.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.28.0), the user took the
number and the notes as shown): **a built-in equalizer** (the user's request: "External EQ apps have been failing me recently.
Can we build an EQ into AudioFool-Android? Mimicking a lot of the same features as peace apo would be
nice. 12 or 13 band eq. Pre-amp gain setting. Saving presets"; spec 6.7, new; 6.1, 6.3, 6.5 and 5's
cover menu changed). Option 2 of 2026-11-23, which the user had set aside for Wavelet. **The user's
calls** (two mock-ups in the conversation and three questions, each with a recommendation): **layout A**,
Peace's slider bank under the response curve (recommended, over B, a big curve with one band's
steppers); **the EQ runs with Bit-Perfect on**, as the desktop's (recommended): the song's own rate
still goes straight to the DAC, the readout adds " · EQ", DoP is never touched; **the user's four Peace
presets built into the app** (not recommended: I offered importing the `.peace` files so nothing personal
ships in the public APK; the user chose built in, knowing the APK and the repo are public). What was
built: the desktop's `AudioFool.Core/Equalizer` ported to core `equalizer/` with its tests
(`Biquad`, `EqDesign`, `EqProcessor`, `PeacePresetReader`, `EqualizerApoTextReader`, `EqGraph`,
`EqPresetLibrary`; `EqStage` from `OutputChain.ApplyEqualizer` / `Crossfade`), plus the phone's own
`EqPresetWriter` (Peace's own layout, so an export opens in Peace), `EqPresetNames` and `EqEdit`; the
stage runs in `Decoder.read` on the floats before the output's encoding, so every way out gets it.
**My calls, open to change:** it starts Off the first time; **each band's filter memory is kept with
its band and carried over a change** (the desktop's is by filter, and its crossfade starts the new
filters from silence: fine for a preset switch, but a slider dragged through 0 dB drops that band's
filter and would hand the next band's memory on, and a 10 Hz band from silence takes far longer than
the 10 ms fade to settle); the sliders cover ±15 dB (finer under a finger; a band's box goes to Peace's
±30); a drag moves a slider by the finger's travel, never to where it lands; the curve is in the
seekbar's colour (the desktop's EQ panel rule) on a ±15 dB scale; Flatten zeroes the preamp too;
Prevent Clipping is a button (Peace's checkbox), the preamp that takes the curve's peak to 0 dB;
choosing another preset lets go of unsaved edits, as Peace does; Delete asks first; Play On is never
equalized; the presets live in `no_backup/eq/` and the preset in use in SharedPreferences `equalizer`
(new stored data, nothing old touched). A change is heard after the output's half-second buffer
(the price of the half second that keeps gapless joins safe). **The desktop's token files were copied
again** (last copied 2026-11-04, a standing rule): they bring `status.eqOn` / `eqOff` and the desktop's
EQ, lyrics and mini player text styles; of the six values that changed, the phone reads none, and no
picture but the token sheets changed. Tests: core 727 (67 new: the desktop's 51 EQ and 27 graph tests
folded into 41, and 26 of the phone's), app 226 (11 for the model; ThemeLab 32 new pictures, the cover
menu's 16 with the new row, the token sheets' 8), 468 screenshots. On the emulator (subagent; logs in that session's scratchpad `eqcheck/`): installs over 0.27.0 with the
library kept; the cover menu's Equalizer row ("Off", then the preset); on, the readout "Speaker · 48 kHz ·
EQ" and Debug's "Marcus Bass Boost · 13 filters at 44100 Hz · 0 samples clipped"; a drag on the 1k slider,
+0.5 → +5.5, shows Edited, Save clears it; Gapless Live with the EQ on: 2 joins, 0 underruns, heard
11.955 and 11.992 s apart; Pretend USB with Bit-Perfect: a 24/96 FLAC "USB · 24-Bit · 96 kHz · Exclusive ·
EQ" (filters at 96000 Hz), the DFF as DoP "USB · 176.4 kHz · DSD over PCM · Exclusive", no EQ; a restart
keeps it on with the edit; off drops "· EQ"; no crash. Found and fixed after it: Debug's row named the
filters during DoP ("DoP left alone" now). The picture review (subagent) found the preset's name cut at
half its row, the band's box over the frequencies (half showing under it in Dark; on the M21 it hid the
thumbs) and the gains running together at font 1.3: fixed (the name has the row, the box sits at the
screen's foot over the buttons, the labels shrink together), and the preamp now shows its plus. **Seen and
left, open to change:** a 16-bit song on the shared output stays 16-bit with the EQ on, so the equalized
sound is rounded to 16 bits (far below hearing); the shared output could open as float while the EQ runs.
0.28.0's own emulator check (subagent, `eqcheck028/`) found two more, small, left as they are: the band's
box, at the screen's foot, cuts the frequency labels beside it ("21" shows "2", "16k" "6k"); and Debug's
Equalizer row is read once when Debug opens, so a toggle while it shows isn't seen until it opens again
(and while paused, until play resumes: the output thread designs the filters as it decodes).

2026-12-08, released in 0.27.0 the same day (the user chose the number and published the notes as shown, unchanged): **the phone's volume keys set the Cast device's volume
while Play On plays** (the user's request: "can we make it so that I can adjust the volume of the
music using the volume buttons on my phone?"; spec 6.6 changed). The app's own media session goes
to remote volume while casting, as it already does for the USB DAC: the keys call the Cast
session's `setVolume`, and `Cast.Listener.onVolumeChanged` keeps Android's slider in step with the
soundbar's remote and Google Home. 0.26.0's note that this needed a media session of its own was
wrong: the DAC shows ours can do it. My calls, open to change: 20 steps of 5 % (Google Home's step;
core `cast/CastVolume`, its tests); turning up takes the device off mute; casting comes before a
held DAC, then Android's media volume. Untested here (no Cast device on this network): whether
Android gives the keys to it with the screen locked or another app in front is for the S24 to say.

2026-12-05, after 0.26.0 (released in 0.26.1, 2026-12-07; the user chose the number and published the notes as shown, unchanged): **Play On rides out a dropped connection**
(the user's report: "after a few minutes the song will either pause or the song will skip to the next
track"). Found in the code, not on a phone (none plugged in): `Casting` took the Cast library's
*suspended* (a dropped connection it reconnects from on its own, typical when the phone's Wi-Fi naps
with the screen off) for the session ending, so it gave the queue back to the phone paused and
stopped the song server under the soundbar; on the reconnect the song went back to the soundbar
paused. Now (core `cast/CastRecovery`, tests in `CastRecoveryTest`): a drop is waited out for a
minute (`CastLink.GRACE_MS`) with the server still serving; back in touch, `CastOutput.reattach` puts
its callback on the session's new client and asks the soundbar's status, so a song that ended
meanwhile moves on and one it lost goes again from where it was heard; still away after the minute
(or the reconnect fails), the queue comes back paused as before. A song that stops with an error
5 s or more in goes again once from there (`CastRetry`) before it is passed over: the skip. The Cast
library's reconnection service is on (its default; 0.26.0 had it off). Each soundbar state change,
drop and reconnect goes to logcat (`AudioFoolCast`). My calls, open to change: the minute, the 5 s,
one retry. Spec 6.6 says so. Core 656 and app 183 tests, the screenshots unchanged; the fix itself
waits on the S24 and the soundbar.

2026-12-04, for 0.26.0 (the user chose the number): **Play On, Google Cast
from the cover menu** (spec 6.6; the user's request: "mimic the Spotify Connect feature … add it as an
option in the now playing screen > album art menu"). Their soundbar is a Sony HT-A7000 (Chromecast
built-in; Spotify Connect is Spotify's alone, so not usable). The user's calls: **Cast speakers and
TVs**, not the PC's AudioFool; **Google's Cast library** (`play-services-cast-framework` 23.0.0 and
`androidx.mediarouter` 1.9.0), not a Cast client of our own: the app's first library from outside
AndroidX and Kotlin; it needs Google Play services, so a phone without them (perhaps the M21) has no
Play On row. My calls, open to change: the row reads **"Play On"** with the device as its value (not
"Play On…"); the list replaces the menu in place, This Phone first, the check in
`control.iconNeutral`; a refused local-network permission shows "Allow Local Network", which opens
Android's page for the app; the readout says "Living Room · Google Cast"; the audio path panel doesn't
open while casting; WAV is always rewritten (not sent as it is); a converted song is 16-bit only from a
16-bit source, 24-bit otherwise; above 96 kHz the rate is halved or quartered by a 95-tap
Blackman-windowed FIR (core `cast/Decimator`, its tests: < 0.05 dB change to 20 kHz, > 70 dB down
where it would fold back); three failed songs in a row stop it; the device going away leaves the phone
paused, This Phone plays on; the phone's volume keys don't reach the device (not built: Cast's remote
volume needs its own media session, ours is the app's). The phone holds a Wi-Fi and a CPU wake lock
while the device plays (nothing plays on the phone to keep them awake). Untested here: there is no
Cast device on this PC's network and the emulator can't see one, so everything past the core's tests
(the song server, WAV, ranges, the downsampling) and the screenshots waits on the S24 and the soundbar.

2026-12-03, after 0.25.0 (no build): **the sync timing stays as it is** (the user's call: "It's fine
as is"). Offered: a sync when playback pauses, after the M21's two 311 plays waited from 15:47 to
15:53 for Listening History to open (pausing starts no sync). Turned down; don't offer it again.
First phone results, 2026-12-02 (the repo read from this PC): both phones set up, the S24's two
Casiopea plays and the M21's two 311 plays merged into one `phone-2026-12.json` without loss, the
desktop shows them.

2026-12-02, for 0.25.0: **Last.fm replaced by AudioFool's own listening record** (the user's
call, after Last.fm put reading a user's history behind Pro on 2026-12-01; the desktop did it first,
the same day, and its `docs/listening-history.md` is the contract both apps follow). Ported from the
desktop's `AudioFool.Core/History` with its tests (`core/.../history/`): every listen recorded as
device `phone` in `no_backup/listens/phone-<yyyy-MM>.json`, saved every 30 s heard; a play = a minute
heard (a shorter song to its end), minutes = every second heard; synced through the user's private
repository `mpaulrenlund/audiofool-listens` with a fine-grained token typed on each phone
(Keystore-encrypted, SharedPreferences `history`), at start, after a play when the last sync is
5 minutes old, when the queue runs out, when the app goes out of sight, and when Listening History
opens. The user's answers (2026-12-02): the screen plan as proposed ("Yes, build it"); the period
switch **1W · 1M · 3M · YTD · 2025 · All**; **both phones as `phone`**; **Statistics' listening
time kept as it is** (`listening.json`, its own counter). Built:
- **Settings › History Sync** in the Last.fm panel's place (spec 4.5): status and dot, the
  repository, Set Up's form (Repository, Token as dots, New Repository / New Token chips, Cancel,
  Save and Sync), Stop Syncing. The form tokens are `form.*` (were `lastFm.*`; Edit Tags' button gap
  uses them too). **My calls, open to change:** the dot is `status.lastFmDot` when set up and the
  last sync worked, `status.lastFmOff` otherwise (the desktop's window has no dot; those are the
  desktop's colours, kept identical); the form stays open with the problem over the fields when the
  first sync fails, the token kept saved (as the desktop's window, which saves first).
- **Listening History on the record** (spec 4.7): the period switch first (the totals follow it, as
  on the desktop), TOTALS (Plays, Minutes; Artists, Albums, Songs), the top lists with "312 plays ·
  1,040 min", RECENTLY PLAYED with "· Phone" on the phone's own, and a HISTORY SYNC panel with the
  sync line (a tap opens Settings when not set up). Opens on YTD, as the desktop's. No loading line:
  added up off the main thread, then a sync and again. **My call:** the sync line sits in its own
  panel (the desktop's is beside Close), so it reads as the other panels do and gets a row's touch
  target; no "Now playing" row in RECENTLY PLAYED any more (the desktop's list is plays only: a song
  shows once it has played a minute).
- **Last.fm removed**: `core/.../scrobbling/` (`ListeningMatch` moved to `core/.../history/` with its
  tests; `HttpAnswer` to `core/.../net/`), the app's `lastfm/`, its tests and ThemeLab cases. Its
  stored values on the phones (SharedPreferences `lastfm`, `no_backup/scrobbles.json`) are **left as
  they are, unread**, until the user says whether to delete them. `tools/build.sh`'s key check is
  still there (the plan's question 4, not yet asked).
- **A sync fix of the phone's own** over the desktop's port: the local file's sha is taken from the
  same bytes that are uploaded, so a listen saved during a sync goes up with the next one instead of
  being marked as synced (the desktop takes it again after the upload). The log reads its files in
  the background at start (`ListenLog.open` / `readSaved`), and saves wait for that read, so a
  listen recorded in the first moment never overwrites a month file unread.

2026-12-01, for 0.24.1: **Now Playing's track count takes the quality line's grey** (the user's call:
"the same size and font as the track quality information"). Size and font already matched
(`qualitySize`, Selawik 400, since 0.19.1); the count was `text.muted`, which read as smaller, and is
`text.secondary` now, as the quality is. Spec §5 item 4 updated.

2026-11-23, no build (a one-off on this PC, nothing in the app or the repo): **the user's Peace
presets converted for Wavelet's import** (the user asked whether they would be in the APK: no, they
are files the user imports in Wavelet, which keeps them privately; AudioFool can't hand them over).
Wavelet's import page (pittvandewitt.github.io/Wavelet/Import) takes one line, `GraphicEQ: f g; …`,
at exactly its 127 frequencies (20 to 19871 Hz; "Adding, changing or removing frequencies will lead to
an incompatible file"), names the preset after the file, and normalizes the level, so a preamp doesn't
carry over. A throwaway console app referencing the desktop's Release `AudioFool.Core.dll` read every
`.peace` in Equalizer APO's config folder with `EqPresetLibrary` and wrote what the desktop's EQ menu
offers (supported, not flat) as `EqDesign.For(preset, 48000).GainDbAt(f)`, preamp included, one
decimal. Out: `dist/wavelet-presets/` (git-ignored): the user's four (HD650 Chat GPT, IER-M9 ChatGPT,
Marcus Bass Boost, Tin P1's) and Peace's 11 stock ones in `Peace stock/`; Last Configuration left out
(byte-identical to Marcus Bass Boost). Skipped as the desktop skips them: shelf filters (Bass Boost 2,
Bass and High Boost 2, High Boost 2), Graphic EQ, routing, surround; nine flat ones. Checked: all 16
files match the example's format and frequencies exactly; the 127 points stay within 0.32 dB of the
desktop's curve for the user's four (worst at about 19.3 kHz; 0.9 dB for stock High Boost, 3.8 dB for
Telephone at 19.5 kHz where it is already about −50 dB). Not tried in Wavelet yet.

2026-11-23, 0.24.0 (versionCode 73; released the same day as pre-release
[`v0.24.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.24.0), APK attached,
`tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256 `3b755a02…1466e93a`
matching `dist/` and GitHub's own digest; on the emulator it updated over 0.23.4 keeping the
library, Version read 0.24.0, one announce per play (session 593) with the track in it, no second
announce after a pause, one close at each queue end, the notification as before; the user took 0.24.0
as proposed): **EQ apps such as Wavelet reach AudioFool's
shared output** (the user's call: asked whether the desktop's Equalizer APO / Peace link could be
done with Wavelet, offered (1) announcing the session to Wavelet or (2) porting the desktop's own EQ,
and chose 1; spec 6.1, *Equalizer apps*). Why not the desktop's way: the desktop reads Peace's preset
files and runs them itself, but Android keeps Wavelet's presets private and Wavelet's docs list no
export, intents or API, so AudioFool can't read them. What was built: `EffectsSession` asks Android
for one audio session at start; every shared `AudioTrack` is built in it, and when playing starts
the app sends `ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION` (the session, the package, content type
music), as Spotify and Poweramp do, so Wavelet attaches without its legacy mode or its DUMP-permission
session detection. My calls, open to change: it stays announced through a pause (no drop and
re-attach at every Play) and is closed when the queue ends or `PlaybackService` is destroyed; **only
the shared path** plays in the session, so the Bit-Perfect ways (driver, USB mixer, rate-matched
mixer, the M21's source rate) never get an EQ, and with BP on an EQ is heard only where the output is
shared anyway. Tests: `EffectsSessionTest` (4: the extras, once per play, close then a new open, no
announce without a session); all 634 core and 164 app tests, 420 screenshots unchanged, `tools/build.sh`
passing (signer, no Last.fm key). On the emulator (subagent; logs in that session's scratchpad
`eqcheck/`): one announce for a play with two pauses (session 537; the broadcast carried 537, the
package and 0); the shared track stayed in 537 across 44.1 kHz 16-bit → 96 kHz float and a FLAC → Vorbis
reopen inside a queue; Pretend USB + BP opened "(BitPerfect)" in session 561 and Pretend Headphones +
BP "(SourceRate)" in 569, back in 537 once shared again; one close at the queue's end and a new
announce at the next Play; Gapless Live 2 joins, 0 underruns, heard 11.945 and 11.992 s apart. The
emulator's MusicFX received the announcement but attaches nothing while its per-app switch is off
(and it can't be turned on from the shell), so an effect actually staying attached across a reopen is
for the S24 with Wavelet. Not done: a built-in EQ (option 2, still open if the user wants EQ with
Bit-Perfect on); converting the user's Peace presets into Wavelet's GraphicEQ import format was done
the same day as a one-off (the entry above).

2026-11-23, 0.23.4 (versionCode 72; released the same day as pre-release
[`v0.23.4`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.4), APK attached, `tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256
`0c7637bd…7bfabd8a` matching `dist/` and GitHub's own digest; on the emulator it updated over 0.23.3
keeping the library, Version read 0.23.4, no Analyze button, a tap on the quality line opened Analyze
on the song and back returned, the track count did nothing, playback and the notification as before): **a tap on Now Playing's quality line opens Analyze; the Analyze button
is gone** (the user's call: "instead of the Analyze button, let's make it so tapping on the Track
Quality Info analyzes the track audio"; spec 5, items 2 and 4, and 5.1). Only the quality text
("FLAC · 1,901 kbps · …") is the target, not the track count beside it (offered both; the user
took the quality alone). It shows the press as the artist and album do (`state.hoverOverlay`,
`radius.row`) and otherwise looks as before: no underline or icon, so nothing on the screen says
it can be tapped, as with the names. A screen reader hears it as the text with the action
"Analyze" (`tappable`'s new `label`). The line stays outside the swipe-to-skip area, as before.
Genius and Lyrics keep their size and place, Lyrics level with the cover's right, and the artist
and album get the 40 dp Analyze had (about 260 dp on the S24, 251 on the M21). `AppIcons.ANALYZE`
(the magnifier) is deleted with the button. Tests: `NowPlayingTouchTest`'s button checks are for
two buttons, a new one taps the count (nothing) and the quality (Analyze); `SwipeToSkipTest`
measures Genius instead. The user's calls: 0.23.4 as a fix-level number (0.24.0 offered as the
recommendation, for a change in behaviour, and turned down); the whole line as the target was offered
and not taken.

2026-11-22, 0.23.3 (versionCode 71; released the same day as pre-release
[`v0.23.3`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.3), with the four decisions below, APK attached,
`tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256 `083fd8ea…032e09a1`
matching `dist/` and GitHub's own digest; on the emulator it updated over the test build keeping the
library, Version read 0.23.3, and each of the five showed as below, playback and the notification as
before): **Search says "No matches"; its Search key and ×
behave** (the UI/UX review's finding 6; offered the desktop's wording or the review's "Nothing matches
"xyz"", the user chose the desktop's). (1) A query with terms that finds nothing shows the desktop's
`EmptyStateText` words for a narrowed list with no artists, **"No matches" / "Nothing in the library
matches."**, in `PanelNote` (Artists' note drawing, shared now; Artists' pictures unchanged). Each
search result keeps the query it is for (`Searched`), so the note waits for the search of what's
typed and doesn't flash while typing; and it waits for the library (`Browse.loaded`, finding 8). An
empty field stays blank. (2) The keyboard's Search key (`ImeAction.Search`, which did nothing) hides
the keyboard and clears focus; the results stay. (3) The × clears the query, requests focus and shows
the keyboard. The review saw it put the keyboard away; on the emulator's Gboard it didn't, so the
change shows there after the Search key: × now brings the keyboard and the cursor back (it left them
away). Whether Samsung's keyboard on the S24 did put it away is on its test list. The × is named "Clear" for a screen reader, which the test
needed and finding 5 lists. Spec 4.4. Tests: `SearchNoMatchesTest` (4); the four `edge-search-empty`
pictures re-recorded (the note); no other picture changed.

2026-11-22, 0.23.3: **a chip button with nothing to do is faded; the
focused Last.fm field clears the keyboard** (the UI/UX review's finding 7; the plan, both parts, the
user: "Yes, build it"). (1) `ChipButton` with no `onClick` draws itself at `disabledOpacity`. Of its
14 uses only two ever have nothing to do: Last.fm's Connect (until every field shown is filled in, and
while "Signing in…"), which looked pressable until now, and Edit Tags' Save, which faded itself by hand
(that fade moved into `ChipButton`; its pictures came out pixel-identical). (2) Last.fm's `FormField`:
while focused, a `BringIntoViewRequester` asks for the whole box plus `lastFm.formGap` (8 dp) under
it, again at each step of the keyboard sliding up (`WindowInsets.ime`'s bottom is a key of the
effect). Compose's own request shows only the line being typed: on the emulator the drawn box's foot
touched the keyboard (its touch bounds, 4 dp larger, went under it: the review's "4 dp hidden"). After,
measured on the emulator for all four fields (API key, secret, username, password): the drawn box
8.0 dp (21 px) clear of the keyboard; Connect faded until all four were filled, then full. Edit Tags' fields are unchanged. A screen reader still
isn't told the faded button is disabled: that is finding 5's pass. Spec 4.5 (Last.fm). Tests:
`LastFmConnectButtonTest` (2: Connect only once both fields are filled; not while signing in; the
form ends below the M21's screen, so the test scrolls to it). 10 Last.fm form pictures re-recorded
(Connect faded; `m21-*-settings-lastfm-connect` unchanged, Connect being below its screen); no other
picture changed.

2026-11-22, 0.23.3: **"Loading the library…" before the library is
read** (the UI/UX review's finding 8; offered an empty panel or a note, the user: "Show "Loading…""). At
a cold start Artists is drawn before `LibraryRepository.start` has read the cache, and `AppRoot` drew
the missing library as `MusicLibrary.Empty`, so the panel said "No music yet" / "Add a folder in
Settings…" for as long as the cache took (78 ms on the emulator; on the M21 with 27,000 songs perhaps
longer); the same after all-files access is given, until the first scan starts. Now `Browse.loaded`
(`state.library != null`, also a key of `AppRoot`'s `remember`, since an empty library read can be the
same object as the placeholder) makes `EmptyNote` say **"Loading the library…"** (`LIBRARY_LOADING`),
one line where the other notes' titles sit, no second line; once read, the notes are as before
("Scanning the library", "Every folder is unticked", "No music yet"). The desktop has no such state
(its `EmptyStateText` has none); the wording follows the app's "Loading…" (Listening History). The
Playlists tab was already empty until its rows are read: unchanged. Spec 4.1, *Nothing to list* (the
notes weren't in the spec before). Tests: `ArtistsLoadingTest` (2); ThemeLab's new `artists-loading`
(4 pictures); no other picture changed. **On the emulator neither note can be seen**: six recorded cold
starts (three before, three after) showed the artists already listed when the app first shows through
the system splash's exit animation, which covers the ~80 ms. Only the phones, with the full library,
can show whether it was ever visible (on both test lists).

2026-11-22, 0.23.3: **Settings' Bit-Perfect chip says "On" or "Off"**
(the UI/UX review's finding 1; offered "On"/"Off" or "Bit-Perfect: On", the user: "Yes, On/Off").
The chip said "Bit-Perfect" whatever the setting, as in the mockups, so only the dot's colour told on
from off (in Light the yellow "off" dot is 1.28:1 on the chip; in Dark green against red). Now the
dot is followed by "On" or "Off" in the same style (`settings.chipTextSize`, `text.status`), in a box
as wide as the wider of the two, measured at the phone's font size (`chipTextWidth` in
`SettingsScreen.kt`), so the chip doesn't change size and the dot stays put at a tap. No new
tokens or colours. Greyed out it still says how it is set, as the cover menu's check does. For a
screen reader the row is one switch: `SettingRow(switchedOn = …)` gives it `Role.Switch`, its
toggleable state, "On"/"Off" (the cover menu's words) and `disabled()` while it can't be tapped,
merging the label and the readout; the chip is cleared from the tree so it isn't read twice. Tapping
the chip or the row switches it, as before. **Differs from the mockups** (the chip's word, and the
chip is narrower, leaving the readout a little more room). Spec 4.5. Tests: `SettingsBitPerfectTest`
(2: the switch and its state before and after a tap, and greyed). The 48 Settings pictures
re-recorded (every one shows the chip, the three update pop-ups too, drawn over Settings); no other
picture changed.

2026-11-22, 0.23.3: **network errors in plain words** (the UI/UX
review's finding 2, `design/ux-review-2026-11-22.md`; the user: "Yes, start #2"). The screens
showed Java's own text after "Couldn't reach Genius:" (on the emulator: "…CertPathValidatorException:
Trust anchor for certification path not found."). One helper, core `net/NetworkError.sentence`,
now words every request that got no answer, for Genius, LRCLIB, Last.fm, GitHub's release list and
the update's download: a timeout anywhere in the causes is "<Service> didn't answer in time." (as
before), a name that didn't resolve "No internet connection.", an `SSLException` "Couldn't make a
secure connection to <Service>.", anything else "Couldn't reach <Service>." (the download:
"Couldn't download the update."). Java's text, causes and all, goes to logcat under `AudioFoolNet`
(`AudioFoolApp.onCreate` points `NetworkError.log` at it); Android drops a stack trace that holds an
`UnknownHostException`, so the line is written out, not passed as a throwable. **Differs from the
desktop on purpose:** its `GeniusClient.cs` and `LastFmApi.cs` append .NET's message, which reads as
a sentence; Java's doesn't. Answers that did come (HTTP errors, pages it can't read, Last.fm's own
error messages) are worded as before. Spec §2, *Shared parts*. Tests: `NetworkErrorTest` (6), the
Genius, Lyrics and update tests moved to the new wording. ThemeLab's failure fixtures now say "No
internet connection." (Lyrics, Listening History, the update note) and "Couldn't make a secure
connection to Genius."; the 12 `*-genius-failed`, `*-lyrics-failed` and
`*-listening-history-failed` pictures re-recorded, no other picture changed.

2026-11-20, 0.23.2 (versionCode 70; released the same day as pre-release
[`v0.23.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.2), APK attached,
`tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256 `023109ae…947fcf67`
matching `dist/` and GitHub's own digest; on the emulator it updated over 0.23.1 keeping the
library, the title smaller and on one line, playback and the notification as before):
**Now Playing's title 18 instead of 22** (the user: "I think we can lower the text size of the Song
Title? It's a little too big right now and long song names are getting cut off often"; offered 19,
the user chose 18). `nowPlaying.titleSize` only: still 600, `text.heading`, one line ending in "…",
the full width; about a fifth more characters fit. The cover's reserve (`artHeightReserve`) is
unchanged, so the cover keeps its size; the artist, album, buttons, quality line, waveform and times
move up by the few dp freed, and the controls stay where they were (the space above them grows).
The 56 Now Playing and cover-menu screenshots re-recorded; no other screen changed.

2026-11-20, 0.23.1 (versionCode 69; released the same day as pre-release
[`v0.23.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.1), APK attached,
`tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256 `b3d90f4f…2459b4e0`
matching `dist/` and GitHub's own digest; on the emulator it updated over 0.23.0, the buttons opened
their screens, a drag started on the artist moved and faded only the cover, and quick swipes from
the cover and from the artist skipped):
**Analyze, Genius and Lyrics beside the artist and album, and only the cover moves on a swipe**
(the user: "To save vertical screen space, I was more envisioning that these buttons sit in the
same row vertically as the Artist and Album names. And the Track title could still span the full
width"; then "only the album art transitions visually during a swipe … cleaner"). Spec §5 (items
1 to 9 as before 0.23.0; the swipe, 1, 2, 3). The plan was shown first, with the trade-off. My calls:

- **The buttons at the right of the two name lines**, centred up and down against them,
  `namesToTools` (12 dp) clear of the names; same size, gap and icons as 0.23.0. The title keeps
  the full width. The names lose about 124 dp: about 220 dp for them on the S24, 211 on the M21,
  ending in "…" (they were one line with "…" already). The row above the quality line is gone, and
  with it 0.23.0's cover rule: the M21's cover is 301 dp again (259 at font size 1.3), and the S24's
  quality line and seekbar are back where they were before 0.23.0 (checked to the pixel against
  5f54041).
- **Only the cover moves and fades** under a swipe. The swipe still starts anywhere on the cover
  or the title block; the title, names and buttons stay put and change when the song does. So the
  buttons, which act on whatever plays, don't look like part of the song leaving.
- Tests: `NowPlayingTouchTest` (the buttons beside the names, centred, clear of them, under the
  title; a long album name stopping short of them; the M21's cover 301 dp and readout whole),
  `SwipeToSkipTest` (now follows the cover; only the cover moves under a drag; a swipe started on
  the cover skips). App 149 tests, 0 failures; 56 Now Playing and cover-menu pictures re-recorded
  and looked at in both themes at both sizes.

2026-11-20, 0.23.0 (versionCode 68; released the same day as pre-release
[`v0.23.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.23.0), APK attached,
`tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256 `30acabfb…9234ce16`
matching `dist/` and GitHub's own digest; on the emulator it updated over 0.22.1 with the library
kept, the three buttons opened their screens and the cover menu had none of them): **Analyze, Genius and Lyrics are
buttons above the quality line**, out of the cover menu (the user: "take the Analyze, Genius, and Lyrics
options out of the Album Art menu. And add them as buttons above the Track Quality row. These buttons
should be right aligned … Analyze first. Genius Second. Lyrics third … the same size as each other. They
shouldn't be large buttons", with three pictures for the icons). Spec §5 (items 1, 3, 4; the list is
renumbered: quality 5 … readout 10), §5.1, §5.2, §5.5, §6.4. The plan was shown first. My calls:

- **Three 32 dp round buttons** (`nowPlaying.toolButton`), the heart's and Shuffle's face, `toolGap` 8 dp
  apart, Lyrics' right edge level with the seekbar's (`paddingX`). Icons `control.iconNeutral` (the
  colour of Previous and Next: these are actions, not on/off), 18 dp (`toolIconOfButton` 0.56: at 0.5
  the brain read as a blob on the M21). Drawn from the user's pictures in the app's stroked style
  (`AppIcons.ANALYZE`, `GENIUS`, `LYRICS`); the notes' heads are
  filled only, so they don't run into the page. With no song they can't be pressed.
- **The M21 has no room to spare**: with the row added as is, the output readout went off the bottom
  (the first screenshot check). The cover now gives the row its height where the height limits it:
  301 → 269 dp on the M21 (259 → 227 at font size 1.3); everything from the quality line down is where
  it was. The S24's cover, controls and readout haven't moved (its spare height is worked out so it is
  what it was); its quality line and seekbar sit 16 dp lower, the row taking half its height from the
  gap above the quality line and half from the gap above the controls.
- `NowPlayingTouchTest`: the buttons open their screens; their size, order, gaps and right edge on both
  phones; and the M21's readout drawn whole (a column out of room squeezes its last child to 0 dp, so
  the old "is it above the bar" check passed while the readout was gone: checked by undoing the fix).
- Verified: app 146 tests and `:core:test` 628, 0 failures; 56 Now Playing and cover-menu pictures
  re-recorded and looked at in both themes at both sizes.
- **The brain, redrawn the same day** (the user's call, "Redraw the brain"): the first one's folds
  came off the middle line at different heights and read as a "$" in a scalloped circle. Now two
  mirrored halves of four lobes, each with a fold curling in from its side and one hanging from its
  top, none touching the middle line; picked from three drawings compared at the phones' own pixel sizes.

2026-11-18, 0.22.1 (versionCode 67; released the same day as pre-release
[`v0.22.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.22.1), APK attached,
`tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256 `0b56f47a…dbdec9bc`
matching `dist/` and GitHub's own digest; on the emulator it updated over 0.22.0 with the library
kept and Now Playing read "Speaker · 48 kHz" for a 44.1 kHz song): **no "Resampled" on the output row** (the user: "In
the Now Playing screen, could we removed the text "Resampled" from the output row? It's not
necessary."). Spec §5 (item 9), §6.2, §6.3. The plan was shown first; the same line is Settings'
Output row, and the user said "Yes, both". `OutputReadout.describe` (the phone's, by
`OutputPath`) drops " · Resampled" from the shared output and from the M21's source-rate way when
the rates differ: "Speaker · 48 kHz", "4.4mm · 48 kHz". Exclusive and Rate Matched are unchanged,
so a line without either still tells a resampled path. The desktop's `describe` by mode keeps its
"(resampled)". `BitPerfectTest`'s three readouts changed with it. **Checked:** `:core:test`;
`:app:testDebugUnitTest` and `:app:verifyRoborazziDebug` after re-recording. 56 ThemeLab pictures
changed (every Now Playing variant, the cover menu's pictures (the line shows behind it), Settings' greyed Bit-Perfect row; both themes,
both sizes), each only in the readout line by a pixel comparison with the old ones.

2026-11-16, 0.22.0 (versionCode 66; released the same day as pre-release
[`v0.22.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.22.0), APK attached,
`tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256 `f90535ba…29b47499`
matching `dist/` and GitHub's own digest; on the emulator it updated over 0.21.0 with the library
kept, Liked became "Liked Songs" with its song, the long-press opened it, and Version read 0.22.0):
**a long-press on the heart opens Liked Songs, and Liked
is renamed "Liked Songs"** (the user: "Now playing screen, could we make it so long pressing the
Heart icon takes you to the "Liked" playlist? Can we rename the "Liked" default playlist to "Liked
Songs""). Spec §4.8, §5. The plan was shown first and the user said "Yes, do both", including
changing the saved file. My calls: the long-press goes through `combinedClickable` (the system's
long-press buzz; screen-reader label "Open Liked Songs"), only on the heart (`RoundButton` gained
an optional `onLongClick`; the other buttons keep plain `clickable`); it opens `Route.Playlist`
with Liked's id (`Playlists.likedId`), so back returns to Now Playing, as the artist and album
lines do; a long-press doesn't like or unlike. The rename: `PlaylistStore.LIKED_NAME` is "Liked
Songs"; a file whose Liked (found by `IsLiked`) has another name is renamed when it is read and
saved at once, its id, songs and date unchanged. So the phone's file now differs from the
desktop's in that one name; nothing copies files between them. "No liked songs yet" stays. Tests:
`PlaylistTest` (the desktop's "Liked" renamed and kept), `PlaylistsTest` (`likedId` is the first
row), `NowPlayingTouchTest` (a long-press opens it, no like); the playlist pictures re-recorded
for the new name.

2026-11-12, 0.21.0 (versionCode 65; released the same day as pre-release
[`v0.21.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.21.0), APK attached,
`tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256 `e9283a10…0f189a3a58ba`
matching `dist/` and GitHub's own digest; on the emulator it updated over the test build with the
library and Liked kept, Version read 0.21.0, and Liked played):
**Playlists, Liked and Recently Added, and the heart in Repeat's place** (the user: "The desktop
version of AudioFool has Playlists. On the Artists screen, could we add a button to the right of
"Artists" called "Playlists" … I'd like to mimic/copy the playlist logic for 2 default playlists
that the desktop app has. "Liked" and "Recently added." Now playing screen, I never use the Repeat
Song button/function. Can we remove this and put a heart icon … We can flesh out further playlist
creation later"). Spec §4.1 (the tabs), new §4.8, §5 (the heart; no Repeat), §2. Asked first, all
four answered with the recommended choice: the Playlists button switches the panel in place, like
tabs (not a screen of its own); the heart is filled in the desktop's `accent.like` (not the
cover's colour); Recently Added opens as one song list, newest album first (not an albums list);
yes to a new stored file (`no_backup/playlists.json`, the desktop's format) and to Repeat being
always off, a saved one dropped. **Ported** from `AudioFool.Core/Playlists` with their tests
(`core/.../playlists/`: `Playlist`, `PlaylistResolver`, `PlaylistStore`, `PlaylistText`,
`RecentlyAdded`; `PlaylistTest`, `RecentlyAddedTest`, 32 tests). Left out of the port: playlist
pictures (no screen for them yet; a picture name the desktop wrote is kept) and the desktop's
"Locked" load (no such thing on the phone). The phone's own: `PlaylistText.empty`'s detail for
Liked ("Tap the heart on Now Playing to add a song."; the desktop's says to click the heart beside a song) and
for a plain playlist. **My calls, open to change:** the tabs' look (the one showing in
`text.primary`, the other in the label's `text.muted`, `panel.tabGap` 20 dp apart, the new
mobile token); a playlist's screen is Album's with Search's two-line song rows (a playlist mixes
artists) and the # column holding the place in the playlist; a tap on a song plays the playlist
from it and opens Now Playing; the top bar reads "Playlists"; the heart outlined in
`control.iconOff` while not liked, as Repeat was off; the heart works on the song as the screens
show it (Edit Tags' saved tags), so its entry carries the current artist and album. App side:
`playlists/Playlists.kt` (one background thread for the store; `likedKeys` and `version` as
Compose state; `rows`, `shown`, `toggleLike`, `libraryChanged` re-pointing songs in each new
library), `Route.Playlist(id)` with Recently Added's id `recently-added`, `PlaylistScreen` and
`PanelTabsHeader` in `LibraryScreens.kt`, `AppActions.playIn`, `NowPlayingActions.toggleLike`
and `isLiked` (Repeat's `cycleRepeat`, `Player.cycleRepeat`, `RepeatOneBadge` and the REPEAT icon
are gone; `Player.restore` sets Repeat off). **Recently Added on the phone** uses
`Track.addedUtc`, which Android's file system gives as the file's last-modified time when first
scanned (no creation time): music copied with its old dates kept may not show. On the S24's
list to check. **Checked**: 768 unit and Robolectric tests (new: `PlaylistTest`,
`RecentlyAddedTest`, `PlaylistsTest`, `PlaylistsTabTest`, the heart in `NowPlayingTouchTest`);
ThemeLab re-recorded (new `artists-playlists`, `playlist-liked`, `playlist-recently-added`,
`playlist-liked-empty`; the Artists pictures differ only in the header's PLAYLISTS label, ARTISTS
unmoved; Now Playing's only in the left button). On the emulator, a release build over 0.20.0
(data kept): the tabs and back; the heart filling and emptying; Liked in the order liked, a song
playing Liked from it ("1 / 2", Next to the other); unliking; after a force-stop the heart and
Liked as left; Recently Added "899 tracks" (the sample music is from 2026-10-24), and a file
copied in and rescanned showed at once; no crash. The empty Liked note was shortened to "Tap the
heart on Now Playing to add a song." so it fits two lines.

2026-11-12, 0.20.0 (versionCode 64, as 63 went to the emulator's test builds 0.19.9; released the
same day as pre-release
[`v0.20.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.20.0), APK
attached, `tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256
`e029e18a…686212d8a` matching `dist/` and GitHub's own digest; checked on the emulator first:
updated over 0.19.9 with the library kept, no look on opening, Version in both menus reaching the
real GitHub for the first time ("No new version available", up about 2 s, as v0.19.1 was the
newest), a gapless join with 0 underruns): **a tap on Version checks for
updates; the app no longer looks by itself** (the user, after 0.19.1's pop-up showed on neither
phone: "I think instead of a notification. We should update tapping on the Version row in the app
menu should check if there are new updates. (This would make it so it doesn't open github
anymore) If there is a new update: show the new version number, an update button, and a cancel
button. If there isn't a new version: a quick pop up says no new version available pops up and
disappears after 2 seconds."). Spec §9 rewritten, and §4.1's Version row. Why the pop-up didn't
show (not confirmed: no phone on USB): most likely the six-hour wait, as a phone that opened
0.19.0 this morning read GitHub then and 0.19.1 came out about an hour later; or the phones
weren't on 0.19.0 yet; a failed look said nothing. `Updates.checkNow` reads GitHub on the tap;
`Updates.Note` (Checking, UpToDate, CheckFailed) is drawn by `UpdateNote`, centred over the
screens in `AppRoot`'s own window: the pop-up's panel with one line. (First built in a
non-focusable popup window: the emulator showed it swallowed a tap on its box and slid 16 to
32 px sideways when its text changed width; in the app's window it does neither, and
`VersionRowTest` checks a tap goes through.) New tokens `update.noteMs` (2000), `notePaddingX`,
`notePaddingY`. Agreed in the plan ("Yes, build it"): the look on opening goes, with the six-hour
rule and "Cancel means never again" (Cancel only closes; the next tap offers the same build);
"Checking for updates…" while it reads; "Couldn't check for updates" for 2 s when GitHub can't be
read; the note in the app's own look, not Android's toast; 0.20.0. **My calls:** a failure's
reason goes to logcat (`AudioFoolUpdate`), not the note (two seconds is too short to read it);
the note doesn't dim the screen or take its taps or back; "Checking…" has no time limit of its
own (it goes when the answer comes, at worst GitHub's 20 s timeouts); the cover menu's Version
row does the same, as it shares the row. `AppSettings.updateCheckedAt` / `updateSkipped` are gone
from the code, their values left on the phone unread; `OpenInBrowser.kt`, its two tests and the
manifest's `<queries>` for browsers went with the browser path (in git history if a link is wanted
again). Tests: `UpdateCheckTest` (the offer, offered again after Cancel, nothing newer, GitHub out
of reach, an old note not taking a newer one away), `VersionRowTest` (a tap checks and the menu
closes; a tap on the note reaches the screen under it), core `UpdatesTest` without the six-hour
and turned-down rules; 12 new pictures (`update-checking`, `update-none`, `update-check-failed`),
no other picture changed. Checked on the emulator with a test build (0.19.9, versionCode 63)
against a test server: no look at GitHub on opening (0 requests in 10 s); one request per tap;
the offer, offered again after Cancel; "No new version available" and "Couldn't check for
updates" (logcat: HTTP 404) each up 2.0 s, centred to the pixel and not sliding when the text
changes; a tap on the note opened the artist under it; the cover menu's Version the same; back
still leaves the screen while "Checking…" is up.

2026-11-12, 0.19.1 (versionCode 62; released the same day as pre-release
[`v0.19.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.19.1), APK
attached, `tools/build.sh` passing it (no Last.fm key), the downloaded APK's SHA-256
`8a5847c2…0be9652e` matching `dist/` and GitHub's own digest; checked on the emulator first:
updated over 0.19.0 with the library kept, the count as tall as the quality's digits on one
baseline, a gapless join with 0 underruns; the pop-up didn't show there, GitHub out of reach;
the notes ask the S24 to try the pop-up's Update and the M21 its Cancel): **Now Playing's track count
takes the quality's size** (the user: "On the Now Playing screen, can we make the \"3/12\" text
the same size and font as the Track Quality information that is in the same row?"). The font was
already the same (Selawik Regular, tabular digits); only the size differed, 15 against 13. The
count now uses `nowPlaying.qualitySize`, and `nowPlaying.trackCountSize` is gone from
`mobile-tokens.json`, so the two can't drift apart. Spec §5, item 4. Asked first whether to match
the colour too: "Size only", so the count keeps `text.muted`, a shade lighter than the quality's
`text.secondary`. 56 Now Playing pictures changed (art-menu's included), nothing else. The
row is a touch shorter now that the 15 sp count no longer sets its height, so the quality line,
waveform and times sit 1 dp higher on the S24 and 0.5 dp on the M21; left as it is.

2026-11-12, 0.19.0 (**versionCode 61**, since 58 to 60 went to the emulator's test builds;
released the same day as pre-release
[`v0.19.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.19.0), APK
attached, checked right before the upload for the Last.fm key and the test server's address
(neither), the downloaded APK's SHA-256 `4477831a…bc041e6e` matching `dist/` and GitHub's own
digest; checked on the emulator first: updated over the test 0.18.9 with the library kept,
Version 0.19.0, playback and a gapless join, Settings, no pop-up or error with GitHub out of
reach): **the update pop-up** (the user: "I wonder if we can add a
pop up that will state if a new version is available, stating what the version is. The pop-up
would have 2 options, "Update" which would download the new version and update AudioFool with
it, and "Cancel" which would close the window."). Spec §9, new. Asked first: the repo had to be
public so the app could read the releases without a token (done the same day, 0.18.1's
decision); then "Yes, build it" to the plan: a look when the app opens, at most every few hours;
Cancel means that version isn't offered again; Update downloads in the app and hands the APK to
Android's installer, which asks the user to confirm.
- **My calls** (open to change): six hours between looks, and a look that fails says nothing
  and is tried at the next opening; the box drawn as Edit Tags' "Unsaved Changes" (title
  "Update Available"; new `update.*` tokens with the same sizes); the download's line in whole
  MB ("12 of 27 MB") with Cancel alone; Cancel after Update (downloading, installing, or after
  a failure) only stops, it doesn't skip the version; system back is Cancel; the APK checked
  against GitHub's size and SHA-256 before Android sees it; Android's "Install unknown apps"
  asked for as a step of the pop-up (Open Settings), going on by itself on coming back with it
  allowed; Android's own confirmation always asked for (no silent update).
- **How**: core `updates/` (`AppVersion`, `GitHubReleases`, `UpdateRules`, `ApkDownload`);
  app `updates/` (`Updates`, `UpdateInstaller` with a PackageInstaller session and
  `UpdateInstallReceiver`), `ui/UpdatePrompt.kt`; `REQUEST_INSTALL_PACKAGES`; two settings
  (`updateCheckedAt`, `updateSkipped`). `BuildConfig.UPDATES_URL` is empty in a shipped build
  (GitHub); a throwaway emulator build sets `-Paudiofool.updates.url`, which also allows plain
  http, and `tools/build.sh` fails any build that has it set.
- **Checked**: 597 Core tests (14 new) and 129 app tests (3 new); 12 new pictures (`update-offer`,
  `-downloading`, `-permission`, both phones, both themes; reviewed, all pass), every other
  picture unchanged. On the emulator, end to end against a test server on this PC: test 0.18.8
  offered 0.18.9 within 3 s of opening, downloaded it ("4 of 27 MB", "22 of 27 MB"), asked for
  Android's OK, Open Settings showed "Install unknown apps" with "Allow from this source" (the
  process survived the switch), and coming back went straight to Android's "Update this app?";
  Update installed it in about 2 s, with the first install date and the library kept, Version
  0.18.9. Android 17 reopened the app by itself afterwards, so the Installing line no longer says
  to open it again. **Trap found**: Android 17 blocks an app from `10.0.2.2` (local network)
  without `ACCESS_LOCAL_NETWORK`, so the first try timed out quietly; loopback over `adb reverse`
  works (`docs/build-and-emulator.md`). GitHub itself is not local network.
- **Not checked**: the real GitHub from the app (the emulator can't reach it through Zscaler),
  and the phones (the M21 on Android 13 especially). On both test lists.

2026-11-12, 0.18.1 (versionCode 57; released the same day as pre-release
[`v0.18.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.18.1), APK
attached, checked again for the key right before the upload (none), the downloaded APK's
SHA-256 `a9f84b48…47410f23` matching `dist/`; checked on the emulator first: updated over
versionCode 56 with the library kept, the Version row reading 0.18.1, playback and gapless
joins, the four-field form): **no Last.fm key in the APK, so the repo can be public again** (the user: "Let's work on making the app public again.
Then we can work on this feature", the feature being an update pop-up, which needs no GitHub
token once the releases are public). Asked as a choice: "Type key on phone" (over keeping the
key built in and accepting that anyone could read it out of a public APK). Spec §7.
- **Found before deciding**: no key, secret, signing password or keystore anywhere in git
  history or the tracked files, and no APK ever committed. Exactly 14 releases carry the key,
  v0.9.0 to v0.18.0 (every release APK matched by SHA-256 to its copy in `dist/` and searched);
  the 38 older ones don't. 0.8.1 carries it too but never went on GitHub (USB). All 218 commits
  show the user's work email domain, already public before 2026-11-05: left as it is, the
  user's to raise.
- **The form** (my calls, open to change): while the phone has no key saved, or after Last.fm
  turns it down (codes 10, 13 or 26: invalid key, invalid signature, suspended), Connect's form
  adds 0.8.x's line "The API key and shared secret from your Last.fm API account (the
  desktop's work here too)." and two fields, **API key** and **Shared secret**, above
  Username, in plain text like the desktop's Last.fm window. Connect waits for all four. Saved
  with the session once Last.fm accepts it; Disconnect keeps them. A phone with a key saved
  (every phone that signed in with 0.9.0 to 0.18.0) sees the form exactly as before: the
  saved key and session are read the way they always were. New ThemeLab picture
  `settings-lastfm-connect-key` (both phones, both themes); every other picture unchanged.
- **The build**: `app/build.gradle.kts` no longer reads `audiofool.lastfm.*` (no
  `BuildConfig.LASTFM_*`, and a release no longer stops without them). `tools/build.sh`'s
  **last.fm** line now fails when any file inside the APK holds the key or secret; it reads
  them from `gradle.properties`, which keeps them for that alone. Checked on 0.18.0's APK
  (found) before trusting it. The release skill drops its `PRIVATE` check for this one.
- **Checked**: 583 Core and 126 app tests, all 376 pictures; on the emulator, updated over
  0.18.0 with the library kept, the form's four fields in order, Connect waiting for all four,
  Cancel closing it, no crash. Made-up values got "Couldn't reach Last.fm" (Zscaler), so
  Last.fm's own answer to a wrong key is checked only by `LastFmSignInTest`.
- **Before the switch** (HANDOFF): this build released as 0.18.1 (done); the APK files of
  v0.9.0 to v0.18.0 removed from GitHub on the user's "Yes, remove them" (done, 14 files; notes
  and tags stay, copies in `dist/`; afterwards all 39 APKs left on GitHub were matched to
  `dist/` and searched: none has the key); then the user made the repo public the same day
  ("It's public now"; `gh repo view` said `PUBLIC`, and GitHub's releases list read without
  signing in).

2026-11-11, 0.18.0 (versionCode 56; released the same day as pre-release [`v0.18.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.18.0), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `730353b9…4ec41cf0` matching `dist/`; checked on the emulator first: updated over 0.17.2 with the library kept, the cover menu's two new rows, Lyrics lit from the `.lrc` and then from the tags across a gapless join, an Edit Tags title change saved, shown and put back; the three lyrics FLACs are in `/sdcard/Music/Lyrics Test/` there): **Lyrics in the cover menu** (the user: "in
the Now Playing menu, can we add a Lyrics button? This lyrics button would ideally open a new
screen and highlight the lyrics as they are being sang while the music is playing"). Spec §5.5
and §5 (*Cover menu*). No mockup, and nothing to port: the desktop has no lyrics. Asked first,
as three short choices, all answered with the recommended option: **where lyrics come from**,
"Files, then LRCLIB" (over "Only my files"); **the line being sung's colour**, "Cover's colour"
(the seekbar's and Play/Pause's, so the playback colour now also means the line being sung; over
the theme's heading colour); and the plan as described, "Yes, build it".
- **Where from**: the song's `.lrc` file (same name, beside it), then its tags (ID3v2 SYLT in
  milliseconds, LYRICS/USLT, "LYRICS:…", SYNCEDLYRICS, UNSYNCEDLYRICS), timed over plain;
  then LRCLIB (`/api/get` under the exact names and length, then `/api/search`, matched as
  Genius matches, length within 3 s, timed over plain). Read on opening the screen (a new JNI
  call, `TagLibNative.embeddedLyrics`), never during the scan: the library cache is unchanged.
  LRCLIB's answers are kept in memory for the run, as Genius's are; nothing is saved.
- **My calls, open to change** (each was named in the plan the user approved): the screen
  **follows the song playing** (Genius and Analyze stay on theirs); **a tap on a timed line
  seeks there**; **the screen stays on** while timed lyrics play; **plain lyrics in the files
  are shown as they are** and LRCLIB isn't asked for timed ones then (the option said LRCLIB
  only "if neither exists"; asking LRCLIB for timing over a file's plain lyrics is the one
  real alternative); the line being sung is 1.06 times larger, from its left edge, every line
  laid out narrow enough that none rewraps; the list keeps it 0.3 of the way down; a finger's
  scroll stops following for 3 s; the source is named under the lyrics.
- **Timing**: the line is read from `positionMs()`, the place the speakers are (the output's
  play head through the hearing timeline), every 50 ms while playing (not every frame: nothing
  else moves there, and the frame clock would keep the display at full rate). So it is in step
  with what is heard, unlike the desktop's decode position (its HISTORY: "build it with a
  feature that needs exact timing (synced lyrics …)"). Bluetooth headphones add their own
  delay, which only the S24 can show.
- **Checked**: LRCLIB's real answers from this PC (curl, a well-known public song; none of the
  user's library): `/api/get` gives the fields read, a song it lacks gives 404, `/api/search` a
  list of up to 20. The emulator can't reach it (Zscaler), so the live lookup is on both test
  lists. Tests: `LyricsTest` 22 (LRC, the .lrc file and its text, matching, the lookup with a
  made-up LRCLIB), `LyricsScreenTest` 5 (a tap seeks; plain lines don't; the line in view
  follows a seek; the source line under timed and plain lyrics, which the pictures of a whole
  song stop short of), `NowPlayingTouchTest` +1 (the row opens the screen). ThemeLab: `lyrics`,
  `lyrics-no-cover`, `lyrics-plain`, `lyrics-looking`, `lyrics-none`, `lyrics-failed`,
  `font130-lyrics`; the cover menu's pictures gain the row.
- **Emulator** (the release build over 0.17.2; three made-up FLACs: one with an `.lrc`, one
  with LRC in its LYRICS tag, one with none): the row and header; the lit line within 0.5–0.9 s
  of its time (screenshots about 0.55 s apart); it holds at 30% down the list; a tap on a line
  jumps the song there; a swipe leaves the list put and it comes back about 3 s after; the
  screen held on while playing and let go when paused; the next song's lyrics within 0.35 s,
  "Timed lyrics from the song's .lrc file" / "…tags"; the third: "Couldn't look up the
  lyrics." / "Couldn't reach LRCLIB: …Trust anchor for certification path not found." (Zscaler);
  back to Now Playing; Light readable; no crash. **Once** in four plays of the first song the
  screen stopped updating at 20 s (the screen-on hold let go too) until the next song started,
  with nothing pressed; three more whole plays and 3 minutes of watching didn't repeat it, and
  logcat showed no cause. On the S24's list to watch for.

2026-11-11, 0.18.0 (released with Lyrics, above): **Edit Tags in the cover menu** (the user:
"For the Now Playing Menu, can we add an "Edit Tags" button. Tapping this button would open a
tag editor similar to the desktop version of audio fool?"; the plan, put first, "Yes, build
it"). Spec §5.4 and §5 (*Cover menu*). The first thing in the app that writes to music files.
The desktop's single-track Edit Track Tags window as a screen: its boxes and order, its × on
the five details, its footer and messages, its Unsaved Changes question at system back (the
desktop's Escape). Ported with tests: `TagEditRules` (the window's view model, which has no
tests on the desktop), `TagDetails`/`NumberTexts`, `TagSaver` (`SaveTags`: the rehearsal
against a stand-in, in place when the length stays and under 32 MB, else on a copy checked by
`sameAudio` and swapped in, the file-changed check), `TagLayout` (`TagPadding.Read` and
`AudioHash`), `FileSwap` (the leftovers rule); 24 tests (`TagEditTest` 10, `TagSaverTest` 14).
TagLib's part is new C++ (`tagedit_jni.cpp`): the stand-in is a TagLib `IOStream` that stops a
save at the first write that would change the file's length (`MovesAudio`), as the desktop's
ends up deciding. **Which field each format keeps** was measured, not guessed: the desktop's
own TagLibSharp 2.3, run on one file of each format (a throwaway probe in the scratchpad),
showed Publisher in TPUB / ORGANIZATION / MP4 freeform "publisher", Conductor in TPE3 / MP4
"cond", Comment in COMMENT (not DESCRIPTION), and that it reads no publisher from Ogg, Opus or
APE tags; TagLib's own property names reach the same frames except MP4's two, set directly.
**My calls** (open to change): Save goes back to Now Playing (the desktop's window stays
open); one song only, the one playing (the phone can't pick several); numbers digits only from
1 up, the grid's rule (the window's own let "-2" through, written as 4294967294: a desktop
bug, not touched); no ID3v1 or APE tag added to an MP3 (TagLibSharp adds an ID3v1) and an
ID3v2.3 tag kept v2.3 (as TagLibSharp) unless a whole date is written; in v2.3 several
composers are joined "A/B" and genres "A;B", TagLibSharp's way, since TagLib's list reached the
desktop as the first value only (found on the emulator); Ogg and Opus take ORGANIZATION and APE
PUBLISHER for Publisher, which only the phone reads; leftover working copies are deleted at the
next save on a copy in their folder (the desktop's scan does it); a total without a number is
written "0/N" where one field holds both. **The playing song**: the queue keeps its own copies
(playback and the output stage match songs by identity), and `NowPlaying.shown` lays the saved
tags over them for the screens, the media session, the notification and Last.fm (which also
gets the desktop's `TrackRetagged`); a save on a copy leaves the player reading the file it
opened, so nothing reopens. Debug's opened/heard log keeps the queue's titles. The library takes
the song as read back (`LibraryRepository.retagged`, after any running scan, cache saved), its
date added kept. **Checked on the emulator** (release build, 15 songs of 60 s in every format,
13 internal and 2 on the SD card, each saved while playing): every save worked, the music's MD5
unchanged in all, no leftovers, no crash; the desktop's TagLibSharp read every field back as
typed (bar the v2.3 lists, then fixed); playback kept time through every save (0:03 → 0:36 over
33 s), and a song saved at 0:56 joined the next gaplessly; the edited artist showed in Artists
without a rescan; the footer's checks, the × ("Will be cleared", the field gone from the file)
and Unsaved Changes (Don't Save leaves the file byte for byte) all as specified. Most of those
saves went on a copy: ffmpeg's MP3s have no padding, and TagLib cuts a FLAC's padding above 1%
of the file (these were tiny tones); a real FLAC's 8 KB stays and saves in place. 16 new
pictures and 8 at 130% font (`edit-tags*`, `edit-tags-prompt`, `font130-edit-tags*`); the 12
cover-menu pictures gained the row; nothing else changed. Not checkable here: the real SD card
and big files on the M21, the keyboard on the phones (lists below).

2026-11-11, 0.17.2 (versionCode 55; released the same day as pre-release [`v0.17.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.2), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `163bf510…ffd07f05` matching `dist/`; checked on the emulator first: updated over 0.17.1 with the library kept, and with the pretend Headphones route and BP on a 24-bit 48 kHz song read "3.5mm · 24-Bit · 48 kHz · Exclusive" on Now Playing, Settings and Debug, "Opened as" still "SourceRate · 48 kHz / 32-bit, 2 ch"; a 16-bit song at the system's rate isn't among the samples, so that is on the M21 list): **the output row shows the music's
depth, not the slot's** (the user, on the M21's "4.4mm · 32-Bit · 48 kHz · Exclusive" for a
24-bit FLAC: "32-Bit makes me think that android is re-sampling the audio"; "Yes, everywhere").
The M21 sends a 24-bit track in 32-bit slots, since 24-bit packed is static there (0.1.1):
`Decoder` writes each sample times 256, so the eight added bits are zeros and nothing is
rounded. The row now says "24-Bit" there. The rule is core `OutputReadout.shownBits(trackBits,
sentBits)`: the track's depth when the slot is wider, else the slot's (a narrower slot is what
is heard; lossy and DSD-as-PCM tracks have no depth of their own and keep the slot's "32-Bit").
`Player.readoutFor` uses it for every path that shows a depth, so a USB DAC offering only
32-bit slots reads the same way; the S24 with the UA2 Plus is unchanged (its 24-bit slot
matches). Debug's "Opened as" still gives the slot. Spec §6.3. What is sent is unchanged.
**My call:** the mobile's own rule (the desktop's exclusive readout gives no depth). Four tests
in `BitPerfectTest` (29 in all); `:core:test` and `:app:testDebugUnitTest` pass. No picture
changed. Not checked on a phone: on the M21 list.

2026-11-11, 0.17.1 (versionCode 54; released the same day as pre-release [`v0.17.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.1), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `56023173…d2b8026a` matching `dist/`; checked on the emulator first, all five swipe and Previous checks passing, the library kept): **Now Playing's swipe is easier, and a swipe right
always goes back a song** (the user: swiping the art "is too resistant", and "swiping right on
Album Art should go to the previous track"). `nowPlaying.swipeSkipDistance` 96 → 56 dp and
`swipeSkipVelocity` 1200 → 500 dp/s (about what Android's own page swipers ask). A swipe right
calls the new `Player.stepBack()`: the song before in the play order however far into this one,
restarting the song at the start of the order without Repeat All, as Previous does there. Until
now it called `previous()`, so more than 3 s in it restarted the song. The Previous button, the
notification, the lock screen and the headset keys keep the desktop's rule (more than 3 s in
restarts; `AudioEngine.Previous()`), which is what the user asked of the button. Spec §5.
**My calls:** the numbers (the user can ask for easier still); the 3 s line stays "more than
3 s" as the desktop has it. `SwipeToSkipTest` checks a swipe right calls stepBack and not
Previous, a slow 90 dp drag skips (74 dp past the test's 16 dp touch slop) and a 40 dp flick
skips. No picture changed.

2026-11-11, 0.17.0 (versionCode 53; released the same day as pre-release [`v0.17.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.0), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `00d60565…bfd6d47e` matching `dist/`): **Now Playing's track count moves to the quality line, at the left**
(the user: "Can we move the track \"3/10\" to the same row as \"FLAC - 1,140 kbps - 24 Bit - 96 kHz\"
but on the left hand side of the screen?"). Spec §5, items 2 and 4. `Quality` is a row: the count,
`trackCountGap`, then the quality right-aligned, on one baseline; the title block is a plain column
the full width. `nowPlaying.trackCountTop` (which set the count against the title's top) is gone.
**My calls:** the count keeps its own size and colour (15, `text.muted`), so it is a touch larger
than the quality's 13; it keeps its width and the quality line gives way (ellipsizes) if they ever
meet. Checked "12,345 / 27,115" on the M21 and 130% font: both fit whole. 56 Now Playing pictures
changed.

2026-11-11, 0.17.0 (versionCode 53; released the same day as pre-release [`v0.17.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.0), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `00d60565…bfd6d47e` matching `dist/`): **the grey is brighter on Dark** (the user: "Brighter on Dark", after
seeing the grey below). New token `nowPlaying.coverAccent.greyOnDark`, 0.9 OKLab lightness (about
#E0E0E0), used for a black and white cover's grey on Dark whatever the cover's lightness
(`CoverColor.accent(greyOnDark)`, a grey being a main under `NEUTRAL_BELOW` chroma). **My call:**
0.9, brighter than any colour gets on Dark (the band tops out at about 0.8) and a step under the
title's `text.heading`, so the artist's name still reads as apart from the title. Light unchanged.
2 pictures changed (`now-playing-cover-grey`, Dark).

2026-11-11, 0.17.0 (versionCode 53; released the same day as pre-release [`v0.17.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.0), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `00d60565…bfd6d47e` matching `dist/`): **a black and white cover gives a grey, not teal or blue** (the
user chose "Try a neutral accent" after the change below). Spec §5 (*Cover colour*) and §3.
`CoverColor.main` returns a grey at the cover's average OKLab lightness where it used to return
null; `accent` fits it as it fits any colour, so on Dark it is a grey between `accent.playback`'s
lightness and 0.15 above (about #9A9A9A to #C0C0C0), on Light between it and 0.15 below (about #444
to #6B6B6B), never harder to see than the theme's colour. No new token: it is the cover's colour,
the same role. Null now means no cover only. **My calls:** the cover's own lightness, so a white
cover gives the lighter grey of the band and a black one the darker; the controls, ring, glow,
seekbar and artist's name all take it, as with any cover. **For the user to judge:** on Dark the
grey is as light as the theme's blue but has no colour, so Play/Pause reads quieter than with a
coloured cover; the top of the band (or `text.heading`) would make it brighter. 4 pictures changed
(`now-playing-cover-grey`).

2026-11-11, 0.17.0 (versionCode 53; released the same day as pre-release [`v0.17.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.0), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `00d60565…bfd6d47e` matching `dist/`): **the cover colour is found in more covers** (the user: "For the
accent color, I think it's defaulting to the default teal/blue colors too often. Can we have the
album art scan take any predominant color from the album and use that as the accent color?").
Spec §5, *Cover colour*. `CoverColor.main` (core) changed in three ways: black pixels (OKLab
lightness under 0.15) no longer count, whatever their tint; each pixel counts by its chroma
squared, not its chroma; and a cover needs 0.5% coloured pixels, not 2%. Measured, not guessed:
the real `CoverColor.main` run over the desktop's art cache (8,604 covers of the user's library,
a throwaway test, not kept):
- **No colour** (so teal or blue): 10.2% → 9.0%. The ones left that I looked at are all black and
  white (their most colourful pixel has chroma ≤ 0.025); for them the theme's colours stay.
- **The real cause of "blue too often"**: a black cover's JPEG black has a faint blue cast, which
  counted over the whole cover and, made as light as the playback colour, came out a strong blue
  (a black cover with a thin gold outline was blue; it is now gold). Squaring the chroma also cuts
  washed-out picks (chroma under 0.05) from 11% to 8% of covers.
- **Still blue, and rightly:** 1,445 covers (17%) come out within 20° of Dark's default blue; a
  sample were all plainly blue covers (skies, night scenes, blue artwork). On Dark those look much
  like the default. Not changed: picking a second colour would no longer be the cover's main one.
  Black-and-white covers could take a neutral accent instead of teal or blue; that is a colour
  outside the spec's roles, so it is open for the user.
New tests: a black cover's tint, a faint cast against a vivid part, the 0.5% speck (each fails on
the old rule). 12 ThemeLab pictures changed slightly (the made-up red and yellow covers' dark parts
no longer count); still red and yellow.

2026-11-11, 0.17.0 (versionCode 53; released the same day as pre-release [`v0.17.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.0), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `00d60565…bfd6d47e` matching `dist/`): **Now Playing's artist name in the seekbar's and Play/Pause's colour**
(the user: "Now Playing screen, can we make it so the Artist Name color matches the same color as
the seekbar and playback buttons?"). Spec §5 (*Title*, *Cover colour*), CLAUDE.md's colour rule.
With a cover colour the name takes exactly the colour the seekbar has (`coverAccent` fitted to
`accent.playback`); without one, `accent.playback`. Until now it was the cover's colour fitted to
`accent.blue` (lighter in Dark, darker in Light) and `accent.blue` without a cover. Everywhere else
artist names stay `accent.blue`, the mini player's included. **Worth knowing:** in Light the
playback colour is a lighter teal than the blue it replaces, so the name reads with a little less
contrast on the grey there (about 3.5 : 1 against 5 : 1 before, my estimate); Dark is unaffected.
`accent.playbackText`, the desktop's darker text teal, is there if it should read darker.

2026-11-11, 0.17.0 (versionCode 53; released the same day as pre-release [`v0.17.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.17.0), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `00d60565…bfd6d47e` matching `dist/`): **the logo menu's Statistics row reads "Library Statistics"** (the
user: "in the logo menu, can we rename statistics to Library Statistics?"). Spec §4.1. The rows stay
alphabetical (the user's call, 0.7.1), so it moves to the top, above Listening History. Then the
screen's own title too (asked: "Yes, rename it too"; spec §4.6). The code's names (`Route.Statistics`,
`StatisticsScreen`) and the Debug notes' "Statistics > Debug" stay as they are.

2026-11-10, 0.16.0 (versionCode 52; released the same day as pre-release [`v0.16.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.16.0),
APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `6df57c7f…efde5ce9`
matching `dist/`; signer `1fdefe0a…be2c21`, the real Last.fm key; notes in `dist/notes-0.16.0.md`): **Repeat at the left of the transport, Shuffle
at the right** (the user: "On the now playing screen, lets put the Repeat button on the left hand
side of the playback buttons, and lets putt the shuffle button on the right hand side of the
playback buttons."), and **the cover full screen, to zoom** (the user: "Can we make it so tapping on
the resolution opens up an album art view in full screen so that I can zoom in to better see the
details of the album art?"). Spec §5 (*Controls row*, *Cover menu*), new §5.3.
- **Controls:** Repeat `paddingX` from the left edge, Shuffle `paddingX` from the right, both
  level with Play/Pause's middle. **My call: they keep 0.14.0's size** (44 dp on the S24, 35 on
  the M21), worked out as before from Play/Pause, though they no longer stack; the transport is
  exactly where it was, since the room each side was already the same. Making them bigger is open.
- **Viewer:** a new screen, `Route.Cover(path)` → `CoverViewerScreen`, so back and predictive
  back work as on every screen. Plain Compose gestures (`detectTransformGestures`,
  `detectTapGestures`), no new library; the sums are `CoverZoom`. Tokens: `coverViewer.*`.
  **My calls:** the window's background behind it (not black: no colour outside the theme's
  roles); the system bars stay (immersive mode could get in the way of the back gesture);
  pinch up to 8×, a double tap to 3× at the finger and back; decoded whole up to 4096 px a side;
  it stays on its song if the next one starts. The Resolution row now reads as a tappable row
  (`text.primary`); with no cover it stays information only.
- **Checked:** all app and core tests pass; new `CoverZoomTest` (the sums), `CoverViewerTouchTest`
  (a real double tap, a second one, and a pinch, read off the drawn screen), and
  `NowPlayingTouchTest` (the new row: Repeat and Shuffle 20 dp from their edges, level with
  Play/Pause, 12 dp clear of the transport; Resolution opens the viewer, and does nothing without a
  cover). ThemeLab: the 44 Now Playing pictures and the 12 cover menu pictures changed, 8 new
  (`cover-viewer`, `cover-viewer-zoomed`), every other one unchanged. Emulator: the row, the
  viewer from Resolution, a double tap to 3× at the finger, a drag stopping at the picture's edge,
  a double tap back out, and back to Now Playing. A pinch can't be sent over adb: the test covers it.

2026-11-10, 0.15.1 (versionCode 51; released the same day as pre-release [`v0.15.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.15.1),
APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256 `e9838121…020ee0`
matching `dist/`): **Listening History, Rescan Library, Settings and Statistics leave the cover menu** (the user: "for the menu in the Now Playing screen, let's remove
Listening History, Rescan Library, and Statistics. These should just be in the Main Logo menu.",
then "Let's remove settings as well."). Spec §5 (*Cover menu*), §4.1, §4.7; README.
- The cover menu is now Resolution, Analyze, Bit-Perfect, Genius, Theme, Version: still
  alphabetical after the resolution. The logo menu keeps all six of its rows. `AppMenuRows` gained
  `allRows` (false for the cover menu: Theme and the version only) rather than a second copy of
  the rows.
- **Checked:** 101 app tests (`NowPlayingTouchTest`: the cover menu has its six rows and not
  the other four; `VersionRowTest`: the logo menu still has all six). ThemeLab: the 12 cover menu
  pictures changed (four rows shorter), the logo menu's and every other one unchanged. Emulator:
  a tap on the cover shows the six rows.

2026-11-10, 0.15.0 (versionCode 50; released the same day as pre-release
[`v0.15.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.15.0), APK attached, the repo checked `PRIVATE` first, the downloaded APK's SHA-256
`a5168eba…12bf42` matching `dist/`): **Version opens the releases page**
(the user: "In the App menu, if i tap the Version row, I'd like the app to open the default
browser and this website: https://github.com/mpaulrenlund/AudioFool-Android/releases"). Spec §4.1.
- A tap on Version closes the menu and opens the page (`RELEASES_URL`, `openInBrowser` in
  `ui/OpenInBrowser.kt`; `AppActions.openReleases`). **My call: in the default browser, by
  name**: a plain link to github.com goes to GitHub's app where it is installed, which claims
  those links; "the default browser" is the one a plain web link goes to, so the link is sent
  to that one (`setPackage`). With no default chosen, Android asks; with no browser, nothing
  happens. The manifest gained a `<queries>` entry for web links, so the app can see the
  browsers (no new permission).
- **My call: the cover menu's Version too**, since it ends with the logo menu's rows.
- The row now reads as the others (`text.primary`, value `text.muted`), not as information.
- The repository is private: the page shows only where that browser is signed in to GitHub.
- **Checked:** 3 new tests (`VersionRowTest`: the tap opens it and closes the menu; the page
  goes to the default browser and not to an app claiming github.com; with no browser known,
  Android chooses). ThemeLab: the 16 menu pictures changed (Version's colours), every other one
  unchanged. Emulator: the tap sent the page to Chrome by name (the log's `pkg=com.android.chrome`);
  Chrome showed its first-run screen, never having been opened there.

2026-11-10, 0.15.0 (versionCode 50; first built as 0.14.1, never published): **the mini player's buttons follow Now Playing's**
(the user: "Can we update the mini-player's icons to follow the same logic as the Now Playing
screen? Including showing the glow around the play button when audio is playing."). Spec §2, §3,
§5 (*Cover colour*, Controls row).
- Previous's, Play/Pause's and Next's icons and Play/Pause's ring and glow take the cover's
  colour, as on Now Playing, and **the glow shows only while playing** (it showed paused too, in
  the theme's blue). Without a colour of its own the theme's stay, and paused there is still no
  glow. Light has no glow, as on Now Playing; the cover's colour still makes its 2 dp ring there.
- **My call: the title and the artist's name keep their colours.** The request was the icons;
  Now Playing's artist name in the cover's colour could follow if wanted.
- **My call: one colour per song, shared** (`art/CoverColors`, provided as `LocalCoverColors`).
  Now Playing worked the colour out from the cover decoded at its own size, so the S24 and the
  M21 could differ a little, and the mini player, which has only the small album thumbnail,
  couldn't match it. Now both screens take it from the song's cover decoded no smaller than
  512 px a side (the lock screen's size), worked out once and kept for the last 64 songs
  (keyed by path, modified time and size, so a changed file is worked out afresh). The mini
  player keeps the last song's colour until the next one's is in, as Now Playing does. Now
  Playing's colour can shift very slightly on a busy cover; on plain ones it is the same.
- **So the buttons follow the song's own cover, the thumbnail the album's.** Where an album's
  songs carry different covers (the emulator's sample music does), the mini player's buttons can
  be in another colour than its thumbnail, as Now Playing shows the song's cover. Seen on the
  emulator with 0.15.0; an album with one cover has the two agree.
- **Checked:** 624 tests (4 new, `CoverColorsTest`: worked out once, the file and ThemeLab's
  pictures agree, no colour kept too, a changed file afresh). ThemeLab: 12 new pictures
  (`mini-player-cover-red`, playing; `-cover-yellow-paused`; `mini-player-paused`, no colour),
  every other one unchanged; the thumbnail stays the placeholder there. Emulator (Dark, this
  build over 0.14.0, still labelled 0.14.0): paused on an orange cover, the three icons and the
  ring are orange with no glow; playing, the glow is orange; Now Playing and the mini player show
  the same orange for the same song.

2026-11-10, 0.15.0 (versionCode 50; first built as 0.14.1, never published): **no glow at the top of the screen** (the user:
"Can we remove the glow at the top of the window in the Dark theme?"). Spec §2; §5's *Cover
colour* list lost its last item.
- **My call: every screen**, since it was one drawing (`WindowBackground`) that every screen
  shares, and "the window" reads as all of them; Now Playing's glow in the cover's colour
  (0.13.0, idea 1) went with it. The window is plain `color.window.bg`, behind the status bar
  too. Light drew nothing there already, so it is unchanged.
- `Modifier.titleGlow` and `WindowBackground`'s `glowTint` are gone. The desktop's
  `color.window.titleGlow` and `titleBar.glow.*` stay in the colour files (they must match
  the desktop's) and are simply not read; the token sheet still shows the colour.
- **Checked:** 620 tests. ThemeLab: all 150 Dark pictures changed and no Light one; each Dark
  picture compared with the old one below its top 80 dp came out identical, so the glow is
  the only change. Emulator (this build over 0.14.0, still labelled 0.14.0): Artists and Now
  Playing in Dark have a plain background behind the status bar.

2026-11-10, 0.14.0 (versionCode 48; released the same day as pre-release
[`v0.14.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.14.0), "AudioFool
0.14.0", after "Build 0.14.0" (the number the wrap-up proposed) and "Publish it"; the repo
checked `PRIVATE` right before the upload; the downloaded APK's SHA-256 matched `dist/`):
**five layout requests** in one message, built as asked. Spec §4.1, §4.2, §5 (item 8, *Cover colour*, *Cover menu*), §6.2, §6.4 and §2
(*Round buttons*, the mobile colours line).
- **Artists' bar**: the search field from the left, the logo at the right (the user: "move
  the app logo to the right hand side of the Search box"). `topBar.logoBarPaddingStart` and
  `End` swapped values (12 / 4), so the field starts 12 dp in, as Search's does. **My call:**
  the logo menu now hangs from the logo's right edge (`Popup` aligned `TopEnd`), its right
  edge level with the panel's, the mirror of where it was.
- **Albums' shuffle button**: Artists' button at the far right of the ALBUMS header, for that
  artist ("start playing/shuffling music from that artist and open the Now Playing screen").
  Core `LibraryShuffle.queue(artist)`: the artist's albums as Albums lists them, each album's
  songs, unreachable ones left out; then `Player.shuffleAll` as for the library, Shuffle on,
  a random song first. Back from Now Playing returns to Albums.
- **The cover menu opens on a tap** ("tapping on the album art opens the menu"). **My call:**
  the long press still opens it too (with its haptic tick), so 0.6.0's habit keeps working.
  A sideways swipe still skips and doesn't open it (the emulator: 3 / 4 to 4 / 4).
- **Bit-Perfect moved into the cover menu**, as a row with a check at its end while on
  ("call it 'Bit-Perfect' with a checkmark at the end of the row if it's enabled. Tapping the
  row should remove the checkmark"). **My calls:** it sits between Analyze and Genius, which
  keeps the menu alphabetical; a tap keeps the menu open (as Theme does) so the check is seen
  to go; the check is `status.bitPerfectOn`, Settings' "on" dot (the same green / teal as
  the BP label's "on"); where BP can't work the row is greyed and can't be tapped, the check
  still showing the setting, as the button did. New `MenuCheckRow`, `menu.checkIcon` (18 dp).
  The BP button and its `nowPlaying.bpLabel*` sizes are gone; **the `color.bpLabel` pair is
  kept, unused** (the token sheet still shows it, and `ThemeSettingTest` reads it to test
  mobile colours), should the button come back.
- **Repeat over Shuffle at the left, the transport centred** ("place the repeat button above
  the shuffle button … move these two buttons to the left … make the shuffle and repeat
  buttons any bigger … center the previous, play, and next buttons on the screen"). **My
  calls on the sizes**, because centring and bigger buttons pull against each other on the
  S24: the two are as tall as Play/Pause together (Repeat's top at its top, Shuffle's bottom
  at its bottom), so each is (Play/Pause − 8) / 2, within `modeButton.min`–`max` (34–44):
  **44 dp on the S24, 35 on the M21** (34 before). The M21's grow only 1 dp: its Play/Pause
  is 78 dp and its screen has no height to spare; bigger there would take height from the
  cover. With Play/Pause in the screen's middle, the S24 is too narrow for 44 dp buttons and
  its full-size transport (70 / 96 / 22): its gaps go to `transportGap.fitMin` (8 dp) and
  **Previous and Next shrink to 60 dp** to keep 12 dp before Previous. The M21's transport
  is unchanged. Repeat and Shuffle start at `paddingX`, level with the cover and the
  seekbar. No height changed on either phone, so nothing above the row moved.
- **Previous and Next in the cover's colour** ("follow the same color scheme as the album art
  like the Play button does"). **My calls:** only their icons (no ring or glow, so Play/Pause
  still stands out), and without a cover colour they keep `control.iconNeutral`, so a black
  and white cover gives the same grey buttons as before (not `accent.playback`, which would
  have widened the playback colour's role).
- **Checked:** 620 tests, 22 more than 0.13.0's: 7 in `NowPlayingTouchTest` (the row's layout
  on both phones, the M21's touch areas, the cover's tap and long press, the Bit-Perfect row
  off and switched, on, and greyed; the BP button's test gone, the touch-area and name tests
  rewritten), 4 in the new `AlbumsShuffleTest` (the button, its place, none for an unknown
  artist, the logo's place), 3 in core `LibraryShuffleTest`, 8 menu pictures. ThemeLab: the Artists, Albums, logo menu, Now
  Playing and cover menu pictures re-recorded (128 changed), 8 new `art-menu-bp-on` and
  `art-menu-bp-greyed`, the 8 `now-playing-bp-*` removed; looked at in both themes at both
  sizes; every other picture identical. Emulator (this build over 0.13.0, still labelled
  0.13.0): the logo at the right and its menu under it; Artist 001's shuffle opened Now
  Playing on "3 / 4" with Shuffle lit; Play/Pause centred (x 414–666 of 1080) and Repeat
  44 dp; Previous and Next in the cover's orange; a tap on the cover opened the menu, with
  Bit-Perfect greyed on the speaker; on Debug's pretend Headphones route a tap cleared the
  check and another brought it back, the menu staying open.
- **The build** (bump commit `4dd2ebb`): 620 tests and ThemeLab passed again with the bump; the
  APK (`dist/AudioFool-0.14.0.apk`, SHA-256 `832e8d78…da06d826`) is signed with the release key
  (`1fdefe0a…be2c21`) and carries AudioFool's Last.fm key and secret (compared with
  `gradle.properties` in the shell, not printed). On the emulator it installed as an update
  (versionCode 48, library and settings kept); the logo menu says "Version 0.14.0", Artist
  001's shuffle and the cover menu worked as before. Notes: `dist/notes-0.14.0.md`.

2026-11-09, 0.13.0 (versionCode 47; released the same day as pre-release
[`v0.13.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.13.0), "AudioFool
0.13.0", after "Build 0.13.0" (the number the wrap-up proposed) and "Publish it"; the repo
checked `PRIVATE` right before the upload; the downloaded APK's SHA-256 matched `dist/`):
**Now Playing's ideas, all but the "Next" line**
(the user asked for "recommendations or mockups on how to improve this Now Playing screen", got
a critique and eight numbered mock-ups, and answered "Let's do everything except for idea 6").
Spec §5 (*Cover colour*, items 2, 5 and 8) and §2 (*Round buttons*); `CLAUDE.md`'s colour rule
gained its Now Playing exception.
- **1. The glow at the top** takes the cover's colour, at `window.titleGlow`'s own opacity
  (Dark only: Light has no glow).
- **2. Repeat and Shuffle when on**, and Repeat One's badge, take the cover's colour, so the
  screen has one colour for "on". BP keeps its red and green: they are a status. On a red
  cover, a lit Repeat sits next to BP's red "off"; the user saw that and chose it.
- **3. The artist's name** takes the cover's colour (the user's call, against my note that it
  breaks "artist names are blue"). **My call:** it is fitted to `accent.blue`, the text colour
  it replaces, not to `accent.playback`, so it comes out lighter on Dark and darker on Light
  than the seekbar; fitted to the playback colour it would have been 2.7:1 against Light's
  background. `AppTheme.coverAccent(main, standsInFor)` does both.
- **4. The glow round Play/Pause means playing**: paused, the ring alone. **My call:** on Now
  Playing only; the mini player's glow stays on while paused, since the request was this
  screen. Open to carrying over.
- **5. A time bubble while scrubbing**: the index strips' bubble surface over the finger,
  inside the bar's ends, 36 dp above the bar so it clears the quality line (the first render
  sat on it; the mock-up had it clear). New tokens `nowPlaying.scrubBubble.*`.
- **6. The "Next" line: not built**, the user's call (it only fitted the S24).
- **7. Light gets a ring** round Play/Pause in the cover's colour, 2 dp at 0.67
  (`nowPlaying.coverAccent.ring`), where the theme's ring is clear. No cover colour, no ring,
  as before.
- **8. Touch areas: nothing to build, and my critique was wrong.** It said Repeat, Shuffle and
  BP had 34 dp touch areas. A test showed a tap 5 dp outside one already presses it: Compose
  widens a small touch area to 48 dp by itself. `NowPlayingTouchTest` pins it; the user was
  told.
- **Not pictured, built as "everything":**
  - *The cover stays until the next is read.* The art used to blink to the placeholder at
    every song change; now picture and colour both wait for the new cover.
  - *A pressed round button* shows `control.faceHover`. **My call:** all nine round buttons,
    the mini player's three included (one shared part, and a press shows nowhere at rest).
    BP greyed can't be pressed and doesn't show one.
  - *The artist's and the album's names open them* (`artistRouteFor`, `albumRouteFor`): the
    artist's albums; the album with the song chosen. **My call:** an artist the library
    doesn't list (a guest) leads to the artist the album is under.
  - *Screen reader names* on every round button, and the seekbar as a slider ("Seek").
- **Left alone:** Light's small grey text is about 4.3:1 on the window (just under 4.5:1). It
  is the desktop's `text.muted`; changing it needs a phone-only colour on every screen, which
  nobody asked for.
- **The screen's frame was turned inside out** to get the cover's colour to the top glow: the
  measuring box is now the whole screen, with the window background and the inset column
  inside it (`screenHeight` is its height; `barHeights()` is gone). Every picture without a
  cover came out pixel-identical, so the sizes didn't move.
- **Checked:** 598 tests (11 new in `NowPlayingTouchTest`: touch areas, names, BP greyed,
  the two taps, the bubble and the seek, where the lines lead). ThemeLab: the 16
  `now-playing-cover-*` pictures re-recorded (Repeat and Shuffle now on in red and grey,
  yellow paused with Repeat One), `now-playing-modes` changed in Dark only (paused: no
  glow), 8 new `now-playing-scrub*`; looked at in both themes at both sizes; every other
  picture identical. Emulator (this build over 0.12.0, still labelled 0.12.0): paused shows
  the ring only and playing the glow; the bubble follows a drag; a held Next shows the
  press; the artist line opened Air's albums and the album line *Moon Safari* with the song
  shown, back returning to Now Playing each time; across three song changes in an album
  every one of 273 recorded frames had the cover, none the placeholder.
- **The build:** `dist/AudioFool-0.13.0.apk` (SHA-256 `a4dbbf18…8841344c`), signer
  `1fdefe0a…be2c21`, AudioFool's own Last.fm key in it (compared with `gradle.properties`,
  neither printed), 598 tests and ThemeLab passing. Installed over the emulator's build in
  place (the song and the library kept): the cover menu says "Version 0.13.0"; paused, the
  ring only, and the glow once playing; the mini player as it was. Notes in
  `dist/notes-0.13.0.md`.
- **A ThemeLab scare, once:** one record run changed 32 untouched pictures (Search's cursor
  missing, the index strips' lists not scrolled): effects that hadn't run when the picture
  was taken. Five more runs, alone and with everything else, gave them back identical, and
  the cause wasn't found. If `verify` ever fails on only those, run it again before
  believing it.

2026-11-09, 0.12.0 (versionCode 46; released the same day as pre-release
[`v0.12.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.12.0), "AudioFool
0.12.0", after "Build 0.12.0" (the number the wrap-up proposed) and "Publish it"; the repo
checked `PRIVATE` right before the upload; the downloaded APK's SHA-256 matched `dist/`):
**Now Playing's playback colour comes from the
cover** (the user: "I'd like try taking the main color theme of the album art that is currently
playing and use that color as the accent color for the seekbar, the color around the play
button, and the Play button itself"). Spec §5, *Cover colour*; a change to the rule that the
playback colour is `accent.playback`, asked for by the user as something to try.
- **What takes it** (as asked): the seekbar's played part, Play/Pause's icon, and the ring and
  glow round Play/Pause. Nothing else: the mini player, the now-playing rows and the Album
  page's triangle keep `accent.playback`.
- **No new dependency:** the colour is worked out by the phone's own `core/.../art/CoverColor`
  (plain Kotlin, 20 tests), not androidx.palette. The desktop has no such rule to port.
- **My calls, open to change:**
  - *Which colour is the cover's.* The hue with the most colour in it: pixels counted by hue
    (OKLab, 10° slices with their neighbours), each by its chroma, greys left out. So area
    counts and so does vividness: a red logo on a black cover is red, a blue sky with a small
    sun is blue, a large dull blue beats a small vivid red. Not chosen: the most vivid colour
    whatever its size (Android Palette's "vibrant"), or the plain commonest colour (often
    black or white).
  - *A cover with no colour keeps the theme's.* Black and white, or under 2% coloured, or no
    cover: `accent.playback`, as before. Not chosen: a grey accent.
  - *The colour is fitted to the theme, not used as it is.* Same hue, at a lightness within
    `nowPlaying.coverAccent.lightnessRange` (0.15, the one new token) of the theme's own
    `accent.playback`: that or lighter on Dark, that or darker on Light. A navy cover would
    otherwise vanish on Dark's buttons, a yellow one on Light's. The cost: on Light a yellow
    cover gives a dark gold, and on Dark a burgundy one a bright red. Made lighter it keeps
    its saturation, made darker its chroma.
  - *Light has no ring or glow* (`control.playRing` and `shadow.playGlow` are clear there), and
    still has none: the cover's colour takes each token's own opacity. In Light the seekbar
    and the icon change.
  - *No animation, no setting.* The colour changes when the new cover appears; until then the
    last cover's stays, so an album's songs don't flash the theme's blue between them. There
    is no switch to turn it off.
- **Code:** `NowPlayingScreen.kt` reads the cover once for the art and the colour
  (`shownCover`, `BigCover.color`); `AppTheme.coverAccent` fits it to the theme at each
  composition (a theme switch re-fits it); `RoundButton(playTint)` and an `Icon` taking a
  colour in `Parts.kt`. ThemeLab gets made-up covers through `coverForPictures`
  (`ThemeLabFixtures.coverDeepRed` and three more).
- **Checked:** core and app tests (587, none failing); ThemeLab: 16 new pictures
  (`now-playing-cover-red`, `-yellow`, `-landscape`, `-grey`), looked at in both themes at both
  sizes; every existing picture pixel-identical (no cover in ThemeLab is still the theme's
  colour). Emulator (this build over 0.11.0, still labelled 0.11.0): a pale green cover and a
  vivid green one each gave their green; the fractal on pink of *Moon Safari*'s sample gave
  pink; Next within an album kept the colour through the frame where the art was the
  placeholder (screen recording, the icon's pixel in each frame); Theme from the cover menu
  re-fitted it at once (darker green on Light, no ring or glow there). Only made-up and sample
  covers so far: real covers are for the phones.
- **The build:** `dist/AudioFool-0.12.0.apk` (SHA-256 `1cea098a…36eb71e7`), signer
  `1fdefe0a…be2c21`, AudioFool's own Last.fm key in it (compared with `gradle.properties`,
  neither printed), 587 tests and ThemeLab passing. Installed over the emulator's build in
  place: the song, the theme and the library kept, the cover menu says "Version 0.12.0", the
  cover's colour as before. Notes in `dist/notes-0.12.0.md`.

2026-11-09, 0.11.0 (versionCode 45; released the same day as pre-release
[`v0.11.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.11.0), "AudioFool
0.11.0", after "Build 0.11.0" and "Publish it"; the downloaded APK's SHA-256 matched `dist/`):
**a year strip on Albums** (the user: "Can we add
the same Alpha scroll bar from the Artists screen when there are enough albums to warrant
scrolling on the Albums screen?"). Spec §4.2.
- **Years, not letters (the user's call**, one of three, asked as a choice): Albums is in the
  desktop's release-date order, so A–Z letters would come out jumbled. The strip holds the years
  the albums came out in, "’97" on the strip (two digits fit the 24 dp pill at 12 sp), "1997" in
  the bubble. Not chosen: letters with the list re-sorted A–Z (a spec change), or letters in
  first-album order with the dates kept.
- **Only when the albums don't fit** (as asked): rows are a fixed `albums.rowHeight`, so
  `rows × height + 2 × listPadding > the list's height` decides it before drawing, with no
  flash. Otherwise the rows keep the full width, so every existing Albums picture is unchanged.
  Like Artists, no strip for a single year.
- **My calls, open to change:** albums with no year (at the foot of the list, as the desktop
  sorts them) are under "?"; 1928 and 2028 are two sections though both read "’28".
- **Thinning** (new, Albums only in practice): an artist with many years would squeeze the labels
  together on the M21 (sixty years leave about 7 dp each). Below `artists.index.minSlot` (14 dp)
  only every few labels is written, each centred over its run, the current one in its run's
  place; the touch still picks each year and the bubble names it. Artists' 28 letters get 17.5 dp
  on the M21 (more with nothing playing), so Artists never thins.
- **Shared code:** core `ScrollIndex` (sections, `sectionAt`; a label and a bubble per section)
  now backs both `ArtistIndex` (now an object; same rules, same tests) and the new
  `AlbumYearIndex` (5 tests). `ArtistIndexStrip.kt` became `IndexStrip.kt` (`IndexStrip`,
  `labelGroups` with 3 tests). The bubble is `height = bubble`, at least `bubble` wide, with
  `bubblePaddingX` (12 dp) either side, so a letter's bubble is the same 72 dp square.
- **Tokens:** `artists.index.minSlot` and `artists.index.bubblePaddingX` added; the strip's
  `$note` says Albums uses the same sizes. The group keeps its `artists.` name.
- **Checked:** core (504) and app (62) tests; ThemeLab re-recorded: 8 new pictures
  (`edge-albums-years`, 26 albums with ’99 pressed and a song playing; `edge-albums-years-full`,
  sixty years, thinned to every other year on both phones), looked at in both themes on both
  phones; every other picture pixel-identical, Artists' strip and bubble included. Emulator (the
  release build over 0.10.1; a test artist of 25 albums, 1971–2024 and one untagged, pushed to
  `/sdcard/Music/Year Strip Band`): 23 years and "?" shown, a tap on ’99 put 1999's album at the
  top, a slide to the foot reached the untagged album, the bubble showed "1985" while held, and
  a two-album artist had no strip. The 0.11.0 release build, installed over that one: the strip
  from ’71 to ’24 and "?", and a tap on ’01 put 2001's album at the top.

2026-11-06, 0.10.1 (versionCode 44; released the same day as pre-release
[`v0.10.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.10.1), "AudioFool
0.10.1", after "Build 0.10.1" and "Publish it"; the downloaded APK's SHA-256 matched `dist/`):
**the Album page's track numbers move left** (the user, with a photo of the S24: "On this page the track numbers are too far to the right. Can we
correct the layout of this page."). Spec §4.3.
- **Why they sat there:** the mockup and the desktop keep a triangle slot (8 dp, a 4 dp gap) left
  of the number, which was right-aligned in a 32 dp column, so "1" began about 26 dp in from the
  cover's left edge and every title was pushed over with it.
- **The user's call** (one of three, asked as a choice): **the playing song's ▶ takes its
  number's place**, and the numbers are **left-aligned at the row's start**, about where the
  cover begins; the "#" heading too. Not chosen: ▶ in the number's place with the numbers
  right-aligned (1–9 under 10's last digit), or the triangle kept beside the number with only
  spare space taken out (about 4 dp).
- **The column** is `album.columns.number.width` (now 18 dp, two digits; was 32) or the album's
  longest number if that is wider, measured with the cell's style (`numberColumnWidth`; the
  numbers use tabular figures). So a 120-track album and the 130 % font size fit, and the header
  and every row share one width. Titles start about 14 dp further left on most albums.
- **Differs from the desktop on purpose:** its # cell keeps the triangle slot (`theme.songNumberCell`);
  the phone gives that width to the titles. The mockups in `design/screens/` still show the old
  column.
- **Tokens:** `album.numberMinWidth` and `album.triangle.gap` are gone (unused); the number
  column's `align` is "left"; a `$note` on `album` says how the column works.
- **Checked:** the core and app tests (`ThemeTokensTest`'s spot value is now 18); ThemeLab
  re-recorded: the 20 Album pictures changed (album, chosen song, long titles, 120 tracks,
  1.3 font; both phones, both themes), looked at in both themes on both phones; every other
  picture pixel-identical. Emulator (the release build over 0.10.0, library and resume kept):
  numbers at the cover's left edge, ▶ in the current song's place, and it moved to the next
  song played.

2026-11-05, 0.10.0 (versionCode 43; released the same day as pre-release
[`v0.10.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.10.0), "AudioFool
0.10.0", from the private repo, after "Build 0.10.0" and "Publish it"; the downloaded APK's
SHA-256 matched `dist/`): **Genius** (the user: "In the desktop version …, we
add a feature for a genius.com integration. … could we add that same feature for the android
version. This should appear when long pressing the album art on the Now Playing screen.").
The desktop's session 75, ported. Spec §5 (the cover menu) and the new §5.2.
- **Core** (`core/.../genius/`): `GeniusModels`, `GeniusJson` (kotlinx's JSON tree for the
  desktop's `System.Text.Json`), `GeniusMatch`, `GeniusClient` (a `GeniusTransport` like Last.fm's,
  `HttpURLConnection`, every request and its parsing on IO) and `GeniusLookup` (coroutines for
  its tasks), with the desktop's 64 test cases in 32 tests (`GeniusTest`; each `[Theory]` a loop).
  One difference: kotlinx reads a bare word like `<html>blocked</html>` as a JSON literal where
  .NET fails, so anything that isn't a JSON object counts as "without a page AudioFool can read".
- **The app** (`genius/Genius.kt`, `genius/LinkedText.kt`, `ui/GeniusScreen.kt`): `Genius` (the
  desktop's `GeniusViewModel`, its wording unchanged, in `GeniusRows`) is held by the app
  (`AudioFoolApp.genius`), so its lookup keeps every song found for the run, as the desktop's
  does. `Route.Genius(path)` names the song, so the screen stays on it when the next one plays.
  The cover menu's **Genius** row (between Analyze and Listening History: alphabetical) calls
  `show` each time, as the desktop's Ctrl+G does. "Open on Genius" and links in the text open
  the browser (`ACTION_VIEW`; with nothing to open it, the tap does nothing, as on the desktop).
- **The user's call:** in the cover menu (the long press on Now Playing's art).
- **My calls, open to change:** the screen is titled "Genius" (the desktop's window title is
  "Song · Genius"; the song is right under it here). The song's header is the Album screen's
  header in a panel (its album's cover, title, blue artist, "Album · Year", then "Open on
  Genius"). The desktop's message line (looking up, no match, failed) is a GENIUS panel's row,
  as Listening History's states are, and a failure, or a part Genius didn't send, is tappable
  with "Tap to try again." (the desktop says to open the song again). "Show 50 more" says
  "Loading…" while the next page comes (the desktop shows nothing). Body text is 15 (the
  desktop's 13 is small on a phone); the credit label column is 116 dp (`genius.creditLabelWidth`;
  the desktop's 150 leaves too little on the M21). Links are the desktop's `theme.link`:
  `text.primary` at `dialog.emphasisWeight`, underlined.
- **Tokens:** `genius.*` in `mobile-tokens.json`; the desktop's `genius.*` (in both of its files,
  copied unchanged earlier) are its window's and aren't used.
- **Checked:** 499 core tests (32 new) and 59 app tests (12 new: the wording, `LinkedText`, the
  model against a made-up genius.com: a match, show more, no match and a chosen result, a
  failure and its retry, the same song again asking nothing). ThemeLab: 28 new pictures (the
  page's top and end, looking up, no match, failed, a missing part, 1.3 font; both phones,
  both themes, made-up text), the 4 cover-menu pictures changed (the new row), every other
  picture pixel-identical. Emulator (release build over 0.9.0): the row in the cover menu, the
  screen with the song's header and cover, the failure row and its retry, back to Now Playing.
- **Not checked against the real genius.com, and why:** this PC's Zscaler re-signs genius.com's
  certificate, which Android doesn't trust, so the emulator gets "Trust anchor for
  certification path not found" (correctly shown as a failure). A JVM probe through the ported
  client (with the Zscaler trust store) matched Radiohead's and the Beatles' songs and read
  their pages, but Cloudflare answered about 1 request in 4 with a challenge (HTTP 403,
  `cf-mitigated: challenge`), parallel or not; curl from this PC got 0 of 20. Cloudflare scores
  the desktop JDK's own requests; the phones send theirs through Android's stack, which none
  of this measures. **On the phones, watch for "Couldn't load the Genius page. Genius answered
  HTTP 403 …" or a "didn't send" row**: if they come often, it's Genius's bot check refusing the
  phone. Don't try to get round it (imitating a browser's requests was ruled out); the honest
  options are the documented `api.genius.com` with a token (no comments, no Q&A) or living
  with a retry tap, which is the user's call.

2026-11-05, 0.9.0: **the repo is private, and builds go out as GitHub pre-releases again**
(the user's call). After 0.9.0 was built, the user asked for a release ("installing via ADB
isn't my preferred process"). Told that the APK carries AudioFool's Last.fm key and secret, so
it can't go on a public release (0.8.1's upload was stopped as a credential leak), the user
asked to keep the key in the APK and made the repo private instead ("I can make the Github
project private, if that's the concern"). Offered too and not taken: a public release built
without the key (signed-in phones keep their own saved key; a new sign-in would fail). The
owner `mpaulrenlund` switched it; GitHub then said `PRIVATE`, and the repo and the release's
APK gave 404 to an anonymous visitor. **Before every upload, check the repo is still
`PRIVATE`**; `CLAUDE.md`, the `/release` skill and `docs/traps.md` say so. The user installs from the
release page on each phone, signed in to GitHub. USB stays for when they ask.

2026-11-05, 0.9.0 (versionCode 42; released the same day as pre-release
[`v0.9.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.9.0), "AudioFool
0.9.0", from the private repo; the user's number, proposed as a new feature and taken with
"Let's build it"): **a shuffle button on Artists** (the user: "At the far right side of the "Artists"
row, can we put a small shuffle button? Clicking this should shuffle the music library and
start playing a random track."). Spec §4.1 and §6.1 (Resume) updated. The desktop has no such
button, so nothing to port; the shuffling is the desktop's `PlayOrder`, as for an album.
- **What a tap does:** the queue is every song that can be reached (a removed SD card's left
  out), in library order: artists, their albums, the albums' songs (`LibraryShuffle.queue` in
  core, 7 tests). Shuffle is turned on and play starts from a random song
  (`Player.shuffleAll`): `PlayOrder` pins it to the front and shuffles the rest. Repeat is left
  as it was. Each tap reshuffles.
- **Now Playing opens on the song** (the user's call, "Open Now Playing", asked after a first
  version that left Artists on screen), as a tap on a song does; back returns to Artists. It
  opens only when the random song did start (`shuffleAll` says so; audio focus can refuse).
- **My calls, open to change:** Shuffle stays on, so Now Playing shows it lit, and turning it off
  plays the library on in its own order from that song. The button is Settings' refresh button
  (`IconButtonSmall`: 32 dp, a 16 dp icon in `text.muted`, `AppIcons.SHUFFLE`, the same
  `settings.headerAction*` tokens; no new token), with TalkBack's name "Shuffle library"; a
  rescan's note sits left of it and ellipsizes before it, as in Music folders. No button when
  the library is empty (the empty pictures are unchanged). Now Playing's "3 / 10" takes
  thousands separators (`Display.count`), since the count can be 27,115 now.
- **A 27,000-song queue** (the M21's library) was new: queues were one album until now. The
  resume file holds the queue's paths, so it grows from a few hundred bytes to about 3 MB
  there (same format, nothing migrates). `Player.save` used to encode it on the main thread at
  every song change, pause and seek; now it gathers and encodes on a one-at-a-time IO
  dispatcher and skips a save a newer one has overtaken. The restore's path lookup moved off
  the main thread too (`AudioFoolApp.restoreQueue` resolves; `Player.restore(Restored)`).
  `PlayOrder.candidates` still lists the whole remaining order at each start (a list of up to
  27,000, a millisecond or so).
- **Checked:** 467 core tests (7 new) and 47 app tests (4 new, `ArtistsShuffleTest`: the tap,
  the button at the far right level with the label, a long note keeping it, none when empty).
  ThemeLab: the 44 Artists pictures that have artists changed (the button; both phones, both
  themes), compared zoomed before and after; 4 new `now-playing-library-shuffle` ("12,345 /
  27,115" by the title, Shuffle on); every other picture pixel-identical. Emulator (release
  build over 0.8.0): the button plays a random song and opens Now Playing on it, "2 / 832" (the
  whole sample library) with Shuffle lit, and back returns to Artists, still playing; Next
  jumps across artists; Shuffle off
  goes on in library order; a force-stop and restart reopens the same song, paused, "10 / 832",
  and Next carries on shuffled; with the SD card unmounted the queue was 823 (its 9 songs left
  out). **Not checked:** the M21's 27,000 songs (how long the tap and the restart take, and
  that song changes stay smooth): on its list.

0.8.0 and 0.8.1: the user reported "looks it's working on both devices" (2026-11-05): the
username-and-password sign-in and Listening History against the real Last.fm, on the S24 and
the M21. Ticked the sign-in and Listening History items; the finer ones (a wrong password, the
password manager, the period switch, row taps, offline, disconnecting) stay open.

2026-11-05, after 0.8.1: **builds go to the phones over USB, not GitHub** (the user's call,
"Install over USB only"). From 0.8.1 every APK carries AudioFool's Last.fm key and secret, and
the repo's releases are public; uploading 0.8.1 was stopped by Claude's safety check as a
credential leak, and the user chose USB installs (`adb install -r`, data kept) over publishing
it themselves. 0.8.0 stays the last GitHub release. The release routine is otherwise the same
(bump, the suite, `dist/AudioFool-<v>.apk`, the signer, "Show <v> notes"), with the install on
each phone in place of "Publish".

2026-11-05, 0.8.1 (versionCode 41; installed on the S24 and the M21 over USB the same day, **not published on GitHub**, see below): **Last.fm signs in with the username and password** (the user,
on the S24: Connect asked for the API key and secret, "I believe I already set this up … can
we make the login process … my last.fm username and password instead?"). They are kept per
phone, and the S24 had never been connected. Asked first, since it changes the spec and the
stored sign-in; the user chose it ("Yes, build it") after being told the trade-off:
- **Last.fm's sign-in for phone apps** (`auth.getMobileSession`: the name or email and the
  password in one signed POST over HTTPS) still needs an app's API key and secret, so
  **AudioFool's own are built in** from `~/.gradle/gradle.properties` on the build PC
  (`audiofool.lastfm.apiKey`, `audiofool.lastfm.secret`; outside the repo, put there by the
  user; a release build stops without them). The repo and its releases are public, so anyone
  with the APK can read them: that gives no way into an account (the password is needed), but
  misuse could get the key suspended (then a new build with a new key). Suggested to the user:
  build in the separate AudioFool-Android key, not the desktop's.
- **The password** is sent that once and kept nowhere: not stored, not in saved instance
  state (`remember`, not `rememberSaveable`), drawn as dots, offered to the phone's password
  manager (`ContentType.Password` / `Username`). The session is stored as before, with the
  key it was made with, so a phone connected earlier with a typed-in key stays connected.
- **Gone from the app:** the key and secret fields, "Get a key…", the browser approval and its
  polling. Core keeps `getToken` / `getSession` / `authorizeUrl` (ported from the desktop,
  tested). The desktop is unchanged.
- **My calls, open to change:** the form's line ("Sign in with your Last.fm username and
  password. AudioFool keeps the session Last.fm gives back, never the password."); the name
  filled in when connecting again; "Signing in…" left of the buttons while it's sent; the
  refusal wording (4: "Last.fm didn't accept that username and password."; 10 or 26: the app's
  key turned down, a new build needed); the username keyboard is the email one (Last.fm takes
  either).
- **Checked:** 460 core tests (2 new: the signed POST with name and password over HTTPS, error
  4) and 43 app tests (3 new: the refusal wording); ThemeLab: the four `settings-lastfm-connect`
  pictures changed (the new form), four new `settings-lastfm-signin-failed` (scrolled to the
  form's end), every other picture pixel-identical. `assembleRelease` without the key stops
  with the message. Emulator (a throwaway release with a dummy key from the command line, not
  kept): Connect shows the form, a typed name, the password as dots, Cancel closes it. **Not
  signed in** (that needs the user's own password, on the phones).

2026-11-04, 0.8.0 (released as pre-release [`v0.8.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.8.0), "AudioFool 0.8.0", versionCode 40, the same day): **Listening History**
(the user: "add this feature [the desktop's Last.fm Listening History page] to this Android
version", in the logo menu and the cover menu). The desktop's session 74, ported:
- **Core** (`core/.../scrobbling/`): `ListeningHistory.kt` (`ListeningPeriod`, `ListenerProfile`,
  `TopEntry`, `RecentPlay`, `ListeningJson`, and `HistoryTime`, the desktop's `ListeningTime`
  renamed because `core.playback.ListeningTime` is the phone's listening total),
  `ListeningMatch.kt`, and `LastFmApi`'s five unsigned GET reads (sharing the response reader
  with the signed POSTs; `LastFmTransport.get`). The desktop's 17 tests ported
  (`ListeningHistoryTest`), plus one for the phone's period words. `Display.count(Long)`.
- **The user's calls** (asked as short options): the period switch as **short words in one row**
  (7D · 1M · 3M · 6M · 12M · All, in equal slots; the desktop's words need about 440 dp, the M21
  has 343, and a scrolling row hid 12M), and a **song row opens its album with the song chosen**
  (as the desktop, over playing it). Artists open Albums, albums open Album, as asked.
- **My calls, open to change:** one column in the desktop's reading order (TOTALS, the switch,
  TOP ARTISTS, TOP ALBUMS, TOP TRACKS, RECENTLY PLAYED); the totals as Statistics' figures, two
  then three, in a panel "Totals"; the title "Listening History · <user>" as the desktop's window
  title; the chosen period `text.heading` at `dialog.emphasisWeight` (the desktop's), the slots
  48 dp high for touch; the rows are Statistics' bar rows with the artist under the bar
  (`listeningHistory.detailGap`); not connected, a LAST.FM panel row that opens Settings (the
  desktop links to its Last.fm window); a failed load says why, and a tap tries again (the
  desktop has no retry: you reopen the window). The song chosen on the Album screen uses the
  selected row look (`state.selectionBg`; the playing song keeps its own) and the list opens
  scrolled to it (`Route.Album.song`).
- **How it fetches:** `ListeningHistory` (app) is held by the app, not the screen, so coming back
  from a row finds it as it was. Each opening from a menu asks Last.fm afresh (the desktop's
  window does at each opening); within one, each period once. It reads with the saved API key
  and user name only (`LastFm.historyReader`), so it needs no session and no secret.
- **Tokens:** `listeningHistory.*` in `mobile-tokens.json`. The desktop's two token files copied
  again, unchanged: the desktop had added `listeningHistory.periodGap` and `genius.*` since the
  last copy (the parity test passes; the phone doesn't use either).
- **Checked:** 458 core and 40 app tests (8 new: rows, where a row leads, each period fetched
  once, not connected, a failure); ThemeLab: 32 new pictures (top, scrolled to the end, a period
  loading, loading, not connected, failed, the 1.3 font size, the album with a song chosen; both
  phones, both themes), the 8 menu pictures changed (the new row), every other picture
  pixel-identical. Emulator (release build over 0.7.4): the row in the logo menu and the cover
  menu, the not-connected screen, its tap to Settings, back to Listening History, back to Artists
  or Now Playing. **Not checked against the real Last.fm** (no key here): that's on the phones'
  lists.

2026-11-03, 0.7.4 (released as pre-release [`v0.7.4`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.7.4), "AudioFool 0.7.4", versionCode 39, the same day): **the cover menu ends with the logo menu's rows**
(the user: "add the Logo menu options to the resolution and Analyze pop-up", alphabetized with
the resolution at the top and the version at the bottom). Resolution, Analyze, Rescan Library,
Settings, Statistics, Theme, Version: Analyze already sorts before the logo menu's rows, so the
two menus share one piece (`AppMenuRows`) and the logo menu itself is unchanged. They behave as
under the logo: Theme keeps the menu open, the others close it; Settings and Statistics open
over Now Playing, and back returns to it. A rescan started here shows its progress in the
ARTISTS header, as before. The menu keeps `artMenu.width` (224 dp). Checked with ThemeLab (both
themes, both sizes) and on the emulator.

0.7.3: the user reported both fixes working on the phones (2026-11-03).

2026-11-03, 0.7.3 (released as pre-release [`v0.7.3`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.7.3), "AudioFool 0.7.3", versionCode 38, the same day): **two bugs reported from the phones**, neither
reproducible here (no DAC or FiiO on the emulator, the M21 not on adb), and neither caused by a
code change since 0.5.1 (the driver's mute and the FiiO receiver are as they were). The user
had no Debug readings to hand, so each fix is the best guess the code allows, plus the readings
that will settle it:
- **S24, a loud pop at the first Play with BP on** (the UA2 Plus, as before; not at a pause or
  between songs). The 0.4.6 checks that passed all took a DAC that had just been playing; this
  is a DAC that has sat idle. Now the first stream after a take stays muted **500 ms**
  (`UsbDriver.COLD_SETTLE_MS`) before the level, not 150 ms; rate changes keep 150 ms. Costs a
  third of a second at the first Play. The driver's note says how long it was muted ("playing
  44.1 kHz, … (muted 500 ms first)").
- **M21, "No Output" with headphones in, always, also after a replug with the app open.** A
  replug should have fixed a stale saved jack, so either FiiO's `type` no longer reads as a
  number (anything else read as 0, "No Output") or its broadcast no longer reaches the app (a
  FiiO update or mode?). Only a whole number now counts (`OutputNames.fiioJackOf`, tested);
  anything else is ignored. Debug's **FiiO jack** row adds what FiiO last sent, with the time and
  every extra, or "nothing from FiiO since the app started", which tells the two apart.
- **On the emulator** (release build, installed over 0.7.2): plays; a faked FiiO broadcast with
  `type=4.4mm` shows in the row and is ignored, `type=8` gives "type 8 → 4.4mm". The row is read
  when Debug opens, so reopen it after a plug or unplug.

2026-11-02, 0.7.2 (released as pre-release [`v0.7.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.7.2), "AudioFool 0.7.2", versionCode 37, the same day): **no molded lip at the bottom of the round buttons**
(the user, with an S24 screenshot: "a small fill at the bottom of these buttons"). It was the
bottom inset layer of the desktop's `shadow.controlButton` (`inset 0 -3px 0`) and
`shadow.playButton` (`-4px`). The desktop's token files stay unchanged; `RoundButton` leaves out
every inset layer with a negative y offset, keeping the top highlight and the drop shadow. My call,
open to change: the mini player's three buttons go with it, since they are the same
`RoundButton` and would otherwise no longer match Now Playing. ThemeLab: 100 pictures changed,
every one that shows the mini player or Now Playing (both phones, both themes); compared zoomed
before and after. The token sheet still draws the desktop's tokens whole.

2026-11-02, 0.7.1 (released as pre-release [`v0.7.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.7.1), "AudioFool 0.7.1", versionCode 36, the same day): **Now Playing's output readout higher on the S24**
(the user: "awkwardly close to the bottom of the screen"). `readoutLift` (0.17 of the spare
height, up to 20 dp, never more than `controlsLift`) is taken out of the gap between the controls
and the readout and put under the readout, so the readout rises 20 dp on the S24 and the six
buttons don't move (the user tuned them in 0.2.4–0.2.6). No spare height on the M21, so nothing
changes there: every M21 picture is pixel-identical; only the S24's Now Playing pictures changed
(14, both themes). My call, open to change: 20 dp ("a little", as before); the gap over the
readout is now 36 dp + the controls' 8 dp padding. Emulator: the readout sits well clear of the
gesture bar.

2026-11-02, 0.7.1 (released as pre-release [`v0.7.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.7.1), "AudioFool 0.7.1", versionCode 36, the same day): **the logo menu in alphabetical order, with the
version at the foot** (the user's request). Rescan Library, Settings, Statistics, Theme; then
"Version 0.7.0", from `BuildConfig.VERSION_NAME`. My calls, open to change: the version row is
information only, styled as the cover menu's resolution (label `text.muted`, value
`text.secondary`, a tap does nothing), with no divider above it; ThemeLab passes a fixed "0.7.0"
(`ArtistsScreen(version = …)`) so a version bump doesn't change the pictures. Only the four menu
pictures changed. Emulator (release build): the rows read in that order with "0.7.0"; Version
does nothing, and Rescan Library, Settings and Statistics each do what they did.

2026-11-02, 0.7.0 (released as pre-release [`v0.7.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.7.0), "AudioFool 0.7.0", versionCode 35, the same day): **a rescan you start shows its progress and its end**
(the user's request: "some sort of progress tracker so I know when it's done"). Before, a rescan
that found nothing showed nothing at all. The user chose header text (asked as short options, over
a bar under the header or a toast): the ARTISTS header and Settings' MUSIC FOLDERS header (left of
the refresh button) say "Checking for changes…", then "Reading tags: N of M" if files changed,
then for 4 s "Up to date · 3 new, 1 updated, 2 removed" ("no changes" when none, "· 1 folder
unavailable" when a folder can't be reached). Only rescans the user starts (Rescan Library,
Settings' refresh) show the checking and the end; the scan at start and a card mounting show
only "Reading tags" while reading, as before, so the start screen doesn't flash a note. My calls,
open to change: "new" is a file not shown before, "updated" a re-read one that was, "removed" a
shown one now gone (tracks of unticked folders count as neither, so unticking isn't "removed");
a rescan the user asked for that is replaced by another scan (a card mounted meanwhile) passes
its ask to the next. `RescanOutcome` in core (5 tests); `LibraryRepository.rescan(asked = true)`;
`scanHeaderText` / `ScanNote` in `LibraryScreens.kt`. `PanelHeader` now measures its label first
(then a spacer), so a long note ellipsizes instead of pushing the label out; every existing
ThemeLab picture is pixel-identical. New pictures: `artists-rescan-checking`,
`artists-rescan-done` (a long worst case), `settings-rescan-done`. Emulator (release build):
Rescan Library showed "Checking for changes…", then "Up to date · no changes" for about 4 s, then
nothing; with a FLAC copied in, "Up to date · 1 new"; with two removed, "Up to date · 2 removed".
Settings' refresh wasn't tapped on the emulator (same code path; ThemeLab shows its header).

2026-11-02, 0.6.0 (released as a pre-release the same day): **the readout gives the bit depth before the sample
rate** (the user's call): "Shanling UA2 Plus · 24-Bit · 96 kHz · Exclusive", as the quality line
over the seekbar has them. It is one line, so Settings' Bit-Perfect row changes with Now
Playing's. DoP keeps its words after the rate ("· 176.4 kHz · DSD over PCM · Exclusive"): it isn't
a depth. Only the eight ThemeLab pictures with a depth in the readout changed (BP on, both
screens).

2026-11-02, 0.6.0 (released as a pre-release the same day): **Now Playing's cover menu and Analyze** (the user's
request). A long press on the cover opens a menu at the finger: the cover's resolution (not
tappable), then Analyze. Choices (the user's, asked as short options): Analyze is **its own
screen** (not a sheet over Now Playing), and shows **the spectrogram and the opinion** as the
desktop does. Ported from `AudioFool.Core/Analysis` with their tests: `Fft`, `SpectrumScale`,
`SpectrumAccumulator` (+ `SpectrumAnalysis`), `QualityOpinion` (+ `QualityClaim`, `Verdict`,
`Finding`, `QualityFlag`, `Opinion`), 44 tests in `core/.../analysis/`; the desktop's
`AnalysisSampling` and its test are left out (the library-wide Quality Check), and so are the
window's clear buttons. `TrackAnalyzer` (BASS, in the app) follows `WaveformReader` and lets go
of a file on an ejecting card (`AudioFoolApp`'s `onEjecting`). The resolution reads "1200 × 1200"
like the desktop's art viewer. My calls, open to change: the menu's look is the logo menu's
(shared `MenuSurface` / `MenuRow`; the logo menu's pictures are unchanged); the info row's label
is `text.muted`; the menu closes when the song changes; the time axis's ticks are at least a
second apart (the desktop's NiceStep gave "0:00 0:00 0:01" on a 1 s file); the picture is 0.36
of the screen height (300 dp on the S24, 240 on the M21). New tokens: `artMenu.*`, `analysis.*`
in `mobile-tokens.json`; the desktop files are unchanged. On the emulator: the menu at the finger
("No cover" on the coverless test FLAC, "600 × 600" on the sample MP3), Analyze on the 60 s
pink-noise FLAC (done in under half a second, its quiet dip showing, "Consistent with FLAC ·
24-bit · 44.1 kHz"), the MP3 ("Can't tell": a test tone) and a DFF (axes to 88 kHz, "Read as
176.4 kHz PCM").

2026-10-30, after 0.5.1: **the docs slimmed** (the user's call). The decisions for 0.2.6 and
older and the session notes moved unchanged to [`progress-archive.md`](progress-archive.md), with
HANDOFF's history (the 0.2.x changes, "where things stood after session 2–5"). HANDOFF keeps the
current state, the build loop and the traps (526 → 421 lines); this file keeps the decisions
from 0.3.0 on, session 1's, and both test lists whole (1,859 → about 950 lines).

2026-10-30: **the test lists sorted** (the user's call). Of the 91 unticked items, the ones that
recorded a failure later fixed and confirmed (0.3.0 to 0.4.7's driver results), the ones a later
build answered (the S24's mixers and 44.1 kHz, the DAC's name in the readout, the M21's FiiO
bypass, first scans, Rescan), and the ones whose feature changed (the mini player preview, the
pre-driver "Rate Matched" readouts, plugging in moving the music to the DAC: it pauses since
0.4.4) are dropped. What is left is grouped by subject: 17 open on the S24 and 11 on the M21,
plus a "probably fine from daily use" group per phone (8 and 3) for the user to tick with one
word. The old per-version lists, with every result, are in `progress-archive.md`.

0.5.1 (2026-10-30), released as pre-release [`v0.5.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.5.1) ("AudioFool 0.5.1", versionCode 33): **a silent track keeps Android from stopping the app with
BP on.** 0.5.0's Debug on the S24 (the user): still a stutter at app switches; the longest gap
1006 ms, of which **the app stopped 1005 ms** (the heartbeat thread, which only sleeps, didn't
run either), a send to the DAC 7 ms, samples 1 ms. So the whole process is stopped for about a
second at the switch, though the media service is in the foreground. With BP off it never
stuttered, though an `AudioTrack` holds only about half a second: the difference is that with
BP on no `AudioTrack` plays, so to Android (and Samsung's power management, which spares apps
playing audio) the app isn't playing anything. Now `SilentTrack` plays alongside the driver: a
static `AudioTrack` looping 0.1 s of zeros (48 kHz, 16-bit stereo, media attributes), started
and paused with `UsbOutput` and paused when it's released. Only zeros, so nothing can be heard
wherever Android routes it, and static, so it costs the app no work. Debug's driver row says
"silent track: playing / paused" (or why it couldn't open). Emulator: a check build that started
it at launch showed in `dumpsys audio` as an `AudioTrack`, `state:started`, `mutedState:none`;
the shared path still runs one `AudioTrack` only, and none when idle. The 0.5.0 diagnostics stay
until the S24 confirms. If it still stutters with the silent track playing, the next look is
Samsung's battery setting for the app (Unrestricted).

0.5.0 (2026-10-28), released as pre-release [`v0.5.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.5.0) ("AudioFool 0.5.0", versionCode 32): **Rescan Library in the logo menu** (the user's request), a
fourth row under Statistics. It runs the same rescan as the refresh button in Settings' Music
folders and closes the menu; the scan runs in the background as before. Spec 4.1 updated; the
menu's four screenshots re-recorded (S24 and M21, Light and Dark: the row fits the menu's
width). Emulator: a FLAC copied in and then removed, each followed by Rescan Library from the
menu: Statistics went 832 → 833 → 832 tracks. A new feature, so 0.5.0 rather than 0.4.10;
0.4.10 was built but never published, and its diagnostics ride along:

**Finding where the stalls at an app switch come from.**
0.4.9 on the S24 (the user): 5 gaps from USB refills late, 0 from samples late; the longest
gap **1288 ms**, priority -19. No pop at pause, seek or skip; gapless works. So the samples
were always there and the thread was never demoted: the libusb event thread simply didn't run
for over a second, and no amount sent ahead covers that without slowing every pause and seek.
Three things can stop it that long: **the whole app stopped** (a freezer, Samsung's power
management), **a resubmit held up in the kernel** (usbfs takes the device's lock for a submit,
and another request to the DAC holds it; Android's control requests here time out at 1000
ms), or **waiting for the ring's lock**. Diagnostics only, no behaviour change: a heartbeat
thread at the same priority that only sleeps 5 ms, and the longest resubmit and lock wait.
Debug's driver row gets a second line, "longest gap N ms: the app stopped N ms, a send to the
DAC N ms, waiting for samples N ms", and the stop note carries the same. The fix follows from
which of the three matches the gap. Emulator: starts and plays as before (no DAC there, so the
new line can't show).

0.4.9 (2026-10-28), released as pre-release [`v0.4.9`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.9) ("AudioFool 0.4.9", versionCode 31): **less stutter at an app switch with BP on.** The user,
on 0.4.8: the music still stutters a little when going home or to any other app, only with BP
on ("not as bad as before", i.e. than 0.4.1). The Debug numbers weren't read, so both ways the
driver can run short got more room: **128 ms sent ahead to the DAC** (16 transfers of 8 ms; 64
since 0.4.2), the cause 0.4.2 found; and **a second of samples in the ring** (half a second
before), in case it's the output thread. A pause or seek waits for what was sent ahead before
its fade is heard, so it now takes about 150 ms instead of 85. Debug's driver row starts with
a plain line, "gaps since this stream started: N from USB refills late, N from samples late",
to say which one if it still stutters. Emulator: the shared output unchanged (the driver can't
run there).

0.4.8 (2026-10-28), released as pre-release [`v0.4.8`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.8) ("AudioFool 0.4.8", versionCode 30): **paused and out of sight, the DAC goes back at once.**
0.4.7 on the S24: a swipe from recents while paused still left the DAC silent (YouTube silent
after waiting), and opening AudioFool brought it back: so the app was ended at the swipe, still
holding the DAC, and the start-up repair fixed it. Samsung ends the app the moment it is swiped,
before `onTaskRemoved`'s give-back can run. The user's call (of: this; leave it, with the repair
at the next start; a second watcher process): **when AudioFool leaves the screen (home,
recents, screen off) while paused with the DAC held, it is given back at once**
(`MainActivity.onStop` → `Player.letGoOfDacNow`), so a swipe finds it Android's already. Play
after coming back takes it again (muted, no pop), and Android's media volume goes to 1 as at
every give-back. Paused from the notification or a headset while in another app keeps the
minute's wait. Emulator: play, pause, home, back and play again unchanged with no DAC.
**On the S24 (the user, 2026-10-28): all four checks pass**: after a swipe from recents YouTube
plays through the DAC; Play after home or screen off takes the DAC again in under a second; a
pause from the notification keeps the minute. With 0.4.7's results, the silent DAC after
Android ends the app is fixed.

0.4.7 (2026-10-28), released as pre-release [`v0.4.7`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.7) ("AudioFool 0.4.7", versionCode 29): **the DAC no longer goes silent when Android ends the app
while the driver holds it.** The user saw it after leaving AudioFool paused in the background
with BP on. The cause: at a pause the service dropped out of the foreground straight away, so
Android stopped or froze the app before the minute's give-back ran, and later ended it while it
still held the DAC. Ending the app releases the interfaces but leaves them with no driver (Linux
doesn't bind Android's again), and Android goes on writing to its old sound card: silence until
a replug. Two changes (the user approved the first):
- **The service stays in the foreground while the driver holds the DAC**, paused up to the
  minute before it is given back; the notification can't be swiped away for that minute, and
  can again once the DAC is Android's. **Swiped from recents while paused**, the DAC is given
  back at once, then the service ends (`Player.holdingDac`, `letGoOfDacNow`;
  `PlaybackService.stopWhenDacFree`).
- **At the app's start, a DAC left held is given back** (`UsbDriver.repairIfLeftHeld`, Android
  14+ only, so never on the M21): a plugged DAC the app has permission for whose audio interfaces
  have no kernel driver (`libusb_kernel_driver_active`, new `UsbStream.kernelDriverActive`) is
  claimed, put back to 0 dB and unmuted with Android's media volume lowered to 1, and reset, as
  every give-back is. Covers whatever else ends the app holding it (a crash, Android's memory
  killer, a force stop, installing a build over it). Nothing is stored for it. The Debug
  driver row says "found left held …" and then "given back (left held when Android ended the
  app)".
- Checked on the emulator only (no USB there): all tests and screenshots pass; with no DAC the
  start check does nothing and pause/notification behave as before (foreground while playing,
  not when paused).

2026-10-28, after 0.4.6 on the S24: **the driver plays clean** (no pop, sound after a pause,
volume from the user only, BP off and plugging in pausing). Spec §6.2's "S24 + USB DAC" row now
describes the driver (the plan said the spec would change once it did). Still open: a DSD file
through it, notifications while it holds the DAC, the M21 check.

0.4.6 (2026-10-28), released as pre-release [`v0.4.6`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.6) ("AudioFool 0.4.6", versionCode 28): **no pop when BP takes the DAC.**
0.4.5 gives the DAC back at 0 dB, so each take found it there and set the user's level only a few
tens of ms later, after reading the clock and the volume ranges; the DAC popped loudly as it
changed from Android's stream to the driver's. Now the DAC is muted straight after it is claimed
(before anything is read), stays muted through the rate and setting change, and is unmuted
150 ms after its stream starts (which starts paused, so the DAC locks to silence first). The
same at every rate change between tracks. A DAC without a mute control is turned to the bottom
of its range instead. The give-back is unchanged (no pop reported there; a mute could stay on
across the reset and leave Android silent).

0.4.5 (2026-10-28), released as pre-release [`v0.4.5`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.5) ("AudioFool 0.4.5", versionCode 27): **from 0.4.4's report.** Samsung
never touches the DAC's own volume controls (master −51 dB, channels 0 dB, with Android at 11 of
15): it turns a USB DAC down in its own software, which Android's `getStreamVolumeDb` doesn't
show. So:
- **Given back, the DAC goes back to 0 dB** (`UsbVolume.atZeroDb`), as Android expects it, and
  **Android's media volume is first lowered to 1 if it is higher** (and again once Android has
  the DAC back, in case it restores its own). Through Android the volume can then go all the
  way up (0.4.4 left the DAC at the BP level: too quiet at full Android volume), and what plays
  next starts quiet (0.4.2's blast was the DAC at 0 dB with Android at 9 of 15). BP off still
  pauses. The level in BP is unchanged: the user's, from the keys.
- **The silence after a minute's pause** isn't explained (0 underruns, 0 transfer errors). The
  report now counts failed packets inside transfers (the host's per-packet status, which 0.4.x
  didn't look at), gives the DAC's clock and feedback count in each "stopped" line, and reads
  the volume and mute back from the DAC right after setting them.

0.4.4 (2026-10-28), released as pre-release [`v0.4.4`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.4) ("AudioFool 0.4.4", versionCode 26): **the volume from the user only,
and pauses where the volume could jump.** After 0.4.3 came in at full volume twice on the S24.
The report showed why: Samsung's media volume (9 of 15, 3 of 15) "takes 0 dB off" a USB DAC; it
turns the DAC down inside the DAC, in controls the driver didn't set. The user's calls
(2026-10-28), all three the recommended ones:
- **Where the volume starts**: the first time the driver takes the DAC after the app starts, the
  quietest step that is heard (step 1, 59 dB below the DAC's loudest); after that, where the keys
  last left it (kept while the app runs, not saved). Nothing read from Android or the DAC
  decides it (`UsbVolume.startStep`, tested). The driver sets **every** volume control: the
  level on the master, the channels' own controls opened to 0 dB, so the master alone says how
  loud. The "taken" note lists each control as found.
- **BP off while playing pauses** (with the driver holding the DAC); the user plays on when
  ready. A give-back now waits up to 8 s for Android to set the DAC up again and says whether
  it did.
- **Plugging a USB DAC or headphones in while music plays pauses it** (spec 6.1 updated). The
  driver's own give-back isn't a plug (its window is now 12 s).
- 0.4.3's `startingValue`/`stepAtOrBelow` and the Android-curve reading are gone.

0.4.3 (2026-10-27), released as pre-release [`v0.4.3`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.3) ("AudioFool 0.4.3", versionCode 25): **never louder when the DAC
changes hands.** In 0.4.2, Bit-Perfect off while playing came back far too loud on the S24: the
give-back put the DAC's own volume back to 0 dB and relied on Android's media volume (which
0.4.2 moved with the keys) to bring it down, and it didn't. Why exactly isn't known; the new rule
doesn't depend on it:
- **Giving back**: the DAC's volume stays where the keys left it (only unmuted). Android's media
  volume can only take more off, so Bit-Perfect off is never louder than on; it may be quieter,
  and then Android's volume goes up.
- **Taking**: the DAC goes down by what Android's media volume was taking off, from Android's
  own curve (`AudioManager.getStreamVolumeDb`), to the nearest step not louder
  (`UsbVolume.startingValue`, `stepAtOrBelow`, tested). 0.4.0 to 0.4.2 used a 1 dB-per-step guess
  of the curve, which was louder than Android's: the user turned −28 dB down to −55.
- **Android's media volume is no longer moved by the keys** (0.4.2's mirroring is gone).
- **The notes give both volumes in dB** at each take and give-back, and once Android has the DAC
  again, to show whether Android changes its own volume then.
- The DAC keeps its lowered volume after a give-back, also if it is later plugged in elsewhere.

0.4.2 (2026-10-27), released as pre-release [`v0.4.2`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.2) ("AudioFool 0.4.2", versionCode 24): **two problems from 0.4.1 on the
S24.**
- **Louder after a hand-back**: each take started from Android's media volume, which the volume
  keys hadn't moved (they move the DAC). Now the keys' step is kept and used again, unless
  Android's volume was changed since; and Android's media volume follows the keys while the
  driver holds the DAC (nothing hears it then), so once the DAC is Android's again it plays
  about as loud. "About": Android's curve isn't the driver's 1 dB steps.
- **A few seconds' silence on leaving the app**: with an `AudioTrack`, Android's own audio
  service did the timely part; with the driver the app refills the DAC's transfers itself, and
  only 16 ms were in flight. Now 8 transfers of 8 ms (64 ms). A cut (seek, skip) waits for what
  is in flight before its fade is heard, so it now waits about 85 ms instead of 40.
- **The report says why if it happens again**: the longest gap between refills, how many came
  after the DAC had played all in flight, and the event thread's actual priority; each stream's
  summary as it stops. The Driver row keeps 12 notes.

0.4.1 (2026-10-27), released as pre-release [`v0.4.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.1) ("AudioFool 0.4.1", versionCode 23): **two fixes from the S24's 0.4.0
results.** The driver played well (44.1 kHz, hi-res, gapless, volume keys, unplug, BP off).
- **The seek flash**: until the output stage has carried out a seek, the player gives the place
  being sought (`OutputStage.seeksDone` against `Player.seeksAsked`), not the old heard place.
  It was the gap between asking and the 5 ms fade and flush, on any output.
- **The Driver row keeps its last eight notes with times**: the report showed only the last
  give-back, so whether a minute's pause had handed the DAC back couldn't be told.

0.4.0 (2026-10-27), released as pre-release [`v0.4.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.4.0) ("AudioFool 0.4.0", versionCode 22): **true Bit-Perfect on the S24, the
driver.** The user said to start it after 0.3.1 proved the give-back. All in
`design/usb-bit-perfect.md` > "The driver (0.4.0)". In short:

- **Where**: Bit-Perfect on, a USB DAC, Android 14+, no bit-perfect mixer entry (the S24). The
  M21 and the emulator's pretend DAC keep their old ways. A track the driver can't play goes
  the mixer's way ("Rate Matched"), the DAC handed back first.
- **libusb 1.0.30** vendored unchanged in `third_party/libusb` (signature checked), built as its
  own `libusb-1.0.so` (LGPL, dynamic); credited in README. The CMake project now builds C too.
- **The output stage writes to a `PcmOutput`**: `AudioTrackOutput` (as before) or `UsbOutput`
  (the driver). Gapless joins, the 5 ms seek fade, the heard position and underruns work the
  same through both. A DAC lost mid-song pauses (`onOutputLost`); a seek while handed back is
  kept for Resume.
- **Given back** at BP off, the player stopping, a minute paused (`Player.LET_GO_OF_DAC_MS`),
  or a track it can't play: volume restored, released, reattached, reset, then it waits for
  Android to set the DAC up again; the drop and return don't pause or count as a plug.
- **Volume**: the DAC's hardware volume in 60 steps of 1 dB (0 mutes), started from Android's
  media volume; the volume keys move it through the media session (remote volume).
- **"Always open AudioFool"**: a `USB_DEVICE_ATTACHED` filter on `UsbAttachActivity`, which shows
  nothing; it lets the driver use the DAC at every plug without asking.
- **Debug**: the USB DAC panel's 0.3.x give-back tests are gone (they'd take the DAC from the
  driver); a **Driver** row shows what it does (each second: the clock's feedback, underruns,
  errors, volume), and the report carries it.
- **Not checked anywhere yet**: the emulator has no USB. Checked there: playback, skips, seeks
  (faded), pause/resume and gapless joins through `AudioTrackOutput`, unchanged; all tests
  pass (19 new core tests on the driver's rules), screenshots unchanged.

0.3.1 (2026-10-27), released as pre-release [`v0.3.1`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.3.1) ("AudioFool 0.3.1", versionCode 21): **a test of giving the DAC back.**
0.3.0's "Take it and give it back" left the DAC silent until a replug (the user, on the S24).
The user chose a test build before the driver. Debug's USB DAC panel now has two rows, each
one test: **Give it back with a USB reset** (reattach Android's driver, then `USBDEVFS_RESET`)
and **Give it back after a wait** (pause, wait 5 s for Android to close its output, then take
and give back as 0.3.0 did). Each shows the sound card Android plays to (the USB output's
address, "card=N;device=0") and the kernel's list of sound cards, if the app may read it,
before, while held and after. The reset may well not be seen as a replug (Linux usually just
rebinds the driver on a reset); the card numbers will say why either works or not. Also fixed:
a second permission answer no longer overwrites what was read with "not allowed".

0.3.0 (2026-10-27), released as pre-release [`v0.3.0`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.3.0) ("AudioFool 0.3.0", versionCode 20): **true Bit-Perfect on the S24, step 1 (look only)**.

- **What it takes** is written up in `design/usb-bit-perfect.md`: the app drives the DAC itself
  over USB (as USB Audio Player Pro does), since the S24 offers no bit-perfect mixer entry and
  no 44.1 kHz. The user chose (2026-10-27): **libusb**, vendored unchanged (LGPL-2.1, its own
  `.so`); **volume** by the DAC's own hardware volume, else the app's software volume with
  "Exclusive" only at 100%; **hand the DAC back** to Android about a minute after a pause and
  at once on BP off or stop; and **a look-only build first**, so the driver is built against
  the user's real DAC. libusb is not in yet (it comes with the driver).
- **Statistics > Debug > USB DAC** (new panel): the DAC's name and numbers; **Read the DAC**
  (asks Android once from a tap, not at every plug: the manifest's "always" filter comes with
  the driver) shows its descriptors parsed; **Take it and give it back** claims the audio
  interfaces with force (Android's own driver lets go), asks the UAC2 clock for its rates and
  the feature unit for its volume range (class requests to an interface need it claimed), then
  releases them and binds Android's driver again with `USBDEVFS_CONNECT` (`usbdac_jni.cpp`, new
  small library `audiofoolusb`), timing both changes as Android sees them. It pauses the music
  first. **Send the report** saves `Download/AudioFool-USB-DAC.txt` and opens the share sheet
  (the descriptors in words, the test's results, the raw bytes in hex).
- **Core:** `core/.../usbaudio/UsbAudioDescriptors.kt` (new): UAC1 and UAC2 descriptors
  (clocks, feature units, terminals, each playback setting's format, rates and endpoints),
  UAC2 RANGE replies (`UacRanges`), the report's lines (`UsbAudioReport`). New, with tests
  built from the specs (`UsbAudioDescriptorsTest`, 11); the user's own DAC's bytes join them.
- **Manifest:** `android.hardware.usb.host`, not required (the M21 doesn't need it).
- **Checked:** `:core:test`, `:app:testDebugUnitTest`, `:app:verifyRoborazziDebug` (no picture
  changed: ThemeLab draws Debug without the panel), `:app:assembleRelease`. On the emulator
  (no USB): the library loads, the panel says "none plugged in", a tap says "no USB DAC
  plugged in". Everything with a DAC is on the S24 list.

Decisions for 0.2.6 and older (0.2.x, 0.1.x and sessions 2–5) are in
[`progress-archive.md`](progress-archive.md), newest first. Session 1's still stand:

- New repo `C:\AudioFool-Android` (GitHub `mpaulrenlund/AudioFool-Android`); the desktop repo is untouched.
- BASS for decoding, AudioFool's own `AudioTrack` output stage, and a media session for the system controls.
- All-files access with plain folder paths. Music on internal storage and the SD card; about 26,000 tracks.
- Desktop colour token files copied unchanged; mobile sizes and mobile-only colours in `mobile-tokens.json`.
- Last.fm reuses the desktop's API key, entered in the app, never committed.
- Version 1 includes lock screen and notification controls, headset buttons, gapless, DSD, Last.fm, resume, and a library cache. Playlists are not in version 1.
- **No USB connection to either device** (the user's call, 2026-10-24). Both the S24 and the M21 are tested through GitHub pre-release APKs that the user installs and reports back on. The emulator covers what it can before each hand-over; what only a real device can show goes on the lists below.
- **One signing key from the start** (2026-10-24): every APK the user gets, test builds included, is signed with the same release keystore, kept outside the repo, so each build installs over the last without wiping the cache or settings.
- Ask before big choices only (new dependencies, spec changes, stored data, releases).
- **The repo is public** (the user's call, 2026-10-24; private from 2026-11-05, see 0.9.0 above; **public again since 2026-11-12**, the user's call, once no APK on GitHub carried the Last.fm key: see 0.18.1's decision; the releases list then read without signing in). This PC pushes and releases as `marcusrenlund`, a collaborator with write access. Session 3 checks BASS's terms for shipping its libraries in a public repo.

## To test on the S24

Sorted on 2026-10-30, after 0.5.1. Only what is still open is here; the per-version lists with
every result up to 0.5.1 are in [`progress-archive.md`](progress-archive.md). A new build adds
its own section at the top, as before. (From …) says which build first asked.

### The Shanling Q2's plays (from 0.34.0)

- [ ] A song played on the Q2 with its Wi-Fi on: about five minutes after it ends, Listening History opened on
  the phone has it in Recently Played, ending "· Q2". The phone's own songs still end "· Phone".

### Centred figure cards (from 0.33.5)

- [ ] Listening History on **All**, and a year from the Year menu: the TOTALS numbers centred, none cut off with "…".
- [ ] Library Statistics: the LIBRARY and LISTENING numbers centred and fitting.

### Calls (from 0.33.4)

- [ ] Music playing, a call rings, another song tapped meanwhile: after the call the first song carries on and
  Next goes to its album's next song.
- [ ] Headphones or the DAC unplugged during a call: the music stays paused after it, with Bit-Perfect on and
  off. Left plugged in: it carries on.
- [ ] A Bluetooth headset kept on through a call: the music carries on after it.

### Why it pauses through the USB DAC (from 0.33.3)

- [ ] Play through the USB DAC as usual. When the music stops by itself: Debug's **Pauses** (top lines)
  and **App ended**. If the sound goes while the app still shows it playing: the USB DAC panel's
  **Driver** row, before anything is pressed. With Bit-Perfect on or off, in the pocket or in use?
- [ ] A call while music plays: it pauses and carries on after. Paused by hand during the call: it stays paused.

### No 2025 slot in Listening History (from 0.33.2)

- [ ] The row is 1W · 1M · 3M · YTD · All · Year⌄. Pick **2025** from the menu: the Year slot reads
  "2025" in the chosen look, and the menu checks it. Tap **YTD**: the slot reads "Year" again.

### The first sync's stutter (from 0.33.1)

- [ ] Listening History works as in 0.33.0 (periods, the Year menu). A song that ends while the page
  is open shows in Recently Played about half a second after it's recorded.
- [ ] If the phone hasn't synced the Spotify history yet (or after a reinstall): Listening History
  open during that first sync, and playback, don't stall.

### Listening History's Year menu (from 0.33.0)

- [ ] **After the first sync with the Spotify history** (92 new month files): open Listening History.
  It shows at once and switches periods without a stall. The sync line may read "Syncing with
  GitHub…" for longer than usual the first time.
- [ ] Tap **Year⌄** after All: a menu of the years with a play, newest first (2026 back to 2019).
  Pick 2021: the slot reads "2021" in the chosen look, no other slot looks chosen, and TOTALS and
  the top lists show 2021. RECENTLY PLAYED doesn't change.
- [ ] Open the menu again: 2021 is checked. Tap **YTD**: the slot reads "Year" again.
- [ ] Both themes: the menu looks like the logo menu; tapping outside it or system back closes it.

### Back from Now Playing (from 0.32.0)

- [ ] **Start a song from Search**, then swipe back from Now Playing: the song's album (scrolled to
  the song, which is marked), then that artist's albums, then Artists. Search isn't on the way.
- [ ] The same from a **playlist** (Liked Songs) left on the PLAYLISTS tab: the last back shows
  the ARTISTS tab. And from the **two shuffle buttons**, and from the **notification**.
- [ ] Let a song play into **the next album**, then swipe back: that new album. Hold the swipe
  halfway: the album shows behind Now Playing.
- [ ] From an album the usual way (Artists, an artist, an album, a song): back returns to that album
  where it was scrolled. Lyrics, Genius and the EQ still come back to Now Playing first.

### Light contrast on the window (from 0.31.0; UI/UX finding 4)

- [ ] **In Light, Now Playing** in daylight: the artist's name and the seekbar's played part are a
  darker shade of the cover's colour than Play/Pause, and read easily on the grey; the times and
  the readout line too. A song with a light, bright cover (yellow, pale blue) is the case to try.
- [ ] **In Light, Lyrics** with timed lyrics: the line being sung stands out; the lines sung are
  still clearly greyed.
- [ ] **Dark** looks exactly as before.

### The quick cleanup, with R8 (from 0.30.2)

R8 shrinks the release build from 0.30.2 on: something that works on the emulator can still
break where only the phone goes. A crash here: ask for the time, and read it with
`dist/mapping-<version>.txt`.
- [ ] **Through the USB DAC with Bit-Perfect on** (the S24's own driver, C++ over JNI): a FLAC
  24/96 and a DSD song play, the readout as before; the volume keys.
- [ ] **Play On** to the soundbar: the list finds it, a song plays, Next works.
- [ ] **Edit Tags**: save a change to a song; it shows in the lists.
- [ ] Genius with YouTube's comments, Lyrics, Listening History's sync: each loads as before.
- [ ] **The update pop-up** for the build after this: Version › Update downloads and installs.
- [ ] After the update: the queue reopens where it was (the resume file no longer keeps Repeat);
  History Sync and the YouTube key still set up.
- [ ] The equalizer: move a slider, leave the screen at once, close the app from recents, open it:
  the change is kept.
- [ ] Settings: untick a music folder and tick it again: the library shows its music again, no
  stall.

### The code review's fixes (from 0.30.1)

- [ ] **Artists' letter strip right after opening the app** (while the library is checked): hold a
  finger on it, slide, lift. The bubble goes when the finger lifts; no crash.
- [ ] **Scrub into the next song**: near a song's end, drag the seekbar and hold until the next
  song starts. The bar shows the new song; letting go doesn't jump.
- [ ] History Sync and the YouTube key still set up after the update.

### YouTube comments on the Genius screen (from 0.30.0)

- [ ] **History Sync still set up** after the update (its token's encryption moved to shared code).
- [ ] **Settings › YouTube › Set Up**: **Turn On the API** and **New Key** open Google Cloud; make
  a project, turn on the YouTube Data API v3, make an API key (free), paste it, **Save**:
  "Checking…", then "Set up: Genius shows YouTube comments." A key typed wrong
  says why over the field and isn't kept.
- [ ] **Genius on a song** (tap the title): after Genius's sections, **YOUTUBE COMMENTS**: 20
  comments, most likes first, each with its author, date and likes; does it read like Genius's
  COMMENTS? Any odd codes in the text (`&#39;`), emoji or line breaks gone wrong?
- [ ] **Open on YouTube** opens the right video (the official one?) in YouTube.
- [ ] Before a key: the hint; a tap opens Settings; with the key saved, Back shows the comments.
- [ ] A song Genius has no video for: no YouTube panel. Opening the same song again is instant.

### Genius on a tap of the title (from 0.29.1)

- [ ] **Tap the song's title**: the Genius screen; Back returns to Now Playing. A sideways swipe on
  it skips and doesn't open Genius.

### Now Playing's EQ and Lyrics buttons; Genius on the title (from 0.29.0)

- [ ] Now Playing: the heart over **Lyrics** at the left, Shuffle over **EQ** at the right; the
  heart's and Shuffle's tops level with Play/Pause's top, Lyrics' and EQ's bottoms with its bottom.
- [ ] **EQ** opens the Equalizer screen; its letters grey while the EQ is off, the cover's colour
  while it's on. The cover menu has no Equalizer row any more.
- [ ] **Lyrics** opens the Lyrics screen.
- [ ] **Long-press the song's title**: a buzz, then the Genius screen. A tap on it does nothing; a
  sideways swipe on it skips. (After 0.29.0: a **tap** opens Genius, no long-press.) No brain button beside the artist and album, which now run wider.

### The built-in equalizer (from 0.28.0)

- [ ] Now Playing › tap the cover: an **Equalizer** row after Edit Tags, "Off" at its right (from
  0.29.0: the **EQ** button under Shuffle instead). A tap opens the Equalizer screen on **Marcus
  Bass Boost**, your four Peace presets in its menu.
- [ ] Tap **Off** → On: the bass boost is heard (the speaker, then headphones), within about half a
  second; the readout under the controls ends in "· EQ". Off again: the sound as before.
- [ ] Drag a slider up and down, through 0 dB, while a song plays: it follows the finger, the curve
  moves with it, **no clicks or pops** while dragging; "Edited" appears after the name.
- [ ] The preamp's − and + (hold one: it repeats); **Prevent Clipping** sets the preamp so the curve
  peaks at 0 dB; **Flatten**; **Save** (Edited goes).
- [ ] Tap a frequency under a slider: the band's box (Frequency, Gain, Q with − and +) changes that
  band and the sound.
- [ ] Save As…, Rename…, Delete… (asks first); **Import…** an AutoEq `.txt` or a `.peace` (from Google
  Drive or Downloads); **Export…** a preset and open it in Peace on the PC.
- [ ] With the **USB DAC and Bit-Perfect on** (the S24's own driver): the EQ heard, the readout
  "… · Exclusive · EQ"; a DSD file as DoP still plays clean (no hiss) and its readout has no "EQ".
- [ ] A gapless album with the EQ on: no click at the joins. A 24/192 song: no stutter.
- [ ] Close the app and start it again: still on, with the same preset and edits.
- [ ] If Wavelet is on too, both EQs apply: turn one off.

### Play On: Google Cast to the soundbar (from 0.26.0)

- [ ] Now Playing › tap the cover: a **Play On** row after Edit Tags, "This Phone" at its right.
  The first tap: Android asks to let AudioFool reach devices on the local network. Allow.
- [ ] The list: This Phone (checked) and the soundbar under its Google Home name ("Living Room").
  Nothing found within a few seconds: say what the list showed.
- [ ] Choose it: the music moves to the soundbar from the same spot, the readout says
  "Living Room · Google Cast". Play/Pause, Next, Previous and the seekbar work it; so do the lock
  screen and the notification.
- [ ] Each kind of song plays there: a FLAC (16/44 and 24/96), an MP3, an AAC .m4a, an ALAC .m4a,
  a 24/192 FLAC (sent at 96 kHz), a DSD. Statistics › Debug › Opened says how each went.
- [ ] A song ends: the next plays on its own (a short gap is expected).
- [ ] Pause with the soundbar's own remote or Google Home: the phone shows paused.
- [ ] Screen off for a whole album: it keeps going.
- [ ] (0.26.1) Screen off, 20 minutes or more: no pause and no skip (0.26.0 paused or skipped after a
  few minutes). If it still happens, plug the S24 in and say so: its log says what the soundbar did.
- [ ] Play On › This Phone: the song goes on here from where it was.
- [ ] Switch the soundbar off while casting: within a minute (0.26.1; at once in 0.26.0) the phone
  takes the song back, paused.
- [ ] (0.27.0) While casting, the volume keys turn the soundbar up and down, 5 % a press, with
  Android's volume slider showing it: in AudioFool, on the home screen or in another app, and with
  the screen locked. Change it with the soundbar's remote: the slider follows. Play On › This
  Phone: the keys are the phone's own volume again.

### Listening History on the record; History Sync (from 0.25.0)

- [x] Settings › History Sync › Set Up: paste the repository (`mpaulrenlund/audiofool-listens`) and a
  fine-grained token for it (Contents: read and write; the desktop's can be reused, or make one with
  New Token). Save and Sync: "Last synced at …" and the repository under it.
- [ ] Listening History: the desktop's plays and the Last.fm history are there (All: about 13,000
  plays from Dec 2025); 1W · 1M · 3M · YTD · 2025 · All each change the totals and lists.
- [x] Play a song for over a minute, then open Listening History: it is at the top of RECENTLY
  PLAYED with "· Phone". On the desktop, open Listening History: the same play is there. (2026-12-02: Casiopea, in the repo and on the desktop)
- [ ] Skip a song after 20 s: no play, but Minutes goes up.
- [ ] Swipe the app away mid-song after a minute: reopened, the play is kept (saved every 30 s).
- [ ] A wrong token: the reason in plain words; Stop Syncing forgets it.
- [ ] Last.fm's panel is gone from Settings. Nothing on the phone scrobbles any more.

### Audio path; the track count's grey (from 0.24.1)

- [ ] Now Playing: the track count "3 / 10" is now the same grey as the quality line beside it, in
  both themes. Does it read as one line now?
- [ ] A tap on the line at the bottom of Now Playing ("Speaker · 48 kHz") opens the Audio Path panel
  over the cover; back, or a tap outside it, closes it. Does the press feel right on the small line?
- [ ] On the speaker, a 16/44.1 FLAC: "44.1 kHz → Android → 48 kHz" and "Android resamples it to 48
  kHz." (as in your Poweramp screenshot). The Decoder line names BASSFLAC.
- [ ] With the USB DAC and Bit-Perfect on: Output "AudioFool's own USB driver", Volume "The DAC's own
  volume", Device the DAC's name and "straight to the DAC", and the bit-perfect sentence. Switch
  Bit-Perfect off with the panel open: it changes to the shared output.
- [ ] Over Bluetooth: "Then the Bluetooth codec (Android doesn't say which)".
- [ ] Leave it open into the next song: it follows. Do the words read clearly? Anything you'd add from
  Poweramp's?

### Wavelet (from 0.24.0)

- [ ] Wavelet's experimental session detection and legacy mode off: play in AudioFool with
  Bit-Perfect off (speaker, Bluetooth, or the USB DAC); Wavelet shows AudioFool and its EQ is heard
  (an AutoEq profile or a big bass boost makes it obvious).
- [ ] Play an album that changes format mid-queue (16/44.1 then 24/96): the EQ stays on after the
  change, with no extra click.
- [ ] Pause a minute and play on: still EQ'd. Let the queue end and press Play: still EQ'd.
- [ ] Bit-Perfect on with the USB DAC: the EQ is not heard (the driver plays), and the readout says
  "Exclusive" as before.
- [ ] If Samsung's own equalizer (Sound quality and effects) is set to anything but Normal, it may
  now apply to AudioFool too; Wavelet's docs say the two can clash. Say if anything sounds doubled.

### Analyze from the quality line (from 0.23.4)

- [ ] Now Playing: no Analyze button; Genius and Lyrics at the right of the names, a long artist
  or album name showing more before the "…".
- [ ] A tap on the quality line ("FLAC · … kbps · …") opens Analyze on the song; back returns.
  A tap on the track count "3 / 10" does nothing. Easy to hit without catching the seekbar.

### The UI/UX review's quick wins: #1, #2, #6, #7, #8 (from 0.23.3)

- [ ] Settings → Playback: the Bit-Perfect chip says "Off", then "On" after a tap (and the cover
  menu's tick agrees); the chip doesn't change size. With a USB DAC the readout under the label
  still reads in full.
- [ ] Cold start three times (swipe AudioFool away from recents, then open it): Artists never says
  "No music yet" on the way in; "Loading the library…" may show for a moment.
- [ ] Search for something that isn't there: "No matches" / "Nothing in the library matches.". The
  keyboard's Search key puts the keyboard away; the × empties the field and keeps (or brings back)
  the keyboard, ready to type.
- [ ] Settings → Last.fm (only if you're willing to sign in again, or while not connected): Connect's
  form shows its Connect faded until the fields are filled in; a tap into a field shows the whole box
  with a little space above the keyboard.
- [ ] With airplane mode on, Genius and Lyrics say "No internet connection. Tap to try again.",
  not Java's text; with it off again, a tap loads them. On a Wi-Fi that wants a sign-in page first
  (a hotel, a café): "Couldn't make a secure connection to Genius." or similar.

### The smaller title (from 0.23.2)

- [ ] Now Playing: the title is smaller (18), one line, and a long one shows more before the "…";
  it still reads comfortably. Nothing overlaps; the names, buttons, quality line and seekbar sit a
  little higher, the controls where they were.

### The buttons beside the names; only the cover moves (from 0.23.1)

- [ ] Now Playing: Analyze, Genius and Lyrics sit at the right of the artist and album names, the
  title above still the full width. A long artist or album name ends in "…" before the buttons.
- [ ] Swipe the cover or the names sideways: only the cover slides and fades; the title, names and
  buttons stay still and change when the song does. A short swipe springs the cover back.
- [ ] The quality line and seekbar are back where they were before 0.23.0.

### Analyze, Genius and Lyrics as buttons (from 0.23.0)

- [ ] Now Playing: three small round buttons right above the quality line, at the right, Analyze
  (magnifier), Genius (brain), Lyrics (notes and page). Each opens its screen; back returns. The
  icons read as what they are, in Light and Dark. Easy to hit with a thumb without pressing the
  one next to it.
- [ ] A tap on the cover: the menu has Resolution, Bit-Perfect, Edit Tags, Theme and the version.

### No "Resampled" (from 0.22.1)

- [ ] The speaker or Bluetooth: the row under Now Playing's controls ends at the rate
  ("Speaker · 48 kHz"), no "Resampled". With the DAC and Bit-Perfect on it still ends in "Exclusive".

### Long-press the heart; Liked Songs (from 0.22.0)

- [ ] Now Playing: a long-press on the heart buzzes and opens Liked Songs; the heart doesn't
  change. Back returns to Now Playing. A tap still likes and unlikes.
- [ ] The Playlists tab and the playlist's screen say "Liked Songs", with the songs liked before.

### Playlists and the heart (from 0.21.0)

- [ ] Artists: PLAYLISTS to the right of ARTISTS; a tap shows Liked and Recently Added, a tap on
  ARTISTS or system back shows the artists again; the shuffle button only on Artists.
- [ ] Now Playing: a heart where Repeat was. A tap fills it pink; Liked then holds the song; a
  second tap empties it and takes the song out. Restart the app: the hearts are as left.
- [ ] Liked: a tap on a song plays Liked from it (Next goes to the next liked song).
- [ ] Recently Added: an album copied onto the phone this week shows, newest first. If one
  doesn't, say how it was copied (the phone may only see the files' own dates).
- [ ] Repeat was on before the update: it is off after it, and an album's last song stops.

### The Version row's update check (from 0.20.0)

- [ ] Getting 0.20.0 through 0.19.x's own pop-up, if it shows on opening: Update, Android's OK
  the first time, Update on "Update this app?"; AudioFool back on 0.20.0 with the library kept.
- [ ] Logo > Version (reads 0.20.0): "Checking for updates…", then "No new version available",
  gone after about 2 s.
- [ ] A tap on the note opens the artist under it.
- [ ] Airplane mode, Version: "Couldn't check for updates", gone after about 2 s.
- [ ] Now Playing's cover menu > Version: the same check.
- [ ] When 0.20.1 or later is out: Version offers it; Update installs it.

### The track count's size (from 0.19.1)

- [ ] Now Playing: the "3 / 12" at the left of the quality line is the same size as the quality
  text beside it, on one line. (0.19.1 is the pop-up's first offer: try its Update, below.)

### The update pop-up (from 0.19.0; shows first at the build after it)

- [ ] When the build after it is out: opening AudioFool shows "Update Available", "AudioFool
  0.x.y is available. You have …" with Update and Cancel (straight away the first time; after
  that GitHub is read at most every six hours).
- [ ] Update: "Downloading … of … MB" counts up; the first time, "Android needs your OK…", Open
  Settings, allow, come back; Android's "Update this app?", Update; AudioFool comes back on the
  new version with the library and settings kept (open it yourself if it doesn't reopen).
- [ ] On a later build, Cancel instead: that version isn't offered again.

### Last.fm with no key built in (from 0.18.1)

- [ ] If Last.fm was connected before the update: still "connected as" you after it, and songs
  still scrobble (the key saved at sign-in is kept).
- [ ] Disconnect, then Connect: only the username and password are asked for (the key stays saved).
- [ ] If Last.fm was never connected on this phone: Connect asks for the API key and shared
  secret first; paste them from your API account (last.fm/api/accounts), sign in, and it connects.

### Lyrics (from 0.18.0)

- [ ] Cover menu: "Lyrics" after Genius; it opens the screen on the song playing.
- [ ] A song with no `.lrc` file or lyrics in its tags: LRCLIB's lyrics come up (the emulator
  can't reach LRCLIB), with "Timed lyrics from LRCLIB" under them.
- [ ] The lit line keeps in step with the singing through a whole song, on the speaker and
  on wired headphones; then on Bluetooth (if it lights early there, say by about how much).
  Once on the emulator it stopped moving partway through a song until the next one started:
  if that happens, say which song, how far in, and whether the music kept playing.
- [ ] The next song starts (gapless too): the screen moves to its lyrics.
- [ ] Scroll with a finger: it stays where you put it, and about 3 s after letting go it goes
  back to the line being sung. A tap on a line plays from there.
- [ ] The screen doesn't go dark while timed lyrics play, and does once paused.
- [ ] A song with lyrics in its tags (or an `.lrc` beside it), if you have one: those are the
  ones shown, named under them.

### Edit Tags (from 0.18.0)

- [ ] Cover menu: "Edit Tags" between Bit-Perfect and Genius; it opens the screen with the
  song's tags filled in (Year as a whole date where the file has one; "09" where the file
  spells it so).
- [ ] Change a title and save while the song plays: no gap or click, Now Playing, the mini
  player, the lock screen and the notification show the new title, and the song is under it in
  Albums and Search without a rescan.
- [ ] A long Comments text (the save made on a copy): it still plays on without a gap.
- [ ] With Last.fm on, a song edited while playing scrobbles under its new tags.
- [ ] The keyboard: the box being typed in stays in sight, Save stays above the keyboard.
- [ ] System back with a change typed asks "Save your changes before closing?"; the
  predictive back animation shows only when nothing was typed.
- [ ] The edited files read the same on the desktop (copy one back to the PC).

### The output row's depth (from 0.17.2)

- [ ] With the Shanling and BP on, nothing changed: a 24-bit song still reads "Shanling UA2
  Plus · 24-Bit · … · Exclusive", a 16-bit one 16-Bit.

### Easier swipe on Now Playing's art (from 0.17.1)

- [ ] Swipe the art left and right: does it skip with a relaxed swipe now, without skipping by
  accident when you only touch it? Easier still, or too easy?
- [ ] Well into a song, swipe right: the song before (not the same one from the start).
- [ ] The Previous button: in the first 3 s, the song before; later, the same song from the start.

### The cover colour, the artist's name, the track count, Library Statistics (from 0.17.0)

- [ ] A mostly black cover with a coloured logo or outline: the controls take the logo's colour, not blue.
- [ ] A black and white album in Dark, then Light: a near-white grey on Dark, a dark grey on Light.
  Bright enough on Dark?
- [ ] A faded or sepia cover: a colour you'd expect? (If not: which album, and what colour.)
- [ ] Now Playing's artist name is the seekbar's colour. In Light with no cover (teal), easy to read?
- [ ] The track count at the left of the quality line.
- [ ] Logo menu: Library Statistics first, opening the screen titled Library Statistics.

### Repeat and Shuffle either side, and the cover full screen (from 0.16.0)

- [ ] Now Playing: Repeat at the left of Previous, Shuffle at the right of Next, level with
  Play/Pause. Easy to reach with a thumb at both sides?
- [ ] Tap the cover, then Resolution: the cover fills the screen. Pinch in on a big scan
  (a 1500 px or larger cover) and look at the detail: sharp, smooth to move, stopping at the edges?
  A double tap zooms in where you tap, another zooms out; back returns to Now Playing.
- [ ] A very big cover (3000 px or more): how long before it shows?

### The cover menu's rows (from 0.15.1)

- [ ] Tap the cover: Resolution, Analyze, Bit-Perfect, Genius, Theme and Version, and no Listening
  History, Rescan Library, Settings or Statistics (they're in the logo menu, which still has all six).

### Version opens the releases page (from 0.15.0)

- [ ] Logo menu > Version: the releases page opens in your default browser (not GitHub's app,
  if you have it), and you see the builds (that browser signed in to GitHub). Back returns to
  AudioFool. The cover menu's Version does the same.

### The mini player's buttons (from 0.15.0)

- [ ] Play something with a colourful cover and go back to a list: are the mini player's three
  icons and the ring round Play/Pause in the same colour Now Playing shows? Does the glow show
  while playing and go when paused (Dark)? A black-and-white cover keeps the theme's blue.
- [ ] Skip through an album: does the colour stay put between its songs rather than blinking?

### No glow at the top (from 0.15.0)

- [ ] **Dark theme**: the top of every screen, behind the status bar, is the plain window
  colour, with no blue (or, on Now Playing, cover-coloured) glow. Does the top look right
  without it, and does the status bar's text still read well?

### The five layout requests (from 0.14.0)

- [ ] **Artists**: the search field starts at the left and the logo is at the right; its menu
  opens under it.
- [ ] **Albums**: the shuffle button at the right of ALBUMS plays that artist shuffled and opens
  Now Playing; back returns to Albums (through the song's album since 2026-12-12).
- [ ] **Now Playing's controls**: Repeat over Shuffle at the left (44 dp, from 34), Previous,
  Play/Pause and Next centred. Previous and Next are smaller than before (60 dp, from 70) to
  make the room: do they still feel easy to hit? Are Repeat and Shuffle easy to reach with a
  thumb on the left?
- [ ] **Colour**: with a colourful cover, Previous and Next take its colour, as Play/Pause does.
- [ ] **The cover menu**: a tap on the cover opens it. Any opened by accident, while swiping
  to skip or just holding the phone?
- [ ] **Bit-Perfect in the menu**, with the DAC plugged in: the row has a check while on; a
  tap takes the check away and Bit-Perfect goes off (the music pauses, as BP off always
  did); another tap brings it back. Unplugged (the speaker, Bluetooth), the row is greyed.

### Now Playing's ideas (from 0.13.0)

- [ ] **The colour goes further**: with a colourful cover, Repeat and Shuffle when on, the
  artist's name and the faint glow at the very top are in the cover's colour too. Does the
  artist's name read well in it, on bright and dark covers?
- [ ] **Paused and playing**: paused, Play/Pause has its ring only; playing, the glow comes on.
- [ ] **Scrubbing**: drag the seekbar; the time is in a bubble over your thumb, and it stays
  inside the screen at both ends. Is it clear of your thumb?
- [ ] **Skipping**: within an album the cover no longer blinks; to another album, the old
  cover stays for a moment, then the new one. Does that moment feel right?
- [ ] **Taps**: the artist's name opens their albums, the album's name the album; back returns
  to Now Playing. Any opened by accident, while swiping to skip or just holding the phone?
- [ ] **Presses**: the round buttons lighten under your thumb, here and on the mini player.
- [ ] **Light theme**: Play/Pause has a ring in the cover's colour.

### Now Playing's cover colour (from 0.12.0)

- [ ] **A few albums with very different covers**: the seekbar's played part, the Play/Pause
  icon and the glow round it are in the cover's colour. Does the colour picked look like the
  cover's, and is it the one you'd have picked?
- [ ] **Hard covers**: a black-and-white one (should stay the usual blue), a very dark one, a
  very pale one, one with many colours. Anything hard to see against the button or the bar?
- [ ] **Skipping within an album and to another album**: no flash of blue between songs; the
  colour changes with the cover.
- [ ] **Light theme** (logo > Theme): the same covers; the colours come out darker, and
  Play/Pause has no ring or glow there, as before.

### Albums' year strip (from 0.11.0)

- [ ] An artist with more albums than fit: the year strip at the right, "’97" style, "?" at the
  foot if some albums have no year; a tap or a slide jumps to that year's first album, with a
  tick at each year and the full year in the bubble. An artist whose albums all fit: no strip,
  the rows full width.

### The Album page's track numbers (from 0.10.1)

- [ ] An album: the numbers start at the cover's left edge, left-aligned, and the titles sit
  closer to them; the playing song shows ▶ instead of its number. An album of 100+ tracks: the
  numbers fit, none cut off.

### Genius (from 0.10.0)

The emulator can't reach genius.com from this PC (Zscaler), so this is its first live run.

- [ ] Long press the cover in Now Playing > **Genius**: the song's header, "Looking up on
  Genius…", then the page (ABOUT, QUESTIONS & ANSWERS, ANNOTATIONS, CREDITS, CONNECTIONS,
  COMMENTS: whichever the song has). Try a well-known song and a "(Remastered)" one.
- [ ] How often a GENIUS row says "Couldn't load the Genius page. Genius answered HTTP 403…" or
  "Genius didn't send the … this time" (Genius's bot check refusing the phone). Tap it to try
  again.
- [ ] A song Genius doesn't have (an instrumental, a game soundtrack): "Genius has no page that
  matches this song." and CLOSEST ON GENIUS; a tap on one loads it under the same header.
- [ ] **Show 50 more** under the comments (a popular song); **Open on Genius** and a link in the
  text open the browser (or Genius's app).
- [ ] Next song while Genius is open: the screen stays on its song; back returns to Now Playing.
- [ ] Wi-Fi and mobile data off: the failure row with the reason; back on, a tap loads it.

### The shuffle button on Artists (from 0.9.0)

- [ ] The shuffle icon at the right of the ARTISTS header: a tap starts a random song and opens
  Now Playing on it; back returns to Artists (through the song's album and artist since 2026-12-12).
- [ ] Now Playing: Shuffle lit, the count "N / 8,127" (the whole library); Next jumps around the
  library.
- [ ] Shuffle off in Now Playing: the next songs follow the library's order from there.
- [ ] Close AudioFool and reopen it: the same song, paused; Next carries on shuffled.

### Listening History (from 0.8.0)

Only the phones have the Last.fm key, so this is its first run against the real Last.fm.

- [x] **Logo > Listening History**: "Listening History · <you>", then TOTALS (Scrobbles,
  Scrobbling since, Artists, Albums, Tracks) and the top lists on 12M. Do the figures and lists
  match your last.fm profile and the desktop's window? If a list comes back empty or wrong, say
  which.
- [ ] **The period switch**: 7D, 1M, 3M, 6M, 12M, All. The first time on each, "Loading…" for a
  moment; going back to one is instant.
- [ ] **Taps**: an artist opens its albums, an album its album, a song its album with the song
  highlighted and in view. Back returns to Listening History where you left it. Rows you don't
  have in the library do nothing.
- [ ] **RECENTLY PLAYED**: the song playing now says "Now playing" at the top; the times
  ("12 min ago", "Yesterday") look right.
- [ ] **From Now Playing**: hold the cover; Listening History is after Analyze, and back returns
  to Now Playing.
- [ ] **Offline** (airplane mode): "Couldn't load your listening history" with the reason; a tap
  tries again once you're back online.

### The cover menu with the logo menu's rows (from 0.7.4)

- [ ] **Long press on Now Playing's cover**: Resolution, Analyze, Rescan Library, Settings,
  Statistics, Theme, then the version. Settings and Statistics open, and back returns to Now
  Playing; Theme switches with the menu still open.

### The pop at the first Play (from 0.7.3)

- [x] **BP on, the DAC idle a while** (freshly plugged in, or the app just opened): press Play.
  No pop? The music starts about a third of a second later than before. If it still pops,
  Statistics > Debug, the USB driver row: its notes with their times.

### The round buttons (from 0.7.2)

- [ ] **No fill at the bottom** of Now Playing's six buttons or the mini player's three.

### The logo menu and Now Playing's readout (from 0.7.1)

- [ ] **The logo menu**: Rescan Library, Settings, Statistics, Theme, then "Version 0.7.1".
- [ ] **The output readout** under the controls sits higher, no longer close to the bottom edge;
  the six buttons are where they were.

### Rescan progress (from 0.7.0)

- [ ] **Logo > Rescan Library**: the ARTISTS header says "Checking for changes…", then "Up to
  date · no changes" for a few seconds. Add or delete an album first and it should name them
  ("Up to date · 12 new"). Also Settings' refresh button: the same note left of it.

### The cover menu and Analyze (from 0.6.0)

- [ ] **The long press**: on Now Playing, hold the cover. A tick, and the menu at your finger
  with the cover's resolution and Analyze. A quick sideways swipe still skips, without the menu.
- [ ] **Analyze a long hi-res FLAC and a lossy-sourced one, if you know one**: how long the
  reading takes, that playback carries on without a stutter meanwhile (with BP on through the
  DAC too), and whether the verdict matches the desktop's for the same file.

### Bit-Perfect through the driver

- [ ] **A DSD file with BP on** (from 0.4.0). A DSF or DFF: does the DAC show DSD (or DoP), and
  does it sound right, not hiss? A DSD64 file goes to the DAC as DoP at 176.4 kHz. A
  DSD128 file too, if you have one (352.8 kHz). Pausing it may click as the DAC drops out of
  DSD (a known gap).
- [ ] **A notification or a navigation prompt while the driver plays** (from 0.3.0 and 0.0.5).
  Is it heard, and where: through the DAC, the speaker, or not at all? Does the music pause,
  get quieter, or play on?
- [ ] **The USB-C 3.5 mm adapter's name** in the readout (from 0.2.5). The Shanling's own name
  already shows ("Shanling UA2 Plus · 48 kHz" on 0.4.0).
- [ ] **BP greyed on the speaker and Bluetooth** (from 0.0.5). Unplug the DAC: BP and the
  Settings chip go dim and can't be tapped. With Bluetooth connected: the same, and the readout
  names Bluetooth. Connecting Bluetooth while playing with BP on: it plays on there.

### Everyday playback

- [ ] **The lock screen and the notification** (from 0.0.4). While playing, lock the phone: the
  cover, title, artist, play/pause, previous, next and a seekbar, all working. The same in the
  shade. Paused, the notification can be swiped away; tapping it opens Now Playing.
- [ ] **Bluetooth headset buttons** (from 0.0.4). Play/pause, next and previous from the headset
  (and a watch, if you use one), also after a restart with nothing played yet: it resumes where
  you left off. Turning the headset off pauses.
- [ ] **Interruptions** (from 0.0.4 and 0.1.0). A call or the voice assistant pauses it and it
  carries on after; a navigation prompt lowers it briefly; another music app starting stops it.
- [ ] **Resume** (from 0.0.4). Seek into a song, pause, swipe the app away from recents, open it
  again: the mini player shows the song, paused, at the same place; Play carries on with the
  rest of the album.
- [ ] **Battery and heat** over an hour of playing with the screen off (from 0.0.4), with BP on
  and with it off.
- [ ] **Font size** one or two steps up in Android's Display settings (from 0.1.0): Artists, an
  album, Now Playing and Settings still fit.

### Last.fm sign-in with your username and password (from 0.8.1)

- [x] **Connect.** Settings > Last.fm > Connect: Username and Password (dots), then Connect.
  "Signing in…", then "Last.fm: connected as <you>" with a green dot. Does Samsung Pass or
  Google offer to fill or save the password?
- [ ] **A wrong password**: "Last.fm didn't accept that username and password." over the
  fields; fix it and Connect works.
- [ ] **Disconnect and connect again**: the form asks for the password again (it was never
  saved).
- [x] **Listening History** then shows your history (the 0.8.0 items above).

### Last.fm (from 0.1.0)

- [ ] **Scrobbles reach your profile.** "Scrobbling now" when a song starts; the scrobble at
  its start time once past half (or four minutes). Seeking ahead doesn't count.
- [ ] **The offline queue.** Airplane mode, two songs past the threshold, airplane mode off,
  play anything: both scrobbles appear with their own times.

### The library

- [ ] **Search ignores accents** (from 0.0.2): "bjork" finds Björk.
- [ ] **Folders** (from 0.0.1). Add Folder… picks another folder, shown as "Internal storage ·
  name". Unticking hides its artists at once; ticking brings them back without a rescan.
- [ ] **Statistics against the desktop's** (from 0.1.0): the figures and the Formats line (the
  desktop counts every library, the phone its own folders).

### Seen in daily use: all fine

**All fine on both phones** (the user, 2026-10-30). Never reported one by one before that.

- [x] The launcher icon (the PlayStation logo on white).
- [x] Artists with their newest album's cover; covers filling in as you scroll; smooth scrolling.
- [x] Artist → Albums → Album and the back gesture held halfway (the screen underneath shows);
  the artist still highlighted at the same place.
- [x] Theme switching on every screen, the status bar readable in both.
- [x] Covers without a frame; the one-line quality ("FLAC · 1,901 kbps · 24-Bit · 48 kHz").
- [x] Now Playing's spacing (no big gap over the quality line) and a smooth, gliding seekbar.
- [x] Every format you have plays (FLAC, MP3, AAC, ALAC, Opus).
- [x] Gapless through the speaker and Bluetooth, not only the DAC.

## To test on the M21

Sorted on 2026-10-30, as the S24's list above.

### The Shanling Q2's plays (from 0.34.0)

- [ ] Listening History: the Q2's songs end "· Q2" on the smaller screen too.

### Centred figure cards (from 0.33.5)

- [ ] Library Statistics on the smaller screen: the 26,000-plus track count and the play time fit their
  columns, centred.
- [ ] Listening History on **All**: the TOTALS numbers centred and fitting.

### Why it pauses (from 0.33.3)

- [ ] Headphones pulled out while music plays: it pauses, and Debug's **Pauses** says "unplugged".

### No 2025 slot in Listening History (from 0.33.2)

- [ ] As on the S24; nothing in the row is cut off at the font size used, with a year chosen too.

### The first sync's stutter (from 0.33.1)

- [ ] Listening History works as in 0.33.0, as on the S24.

### Listening History's Year menu (from 0.33.0)

- [ ] Listening History with the Spotify history: it opens and switches without a stall, **All**
  too (the slowest sum, timed at about 0.3 s for this phone).
- [ ] The Year menu works as on the S24.

### Back from Now Playing (from 0.32.0)

- [ ] Back from Now Playing, started from Search or a playlist: the song's album, that artist's
  albums, then Artists (the ARTISTS tab), as on the S24.

### Light contrast on the window (from 0.31.0; UI/UX finding 4)

- [ ] **In Light, Now Playing**: the artist's name, the seekbar's played part, the times and the
  readout read easily on the grey at the M21's size; nothing else moved.

### The quick cleanup, with R8 (from 0.30.2)

- [ ] **Through the jack with Bit-Perfect on** (the M21's own way): a FLAC 24/96 and a DSD song
  play, the readout as before; unplugging pauses.
- [ ] Edit Tags, Genius, Lyrics, the update pop-up, the queue after the update, the equalizer and
  a folder ticked off and on, as on the S24.
- [ ] Start time with the whole library (27,000 songs): as before or quicker.

### The code review's fixes (from 0.30.1)

- [ ] The letter strip and the scrub, as on the S24.
- [ ] **An SD card song, then eject**: open a song from the card that has never played here (no
  waveform yet), pause at once, and eject the card in Android's settings. The app stays open; the
  song shows as unavailable until the card is back.
- [ ] Right after opening the app, the output readout names the jack in use.

### YouTube comments on the Genius screen (from 0.30.0)

- [ ] Set up the YouTube key here too (each phone has its own; the S24's key can be pasted again):
  the form fits the screen with the keyboard up; the Genius screen then shows the comments.

### Genius on a tap of the title (from 0.29.1)

- [ ] Tap the song's title: the Genius screen.

### Now Playing's EQ and Lyrics buttons; Genius on the title (from 0.29.0)

- [ ] The four buttons beside Play/Pause (heart over Lyrics, Shuffle over EQ; 35 dp here) are easy
  to hit, the top and bottom ones apart; EQ opens the Equalizer screen, Lyrics the Lyrics screen.
- [ ] Long-press the song's title: the Genius screen. (After 0.29.0: a **tap** opens it.)

### The built-in equalizer (from 0.28.0)

- [ ] The cover menu's **Equalizer** row (from 0.29.0: the **EQ** button); the screen fits (sliders usable, the buttons at the
  bottom in sight; at a large font it scrolls).
- [ ] On the **3.5 mm and 4.4 mm jacks with Bit-Perfect on**: the EQ heard, the readout
  "… · Exclusive · EQ"; a DSD file still plays clean.
- [ ] A 24/192 song with the EQ on: no stutter or dropouts (the M21's CPU is the slower one).
- [ ] Drag sliders while playing: no clicks.

### Play On (from 0.26.0)

- [ ] Tap the cover on Now Playing: a Play On row if the M21 has Google Play services, the menu as
  before if not. Either is right; note which.

### Listening History on the record; History Sync (from 0.25.0)

- [x] Set up History Sync as on the S24 (the same repository; a token typed here too). Plays from the
  M21 show "· Phone" too, the same as the S24's (both phones are `phone`). (2026-12-02: 311, on the M21 and the desktop)
- [ ] The period switch's six words fit one row; the form's fields stay clear of the keyboard.

### Audio path; the track count's grey (from 0.24.1)

- [ ] Now Playing: the track count "3 / 10" is now the same grey as the quality line beside it, in
  both themes. Does it read as one line now?
- [ ] A tap on the readout opens the panel; it scrolls to the sentence at its end (the M21 is too short
  for all of it). On the 4.4 mm jack with Bit-Perfect on, a 24/96 FLAC: Output "Android's output at the
  song's rate", "24-Bit in 32-bit slots · 96 kHz", Device "4.4mm" and "96 kHz, no resampling" once FiiO
  reports its rate (before that, "→ Android → 48 kHz"). Unplugged: "No Output", "Nothing plugged in".

### Wavelet (from 0.24.0)

- [ ] If Wavelet is on the M21: with Bit-Perfect off, Wavelet shows AudioFool and its EQ is heard
  through the jack. With Bit-Perfect on (the source-rate way), it is not heard.

### Analyze from the quality line (from 0.23.4)

- [ ] As on the S24: a tap on the quality line opens Analyze; no Analyze button; the cover the
  same size as before (301 dp).

### Bit-Perfect On/Off; "Loading the library…" (from 0.23.3)

- [ ] Settings → Playback: the Bit-Perfect chip says "On" or "Off" as set, a tap switches it, and
  the chip keeps its size; at a larger font size the word isn't cut off.
- [ ] Cold start three times (swipe AudioFool away from recents, then open it): Artists never says
  "No music yet" on the way in. "Loading the library…" may show for a moment before the artists
  appear; if it stays long enough to read, say roughly how long (Statistics > Debug shows the
  cache's load time).

### The smaller title (from 0.23.2)

- [ ] Now Playing: the title is smaller and shows more of a long name; the cover is as big as in
  0.23.1 and everything down to the output line still fits (also at a larger font size).

### The buttons beside the names; only the cover moves (from 0.23.1)

- [ ] Now Playing: the cover is as big as before 0.23.0, the three buttons beside the artist and
  album names, and everything down to the output line fits (also at a larger font size).
- [ ] Swipe to skip: only the cover moves.

### Analyze, Genius and Lyrics as buttons (from 0.23.0)

- [ ] Now Playing: the three buttons above the quality line fit with the cover, the title block,
  the controls and the output row all on screen (also at a larger font size). Each opens its
  screen; the buttons are easy to hit apart.

### No "Resampled" (from 0.22.1)

- [ ] A song FiiO doesn't play at its own rate: the row ends at the rate ("4.4mm · 48 kHz"), no
  "Resampled". One it plays at its own rate still ends in "Exclusive".

### Long-press the heart; Liked Songs (from 0.22.0)

- [ ] Now Playing: a long-press on the heart opens Liked Songs (the name fits the row and the
  header); the heart doesn't change; back returns to Now Playing.

### Playlists and the heart (from 0.21.0)

- [ ] Artists' header: ARTISTS and PLAYLISTS fit on the M21 beside a scan's note; PLAYLISTS
  switches, back returns to Artists.
- [ ] Now Playing: the heart where Repeat was, the same size as Shuffle, easy to hit; it fills
  pink at a tap and empties at a second.
- [ ] Liked: the songs liked on this phone, in the order liked; a tap plays Liked from that song.
- [ ] A liked song on the SD card: card out, Liked still lists it (greyed); card back, it plays.

### The Version row's update check (from 0.20.0)

- [ ] Logo > Version (reads 0.20.0): "No new version available", gone after about 2 s; Wi-Fi off:
  "Couldn't check for updates".
- [ ] When 0.20.1 or later is out: Version > Update. Android 13 here: does Open Settings bring up
  its "Install unknown apps" page, and does AudioFool reopen by itself after the update?

### The track count's size (from 0.19.1)

- [ ] The same as the S24's, and a long count ("12,345 / 27,115", Artists' shuffle) still fits
  beside a full quality line. (0.19.1's notes ask for the pop-up's Cancel here, below.)

### The update pop-up (from 0.19.0; shows first at the build after it)

- [ ] The same three checks as the S24's. Android 13 here: does its "Install unknown apps" page
  come up from Open Settings, and does AudioFool reopen by itself after the update?

### Last.fm with no key built in (from 0.18.1)

- [ ] The same three checks as the S24's: still connected after the update; Disconnect and
  Connect asks only for the name and password; a never-connected phone asks for the key first.

### Lyrics (from 0.18.0)

- [ ] The Lyrics screen on a song through the USB DAC with Bit-Perfect on: the lit line keeps
  in step (the driver's own play head).
- [ ] A song on the SD card with an `.lrc` beside it, if you have one: its lyrics show; take the
  card out on the screen: nothing breaks, and the next song's come from LRCLIB or say none.
- [ ] The cover menu with its extra row fits the M21's screen.

### Edit Tags (from 0.18.0)

- [ ] Edit a song on the SD card and save: it saves (all-files access writing to the card, which
  the emulator's pretend card can't prove), and the song plays on.
- [ ] A DSF on the card with a long Comments text (a save on a copy of a big file): how long
  "Saving…" shows, and the song plays on.
- [ ] The cover menu's Edit Tags is greyed out with the card taken out, for a song on it.
- [ ] Take the card out on the Edit Tags screen and Save: "Couldn't save the tags: the file no
  longer exists." (or similar), nothing else happens.

### The output row's depth (from 0.17.2)

- [ ] A 24-bit song through the 4.4 mm jack with BP on: "4.4mm · 24-Bit · 48 kHz · Exclusive"
  (it said 32-Bit), and it sounds as before.
- [ ] A 16-bit song still says 16-Bit.
- [ ] An MP3 says 32-Bit.

### Easier swipe on Now Playing's art (from 0.17.1)

- [ ] As on the S24. The M21's art is smaller: is the swipe still easy there?

### The cover colour, the artist's name, the track count, Library Statistics (from 0.17.0)

- [ ] Shuffle the whole library: "12,345 / 27,115" and the quality line fit side by side.
- [ ] A mostly black cover with a coloured logo, and a black and white album: as on the S24.

### Repeat and Shuffle either side, and the cover full screen (from 0.16.0)

- [ ] As on the S24. The M21's screen is smaller: is 8× enough, or too much?

### The cover menu's rows (from 0.15.1)

- [ ] As on the S24. The menu is four rows shorter: does it still fit by the cover wherever you tap?

### Version opens the releases page (from 0.15.0)

- [ ] As on the S24.

### The mini player's buttons (from 0.15.0)

- [ ] As on the S24, in Light as well: a ring in the cover's colour, and no glow.

### No glow at the top (from 0.15.0)

- [ ] As on the S24.

### The five layout requests (from 0.14.0)

- [ ] As on the S24. Repeat and Shuffle grew only to 35 dp here (the M21's Play/Pause is
  shorter, and they are as tall as it together): big enough, or worth a slightly smaller
  cover to make them bigger?
- [ ] **Bit-Perfect in the menu** on the 3.5 mm or 4.4 mm jack: the check comes and goes
  with a tap, and the readout follows (Bit-Perfect / Resampled).
- [ ] **Albums' shuffle** on an artist with many albums: how quickly Now Playing opens.

### Now Playing's ideas (from 0.13.0)

- [ ] As on the S24, on the shorter screen: the time bubble sits between the album's name and
  the quality line; does it cover anything you want to see while scrubbing?
- [ ] Skipping through an album with large covers: the cover stays put, with no blink.

### Now Playing's cover colour (from 0.12.0)

- [ ] As on the S24, across the full library: a spread of covers, and whether opening Now
  Playing or skipping feels any slower (the colour is worked out when the cover is read).

### Albums' year strip (from 0.11.0)

- [ ] As on the S24, on the shorter screen: the artist with the most albums in the full
  library; if its years are too many to write them all, every few is written and a slide still
  stops on each year (the bubble names it).

### The Album page's track numbers (from 0.10.1)

- [ ] As on the S24, on the narrower screen; the full library's longest albums (100+ tracks, if
  any) fit their numbers.

### Genius (from 0.10.0)

- [ ] Long press the cover > **Genius**: the page, as on the S24; the header and the entries'
  notes ("Mar 7, 2017 · 297 votes") fit the narrower screen; the credit labels wrap, not clip.
- [ ] A song from the SD card, then from internal storage; and with the card out, the
  unavailable song still opens Genius (it needs only the tags).
- [ ] How often a 403 or a "didn't send" row comes, as on the S24.

### The shuffle button on Artists (from 0.9.0)

The M21's 27,000 songs are the first queue that size.

- [ ] A tap on the shuffle icon (right of the ARTISTS header) starts a random song within a
  moment, and Now Playing opens on it with "N / 27,115" and Shuffle lit.
- [ ] Song changes, pauses and seeks stay smooth while the whole library is queued (each saves
  the queue, about 3 MB, in the background).
- [ ] Close AudioFool (swipe it from recents) and reopen it: the same song comes back paused,
  and Next carries on shuffled. How long until the mini player shows it?
- [ ] With the SD card out, the shuffle plays only what is on the internal storage.

### Listening History (from 0.8.0)

- [x] **Logo > Listening History** on the M21's smaller screen: the five figures, the six
  period words in one row, and the lists, against your last.fm profile. A tap on a song opens
  its album with the song highlighted.
- [ ] **The cover menu**, now nine rows with Listening History: it still fits the screen
  wherever the cover is pressed.

### The cover menu with the logo menu's rows (from 0.7.4)

- [ ] **Long press on Now Playing's cover**: the same seven rows, and the menu fits the M21's
  screen wherever the cover is pressed (it moves up to stay on it).

### The output row (from 0.7.3)

- [x] **Headphones in, Now Playing's output row**: "3.5mm" or "4.4mm", not "No Output"? Pull
  them out and plug them back in with the app open, then Statistics > Debug, the **FiiO jack**
  row: what does "last from FiiO" say (or "nothing from FiiO since the app started")?

### The logo menu (from 0.7.1)

- [ ] **The logo menu**: Rescan Library, Settings, Statistics, Theme, then "Version 0.7.1", and
  the menu fits the screen. Now Playing looks exactly as before.

### Rescan progress (from 0.7.0)

- [ ] **Rescan the full library**: Logo > Rescan Library. How long "Checking for changes…"
  stays up with ~27,000 files before "Up to date" shows. With the SD card out, the end should
  say "· 1 folder unavailable".

### The cover menu and Analyze (from 0.6.0)

- [ ] **Analyze on the M21's slower chip**: a 24/96 or 24/192 FLAC from the SD card. How long
  it takes, and that playback doesn't stutter meanwhile.
- [ ] **Pull the SD card while Analyze reads a song on it**: the app keeps running, and the
  screen says the card was removed.

### Playback

- [ ] **Nothing changed since 0.4.0** (from 0.4.0). The output stage writes through a new layer
  for the S24's driver; the M21 should play exactly as 0.2.6 did. BP on, an album through the
  headphone out: gapless, the readout as before ("3.5mm · 24-Bit · 96 kHz · Exclusive"), seeks
  without clicks.
- [ ] **DSD** (from 0.0.5). A DSF or DFF plays, as PCM at 88.2 kHz (no DoP to the M21's DAC).
- [ ] **Bluetooth** (from 0.0.5). BP greyed; the readout names Bluetooth.
- [ ] **A USB DAC on the M21**, if you have one to try (from 0.0.5): BP works the M21's way;
  report the readout.

### The SD card and the full library

- [ ] **Pull the SD card while a song on it plays** (from 0.1.0). It stops and shows paused; the
  card's artists stay, greyed. Card back, Play: it carries on from where it stopped. The same
  with the card ejected from Android's Settings, and with the music paused.
- [ ] **The card out at start** (from 0.0.1, 0.0.2). Settings shows "SD card · Music" greyed,
  "Not available"; the card's songs listed, greyed, and can't be tapped; the LIBRARY line says
  "Unavailable: SD card · Music (N tracks kept)". Card back: "Up to date", nothing removed.
- [ ] **Cold start with the full library** (from 0.0.1), three times: Statistics > Debug > Cold
  start and Cache. The library should be on screen at once.
- [ ] **Rescan with the full library** (from 0.0.1): Logo > Rescan Library; Last scan should read
  about 0 and reuse every track.
- [ ] **Statistics** with the full library (from 0.1.0): the figures against the desktop's (499
  artists · 2,376 albums · 26,795 tracks when last seen), and how long the screen takes to open.
- [ ] **Scrolling, the letter strip and Search** with ~26,000 tracks (from 0.0.2, 0.2.0): flings
  smooth; a slide down the strip keeps up and its letters fit the M21's shorter screen; Search
  keeps up with typing.
- [x] **Last.fm** (from 0.1.0): connected on the M21 too (a second session for the same user),
  scrobbles arriving. From 0.8.1: if the M21 was connected before (with the key typed
  in), it stays connected after the update; if not, Connect asks for the username and password.

### Seen in daily use: all fine

**All fine** (the user, 2026-10-30).

- [x] Now Playing's bigger cover, with the readout still fitting under the controls (also at a
  larger font size).
- [x] Now Playing's controls: Repeat and Shuffle side by side over BP.
- [x] The folders list: the internal and the SD card's `Music` folders, the card's shown as "SD
  card · Music".

## Session notes

The notes for 0.2.3 and older are in [`progress-archive.md`](progress-archive.md). Later
versions record their notes in the decisions above.

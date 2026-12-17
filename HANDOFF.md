# AudioFool for Android — session handoff

Updated 2026-12-17 (0.33.4, two call fixes, published; 0.28.0 to 0.33.3 untried on the phones). This file holds only what a new session needs to start: the latest build,
what is open, what waits on the user, the next steps and where things live. How the app works
is in `README.md`; every decision, newest first, and the lists of what to test on each device
are in `design/progress.md`; the spec is `design/android-spec.md`. The rest is in the files
listed under *Other docs* at the end: read each only when the work touches it.

## Starting the next session

- **Read:** `CLAUDE.md`, then this file. Before UI work, the "Decisions made for the build"
  section of `design/progress.md` from the top.
- **Reading the sync repo from this PC:** `marcusrenlund` is a collaborator on the private
  `mpaulrenlund/audiofool-listens` since 2026-12-02 (invited with write; use it read-only), so
  `gh api repos/mpaulrenlund/audiofool-listens/contents/listens/<file> -H "Accept:
  application/vnd.github.raw+json"` shows what the phones and the desktop uploaded. Never write there.
- **Latest build: 0.33.4** (versionCode 93), published 2026-12-17 as [`v0.33.4`](https://github.com/mpaulrenlund/AudioFool-Android/releases/tag/v0.33.4)
  (SHA-256 `4dac53e1…efc5f195`): a song or Shuffle tapped during a ring changes nothing; an unplug during a call
  keeps the music paused (the DAC's absence checked as the call ends too). **Waiting on the user's Pauses lines.**
- **0.33.3** (91): Debug's **Pauses** and **App ended**; two interruptions in a row carry on.
- **0.33.2** (89):
  Listening History without its 2025 slot. 0.33.1 (88): the first sync's stutter. 0.33.0 (87): its
  **Year menu**; the synced record now holds the user's Spotify history (92 `spotify-*` months, 2019 to 2026).
- **Before it, all untried on the phones:** 0.32.0 (86, **back from Now Playing** to the album,
  the artist's albums, Artists), 0.31.0 (85, **Light contrast on the window**, UI/UX
  finding 4), 0.30.2 (84, the code review's quick cleanup, **R8 on**:
  R8 can break what only the phones reach; a crash: read it with that build's mapping in `dist/`),
  0.30.1 (83, the code review's bug fixes), 0.30.0 (82, **YouTube comments** on the Genius screen
  with the user's own key; never seen for real), 0.29.1 (81), 0.29.0 (80), 0.28.0 (79, **the
  built-in equalizer**). Older, and what is left of each: `design/progress-archive.md`, *Moved out
  of HANDOFF.md on 2026-12-10*.
- **Next build:** 0.33.5 for fixes, 0.34.0 for new features (confirm the number with the user);
  **versionCode 94**. The emulator has 0.33.4 (93), the EQ off, no YouTube key. ThemeLab's menu pictures
  use a fixed "0.7.0", so a bump changes no picture.
- **UI/UX review (2026-11-22): `design/ux-review-2026-11-22.md`**, 16 findings with a roadmap and
  screenshots beside it. The user picks which findings to build: the quick wins (1, 2, 6, 7, 8)
  went out in 0.23.3, 4 in 0.31.0; next on its roadmap: 3 (and 9, 10, 11). **5 (screen-reader
  gaps) the user skipped** (2026-12-10, after the plan): don't offer it again unasked. Mark each one built there with its version.
- **Code review (2026-12-09): `design/code-review-2026-12-09.md`**. Its bugs went out in 0.30.1,
  its quick cleanup and decisions 1–4 are done since. Open, for the user to pick: a few risks
  (Play On's Wi-Fi lock first), the cleanup's leftovers, refactors, docs drift, Git LFS (not
  recommended). Mark each item done there.
- **Waiting on the user's phone tests:** the unticked items in *To test on the S24* and *To test
  on the M21* in `design/progress.md`, newest build first. Nothing from 0.9.0 to 0.24.1 has been
  reported yet (0.25.0's sync has: see above) (the last report, on 0.8.1: "looks its working on both devices"). When the user
  says how a build feels, tick the matching items in both lists and push, leaving open what the
  sentence doesn't cover. What to listen for and ask for each build is in the archived handoff:
  `design/progress-archive.md`, *HANDOFF.md as of 2026-11-11*, the bullet *First thing in the
  next chat*.
- **Open bug, first: the music pauses or stops often through a USB DAC on the S24** (the user,
  2026-12-17). Cause unknown: nothing that pauses changed lately, R8 with the driver not ruled out. Ask
  for Debug's **Pauses** and **App ended** (Driver row if it still shows playing) from 0.33.3; or, S24 on
  USB after a pause: `dumpsys audio`, `dumpsys usb`, `dumpsys activity exit-info`.
- **Seen, not changed:** a DAC or headphones plugged *in* during a call: the music carries on through them.
- **Also open:** Play On paused or skipped to the next song after a few minutes (the user, on 0.26.0,
  2026-12-05). **Fixed in 0.26.1, waiting on the user's soundbar test** (decision in `design/progress.md`,
  2026-12-05): a dropped Cast connection is ridden out for a minute instead of ending Play On,
  and a song that errors partway goes again once. The cause is my reading of the code, not seen
  on the phone (none plugged in): if it still happens, ask the user to plug in the S24 and read
  `adb logcat -s AudioFoolCast` (each soundbar state, drop and reconnect is logged).
  To watch for when reports come:
  - **Genius** has never reached the real genius.com on Android (the emulator can't get past
    this PC's Zscaler). Frequent "HTTP 403" or "didn't send" rows on the phones mean
    Cloudflare's check; what to do is the user's call, and never imitate a browser.
  - **The M21's whole-library queue** (Artists' shuffle, 27,115 songs) is untested there. If it's
    slow, ask what was slow (the tap, song changes, the restart) and measure with Debug's
    numbers before changing anything.
  - **A cover colour the user wouldn't pick:** ask which album and what they expected before
    changing the rule (core `CoverColor`; how to measure a change on the desktop's art cache is
    in `design/progress.md`).
  - Bit-Perfect items still open but not asked for (don't start them unasked): `docs/background.md`.
- **Publishing:** builds go out as GitHub pre-releases with the APK attached. No APK may carry
  AudioFool's Last.fm key (since 2026-11-12): upload only one `tools/build.sh` passed. The APKs
  of 0.8.1 to 0.18.0 carry it: never anywhere public. The History Sync token and the YouTube key
  are never in code, a test, a log or an APK (`docs/traps.md`).

## Build and release

- `tools/build.sh` sets the Java environment, runs all tests, lint (against
  `app/lint-baseline.xml`) and the signed, R8-shrunk release build, and checks the signer and that
  no Last.fm key is in the APK; it copies the APK and R8's `mapping-<version>.txt` to `dist/`. It never uploads.
- Publishing a build: the `/release` skill, `.claude/skills/release/SKILL.md`.
- Details (this PC's quirks, each Gradle task, the emulator and driving it, comparing with the
  mockups): `docs/build-and-emulator.md`.

## How the user works

- Sends a few UI requests at a time, often several in one message, and says when to release:
  build them all into one version, then show the release notes and ask before publishing.
- **Installs from GitHub releases, not over USB** (since 0.9.0). USB is for debugging
  or when they ask.
- **Likes a new way to start music to behave like the existing one**: 0.9.0's shuffle button
  first left Artists on screen (my call); asked as a yes/no after it was built, they chose
  "Open Now Playing", as a tap on a song does. Build with the obvious call, list it as "my
  call, open to change", and offer the one real alternative in the wrap-up question.
- Answers design questions quickly when they come as short choices, with a recommended option
  first (AskUserQuestion works well, also for "plug the M21 in now" or "plug into the 3.5 mm
  jack" during a test). For a bug that can't be reproduced here, ask what they saw (when, how
  often, which phone) before guessing: that is what found 0.2.0's stuck cover.
- Keeps the M21 exactly as it is when asking for an S24 change: S24-only layout goes through the
  spare height, which is 0 on the M21; check the M21's pictures come out pixel-identical.
- Reports back in a sentence ("Seems to be fixed", "looks its working on both devices"); tick
  the matching items in `design/progress.md` and push, leaving open what the sentence doesn't
  cover.
- **Copies example lines literally** (kept the `<` `>` of a placeholder once): write
  placeholders that can't be pasted wrongly, and check a pasted secret by its shape, never by
  printing it.
- Plugs a phone in when asked (for debugging), with USB debugging allowed on both.
- Label any comparison picture (which phone, which theme) and leave a gap between its parts: an
  unlabelled stack of the S24's seekbar over the M21's read as "two waveforms".

## Where everything lives

| What | Path |
|---|---|
| Source | `C:\AudioFool-Android`, GitHub `mpaulrenlund/AudioFool-Android`, branch `main` |
| The desktop app (read-only) | `C:\MusicPlayer`; its `src/AudioFool.Core` is what gets ported |
| Ported Core (plain Kotlin, JVM tests) | `core/` — `library/`, `model/`, `theme/`, `art/`, `format/`, `playback/`, `analysis/`, `history/` |
| The Android app | `app/` — `theme/`, `library/`, `settings/`, `storage/`, `art/` (thumbnails), `playback/`, `ui/` (screens, navigation) |
| The library | `library/LibraryRepository`: the cache first, then a background rescan; the scan reuses tags for files whose size and date haven't changed, and carries over every track of a folder it can't reach |
| Covers | `art/Thumbnails` (one per size: the lists' 64 dp, the album header's 72 dp) keeps small copies on disk and decoded ones in memory; `AudioFoolApp.prefillCovers` makes the list copies after each scan. Now Playing, the media session and Statistics' cover check read the full cover with `CoverArt.read` |
| Each part's code (playback, the screens, the cover colour, Now Playing's ideas, the USB DAC and driver, the listening record and its sync, Listening History, Genius, Analyze, Edit Tags, Lyrics, Statistics, what is heard) | `docs/code-map.md` |
| **AudioFool's Last.fm key** | `~/.gradle/gradle.properties`: `audiofool.lastfm.apiKey=` and `audiofool.lastfm.secret=` (32 hex characters each, the user's own API account at last.fm/api/accounts). **Outside the repo**, put there by the user. Since 2026-11-12 no build reads them: they're kept only so `tools/build.sh` can check no APK carries them. Check they're set with `grep -c '^audiofool.lastfm.apiKey=..*'`, never by printing them |
| BASS 2.4 for Android (vendored unchanged) | `third_party/bass/`: `libs/arm64-v8a`, `libs/x86_64`, `java/com/un4seen/bass` (added to the app's source sets in `app/build.gradle.kts`), licence texts. Where each zip comes from: README |
| Launcher icon | `res/mipmap-anydpi/ic_launcher.xml`; the foreground PNG is the desktop's `icon_preview.png` scaled with ffmpeg (228 px in a 432 px canvas) |
| TagLib 2.3.2 (C++, vendored unchanged) | `third_party/taglib/`; the JNI bridge is `app/src/main/cpp/tagreader_jni.cpp` |
| Selawik font | `app/src/main/res/font/` (Regular, Semibold, Bold), licence in `third_party/selawik/` |
| Token files | `design/theme-tokens.json`, `theme-tokens.dark.json` (the desktop's, unchanged: `C:\MusicPlayer\design\theme-tokens.json` and `design\ps2-dark\theme-tokens.dark.json`, last copied 2026-11-04; copy both again when the desktop's change), `design/mobile-tokens.json`. The build copies all three, and `PlayStation-Logo-1994.png`, into the app's assets (`copyAppAssets`); never copy them by hand |
| ThemeLab pictures | `app/screenshots/` (recorded by Roborazzi; compare with `design/screens/`) |
| **Release keystore** | `C:\Users\MarcusRenlund\AndroidKeys\audiofool-release.jks`, passwords in `audiofool-release.properties` beside it. **Outside the repo.** Back up both files together |
| Signing pointer | `~/.gradle/gradle.properties`: `audiofool.signing=<path to the .properties>` |
| On the phone: library cache | `/data/data/com.mpaulrenlund.audiofool/no_backup/library.bin` (+ `.bak`) |
| On the phone: the YouTube key | SharedPreferences `youtube`, encrypted (Keystore key `audiofool.youtube`), 2026-12-09 |
| On the phone: settings | SharedPreferences `settings` (theme, music folders, `bitPerfect`, `fiioJack`: the last jack a FiiO named, since 0.2.5; `updateCheckedAt`, `updateSkipped`: the update pop-up, spec 9) |
| On the phone: the listening record | `no_backup/listens/<device>-<yyyy-MM>.json` (+ `.bak`): the phone's (`phone-…`), and the desktop's and Last.fm's imported history once synced; `no_backup/listens-sync.json`: what the last sync saw. SharedPreferences `history`: the repository and the token (AES-GCM, Keystore key `audiofool.history`) |
| On the phone: listening time | `no_backup/listening.json` (+ `.bak`): total ms and since when |
| On the phone: cover copies | `/data/data/com.mpaulrenlund.audiofool/no_backup/art/*.art` (ArtDiskCache; empty file = no cover) |
| On the phone: resume point | `no_backup/resume.json` (+ `.bak`): the queue, song, place, shuffle (and repeat until 2026-12-10; old files still load) |
| On the phone: playlists | `no_backup/playlists.json` (+ `.bak`): Liked and any other playlist, the desktop's `PlaylistStore` format (2026-11-12) |
| On the phone: waveforms | `no_backup/waveforms-600/*.wave` (600 levels per file, named from path, size, date and columns; the old 96-level `waveforms/` is deleted at start since 0.2.4) |

Release key SHA-256: `1F:DE:FE:0A:0E:C5:F4:B6:63:61:39:B3:5B:F3:9D:B8:9E:EA:2C:68:9A:3A:A1:7A:BC:12:D8:CE:C5:BE:2C:21`.
Every APK the user gets is signed with it. A build signed with anything else won't
install over the last one, and uninstalling wipes the cache and settings.

---

## Other docs: read when...

- `docs/build-and-emulator.md`: before the first Gradle or emulator command (this PC's quirks,
  the build → test → verify → ship loop, the emulator, checking against the mockups, driving it).
- `docs/devices.md`: before anything about the S24, the M21, adb or a USB DAC (what the phones
  turned out to do, reaching them, the emulator's sample music).
- `docs/traps.md`: before changing playback, scanning, the output stage, ThemeLab tests, JNI or
  anything that ships an APK.
- `docs/background.md`: when a decision's history matters (the S24's own USB driver and its
  hearing-safety rules, Debug as the way results come back, the open Bit-Perfect items).
- `docs/code-map.md`: before working on a part's code (playback, the screens, the cover colour,
  Now Playing's ideas, the USB driver, Last.fm, Listening History, Genius, Analyze, Statistics).
- `design/progress.md`: before UI work (Decisions), and when recording a build (Sessions, the
  test lists).
- `design/android-spec.md`: before any UI work; the source of truth for every screen.
- `design/usb-bit-perfect.md`: before touching the USB driver.
- `design/progress-archive.md`: not read up front; search it before changing a feature built
  earlier. It holds this file's build-by-build narrative up to 0.17.0 and the numbered build
  routine (*HANDOFF.md as of 2026-11-11*), and the build bullets moved out since (*From HANDOFF.md*).

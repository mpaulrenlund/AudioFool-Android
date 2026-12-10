# AudioFool for Android

A personal Android music player, the mobile version of the desktop AudioFool. **Kotlin / Jetpack Compose**, with **BASS for Android** for decoding and AudioFool's own output stage, for a Galaxy S24 Ultra (Android 17) and a FiiO M21 (Android 13, so `minSdk 33`).

## Read these first

- **`HANDOFF.md`**: the latest build, what is open, what waits on the user, the next steps, and where everything lives. Start here.
- `docs/build-and-emulator.md`: this PC's quirks, the build → test → verify → ship loop, the emulator and driving it. Read it before the first Gradle or emulator command.
- `docs/devices.md`: what the S24 and the M21 turned out to do, and reaching them over adb. Read it before anything about the S24, the M21, adb or a USB DAC.
- `docs/traps.md`: traps worth not rediscovering. Read it before changing playback, scanning, the output stage or ThemeLab tests.
- `docs/background.md`: how the S24's own USB driver came about, Debug, the open Bit-Perfect items. Read it when a decision's history matters.
- `docs/code-map.md`: where each part's code lives. Read it before working on a feature's code.
- **`design/android-spec.md`**: the source of truth for every screen, size and behaviour. Read it before any UI work.
- **`design/progress.md`**: every decision and what each session verified. Read the Decisions section before UI work, and add to it when you change something.
- `design/progress-archive.md`: decisions and notes from 0.2.6 and older, and HANDOFF's history (up to 0.17.0, with the old numbered build routine). Not read up front; search it before changing a feature built then (the letter strip, swipe to skip, the seekbar, the readout, Now Playing's layout, the M21's jack, Last.fm, Statistics).
- `design/session-prompts.md`: the build sessions, in order.

## Where things are

| What | Where |
|---|---|
| This repo | `C:\AudioFool-Android`, GitHub `mpaulrenlund/AudioFool-Android` (**public** again since 2026-11-12, the user's call, once no APK carried the Last.fm key; private from 2026-11-05 to then), branch `main`. Pushed from this PC as `marcusrenlund`, a collaborator with write access |
| The desktop app | `C:\MusicPlayer` (C# / WPF). Read-only from here. Its `src/AudioFool.Core` holds the logic to port; its `tests/` hold the tests to port with it |
| Colour tokens | `design/theme-tokens.json` (PS1 Light) and `design/theme-tokens.dark.json` (PS2 Dark), the desktop's files copied unchanged |
| Mobile sizes | `design/mobile-tokens.json` |
| Screens | `design/screens/` (24 PNGs: both devices, both themes); `design/mockup/` holds the design-tool files they came from. Read those for icon paths; don't try to build from them |

## Rules that must not slip

- **Use the central theme.** Colours, shadows and radii come from the two desktop token files; sizes from `mobile-tokens.json`. No hex values or magic numbers in screens. A new value goes into a token file first.
- **Keep the desktop colour files identical to the desktop's.** If a colour is needed that the desktop doesn't have, add it to `mobile-tokens.json` → `color`, with a Light and a Dark value. The parity test (same keys in both files) must pass.
- **Every colour follows a theme switch.** Read colours from the theme at draw time; never hold on to one.
- **Check both themes and both sizes.** Every visual change is rendered in Light and Dark, at 384 × 832 dp (S24) and 375 × 667 dp (M21), with the screenshot tests, and compared with `design/screens/`.
- **Port, don't reinvent.** Where the desktop has a rule (artist order, release dates, search, play order, DoP, the output readout, scrobbling), port it from `AudioFool.Core` together with its tests, and say where it came from in a comment.
- **A missing folder is not a deleted library.** The SD card can be removed at any time. Unreachable folders keep their tracks, shown as unavailable.
- **No on-screen back buttons.** System back and predictive back handle navigation.
- **Keep the PlayStation logo asset** (`PlayStation-Logo-1994.png`). Don't replace or redraw it.
- **The playback colour means playback** (`accent.playback`): Play/Pause, the seekbar, the now-playing row, Now Playing's artist name (2026-11-11, the user's call), and the Lyrics screen's line being sung, in the cover's colour as the seekbar (2026-11-11, the user's call; spec §5.5). Other artist names use `accent.blue`. On Now Playing the cover's own colour stands in for both, for Repeat and Shuffle when on (the user's call, 2026-11-09), and for Previous's and Next's icons (2026-11-10; spec §5, *Cover colour*). The mini player's three buttons take it the same way (2026-11-10; spec §3); everywhere else they are the theme's. No colours outside the roles in the spec.
- **No visible scrollbars.**

## Devices

The phones are plugged into this PC only when the user does it. Check `adb devices` rather than plan on it.

- **Builds go out as GitHub pre-releases** with the APK attached (since 0.9.0, the user's call: they prefer it to installing over USB). **No APK may carry AudioFool's Last.fm key and secret** (since 2026-11-12, the user's call, so the repo and its releases can be public; no build reads them since Last.fm went, 2026-12-02): `tools/build.sh` fails a build whose APK holds them; never upload one it hasn't passed. The APKs of 0.8.1 to 0.18.0 carry the key (deleted from this PC's `dist/` on 2026-12-10): never put any copy anywhere public. Over USB (`adb install -r`) still works if the user asks for it. The user tries it on the S24 or the M21 and reports back. End each session with a short list of what to try on each device.
- **One signing key from the start.** Every APK the user gets, test builds included, is signed with the same release keystore, kept outside the repo. A build signed with a different key won't install as an update; the user would have to uninstall, which wipes the library cache and settings.
- **The emulator covers what it can**: scanning sample music, navigation, playback, gapless, the media session, lock screen and notification, resume. Verify there before handing over a build.
- **Only the real devices** can check the full ~26,000-track library and its start times, SD card removal, Bluetooth and headset buttons, unplug pausing, and anything through a USB DAC (Bit-Perfect, DoP, the readout). Those go on the device lists in `design/progress.md`: *To test on the S24* and *To test on the M21*.

## How we work

- Ask before big choices: a new library or dependency, a change to the spec, anything that touches stored data, and a release. Otherwise build.
- Stay within the change asked for. Don't restyle other parts.
- Verify by running it (unit tests, screenshot tests, the S24), not by reasoning about the code.
- Run verification passes in a subagent (the user's call, 2026-11-11): the screenshot tests and their comparison with `design/screens/`, emulator checks, and logcat digs. Give it the `docs/build-and-emulator.md` section that describes the check, and have it bring back only pass or fail, the numbers that matter and the file paths. **An emulator check always ends by shutting the emulator down** (the user's call, 2026-12-07: left running, it plays into their headphones); tell the subagent so, and check `adb devices` after. Open a picture in the main conversation only when a check failed or the user needs to see it.
- When done: list what changed and anything that differs from the spec, update the spec if the user changed what it says, add the decisions to `design/progress.md`, and update `HANDOFF.md`.
- **`HANDOFF.md` stays under 15 KB.** It holds only the latest build, what is open, what waits on the user, the next steps and where things live. Per-build history goes to `design/progress.md` (Sessions), and anything older or no longer current moves to `design/progress-archive.md` in the same session.
- Work on `main`. Commit with clear messages and push.
- Releases: confirm the version number and the notes with the user before installing a build on a phone. Middle number for new features, last for fixes. The signing keystore and AudioFool's Last.fm key live outside the repo (the key only so `tools/build.sh` can check no APK carries it).

This PC's quirks, the Gradle tasks, the emulator, comparing with the mockups and driving the emulator. Moved out of HANDOFF.md on 2026-11-11, unchanged except for cross-references.

## This PC's quirks (read before the first Gradle run)

1. **Java**: use Android Studio's JDK, `C:\Program Files\Android\Android Studio\jbr` (JDK 25).
   There is no other `java` on the PATH.
2. **Zscaler intercepts TLS**, so Java doesn't trust Maven or Google's repositories out of
   the box. `~/.gradle/truststore-with-zscaler.jks` is the JDK's own trust store plus the
   Zscaler root (exported from Windows' store). `~/.gradle/gradle.properties` points the
   Gradle daemon at it; the wrapper download needs it too, through `JAVA_TOOL_OPTIONS`.
3. **Loopback**: Gradle fails with "Unable to establish loopback connection" unless
   `-Djdk.net.unixdomain.tmpdir` points somewhere short (the default temp path is the
   8.3 form `MARCUS~1`).
4. **The sandbox** blocks Gradle's daemon sockets: run Gradle with the sandbox off.
5. **Git Bash rewrites `/storage/...`** into `C:/Program Files/Git/storage/...` in `adb`
   arguments. `export MSYS_NO_PATHCONV=1` before any `adb` command with a device path,
   and give local files as `C:/...` paths.

The environment every Gradle command needs:

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"
export JAVA_TOOL_OPTIONS="-Djdk.net.unixdomain.tmpdir=C:/Users/MarcusRenlund/.audiofool-tmp -Djavax.net.ssl.trustStore=C:/Users/MarcusRenlund/.gradle/truststore-with-zscaler.jks -Djavax.net.ssl.trustStorePassword=changeit"
```

---

## The build → test → verify → ship loop

All from `C:\AudioFool-Android`, with the environment above.

```bash
./gradlew :core:test
```

The ported Core and its tests (plain JVM, seconds).

```bash
./gradlew :app:testDebugUnitTest :app:verifyRoborazziDebug
```

Robolectric tests and ThemeLab: every screenshot test is compared with `app/screenshots/`.
After a deliberate visual change, re-record with `:app:recordRoborazziDebug`, look at the
new pictures in both themes at both sizes, and compare them with `design/screens/`.

```bash
./gradlew :app:lintDebug
```

Lint (in `tools/build.sh` since 2026-12-10): only a finding that isn't in `app/lint-baseline.xml`
fails it. After fixing a baselined one, `./gradlew :app:updateLintBaseline` and commit the file.

```bash
./gradlew :app:assembleRelease
```

The signed APK is `app/build/outputs/apk/release/app-release.apk`, shrunk by R8 since 2026-12-10
(keep rules in `app/proguard-rules.pro`; the tests run unshrunk, so a missing rule shows only on
the emulator or a phone, as a `ClassNotFound`/`NoSuchMethod`/`NoSuchField` crash). R8's
`app/build/outputs/mapping/release/mapping.txt` reads a crash's shortened names back;
`tools/build.sh` copies it to `dist/mapping-<version>.txt` beside the APK. Bump `versionCode`
(every build) and `versionName` in `app/build.gradle.kts` first.

### The emulator

AVD `Medium_Phone_API_37.0` (Android 17, 1080 × 2400, with an SD card volume `0000-0000`).
Leave out `-no-audio` now that it plays: the output stage needs an audio device.

```bash
"$LOCALAPPDATA/Android/Sdk/emulator/emulator.exe" -avd Medium_Phone_API_37.0 -no-window -no-boot-anim -no-snapshot-save
```

**Always shut it down when the check is done** (the user's call, 2026-12-07), even when it was
already running before: its sound goes to the PC's own output, the user's headphones, and one
left running after 0.26.1's check kept playing the sample songs into them. Pause, shut down, and
check it is gone:

```bash
adb -s emulator-5554 shell input keyevent MEDIA_PAUSE
adb -s emulator-5554 emu kill
adb devices   # the emulator no longer listed
```

Playback, as the emulator shows it (release builds too):

- `adb logcat -s AudioFoolPlay:I` logs each output opened ("44.1 kHz / 16-bit, 2 ch →
  output 44.1 kHz / 16-bit, 2 ch") and each song heard, with the joins, reopens and
  underruns so far. Statistics > Debug > Playback shows the same.
- Gapless: play `Gapless Live` (three songs of exactly 12.000 s). Two joins and 0 underruns
  means one `AudioTrack` that never ran dry, **not** that the join is clean: also check
  the logcat `heard` lines come about 12.0 s apart. Up to 0.1.0 they came 12.7 s apart,
  which was put down to a slow emulator clock; it was 0.74 s of stale buffer written at
  every join (fixed in 0.1.1).
- Media keys: `adb shell input keyevent MEDIA_PLAY_PAUSE` (also `MEDIA_NEXT`,
  `MEDIA_PREVIOUS`, `HEADSETHOOK`). The session: `adb shell dumpsys media_session`; its
  first `state=PlaybackState` line can be an old one, `adb logcat -s MediaSessionService`
  shows each change.
- The shade's media player: `adb shell cmd statusbar expand-notifications`. The AVD has no
  lock screen set, so waking it shows the app; the lock screen is checked on the S24.
- **Mute it before a playback check:** `adb -s emulator-5554 shell cmd audio set-volume 3 0`.
  `cmd media_session volume --stream 3 --set 0` does nothing on this AVD (0.34.0's check).
- **Bit-Perfect on the emulator:** its only output is the speaker, so BP is greyed. Statistics >
  Debug > Playback > **Pretend route (emulator test)** cycles off → Headphones (the M21's way) → USB
  (a made-up bit-perfect mixer, never sent to Android) → off; not saved. With USB and BP on,
  a 24/96 FLAC opens "(BitPerfect)" and the DFF opens as DoP at 176.4 kHz. The logcat
  `opened` lines end with the path and the route.
- The logo button is at (1006, 137) in device pixels (at the right since 2026-11-10); the Debug screen is the last row of
  Statistics (swipe up three times), and its Pretend row ends the Playback panel. Too many BACKs leave the app, and the next tap
  lands on the home screen.

Then, with `MSYS_NO_PATHCONV=1`:

- Sample music: `tools/make-sample-music.sh <folder>` (ffmpeg and node) makes a FLAC 16/44 and 24/96, MP3 (ID3v2.3 and
  v2.4, embedded art), AAC, ALAC, Opus, Vorbis, WAV, AIFF, WavPack, DSF and DFF set, with
  folder covers, a hidden folder and an untagged file. Push it: `adb push <folder> /sdcard/` and to
  `/storage/0000-0000/Music/` for the SD card.
- All-files access without the settings page:
  `adb shell appops set --uid com.mpaulrenlund.audiofool MANAGE_EXTERNAL_STORAGE allow`
- Cold start: `adb shell am force-stop com.mpaulrenlund.audiofool` then
  `adb shell am start -W -n com.mpaulrenlund.audiofool/.MainActivity`. Warm start: back
  out (the activity goes, the process stays) and start again.
- **SD card removal**: `adb shell sm list-volumes all`, then `adb shell sm unmount public:253,80`
  and `sm mount ...`. The app gets the broadcast and rescans; the tracks stay.
- Tags as read: a **debug** build logs one line per track (≤ 200 tracks) under the tag
  `AudioFoolScan`: `adb logcat -s AudioFoolScan:D`. The debug build is signed with the
  debug key, so uninstall before switching between debug and release.
- Screenshots: `adb exec-out screencap -p > shot.png`.

### Shipping a test build

The routine is the `/release` skill (`.claude/skills/release/SKILL.md`); the numbered routine it came from is in `design/progress-archive.md` (*HANDOFF.md as of 2026-11-11*). A build goes out as a GitHub pre-release
with the APK (`gh release create … --prerelease`), **only after `tools/build.sh` has said the
APK carries no Last.fm key** (since 2026-11-12; before that every APK carried it, and uploads
were allowed only while the repo was private). 0.8.1 alone went over USB (`adb -s
<serial> install -r dist/AudioFool-<version>.apk`), while the repo was public. Keep the notes
beside it (`dist/notes-<version>.md`), then add what only the phones can show to *To test on the
S24* / *To test on the M21* in `design/progress.md`.

### Testing the update pop-up on the emulator

Since 0.20.0 the check runs when the menus' Version row is tapped (spec 9), not when the app
opens: tap Version to start each look. The emulator can't reach GitHub (Zscaler), so a real
update is tested against a server on this PC (2026-11-12, spec 9): two throwaway release builds, signed with the release key, with
`-Paudiofool.updates.url=http://127.0.0.1:8765/releases.json` (which also allows plain http in
that build only), one versionCode apart; a `releases.json` in GitHub's shape offering the second
(its size, `sha256:` digest and a `http://127.0.0.1:8765/…` link); `python -I -m http.server 8765
--bind 127.0.0.1 --directory <that folder>`, with the sandbox off; and `adb -s <emulator> reverse
tcp:8765 tcp:8765`. **Not `10.0.2.2`**: Android 17 counts it as local network and drops an app's
packets to it without the `ACCESS_LOCAL_NETWORK` permission (the check timed out quietly). Install
the first, open the app, tap Version, and go through Update. The script used on 2026-11-12 set the version
lines with `sed`, built both, restored `app/build.gradle.kts`, and wrote the list. A later test build can reuse the code the emulator
already has (Android reinstalls an equal versionCode; 0.20.0's two test builds were both 63).
**Each new test build code uses up a versionCode** (58 to 60 went to test builds of 0.18.8 and 0.18.9 then), so the
emulator ends on a higher code than the last release: the next real build must be higher still. Never copy a test build to `dist/`:
`tools/build.sh` fails any build whose `UPDATES_URL` isn't empty.

### Checking a screen against the mockups

```bash
ffmpeg -i design/screens/s24-dark-album.png -i app/screenshots/s24-dark-album.png -filter_complex "[1]scale=384:832:flags=area[b];[0][b]hstack" cmp.png
```

ThemeLab draws the screens with the mockups' sample library (`ThemeLabFixtures`) and the
mockups' 28 dp status row and 20 dp handle as insets, so the two line up.

### Driving the emulator

- Tapping by text: `adb shell uiautomator dump /sdcard/ui.xml`, find the node whose `text="…"`
  starts with what you want, skipping `EditText` (the search field holds the query too),
  and tap the centre of its `bounds`.
- With the logo menu open (alphabetical since 0.7.0's follow-up; at the right since the logo
  moved there, 2026-11-10): Library Statistics at about (650, 282), then each row 126 px lower:
  Listening History (650, 408), Rescan Library (650, 534), Settings (650, 660), Theme (650, 786),
  Version (650, 912), which looks for a newer build (spec 9; from 0.20.0: the note "Checking for
  updates…", then the pop-up or a 2-second note; it opened the releases page in Chrome before). A tap at x = 320 misses the menu and closes it. **BACK on Artists leaves the app**: later taps land on the home screen. Release builds log no `AudioFoolScan` lines, so Statistics' track and format
  counts are the quick check that a rescan ran.
- A long list: generate tagged MP3s with ffmpeg (`-metadata artist=...`, `-c copy` from one
  silent file) and a `cover.jpg` per folder, then `adb push` them under `/sdcard/Music/`.
  Session 2 used 200 artists × 2 albums.
- Taps are in device pixels (1080 × 2400): a 360-wide screenshot is a third of that.
- Artists' letter strip sits near x = 1012 px; the mini player at about (300, 2210); the logo
  (at the right since 2026-11-10) at (1006, 137), and the ARTISTS / ALBUMS shuffle buttons at
  (996, 256). On Now Playing (the emulator's tall screen; pairs since 0.29.0) the heart (Like; found by content-desc "Like", whose state a uiautomator
  dump doesn't show) is near (111, 1917) with Lyrics under it (111, 2054), Shuffle (969, 1917) with EQ ("Equalizer") under it
  (969, 2054), Play (540, 1986); Genius is a tap on the title (near (270, 1120); a long-press until 2026-12-09), and a tap on the cover (540, 560) opens
  its menu, Bit-Perfect at about (715, 891). The sample songs are 2 s long and the menu closes
  at a song change: pause first.
- **`uiautomator dump` drops a text that holds quote marks** (the Route row's `speaker "…"`):
  take a screenshot to read those.
- **Measuring something that moves** (the seekbar's split): crop one pixel row of rapid
  screenshots with ffmpeg (`crop=1080:1:0:<y>`, `-f rawvideo -pix_fmt rgb24`) and find the
  colour edge with a few lines of node.
- The back gesture held, to see the predictive-back preview: the DOWN and 15 small MOVEs out to
  x = 800 in one `adb shell` call, wait a second, take the screenshot while it is still held, then
  the UP in a second call (checked 2026-12-12: the preview showed the screen underneath):

  ```bash
  mv=""; for x in 30 60 100 150 200 260 320 380 440 500 560 620 680 740 800; do mv="$mv; input motionevent MOVE $x 1200"; done
  adb -s emulator-5554 shell "input motionevent DOWN 3 1200$mv"
  sleep 1; adb -s emulator-5554 exec-out screencap -p > held.png
  adb -s emulator-5554 shell "input motionevent UP 800 1200"
  ```

  One MOVE to x = 400 (this line until 2026-12-12) shows only the system's back arrow, and 7 steps
  to 400 barely move the screen; which of the two (more steps, or the longer drag) matters wasn't
  tried. Let go and back happens either way.
- Frame times: `dumpsys gfxinfo com.mpaulrenlund.audiofool` (reset first). The headless
  emulator renders in software (~30 ms a frame for anything), so only the phones can judge
  smoothness.

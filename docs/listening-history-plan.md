# Plan: Listening History on AudioFool's own record (replacing Last.fm)

Written 2026-12-02 at the end of the desktop session that built it, for a new session
in this repo to start from. The desktop side is **done and in use**; this is the
phone's half.

## Why

Last.fm put reading a user's history (the API calls Listening History uses) behind Pro on
2026-12-01. The user asked for AudioFool's own listening history, from both apps, with
**plays and minutes**, and for Last.fm to be **replaced completely** in both apps.

## What is already true (don't redo)

- **The desktop records every listen** into month files and syncs them through a private
  GitHub repository, **`mpaulrenlund/audiofool-listens`** (folder `listens/`). It holds
  `desktop-<yyyy-MM>.json` and the user's whole Last.fm history as `lastfm-<yyyy-MM>.json`
  (13,220 plays from 7 Dec 2025, imported by `C:\MusicPlayer\tools\lastfm-import`).
- The desktop's Listening History and its new Settings › History Sync… window are built,
  installed and confirmed working by the user; its Last.fm is gone.

## The contract: read this first

**`C:\MusicPlayer\docs\listening-history.md`**: the rules, the file format and the sync,
which both apps must follow exactly. The code to port, with its tests:

| Desktop (C#, `C:\MusicPlayer\src\AudioFool.Core\History\`) | What it is |
|---|---|
| `Listen.cs` | the record (`at`, `device`, `title`, `artist`, `album`, `albumArtist`, `lengthMs`, `heardMs`) and `ListenRules` (a play = 60 s heard, or a shorter song to its last 2 s, never under half) |
| `ListenTracker.cs`, `ListenRecorder.cs` | heard time from the position (this repo's `PlayTracker` / `ListeningCounter` rules), a listen per song, saved every 30 s heard |
| `ListenLog.cs` | month files per device, merge (union; same listen → longer `heardMs` wins), stable serialisation |
| `ListenStats.cs` | the six periods, totals, top lists (grouped loosely by `ListeningMatch.Key`), recent plays, `HistoryTime.Ago` |
| `GitHubContents.cs`, `ListenSync.cs` | list / get (raw) / put on GitHub's contents API; per-file sync by git blob sha, with a state file |
| `ListeningMatch.cs` | already ported here (`core/.../scrobbling/ListeningMatch.kt`) |
| `tests/AudioFool.Core.Tests/HistoryTests.cs` | the tests to port with it |

The desktop wiring, for reference: `src/AudioFool/ViewModels/MainViewModel.History.cs`
(when it syncs), `ListeningHistoryViewModel.cs`, `HistorySyncViewModel.cs`.

## Decided by the user (2026-12-02)

- Sync through the private GitHub repository above, with a fine-grained token limited to
  that one repository (Contents: Read and write), entered on each device.
- A play = a minute heard; a song under a minute is a play when heard to its end.
  Minutes count every second heard, plays or not.
- Periods: Last Week, Last Month, Last 3 Months (7, 30, 90 days), Year to Date, Last Year
  (the previous calendar year), All Time.
- Last.fm's history imported (done, on the desktop side), minutes estimated from song
  lengths. Last.fm removed completely.

## Steps

1. **Core port** (`core/.../history/`, Kotlin, with the tests from `HistoryTests.cs`):
   `Listen` + rules, `ListenTracker`, `ListenLog` (with this repo's `SafeFile`),
   `ListenStats` + periods + `HistoryTime`, `GitHubContents` (`HttpURLConnection`, as
   `LastFmApi.kt` and `GitHubReleases.kt` do: **no new dependency**), `ListenSync`. Same
   JSON names and file names; `device` = **`phone`**. The two apps need not write identical
   bytes; sets are compared, not bytes.
2. **Recording**: a `PlayWatcher` (as `Listening.kt` is) feeding the tracker; listens in
   `no_backup/listens/`, saved every 30 s heard and when a listen ends. Android can kill the
   app without warning, so the 30 s save is what keeps a listen.
3. **Sync**: at start, after a play when the last sync is 5 minutes old, when Listening
   History opens, and when playback stops or the app goes to the background (there is no
   "close" on Android). Coroutines on the IO dispatcher; never on the main thread; a
   failed sync is logged (logcat) and retried by the next. The token is stored encrypted
   with the Android Keystore, as `LastFmStore.kt` stores Last.fm's session.
4. **Settings: the sync panel** replaces the Last.fm panel (spec §4.5). **UI: describe the
   plan to the user and wait for their OK before building.** The desktop's window, for
   reference: repository, token (masked), Save and Sync, Stop Syncing, a status line
   ("Last synced at 14:32."), the error in plain words, links to make a repository and a
   token.
5. **Listening History screen** (spec §4.7) on the record, read locally (no loading state),
   then a sync and a refresh. **UI plan first, then the user's OK.** The desktop's version:
   tiles that follow the period (Plays, Minutes, Artists, Albums, Songs), rows like
   "312 plays · 1,040 min", "· Phone" on the phone's recent plays, and a sync line.
6. **Remove Last.fm**: `core/.../scrobbling/` except `ListeningMatch` (move it), the app's
   `lastfm/`, the Settings panel, spec §7, its tests and ThemeLab cases, and its stored
   values (SharedPreferences `lastfm`, `no_backup/scrobbles.json`). Ask before deleting
   stored data on the phones.
7. Docs: spec §4.5, §4.7 and §7, `docs/code-map.md`, `design/progress.md`, `HANDOFF.md`.
   Then a release (version and notes confirmed with the user first).

## Open questions for the user (ask; don't guess)

1. **The period words on a phone**: the old screen used 7D · 1M · 3M · 6M · 12M · All
   because full words don't fit one row. Something like **1W · 1M · 3M · YTD · 2025 · All**?
2. **Two phones** (S24 and M21): both as device `phone` (recommended: simplest, and the
   merge copes with both writing one month file), or one name each so they can be told
   apart?
3. **Statistics' Listening time** (spec §4.6, `listening.json`): keep it as it is, or
   show the record's minutes instead?
4. Once no APK can carry Last.fm's key, should `tools/build.sh`'s key check go?

## Watch out for

- **This repo is public.** The token must never be in the code, an APK, a test or a log.
- Until the phone records its own listens, its plays still go to Last.fm only. A newer
  Last.fm export run through `C:\MusicPlayer\tools\lastfm-import` picks them up later
  without double counting (it skips scrobbles AudioFool recorded within 5 minutes).
- Files the phone doesn't recognise by name (`^[a-z0-9_]+-\d{4}-\d{2}\.json$`) are left alone.
- `lastfm` and `desktop` files are read like the phone's own; only `phone` files are the
  phone's to add to.

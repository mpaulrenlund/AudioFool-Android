package com.mpaulrenlund.audiofool.playback

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.mpaulrenlund.audiofool.core.equalizer.EqPreset
import com.mpaulrenlund.audiofool.core.format.Display
import com.mpaulrenlund.audiofool.core.library.AudioFormats
import com.mpaulrenlund.audiofool.core.library.LibraryRelocator
import com.mpaulrenlund.audiofool.core.library.Paths
import com.mpaulrenlund.audiofool.core.library.SafeFile
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.core.playback.AudioPathFacts
import com.mpaulrenlund.audiofool.core.playback.Interruptions
import com.mpaulrenlund.audiofool.core.playback.LibraryShuffle
import com.mpaulrenlund.audiofool.core.playback.OutputNames
import com.mpaulrenlund.audiofool.core.playback.OutputPath
import com.mpaulrenlund.audiofool.core.playback.OutputReadout
import com.mpaulrenlund.audiofool.core.playback.OutputRoute
import com.mpaulrenlund.audiofool.core.playback.PauseLog
import com.mpaulrenlund.audiofool.core.playback.PlayOrder
import com.mpaulrenlund.audiofool.core.playback.PlugGuard
import com.mpaulrenlund.audiofool.core.playback.RepeatMode
import com.mpaulrenlund.audiofool.core.playback.ResumePoint
import com.mpaulrenlund.audiofool.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

/**
 * The queue and what plays from it (spec 6.1): a tap on a song plays it with the
 * rest of its album after it; Previous, Next, shuffle and repeat follow the
 * desktop's `PlayOrder`; the output stage does the playing. Keeps [state] up to
 * date for the screens, and the system's controls through [onChange].
 *
 * Also holds what the phone asks of a player: audio focus (another app's sound
 * pauses or ducks it), and a pause when headphones are unplugged; and
 * Bit-Perfect (spec 6.2): the setting, greyed out where the route can't do it,
 * and the output opened again when either changes during playback.
 *
 * Main thread only; the output stage's news is posted here.
 */
class Player(
    private val context: Context,
    val state: NowPlaying,
    private val scope: CoroutineScope,
    private val resumePath: String,
    private val pausesPath: String,
    private val waveforms: WaveformReader,
    private val routes: OutputRoutes,
    private val settings: AppSettings,
) : OutputStage.Listener, RemoteOutput.Listener {
    private val main = Handler(Looper.getMainLooper())

    /**
     * The Cast device playing in the phone's place (Play On, 2026-12-04), or null. While it is
     * set the output stage is stopped: the queue, the order and the listening record stay
     * here, and each song goes to the device ([RemoteOutput.load]) as the last one ends.
     */
    private var remote: RemoteOutput? = null

    /** Songs in a row the device couldn't play: past [MAX_REMOTE_FAILURES], it stops trying. */
    private var remoteFailures = 0

    /** The session the shared output plays in, announced to EQ apps such as Wavelet while playing (2026-11-23). */
    private val effects = EffectsSession.create(context)

    private var engineMade = false
    private val engine: OutputStage by lazy {
        BassRuntime.initialise()
        engineMade = true
        OutputStage(this, routes, effects.id).also { it.setEqualizer(eq) }
    }
    private val audioManager = context.getSystemService(AudioManager::class.java)

    private var queue: List<Track> = emptyList()
    private val order = PlayOrder()

    /** The queue index being decoded; the one heard is [heardIndex]. */
    private var decodingIndex = -1
    private var heardIndex = -1

    /** Seeks sent to the output stage, to compare with its [OutputStage.seeksDone]. */
    private var seeksAsked = 0L

    /** True once the queue is in the output stage; false after a restore, until Play. */
    private var engaged = false

    private var waveformJob: Job? = null

    /** Called on any change the system's controls show (the media session). */
    var onChange: () -> Unit = {}

    /** Told what is heard while playing: the listening record (Listening History) and the listening time. */
    val watchers = ArrayList<PlayWatcher>()

    /** The track the watchers were last told started, by identity. */
    private var watchedTrack: Track? = null

    // The start (routes, the first readout) is the `init` near the class's end, after every field.


    // ---- what the screens and the system ask for ----

    /** A tap on a song (spec 2): it plays, with the rest of its album after it. */
    fun playFromAlbum(track: Track, albumTracks: List<Track>) {
        val index = albumTracks.indexOfFirst { it === track }.takeIf { it >= 0 }
            ?: albumTracks.indexOfFirst { it.filePath == track.filePath }
        if (index < 0) play(listOf(track), 0) else play(albumTracks, index)
    }

    /**
     * Artists' shuffle button (0.9.0, the user's request): [tracks] (the whole library,
     * [LibraryShuffle.queue]; one artist's songs from Albums' button, 2026-11-10) played
     * shuffled from a random song. Shuffle stays on, as if turned on in Now Playing;
     * turned off, the songs play on in their own order.
     * True when the random song is the one now playing (audio focus may say no).
     */
    fun shuffleAll(tracks: List<Track>): Boolean = play(tracks, LibraryShuffle.start(tracks.size), shuffle = true)

    fun play(tracks: List<Track>, index: Int) {
        play(tracks, index, state.shuffle)
    }

    /**
     * False, with nothing changed, when Android won't give the app the sound (a call ringing). The
     * sound is asked for first (0.33.4): the queue was replaced before a refusal, and the old song,
     * carrying on after the call, then played against a queue it wasn't in: its album went round
     * and round and Next did nothing.
     */
    private fun play(tracks: List<Track>, index: Int, shuffle: Boolean): Boolean {
        if (index !in tracks.indices) return false
        plugGuard.settled()
        if (remote == null && !requestFocus()) return false
        queue = tracks
        state.shuffle = shuffle
        order.reset(tracks.size, index, shuffle)
        startAt(index, 0)
        return true
    }

    fun playPause() = playPause("Pause in the app")

    /** [pausedBy]: which Pause it was, for Debug's Pauses. */
    fun playPause(pausedBy: String) {
        plugGuard.settled()
        if (state.isPlaying) pause(pausedBy) else resume()
    }

    /** Never started by a plug (0.2.3): see [PlugGuard]. */
    private val plugGuard = PlugGuard()

    /**
     * Play asked for from outside the app: a headset or Bluetooth key, the lock
     * screen, the notification. Ignored just after a USB or wired device came or went.
     */
    fun resumeFromSystem() {
        if (state.isPlaying) return
        if (!plugGuard.mayStart(SystemClock.elapsedRealtime())) {
            android.util.Log.i(TAG, "play from outside ignored: ${plugGuard.sincePlug(SystemClock.elapsedRealtime())} ms after a plug")
            return
        }
        resume()
    }

    /**
     * A USB DAC or headphones were plugged in (main thread): playing music pauses, so nothing
     * plays through them until the user presses Play (0.4.4, the user's call: music had moved
     * from the speaker to a just-plugged DAC by itself, loud).
     */
    private fun pluggedIn() {
        // Casting, the phone plays nothing: a plug changes nothing.
        if (!state.isPlaying || remote != null) return
        pause("a USB DAC or headphones were plugged in (or the DAC dropped out and came back)")
    }

    /** A USB or wired device came or went (main thread): a play from outside just before it is undone. */
    private fun plugged() {
        if (plugGuard.plugged(SystemClock.elapsedRealtime()) && state.isPlaying && remote == null) {
            pause("play from outside undone: a device was plugged in or out just after it")
        }
    }

    fun resume() {
        val track = state.track ?: return
        if (!engaged) {
            // After a restore or the end of the queue: open it now, from where it was held.
            val index = heardIndex.takeIf { it in queue.indices } ?: return
            if (queue[index] !== track) return
            if (remote == null && !requestFocus()) return
            startAt(index, state.heldPositionMs)
            return
        }
        remote?.let {
            it.play()
            setPlaying()
            return
        }
        // Refused (a call ringing), an interruption still carries on when it is over.
        if (!requestFocus()) return
        interruptions.settled()
        engine.resume()
        setPlaying()
    }

    /** [why] goes to Debug's Pauses (0.33.3): every way the music stops says which it was. */
    fun pause(why: String) {
        wontCarryOn(why)
        pauseFor(why)
    }

    /** Paused for another app's sound and waiting to carry on, the music now won't: Debug's Pauses says why. */
    private fun wontCarryOn(why: String) {
        if (interruptions.settled()) note("won't carry on after the other app's sound: $why")
        followUnplugs()
    }

    /** The pause itself; an interruption's own ([onFocusChange]) comes here, so it can carry on after. */
    private fun pauseFor(why: String) {
        plugGuard.settled()
        if (engaged) remote?.pause() ?: engine.pause()
        state.heldPositionMs = positionMs()
        setPaused(why)
        save()
    }

    /** Next (desktop's rule): the next in the play order, wrapping only with Repeat All. */
    fun next() {
        if (queue.isEmpty()) return
        val target = order.next(heardIndex, wrap = state.repeat == RepeatMode.All)
        if (target >= 0) jumpTo(target, forward = true)
    }

    /**
     * Previous (desktop's rule): restarts the song if more than three seconds in,
     * otherwise steps back; at the start of the order, restarts.
     */
    fun previous() {
        if (queue.isEmpty()) return
        if (positionMs() > 3000) {
            seek(0)
            return
        }
        stepBack()
    }

    /**
     * Back a song however far into this one (Now Playing's swipe right, 2026-11-11,
     * the user's call): Previous without its three seconds. At the start of the
     * order, restarts, as Previous does.
     */
    fun stepBack() {
        if (queue.isEmpty()) return
        val target = order.previous(heardIndex, wrap = state.repeat == RepeatMode.All)
        if (target < 0) seek(0) else jumpTo(target, forward = false)
    }

    fun seek(ms: Long) {
        val track = state.track ?: return
        val to = ms.coerceIn(0, maxOf(0, track.durationMs))
        state.heldPositionMs = to
        if (engaged) {
            val r = remote
            if (r != null) {
                r.seek(to)
            } else {
                seeksAsked++
                engine.seek(to)
            }
        }
        save()
        onChange()
    }

    /** Shuffle on or off, keeping the song that plays (desktop's PlayOrder). */
    fun toggleShuffle() {
        state.shuffle = !state.shuffle
        if (queue.isNotEmpty()) {
            order.reset(queue.size, heardIndex.coerceAtLeast(0), state.shuffle)
            // Casting, the next song is worked out when this one ends.
            if (engaged && remote == null) engine.setUpcoming(upcomingAfter(decodingIndex))
        }
        save()
        onChange()
    }

    /**
     * A volume is being ejected (spec 8: the SD card can go at any time). Android
     * ends any process still holding a file open on it a moment later, so its
     * songs are let go at once: one playing (or being decoded) stops, paused where
     * it was heard, and one opened ahead for a gapless join is dropped. Its songs
     * stay in the queue, unavailable until the card is back.
     */
    fun letGoOf(root: String) {
        val on = { t: Track -> LibraryRelocator.isUnder(t.filePath, root) }
        // The seekbar's waveform may be decoding the song shown, paused or not (a restored
        // queue too): it stops at its next block and lets go of the file (2026-12-10).
        state.track?.let { if (on(it)) waveformJob?.cancel() }
        if (!engaged) return
        remote?.let { r ->
            // Casting: the device stops fetching the song (the server lets go of the file itself).
            val heard = queue.getOrNull(heardIndex)
            if (heard != null && on(heard)) {
                state.heldPositionMs = positionMs()
                r.pause()
                engaged = false
                setPaused(EJECTED)
                save()
                onChange()
            }
            return
        }
        val heard = queue.getOrNull(heardIndex)
        val decoding = queue.getOrNull(decodingIndex)
        if ((heard != null && on(heard)) || (decoding != null && on(decoding))) {
            state.heldPositionMs = positionMs()
            engine.stop()
            engaged = false
            setPaused(EJECTED)
            save()
            onChange()
        } else {
            engine.setUpcoming(upcomingAfter(decodingIndex).filterNot(on))
        }
    }

    /**
     * Edit Tags saved [track]'s file (spec 5.4): the screens and the system's
     * controls show its new tags at once, and a listen of it carries on, recorded
     * under them (the desktop's `TrackRetagged`). The queue keeps its own copies:
     * playback matches songs by identity, and a song saved on a copy keeps playing
     * from the file it opened.
     */
    fun retagged(track: Track) {
        state.retagged(track)
        val playing = state.track
        if (playing != null && Paths.same(playing.filePath, track.filePath)) watchers.forEach { it.retagged(track) }
        onChange()
    }

    /** Where in the heard track the speakers are. */
    fun positionMs(): Long {
        // Paused, the place is held (pause and seek set it), and the screens recompose on it.
        remote?.let { r ->
            if (!engaged || !state.isPlaying) return state.heldPositionMs
            val track = state.track ?: return state.heldPositionMs
            return r.positionMs().coerceIn(0, maxOf(0, track.durationMs))
        }
        if (!engaged || !engineMade || !state.isPlaying) return state.heldPositionMs
        // A seek the output hasn't carried out yet: where it is going, not where it was (0.4.1, the S24).
        if (engine.seeksDone < seeksAsked) return state.heldPositionMs
        val heard = engine.heard
        val track = state.track
        return if (track != null && heard.track === track) heard.positionMs.coerceIn(0, maxOf(0, track.durationMs)) else state.heldPositionMs
    }

    /** For the debug panel: how tracks joined, and whether the output ran dry while fed. */
    fun outputStats(): String =
        if (!engineMade) "–"
        else "${engine.gaplessJoins} gapless joins · ${engine.formatReopens} reopened for a new format · ${engine.underruns} underruns · ${engine.fadedCuts} cuts faded"

    /** For audio focus: ducked while another app speaks briefly. */
    private fun setVolume(level: Float) {
        if (engineMade) engine.setVolume(level)
    }

    // ---- the built-in equalizer (2026-12-08, spec 6.7) ----

    /** The equalizer's preset while it is on, or null: what the output stage runs. */
    private var eq: EqPreset? = null

    /** A preset that changes the sound runs: the readout says "· EQ" and the audio path names it. */
    private val eqRuns: Boolean get() = eq?.let { it.isSupported && !it.isFlat } == true

    /** The Equalizer screen moved something, or turned it on or off: heard from the next chunk on. */
    fun setEqualizer(preset: EqPreset?) {
        eq = preset
        if (engineMade) engine.setEqualizer(preset)
        showOutput()
    }

    // ---- Bit-Perfect (spec 6.2, 6.4) ----

    /** The cover menu's Bit-Perfect row and the Settings chip: on or off, saved; nothing where it is greyed out. */
    fun toggleBitPerfect() {
        if (routes.greyed || remote != null) return
        val on = !routes.bitPerfectOn
        // 0.4.4, the user's call after Bit-Perfect off came back far too loud on the S24: with the
        // driver holding the DAC, BP off pauses; Android then sets the DAC's volume its own way, and
        // the user plays on when ready.
        if (!on && state.isPlaying && routes.driver?.holding == true) pause("Bit-Perfect turned off with a USB DAC playing")
        settings.setBitPerfect(on)
        routes.bitPerfectOn = on
        state.bitPerfect = on
        if (engaged && engineMade) engine.reconfigure() else if (!on) routes.clearMixer()
        showRoute()
        onChange()
    }

    /** A USB DAC, headphones or Bluetooth came or went (main thread). */
    private fun routeChanged() {
        // Android moves a shared output by itself; a bit-perfect one (or one that
        // could now be) is opened again the new route's way.
        if (remote == null && engaged && engineMade && (routes.bitPerfectOn || engine.openedPath != OutputPath.Shared)) engine.reconfigure()
        showRoute()
    }

    private fun showRoute() {
        // Casting, the device does its own conversion: Bit-Perfect can't apply (spec 6.6).
        state.bitPerfectGreyed = routes.greyed || remote != null
        showOutput()
        // The system output's rate settles once the track plays: look again shortly.
        main.removeCallbacks(readoutAgain)
        main.postDelayed(readoutAgain, READOUT_SETTLE_MS)
    }

    private val readoutAgain = Runnable { showOutput() }

    /** The debug screen's emulator switch ([OutputRoutes.pretend]): off, Headphones, USB, off. */
    fun cyclePretendRoute() {
        routes.setPretend(
            when (routes.pretend) {
                null -> OutputRoute.Headphones
                OutputRoute.Headphones -> OutputRoute.Usb
                else -> null
            },
        )
    }

    val pretendRoute: String get() = routes.pretend?.let { if (it == OutputRoute.Usb) "USB (made-up bit-perfect mixer)" else it.label } ?: "off: the real route"

    /** For the debug screen: the route, the USB mixer and what the system reports, for the user to send back. */
    fun outputDetails(): List<Pair<String, String>> {
        val opened = if (engineMade) engine.openedFormat else null
        val asked = if (engineMade) engine.askedFormat else null
        return listOf(
            "Route" to "${routes.route.label} · ${routes.deviceSummary()}",
            "Phone" to "${Build.MANUFACTURER} · ${Build.BRAND} · ${Build.MODEL}" +
                if (routes.speakerIsHeadphones) " · speaker taken as headphones" else "",
            "Bit-Perfect" to "${if (routes.bitPerfectOn) "on" else "off"} · way here: ${routes.way.name}" +
                if (routes.greyed) " (greyed)" else "",
            "Opened as" to (opened?.let { "${engine.openedPath.name} · ${describe(it)}" + if (it.dop) " · DoP" else "" } ?: "–"),
            "Equalizer" to (if (engineMade) "${engine.eqSummary} · ${engine.eqClipped} samples clipped since start" else if (eqRuns) "${eq?.name} (opens at Play)" else "off"),
            "System output" to routes.systemOutputRate().let { if (it > 0) Display.sampleRate(it) else "–" } +
                " (mixer property ${audioManager.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE) ?: "–"} Hz)" +
                if (fiioRate > 0) " · FiiO reports ${Display.sampleRate(fiioRate)}" else "",
            "Direct" to (asked?.let { "${describe(it)}: ${routes.directSupport(it)}" } ?: "–"),
            "USB mixers" to routes.mixerSummary(),
            "Mixer set" to "${routes.preferredMixer()}${routes.lastMixerNote.takeIf { it.isNotEmpty() }?.let { " · last: $it" } ?: ""}",
            "FiiO jack" to (if (fiioJackType < 0) "nothing yet (FiiO says at a plug or unplug)"
                else "type $fiioJackType → ${OutputNames.headphones(isFiio = true, fiioJack = fiioJackType)}") +
                " · " + (fiioJackHeard?.let { "last from FiiO $it" } ?: "nothing from FiiO since the app started"),
            "Plug guard" to (plugGuard.sincePlug(SystemClock.elapsedRealtime())?.let { "last plug ${Display.time(it)} ago" } ?: "no plug yet") +
                " · ${plugGuard.ignored} plays ignored · ${plugGuard.undone} undone",
        )
    }

    // ---- resume (spec 6.1) ----

    /**
     * Puts back the queue saved last time, paused where it was heard, once the
     * library is there to find its songs in. Only once, and only when nothing has
     * been played since the app started.
     */
    fun restore(restored: ResumePoint.Restored) {
        if (queue.isNotEmpty()) return
        queue = restored.queue
        state.shuffle = restored.shuffle
        // Repeat stays off (2026-11-12, the user's call: Now Playing's Repeat button made way for
        // the heart); the resume point no longer keeps it (2026-12-10).
        state.repeat = RepeatMode.Off
        if (!(restored.shuffle && order.restore(restored.order))) order.reset(queue.size, restored.index, restored.shuffle)
        heardIndex = restored.index
        decodingIndex = restored.index
        engaged = false
        state.heldPositionMs = restored.positionMs
        showHeard(restored.index)
        onChange()
    }

    /** What was saved last time, or null. Reads a file: off the main thread. */
    fun readResumePoint(): ResumePoint? =
        SafeFile.read(resumePath, System.currentTimeMillis()) { bytes -> ResumePoint.decode(bytes) }.first

    /** Writes the resume point: one save at a time, in the order they were asked. */
    private val saving = Dispatchers.IO.limitedParallelism(1)

    /** The newest save asked for; one still waiting behind a newer one is skipped. */
    private val savesAsked = AtomicLong()

    /**
     * Saves what to reopen to. A few hundred bytes for an album, but a few MB for the
     * whole library shuffled (Artists' shuffle button, 0.9.0: 27,000 paths on the M21),
     * so the paths are gathered and encoded off the main thread, and of several saves
     * asked in a row only the newest is written.
     */
    fun save() {
        val index = heardIndex
        if (index !in queue.indices) return
        // The queue is replaced, never changed in place, so it can be read on the way.
        val tracks = queue
        val positionMs = positionMs()
        val shuffle = state.shuffle
        val playOrder = if (shuffle) order.order else emptyList()
        val asked = savesAsked.incrementAndGet()
        scope.launch(saving) {
            if (asked != savesAsked.get()) return@launch
            val point = ResumePoint(tracks.map { it.filePath }, index, positionMs, shuffle, playOrder)
            try {
                SafeFile.write(resumePath) { it.write(point.encode()) }
            } catch (e: IOException) {
                // Next save tries again.
            }
        }
    }

    // ---- the output stage's news (its thread) ----

    // News the output stage sent before Play On stopped it is old by the time it lands: dropped while casting.

    override fun onDecoding(track: Track) = main.post {
        if (remote != null) return@post
        val index = indexOf(track, near = decodingIndex)
        if (index < 0) return@post
        decodingIndex = index
        engine.setUpcoming(upcomingAfter(index))
    }.let { }

    override fun onHeard(track: Track?) = main.post {
        if (track == null || remote != null) return@post
        val index = indexOf(track, near = heardIndex)
        if (index < 0) return@post
        android.util.Log.i(TAG, "heard ${track.displayTitle} · ${outputStats()}")
        heardIndex = index
        showHeard(index)
        save()
        onChange()
    }.let { }

    override fun onSkipped(tracks: List<Track>) = main.post {
        state.skippedLog = (tracks.map { it.filePath.substringAfterLast('/') + ": " + Decoder.lastError } + state.skippedLog).take(LOG_SIZE)
    }.let { }

    override fun onOpened(track: Track, asked: PcmFormat, opened: PcmFormat, path: OutputPath) = main.post {
        val how = if (path == OutputPath.Shared) "" else " (${path.name})"
        val line = "${track.displayTitle} (${track.kind}): ${describe(asked)} → output ${describe(opened)}$how"
        android.util.Log.i(TAG, "opened $line · ${routes.route.label}")
        state.openedLog = (listOf(line) + state.openedLog).take(LOG_SIZE)
        // A new output: FiiO's rate is the old one's until it reports again.
        fiioRate = 0
        showRoute()
    }.let { }

    override fun onOutputLost() = main.post {
        if (remote != null) return@post
        // The driver's note says how the stream went: "stopped 44.1 kHz…: 50 errors · …".
        if (state.isPlaying) pause("the USB DAC stopped answering AudioFool's driver (${routes.driver?.note})")
    }.let { }

    override fun onFinished(why: String) = main.post {
        if (remote != null) return@post
        // The end of the queue: back to its start, paused, so Play plays it again.
        setPaused(why)
        engaged = false
        effects.close()
        watchedTrack = null
        watchers.forEach { it.stopped() }
        val first = order.order.firstOrNull() ?: return@post
        heardIndex = first
        decodingIndex = first
        state.heldPositionMs = 0
        showHeard(first)
        save()
        onChange()
    }.let { }

    // ---- inside ----

    /** Plays the queue from [index]: the caller has the sound already ([requestFocus]), unless casting. */
    private fun startAt(index: Int, positionMs: Long) {
        remote?.let { r ->
            // Casting: no audio focus (the phone makes no sound); the device fetches the song.
            engaged = true
            heardIndex = index
            decodingIndex = index
            state.heldPositionMs = positionMs
            showHeard(index)
            r.load(queue[index], positionMs, play = true)
            logSent(queue[index], r)
            setPlaying()
            save()
            return
        }
        interruptions.settled()
        val wrap = state.repeat == RepeatMode.All
        val candidates = order.candidates(index, forward = true, wrap = wrap).map { queue[it] }
        engaged = true
        heardIndex = index
        decodingIndex = index
        state.heldPositionMs = positionMs
        showHeard(index)
        engine.start(candidates, positionMs, play = true)
        setPlaying()
    }

    private fun jumpTo(index: Int, forward: Boolean) {
        val candidates = order.candidates(index, forward, wrap = state.repeat == RepeatMode.All).map { queue[it] }
        heardIndex = index
        decodingIndex = index
        state.heldPositionMs = 0
        showHeard(index)
        if (engaged) {
            val r = remote
            if (r != null) {
                r.load(queue[index], 0, play = state.isPlaying)
                logSent(queue[index], r)
            } else {
                engine.start(candidates, 0, play = state.isPlaying)
            }
        }
        save()
        onChange()
    }

    // ---- Play On: a Cast device in the phone's place (spec 6.6; 2026-12-04, the user's request) ----

    /** The device playing in the phone's place, or null. */
    val castingTo: String? get() = remote?.name

    /**
     * Hands the queue to [output] (Play On): the phone stops, and the song goes on on the
     * device from where it was heard, playing if it was. With nothing queued, the device
     * waits for the first song.
     */
    fun castTo(output: RemoteOutput) {
        if (remote === output) return
        val wasPlaying = state.isPlaying
        val at = positionMs()
        remote?.let { it.listener = null }
        if (engaged && engineMade && remote == null) engine.stop()
        effects.close()
        unregisterNoisy()
        audioManager.abandonAudioFocusRequest(focusRequest)
        interruptions.settled()
        remote = output
        remoteFailures = 0
        output.listener = this
        state.castingTo = output.name
        engaged = false
        state.heldPositionMs = at
        android.util.Log.i(TAG, "casting to ${output.name}")
        if (heardIndex in queue.indices && queue[heardIndex] === state.track) {
            engaged = true
            output.load(queue[heardIndex], at, play = wasPlaying)
            logSent(queue[heardIndex], output)
        }
        // The state as it is: playing on the device if it was here.
        if (!wasPlaying) setPaused("Play On chosen")
        showRoute()
        save()
        onChange()
    }

    /**
     * Back to the phone (Play On › This Phone, or the device went away): the song goes on here
     * from where the device was, playing if it was and [playHere]; paused otherwise.
     */
    fun stopCasting(playHere: Boolean) {
        val r = remote ?: return
        val wasPlaying = state.isPlaying
        val at = positionMs()
        r.listener = null
        remote = null
        state.castingTo = null
        engaged = false
        state.heldPositionMs = at
        android.util.Log.i(TAG, "casting to ${r.name} ended at ${Display.time(at)}")
        setPaused("Play On ended: back on the phone")
        showRoute()
        if (wasPlaying && playHere) resume() else {
            save()
            onChange()
        }
    }

    override fun onRemoteEnded() {
        remoteFailures = 0
        advanceRemote()
    }

    override fun onRemoteFailed(why: String) {
        val track = state.track
        android.util.Log.i(TAG, "the Cast device couldn't play ${track?.displayTitle}: $why")
        if (track != null) state.skippedLog = (listOf(track.filePath.substringAfterLast('/') + ": Cast: " + why) + state.skippedLog).take(LOG_SIZE)
        // As a song that won't open is passed over here: the next one, unless several in a row failed.
        if (++remoteFailures > MAX_REMOTE_FAILURES) {
            state.heldPositionMs = 0
            engaged = false
            setPaused("the Cast device couldn't play several songs in a row: $why")
            onChange()
            return
        }
        advanceRemote()
    }

    override fun onRemotePlaying(playing: Boolean) {
        if (remote == null || !engaged || state.isPlaying == playing) return
        if (!playing) state.heldPositionMs = positionMs()
        if (playing) setPlaying() else setPaused("paused on the Cast device")
        save()
    }

    /** The device's song ended: the next in the play order (Repeat One: the same), or the queue's end as [onFinished]. */
    private fun advanceRemote() {
        val r = remote ?: return
        val next = upcomingAfter(heardIndex).firstOrNull()?.let { indexOf(it, near = heardIndex) } ?: -1
        if (next < 0) {
            engaged = false
            setPaused(OutputStage.QUEUE_ENDED)
            watchedTrack = null
            watchers.forEach { it.stopped() }
            val first = order.order.firstOrNull() ?: return
            heardIndex = first
            decodingIndex = first
            state.heldPositionMs = 0
            showHeard(first)
            save()
            onChange()
            return
        }
        heardIndex = next
        decodingIndex = next
        state.heldPositionMs = 0
        showHeard(next)
        r.load(queue[next], 0, play = true)
        logSent(queue[next], r)
        if (!state.isPlaying) setPlaying()
        save()
        onChange()
    }

    /** The debug panel's Opened log: how the song went to the device. */
    private fun logSent(track: Track, r: RemoteOutput) {
        val line = "${track.displayTitle} (${track.kind}) → ${r.name}: ${r.lastSent}"
        android.util.Log.i(TAG, "cast $line")
        state.openedLog = (listOf(line) + state.openedLog).take(LOG_SIZE)
    }

    /** What the output stage tries after [index]: the same song for Repeat One, else the play order's next ones. */
    private fun upcomingAfter(index: Int): List<Track> {
        if (index !in queue.indices) return emptyList()
        if (state.repeat == RepeatMode.One) return listOf(queue[index])
        val wrap = state.repeat == RepeatMode.All
        val next = order.next(index, wrap)
        return if (next < 0) emptyList() else order.candidates(next, forward = true, wrap = wrap).map { queue[it] }
    }

    private fun showHeard(index: Int) {
        val track = queue[index]
        val changed = state.track !== track
        state.track = track
        state.queueIndex = order.positionOf(index).takeIf { state.shuffle && it >= 0 } ?: index
        state.queueSize = queue.size
        if (changed) {
            showRoute()
            loadWaveform(track)
        }
    }

    private fun loadWaveform(track: Track) {
        waveformJob?.cancel()
        state.waveform = null
        waveformJob = scope.launch {
            val levels = withContext(Dispatchers.IO) { runCatching { waveforms.levels(track) }.getOrNull() }
            withContext(Dispatchers.Main) { if (state.track === track) state.waveform = levels }
        }
    }

    /** The readout and the audio path panel's facts, from the same moment. */
    private fun showOutput() {
        state.readout = readoutFor(state.track)
        state.audioPath = audioPathFor(state.track)
    }

    /**
     * What the audio path panel says (spec 6.5; 2026-11-23, the user's request): the
     * readout's facts ([readoutFor]) with the song's own and the decoder's. The rate the
     * device runs at is the readout's: the mixer entry's or the driver's for those ways,
     * else the system output's (FiiO's reported one on its jack). Null with no song.
     */
    private fun audioPathFor(track: Track?): AudioPathFacts? {
        track ?: return null
        // Casting: the path is the device's own, and the panel has nothing true to say (spec 6.6).
        if (remote != null) return null
        val route = routes.route
        val opened = if (engineMade) engine.openedFormat else null
        val asked = if (engineMade) engine.askedFormat else null
        val path = if (opened != null) engine.openedPath else null
        val fiio = route == OutputRoute.Headphones && routes.speakerIsHeadphones
        val system = if (fiio) OutputReadout.hardwareRate(routes.systemOutputRate(), fiioRate) else routes.systemOutputRate()
        val dsd = AudioFormats.isDsd(track.filePath)
        return AudioPathFacts(
            format = if (dsd) "DSD" else track.kind,
            channels = asked?.channels ?: 0,
            bitrateKbps = track.bitrate,
            songRate = track.sampleRate ?: 0,
            songBits = track.bitDepth ?: 0,
            isDsd = dsd,
            bassVersion = BassRuntime.version,
            addOn = BassRuntime.addOnOf(track),
            decodedRate = asked?.sampleRate ?: 0,
            dop = asked?.dop == true,
            outputName = OutputNames.of(route, routes.deviceName, Build.MODEL, routes.speakerIsHeadphones, fiioJackType),
            route = route,
            path = path,
            byDriver = opened != null && engine.openedByDriver,
            sentRate = opened?.sampleRate ?: 0,
            sentBits = opened?.bits ?: 0,
            sentFloat = opened?.encoding == AudioFormat.ENCODING_PCM_FLOAT,
            deviceRate = if (path == OutputPath.BitPerfect || path == OutputPath.RateMatched) opened?.sampleRate ?: 0 else system,
            // Only the shared output plays in the session announced to EQ apps (OutputStage.openOutput).
            eqApps = path == OutputPath.Shared && effects.id > 0,
            eq = eq?.name?.takeIf { eqRuns },
        )
    }

    /**
     * The readout (spec 6.3): the route, then the rate and depth, then a note
     * ([OutputReadout]). A mixer entry's rate and depth are what was set; the
     * shared output and the M21's way read the rate the system's media output
     * runs at, and its depth isn't something Android tells an app, so the shared
     * readout leaves it out (the desktop's does the same when WASAPI doesn't say).
     */
    private fun readoutFor(track: Track?): String {
        val plain = plainReadoutFor(track)
        // The built-in equalizer runs on the phone's own output only: not while casting, never on DoP.
        if (remote != null) return plain
        val dop = (if (engineMade) engine.openedFormat?.dop else null) == true
        return OutputReadout.withEq(plain, eqRuns, dop)
    }

    private fun plainReadoutFor(track: Track?): String {
        // Casting (spec 6.6): the device's name and how it is reached.
        remote?.let { return "${it.name} · $CAST_NOTE" }
        val route = routes.route
        val opened = if (engineMade) engine.openedFormat else null
        val asked = if (engineMade) engine.askedFormat else null
        val source = asked?.sampleRate ?: track?.sampleRate ?: 0
        // The DAC's own name, or the jack in use (0.2.5, the user's call).
        val name = OutputNames.of(route, routes.deviceName, Build.MODEL, routes.speakerIsHeadphones, fiioJackType)
        // Nothing heard (the M21 unplugged, 0.2.6): no rate or note after it.
        if (name == OutputNames.NO_OUTPUT) return name
        if (opened == null) return OutputReadout.describe(name, OutputPath.Shared, routes.systemOutputRate(), 0, source, false)
        // A FiiO's own headphone out: the rate FiiO says its DAC runs at, once it has said (0.1.5).
        val fiio = route == OutputRoute.Headphones && routes.speakerIsHeadphones
        val rate = if (fiio) OutputReadout.hardwareRate(routes.systemOutputRate(), fiioRate) else routes.systemOutputRate()
        // The music's depth, not the slot's: the M21 sends 24-bit in 32-bit slots (2026-11-11, the user's call).
        val bits = OutputReadout.shownBits(asked?.let { OutputRoutes.sourceBits(it) } ?: 0, opened.bits)
        return when (val path = engine.openedPath) {
            OutputPath.BitPerfect, OutputPath.RateMatched -> OutputReadout.describe(name, path, opened.sampleRate, bits, source, opened.dop)
            OutputPath.SourceRate -> OutputReadout.describe(name, path, rate, bits, source, false)
            OutputPath.Shared -> OutputReadout.describe(name, path, rate, 0, source, false)
        }
    }

    private fun indexOf(track: Track, near: Int): Int {
        if (near in queue.indices && queue[near] === track) return near
        return queue.indexOfFirst { it === track }
    }

    private fun setPlaying() = playingChanged(true)

    /** Nothing plays any more, and [why]: the one way there, so no stop goes unexplained (0.33.3). */
    private fun setPaused(why: String) {
        if (state.isPlaying) {
            val at = positionMs()
            // At the queue's end nothing is heard any more: no place to name.
            val where = state.shownTrack?.takeIf { why != OutputStage.QUEUE_ENDED }?.let { " · “${it.displayTitle}” at ${Display.time(at)}" } ?: ""
            note(why + where)
        }
        playingChanged(false)
    }

    private fun playingChanged(playing: Boolean) {
        if (state.isPlaying == playing) return
        state.isPlaying = playing
        tellAndroid(playing)
        main.removeCallbacks(letGoOfDac)
        if (playing) {
            // Casting, the phone makes no sound: no effects session, and an unplug doesn't pause the device.
            if (remote == null) effects.open()
            main.removeCallbacks(periodicSave)
            main.postDelayed(periodicSave, SAVE_EVERY_MS)
            main.removeCallbacks(tick)
            main.post(tick)
        } else {
            main.removeCallbacks(periodicSave)
            main.removeCallbacks(tick)
            main.postDelayed(letGoOfDac, LET_GO_OF_DAC_MS)
        }
        followUnplugs()
        onChange()
    }

    /** Paused a while with the driver holding the USB DAC: it goes back to Android (the user's call, 0.4.0). */
    private val letGoOfDac = Runnable {
        if (!state.isPlaying && engaged && engineMade && routes.driver?.holding == true) engine.letGo()
    }

    /** The driver holds the USB DAC (playing, or paused under a minute): the service stays in the foreground meanwhile (0.4.7). */
    val holdingDac: Boolean get() = routes.driver?.holding == true

    /** Paused and the app swiped away (0.4.7) or out of sight (0.4.8): the DAC goes back to Android now rather than after the minute. */
    fun letGoOfDacNow() = letGoOfDac.run()

    /** The service has gone (swiped away while paused): EQ apps let go of the session until the next Play. */
    fun closeEffects() = effects.close()

    /** The driver took or gave back the DAC, or it came or went: the readout and BP's state. */
    fun usbChanged() = showRoute()

    /** Android allowed the app the DAC: playing with Bit-Perfect on, it now goes through the driver. */
    fun usbAllowed() = routeChanged()

    /**
     * While playing, the watchers hear where the speakers are, as the desktop's
     * scrobbler does from its 250 ms position timer. The heard track and its
     * place come from the same timeline, so across a gapless join they change
     * together.
     */
    private val tick = object : Runnable {
        override fun run() {
            if (!state.isPlaying) return
            val track = state.track
            if (track != null) {
                // With the tags Edit Tags saved since it was queued (spec 5.4).
                val shown = state.shown(track) ?: track
                if (track !== watchedTrack) {
                    watchedTrack = track
                    watchers.forEach { it.started(shown) }
                }
                val position = positionMs()
                watchers.forEach { it.position(shown, position) }
            }
            main.postDelayed(this, TICK_MS)
        }
    }

    /** While playing, the place is saved now and then, so a phone that kills the app loses little. */
    private val periodicSave = object : Runnable {
        override fun run() {
            if (!state.isPlaying) return
            save()
            main.postDelayed(this, SAVE_EVERY_MS)
        }
    }

    // ---- why it paused, for Debug (0.33.3) ----

    private val pauses = PauseLog()

    /** The saved entries are in: until then nothing is written over them. */
    private var pausesRead = false

    /**
     * A line in Debug's Pauses, with the time: why the music stopped, or something that may
     * explain a stop. Saved at once: Android ending the app is one of the causes looked for.
     */
    fun note(text: String) {
        android.util.Log.i(TAG, "pauses: $text")
        pauses.add(System.currentTimeMillis(), text)
        pausesChanged()
    }

    private fun pausesChanged() {
        state.pauseLog = pauses.entries.map { PauseLog.line(it) }
        if (!pausesRead) return
        val bytes = pauses.encode()
        scope.launch(saving) {
            try {
                SafeFile.write(pausesPath) { it.write(bytes) }
            } catch (e: IOException) {
                // The next one tries again.
            }
        }
    }

    /** The pauses of earlier starts, read in the background. */
    private fun readPauses() {
        scope.launch(saving) {
            val saved = SafeFile.read(pausesPath, System.currentTimeMillis()) { PauseLog.decode(it) }.first
            withContext(Dispatchers.Main) {
                pausesRead = true
                if (!saved.isNullOrEmpty()) pauses.addOlder(saved)
                if (pauses.entries.isNotEmpty()) pausesChanged()
            }
        }
    }

    /** Kept by Android with the record of how the app ended ([AppExits]): was it playing? */
    private fun tellAndroid(playing: Boolean) {
        runCatching { context.getSystemService(ActivityManager::class.java).setProcessStateSummary(AppExits.summary(playing)) }
    }

    // ---- audio focus and unplugging (spec 6.1) ----

    /** Whether the music carries on once another app's sound is over. */
    private val interruptions = Interruptions()

    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        .setOnAudioFocusChangeListener({ change -> onFocusChange(change) }, main)
        .setWillPauseWhenDucked(false)
        .build()

    private fun requestFocus(): Boolean =
        (audioManager.requestAudioFocus(focusRequest) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED).also {
            if (!it) note("didn't start: Android wouldn't give AudioFool the sound (a call, or another app holding it)")
        }

    /**
     * A USB DAC or headphones were plugged in as the interruption began. Gone when it ends, they were
     * pulled out meanwhile, whether or not [noisy] heard (0.33.4): as a call covers the app, the
     * Bit-Perfect driver hands the DAC back, and an unplug signal in the next 12 s counts as its own.
     */
    private var pluggedWhenInterrupted = false

    /** Paused for another app's sound, to carry on after it. Already paused for one, the first one's terms stand. */
    private fun interrupted(why: String) {
        interruptions.began(state.isPlaying)
        if (!state.isPlaying) return
        pluggedWhenInterrupted = routes.pluggedIn
        pauseFor(why)
    }

    private fun onFocusChange(change: Int) {
        // Casting, the phone's own sounds don't touch the device (focus was given up at castTo).
        if (remote != null) return
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                wontCarryOn("another app took the sound to keep")
                if (state.isPlaying) pause("another app took the sound to keep (it started playing)")
                audioManager.abandonAudioFocusRequest(focusRequest)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                // A call or a voice assistant: carry on when it is over.
                interrupted("another app took the sound for a while (a call, an assistant, a voice message)")
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> if (engineMade && engine.fixedVolume) {
                // A bit-perfect path is never turned down: pause for the prompt instead.
                interrupted("another app's short sound (a notification or a spoken prompt), which Bit-Perfect can't play under")
            } else {
                setVolume(DUCKED)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                setVolume(1f)
                if (pluggedWhenInterrupted && !routes.pluggedIn) wontCarryOn("the DAC or headphones it was playing to are gone")
                if (interruptions.over()) {
                    note("carried on: the other app's sound is over")
                    resume()
                    followUnplugs()
                }
            }
        }
    }

    private var noisyRegistered = false

    /**
     * Headphones unplugged (or a Bluetooth headset gone): pause, as every player does. Paused for a
     * call and waiting to carry on, the music stays paused after it (0.33.4): it came back on the speaker.
     */
    private val noisy = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != AudioManager.ACTION_AUDIO_BECOMING_NOISY || remote != null) return
            // Not when the driver's own give-back drops the DAC for a moment (0.4.0).
            if (routes.driver?.handingBack() == true) return
            if (state.isPlaying) pause(UNPLUGGED) else wontCarryOn(UNPLUGGED)
        }
    }

    /** Unplugs matter while the phone plays, or is about to again once another app's sound is over. */
    private fun followUnplugs() {
        if (remote == null && (state.isPlaying || interruptions.waiting)) registerNoisy() else unregisterNoisy()
    }

    /**
     * FiiO's own signals (the M21, 0.1.5): `fiio.intent.action.HEADSET_TYPE_CHANGED`
     * at a plug or unplug and `fiio.intent.action.SAMPLE_RATE_CHANGED` when its
     * output's rate changes, both sent by FiiO's status bar. The rate is the
     * readout's on the M21. (0.2.2 dropped the debug screen's log of them: done with.)
     */
    private val fiio = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val extras = intent.extras
            android.util.Log.i(TAG, "FiiO ${intent.action?.substringAfterLast('.')}: " +
                (extras?.keySet()?.joinToString { "$it=${anyExtra(extras, it)}" } ?: "no extras"))
            // The DAC's rate (0 when stopped, which keeps the last one): the readout's, from now on.
            val rate = intExtra(intent, "rate")
            if (intent.action == FIIO_SAMPLE_RATE_CHANGED && rate > 0) {
                fiioRate = rate
                showOutput()
            }
            // The jack in use (0.2.5): 1 is 3.5 mm, 8 is 4.4 mm; 0 is nothing plugged in (0.2.6: "No Output").
            // Only a whole number counts (0.7.3): anything else read as 0, and the M21 said "No Output" with headphones in.
            if (intent.action == FIIO_HEADSET_TYPE_CHANGED) {
                val raw = extras?.let { anyExtra(it, "type") }
                fiioJackHeard = "${SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).format(Date())}: " +
                    (extras?.keySet()?.joinToString { "$it=${anyExtra(extras, it)}" }?.ifEmpty { null } ?: "no extras")
                val jack = OutputNames.fiioJackOf(raw)
                if (jack != null) {
                    fiioJackType = jack
                    settings.fiioJack = jack
                    showOutput()
                }
            }
        }
    }

    private fun intExtra(intent: Intent, key: String): Int =
        intent.extras?.let { anyExtra(it, key) }.let { (it as? Number)?.toInt() ?: it?.toString()?.toIntOrNull() } ?: 0

    /** FiiO's last `HEADSET_TYPE_CHANGED` `type` (0.2.5: which jack), saved, or -1 until it has sent one. */
    private var fiioJackType = settings.fiioJack

    /** FiiO's last `HEADSET_TYPE_CHANGED` as it came, with the time, for the debug screen (0.7.3); null until one comes. */
    private var fiioJackHeard: String? = null

    /**
     * The rate FiiO last said its DAC runs at for the output open now, or 0 until
     * it says (forgotten whenever an output opens). The M21's readout goes by it.
     */
    private var fiioRate = 0

    /** An extra of a type not known in advance (the typed getters need it known). */
    @Suppress("DEPRECATION")
    private fun anyExtra(bundle: android.os.Bundle, key: String): Any? = bundle.get(key)

    /**
     * The start, below every field on purpose (2026-12-10): Kotlin sets fields and runs `init`
     * blocks top to bottom, and this one reads fields declared far down (the FiiO jack, the
     * plug guard, the readout's second look). Above them it read the jack as 0 and posted a
     * null runnable. Main thread: `AudioFoolApp` makes the player there.
     */
    init {
        state.positionSource = ::positionMs
        routes.bitPerfectOn = settings.bitPerfect.value
        state.bitPerfect = routes.bitPerfectOn
        routes.onChange = ::routeChanged
        routes.onPlug = ::plugged
        routes.onPluggedIn = ::pluggedIn
        routes.start()
        showRoute()
        readPauses()
        tellAndroid(playing = false)
    }

    init {
        val filter = IntentFilter().apply {
            addAction(FIIO_HEADSET_TYPE_CHANGED)
            addAction(FIIO_SAMPLE_RATE_CHANGED)
        }
        // Sent by FiiO's status bar, an app of its own: only an exported receiver hears it.
        context.registerReceiver(fiio, filter, Context.RECEIVER_EXPORTED)
    }

    private fun registerNoisy() {
        if (noisyRegistered) return
        // Exported: on the M21 "becoming noisy" comes from FiiO's status bar (an app
        // of its own, uid 10089), not from Android's audio service, and a receiver
        // that isn't exported never hears it (0.1.5, found in the M21's broadcast
        // history). Anyone sending it can only pause the music.
        context.registerReceiver(noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), Context.RECEIVER_EXPORTED)
        noisyRegistered = true
    }

    private fun unregisterNoisy() {
        if (!noisyRegistered) return
        context.unregisterReceiver(noisy)
        noisyRegistered = false
    }

    private companion object {
        /** `adb logcat -s AudioFoolPlay` on the emulator. */
        const val TAG = "AudioFoolPlay"
        const val LOG_SIZE = 30
        const val UNPLUGGED = "unplugged: Android said the DAC, the headphones or Bluetooth went away"
        const val EJECTED = "the SD card or drive with the song was ejected"

        const val FIIO_HEADSET_TYPE_CHANGED = "fiio.intent.action.HEADSET_TYPE_CHANGED"
        const val FIIO_SAMPLE_RATE_CHANGED = "fiio.intent.action.SAMPLE_RATE_CHANGED"
        const val SAVE_EVERY_MS = 10_000L

        /** Paused this long, the USB DAC the driver holds goes back to Android (about a minute, the user's call). */
        const val LET_GO_OF_DAC_MS = 60_000L
        const val TICK_MS = 250L
        const val DUCKED = 0.2f

        /** How long after an output opens the readout looks at the system's rate again. */
        const val READOUT_SETTLE_MS = 1_000L

        /** Play On (spec 6.6): the readout's note while a Cast device plays. */
        const val CAST_NOTE = "Google Cast"

        /** Songs in a row a Cast device may fail to play before Play On stops and waits. */
        const val MAX_REMOTE_FAILURES = 3

        fun describe(f: PcmFormat) = OutputRoutes.describe(f)
    }
}

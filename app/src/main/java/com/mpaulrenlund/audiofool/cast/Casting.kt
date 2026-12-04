package com.mpaulrenlund.audiofool.cast

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.PowerManager
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.mediarouter.media.MediaRouteSelector
import androidx.mediarouter.media.MediaRouter
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.google.android.gms.cast.framework.SessionManagerListener
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.mpaulrenlund.audiofool.playback.NowPlaying
import com.mpaulrenlund.audiofool.playback.Player
import com.mpaulrenlund.audiofool.ui.PlayOnDevice
import com.mpaulrenlund.audiofool.ui.PlayOnModel
import java.util.concurrent.Executors

/**
 * Play On (spec 6.6; 2026-12-04, the user's request: "mimic the Spotify Connect feature"):
 * the Google Cast devices on the Wi-Fi, found while the cover menu's list is open, and the
 * one the queue plays on. Choosing a device starts a Cast session; once it is up, [Player]
 * hands the queue to it ([CastOutput]) and the phone serves the songs ([CastSongs]). This
 * Phone, or the device going away, gives the queue back.
 *
 * Needs Google Play services (the S24 has them): without them [available] stays false and
 * the cover menu has no Play On row. Main thread only.
 */
class Casting(private val context: Context, private val player: () -> Player, private val nowPlaying: NowPlaying) : PlayOnModel {
    override var available by mutableStateOf(false)
        private set
    override var devices by mutableStateOf(emptyList<PlayOnDevice>())
        private set
    override var connectingTo by mutableStateOf<String?>(null)
        private set
    override var needsPermission by mutableStateOf(false)
        private set
    override val playingOn: String? get() = nowPlaying.castingTo

    private var castContext: CastContext? = null
    private val router: MediaRouter by lazy { MediaRouter.getInstance(context) }
    private val selector: MediaRouteSelector by lazy {
        MediaRouteSelector.Builder()
            .addControlCategory(CastMediaControlIntent.categoryForCast(CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID))
            .build()
    }
    private val songs = CastSongs(context)
    private var output: CastOutput? = null
    private var looking = false

    /** While casting and playing, the Wi-Fi and the CPU stay awake: nothing plays on the phone to keep them so. */
    private val wifiLock by lazy {
        @Suppress("DEPRECATION")
        context.getSystemService(WifiManager::class.java).createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "AudioFool:PlayOn").apply { setReferenceCounted(false) }
    }
    private val wakeLock by lazy {
        context.getSystemService(PowerManager::class.java).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "AudioFool:PlayOn").apply { setReferenceCounted(false) }
    }

    /** Starts Google Cast, where Google Play services are there. Once, at start. */
    fun start() {
        refreshPermission()
        val services = try {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
        } catch (e: Throwable) {
            ConnectionResult.SERVICE_MISSING
        }
        if (services != ConnectionResult.SUCCESS) {
            Log.i(TAG, "no Play On: Google Play services say $services")
            return
        }
        CastContext.getSharedInstance(context, Executors.newSingleThreadExecutor())
            .addOnSuccessListener { cast ->
                castContext = cast
                cast.sessionManager.addSessionManagerListener(sessions, CastSession::class.java)
                // A session left from an earlier run has no song server behind it.
                if (cast.sessionManager.currentCastSession != null) cast.sessionManager.endCurrentSession(true)
                available = true
            }
            .addOnFailureListener { e -> Log.w(TAG, "no Play On: Google Cast didn't start: ${e.message}") }
    }

    override fun refreshPermission() {
        needsPermission = Build.VERSION.SDK_INT >= ANDROID_17 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED
    }

    override fun startLooking() {
        if (!available || looking) return
        looking = true
        router.addCallback(selector, routes, MediaRouter.CALLBACK_FLAG_REQUEST_DISCOVERY or MediaRouter.CALLBACK_FLAG_PERFORM_ACTIVE_SCAN)
        listDevices()
    }

    override fun stopLooking() {
        if (!looking) return
        looking = false
        router.removeCallback(routes)
    }

    override fun choose(id: String) {
        val route = router.routes.firstOrNull { it.id == id } ?: return
        if (route.isSelected && output != null) return
        connectingTo = route.name
        Log.i(TAG, "connecting to ${route.name}")
        router.selectRoute(route)
    }

    override fun choosePhone() {
        connectingTo = null
        // From where the device is, playing on here if it was playing there; then the session ends.
        player().stopCasting(playHere = true)
        castContext?.sessionManager?.endCurrentSession(true)
    }

    /** A volume is being ejected: the song server lets go of its files at once (docs/traps.md). */
    fun letGoOf(root: String) = songs.letGoOf(root)

    /** Called on every playback change: the locks follow casting while playing. */
    fun playbackChanged() {
        val hold = output != null && nowPlaying.isPlaying
        if (hold) {
            if (!wifiLock.isHeld) wifiLock.acquire()
            if (!wakeLock.isHeld) wakeLock.acquire(MAX_WAKE_MS)
        } else {
            if (wifiLock.isHeld) wifiLock.release()
            if (wakeLock.isHeld) wakeLock.release()
        }
    }

    private fun listDevices() {
        devices = router.routes
            .filter { !it.isDefault && it.isEnabled && it.matchesSelector(selector) }
            .map { PlayOnDevice(it.id, it.name) }
            .sortedBy { it.name.lowercase() }
    }

    private val routes = object : MediaRouter.Callback() {
        override fun onRouteAdded(router: MediaRouter, route: MediaRouter.RouteInfo) = listDevices()
        override fun onRouteRemoved(router: MediaRouter, route: MediaRouter.RouteInfo) = listDevices()
        override fun onRouteChanged(router: MediaRouter, route: MediaRouter.RouteInfo) = listDevices()
    }

    private val sessions = object : SessionManagerListener<CastSession> {
        override fun onSessionStarted(session: CastSession, sessionId: String) = began(session)
        override fun onSessionResumed(session: CastSession, wasSuspended: Boolean) = began(session)
        override fun onSessionStartFailed(session: CastSession, error: Int) {
            Log.i(TAG, "couldn't connect: Cast error $error")
            connectingTo = null
        }
        override fun onSessionEnded(session: CastSession, error: Int) = ended("ended (Cast error $error)")
        override fun onSessionSuspended(session: CastSession, reason: Int) = ended("suspended ($reason)")
        override fun onSessionStarting(session: CastSession) {}
        override fun onSessionEnding(session: CastSession) {}
        override fun onSessionResuming(session: CastSession, sessionId: String) {}
        override fun onSessionResumeFailed(session: CastSession, error: Int) {
            connectingTo = null
        }
    }

    private fun began(session: CastSession) {
        output?.release()
        songs.start()
        val out = CastOutput(session, songs)
        output = out
        connectingTo = null
        Log.i(TAG, "playing on ${out.name}")
        player().castTo(out)
        playbackChanged()
    }

    /** The session is over (This Phone, the device switched off, the Wi-Fi gone): back to the phone, paused unless This Phone was chosen. */
    private fun ended(why: String) {
        val out = output ?: return
        Log.i(TAG, "session with ${out.name} $why")
        output = null
        connectingTo = null
        out.release()
        player().stopCasting(playHere = false)
        songs.stop()
        playbackChanged()
    }

    private companion object {
        const val TAG = "AudioFoolCast"
        const val ANDROID_17 = 37

        /** A wake lock always has a limit; a play this long without a pause is past any album. */
        const val MAX_WAKE_MS = 6 * 60 * 60 * 1000L
    }
}

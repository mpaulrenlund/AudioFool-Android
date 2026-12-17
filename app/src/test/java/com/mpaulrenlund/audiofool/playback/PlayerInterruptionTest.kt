package com.mpaulrenlund.audiofool.playback

import android.app.Application
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.settings.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.AudioDeviceInfoBuilder
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The player around a call (0.33.4). The songs' files don't exist, so nothing is decoded (BASS
 * can't load here); the output stage's news waits on the main looper, which the tests let run
 * only where they say, so a play counts as playing until then.
 */
@RunWith(AndroidJUnit4::class)
class PlayerInterruptionTest {
    @get:Rule val folder = TemporaryFolder()

    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val audio get() = app.getSystemService(AudioManager::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val state = NowPlaying()
    private lateinit var player: Player

    private fun song(name: String) = Track(filePath = "/nowhere/$name.flac", title = name, durationMs = 180_000)
    private val album = listOf(song("One"), song("Two"), song("Three"))
    private val other = listOf(song("Other"), song("Another"))

    @Before fun makePlayer() {
        player = Player(
            context = app,
            state = state,
            scope = scope,
            resumePath = File(folder.root, "resume.json").path,
            pausesPath = File(folder.root, "pauses.txt").path,
            waveforms = WaveformReader(File(folder.root, "waveforms")),
            routes = OutputRoutes(app),
            settings = AppSettings(app),
        )
    }

    @After fun stop() = scope.cancel()

    /** Android's news about the sound, as another app takes it or gives it back. */
    private fun focus(change: Int) {
        val request = shadowOf(audio).lastAudioFocusRequest.audioFocusRequest
        val listener = AudioFocusRequest::class.java.getMethod("getOnAudioFocusChangeListener").invoke(request) as AudioManager.OnAudioFocusChangeListener
        listener.onAudioFocusChange(change)
    }

    /** The receiver's broadcast alone, not what else waits on the main looper. */
    private fun unplug() {
        shadowOf(app).registeredReceivers
            .filter { it.intentFilter.hasAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY) }
            .forEach { it.broadcastReceiver.onReceive(app, Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY)) }
    }

    @Test fun a_song_picked_while_android_refuses_the_sound_leaves_the_queue_alone() {
        player.play(album, 0)
        shadowOf(audio).setNextFocusRequestResponse(AudioManager.AUDIOFOCUS_REQUEST_FAILED)

        focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        player.play(other, 0)
        assertEquals("One", state.track?.title)

        player.next()
        assertEquals("Two", state.track?.title, "Next follows the album that will carry on")
        assertEquals(3, state.queueSize)
    }

    @Test fun shuffle_all_refused_doesnt_turn_shuffle_on_or_claim_to_have_started() {
        player.play(listOf(album[0]), 0)
        shadowOf(audio).setNextFocusRequestResponse(AudioManager.AUDIOFOCUS_REQUEST_FAILED)

        // The song on screen is the one shuffle would start: it still didn't start.
        assertFalse(player.shuffleAll(listOf(album[0])))
        assertFalse(state.shuffle)
    }

    @Test fun music_carries_on_after_a_call() {
        player.play(album, 0)
        focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        assertFalse(state.isPlaying)
        focus(AudioManager.AUDIOFOCUS_GAIN)
        assertTrue(state.isPlaying)
    }

    @Test fun unplugged_during_a_call_the_music_stays_paused() {
        player.play(album, 0)
        focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        unplug()
        focus(AudioManager.AUDIOFOCUS_GAIN)

        assertFalse(state.isPlaying, "it would come out of the speaker")
        assertTrue(state.pauseLog.first().contains("won't carry on"), state.pauseLog.toString())
    }

    /** What Android lists as plugged in, with no word to the app's receivers about a change. */
    private fun plugged(vararg types: Int) =
        shadowOf(audio).setOutputDevices(types.map { AudioDeviceInfoBuilder.newBuilder().setType(it).build() })

    @Test fun a_dac_gone_when_the_call_ends_keeps_the_music_paused_though_no_signal_came() {
        // Bit-Perfect: the driver hands the DAC back as the call covers the app, and unplug signals are
        // taken as its own doing for 12 s.
        plugged(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_USB_DEVICE)
        player.play(album, 0)
        focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        plugged(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
        focus(AudioManager.AUDIOFOCUS_GAIN)

        assertFalse(state.isPlaying, "it would come out of the speaker")
        assertTrue(state.pauseLog.first().contains("won't carry on"), state.pauseLog.toString())
    }

    @Test fun a_dac_still_there_when_the_call_ends_the_music_carries_on() {
        plugged(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_USB_DEVICE)
        player.play(album, 0)
        focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        focus(AudioManager.AUDIOFOCUS_GAIN)
        assertTrue(state.isPlaying)
    }

    @Test fun unplugged_while_paused_by_hand_nothing_listens() {
        player.play(album, 0)
        player.pause("by hand")
        val before = state.pauseLog
        unplug()
        assertEquals(before, state.pauseLog)
        assertEquals(0, shadowOf(app).registeredReceivers.count { it.intentFilter.hasAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY) })
    }

    @Test fun after_the_call_an_unplug_pauses_again_and_a_pause_stops_listening() {
        player.play(album, 0)
        focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        focus(AudioManager.AUDIOFOCUS_GAIN)
        unplug()
        assertFalse(state.isPlaying)
        assertTrue(state.pauseLog.first().contains("unplugged"), state.pauseLog.toString())
        assertEquals(0, shadowOf(app).registeredReceivers.count { it.intentFilter.hasAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY) })
    }
}

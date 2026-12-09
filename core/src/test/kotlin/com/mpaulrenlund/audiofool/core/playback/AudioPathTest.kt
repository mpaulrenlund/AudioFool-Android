package com.mpaulrenlund.audiofool.core.playback

import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// The audio path panel (spec 6.5; 2026-11-23, the user's request, after Poweramp's Audio Info).
// New for the phone: the desktop has no such panel.

class AudioPathTest {
    /** The user's screenshot: a 16-bit / 44.1 kHz FLAC on the S24's speaker, Android's mixer at 48 kHz. */
    private val speaker = AudioPathFacts(
        format = "FLAC", channels = 2, bitrateKbps = 1080, songRate = 44100, songBits = 16, isDsd = false,
        bassVersion = "2.4.17.0", addOn = "BASSFLAC", decodedRate = 44100, dop = false,
        outputName = "Speaker", route = OutputRoute.Speaker, path = OutputPath.Shared, byDriver = false,
        sentRate = 44100, sentBits = 16, sentFloat = false, deviceRate = 48000, eqApps = true,
    )

    /** A 24/96 FLAC through the S24's own USB driver to a DAC (spec 6.2). */
    private val driver = speaker.copy(
        bitrateKbps = 2900, songRate = 96000, songBits = 24, decodedRate = 96000,
        outputName = "Shanling UA2 Plus", route = OutputRoute.Usb, path = OutputPath.BitPerfect, byDriver = true,
        sentRate = 96000, sentBits = 24, deviceRate = 96000, eqApps = false,
    )

    private fun lines(f: AudioPathFacts, kind: PathStepKind) = AudioPath.steps(f).single { it.kind == kind }.lines

    @Test fun six_steps_in_order() =
        assertEquals(
            listOf("Track", "Decoder", "Effects", "Volume", "Output", "Device"),
            AudioPath.steps(speaker).map { it.title },
        )

    @Test fun the_speaker_as_in_the_users_screenshot() {
        assertEquals(listOf("FLAC · Stereo · 1,080 kbps", "16-Bit · 44.1 kHz"), lines(speaker, PathStepKind.Track))
        assertEquals(
            listOf("BASS 2.4.17.0 with BASSFLAC", "To 32-bit float, every sample kept exactly", "No resampling"),
            lines(speaker, PathStepKind.Decoder),
        )
        assertEquals(
            listOf("None in AudioFool", "EQ apps such as Wavelet can attach"),
            lines(speaker, PathStepKind.Effects),
        )
        assertEquals(listOf("Android's media volume"), lines(speaker, PathStepKind.Volume))
        assertEquals(listOf("Android's shared output", "16-Bit · 44.1 kHz"), lines(speaker, PathStepKind.Output))
        assertEquals(listOf("Speaker", "44.1 kHz → Android → 48 kHz"), lines(speaker, PathStepKind.Device))
        assertEquals("Android resamples it to 48 kHz.", AudioPath.verdict(speaker))
    }

    @Test fun a_24_bit_song_goes_to_androids_mixer_as_float() {
        val f = speaker.copy(songRate = 96000, songBits = 24, decodedRate = 96000, sentRate = 96000, sentBits = 32, sentFloat = true)
        assertEquals(listOf("Android's shared output", "Float · 96 kHz"), lines(f, PathStepKind.Output))
        assertEquals(listOf("Speaker", "96 kHz → Android → 48 kHz"), lines(f, PathStepKind.Device))
    }

    @Test fun the_shared_output_at_the_songs_rate_is_not_resampled() {
        val f = speaker.copy(songRate = 48000, decodedRate = 48000, sentRate = 48000)
        assertEquals(listOf("Speaker", "48 kHz, no resampling"), lines(f, PathStepKind.Device))
        assertEquals("Not resampled; Android mixes it with other sounds.", AudioPath.verdict(f))
    }

    @Test fun the_systems_rate_unknown_says_only_that_android_takes_it() {
        val f = speaker.copy(deviceRate = 0)
        assertEquals(listOf("Speaker", "44.1 kHz → Android"), lines(f, PathStepKind.Device))
        assertEquals("Not resampled; Android mixes it with other sounds.", AudioPath.verdict(f))
    }

    @Test fun the_usb_driver_is_bit_perfect_with_the_dacs_volume() {
        assertEquals(listOf("The DAC's own volume", "Samples untouched"), lines(driver, PathStepKind.Volume))
        assertEquals(listOf("AudioFool's own USB driver", "24-Bit · 96 kHz"), lines(driver, PathStepKind.Output))
        assertEquals(listOf("Shanling UA2 Plus", "96 kHz, straight to the DAC"), lines(driver, PathStepKind.Device))
        assertEquals(
            listOf("None in AudioFool", "EQ apps can't attach to this way"),
            lines(driver, PathStepKind.Effects),
        )
        assertEquals("Bit-perfect: the file's samples reach the DAC unchanged.", AudioPath.verdict(driver))
    }

    @Test fun androids_bit_perfect_mixer() {
        val f = driver.copy(byDriver = false)
        assertEquals(listOf("Android's bit-perfect USB mixer", "24-Bit · 96 kHz"), lines(f, PathStepKind.Output))
        assertEquals(listOf("Full volume, samples untouched"), lines(f, PathStepKind.Volume))
        assertEquals("Bit-perfect: the file's samples reach the DAC unchanged.", AudioPath.verdict(f))
    }

    @Test fun a_rate_matched_mixer_still_mixes() {
        val f = driver.copy(path = OutputPath.RateMatched, byDriver = false)
        assertEquals(listOf("Android's USB mixer, set to the song's rate", "24-Bit · 96 kHz"), lines(f, PathStepKind.Output))
        assertEquals(listOf("Android's media volume"), lines(f, PathStepKind.Volume))
        assertEquals(listOf("Shanling UA2 Plus", "96 kHz, no resampling"), lines(f, PathStepKind.Device))
        assertEquals("Not resampled, but Android's mixer still handles the samples.", AudioPath.verdict(f))
    }

    /** The M21's jack (spec 6.2): the song's rate in whole-number samples, 24-bit in 32-bit slots. */
    @Test fun the_m21s_jack_at_the_songs_rate() {
        val f = driver.copy(
            outputName = "4.4mm", route = OutputRoute.Headphones, path = OutputPath.SourceRate, byDriver = false,
            sentBits = 32, deviceRate = 96000,
        )
        assertEquals(listOf("Android's output at the song's rate", "24-Bit in 32-bit slots · 96 kHz"), lines(f, PathStepKind.Output))
        assertEquals(listOf("Full volume, samples untouched"), lines(f, PathStepKind.Volume))
        assertEquals(listOf("4.4mm", "96 kHz, no resampling"), lines(f, PathStepKind.Device))
        assertEquals("The song's own rate reaches the DAC.", AudioPath.verdict(f))
    }

    @Test fun the_m21s_jack_before_fiio_reports_its_rate() {
        val f = driver.copy(
            outputName = "4.4mm", route = OutputRoute.Headphones, path = OutputPath.SourceRate, byDriver = false,
            sentBits = 32, deviceRate = 48000,
        )
        assertEquals(listOf("4.4mm", "96 kHz → Android → 48 kHz"), lines(f, PathStepKind.Device))
        assertEquals("Resampled to 48 kHz on the way.", AudioPath.verdict(f))
    }

    @Test fun bluetooth_names_no_codec() {
        val f = speaker.copy(outputName = "Bluetooth", route = OutputRoute.Bluetooth)
        assertEquals(
            listOf("Bluetooth", "44.1 kHz → Android → 48 kHz", "Then the Bluetooth codec (Android doesn't say which)"),
            lines(f, PathStepKind.Device),
        )
        assertEquals("Android resamples it to 48 kHz, then Bluetooth compresses it.", AudioPath.verdict(f))
        assertEquals("Not resampled, but Bluetooth compresses it.", AudioPath.verdict(f.copy(deviceRate = 44100)))
    }

    @Test fun a_lossy_song_has_no_depth() {
        val f = speaker.copy(format = "MP3", bitrateKbps = 320, songBits = 0, addOn = null, sentFloat = true, sentBits = 32)
        assertEquals(listOf("MP3 · Stereo · 320 kbps", "44.1 kHz"), lines(f, PathStepKind.Track))
        assertEquals(listOf("BASS 2.4.17.0", "To 32-bit float", "No resampling"), lines(f, PathStepKind.Decoder))
    }

    @Test fun dsd_over_pcm_through_the_driver() {
        val f = driver.copy(
            format = "DSD", bitrateKbps = 5645, songRate = 2822400, songBits = 1, isDsd = true, addOn = "BASSDSD",
            decodedRate = 176400, dop = true, sentRate = 176400, deviceRate = 176400,
        )
        assertEquals(listOf("DSD · Stereo · 5,645 kbps", "1-Bit · 2.8 MHz"), lines(f, PathStepKind.Track))
        assertEquals(listOf("BASS 2.4.17.0 with BASSDSD", "DSD packed as DoP at 176.4 kHz, untouched"), lines(f, PathStepKind.Decoder))
        assertEquals(listOf("None: DoP must reach the DAC untouched", "EQ apps can't attach to this way"), lines(f, PathStepKind.Effects))
        assertEquals(listOf("AudioFool's own USB driver", "DSD over PCM · 176.4 kHz"), lines(f, PathStepKind.Output))
        assertEquals("Bit-perfect: the DSD reaches the DAC unchanged, as DoP.", AudioPath.verdict(f))
    }

    @Test fun dsd_converted_to_pcm() {
        val f = speaker.copy(
            format = "DSD", bitrateKbps = 5645, songRate = 2822400, songBits = 1, isDsd = true, addOn = "BASSDSD",
            decodedRate = 88200, sentRate = 88200, sentBits = 32, sentFloat = true,
        )
        assertEquals(listOf("BASS 2.4.17.0 with BASSDSD", "To 32-bit float", "DSD converted to PCM at 88.2 kHz"), lines(f, PathStepKind.Decoder))
        assertEquals("Converted from DSD to PCM, then bit-perfect to the DAC.", AudioPath.verdict(f.copy(path = OutputPath.BitPerfect, byDriver = true)))
    }

    @Test fun nothing_open_yet_after_a_restart() {
        val f = speaker.copy(channels = 0, decodedRate = 0, path = null, sentRate = 0, sentBits = 0, eqApps = false)
        assertEquals(listOf("FLAC · 1,080 kbps", "16-Bit · 44.1 kHz"), lines(f, PathStepKind.Track))
        assertEquals(listOf("None in AudioFool"), lines(f, PathStepKind.Effects))
        assertEquals(listOf("Known once it plays"), lines(f, PathStepKind.Volume))
        assertEquals(listOf("Opens at Play"), lines(f, PathStepKind.Output))
        assertEquals(listOf("Speaker", "48 kHz"), lines(f, PathStepKind.Device))
        assertNull(AudioPath.verdict(f))
    }

    @Test fun the_m21_unplugged_hears_nothing() {
        val f = driver.copy(outputName = OutputNames.NO_OUTPUT, route = OutputRoute.Headphones, path = OutputPath.SourceRate, byDriver = false)
        assertEquals(listOf("No Output", "Nothing plugged in"), lines(f, PathStepKind.Device))
        assertNull(AudioPath.verdict(f))
    }

    // The built-in equalizer (2026-12-08, spec 6.7).

    @Test fun the_equalizer_shows_in_effects_and_the_verdict() {
        val f = speaker.copy(eq = "Marcus Bass Boost")
        assertEquals(listOf("Equalizer: Marcus Bass Boost", "EQ apps such as Wavelet can attach"), lines(f, PathStepKind.Effects))
        assertEquals("Equalized. Android resamples it to 48 kHz.", AudioPath.verdict(f))
    }

    @Test fun bit_perfect_with_the_equalizer_is_never_called_unchanged() {
        val f = driver.copy(eq = "IER-M9 ChatGPT")
        assertEquals(listOf("Equalizer: IER-M9 ChatGPT", "EQ apps can't attach to this way"), lines(f, PathStepKind.Effects))
        assertEquals("Equalized, then sent at the song's own rate straight to the DAC.", AudioPath.verdict(f))
        val dsd = f.copy(format = "DSD", isDsd = true, songBits = 1, decodedRate = 88200)
        assertEquals("Converted from DSD to PCM and equalized, then straight to the DAC.", AudioPath.verdict(dsd))
    }

    @Test fun the_equalizer_leaves_dop_alone() {
        val f = driver.copy(format = "DSD", isDsd = true, songBits = 1, decodedRate = 176400, dop = true, eq = "IER-M9 ChatGPT")
        assertEquals(
            listOf("None: DoP must reach the DAC untouched", "The equalizer leaves DoP alone", "EQ apps can't attach to this way"),
            lines(f, PathStepKind.Effects),
        )
        assertEquals("Bit-perfect: the DSD reaches the DAC unchanged, as DoP.", AudioPath.verdict(f))
    }

    @Test fun the_readout_ends_in_eq_while_it_runs() {
        assertEquals("Shanling UA2 Plus · 24-Bit · 96 kHz · Exclusive · EQ", OutputReadout.withEq("Shanling UA2 Plus · 24-Bit · 96 kHz · Exclusive", eq = true, isDop = false))
        assertEquals("Speaker · 48 kHz", OutputReadout.withEq("Speaker · 48 kHz", eq = false, isDop = false))
        assertEquals("Shanling UA2 Plus · 176.4 kHz · DSD over PCM · Exclusive", OutputReadout.withEq("Shanling UA2 Plus · 176.4 kHz · DSD over PCM · Exclusive", eq = true, isDop = true))
        assertEquals("No Output", OutputReadout.withEq("No Output", eq = true, isDop = false))
    }
}

package com.mpaulrenlund.audiofool.core.playback

import com.mpaulrenlund.audiofool.core.format.Display
import java.util.Locale

/**
 * What the audio path panel is built from (spec 6.5; 2026-11-23, the user's request:
 * "when I tap the output audio info text, we can display the audio path like
 * PowerAmp does"): what the player knows about the song heard and the output it
 * plays through, the same facts the readout (spec 6.3) and Debug's Playback panel
 * read. New for the phone: the desktop has no such panel.
 *
 * @param format The song's format as the quality line names it ("FLAC", "DSD").
 * @param channels The decoded channels, or 0 when nothing is open yet.
 * @param bitrateKbps The song's bitrate, or null when unknown.
 * @param songRate The song's own sample rate (DSD: its 1-bit rate), or 0 when unknown.
 * @param songBits The song's own bit depth, or 0 for a lossy file.
 * @param isDsd A DSD file (.dsf, .dff).
 * @param bassVersion BASS's version, "2.4.17.0".
 * @param addOn The BASS add-on that decodes it ("BASSFLAC"), or null for BASS itself.
 * @param decodedRate The rate the decoder gives (DSD as PCM: 88.2 kHz; DoP: its PCM rate), or 0 when nothing is open.
 * @param dop DSD passed through as DSD over PCM.
 * @param outputName What the output is called ([OutputNames]).
 * @param route The route Android plays to.
 * @param path How the output was opened, or null when nothing is open yet (paused after a restart).
 * @param byDriver The app's own USB driver plays it (spec 6.2, the S24 with a DAC).
 * @param sentRate The rate the output was opened at, in Hz.
 * @param sentBits The size of the slot each sample is sent in: 16, 24 or 32.
 * @param sentFloat The samples are sent as float.
 * @param deviceRate The rate the device runs at: the mixer entry's or the driver's for those ways,
 *   else the system output's (FiiO's reported one on a FiiO's jack). 0 when unknown.
 * @param eqApps The output plays in the session announced to EQ apps (spec 6.1, *Equalizer apps*).
 * @param eq The built-in equalizer's preset, while it runs (2026-12-08, spec 6.7), or null. DoP is never equalized.
 */
data class AudioPathFacts(
    val format: String,
    val channels: Int,
    val bitrateKbps: Int?,
    val songRate: Int,
    val songBits: Int,
    val isDsd: Boolean,
    val bassVersion: String,
    val addOn: String?,
    val decodedRate: Int,
    val dop: Boolean,
    val outputName: String,
    val route: OutputRoute,
    val path: OutputPath?,
    val byDriver: Boolean,
    val sentRate: Int,
    val sentBits: Int,
    val sentFloat: Boolean,
    val deviceRate: Int,
    val eqApps: Boolean,
    val eq: String? = null,
)

/** The panel's steps, top to bottom, each with an icon of its own. */
enum class PathStepKind { Track, Decoder, Effects, Volume, Output, Device }

/** One step of the path: its title and a line for each thing said about it. */
data class PathStep(val kind: PathStepKind, val title: String, val lines: List<String>)

/**
 * The audio path in words (spec 6.5): Track → Decoder → Effects → Volume → Output →
 * Device, as Poweramp's Audio Info lays it out, and one sentence at the end saying
 * what happened to the music on the way. Only what the app knows is said: Android
 * tells an app neither the shared mixer's depth nor the Bluetooth codec, so they are
 * left out, as the readout leaves them out. No scores (Poweramp's Fidelity and DSP
 * numbers are its own; the user's call to leave them out, 2026-11-23).
 */
object AudioPath {
    fun steps(f: AudioPathFacts): List<PathStep> = listOf(
        PathStep(PathStepKind.Track, "Track", track(f)),
        PathStep(PathStepKind.Decoder, "Decoder", decoder(f)),
        PathStep(PathStepKind.Effects, "Effects", effects(f)),
        PathStep(PathStepKind.Volume, "Volume", volume(f)),
        PathStep(PathStepKind.Output, "Output", output(f)),
        PathStep(PathStepKind.Device, "Device", listOf(f.outputName) + device(f)),
    )

    /** What happened to the music on the way, or null when nothing is open or nothing is heard. */
    fun verdict(f: AudioPathFacts): String? {
        val path = f.path ?: return null
        if (f.outputName == OutputNames.NO_OUTPUT) return null
        val resampled = f.deviceRate > 0 && f.sentRate > 0 && f.deviceRate != f.sentRate
        // The built-in equalizer changes every sample (2026-12-08): never "unchanged" then. DoP it leaves alone.
        if (f.eq != null && !f.dop) {
            return when (path) {
                OutputPath.BitPerfect ->
                    if (f.isDsd) "Converted from DSD to PCM and equalized, then straight to the DAC."
                    else "Equalized, then sent at the song's own rate straight to the DAC."
                else -> "Equalized. " + verdictOf(f, path, resampled)
            }
        }
        return verdictOf(f, path, resampled)
    }

    private fun verdictOf(f: AudioPathFacts, path: OutputPath, resampled: Boolean): String {
        return when (path) {
            OutputPath.BitPerfect -> when {
                f.dop -> "Bit-perfect: the DSD reaches the DAC unchanged, as DoP."
                f.isDsd -> "Converted from DSD to PCM, then bit-perfect to the DAC."
                else -> "Bit-perfect: the file's samples reach the DAC unchanged."
            }
            OutputPath.RateMatched -> "Not resampled, but Android's mixer still handles the samples."
            OutputPath.SourceRate ->
                if (resampled) "Resampled to ${rate(f.deviceRate)} on the way." else "The song's own rate reaches the DAC."
            OutputPath.Shared -> {
                val bluetooth = f.route == OutputRoute.Bluetooth
                when {
                    resampled && bluetooth -> "Android resamples it to ${rate(f.deviceRate)}, then Bluetooth compresses it."
                    resampled -> "Android resamples it to ${rate(f.deviceRate)}."
                    bluetooth -> "Not resampled, but Bluetooth compresses it."
                    else -> "Not resampled; Android mixes it with other sounds."
                }
            }
        }
    }

    // "FLAC · Stereo · 1,080 kbps" over "16-Bit · 44.1 kHz" (DSD: "1-Bit · 2.8 MHz").
    private fun track(f: AudioPathFacts): List<String> {
        val first = join(f.format, channels(f.channels), Display.bitrate(f.bitrateKbps))
        val second = if (f.isDsd) {
            join(depth(f.songBits.takeIf { it > 0 } ?: 1), if (f.songRate > 0) "%.1f MHz".format(Locale.ROOT, f.songRate / 1_000_000.0) else "")
        } else {
            join(depth(f.songBits), rate(f.songRate))
        }
        return listOf(first, second).filter { it.isNotEmpty() }
    }

    private fun decoder(f: AudioPathFacts): List<String> {
        val bass = "BASS ${f.bassVersion}".trim() + (f.addOn?.let { " with $it" } ?: "")
        // The decoder always gives float (Decoder.kt): it holds a 16- or 24-bit song's samples exactly.
        val float = if (f.songBits in 1..24 && !f.isDsd) "To 32-bit float, every sample kept exactly" else "To 32-bit float"
        val how = when {
            f.dop -> "DSD packed as DoP at ${rate(f.decodedRate)}, untouched"
            f.isDsd -> "DSD converted to PCM at ${rate(f.decodedRate.takeIf { it > 0 } ?: DSD_PCM_RATE)}"
            else -> "No resampling"
        }
        return listOf(bass, if (f.dop) "" else float, how).filter { it.isNotEmpty() }
    }

    private fun effects(f: AudioPathFacts): List<String> = listOfNotNull(
        when {
            f.dop -> "None: DoP must reach the DAC untouched"
            f.eq != null -> "Equalizer: ${f.eq}"
            else -> "None in AudioFool"
        },
        if (f.dop && f.eq != null) "The equalizer leaves DoP alone" else null,
        when {
            f.path == null -> null
            f.eqApps -> "EQ apps such as Wavelet can attach"
            f.path != OutputPath.Shared -> "EQ apps can't attach to this way"
            else -> null
        },
    )

    private fun volume(f: AudioPathFacts): List<String> = when {
        f.path == null -> listOf("Known once it plays")
        f.byDriver -> listOf("The DAC's own volume", "Samples untouched")
        f.path == OutputPath.BitPerfect || f.path == OutputPath.SourceRate -> listOf("Full volume, samples untouched")
        else -> listOf("Android's media volume")
    }

    private fun output(f: AudioPathFacts): List<String> {
        val path = f.path ?: return listOf("Opens at Play")
        val way = when (path) {
            OutputPath.BitPerfect -> if (f.byDriver) "AudioFool's own USB driver" else "Android's bit-perfect USB mixer"
            OutputPath.RateMatched -> "Android's USB mixer, set to the song's rate"
            OutputPath.SourceRate -> "Android's output at the song's rate"
            OutputPath.Shared -> "Android's shared output"
        }
        return listOf(way, join(sent(f), rate(f.sentRate)))
    }

    private fun device(f: AudioPathFacts): List<String> {
        if (f.outputName == OutputNames.NO_OUTPUT) return listOf("Nothing plugged in")
        val path = f.path ?: return listOf(rate(f.deviceRate)).filter { it.isNotEmpty() }
        val sent = rate(f.sentRate)
        val lines = mutableListOf<String>()
        lines += when {
            path == OutputPath.BitPerfect -> "$sent, straight to the DAC"
            path == OutputPath.RateMatched -> "$sent, no resampling"
            f.deviceRate <= 0 -> "$sent → Android"
            f.deviceRate == f.sentRate -> "$sent, no resampling"
            else -> "$sent → Android → ${rate(f.deviceRate)}"
        }
        if (f.route == OutputRoute.Bluetooth) lines += "Then the Bluetooth codec (Android doesn't say which)"
        return lines
    }

    /** How each sample is sent: "24-Bit", "Float", "24-Bit in 32-bit slots", "DSD over PCM". */
    private fun sent(f: AudioPathFacts): String = when {
        f.dop -> "DSD over PCM"
        f.sentFloat -> "Float"
        f.sentBits <= 0 -> ""
        // The M21 takes 24-bit only in 32-bit slots, the samples whole (OutputReadout.shownBits).
        f.songBits in 1 until f.sentBits && !f.isDsd -> "${depth(f.songBits)} in ${f.sentBits}-bit slots"
        else -> depth(f.sentBits)
    }

    private fun channels(n: Int): String = when {
        n <= 0 -> ""
        n == 1 -> "Mono"
        n == 2 -> "Stereo"
        else -> "$n channels"
    }

    private fun depth(bits: Int): String = if (bits > 0) "$bits-Bit" else ""

    private fun rate(hz: Int): String = Display.sampleRate(hz)

    private fun join(vararg parts: String): String = parts.filter { it.isNotEmpty() }.joinToString(" · ")

    /** BassRuntime's DSD-as-PCM rate (DSD64's over 32), for a DSD song not opened yet. */
    private const val DSD_PCM_RATE = 88200
}

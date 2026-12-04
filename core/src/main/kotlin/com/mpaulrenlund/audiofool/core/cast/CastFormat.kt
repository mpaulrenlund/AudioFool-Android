package com.mpaulrenlund.audiofool.core.cast

import com.mpaulrenlund.audiofool.core.library.AudioFormats
import com.mpaulrenlund.audiofool.core.library.Paths
import java.util.Locale

/**
 * How a song goes to a Google Cast device (Play On, 2026-12-04, the user's request: "mimic
 * Spotify Connect"; the phone's own: the desktop has no casting). The device fetches the song
 * from the phone over the Wi-Fi, so it gets either the file as it is, in a format Google's
 * Default Media Receiver plays, or the song decoded on the phone and sent as plain PCM in a
 * WAV stream ([WavPlan]).
 *
 * Google's list of what a Cast device plays (developers.google.com/cast/docs/media): MP3, AAC,
 * FLAC, Vorbis and Opus in Ogg, and WAV (LPCM), up to 24-bit / 96 kHz. Anything else (ALAC,
 * APE, WavPack, AIFF, Musepack, AC-3, modules, DSD, and FLAC above 96 kHz) is converted.
 * WAV itself is always written again by [WavPlan], so its header is one the device knows
 * (a song's own can be float or "extensible"); the samples are the same.
 */
sealed interface CastSend {
    /** The file as it is, sent with this MIME type. */
    data class AsIs(val mime: String) : CastSend

    /** Decoded on the phone and sent as WAV ([WavPlan], worked out once the decoder says its rate). */
    data object Convert : CastSend
}

/**
 * The WAV a converted song is sent as: [sampleRate] after dividing the decoder's rate by
 * [decimation] (1, 2 or 4: 176.4 / 192 kHz halve, 352.8 / 384 kHz quarter, so nothing goes
 * above [CastFormat.MAX_RATE]), at [bits] (16 for a 16-bit source, else 24).
 */
data class WavPlan(val sampleRate: Int, val bits: Int, val decimation: Int)

object CastFormat {
    /** The highest rate Google lists for a Cast device's FLAC and WAV. */
    const val MAX_RATE = 96_000

    /** The deepest it lists. */
    const val MAX_BITS = 24

    const val WAV_MIME = "audio/wav"

    /**
     * How [path] (of [kind], at [sampleRate] Hz and [bitDepth] bits where known) goes to the
     * device. A song whose rate isn't known is taken to be within the limit.
     */
    fun choose(path: String, kind: String, sampleRate: Int?, bitDepth: Int?): CastSend {
        if (AudioFormats.isDsd(path)) return CastSend.Convert
        val ext = Paths.extension(path).lowercase(Locale.ROOT)
        val withinRate = (sampleRate ?: 0) <= MAX_RATE
        val withinBits = (bitDepth ?: 0) <= MAX_BITS
        return when (ext) {
            ".mp3" -> CastSend.AsIs("audio/mpeg")
            ".flac" -> if (withinRate && withinBits) CastSend.AsIs("audio/flac") else CastSend.Convert
            ".ogg", ".oga" -> CastSend.AsIs("audio/ogg")
            ".opus" -> CastSend.AsIs("audio/ogg")
            ".aac" -> CastSend.AsIs("audio/aac")
            // An .m4a holds AAC or ALAC; the scan says which (AudioFormats: "refined to ALAC at read time").
            ".m4a", ".m4b", ".mp4" -> if (kind.equals("AAC", ignoreCase = true)) CastSend.AsIs("audio/mp4") else CastSend.Convert
            else -> CastSend.Convert
        }
    }

    /**
     * The WAV for a song the decoder gives at [decodedRate] Hz. [sourceBits]: the song's own
     * depth (null for lossy, DSD and modules, which decode to float: sent as 24-bit).
     */
    fun wav(decodedRate: Int, sourceBits: Int?): WavPlan {
        var decimation = 1
        while (decodedRate / decimation > MAX_RATE && decimation < 8) decimation *= 2
        val bits = if (sourceBits != null && sourceBits <= 16) 16 else 24
        return WavPlan(decodedRate / decimation, bits, decimation)
    }

    /** The file name the device sees at the end of the song's address: some receivers go by it. */
    fun fileNameFor(send: CastSend, path: String): String = when (send) {
        is CastSend.AsIs -> "song" + Paths.extension(path).lowercase(Locale.ROOT)
        CastSend.Convert -> "song.wav"
    }
}

package com.mpaulrenlund.audiofool.cast

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.mpaulrenlund.audiofool.core.cast.CastFormat
import com.mpaulrenlund.audiofool.core.cast.CastSend
import com.mpaulrenlund.audiofool.core.cast.FileSong
import com.mpaulrenlund.audiofool.core.cast.PcmSource
import com.mpaulrenlund.audiofool.core.cast.ServedSong
import com.mpaulrenlund.audiofool.core.cast.SongServer
import com.mpaulrenlund.audiofool.core.cast.WavInputStream
import com.mpaulrenlund.audiofool.core.cast.WavLayout
import com.mpaulrenlund.audiofool.core.cast.WavPlan
import com.mpaulrenlund.audiofool.core.format.Display
import com.mpaulrenlund.audiofool.core.library.AudioFormats
import com.mpaulrenlund.audiofool.core.library.LibraryRelocator
import com.mpaulrenlund.audiofool.core.model.Track
import com.mpaulrenlund.audiofool.playback.BassRuntime
import com.mpaulrenlund.audiofool.playback.Decoder
import java.io.IOException
import java.io.InputStream
import java.net.Inet4Address
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.SecureRandom

/**
 * The songs a Cast device fetches from the phone (Play On, 2026-12-04): a [SongServer] on the
 * Wi-Fi address, and the songs offered to it, each at an address with a random token, so
 * nothing else on the network can ask for a file by its path. Only the last few offered stay
 * reachable. Songs a Cast device plays go as their own files; the rest are decoded with BASS
 * and sent as WAV ([CastFormat]).
 */
class CastSongs(private val context: Context) {
    /** One song offered: its address, the MIME type the device is told, and how it goes. */
    class Offer(val track: Track, val token: String, val send: CastSend, val url: String, val mime: String) {
        /** A converted song's WAV, worked out on the first request (it opens the song). */
        @Volatile var wav: Pair<WavPlan, WavLayout>? = null
    }

    private val server = SongServer(::resolve) { Log.i(TAG, it) }
    private val offers = LinkedHashMap<String, Offer>()
    private val random = SecureRandom()

    @Synchronized
    fun start() {
        if (!server.running) server.start()
    }

    @Synchronized
    fun stop() {
        server.stop()
        offers.clear()
    }

    /** [track] at an address the device can fetch, or null with no Wi-Fi address to give it. */
    @Synchronized
    fun offer(track: Track): Offer? {
        start()
        val host = wifiAddress() ?: return null
        val send = CastFormat.choose(track.filePath, track.kind, track.sampleRate, track.bitDepth)
        val token = ByteArray(16).also(random::nextBytes).joinToString("") { "%02x".format(it) }
        val url = "http://$host:${server.port}/t/$token/${CastFormat.fileNameFor(send, track.filePath)}"
        val mime = (send as? CastSend.AsIs)?.mime ?: CastFormat.WAV_MIME
        val offer = Offer(track, token, send, url, mime)
        offers[token] = offer
        // The song before stays for a moment (the device may still be reading its end); older ones go.
        while (offers.size > KEEP) offers.remove(offers.keys.first())
        return offer
    }

    /** How [offer] goes, for the debug panel's Opened log: "FLAC as it is", "ALAC → WAV 24-Bit · 44.1 kHz". */
    fun describe(offer: Offer): String = when (offer.send) {
        is CastSend.AsIs -> "${offer.track.kind} as it is"
        CastSend.Convert -> {
            val plan = plannedWav(offer.track)
            "${offer.track.kind} → WAV" + (plan?.let { " ${it.bits}-Bit · ${Display.sampleRate(it.sampleRate)}" } ?: "")
        }
    }

    /** A volume is being ejected: connections reading from it close at once (docs/traps.md). */
    fun letGoOf(root: String) = server.letGoOf { LibraryRelocator.isUnder(it, root) }

    @Synchronized
    private fun offerFor(token: String): Offer? = offers[token]

    /** The server's lookup (its own threads): "/t/<token>/song.flac". */
    private fun resolve(path: String): ServedSong? {
        val token = path.removePrefix("/t/").substringBefore('/')
        val offer = offerFor(token) ?: return null
        return when (val send = offer.send) {
            is CastSend.AsIs -> FileSong(offer.track.filePath, send.mime).takeIf { java.io.File(it.path).isFile }
            CastSend.Convert -> wavSong(offer)
        }
    }

    /** A converted song: its WAV's layout from a first opening of the song, then a decoder per request. */
    private fun wavSong(offer: Offer): ServedSong? {
        val (plan, layout) = offer.wav ?: run {
            if (!BassRuntime.initialise()) return null
            val decoder = Decoder.open(offer.track) ?: return null
            try {
                val plan = CastFormat.wav(decoder.format.sampleRate, sourceBits(offer.track))
                val seconds = decoder.lengthSeconds.takeIf { it > 0 } ?: (offer.track.durationMs / 1000.0)
                (plan to WavLayout.of(plan.sampleRate, decoder.format.channels, plan.bits, seconds)).also { offer.wav = it }
            } finally {
                decoder.close()
            }
        }
        return object : ServedSong {
            override val mime = CastFormat.WAV_MIME
            override val length = layout.totalBytes
            override val path = offer.track.filePath
            override fun open(offset: Long): InputStream {
                val source = BassPcm.open(offer.track) ?: throw IOException("couldn't open ${offer.track.filePath}")
                return WavInputStream(layout, offset, source, plan.decimation)
            }
        }
    }

    /** The WAV a converted song would go as, from its tags (the readout's and the log's words). */
    private fun plannedWav(track: Track): WavPlan? {
        val rate = if (AudioFormats.isDsd(track.filePath)) BassRuntime.DSD_PCM_RATE else track.sampleRate ?: return null
        return CastFormat.wav(rate, sourceBits(track))
    }

    /** The song's own depth, where it has one (not DSD, whose 1 bit decodes to float). */
    private fun sourceBits(track: Track): Int? = if (AudioFormats.isDsd(track.filePath)) null else track.bitDepth

    /** The phone's IPv4 address on the Wi-Fi (or Ethernet), where a Cast device can reach it. */
    private fun wifiAddress(): String? {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return null
        @Suppress("DEPRECATION")
        val networks = cm.allNetworks.toList()
        val local = networks.filter { n ->
            cm.getNetworkCapabilities(n)?.let { it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || it.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) } == true
        }
        for (network in local) {
            val address = cm.getLinkProperties(network)?.linkAddresses?.map { it.address }
                ?.firstOrNull { it is Inet4Address && !it.isLoopbackAddress && !it.isLinkLocalAddress }
            if (address != null) return address.hostAddress
        }
        return null
    }

    private companion object {
        const val TAG = "AudioFoolCast"
        const val KEEP = 3
    }
}

/** A song's samples as float from BASS ([Decoder], DSD as PCM at 88.2 kHz), for a converted song's WAV. */
private class BassPcm private constructor(private val decoder: Decoder) : PcmSource {
    override val channels: Int = decoder.format.channels
    private val bytes: ByteBuffer = ByteBuffer.allocateDirect(Decoder.CHUNK_FRAMES * channels * 4).order(ByteOrder.nativeOrder())

    override fun seek(seconds: Double) {
        decoder.seekSeconds(seconds)
    }

    override fun read(into: FloatArray): Int {
        if (!decoder.read(bytes, android.media.AudioFormat.ENCODING_PCM_FLOAT)) return 0
        val floats = bytes.asFloatBuffer()
        val n = minOf(floats.remaining(), into.size - into.size % channels)
        floats.get(into, 0, n)
        return n / channels
    }

    override fun close() = decoder.close()

    companion object {
        fun open(track: Track): BassPcm? {
            if (!BassRuntime.initialise()) return null
            return Decoder.open(track)?.let(::BassPcm)
        }
    }
}

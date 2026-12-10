package com.mpaulrenlund.audiofool.core.cast

import java.io.File
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URI
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CastTest {
    // ---- what goes as it is, and what is converted ----

    @Test
    fun formatsACastDevicePlaysGoAsTheyAre() {
        assertEquals(CastSend.AsIs("audio/mpeg"), CastFormat.choose("/m/a.mp3", "MP3", 44100, null))
        assertEquals(CastSend.AsIs("audio/flac"), CastFormat.choose("/m/a.FLAC", "FLAC", 96000, 24))
        assertEquals(CastSend.AsIs("audio/ogg"), CastFormat.choose("/m/a.ogg", "Ogg Vorbis", 44100, null))
        assertEquals(CastSend.AsIs("audio/ogg"), CastFormat.choose("/m/a.opus", "Opus", 48000, null))
        assertEquals(CastSend.AsIs("audio/mp4"), CastFormat.choose("/m/a.m4a", "AAC", 44100, null))
    }

    @Test
    fun everythingElseIsConverted() {
        assertEquals(CastSend.Convert, CastFormat.choose("/m/a.m4a", "ALAC", 44100, 16))
        assertEquals(CastSend.Convert, CastFormat.choose("/m/a.flac", "FLAC", 192000, 24))
        assertEquals(CastSend.Convert, CastFormat.choose("/m/a.flac", "FLAC", 44100, 32))
        assertEquals(CastSend.Convert, CastFormat.choose("/m/a.dsf", "DSD", 2822400, 1))
        assertEquals(CastSend.Convert, CastFormat.choose("/m/a.ape", "APE", 44100, 16))
        assertEquals(CastSend.Convert, CastFormat.choose("/m/a.wv", "WavPack", 44100, 16))
        assertEquals(CastSend.Convert, CastFormat.choose("/m/a.aiff", "AIFF", 44100, 16))
        // WAV is written again, so its header is a plain one.
        assertEquals(CastSend.Convert, CastFormat.choose("/m/a.wav", "WAV", 44100, 16))
    }

    @Test
    fun convertedSongsStayAtOrUnder96kHz() {
        assertEquals(WavPlan(44100, 16, 1), CastFormat.wav(44100, 16))
        assertEquals(WavPlan(96000, 24, 1), CastFormat.wav(96000, 24))
        assertEquals(WavPlan(88200, 24, 2), CastFormat.wav(176400, 24))
        assertEquals(WavPlan(96000, 24, 2), CastFormat.wav(192000, 32))
        assertEquals(WavPlan(88200, 24, 4), CastFormat.wav(352800, 24))
        // DSD decodes to 88.2 kHz float: 24-bit.
        assertEquals(WavPlan(88200, 24, 1), CastFormat.wav(88200, null))
    }

    // ---- the WAV ----

    @Test
    fun headerIsCanonicalPcm() {
        val layout = WavLayout(96000, 2, 24, 1000)
        val h = ByteBuffer.wrap(layout.header()).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(44, layout.header().size)
        assertEquals("RIFF", String(layout.header(), 0, 4, Charsets.US_ASCII))
        assertEquals(36 + 6000, h.getInt(4))
        assertEquals(1, h.getShort(20).toInt())
        assertEquals(2, h.getShort(22).toInt())
        assertEquals(96000, h.getInt(24))
        assertEquals(96000 * 6, h.getInt(28))
        assertEquals(6, h.getShort(32).toInt())
        assertEquals(24, h.getShort(34).toInt())
        assertEquals(6000, h.getInt(40))
        assertEquals(44L + 6000, layout.totalBytes)
    }

    @Test
    fun streamIsExactlyAsLongAsTheLayout() {
        val layout = WavLayout(44100, 2, 16, 10_000)
        // The song ends early: silence fills the rest.
        val short = WavInputStream(layout, 0, Sine(44100, 2, 1000.0, frames = 4_000), 1).readBytes()
        assertEquals(layout.totalBytes.toInt(), short.size)
        // It runs long: cut at the layout's end.
        val long = WavInputStream(layout, 0, Sine(44100, 2, 1000.0, frames = 50_000), 1).readBytes()
        assertEquals(layout.totalBytes.toInt(), long.size)
    }

    @Test
    fun aRangeGivesTheSameBytesAsTheWhole() {
        val layout = WavLayout(48000, 2, 24, 20_000)
        val whole = WavInputStream(layout, 0, Sine(48000, 2, 440.0, frames = 20_000), 1).readBytes()
        for (start in listOf(0L, 10L, 44L, 45L, 47L, 44L + 6 * 12_345, layout.totalBytes - 7)) {
            val part = WavInputStream(layout, start, Sine(48000, 2, 440.0, frames = 20_000), 1).readBytes()
            assertContentEquals(whole.copyOfRange(start.toInt(), whole.size), part, "from byte $start")
        }
    }

    @Test
    fun sixteenBitSamplesAreTheSourcesOwn() {
        val layout = WavLayout(44100, 1, 16, 3)
        val bytes = WavInputStream(layout, 0, Fixed(floatArrayOf(0.5f, -1f, 1f)), 1).readBytes()
        val b = ByteBuffer.wrap(bytes, 44, 6).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(16384, b.short.toInt())
        assertEquals(-32768, b.short.toInt())
        assertEquals(32767, b.short.toInt())
    }

    // ---- dividing down ----

    @Test
    fun audibleSoundPassesUnchanged() {
        // 10 kHz and 20 kHz at 192 kHz, halved to 96 kHz.
        for (hz in listOf(1000.0, 10_000.0, 20_000.0)) {
            val db = gainDb(192000, 2, hz)
            assertTrue(abs(db) < 0.05, "$hz Hz changed by $db dB")
        }
    }

    @Test
    fun whatWouldFoldBackIsRemoved() {
        // 60 kHz at 192 kHz would land at 36 kHz after halving: it must be gone.
        assertTrue(gainDb(192000, 2, 60_000.0) < -70, "60 kHz kept at ${gainDb(192000, 2, 60_000.0)} dB")
        // 120 kHz at 352.8 kHz, quartered to 88.2 kHz.
        assertTrue(gainDb(352800, 4, 120_000.0) < -70)
    }

    @Test
    fun dividingDownStreamsAcrossCalls() {
        val input = Sine(192000, 2, 5000.0, frames = 10_001)
        val all = FloatArray(10_001 * 2).also { input.read(it) }
        val oneGo = Decimator(2, 2).process(all, 10_001)
        val d = Decimator(2, 2)
        val inParts = d.process(all.copyOfRange(0, 333 * 2), 333) + d.process(all.copyOfRange(333 * 2, all.size), 10_001 - 333)
        assertEquals(oneGo.size, inParts.size)
        for (i in oneGo.indices) assertEquals(oneGo[i], inParts[i], 1e-6f)
    }

    // ---- ranges and the server ----

    @Test
    fun rangesAreRead() {
        assertNull(HttpRange.parse(null, 100))
        assertEquals(0L..99L, HttpRange.parse("bytes=0-", 100))
        assertEquals(10L..19L, HttpRange.parse("bytes=10-19", 100))
        assertEquals(90L..99L, HttpRange.parse("bytes=90-500", 100))
        assertEquals(80L..99L, HttpRange.parse("bytes=-20", 100))
        assertNull(HttpRange.parse("bytes=0-1,5-6", 100))
        assertFailsWith<HttpRange.Unsatisfiable> { HttpRange.parse("bytes=100-", 100) }
    }

    @Test
    fun serverServesSongsWholeAndInRanges() {
        val file = File.createTempFile("cast", ".flac").apply { deleteOnExit() }
        val content = ByteArray(200_000) { (it * 31 % 251).toByte() }
        file.writeBytes(content)
        val server = SongServer({ path -> if (path == "/t/abc/song.flac") FileSong(file.path, "audio/flac") else null })
        server.start(InetAddress.getLoopbackAddress())
        try {
            val base = "http://127.0.0.1:${server.port}"
            val whole = URI("$base/t/abc/song.flac").toURL().openConnection() as HttpURLConnection
            assertEquals(200, whole.responseCode)
            assertEquals("audio/flac", whole.contentType)
            assertEquals("bytes", whole.getHeaderField("Accept-Ranges"))
            assertContentEquals(content, whole.inputStream.readBytes())

            val part = URI("$base/t/abc/song.flac").toURL().openConnection() as HttpURLConnection
            part.setRequestProperty("Range", "bytes=150000-")
            assertEquals(206, part.responseCode)
            assertEquals("bytes 150000-199999/200000", part.getHeaderField("Content-Range"))
            assertContentEquals(content.copyOfRange(150_000, 200_000), part.inputStream.readBytes())

            val head = URI("$base/t/abc/song.flac").toURL().openConnection() as HttpURLConnection
            head.requestMethod = "HEAD"
            assertEquals(200, head.responseCode)
            assertEquals("200000", head.getHeaderField("Content-Length"))

            val other = URI("$base/t/nope/song.flac").toURL().openConnection() as HttpURLConnection
            assertEquals(404, other.responseCode)
        } finally {
            server.stop()
        }
    }

    // ---- helpers ----

    /** The gain, in dB, of dividing a [hz] sine at [rate] by [factor], measured after the filter has settled. */
    private fun gainDb(rate: Int, factor: Int, hz: Double): Double {
        val frames = 200_000
        val input = FloatArray(frames * 2).also { Sine(rate, 2, hz, frames).read(it) }
        val out = Decimator(factor, 2).process(input, frames)
        val settled = out.copyOfRange(2_000 * 2, out.size)
        var sum = 0.0
        for (i in settled.indices step 2) sum += settled[i].toDouble() * settled[i]
        val rms = sqrt(sum / (settled.size / 2))
        return 20 * log10(rms / (0.5 / sqrt(2.0)))
    }

    /** A sine at half scale, [frames] long; seekable to the frame. */
    private class Sine(val rate: Int, override val channels: Int, val hz: Double, val frames: Int) : PcmSource {
        private var at = 0
        override fun seek(seconds: Double) {
            at = Math.round(seconds * rate).toInt()
        }

        override fun read(into: FloatArray): Int {
            val n = minOf(into.size / channels, frames - at)
            if (n <= 0) return 0
            for (i in 0 until n) {
                val v = (0.5 * sin(2 * PI * hz * (at + i) / rate)).toFloat()
                for (c in 0 until channels) into[i * channels + c] = if (c == 0) v else -v
            }
            at += n
            return n
        }

        override fun close() {}
    }

    private class Fixed(val samples: FloatArray) : PcmSource {
        override val channels = 1
        private var at = 0
        override fun seek(seconds: Double) {}
        override fun read(into: FloatArray): Int {
            val n = minOf(into.size, samples.size - at)
            if (n <= 0) return 0
            System.arraycopy(samples, at, into, 0, n)
            at += n
            return n
        }

        override fun close() {}
    }
}

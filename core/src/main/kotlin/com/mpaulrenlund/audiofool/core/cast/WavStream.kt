package com.mpaulrenlund.audiofool.core.cast

import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToLong

/**
 * A WAV file of known length, as a Cast device fetches it (Play On, 2026-12-04): a 44-byte
 * canonical header (WAVE_FORMAT_PCM) and the samples after it. The device asks for byte
 * ranges to seek, so every byte's place maps to a frame ([frameAt]).
 */
class WavLayout(val sampleRate: Int, val channels: Int, val bits: Int, val frames: Long) {
    val bytesPerFrame: Int get() = channels * bits / 8
    val dataBytes: Long get() = frames * bytesPerFrame
    val totalBytes: Long get() = HEADER_BYTES + dataBytes

    /** The frame the byte at [offset] (from the file's start) belongs to; 0 inside the header. */
    fun frameAt(offset: Long): Long = if (offset <= HEADER_BYTES) 0 else (offset - HEADER_BYTES) / bytesPerFrame

    /** The canonical header: RIFF, fmt (PCM), data. */
    fun header(): ByteArray {
        val b = ByteBuffer.allocate(HEADER_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        val riffSize = (totalBytes - 8).coerceAtMost(0xFFFF_FFFFL)
        b.put("RIFF".toByteArray(Charsets.US_ASCII)).putInt(riffSize.toInt())
        b.put("WAVE".toByteArray(Charsets.US_ASCII))
        b.put("fmt ".toByteArray(Charsets.US_ASCII)).putInt(16)
        b.putShort(1) // WAVE_FORMAT_PCM
        b.putShort(channels.toShort())
        b.putInt(sampleRate)
        b.putInt(sampleRate * bytesPerFrame)
        b.putShort(bytesPerFrame.toShort())
        b.putShort(bits.toShort())
        b.put("data".toByteArray(Charsets.US_ASCII)).putInt(dataBytes.coerceAtMost(0xFFFF_FFFFL).toInt())
        return b.array()
    }

    companion object {
        const val HEADER_BYTES = 44

        /** [lengthSeconds] of audio at [sampleRate]. */
        fun of(sampleRate: Int, channels: Int, bits: Int, lengthSeconds: Double) =
            WavLayout(sampleRate, channels, bits, (lengthSeconds * sampleRate).roundToLong().coerceAtLeast(0))
    }
}

/**
 * Where a converted song's samples come from: interleaved float frames at the decoder's own
 * rate. The app's is BASS ([com.mpaulrenlund.audiofool] `cast/CastSources`); the tests' a sine.
 */
interface PcmSource : AutoCloseable {
    val channels: Int

    /** Moves to [seconds] into the song. */
    fun seek(seconds: Double)

    /** Fills [into] with up to `into.size / channels` frames; the number read, 0 at the end. */
    fun read(into: FloatArray): Int
}

/**
 * The bytes of [layout]'s WAV from [startByte] on: the rest of the header, then the samples
 * of [source] from the matching frame, divided down by [decimation] ([Decimator]) and written
 * as [WavLayout.bits]-bit integers. Exactly as long as the layout says: silence after a song
 * that ends early, and nothing past the end of one that runs long.
 */
class WavInputStream(
    private val layout: WavLayout,
    startByte: Long,
    private val source: PcmSource,
    decimation: Int,
) : InputStream() {
    private val header = layout.header()
    private var position = startByte.coerceIn(0, layout.totalBytes)
    private val decimator = if (decimation > 1) Decimator(decimation, layout.channels) else null
    private val input = FloatArray(CHUNK_FRAMES * decimation * layout.channels)

    /** Converted bytes waiting to be read, and how far into them reading is. */
    private var pending = ByteArray(0)
    private var pendingAt = 0
    private var sourceEnded = false

    /** Bytes of the first frame to drop, when a range starts part-way into one. */
    private var skip = 0

    init {
        if (position >= WavLayout.HEADER_BYTES) {
            val frame = layout.frameAt(position)
            skip = ((position - WavLayout.HEADER_BYTES) % layout.bytesPerFrame).toInt()
            // The layout's rate is the one sent; the same moment in the source.
            source.seek(frame.toDouble() / layout.sampleRate)
        } else {
            source.seek(0.0)
        }
    }

    override fun read(): Int {
        val one = ByteArray(1)
        return if (read(one, 0, 1) <= 0) -1 else one[0].toInt() and 0xFF
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (len == 0) return 0
        if (position >= layout.totalBytes) return -1
        // The header first.
        if (position < WavLayout.HEADER_BYTES) {
            val n = minOf(len.toLong(), WavLayout.HEADER_BYTES - position).toInt()
            System.arraycopy(header, position.toInt(), b, off, n)
            position += n
            return n
        }
        if (pendingAt >= pending.size) fill()
        val left = layout.totalBytes - position
        val n = minOf(len.toLong(), (pending.size - pendingAt).toLong(), left).toInt()
        System.arraycopy(pending, pendingAt, b, off, n)
        pendingAt += n
        position += n
        return n
    }

    /** Decodes, divides down and converts the next chunk into [pending]; silence once the song has ended. */
    private fun fill() {
        val channels = layout.channels
        var frames = 0
        var samples: FloatArray? = null
        if (!sourceEnded) {
            val got = source.read(input)
            if (got <= 0) {
                sourceEnded = true
            } else if (decimator != null) {
                val out = decimator.process(input, got)
                samples = out
                frames = out.size / channels
            } else {
                samples = input
                frames = got
            }
        }
        if (samples == null) {
            // Past the song's own end: silence, as long as the layout still has to run.
            frames = CHUNK_FRAMES
            samples = FloatArray(frames * channels)
        }
        val bytesPerSample = layout.bits / 8
        val bytes = ByteArray(frames * channels * bytesPerSample)
        var at = 0
        for (i in 0 until frames * channels) {
            val v = samples[i]
            if (bytesPerSample == 2) {
                val s = toInt(v, 32768.0, 32767)
                bytes[at++] = s.toByte()
                bytes[at++] = (s shr 8).toByte()
            } else {
                val s = toInt(v, 8388608.0, 8388607)
                bytes[at++] = s.toByte()
                bytes[at++] = (s shr 8).toByte()
                bytes[at++] = (s shr 16).toByte()
            }
        }
        pending = bytes
        pendingAt = skip.coerceAtMost(bytes.size)
        skip = 0
    }

    override fun close() = source.close()

    private companion object {
        /** Frames converted at a time, after dividing down. */
        const val CHUNK_FRAMES = 8192

        fun toInt(sample: Float, scale: Double, max: Int): Int {
            val v = Math.round(sample * scale)
            return v.coerceIn(-max - 1L, max.toLong()).toInt()
        }
    }
}

package com.mpaulrenlund.audiofool.core.cast

import java.io.BufferedInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.util.Collections
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * What the server hands out at one address: a MIME type, a length, and the bytes from any
 * offset (the device asks for ranges to seek).
 */
interface ServedSong {
    val mime: String
    val length: Long

    /** Where it comes from, so an ejected card can be let go of ([SongServer.letGoOf]). */
    val path: String

    fun open(offset: Long): InputStream
}

/** A "Range: bytes=…" header against a body of [length] bytes: the first and last byte asked for, or null for the whole. */
object HttpRange {
    /** The range asked for; null when there is none or it isn't one this server reads (the whole is sent then). Throws [Unsatisfiable] past the end. */
    fun parse(header: String?, length: Long): LongRange? {
        val spec = header?.trim()?.takeIf { it.startsWith("bytes=", ignoreCase = true) }?.substring(6)?.trim() ?: return null
        // One range only; a list is answered with the whole body.
        if (',' in spec) return null
        val dash = spec.indexOf('-').takeIf { it >= 0 } ?: return null
        val a = spec.substring(0, dash).trim()
        val b = spec.substring(dash + 1).trim()
        if (a.isEmpty()) {
            // The last N bytes.
            val n = b.toLongOrNull() ?: return null
            if (n <= 0) throw Unsatisfiable()
            return maxOf(0, length - n) until length
        }
        val start = a.toLongOrNull() ?: return null
        if (start >= length) throw Unsatisfiable()
        val end = if (b.isEmpty()) length - 1 else (b.toLongOrNull() ?: return null).coerceAtMost(length - 1)
        if (end < start) return null
        return start..end
    }

    class Unsatisfiable : Exception()
}

/**
 * A small HTTP/1.1 server on the phone's Wi-Fi address that a Cast device fetches songs from
 * (Play On, 2026-12-04). It serves only the addresses [resolve] knows (a song's random
 * token), GET and HEAD, single byte ranges, one request per connection. Started while
 * casting and stopped after.
 */
class SongServer(
    /** The song at a request's path ("/t/<token>/song.flac"), or null for a 404. */
    private val resolve: (String) -> ServedSong?,
    private val log: (String) -> Unit = {},
) {
    private var socket: ServerSocket? = null
    private var pool: ExecutorService? = null

    /** Open connections, with the path of the song each one reads. */
    private val open = Collections.synchronizedMap(HashMap<Socket, String>())

    val port: Int get() = socket?.localPort ?: 0
    val running: Boolean get() = socket?.isClosed == false

    /** Listens on [bind] (every address by default) at a port the system picks. */
    @Synchronized
    fun start(bind: InetAddress? = null) {
        if (running) return
        val server = ServerSocket(0, 16, bind)
        socket = server
        val threads = Executors.newCachedThreadPool { r -> Thread(r, "AudioFoolCast").apply { isDaemon = true } }
        pool = threads
        threads.execute {
            while (!server.isClosed) {
                val client = try {
                    server.accept()
                } catch (e: IOException) {
                    break
                }
                threads.execute { serve(client) }
            }
        }
    }

    @Synchronized
    fun stop() {
        runCatching { socket?.close() }
        socket = null
        synchronized(open) { open.keys.toList() }.forEach { runCatching { it.close() } }
        pool?.shutdownNow()
        pool = null
    }

    /** A volume is being ejected: every connection reading a song under [isUnder] is closed at once (docs/traps.md). */
    fun letGoOf(isUnder: (String) -> Boolean) {
        synchronized(open) { open.filterValues(isUnder).keys.toList() }.forEach { runCatching { it.close() } }
    }

    private fun serve(client: Socket) {
        client.use { s ->
            try {
                s.soTimeout = READ_TIMEOUT_MS
                val input = BufferedInputStream(s.getInputStream())
                val requestLine = readLine(input) ?: return
                val headers = HashMap<String, String>()
                while (true) {
                    val line = readLine(input) ?: return
                    if (line.isEmpty()) break
                    val colon = line.indexOf(':')
                    if (colon > 0) headers[line.substring(0, colon).trim().lowercase(Locale.ROOT)] = line.substring(colon + 1).trim()
                }
                val parts = requestLine.split(' ')
                val method = parts.getOrNull(0)?.uppercase(Locale.ROOT) ?: return
                val path = parts.getOrNull(1)?.substringBefore('?') ?: return
                val out = s.getOutputStream()
                if (method == "OPTIONS") {
                    respond(out, "204 No Content", emptyList())
                    return
                }
                if (method != "GET" && method != "HEAD") {
                    respond(out, "405 Method Not Allowed", listOf("Allow" to "GET, HEAD, OPTIONS"))
                    return
                }
                val song = resolve(path)
                if (song == null) {
                    log("404 $method $path")
                    respond(out, "404 Not Found", listOf("Content-Length" to "0"))
                    return
                }
                open[s] = song.path
                val range = try {
                    HttpRange.parse(headers["range"], song.length)
                } catch (e: HttpRange.Unsatisfiable) {
                    respond(out, "416 Range Not Satisfiable", listOf("Content-Range" to "bytes */${song.length}", "Content-Length" to "0"))
                    return
                }
                val first = range?.first ?: 0L
                val last = range?.last ?: (song.length - 1)
                val count = (last - first + 1).coerceAtLeast(0)
                val head = mutableListOf("Content-Type" to song.mime, "Content-Length" to count.toString(), "Accept-Ranges" to "bytes")
                if (range != null) head += "Content-Range" to "bytes $first-$last/${song.length}"
                log("${if (range != null) 206 else 200} $method $path bytes $first-$last/${song.length}")
                respond(out, if (range != null) "206 Partial Content" else "200 OK", head)
                if (method == "HEAD" || count == 0L) return
                song.open(first).use { body -> copy(body, out, count) }
                out.flush()
            } catch (e: SocketException) {
                // The device closed the connection (a seek, the next song) or the song was let go of.
            } catch (e: IOException) {
                log("connection ended: ${e.message}")
            } finally {
                open.remove(s)
            }
        }
    }

    private fun respond(out: OutputStream, status: String, headers: List<Pair<String, String>>) {
        val text = StringBuilder("HTTP/1.1 ").append(status).append("\r\n")
        // The Default Media Receiver is a web page on the device: it may read the song cross-origin.
        for ((k, v) in headers + listOf("Access-Control-Allow-Origin" to "*", "Access-Control-Allow-Headers" to "Range", "Access-Control-Expose-Headers" to "Content-Range, Content-Length, Accept-Ranges", "Connection" to "close")) {
            text.append(k).append(": ").append(v).append("\r\n")
        }
        text.append("\r\n")
        out.write(text.toString().toByteArray(Charsets.ISO_8859_1))
        out.flush()
    }

    private fun copy(from: InputStream, to: OutputStream, count: Long) {
        val buffer = ByteArray(64 * 1024)
        var left = count
        while (left > 0) {
            val n = from.read(buffer, 0, minOf(buffer.size.toLong(), left).toInt())
            if (n < 0) break
            to.write(buffer, 0, n)
            left -= n
        }
    }

    /** One header line, without its CRLF; null at the end of the stream. */
    private fun readLine(input: InputStream): String? {
        val line = StringBuilder()
        while (true) {
            val c = input.read()
            if (c < 0) return if (line.isEmpty()) null else line.toString()
            if (c == '\n'.code) return line.toString().trimEnd('\r')
            if (line.length > MAX_LINE) return null
            line.append(c.toChar())
        }
    }

    private companion object {
        const val READ_TIMEOUT_MS = 30_000
        const val MAX_LINE = 8192
    }
}

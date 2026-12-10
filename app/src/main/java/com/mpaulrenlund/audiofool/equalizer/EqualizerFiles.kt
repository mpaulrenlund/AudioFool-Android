package com.mpaulrenlund.audiofool.equalizer

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.IOException

/**
 * The Equalizer's Import and Export (2026-12-08): a preset file the user picks with Android's
 * file picker (a `.peace` file from Peace, or AutoEq text), and the preset in use written where
 * the user says with Android's save dialog. Off the main thread.
 */
object EqualizerFiles {
    /** A preset file is a few kB; anything this big isn't one. */
    private const val MAX_BYTES = 1 shl 20

    /** The picked file's name and text, or null when it can't be read (or is too big to be a preset). */
    fun read(context: Context, uri: Uri): Pair<String, String>? = try {
        val name = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Preset.peace"
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            val read = input.readNBytes(MAX_BYTES + 1)
            if (read.size > MAX_BYTES) null else read
        }
        bytes?.let { name to text(it) }
    } catch (e: IOException) {
        null
    } catch (e: SecurityException) {
        null
    }

    /** Writes [text] to [uri]; false when it couldn't. */
    fun write(context: Context, uri: Uri, text: String): Boolean = try {
        context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) } != null
    } catch (e: IOException) {
        false
    } catch (e: SecurityException) {
        false
    }

    /** UTF-8, or UTF-16 with its byte-order mark (Windows' Notepad can save either); a UTF-8 mark dropped. */
    internal fun text(bytes: ByteArray): String = when {
        bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte() -> String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte() -> String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        else -> String(bytes, Charsets.UTF_8).removePrefix("\uFEFF")
    }
}

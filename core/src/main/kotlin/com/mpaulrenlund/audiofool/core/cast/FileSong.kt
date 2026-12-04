package com.mpaulrenlund.audiofool.core.cast

import java.io.File
import java.io.FileInputStream
import java.io.InputStream

/** A song served as it is ([CastSend.AsIs]): the file's own bytes from any offset. */
class FileSong(override val path: String, override val mime: String) : ServedSong {
    override val length: Long = File(path).length()

    override fun open(offset: Long): InputStream {
        val stream = FileInputStream(path)
        try {
            stream.channel.position(offset)
        } catch (e: Exception) {
            stream.close()
            throw e
        }
        return stream
    }
}

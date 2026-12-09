package com.mpaulrenlund.audiofool.core.equalizer

import java.io.File
import java.io.IOException
import java.text.Collator
import java.util.Locale

/**
 * The presets AudioFool offers on the phone: its own folder, holding Peace presets (`.peace`)
 * and Equalizer APO / AutoEq text files (`.txt`). The desktop's `EqPresetLibrary` also reads
 * Peace's folder; a phone has none, so the user's presets come with the app instead and are
 * copied into the folder once (the user's call, 2026-12-08).
 *
 * Ported from the desktop's AudioFool.Core/Equalizer/EqPresetLibrary.cs (session 79).
 */
object EqPresetLibrary {
    /**
     * Every preset in [folder], sorted by name. A folder that is missing or unreadable gives
     * none; a file that can't be read is skipped. Unsupported presets are included, so they can
     * be shown as such.
     */
    fun load(folder: File?): List<EqPreset> {
        val files = try {
            folder?.listFiles()?.filter { it.isFile } ?: return emptyList()
        } catch (e: SecurityException) {
            return emptyList()
        }
        val collator = Collator.getInstance(Locale.getDefault()).apply { strength = Collator.SECONDARY }
        val presets = ArrayList<EqPreset>()
        for (file in files.sortedWith { a, b -> collator.compare(a.nameWithoutExtension, b.nameWithoutExtension) }) {
            try {
                when (file.extension.lowercase()) {
                    "peace" -> presets.add(PeacePresetReader.read(file))
                    "txt" -> presets.add(EqualizerApoTextReader.read(file))
                }
            } catch (e: IOException) {
                // a file being written: leave it out this time
            }
        }
        return presets
    }

    /** Reads a preset from [text] as the file [fileName] would be read: by its extension, `.peace` or AutoEq text. */
    fun parse(fileName: String, text: String): EqPreset {
        val name = fileName.substringBeforeLast('.', fileName)
        return if (fileName.endsWith(".peace", ignoreCase = true)) PeacePresetReader.parse(name, text)
        else EqualizerApoTextReader.parse(name, text)
    }
}

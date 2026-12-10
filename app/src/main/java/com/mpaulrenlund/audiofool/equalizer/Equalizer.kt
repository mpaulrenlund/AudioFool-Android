package com.mpaulrenlund.audiofool.equalizer

import android.content.SharedPreferences
import android.content.res.AssetManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.mpaulrenlund.audiofool.core.equalizer.EqEdit
import com.mpaulrenlund.audiofool.core.equalizer.EqPreset
import com.mpaulrenlund.audiofool.core.equalizer.EqPresetLibrary
import com.mpaulrenlund.audiofool.core.equalizer.EqPresetNames
import com.mpaulrenlund.audiofool.core.equalizer.EqPresetWriter
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * The built-in equalizer on the phone (2026-12-08, the user's request: "build an EQ into
 * AudioFool-Android … mimicking a lot of the same features as Peace APO. 12 or 13 band eq.
 * Pre-amp gain setting. Saving presets"). Spec 6.7.
 *
 * - **Presets** are files in `no_backup/eq/`, `.peace` as Peace writes them (or Equalizer APO's
 *   text for an AutoEq import with shelves), so one exported goes straight into Peace on the PC.
 *   The user's four Peace presets come with the app (`assets/eq/`, the user's call) and are
 *   copied in the first time, after which they are the user's to edit, rename or delete.
 * - **The preset in use** is a working copy ([preset]): every slider moves it, and it is what
 *   plays while the EQ is [on]; Save writes it back to its file. It is kept, edits and all, in
 *   SharedPreferences `equalizer` with the on/off, so a restart plays exactly what was heard.
 * - **Off means untouched**: the output stage gets null ([heard]) and leaves every sample alone.
 *
 * The screens read Compose state; files are read and written on one background thread
 * ([serial]), as [com.mpaulrenlund.audiofool.playlists.Playlists] does.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class Equalizer(
    private val folder: File,
    private val prefs: SharedPreferences,
    private val assets: AssetManager?,
    private val scope: CoroutineScope,
    /** Where state is published: the main thread (a test passes one that runs at once). */
    private val main: CoroutineDispatcher = Dispatchers.Main,
    /** Where files are read and written, one thing at a time. */
    private val serial: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(1),
    /** How long a slider rests before its edits are kept (a test passes 0: kept at once). */
    private val keepAfterMs: Long = KEEP_AFTER_MS,
) {

    /** Whether the equalizer runs. Off when nothing is saved: the sound only changes when the user asks. */
    var on: Boolean by mutableStateOf(prefs.getBoolean(KEY_ON, false))
        private set

    /** The preset in use, edits and all: what plays while [on]. */
    var preset: EqPreset by mutableStateOf(savedWorkingCopy() ?: EqEdit.flat())
        private set

    /** The saved preset [preset] is, or was chosen from; null for one never saved. */
    var source: String? by mutableStateOf(prefs.getString(KEY_SOURCE, null))
        private set

    /** Every saved preset, A to Z. */
    var presets: List<EqPreset> by mutableStateOf(emptyList())
        private set

    /** Moves when the presets on disk are read again, for a screen that lists them. */
    var version: Int by mutableIntStateOf(0)
        private set

    /** A line for the screen after an import or an export ("Imported Some IEM."), or a problem; null when there is none. */
    var note: String? by mutableStateOf(null)

        /** Told the preset to play, or null for none, at every change (the player). Main thread. */
    var onChange: (EqPreset?) -> Unit = {}

    /** What the output stage should run: the preset while on, else nothing. */
    val heard: EqPreset? get() = preset.takeIf { on }

    /** True while [preset] differs from its saved file, or was never saved. */
    val edited: Boolean
        get() {
            val saved = source?.let { name -> presets.firstOrNull { it.name.equals(name, ignoreCase = true) } } ?: return true
            return !saved.sameAs(preset)
        }

    init {
        scope.launch(serial) {
            val firstTime = !folder.exists()
            if (firstTime) seed()
            val read = EqPresetLibrary.load(folder).filter { it.isSupported }
            withContext(main) {
                presets = read
                version++
                // The first start: the user's own bass boost ready, as Peace had it last.
                if (firstTime && prefs.getString(KEY_TEXT, null) == null) {
                    (read.firstOrNull { it.name == FIRST_PRESET } ?: read.firstOrNull())?.let { use(it, it.name) }
                }
            }
        }
    }

    // ---- turning it on and choosing ----

    fun turn(on: Boolean) {
        if (this.on == on) return
        this.on = on
        prefs.edit().putBoolean(KEY_ON, on).apply()
        onChange(heard)
    }

    /** The saved preset called [name] becomes the one in use (any edits to the last are let go, as Peace does). */
    fun choose(name: String) {
        val chosen = presets.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: return
        use(chosen, chosen.name)
    }

    /** A slider or a box moved: [edited] plays at once, and is kept once the slider rests ([keepSoon]). */
    fun edit(edited: EqPreset) {
        if (edited == preset) return
        preset = edited
        keepSoon()
        if (on) onChange(heard)
    }

    private fun use(chosen: EqPreset, from: String?) {
        preset = chosen
        source = from
        keep()
        if (on) onChange(heard)
    }

    // ---- saving ----

    /** Writes the preset in use back over its file (or as a new one, never saved before). Null, or the problem in words. */
    fun save(): String? {
        val name = source ?: return saveAs(preset.name)
        return write(preset.copy(name = name), replacing = name)
    }

    /** Saves the preset in use under [name], as a new preset, and goes on with that one. */
    fun saveAs(name: String): String? {
        EqPresetNames.problemWith(name, presets.map { it.name })?.let { return it }
        return write(preset.copy(name = name.trim()), replacing = null)
    }

    /**
     * Renames the preset in use and its file. Its saved sound goes under the new name as it was;
     * edits not saved yet stay edits, on the preset now called [name].
     */
    fun rename(name: String): String? {
        val old = source
        EqPresetNames.problemWith(name, presets.map { it.name }, renaming = old)?.let { return it }
        val newName = name.trim()
        val saved = old?.let { o -> presets.firstOrNull { it.name.equals(o, ignoreCase = true) } }
        preset = preset.copy(name = newName)
        if (saved == null) {
            keep()
            if (on) onChange(heard)
            return null
        }
        val renamed = saved.copy(name = newName)
        val file = File(folder, "$newName.${EqPresetWriter.extensionFor(renamed)}")
        presets = (presets.filterNot { it === saved } + renamed.copy(sourcePath = file.path))
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        source = newName
        keep()
        if (on) onChange(heard)
        val oldFile = saved.sourcePath?.let(::File)
        val text = EqPresetWriter.write(renamed)
        scope.launch(serial) {
            try {
                writeFile(file, text)
                if (oldFile != null && oldFile.path != file.path) oldFile.delete()
            } catch (e: IOException) {
                android.util.Log.w("AudioFoolEq", "couldn't rename ${oldFile?.name} to ${file.name}", e)
            }
            reload()
        }
        return null
    }

    /** Deletes the preset in use's file; the next preset (or a flat one) is used in its place, with its sound. */
    fun delete() {
        val name = source ?: return
        val saved = presets.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: return
        val left = presets.filterNot { it === saved }
        val next = left.getOrNull(presets.indexOf(saved).coerceAtMost(left.size - 1).coerceAtLeast(0))
        presets = left
        if (next != null) use(next, next.name) else use(EqEdit.flat(EqPresetNames.unique("Flat", emptyList())), null)
        scope.launch(serial) {
            saved.sourcePath?.let { File(it).delete() }
            reload()
        }
    }

    /**
     * A preset file the user picked ([fileName], [text]): a `.peace` file from Peace, or
     * Equalizer APO / AutoEq text. Saved among the presets (a number after the name when it is
     * taken) and used. A preset with parts AudioFool doesn't run is refused, saying which.
     */
    fun import(fileName: String, text: String): String? {
        val read = EqPresetLibrary.parse(fileName, text)
        if (!read.isSupported) return "AudioFool can't play ${read.name}: it uses ${read.unsupported.joinToString(", ")}."
        if (read.bands.isEmpty() && read.preampDb == 0.0) return "${read.name} has no filters AudioFool could find."
        val name = EqPresetNames.unique(read.name.replace(Regex("[/\\\\:*?\"<>|]"), " ").trim().take(EqPresetNames.MAX_LENGTH), presets.map { it.name })
        return write(read.copy(name = name), replacing = null)
    }

    /** The preset in use as a file to send out: its name with `.peace` (or `.txt`), and its text. */
    fun exported(): Pair<String, String> = "${preset.name}.${EqPresetWriter.extensionFor(preset)}" to EqPresetWriter.write(preset)

    /**
     * Writes [written] as its own file and makes it the preset in use. [replacing]: the saved
     * preset it takes the place of. The list is updated at once; the disk on [serial].
     */
    private fun write(written: EqPreset, replacing: String?): String? {
        val file = File(folder, "${written.name}.${EqPresetWriter.extensionFor(written)}")
        val text = EqPresetWriter.write(written)
        val entry = written.copy(sourcePath = file.path)
        presets = (presets.filterNot { replacing != null && it.name.equals(replacing, ignoreCase = true) } + entry)
            .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        use(entry, entry.name)
        scope.launch(serial) {
            try {
                writeFile(file, text)
                // Saved again under the other extension (shelves added or gone): no old copy left.
                File(folder, "${written.name}.${if (file.extension == "peace") "txt" else "peace"}").delete()
            } catch (e: IOException) {
                android.util.Log.w("AudioFoolEq", "couldn't save ${file.name}", e)
            }
            reload()
        }
        return null
    }

    /** [text] into [file] whole or not at all: written beside it, then moved over it. */
    private fun writeFile(file: File, text: String) {
        folder.mkdirs()
        val temp = File(folder, ".${file.name}.new")
        temp.writeText(text)
        if (!temp.renameTo(file)) {
            file.delete()
            if (!temp.renameTo(file)) throw IOException("couldn't move ${temp.name} over ${file.name}")
        }
    }

    private suspend fun reload() {
        val read = EqPresetLibrary.load(folder).filter { it.isSupported }
        withContext(main) {
            presets = read
            version++
        }
    }

    /** The user's presets, from the app's assets into the folder: once, the first time. */
    private fun seed() {
        folder.mkdirs()
        val names = assets?.list(ASSETS)?.filter { it.endsWith(".peace", ignoreCase = true) } ?: return
        for (name in names) {
            try {
                assets.open("$ASSETS/$name").use { input -> File(folder, name).outputStream().use { input.copyTo(it) } }
            } catch (e: IOException) {
                android.util.Log.w("AudioFoolEq", "couldn't copy $name", e)
            }
        }
    }

    // ---- the working copy, kept ----

    private var keeping: Job? = null

    /**
     * Keeps the working copy [keepAfterMs] after the last of a run of edits, not at each one: a
     * slider sends dozens a second, and each keep writes the whole preset out (the code review of
     * 2026-12-09). Anything else that changes the preset keeps it at once ([keep]).
     */
    private fun keepSoon() {
        if (keepAfterMs <= 0) return keep()
        keeping?.cancel()
        keeping = scope.launch(main) {
            delay(keepAfterMs)
            keeping = null
            keep()
        }
    }

    private fun keep() {
        keeping?.cancel()
        keeping = null
        prefs.edit()
            .putString(KEY_TEXT, EqPresetWriter.write(preset))
            .putString(KEY_NAME, preset.name)
            .putString(KEY_KIND, EqPresetWriter.extensionFor(preset))
            .apply {
                val from = source
                if (from != null) putString(KEY_SOURCE, from) else remove(KEY_SOURCE)
            }
            .apply()
    }

    private fun savedWorkingCopy(): EqPreset? {
        val text = prefs.getString(KEY_TEXT, null) ?: return null
        val name = prefs.getString(KEY_NAME, null) ?: return null
        val read = EqPresetLibrary.parse("$name.${prefs.getString(KEY_KIND, "peace")}", text)
        return read.takeIf { it.isSupported }
    }

    companion object {
        const val PREFS = "equalizer"
        private const val KEEP_AFTER_MS = 300L
        private const val ASSETS = "eq"
        private const val FIRST_PRESET = "Marcus Bass Boost"
        private const val KEY_ON = "on"
        private const val KEY_TEXT = "text"
        private const val KEY_NAME = "name"
        private const val KEY_KIND = "kind"
        private const val KEY_SOURCE = "source"
    }
}

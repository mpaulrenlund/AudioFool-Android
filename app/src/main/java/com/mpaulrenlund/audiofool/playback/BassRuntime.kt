package com.mpaulrenlund.audiofool.playback

import com.mpaulrenlund.audiofool.core.library.AudioFormats
import com.mpaulrenlund.audiofool.core.model.Track
import com.un4seen.bass.BASS
import com.un4seen.bass.BASSDSD
import java.util.concurrent.ConcurrentHashMap

/**
 * One-time BASS start-up and add-on loading. Ported from the desktop's
 * `AudioFool.Core/Playback/BassRuntime.cs`.
 *
 * BASS is only ever a decoder here: it starts on device 0 ("no sound") and
 * AudioFool's own output stage ([OutputStage]) writes what it decodes to an
 * `AudioTrack`, so BASS never holds an output of its own. Missing add-ons are
 * reported rather than thrown, so the app still runs and can say which formats
 * are unavailable.
 */
object BassRuntime {
    /** Add-on library to the formats it enables, as the desktop lists them. */
    private val optionalPlugins = listOf(
        "libbassflac.so" to "FLAC",
        "libbassdsd.so" to "DSD (.dsf, .dff)",
        "libbassopus.so" to "Opus",
        "libbass_aac.so" to "AAC / M4A",
        "libbassalac.so" to "ALAC",
        "libbassape.so" to "APE (Monkey's Audio)",
        "libbasswv.so" to "WavPack",
        "libbass_mpc.so" to "Musepack",
        "libbass_ac3.so" to "AC-3",
        // WMA is absent: un4seen publishes basswma for Windows only. TAK and DTS
        // have no add-on on any platform (the desktop's README).
    )

    /** The rate DSD is converted to PCM at. */
    const val DSD_PCM_RATE = 88200

    @Volatile var isInitialised = false
        private set

    /** Set when BASS itself could not start. */
    @Volatile var initError: String? = null
        private set

    var availableFormats: List<String> = emptyList()
        private set
    var missingFormats: List<String> = emptyList()
        private set

    /** BASS's version, "2.4.17.x", for the debug panel. */
    var version: String = ""
        private set

    @Synchronized
    fun initialise(): Boolean {
        if (isInitialised) return true
        try {
            if (!BASS.BASS_Init(0, 48000, 0) && BASS.BASS_ErrorGetCode() != BASS.BASS_ERROR_ALREADY) {
                initError = "BASS could not initialise (error ${BASS.BASS_ErrorGetCode()})."
                return false
            }
        } catch (e: LinkageError) {
            // Not found, or (asked a second time) its class already failed to load.
            initError = "The BASS library is missing from this build."
            return false
        }

        val v = BASS.BASS_GetVersion()
        version = "${v ushr 24}.${(v ushr 16) and 0xff}.${(v ushr 8) and 0xff}.${v and 0xff}"

        // Always present in BASS itself.
        val available = mutableListOf("MP3", "Ogg Vorbis", "WAV / AIFF", "MOD / S3M / XM / IT")
        val missing = mutableListOf<String>()
        for ((library, formats) in optionalPlugins) {
            val handle = BASS.BASS_PluginLoad(library, 0)
            if (handle == 0) {
                missing += formats
                continue
            }
            available += formats
            // For the audio path panel (spec 6.5): the add-on's name, and the extensions it says it reads.
            val name = library.removePrefix("lib").removeSuffix(".so").uppercase()
            addOnNames[handle] = name
            runCatching { BASS.BASS_PluginGetInfo(handle) }.getOrNull()?.formats?.forEach { form ->
                form?.exts?.split(';')?.forEach { ext -> extension(ext.trim().removePrefix("*"))?.let { addOnByExtension.putIfAbsent(it, name) } }
            }
        }
        availableFormats = available
        missingFormats = missing

        // DSD that isn't sent as DoP is converted to PCM. The desktop picks the highest
        // 44.1-family rate its exclusive device clocks, else 88.2 kHz; here always
        // 88.2 kHz (DSD64's rate over 32), which USB DACs and the M21 all take.
        BASS.BASS_SetConfig(BASSDSD.BASS_CONFIG_DSD_FREQ, DSD_PCM_RATE)
        isInitialised = true
        return true
    }

    /** Each loaded add-on's name ("BASSFLAC", from its file), by the handle BASS gave it. */
    private val addOnNames = ConcurrentHashMap<Int, String>()

    /** The add-on each extension ("flac") is declared by, from `BASS_PluginGetInfo`: for a song not decoded yet. */
    private val addOnByExtension = ConcurrentHashMap<String, String>()

    /** The add-on that decoded each kind of song so far, "" for BASS itself ([noteDecoded]). */
    private val decodedBy = ConcurrentHashMap<String, String>()

    /**
     * [Decoder] notes which add-on opened [track] (`BASS_CHANNELINFO.plugin`, 0 for BASS
     * itself), so the audio path panel names the one that did (spec 6.5): an .m4a is
     * BASS_AAC's or BASSALAC's by what it holds. DSD is always BASSDSD's, DoP too (its own
     * call, which leaves `plugin` empty).
     */
    fun noteDecoded(track: Track, plugin: Int) {
        val name = if (AudioFormats.isDsd(track.filePath)) DSD_ADD_ON else addOnNames[plugin] ?: ""
        decodedBy[kindKey(track)] = name
    }

    /** The add-on that decodes [track]: the one seen decoding its kind, else the one declaring its extension; null for BASS itself. */
    fun addOnOf(track: Track): String? {
        decodedBy[kindKey(track)]?.let { return it.ifEmpty { null } }
        if (AudioFormats.isDsd(track.filePath)) return DSD_ADD_ON
        return extension(track.filePath)?.let { addOnByExtension[it] }
    }

    private fun kindKey(track: Track) = "${track.kind}|${extension(track.filePath) ?: ""}"

    private fun extension(path: String): String? =
        path.substringAfterLast('/').substringAfterLast('.', "").lowercase().takeIf { it.isNotEmpty() }

    private const val DSD_ADD_ON = "BASSDSD"
}

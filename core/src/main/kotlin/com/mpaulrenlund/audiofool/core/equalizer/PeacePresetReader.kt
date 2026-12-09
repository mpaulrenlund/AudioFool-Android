package com.mpaulrenlund.audiofool.core.equalizer

import java.io.File

/**
 * Reads a Peace preset (`.peace`, an INI file; Peace is Equalizer APO's front end). AudioFool
 * runs the part Peace calls "All" (every speaker): the `[Frequencies]`, `[Gains]` and
 * `[Qualities]` sliders as peak filters, the `PreAmp`, and `[Disabled]` sliders left out.
 * Anything else that would change the sound is reported in [EqPreset.unsupported] rather than
 * guessed at: Peace's other filter types (`[Filters]`; their codes aren't documented),
 * per-speaker gains, Graphic EQ, routing and the surround effect.
 *
 * Ported from the desktop's AudioFool.Core/Equalizer/PeacePresetReader.cs (session 79).
 */
object PeacePresetReader {
    /** Sections that only describe the preset or Peace's own window. */
    private val IGNORED = setOf("speakers", "sliders", "configuration")

    /** `[General]` keys that don't change the sound. */
    private val HARMLESS_GENERAL = setOf("description", "configuration icon")

    private val KNOWN = setOf("general", "frequencies", "gains", "qualities", "disabled", "filters")

    private val PER_SPEAKER_PREAMP = Regex("^PreAmp\\d+$", RegexOption.IGNORE_CASE)
    private val PER_SPEAKER_GAINS = Regex("^Gains\\d+$", RegexOption.IGNORE_CASE)

    /** Per-speaker frequencies and qualities: the sliders' layout, which changes nothing without gains. */
    private val PER_SPEAKER_SHAPE = Regex("^(Frequencies|Qualities|Filters|Disabled)\\d+$", RegexOption.IGNORE_CASE)

    fun read(file: File): EqPreset = parse(file.nameWithoutExtension, file.readText(), file.path)

    fun parse(name: String, text: String, sourcePath: String? = null): EqPreset {
        val sections = parseIni(text)
        val unsupported = ArrayList<String>()

        fun section(name: String): Map<String, String> = sections[name.lowercase()]?.values ?: emptyMap()

        var preamp = 0.0
        for ((key, value) in section("General")) {
            when {
                key.equals("PreAmp", ignoreCase = true) -> {
                    val p = number(value)
                    if (p == null) unsupported.add("a preamp it can't read ($value)") else preamp = p
                }
                PER_SPEAKER_PREAMP.matches(key) -> {
                    val p = number(value)
                    if (p == null || p != 0.0) unsupported.add("a preamp for single speakers")
                }
                key.equals("GraphicEQ", ignoreCase = true) -> if (value.trim() != "0") unsupported.add("Graphic EQ")
                key.equals("Routing", ignoreCase = true) -> if (value.trim().isNotEmpty()) unsupported.add("channel routing")
                key.lowercase() !in HARMLESS_GENERAL && value.trim().isNotEmpty() ->
                    unsupported.add("a setting AudioFool doesn't know ($key)")
            }
        }

        val frequencies = numbered(section("Frequencies"), "Frequency")
        val gains = numbered(section("Gains"), "Gain")
        val qualities = numbered(section("Qualities"), "Quality")
        val disabled = numbered(section("Disabled"), "Disabled")
        val filterTypes = numbered(section("Filters"), "Filter")

        val bands = ArrayList<EqBand>()
        for ((n, frequencyText) in frequencies.toSortedMap()) {
            val off = disabled[n]
            if (off != null && off.trim() != "0") continue

            var gain = 0.0
            val gainText = gains[n]
            if (gainText != null) {
                val g = number(gainText)
                if (g == null) {
                    unsupported.add("a gain it can't read (slider $n: $gainText)")
                    continue
                }
                gain = g
            }
            if (n in filterTypes) {
                // Peace's filter-type codes aren't in its help or Equalizer APO's; the stock
                // presets put 14 on a low shelf and 15 on a high shelf, but that's two data
                // points, not a definition. At 0 dB any of these filters changes nothing, so
                // only a slider that's moved counts.
                if (gain != 0.0) unsupported.add("a filter type other than peak (slider $n)")
                continue
            }

            val frequency = number(frequencyText)?.takeIf { it > 0 }
            val q = qualities[n]?.let(::number)?.takeIf { it > 0 }
            if (frequency == null || q == null) {
                if (gain != 0.0) unsupported.add("a slider it can't read (slider $n)")
                continue
            }

            bands.add(EqBand.peak(frequency, gain, q))
        }

        for ((section, read) in sections) {
            val values = read.values
            if (section.isEmpty() || section in IGNORED || PER_SPEAKER_SHAPE.matches(section)) continue
            if (PER_SPEAKER_GAINS.matches(section)) {
                if (values.values.any { number(it).let { g -> g == null || g != 0.0 } }) unsupported.add("gains for single speakers")
                continue
            }
            if (section == "surround") {
                val on = values.entries.firstOrNull { it.key.equals("Surround On", ignoreCase = true) }?.value
                if (on != null && on.trim() != "0") unsupported.add("the surround effect")
                continue
            }
            if (section in KNOWN) continue
            if (values.isNotEmpty()) unsupported.add("a section AudioFool doesn't know ([${read.name}])")
        }

        if (bands.size > EqDesign.MAX_BANDS) unsupported.add("more than ${EqDesign.MAX_BANDS} filters")

        return EqPreset(name, preamp, bands, unsupported.distinct(), EqPresetFormat.Peace, sourcePath)
    }

    /** One section of the file: its name as written, and its keys and values in the file's order. */
    private class Section(val name: String) {
        val values = LinkedHashMap<String, String>()
    }

    /** Sections by name (lower case). Keys before any section go under "". */
    private fun parseIni(text: String): Map<String, Section> {
        val sections = LinkedHashMap<String, Section>()
        var current = Section("")
        sections[""] = current

        for (raw in text.split('\n')) {
            val line = raw.trim()
            if (line.isEmpty() || line[0] == ';' || line[0] == '#') continue
            if (line[0] == '[' && line[line.length - 1] == ']') {
                val name = line.substring(1, line.length - 1).trim()
                current = sections.getOrPut(name.lowercase()) { Section(name) }
                continue
            }
            val eq = line.indexOf('=')
            if (eq > 0) {
                val key = line.substring(0, eq).trim()
                val values = current.values
                // Case-insensitive keys, as the desktop's: a later spelling replaces an earlier one.
                values.keys.firstOrNull { it.equals(key, ignoreCase = true) }?.let { values.remove(it) }
                values[key] = line.substring(eq + 1).trim()
            }
        }
        return sections
    }

    /** `Gain3=1.5` under the prefix "Gain" becomes 3 → "1.5". */
    private fun numbered(section: Map<String, String>, prefix: String): Map<Int, String> {
        val result = HashMap<Int, String>()
        for ((key, value) in section) {
            if (key.length > prefix.length && key.startsWith(prefix, ignoreCase = true)) {
                val digits = key.substring(prefix.length)
                if (digits.all { it in '0'..'9' }) digits.toIntOrNull()?.let { result[it] = value }
            }
        }
        return result
    }

    /** A number with a point or a comma for decimals (Peace writes the user's locale's). */
    internal fun number(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
}

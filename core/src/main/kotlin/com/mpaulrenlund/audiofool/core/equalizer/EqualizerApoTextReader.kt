package com.mpaulrenlund.audiofool.core.equalizer

import java.io.File

/**
 * Reads Equalizer APO's own configuration text, the format AutoEq and Room EQ Wizard write:
 * `Preamp: -6.2 dB` and `Filter 1: ON PK Fc 105 Hz Gain 2.4 dB Q 0.70` lines. Each line is read
 * the way Equalizer APO reads it (BiQuadFilterFactory.cpp: the same patterns, the same default
 * widths, a comma taken as a decimal point, Room EQ Wizard's "1.000 Hz" taken as 1000 Hz). Peak
 * and shelf filters run; any other filter type or command is reported in
 * [EqPreset.unsupported]. `OFF` filters and `#` comments are skipped.
 *
 * Ported from the desktop's AudioFool.Core/Equalizer/EqualizerApoTextReader.cs (session 79).
 */
object EqualizerApoTextReader {
    private val FILTER_COMMAND = Regex("^Filter\\s*\\d*$", RegexOption.IGNORE_CASE)
    private val PREAMP_VALUE = Regex("^\\s*([-+0-9.eE]+)\\s*dB")
    private val FILTER_TYPE = Regex("^\\s*ON\\s+([A-Za-z]+)")
    private val FREQUENCY = Regex("\\s+Fc\\s*([-+0-9.eE ]+)\\s*H\\s*z")
    private val GAIN = Regex("\\s+Gain\\s*([-+0-9.eE]+)\\s*dB")
    private val Q_VALUE = Regex("\\s+Q\\s*([-+0-9.eE]+)")
    private val BANDWIDTH = Regex("\\s+BW\\s+Oct\\s*([-+0-9.eE]+)")
    private val SLOPE = Regex("^\\s*([-+0-9.eE]+)\\s*dB")

    fun read(file: File): EqPreset = parse(file.nameWithoutExtension, file.readText(), file.path)

    fun parse(name: String, text: String, sourcePath: String? = null): EqPreset {
        var preamp = 0.0
        val bands = ArrayList<EqBand>()
        val unsupported = ArrayList<String>()

        for (raw in text.split('\n')) {
            val line = raw.trim()
            if (line.isEmpty() || line[0] == '#') continue

            val colon = line.indexOf(':')
            if (colon <= 0) continue // Equalizer APO ignores a line that isn't a command

            val command = line.substring(0, colon).trim()
            val parameters = line.substring(colon + 1)

            when {
                command.equals("Preamp", ignoreCase = true) -> {
                    val db = PREAMP_VALUE.find(parameters.replace(',', '.'))?.groupValues?.get(1)?.let(::number)
                    if (db != null) preamp += db // several preamps add up (Equalizer APO 0.8 and later)
                    else unsupported.add("a preamp it can't read ($line)")
                }
                command.startsWith("Filter", ignoreCase = true) && FILTER_COMMAND.matches(command) ->
                    readFilter(line, parameters.replace(',', '.'), bands, unsupported)
                command.equals("Channel", ignoreCase = true) && parameters.trim().equals("all", ignoreCase = true) -> Unit
                // the default: what follows applies to every channel
                else -> unsupported.add("$command: lines")
            }
        }

        if (bands.size > EqDesign.MAX_BANDS) unsupported.add("more than ${EqDesign.MAX_BANDS} filters")

        return EqPreset(name, preamp, bands, unsupported.distinct(), EqPresetFormat.EqualizerApo, sourcePath)
    }

    private fun readFilter(line: String, parameters: String, bands: MutableList<EqBand>, unsupported: MutableList<String>) {
        val typeMatch = FILTER_TYPE.find(parameters) ?: return // OFF, or no type: Equalizer APO adds nothing

        val type = typeMatch.groupValues[1]
        val kind = when (type) {
            "PK", "PEQ", "Modal" -> EqFilterKind.Peak
            "LS", "LSC" -> EqFilterKind.LowShelf
            "HS", "HSC" -> EqFilterKind.HighShelf
            "None" -> return
            else -> {
                unsupported.add("$type filters")
                return
            }
        }

        val rest = parameters.substring(typeMatch.range.last + 1)
        val shelf = kind != EqFilterKind.Peak

        val frequency = FREQUENCY.find(rest)?.let { readFrequency(it.groupValues[1]) } ?: -1.0
        if (!(frequency > 0)) {
            unsupported.add("a filter with no frequency ($line)")
            return
        }

        val gain = GAIN.find(rest)?.groupValues?.get(1)?.let(::number)
        if (gain == null) {
            unsupported.add("a filter with no gain ($line)")
            return
        }

        var width = 0.0
        var widthKind = EqWidth.Q
        Q_VALUE.find(rest)?.groupValues?.get(1)?.let(::number)?.let { width = it }
        if (!shelf) {
            BANDWIDTH.find(rest)?.groupValues?.get(1)?.let(::number)?.let {
                width = it
                widthKind = EqWidth.Bandwidth
            }
        }
        if (shelf) {
            SLOPE.find(rest)?.groupValues?.get(1)?.let(::number)?.let {
                width = it
                widthKind = EqWidth.Slope
            }
        }

        var corner = false
        if (width == 0.0) {
            if (!shelf) {
                unsupported.add("a peak filter with no Q ($line)")
                return
            }
            width = 0.9 // Equalizer APO: "found out by experimentation with RoomEQWizard"
            widthKind = EqWidth.Slope
        } else if (shelf) {
            if (widthKind == EqWidth.Slope) width /= 12.0 // a 12 dB slope is S = 1
            corner = !type.endsWith('C')
        }

        bands.add(EqBand(kind, frequency, gain, width, widthKind, corner))
    }

    /**
     * Equalizer APO's getFreq: a five-or-more-character number with a point four from the end
     * and no exponent is Room EQ Wizard's thousands separator ("1.000" is 1000).
     */
    private fun readFrequency(text: String): Double {
        val s = text.replace(" ", "")
        var value = number(s) ?: return -1.0
        if (s.length >= 5 && s.indexOfAny(charArrayOf('e', 'E')) < 0 && s[s.length - 4] == '.') value *= 1000.0
        return value
    }

    private fun number(text: String): Double? = text.trim().toDoubleOrNull()?.takeIf { it.isFinite() }
}

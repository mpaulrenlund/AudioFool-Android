package com.mpaulrenlund.audiofool.core.equalizer

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Writes a preset back out (the phone's own: the desktop only reads presets, and edits them in
 * Peace). A preset of peak filters only is written as Peace writes its "13 sliders equalizer",
 * so Peace on the PC opens it as it opens its own and [PeacePresetReader] reads back exactly
 * what was written; anything with a shelf or a bandwidth (an AutoEq import) is written as
 * Equalizer APO's own text, which [EqualizerApoTextReader] reads back exactly.
 */
object EqPresetWriter {
    /** Peace's speakers, as its own files list them: "All" and the eight it knows. */
    private val SPEAKERS = listOf(
        "all" to "All", "L" to "Left", "R" to "Right", "C" to "Center", "SUB" to "Subwoofer",
        "RL" to "Left rear", "RR" to "Right rear", "SL" to "Left side", "SR" to "Right side",
    )

    /** True when [preset] can be written as a `.peace` file: peak filters with a Q only. */
    fun fitsPeace(preset: EqPreset): Boolean =
        preset.bands.all { it.kind == EqFilterKind.Peak && it.widthKind == EqWidth.Q && !it.cornerFrequency }

    /** The file name's extension [write] uses for [preset]: "peace" or "txt". */
    fun extensionFor(preset: EqPreset): String = if (fitsPeace(preset)) "peace" else "txt"

    /** [preset] as the text of its file: `.peace` where it fits, Equalizer APO's text otherwise. */
    fun write(preset: EqPreset): String = if (fitsPeace(preset)) peace(preset) else equalizerApo(preset)

    /** [preset] as a `.peace` file, laid out as Peace lays out its own. Peak filters only. */
    fun peace(preset: EqPreset): String {
        require(fitsPeace(preset)) { "Only peak filters with a Q go in a .peace file." }
        val bands = preset.bands
        val sb = StringBuilder()
        fun line(text: String) = sb.append(text).append("\r\n")

        fun sliders(suffix: String) {
            line("[Frequencies$suffix]")
            bands.forEachIndexed { i, b -> line("Frequency${i + 1}=${number(b.frequencyHz)}") }
            if (suffix.isEmpty()) {
                line("[Gains]")
                // Peace leaves a slider at 0 dB out; a missing gain reads as 0.
                bands.forEachIndexed { i, b -> if (b.gainDb != 0.0) line("Gain${i + 1}=${number(b.gainDb)}") }
            }
            line("[Qualities$suffix]")
            bands.forEachIndexed { i, b -> line("Quality${i + 1}=${number(b.width)}") }
        }

        sliders("")
        for (speaker in 1 until SPEAKERS.size) sliders(speaker.toString())
        line("[General]")
        line("Description=${bands.size} sliders equalizer using peak filters")
        line("Configuration Icon=2")
        if (preset.preampDb != 0.0) line("PreAmp=${number(preset.preampDb)}")
        line("[Speakers]")
        SPEAKERS.forEachIndexed { i, (target, name) ->
            line("SpeakerId$i=$i")
            line("SpeakerTargets$i=$target")
            line("SpeakerName$i=$name")
        }
        return sb.toString()
    }

    /** [preset] as Equalizer APO's own text, as AutoEq writes it. */
    fun equalizerApo(preset: EqPreset): String {
        val sb = StringBuilder()
        sb.append("Preamp: ").append(number(preset.preampDb)).append(" dB\r\n")
        preset.bands.forEachIndexed { i, b ->
            val type = when (b.kind) {
                EqFilterKind.Peak -> "PK"
                EqFilterKind.LowShelf -> if (b.cornerFrequency) "LS" else "LSC"
                EqFilterKind.HighShelf -> if (b.cornerFrequency) "HS" else "HSC"
            }
            sb.append("Filter ").append(i + 1).append(": ON ").append(type)
            // A shelf's slope goes right after the type, in dB per octave (12 dB is S = 1).
            if (b.widthKind == EqWidth.Slope) sb.append(' ').append(number(b.width * 12)).append(" dB")
            sb.append(" Fc ").append(number(b.frequencyHz)).append(" Hz")
            sb.append(" Gain ").append(number(b.gainDb)).append(" dB")
            when (b.widthKind) {
                EqWidth.Q -> sb.append(" Q ").append(number(b.width))
                EqWidth.Bandwidth -> sb.append(" BW Oct ").append(number(b.width))
                EqWidth.Slope -> Unit
            }
            sb.append("\r\n")
        }
        return sb.toString()
    }

    /** Up to six decimals, none when whole, a point for decimals: "8.2", "-6.1", "20000", "1.41". */
    internal fun number(value: Double): String {
        val text = BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        return if (text == "-0") "0" else text
    }
}

/**
 * Preset names and the files they're kept in (the phone's own). A name is the file's name
 * without its extension, as Peace's are, so it can't hold what Windows refuses in a file name:
 * an exported preset must copy onto the PC as it is.
 */
object EqPresetNames {
    private val NOT_IN_A_NAME = charArrayOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')

    /** The longest name, in characters. */
    const val MAX_LENGTH = 60

    /** Why [name] can't be a preset's name, in plain words, or null when it can. */
    fun problemWith(name: String, taken: Collection<String>, renaming: String? = null): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Type a name."
            trimmed.length > MAX_LENGTH -> "That name is too long."
            trimmed.any { it in NOT_IN_A_NAME || it.code < 32 } -> "A name can't hold / \\ : * ? \" < > |."
            trimmed.startsWith('.') || trimmed.endsWith('.') -> "A name can't start or end with a dot."
            else -> taken.firstOrNull { it.equals(trimmed, ignoreCase = true) && !it.equals(renaming, ignoreCase = true) }
                ?.let { "There's already a preset called $it." }
        }
    }

    /** [base], or "[base] 2", "[base] 3" … : the first that no name in [taken] has (any case). */
    fun unique(base: String, taken: Collection<String>): String {
        val name = base.trim().ifEmpty { "Preset" }
        if (taken.none { it.equals(name, ignoreCase = true) }) return name
        var n = 2
        while (taken.any { it.equals("$name $n", ignoreCase = true) }) n++
        return "$name $n"
    }
}

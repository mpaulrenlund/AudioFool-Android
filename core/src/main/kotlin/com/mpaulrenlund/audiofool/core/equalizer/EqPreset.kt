package com.mpaulrenlund.audiofool.core.equalizer

// Ported from the desktop's AudioFool.Core/Equalizer/EqBand.cs and EqPreset.cs (session 79).

/** The filter shapes the built-in equalizer runs (Equalizer APO's PK, LS/LSC and HS/HSC). */
enum class EqFilterKind {
    /** A bell around the frequency. */
    Peak,

    /** Raises or lowers everything below the frequency. */
    LowShelf,

    /** Raises or lowers everything above the frequency. */
    HighShelf,
}

/** How a band's [EqBand.width] is meant, as in Equalizer APO. */
enum class EqWidth {
    /** A quality factor: higher is narrower. */
    Q,

    /** A bandwidth in octaves (peak filters only: Equalizer APO's "BW Oct"). */
    Bandwidth,

    /** A shelf slope S, where 1 is the steepest without overshoot (shelves only). */
    Slope,
}

/**
 * One filter of a preset, as written in the preset file. Equalizer APO's own rules for reading
 * the file (default widths, its "corner frequency" shelves) are applied by the readers, so this
 * is exactly what Equalizer APO would run.
 *
 * [cornerFrequency]: Equalizer APO's LS/HS with a Q or slope: [frequencyHz] is the shelf's
 * corner, and the filter is centred a little further in (BiQuadFilter.cpp, "frequency
 * adjustment for DCX2496"). LSC/HSC, and every Peace band, are centred on it.
 */
data class EqBand(
    val kind: EqFilterKind,
    val frequencyHz: Double,
    val gainDb: Double,
    val width: Double,
    val widthKind: EqWidth = EqWidth.Q,
    val cornerFrequency: Boolean = false,
) {
    companion object {
        /** A peak filter, the only kind a Peace preset AudioFool can play uses. */
        fun peak(frequencyHz: Double, gainDb: Double, q: Double) = EqBand(EqFilterKind.Peak, frequencyHz, gainDb, q)
    }
}

/** Where a preset came from. */
enum class EqPresetFormat {
    /** A Peace preset (`.peace`, an INI file). */
    Peace,

    /** Equalizer APO's own text, as AutoEq writes it (`Preamp:`, `Filter n:` lines). */
    EqualizerApo,
}

/**
 * An equalizer preset read from a file: a preamp and a list of filters. A preset that uses
 * anything AudioFool doesn't run lists it in [unsupported] and must not be played: playing the
 * rest of it would sound different from what its author set up.
 *
 * Kotlin's data class compares its lists by content, so two reads of one file are equal; the
 * desktop needed `SameAs` for that, kept here for the ported tests and the name rule (a name
 * differing only in case is the same preset).
 */
data class EqPreset(
    val name: String,
    val preampDb: Double,
    val bands: List<EqBand>,
    val unsupported: List<String>,
    val format: EqPresetFormat,
    val sourcePath: String? = null,
) {
    /** True when everything in the file is something AudioFool runs. */
    val isSupported: Boolean get() = unsupported.isEmpty()

    /** No preamp and no band that changes anything: playing it leaves the samples untouched. */
    val isFlat: Boolean get() = preampDb == 0.0 && bands.all { it.gainDb == 0.0 }

    /** The same preset as [other], sound for sound: the same name (any case), preamp, filters and unsupported parts. */
    fun sameAs(other: EqPreset?): Boolean =
        other != null &&
            name.equals(other.name, ignoreCase = true) &&
            preampDb == other.preampDb &&
            bands == other.bands &&
            unsupported == other.unsupported
}

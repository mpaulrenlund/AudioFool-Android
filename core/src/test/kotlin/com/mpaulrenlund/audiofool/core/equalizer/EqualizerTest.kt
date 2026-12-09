package com.mpaulrenlund.audiofool.core.equalizer

import java.io.File
import java.nio.file.Files
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The built-in equalizer's Core pieces: the filters, the processor that runs them on the output
 * thread, and the Peace and Equalizer APO readers. Ported from the desktop's EqualizerTests.cs
 * (session 79), with the same numbers.
 */
class EqualizerTest {
    companion object {
        fun fixture(name: String): File =
            File(checkNotNull(EqualizerTest::class.java.getResource("/testdata/eq/$name")) { "no fixture $name" }.toURI())

        fun preset(preampDb: Double, vararg bands: EqBand) = EqPreset("test", preampDb, bands.toList(), emptyList(), EqPresetFormat.EqualizerApo)

        fun sine(frequency: Double, amplitude: Double, sampleRate: Int, seconds: Double, channels: Int = 2): FloatArray {
            val frames = (sampleRate * seconds).toInt()
            val samples = FloatArray(frames * channels)
            for (f in 0 until frames) {
                val v = (amplitude * sin(2 * PI * frequency * f / sampleRate)).toFloat()
                for (c in 0 until channels) samples[f * channels + c] = v
            }
            return samples
        }

        fun noise(count: Int, seed: Int = 7): FloatArray {
            val random = Random(seed)
            return FloatArray(count) { (random.nextDouble() * 2 - 1).toFloat() }
        }
    }

    // ---------- the filters ----------

    @Test
    fun peakCoefficientsMatchTheCookbook() {
        // At a quarter of the rate cos w0 = 0 and sin w0 = 1, so the cookbook's formulas
        // reduce to numbers worked out by hand.
        val filter = Biquad.design(EqBand.peak(12_000.0, 6.0, 1.0), 48_000.0)!!

        val a = 10.0.pow(6.0 / 40)
        val alpha = 0.5
        val a0 = 1 + alpha / a
        assertEquals((1 + alpha * a) / a0, filter.b0, 1e-12)
        assertEquals(0.0, filter.b1, 1e-12)
        assertEquals((1 - alpha * a) / a0, filter.b2, 1e-12)
        assertEquals(0.0, filter.a1, 1e-12)
        assertEquals((1 - alpha / a) / a0, filter.a2, 1e-12)
    }

    @Test
    fun aPeakRaisesItsFrequencyByItsGainAndLeavesTheFarAwayAlone() {
        for ((frequency, gain, q, rate, farAway) in listOf(
            listOf(10.0, 2.0, 1.41, 192_000.0, 1_000.0),
            listOf(1_000.0, -6.0, 1.41, 44_100.0, 20.0),
            listOf(16_000.0, 3.5, 1.41, 48_000.0, 800.0),
            listOf(20_000.0, 1.5, 2.99, 44_100.0, 1_000.0),
            listOf(83.0, 1.76, 1.41, 352_800.0, 5_000.0),
        )) {
            val filter = Biquad.design(EqBand.peak(frequency, gain, q), rate)!!
            assertEquals(gain, filter.gainDbAt(frequency, rate), 0.005)
            assertTrue(abs(filter.gainDbAt(farAway, rate)) <= 0.1, "$frequency Hz far away")
        }
    }

    @Test
    fun aSineThroughASixDbBandComesOutAtTwiceTheAmplitude() {
        val rate = 48_000
        val design = EqDesign.forPreset(preset(0.0, EqBand.peak(1_000.0, 20 * log10(2.0), 1.41)), rate)
        val samples = sine(1_000.0, 0.25, rate, 1.0)

        EqProcessor(2).process(design, samples)

        var peak = 0f
        for (i in samples.size / 2 until samples.size) peak = max(peak, abs(samples[i]))
        assertEquals(0.5, peak.toDouble(), 0.0005)
    }

    @Test
    fun aShelfReachesItsGainOnItsSideAndHalfOfItAtItsFrequency() {
        val rate = 96_000.0
        for ((kind, shelfSide, otherSide) in listOf(
            Triple(EqFilterKind.LowShelf, 5.0, 10_000.0),
            Triple(EqFilterKind.HighShelf, 40_000.0, 20.0),
        )) {
            val frequency = if (kind == EqFilterKind.LowShelf) 105.0 else 4_000.0
            val filter = Biquad.design(EqBand(kind, frequency, 6.0, 0.7), rate)!!
            assertTrue(filter.gainDbAt(shelfSide, rate) in 5.95..6.05)
            assertEquals(3.0, filter.gainDbAt(frequency, rate), 0.005)
            assertTrue(abs(filter.gainDbAt(otherSide, rate)) <= 0.1)
        }
    }

    @Test
    fun aCornerFrequencyShelfIsCentredFurtherIn() {
        // Equalizer APO's LS (not LSC) with a Q: the given frequency is the shelf's corner, so
        // its half-gain point sits above it for a low shelf.
        val rate = 48_000.0
        val centred = Biquad.design(EqBand(EqFilterKind.LowShelf, 100.0, 6.0, 0.7), rate)!!
        val corner = Biquad.design(EqBand(EqFilterKind.LowShelf, 100.0, 6.0, 0.7, cornerFrequency = true), rate)!!

        assertEquals(3.0, centred.gainDbAt(100.0, rate), 0.005)
        assertTrue(corner.gainDbAt(100.0, rate) > 3.2)
    }

    @Test
    fun aBandAtOrAboveHalfTheRateIsLeftOut() {
        assertNull(Biquad.design(EqBand.peak(16_000.0, 3.0, 1.41), 32_000.0))
        assertNull(Biquad.design(EqBand.peak(20_000.0, 3.0, 1.41), 32_000.0))
        assertNotNull(Biquad.design(EqBand.peak(15_999.0, 3.0, 1.41), 32_000.0))

        val design = EqDesign.forPreset(preset(0.0, EqBand.peak(1_000.0, 3.0, 1.41), EqBand.peak(20_000.0, 3.0, 1.41)), 32_000)
        assertEquals(1, design.filterCount)
        assertEquals(1, design.skippedBands)
    }

    @Test
    fun unworkableNumbersMakeNoFilter() {
        assertNull(Biquad.design(EqBand.peak(0.0, 3.0, 1.41), 48_000.0))
        assertNull(Biquad.design(EqBand.peak(1_000.0, 3.0, 0.0), 48_000.0))
        assertNull(Biquad.design(EqBand.peak(1_000.0, Double.NaN, 1.41), 48_000.0))
        assertNull(Biquad.design(EqBand(EqFilterKind.Peak, 1_000.0, 3.0, 1.0, EqWidth.Slope), 48_000.0))
    }

    // ---------- the processor ----------

    @Test
    fun aFlatPresetLeavesEverySampleUntouched() {
        val flat = preset(0.0, EqBand.peak(100.0, 0.0, 1.41), EqBand.peak(1_000.0, 0.0, 1.41), EqBand.peak(10_000.0, 0.0, 1.41))
        assertTrue(flat.isFlat)
        val design = EqDesign.forPreset(flat, 44_100)
        assertTrue(design.isIdentity)

        val samples = noise(4_410 * 2)
        samples[10] = 1.5f // even past full scale
        val before = samples.copyOf()

        assertEquals(0, EqProcessor(2).process(design, samples))
        assertContentEquals(before, samples)
    }

    @Test
    fun noDesignLeavesEverySampleUntouched() {
        val samples = noise(1_000)
        val before = samples.copyOf()
        EqProcessor(2).process(null, samples)
        assertContentEquals(before, samples)
    }

    @Test
    fun aPreampAloneIsAPlainGain() {
        val design = EqDesign.forPreset(preset(20 * log10(0.5)), 44_100)
        assertFalse(design.isIdentity)
        val samples = noise(1_000)
        val before = samples.copyOf()

        EqProcessor(2).process(design, samples)

        for (i in samples.indices) assertEquals(before[i] * 0.5f, samples[i], 1e-6f)
    }

    @Test
    fun splittingTheAudioIntoBlocksChangesNothing() {
        val design = EqDesign.forPreset(PeacePresetReader.read(fixture("IER-M9 ChatGPT.peace")), 44_100)
        val whole = noise(44_100 * 2, seed = 3)
        val split = whole.copyOf()

        EqProcessor(2).process(design, whole)

        val processor = EqProcessor(2)
        var at = 0
        for (frames in listOf(441, 1, 4_410, 999, 16_000)) {
            processor.process(design, split, at, frames * 2)
            at += frames * 2
        }
        processor.process(design, split, at, split.size - at)

        assertContentEquals(whole, split)
    }

    @Test
    fun channelsAreFilteredApart() {
        // A sine on the left, silence on the right: the right must stay silent.
        val design = EqDesign.forPreset(preset(0.0, EqBand.peak(1_000.0, 6.0, 1.41)), 48_000)
        val samples = sine(1_000.0, 0.5, 48_000, 0.1)
        for (i in 1 until samples.size step 2) samples[i] = 0f

        EqProcessor(2).process(design, samples)

        for (i in 1 until samples.size step 2) assertEquals(0f, samples[i])
    }

    @Test
    fun samplesPushedPastFullScaleAreCounted() {
        val design = EqDesign.forPreset(preset(6.0), 48_000)
        val samples = floatArrayOf(0.9f, -0.9f, 0.1f, 0.4f)
        assertEquals(2, EqProcessor(2).process(design, samples))
    }

    @Test
    fun aBandDraggedToZeroLeavesTheOthersMemoryWhereItBelongs() {
        // The phone's own: the 100 Hz slider dragged to 0 dB drops its filter, and the 1 kHz band
        // carries on as if nothing happened to it. The reference runs the two filters apart: the
        // 100 Hz one over the first half, then the 1 kHz one, never interrupted, over what it
        // heard (the first half through 100 Hz, then the second half as it is).
        val rate = 48_000
        val low = EqBand.peak(100.0, 3.0, 1.41)
        val high = EqBand.peak(1_000.0, 6.0, 1.41)
        val before = EqDesign.forPreset(preset(0.0, low, high), rate)
        val dropped = EqDesign.forPreset(preset(0.0, low.copy(gainDb = 0.0), high), rate)
        assertEquals(1, dropped.filterCount)

        val signal = noise(rate, seed = 12)
        val half = signal.size / 2
        val heard = signal.copyOf()
        EqProcessor(2).apply {
            process(before, heard, 0, half)
            process(dropped, heard, half, heard.size - half)
        }

        val reference = signal.copyOf()
        EqProcessor(2).process(EqDesign.forPreset(preset(0.0, low), rate), reference, 0, half)
        EqProcessor(2).process(EqDesign.forPreset(preset(0.0, high), rate), reference)

        for (i in half until heard.size) assertEquals(reference[i], heard[i], 1e-5f, "sample $i")
    }

    @Test
    fun aDesignForAnUnsupportedPresetIsRefused() {
        val preset = EqPreset("x", 0.0, emptyList(), listOf("Graphic EQ"), EqPresetFormat.Peace)
        assertFailsWith<IllegalArgumentException> { EqDesign.forPreset(preset, 44_100) }
    }

    @Test
    fun theDesignsResponseAddsUpItsBandsAndThePreamp() {
        val design = EqDesign.forPreset(preset(-5.0, EqBand.peak(100.0, 4.0, 1.41), EqBand.peak(5_000.0, 2.0, 1.41)), 48_000)
        assertEquals(-5.0 + 4, design.gainDbAt(100.0), 0.05)
        assertEquals(-5.0 + 2, design.gainDbAt(5_000.0), 0.05)
    }

    // ---------- Peace presets ----------

    @Test
    fun theUsersPresetsReadWhole() {
        for ((name, preamp, movedSliders) in listOf(
            Triple("IER-M9 ChatGPT", -5.1, 11),
            Triple("HD650 Chat GPT", 0.0, 12),
            Triple("Marcus Bass Boost", -3.8, 13),
            Triple("Tin P1's", -4.0, 12),
        )) {
            val preset = PeacePresetReader.read(fixture("$name.peace"))

            assertEquals(name, preset.name)
            assertTrue(preset.isSupported, preset.unsupported.joinToString("; "))
            assertEquals(preamp, preset.preampDb, 1e-6)
            assertEquals(13, preset.bands.size)
            assertTrue(preset.bands.all { it.kind == EqFilterKind.Peak })
            assertEquals(movedSliders, preset.bands.count { it.gainDb != 0.0 })
            assertEquals(movedSliders, EqDesign.forPreset(preset, 44_100).filterCount)
        }
    }

    @Test
    fun theIerM9PresetReadsItsNumbers() {
        val preset = PeacePresetReader.read(fixture("IER-M9 ChatGPT.peace"))
        assertEquals(EqBand.peak(10.0, 2.0, 1.41), preset.bands[0])
        assertEquals(EqBand.peak(577.0, 0.0, 1.64), preset.bands[6])
        assertEquals(EqBand.peak(20_000.0, 1.5, 2.99), preset.bands[12])
    }

    @Test
    fun atALowRateTheTopBandsAreLeftOut() {
        val preset = PeacePresetReader.read(fixture("IER-M9 ChatGPT.peace"))
        val design = EqDesign.forPreset(preset, 32_000) // half is 16 kHz: the 16k and 20k bands go
        assertEquals(9, design.filterCount)
        assertEquals(2, design.skippedBands)
    }

    private val sliders = """
        [Frequencies]
        Frequency1=100
        Frequency2=1000
        Frequency3=10000
        [Qualities]
        Quality1=1.41
        Quality2=1.41
        Quality3=1.41
    """.trimIndent()

    @Test
    fun peaceDisabledSlidersAreLeftOut() {
        val preset = PeacePresetReader.parse("p", sliders + "\n[Gains]\nGain1=3\nGain2=-2\n[Disabled]\nDisabled2=1")
        assertTrue(preset.isSupported)
        assertEquals(listOf(100.0, 10_000.0), preset.bands.map { it.frequencyHz })
    }

    @Test
    fun peaceReadsACommaAsADecimalPoint() {
        val preset = PeacePresetReader.parse("p", sliders + "\n[Gains]\nGain1=1,5\n[General]\nPreAmp=-5,1")
        assertEquals(-5.1, preset.preampDb, 1e-6)
        assertEquals(1.5, preset.bands[0].gainDb, 1e-6)
    }

    @Test
    fun peaceFeaturesAudioFoolDoesntRunAreReported() {
        for ((extra, reported) in listOf(
            "[Gains]\nGain1=10\n[Filters]\nFilter1=14" to "a filter type other than peak (slider 1)",
            "[Gains2]\nGain1=3" to "gains for single speakers",
            "[General]\nPreAmp3=-2" to "a preamp for single speakers",
            "[General]\nGraphicEQ=1" to "Graphic EQ",
            "[General]\nRouting=R=1.000*L" to "channel routing",
            "[Surround]\nSurround On=1\nFront Delay=9" to "the surround effect",
            "[Crossfeed]\nOn=1" to "a section AudioFool doesn't know ([Crossfeed])",
            "[General]\nLoudness=1" to "a setting AudioFool doesn't know (Loudness)",
        )) {
            val preset = PeacePresetReader.parse("p", sliders + "\n" + extra)
            assertFalse(preset.isSupported, extra)
            assertContains(preset.unsupported, reported)
        }
    }

    @Test
    fun peaceThingsThatChangeNothingAreNotReported() {
        for (extra in listOf(
            "[Filters]\nFilter1=14", // a shelf at 0 dB changes nothing
            "[Gains2]\nGain1=0",
            "[General]\nPreAmp1=0\nGraphicEQ=0\nRouting=\nDescription=x\nConfiguration Icon=2",
            "[Surround]\nSurround On=0",
            "[Speakers]\nSpeakerId0=0\n[Sliders]\nSlider1-0=bass\n[Configuration]\nHotKey=\n[Frequencies1]\nFrequency1=10\n[Qualities1]\nQuality1=1",
        )) {
            val preset = PeacePresetReader.parse("p", sliders + "\n" + extra)
            assertTrue(preset.isSupported, extra + ": " + preset.unsupported.joinToString("; "))
        }
    }

    // ---------- Equalizer APO / AutoEq text ----------

    @Test
    fun anAutoEqFileReadsWhole() {
        val preset = EqualizerApoTextReader.parse(
            "Some IEM",
            """
            # AutoEq
            Preamp: -6.2 dB
            Filter 1: ON LSC Fc 105 Hz Gain 2.4 dB Q 0.70
            Filter 2: ON PK Fc 2000 Hz Gain -3.1 dB Q 1.41
            Filter 3: OFF PK Fc 3000 Hz Gain 5.0 dB Q 1.00
            Filter 4: ON HSC Fc 10000 Hz Gain -1,5 dB Q 0.70
            """.trimIndent(),
        )

        assertTrue(preset.isSupported, preset.unsupported.joinToString("; "))
        assertEquals(-6.2, preset.preampDb, 1e-6)
        assertEquals(
            listOf(
                EqBand(EqFilterKind.LowShelf, 105.0, 2.4, 0.7),
                EqBand.peak(2_000.0, -3.1, 1.41),
                EqBand(EqFilterKind.HighShelf, 10_000.0, -1.5, 0.7),
            ),
            preset.bands,
        )
    }

    @Test
    fun equalizerApoDefaultsAndVariantsAreFollowed() {
        val preset = EqualizerApoTextReader.parse(
            "x",
            """
            Preamp: -3 dB
            Preamp: -1.5 dB
            Channel: all
            Filter: ON LSC Fc 100 Hz Gain 6 dB
            Filter: ON LS 12dB Fc 100 Hz Gain 6 dB
            Filter: ON HS Fc 8000 Hz Gain 3 dB Q 0.7
            Filter: ON PK Fc 1.000 Hz Gain 2 dB BW Oct 1
            Filter: ON PEQ Fc 500 Hz Gain 1 dB Q 2
            Filter: ON None
            """.trimIndent(),
        )

        assertTrue(preset.isSupported, preset.unsupported.joinToString("; "))
        assertEquals(-4.5, preset.preampDb, 1e-6)
        assertEquals(
            listOf(
                EqBand(EqFilterKind.LowShelf, 100.0, 6.0, 0.9, EqWidth.Slope),
                EqBand(EqFilterKind.LowShelf, 100.0, 6.0, 1.0, EqWidth.Slope, cornerFrequency = true),
                EqBand(EqFilterKind.HighShelf, 8_000.0, 3.0, 0.7, EqWidth.Q, cornerFrequency = true),
                EqBand(EqFilterKind.Peak, 1_000.0, 2.0, 1.0, EqWidth.Bandwidth),
                EqBand.peak(500.0, 1.0, 2.0),
            ),
            preset.bands,
        )
    }

    @Test
    fun equalizerApoCommandsAudioFoolDoesntRunAreReported() {
        for ((line, reported) in listOf(
            "Filter: ON LP Fc 100 Hz" to "LP filters",
            "Filter: ON PK Fc 100 Hz Gain 3 dB" to "a peak filter with no Q (Filter: ON PK Fc 100 Hz Gain 3 dB)",
            "GraphicEQ: 20 0; 20000 3" to "GraphicEQ: lines",
            "Channel: L" to "Channel: lines",
            "Include: other.txt" to "Include: lines",
            "Device: Speakers" to "Device: lines",
        )) {
            val preset = EqualizerApoTextReader.parse("x", "Preamp: -3 dB\n$line")
            assertFalse(preset.isSupported, line)
            assertContains(preset.unsupported, reported)
        }
    }

    // ---------- an edit ----------

    @Test
    fun twoReadsOfOneFileAreTheSamePreset() {
        val file = fixture("IER-M9 ChatGPT.peace")
        val first = PeacePresetReader.read(file)
        val second = PeacePresetReader.read(file)
        assertTrue(first.sameAs(second))
    }

    @Test
    fun anEditIsToldFromThePresetAsItWas() {
        val text = fixture("IER-M9 ChatGPT.peace").readText()
        val before = PeacePresetReader.parse("IER-M9 ChatGPT", text)

        assertFalse(before.sameAs(PeacePresetReader.parse("IER-M9 ChatGPT", text.replace("Gain10=2", "Gain10=3"))))
        assertFalse(before.sameAs(PeacePresetReader.parse("IER-M9 ChatGPT", text.replace("PreAmp=-5.1", "PreAmp=-6"))))
        assertFalse(before.sameAs(PeacePresetReader.parse("Tin P1's", text)))
        assertFalse(before.sameAs(null))
        assertTrue(before.sameAs(PeacePresetReader.parse("ier-m9 chatgpt", text)))
        assertNotEquals(before, PeacePresetReader.parse("ier-m9 chatgpt", text)) // equals keeps the name's case
    }

    // ---------- where presets come from ----------

    @Test
    fun theLibraryReadsBothKindsFromItsFolderAndNothingElse() {
        val root = Files.createTempDirectory("audiofool-eq-").toFile()
        try {
            fixture("Tin P1's.peace").copyTo(File(root, "Tin P1's.peace"))
            fixture("HD650 Chat GPT.peace").copyTo(File(root, "HD650 Chat GPT.peace"))
            File(root, "AutoEq IEM.txt").writeText("Preamp: -2 dB\nFilter 1: ON PK Fc 100 Hz Gain 2 dB Q 1")
            File(root, "notes.md").writeText("not a preset")
            File(root, "sub").mkdir()

            val presets = EqPresetLibrary.load(root)

            assertEquals(listOf("AutoEq IEM", "HD650 Chat GPT", "Tin P1's"), presets.map { it.name })
            assertEquals(listOf(EqPresetFormat.EqualizerApo, EqPresetFormat.Peace, EqPresetFormat.Peace), presets.map { it.format })
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun aMissingFolderGivesNoPresets() {
        assertTrue(EqPresetLibrary.load(File(System.getProperty("java.io.tmpdir"), "audiofool-no-such-folder-" + System.nanoTime())).isEmpty())
        assertTrue(EqPresetLibrary.load(null).isEmpty())
    }
}

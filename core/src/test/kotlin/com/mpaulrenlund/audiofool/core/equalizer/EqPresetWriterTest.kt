package com.mpaulrenlund.audiofool.core.equalizer

import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.fixture
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Writing presets back out, and their names (the phone's own). */
class EqPresetWriterTest {
    private val users = listOf("HD650 Chat GPT", "IER-M9 ChatGPT", "Marcus Bass Boost", "Tin P1's")

    @Test
    fun theUsersPresetsComeBackFromPeacesFormatExactly() {
        for (name in users) {
            val read = PeacePresetReader.read(fixture("$name.peace"))
            val text = EqPresetWriter.write(read)
            val again = PeacePresetReader.parse(name, text)

            assertEquals("peace", EqPresetWriter.extensionFor(read))
            assertTrue(again.isSupported, again.unsupported.joinToString("; "))
            assertTrue(read.sameAs(again), name)
        }
    }

    @Test
    fun aPeaceFileIsLaidOutAsPeaceLaysOutItsOwn() {
        val text = EqPresetWriter.peace(PeacePresetReader.read(fixture("IER-M9 ChatGPT.peace")))
        val lines = text.split("\r\n")

        assertEquals("[Frequencies]", lines[0])
        assertEquals("Frequency1=10", lines[1])
        assertTrue("Gain1=2" in lines)
        assertFalse(lines.any { it.startsWith("Gain7=") }) // 0 dB sliders left out, as Peace does
        assertTrue("[Qualities8]" in lines)
        assertTrue("PreAmp=-5.1" in lines)
        assertTrue("Description=13 sliders equalizer using peak filters" in lines)
        assertTrue("SpeakerName8=Right side" in lines)
    }

    @Test
    fun anAutoEqPresetComesBackFromEqualizerAposTextExactly() {
        val read = EqualizerApoTextReader.parse(
            "x",
            """
            Preamp: -4.5 dB
            Filter: ON LSC Fc 100 Hz Gain 6 dB
            Filter: ON LS 12dB Fc 100 Hz Gain 6 dB
            Filter: ON HS Fc 8000 Hz Gain 3 dB Q 0.7
            Filter: ON PK Fc 1000 Hz Gain 2 dB BW Oct 1
            Filter: ON PK Fc 500 Hz Gain 1.25 dB Q 2
            """.trimIndent(),
        )
        assertTrue(read.isSupported)
        assertEquals("txt", EqPresetWriter.extensionFor(read))

        val again = EqualizerApoTextReader.parse("x", EqPresetWriter.write(read))

        assertTrue(again.isSupported, again.unsupported.joinToString("; "))
        assertEquals(read.preampDb, again.preampDb)
        assertEquals(read.bands, again.bands)
    }

    @Test
    fun anEditedPresetKeepsItsNumbers() {
        val read = PeacePresetReader.read(fixture("Tin P1's.peace"))
        val edited = read.copy(
            preampDb = -7.25,
            bands = read.bands.mapIndexed { i, b -> if (i == 2) b.copy(frequencyHz = 45.5, gainDb = -0.1, width = 0.707) else b },
        )
        val again = PeacePresetReader.parse(edited.name, EqPresetWriter.write(edited))
        assertTrue(edited.sameAs(again))
    }

    @Test
    fun numbersAreWrittenAsPeaceWritesThem() {
        assertEquals("8.2", EqPresetWriter.number(8.2))
        assertEquals("-6.1", EqPresetWriter.number(-6.1))
        assertEquals("20000", EqPresetWriter.number(20000.0))
        assertEquals("0", EqPresetWriter.number(-0.0))
        assertEquals("1.41", EqPresetWriter.number(1.41))
    }

    @Test
    fun aNameMustCopyOntoThePcAsItIs() {
        val taken = listOf("Marcus Bass Boost", "Flat")
        assertNull(EqPresetNames.problemWith("IEM night", taken))
        assertEquals("Type a name.", EqPresetNames.problemWith("  ", taken))
        assertEquals("A name can't hold / \\ : * ? \" < > |.", EqPresetNames.problemWith("Bass/Treble", taken))
        assertEquals("A name can't start or end with a dot.", EqPresetNames.problemWith("bass.", taken))
        assertEquals("There's already a preset called Marcus Bass Boost.", EqPresetNames.problemWith("marcus bass boost", taken))
        // Renaming a preset to its own name in another case is fine.
        assertNull(EqPresetNames.problemWith("FLAT", taken, renaming = "Flat"))
        assertEquals("That name is too long.", EqPresetNames.problemWith("x".repeat(61), taken))
    }

    @Test
    fun aNewNameGetsTheFirstFreeNumber() {
        assertEquals("Flat", EqPresetNames.unique("Flat", listOf("Marcus Bass Boost")))
        assertEquals("Flat 2", EqPresetNames.unique("Flat", listOf("flat")))
        assertEquals("Flat 3", EqPresetNames.unique("Flat", listOf("Flat", "Flat 2")))
    }
}

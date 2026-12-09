package com.mpaulrenlund.audiofool.core.equalizer

import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.fixture
import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.preset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The EQ graph: the curve, the dots, the scale and the labels. Ported from the desktop's EqGraphTests.cs (session 80). */
class EqGraphTest {
    @Test
    fun theAxisRunsFrom10HzTo20kHzOnALogScale() {
        assertEquals(0.0, EqGraph.position(10.0), 1e-9)
        assertEquals(1.0, EqGraph.position(20000.0), 1e-9)
        // Each octave takes the same room.
        assertEquals(EqGraph.position(200.0) - EqGraph.position(100.0), EqGraph.position(4000.0) - EqGraph.position(2000.0), 1e-9)
        assertEquals(1000.0, EqGraph.frequencyAt(EqGraph.position(1000.0)), 1e-6)
    }

    @Test
    fun theCurveLeavesThePreampOut() {
        val withPreamp = EqGraph.forPreset(preset(-9.8, EqBand.peak(1000.0, 3.0, 1.41)))
        val without = EqGraph.forPreset(preset(0.0, EqBand.peak(1000.0, 3.0, 1.41)))

        without.curve.zip(withPreamp.curve).forEach { (a, b) -> assertEquals(a.db, b.db, 1e-9) }
        assertEquals("Preamp −9.8 dB", withPreamp.preamp)
        assertEquals("Preamp 0 dB", without.preamp)
    }

    @Test
    fun aDotSitsOnTheCurveAtItsBandAndReadsTheBandsGainAlone() {
        val graph = EqGraph.forPreset(preset(0.0, EqBand.peak(1000.0, 4.0, 1.41)))

        val dot = graph.dots.single()
        assertEquals(EqGraph.position(1000.0), dot.x, 1e-9)
        assertEquals(4.0, dot.db, 0.005) // a peak's gain at its own frequency
        assertTrue(graph.curve.all { it.db in -0.01..4.01 })
        assertEquals(0.0, graph.curve[0].db, 0.05) // far from the band, about nothing
    }

    @Test
    fun theCurveSpansTheWholeAxis() {
        val graph = EqGraph.forPreset(preset(0.0, EqBand.peak(1000.0, 4.0, 1.41)))

        assertEquals(EqGraph.CURVE_POINTS, graph.curve.size)
        assertEquals(0.0, graph.curve.first().x)
        assertEquals(1.0, graph.curve.last().x)
    }

    @Test
    fun theScaleGrowsIn6DbSteps() {
        for ((peak, range) in listOf(0.0 to 6.0, 3.1 to 6.0, 6.0 to 6.0, 6.2 to 12.0, -13.0 to 18.0)) {
            assertEquals(range, EqGraph.rangeFor(peak), "$peak")
        }
    }

    @Test
    fun theScaleFitsACutAsWellAsABoost() {
        val graph = EqGraph.forPreset(preset(0.0, EqBand.peak(100.0, -8.0, 1.0)))

        assertEquals(12.0, graph.rangeDb)
        assertEquals("+12", graph.topLabel)
        assertEquals("−12", graph.bottomLabel)
    }

    @Test
    fun frequenciesAreLabelledAsPeacesSliders() {
        for ((hz, label) in listOf(10.0 to "10", 577.0 to "577", 1000.0 to "1k", 2500.0 to "2.5k", 16000.0 to "16k", 105.5 to "105.5")) {
            assertEquals(label, EqGraph.formatFrequency(hz))
        }
    }

    @Test
    fun gainsGetOneDecimalAndATrueMinus() {
        for ((db, signed, text) in listOf(
            Triple(3.11, true, "+3.1"),
            Triple(-1.56, true, "−1.6"),
            Triple(0.0, true, "0"),
            Triple(0.04, true, "0"),
            Triple(-0.04, true, "0"),
            Triple(3.0, true, "+3.0"),
            Triple(-9.8, false, "−9.8"),
            Triple(2.5, false, "2.5"),
        )) {
            assertEquals(text, EqGraph.formatDb(db, signed), "$db")
        }
    }

    @Test
    fun bandsAreListedLowestFirstWhateverTheFilesOrder() {
        val graph = EqGraph.forPreset(preset(0.0, EqBand.peak(4000.0, 1.0, 1.0), EqBand.peak(100.0, 2.0, 1.0)))

        assertEquals(listOf("100", "4k"), graph.bands.map { it.frequency })
        assertEquals(listOf("+2.0", "+1.0"), graph.bands.map { it.gain })
        assertTrue(graph.dots[0].x < graph.dots[1].x)
    }

    @Test
    fun aShelfPlaysIntoTheCurve() {
        val graph = EqGraph.forPreset(preset(0.0, EqBand(EqFilterKind.LowShelf, 105.0, 6.0, 0.7)))

        assertEquals(6.0, graph.curve.first().db, 0.05) // the whole low end lifted
        assertEquals(0.0, graph.curve.last().db, 0.05)
    }

    @Test
    fun theUsersIerM9PresetDrawsAsPeaceListsIt() {
        val graph = EqGraph.forPreset(PeacePresetReader.read(fixture("IER-M9 ChatGPT.peace")))

        assertEquals("IER-M9 ChatGPT", graph.name)
        assertEquals(13, graph.bands.size)
        assertEquals(13, graph.dots.size)
        assertEquals(listOf("10", "21", "42", "83", "166", "333", "577", "1k", "2k", "4k", "8k", "16k", "20k"), graph.bands.map { it.frequency })
        // Neighbouring boosts add up: the curve rises above any one band's gain.
        assertTrue(graph.curve.maxOf { it.db } > graph.bands.maxOf { it.gainDb })
        assertTrue(graph.rangeDb in 6.0..12.0)
        assertTrue(graph.automationText.startsWith("Equalizer IER-M9 ChatGPT, Preamp "))
        assertTrue(graph.automationText.contains(", 1000 Hz ")) // whole hertz, not the label's "1k"
        assertFalse(graph.automationText.contains("k Hz"))
    }
}

package com.mpaulrenlund.audiofool.core.equalizer

import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.fixture
import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.preset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotSame
import kotlin.test.assertTrue

/** The Equalizer screen's edits (the phone's own). */
class EqEditTest {
    private val bass = PeacePresetReader.read(fixture("Marcus Bass Boost.peace"))

    @Test
    fun flatIsPeacesThirteenSlidersAndChangesNothing() {
        val flat = EqEdit.flat()
        assertEquals(13, flat.bands.size)
        assertEquals(EqEdit.PEACE_FREQUENCIES, flat.bands.map { it.frequencyHz })
        assertTrue(flat.isFlat)
        assertTrue(EqDesign.forPreset(flat, 44_100).isIdentity)
        assertEquals(1.64, flat.bands[6].width)
    }

    @Test
    fun anEditIsANewPresetKeptToPeacesSteps() {
        val edited = EqEdit.withGain(bass, 0, 8.234)
        assertNotSame(bass, edited)
        assertEquals(8.2, edited.bands[0].gainDb)
        assertEquals(bass.bands.drop(1), edited.bands.drop(1))
        assertEquals(30.0, EqEdit.withGain(bass, 1, 99.0).bands[1].gainDb)
        assertEquals(-6.1, EqEdit.withPreamp(bass, -6.06).preampDb)
        assertEquals(45.5, EqEdit.withFrequency(bass, 2, 45.54).bands[2].frequencyHz)
        assertEquals(0.71, EqEdit.withQ(bass, 2, 0.707).bands[2].width)
        assertEquals(EqEdit.MIN_Q, EqEdit.withQ(bass, 2, 0.0).bands[2].width)
    }

    @Test
    fun flattenZeroesTheSlidersAndThePreamp() {
        val flat = EqEdit.flattened(bass)
        assertTrue(flat.isFlat)
        assertEquals(bass.bands.map { it.frequencyHz }, flat.bands.map { it.frequencyHz })
    }

    @Test
    fun preventClippingTakesTheCurvesPeakToZero() {
        // One 6 dB band: the preamp goes to -6.0, and the whole preset peaks at 0 dB.
        val one = preset(0.0, EqBand.peak(1000.0, 6.0, 1.41))
        assertEquals(-6.0, EqEdit.clipSafePreamp(one))
        assertTrue(EqEdit.mayClip(one))
        val safe = EqEdit.preventClipping(one)
        assertFalse(EqEdit.mayClip(safe))
        assertTrue(EqDesign.forPreset(safe, 48_000).gainDbAt(1000.0) <= 1e-6)

        // Neighbouring boosts add up: the user's bass boost needs more than its biggest slider.
        val needed = EqEdit.clipSafePreamp(bass)
        assertTrue(needed < -bass.bands.maxOf { it.gainDb }, "$needed")

        // Nothing boosted: no preamp needed.
        assertEquals(0.0, EqEdit.clipSafePreamp(preset(-3.0, EqBand.peak(1000.0, -4.0, 1.41))))
    }

    @Test
    fun stepsMoveByPeacesAmounts() {
        assertEquals(1059.0, EqEdit.frequencyStep(1000.0, up = true))
        assertEquals(944.0, EqEdit.frequencyStep(1000.0, up = false))
        assertEquals(44.5, EqEdit.frequencyStep(42.0, up = true))
        assertEquals(1.46, EqEdit.qStep(1.41, up = true))
        assertEquals(0.99, EqEdit.qStep(1.0, up = false))
        assertEquals(5.1, EqEdit.qStep(5.0, up = true))
        assertEquals(EqEdit.MIN_Q, EqEdit.qStep(0.1, up = false))
    }
}

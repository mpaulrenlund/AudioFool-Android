package com.mpaulrenlund.audiofool.core.equalizer

import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.fixture
import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.noise
import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.preset
import com.mpaulrenlund.audiofool.core.equalizer.EqualizerTest.Companion.sine
import kotlin.math.abs
import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The equalizer as the output thread runs it: off untouched, a change crossfaded, DoP left
 * alone. The checks the desktop's session 79 made with its headless probe, as unit tests.
 */
class EqStageTest {
    private val rate = 44_100
    private val chunk = 4096 * 2 // the decoder's chunk, stereo
    private val ier = PeacePresetReader.read(fixture("IER-M9 ChatGPT.peace"))
    private val tin = PeacePresetReader.read(fixture("Tin P1's.peace"))

    /** Runs [samples] through [stage] a decoder chunk at a time, as the output thread does. */
    private fun run(stage: EqStage, samples: FloatArray, from: Int = 0, to: Int = samples.size, suspended: Boolean = false): Int {
        var clipped = 0
        val block = FloatArray(chunk)
        var at = from
        while (at < to) {
            val n = minOf(chunk, to - at)
            System.arraycopy(samples, at, block, 0, n)
            clipped += stage.apply(block, n, suspended)
            System.arraycopy(block, 0, samples, at, n)
            at += n
        }
        return clipped
    }

    /** The largest step from one sample to the next on the left channel. */
    private fun largestStep(samples: FloatArray, from: Int, to: Int): Float {
        var step = 0f
        var i = from + 2
        while (i < to) {
            step = max(step, abs(samples[i] - samples[i - 2]))
            i += 2
        }
        return step
    }

    @Test
    fun offIsBitIdentical() {
        val stage = EqStage(rate, 2)
        val samples = noise(rate * 2, seed = 11)
        samples[5] = 1.7f
        val before = samples.copyOf()

        assertFalse(stage.isBusy)
        run(stage, samples)
        assertContentEquals(before, samples)

        // A flat preset asked for is still off.
        stage.set(EqDesign.forPreset(preset(0.0, EqBand.peak(1000.0, 0.0, 1.41)), rate))
        assertFalse(stage.isBusy)
        run(stage, samples)
        assertContentEquals(before, samples)
    }

    @Test
    fun onIsTheProcessorOfflineAfterTheFade() {
        val design = EqDesign.forPreset(ier, rate)
        val samples = noise(rate * 2, seed = 4)
        val offline = samples.copyOf()
        EqProcessor(2).process(design, offline)

        val stage = EqStage(rate, 2)
        stage.set(design)
        run(stage, samples)

        // The first 10 ms fade in from the dry sound; from there on, the same as offline.
        val fade = (rate * EqStage.FADE_SECONDS).toInt() * 2
        for (i in fade until samples.size) assertEquals(offline[i], samples[i], 1e-6f, "sample $i")
    }

    @Test
    fun turningItOffFadesBackToTheDrySoundAndThenLeavesItAlone() {
        val design = EqDesign.forPreset(ier, rate)
        val samples = noise(rate, seed = 5)
        val dry = samples.copyOf()
        val stage = EqStage(rate, 2)
        stage.set(design)
        run(stage, samples, 0, chunk * 2)

        stage.set(null)
        run(stage, samples, chunk * 2, samples.size)

        assertFalse(stage.isBusy)
        val fade = (rate * EqStage.FADE_SECONDS).toInt() * 2
        for (i in chunk * 2 + fade until samples.size) assertEquals(dry[i], samples[i], "sample $i")
    }

    @Test
    fun aChangeOfPresetDoesntClick() {
        // A 200 Hz sine; the switch lands mid-song. The step at the switch must stay within
        // what the sound makes through either preset on its own (the desktop measured ≤ 1.0×
        // unswitched). Tin P1's lifts 200 Hz more than IER-M9, so the sine is louder after it.
        val samples = sine(200.0, 0.3, rate, 1.0)
        val a = EqDesign.forPreset(ier, rate)
        val b = EqDesign.forPreset(tin, rate)

        val stage = EqStage(rate, 2)
        stage.set(a)
        run(stage, samples, 0, chunk * 3)
        stage.set(b)
        run(stage, samples, chunk * 3, samples.size)

        val around = chunk * 3
        var own = 0f
        for (design in listOf(a, b)) {
            val alone = sine(200.0, 0.3, rate, 1.0)
            val reference = EqStage(rate, 2)
            reference.set(design)
            run(reference, alone)
            own = max(own, largestStep(alone, around - 200, around + 1000))
        }
        val switched = largestStep(samples, around - 200, around + 1000)
        assertTrue(switched <= own * 1.05f, "step $switched against the song's own $own")
    }

    @Test
    fun aDraggedSliderGlides() {
        // A slider dragged: a new design every chunk, each a little more boost. Nothing jumps.
        val samples = sine(1000.0, 0.2, rate, 1.0)
        val stage = EqStage(rate, 2)
        var at = 0
        var gain = 0.5
        while (at < samples.size) {
            stage.set(EqDesign.forPreset(preset(-3.0, EqBand.peak(1000.0, gain, 1.41)), rate))
            val n = minOf(chunk, samples.size - at)
            run(stage, samples, at, at + n)
            at += n
            gain += 0.5
        }
        val own = 2 * Math.PI * 1000 / rate * 0.2 * 1.6 // the sine's own steepest step at the loudest gain reached
        assertTrue(largestStep(samples, 0, samples.size) <= own * 1.1, "no jump")
    }

    @Test
    fun aDopBlockIsNeverTouched() {
        val stage = EqStage(rate, 2)
        stage.set(EqDesign.forPreset(ier, rate))
        val samples = noise(chunk * 3, seed = 9)
        val before = samples.copyOf()

        run(stage, samples, suspended = true)

        assertContentEquals(before, samples)
        assertEquals(0, stage.apply(samples, samples.size, suspended = true))
    }

    @Test
    fun aGaplessJoinCarriesTheFiltersOver() {
        // Two songs one after the other through one stage equal one long song offline.
        val design = EqDesign.forPreset(ier, rate)
        val first = noise(rate, seed = 1)
        val second = noise(rate, seed = 2)
        val joined = first + second
        val offline = joined.copyOf()
        EqProcessor(2).process(design, offline)

        val stage = EqStage(rate, 2)
        stage.set(design)
        run(stage, first)
        run(stage, second)

        val fade = (rate * EqStage.FADE_SECONDS).toInt() * 2
        val heard = first + second
        for (i in fade until heard.size) assertEquals(offline[i], heard[i], 1e-6f, "sample $i")
    }

    @Test
    fun aResetStartsTheFiltersFromSilence() {
        val design = EqDesign.forPreset(ier, rate)
        val samples = noise(rate, seed = 3)
        val stage = EqStage(rate, 2)
        stage.set(design)
        run(stage, samples.copyOf())

        stage.resetNext()
        val after = samples.copyOf(chunk)
        stage.apply(after, chunk)

        val fresh = samples.copyOf(chunk)
        EqProcessor(2).process(design, fresh)
        assertContentEquals(fresh, after)
    }

    @Test
    fun aDesignForAnotherRateIsRefused() {
        assertFailsWith<IllegalArgumentException> { EqStage(rate, 2).set(EqDesign.forPreset(ier, 48_000)) }
    }

    @Test
    fun aNewOutputStartsWithTheEqualizerIn() {
        // A new output has no sound before it: no fade in from dry, the filters from sample one.
        val design = EqDesign.forPreset(ier, rate)
        val samples = noise(chunk, seed = 8)
        val offline = samples.copyOf()
        EqProcessor(2).process(design, offline)

        val stage = EqStage(rate, 2)
        stage.startWith(design)
        stage.apply(samples, samples.size)

        assertContentEquals(offline, samples)
    }
}

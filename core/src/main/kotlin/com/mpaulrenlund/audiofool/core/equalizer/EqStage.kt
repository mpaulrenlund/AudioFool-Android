package com.mpaulrenlund.audiofool.core.equalizer

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

/**
 * The equalizer as the output thread runs it, for one open output (one rate, one channel
 * count): the design asked for, the design last run, and two processors, the one in use and one
 * to crossfade into.
 *
 * - **Off means untouched**: with nothing asked for and nothing running, [apply] doesn't touch
 *   a sample, so Bit-Perfect stays bit-perfect.
 * - **A change crossfades** (on, off, another preset, a slider moved): over [FADE_SECONDS] from
 *   the old output to the new, a raised cosine, as the volume glides; the new filters carry on
 *   from the old ones' memory, band by band. So a change never clicks.
 * - **DoP is never touched**: a block that is DoP ([apply]'s `suspended`) passes as it is, and
 *   the filters forget what they heard.
 * - **After a flush** (a seek, a skip, a cut), [resetNext]: what comes next doesn't follow on
 *   from what the filters last heard.
 *
 * Ported from the desktop's `OutputChain.ApplyEqualizer`, `Crossfade` and `Run` (session 79),
 * on float arrays in place of the mixer's buffer.
 */
class EqStage(val sampleRate: Int, val channels: Int) {
    @Volatile private var asked: EqDesign? = null
    @Volatile private var resetPending = false

    // The output thread's own.
    private var applied: EqDesign? = null
    private var active = EqProcessor(channels)
    private var spare = EqProcessor(channels)
    private val fadeFrames = max(1, (sampleRate * FADE_SECONDS).toInt())
    private val old = FloatArray(fadeFrames * channels)

    init {
        require(sampleRate > 0 && channels > 0)
    }

    /** The equalizer asked for, or null. */
    val equalizer: EqDesign? get() = asked

    /**
     * The equalizer to run from the next block on, worked out for [sampleRate]; null (or a
     * design that changes nothing) for none. Any thread.
     */
    fun set(design: EqDesign?) {
        require(design == null || design.sampleRate == sampleRate) { "An equalizer for ${design?.sampleRate} Hz on a $sampleRate Hz output." }
        asked = if (design != null && !design.isIdentity) design else null
    }

    /**
     * For a newly opened output, before its first block: [design] runs from the very first
     * sample, with no fade in from the dry sound (there is no sound before it to fade from).
     * The output thread only.
     */
    fun startWith(design: EqDesign?) {
        set(design)
        applied = asked
        active.reset()
        spare.reset()
    }

    /** The output was flushed: the next block starts the filters from silence. Any thread. */
    fun resetNext() {
        resetPending = true
    }

    /** True when [apply] would touch the samples: an equalizer asked for, or one still to fade out. */
    val isBusy: Boolean get() = asked != null || applied != null

    /**
     * Runs the equalizer over [count] samples of [samples] (whole frames), in place, and returns
     * how many came out past full scale. [suspended]: the block is DoP, left as it is.
     */
    fun apply(samples: FloatArray, count: Int, suspended: Boolean = false): Int {
        if (resetPending) {
            resetPending = false
            active.reset()
            spare.reset()
        }

        if (suspended) {
            if (applied != null) {
                active.reset()
                applied = null
            }
            return 0
        }

        val target = asked
        if (target == null && applied == null) return 0

        if (target === applied) return active.process(target, samples, 0, count)

        val clipped = crossfade(samples, count, applied, target)
        val swap = active
        active = spare
        spare = swap
        applied = target
        return clipped
    }

    /**
     * The first [fadeFrames] of the block from [from]'s output to [to]'s (null being the
     * samples as they are), then the rest through [to] alone, on the spare processor.
     */
    private fun crossfade(samples: FloatArray, count: Int, from: EqDesign?, to: EqDesign?): Int {
        val frames = count / channels
        val fade = min(fadeFrames, frames)
        val n = fade * channels
        System.arraycopy(samples, 0, old, 0, n)

        // The new filters carry on from the old ones' memory (the phone's own: the desktop's start
        // from silence): a slider dragged a step changes the sound by that step and no more,
        // where a 10 Hz band starting from silence takes far longer than the fade to settle.
        if (from != null) spare.copyFrom(active) else spare.reset()
        if (from != null) active.process(from, old, 0, n)
        var clipped = if (to != null) spare.process(to, samples, 0, n) else 0

        for (f in 0 until fade) {
            val t = (f + 1.0) / fade
            val g = 0.5 - 0.5 * cos(PI * t)
            for (c in 0 until channels) {
                val i = f * channels + c
                samples[i] = (old[i] * (1 - g) + samples[i] * g).toFloat()
            }
        }

        if (to != null && frames > fade) clipped += spare.process(to, samples, n, (frames - fade) * channels)
        return clipped
    }

    companion object {
        /** How long a change fades over: the desktop's 10 ms. */
        const val FADE_SECONDS = 0.01
    }
}

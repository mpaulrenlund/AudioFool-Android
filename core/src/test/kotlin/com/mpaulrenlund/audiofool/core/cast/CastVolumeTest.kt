package com.mpaulrenlund.audiofool.core.cast

import kotlin.test.Test
import kotlin.test.assertEquals

class CastVolumeTest {
    @Test
    fun theEndsAreSilentAndFull() {
        assertEquals(0, CastVolume.stepOf(0.0))
        assertEquals(CastVolume.STEPS, CastVolume.stepOf(1.0))
        assertEquals(0.0, CastVolume.levelOf(0))
        assertEquals(1.0, CastVolume.levelOf(CastVolume.STEPS))
    }

    @Test
    fun eachStepIsFivePercent() {
        assertEquals(0.05, CastVolume.levelOf(1), 1e-9)
        assertEquals(0.5, CastVolume.levelOf(10), 1e-9)
        for (step in 0..CastVolume.STEPS) assertEquals(step, CastVolume.stepOf(CastVolume.levelOf(step)))
    }

    @Test
    fun aLevelBetweenStepsShowsAsTheNearest() {
        // Set on the soundbar's own remote or in Google Home.
        assertEquals(7, CastVolume.stepOf(0.34))
        assertEquals(6, CastVolume.stepOf(0.31))
    }

    @Test
    fun keysPastEitherEndStayAtTheEnd() {
        assertEquals(0.0, CastVolume.levelOf(-1))
        assertEquals(0.0, CastVolume.levelOf(-100))
        assertEquals(1.0, CastVolume.levelOf(CastVolume.STEPS + 1))
        assertEquals(0, CastVolume.stepOf(-0.2))
        assertEquals(CastVolume.STEPS, CastVolume.stepOf(1.3))
    }
}

package com.mpaulrenlund.audiofool.core.cast

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CastRecoveryTest {
    // ---- a dropped connection (the user's report on 0.26.0: a pause after a few minutes) ----

    @Test
    fun aShortDropIsRiddenOut() {
        val link = CastLink(graceMs = 60_000)
        link.lost(nowMs = 1_000)
        assertTrue(link.out)
        assertFalse(link.givenUp(nowMs = 5_000))
        link.back()
        assertFalse(link.out)
        assertFalse(link.givenUp(nowMs = 120_000))
    }

    @Test
    fun aDeviceThatStaysAwayIsLetGoOfAfterTheGrace() {
        val link = CastLink(graceMs = 60_000)
        link.lost(nowMs = 1_000)
        assertFalse(link.givenUp(nowMs = 60_999))
        assertTrue(link.givenUp(nowMs = 61_000))
    }

    @Test
    fun aSecondDropWhileOutDoesNotRestartTheWait() {
        val link = CastLink(graceMs = 60_000)
        link.lost(nowMs = 0)
        link.lost(nowMs = 50_000)
        assertTrue(link.givenUp(nowMs = 60_000))
    }

    @Test
    fun eachDropGetsItsOwnGraceOnceBack() {
        val link = CastLink(graceMs = 60_000)
        link.lost(nowMs = 0)
        link.back()
        link.lost(nowMs = 100_000)
        assertFalse(link.givenUp(nowMs = 150_000))
        assertTrue(link.givenUp(nowMs = 160_000))
    }

    @Test
    fun nothingIsGivenUpWhileConnected() {
        assertFalse(CastLink().givenUp(nowMs = Long.MAX_VALUE))
    }

    // ---- an error partway (the user's report on 0.26.0: a skip after a few minutes) ----

    @Test
    fun anErrorPartwayGoesAgainOnce() {
        assertTrue(CastRetry.afterError(heardMs = 180_000, alreadyRetried = false))
        assertFalse(CastRetry.afterError(heardMs = 180_000, alreadyRetried = true))
    }

    @Test
    fun anErrorAtTheStartIsASongTheDeviceCantPlay() {
        assertFalse(CastRetry.afterError(heardMs = 0, alreadyRetried = false))
        assertFalse(CastRetry.afterError(heardMs = CastRetry.MIN_HEARD_MS - 1, alreadyRetried = false))
        assertTrue(CastRetry.afterError(heardMs = CastRetry.MIN_HEARD_MS, alreadyRetried = false))
    }
}

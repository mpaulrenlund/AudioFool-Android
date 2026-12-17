package com.mpaulrenlund.audiofool.core.playback

import org.junit.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// Whether the music carries on after another app's sound (0.33.3). New: the desktop has no audio focus.

class InterruptionsTest {
    @Test fun playing_music_carries_on_after_an_interruption() {
        val i = Interruptions()
        i.began(playing = true)
        assertTrue(i.waiting)
        assertTrue(i.over())
        assertFalse(i.waiting)
        assertFalse(i.over(), "once only")
    }

    @Test fun paused_music_stays_paused() {
        val i = Interruptions()
        i.began(playing = false)
        assertFalse(i.over())
    }

    @Test fun a_second_interruption_during_the_first_still_carries_on() {
        // A notification paused it (Bit-Perfect on), then a call came: the second sees it paused.
        val i = Interruptions()
        i.began(playing = true)
        i.began(playing = false)
        assertTrue(i.over())
    }

    @Test fun a_pause_by_the_user_meanwhile_is_kept() {
        val i = Interruptions()
        i.began(playing = true)
        assertTrue(i.settled(), "it was waiting to carry on")
        assertFalse(i.settled())
        assertFalse(i.over())
    }

    @Test fun an_old_interruption_never_starts_music_the_user_paused() {
        // Interrupted, played again by the user during it, paused by the user; then another one comes and goes.
        val i = Interruptions()
        i.began(playing = true)
        i.settled()
        i.settled()
        i.began(playing = false)
        assertFalse(i.over())
    }
}

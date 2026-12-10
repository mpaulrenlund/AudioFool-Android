package com.mpaulrenlund.audiofool.youtube

import android.os.Looper
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mpaulrenlund.audiofool.core.net.HttpAnswer
import com.mpaulrenlund.audiofool.core.youtube.YouTubeClient
import com.mpaulrenlund.audiofool.core.youtube.YouTubeTransport
import kotlinx.coroutines.MainScope
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.net.UnknownHostException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Settings' YouTube key (spec 4.5, 2026-12-09): checked by its shape, then with YouTube, and kept only once it works. */
@RunWith(AndroidJUnit4::class)
class YouTubeSetupTest {
    private class MemoryStore(var key: String? = null) : YouTubeKeyStore {
        override fun read() = key
        override fun save(key: String) {
            this.key = key
        }
        override fun forget() {
            key = null
        }
    }

    private class FakeYouTube(var answer: () -> HttpAnswer) : YouTubeTransport {
        var asked = 0
        override fun get(url: String, key: String): HttpAnswer {
            asked++
            return answer()
        }
    }

    private val good = "AIza" + "A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6-_q"

    private fun setup(store: MemoryStore = MemoryStore(), answer: () -> HttpAnswer = { HttpAnswer(200, """{"items":[]}""") }): Triple<YouTubeSetup, MemoryStore, FakeYouTube> {
        val fake = FakeYouTube(answer)
        return Triple(YouTubeSetup(store, YouTubeClient(fake), MainScope()), store, fake)
    }

    private fun waitFor(done: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 10_000
        while (!done()) {
            check(System.currentTimeMillis() < deadline) { "timed out" }
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(5)
        }
    }

    @Test
    fun `a saved key is read at start`() {
        val (y, _, _) = setup(MemoryStore(good))
        assertTrue(y.status.setUp)
        assertEquals(good, y.key)
    }

    @Test
    fun `a key that works is kept and the form closes`() {
        val (y, store, fake) = setup()
        y.startSettingUp()
        y.save(" $good ")
        assertTrue(y.status.checking)

        waitFor { !y.status.checking }
        assertTrue(y.status.setUp)
        assertFalse(y.status.settingUp)
        assertEquals(good, store.key)
        assertEquals(good, y.key)
        assertEquals(1, fake.asked)
    }

    @Test
    fun `a key of the wrong shape is never sent`() {
        val (y, store, fake) = setup()
        y.startSettingUp()
        y.save("<your key>")
        assertEquals(YouTubeSetup.NOT_A_KEY, y.status.formError)
        y.save("  ")
        assertEquals(YouTubeSetup.PASTE_KEY, y.status.formError)
        assertTrue(y.status.settingUp)
        assertNull(store.key)
        assertEquals(0, fake.asked)
    }

    @Test
    fun `a key YouTube turns down stays out, the reason over the field`() {
        val (y, store, _) = setup { HttpAnswer(400, """{"error":{"code":400,"details":[{"reason":"API_KEY_INVALID"}]}}""") }
        y.startSettingUp()
        y.save(good)

        waitFor { !y.status.checking }
        assertEquals("YouTube didn't accept the key.", y.status.formError)
        assertTrue(y.status.settingUp)
        assertFalse(y.status.setUp)
        assertNull(store.key)
    }

    @Test
    fun `a key whose day is used up still works, so it is kept`() {
        val (y, store, _) = setup { HttpAnswer(403, """{"error":{"code":403,"errors":[{"reason":"quotaExceeded"}]}}""") }
        y.startSettingUp()
        y.save(good)

        waitFor { !y.status.checking }
        assertTrue(y.status.setUp)
        assertEquals(good, store.key)
    }

    @Test
    fun `no network keeps the form, saying it couldn't check`() {
        val (y, store, _) = setup { throw UnknownHostException("www.googleapis.com") }
        y.startSettingUp()
        y.save(good)

        waitFor { !y.status.checking }
        assertEquals("Couldn't check the key. No internet connection.", y.status.formError)
        assertNull(store.key)
    }

    @Test
    fun `remove forgets the key`() {
        val (y, store, _) = setup(MemoryStore(good))
        y.remove()
        assertFalse(y.status.setUp)
        assertNull(y.key)
        assertNull(store.key)
    }
}

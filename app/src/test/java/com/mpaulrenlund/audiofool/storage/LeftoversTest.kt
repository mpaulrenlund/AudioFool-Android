package com.mpaulrenlund.audiofool.storage

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** What older builds left (2026-12-10): Last.fm's settings and queue, and 0.2.4's waveforms, go; the rest stays. */
@RunWith(AndroidJUnit4::class)
class LeftoversTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()

    @Test
    fun lastFmsFilesAndTheOldWaveformsGoAndNothingElse() {
        val noBackup = app.noBackupFilesDir
        app.getSharedPreferences(Leftovers.LASTFM_PREFS, Context.MODE_PRIVATE).edit().putString("session", "sealed").commit()
        app.getSharedPreferences("history", Context.MODE_PRIVATE).edit().putString("repo", "kept").commit()
        File(noBackup, Leftovers.SCROBBLES).writeText("[]")
        File(noBackup, "${Leftovers.SCROBBLES}.bak").writeText("[]")
        File(noBackup, "${Leftovers.OLD_WAVEFORMS}/a.wave").apply { parentFile!!.mkdirs() }.writeText("x")
        File(noBackup, "waveforms-600/b.wave").apply { parentFile!!.mkdirs() }.writeText("x")
        File(noBackup, "resume.json").writeText("{}")

        Leftovers.clear(app)

        assertFalse(File(app.dataDir, "shared_prefs/${Leftovers.LASTFM_PREFS}.xml").exists())
        assertFalse(File(noBackup, Leftovers.SCROBBLES).exists())
        assertFalse(File(noBackup, "${Leftovers.SCROBBLES}.bak").exists())
        assertFalse(File(noBackup, Leftovers.OLD_WAVEFORMS).exists())
        assertTrue(File(noBackup, "waveforms-600/b.wave").exists())
        assertTrue(File(noBackup, "resume.json").exists())
        assertEquals("kept", app.getSharedPreferences("history", Context.MODE_PRIVATE).getString("repo", null))

        Leftovers.clear(app) // again, with nothing left to find
    }
}

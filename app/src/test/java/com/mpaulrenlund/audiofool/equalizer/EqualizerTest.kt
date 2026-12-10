package com.mpaulrenlund.audiofool.equalizer

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mpaulrenlund.audiofool.core.equalizer.EqEdit
import com.mpaulrenlund.audiofool.core.equalizer.EqPreset
import com.mpaulrenlund.audiofool.core.equalizer.PeacePresetReader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The built-in equalizer's model on the phone (2026-12-08): the user's presets copied in once,
 * the preset in use kept across a restart, and Save, Save As, Rename, Delete and Import keeping
 * the files and the list in step. Files and state run at once here ([Dispatchers.Unconfined]).
 */
@RunWith(AndroidJUnit4::class)
class EqualizerTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private lateinit var folder: File
    private val heard = ArrayList<EqPreset?>()

    @Before
    fun clean() {
        folder = File(Files.createTempDirectory("AudioFoolEq").toFile(), "eq")
        app.getSharedPreferences(Equalizer.PREFS, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun equalizer() = Equalizer(
        folder, app.getSharedPreferences(Equalizer.PREFS, Context.MODE_PRIVATE), app.assets, scope,
        main = Dispatchers.Unconfined, serial = Dispatchers.Unconfined, keepAfterMs = 0,
    ).also { it.onChange = { p -> heard.add(p) } }

    private fun files() = folder.list()!!.filterNot { it.startsWith(".") }.sorted()

    @Test
    fun theUsersFourPresetsAreCopiedInTheFirstTimeAndTheEqStartsOff() {
        val eq = equalizer()
        assertEquals(listOf("HD650 Chat GPT.peace", "IER-M9 ChatGPT.peace", "Marcus Bass Boost.peace", "Tin P1's.peace"), files())
        assertEquals(listOf("HD650 Chat GPT", "IER-M9 ChatGPT", "Marcus Bass Boost", "Tin P1's"), eq.presets.map { it.name })
        assertFalse(eq.on, "the sound only changes when the user asks")
        assertNull(eq.heard)
        assertEquals("Marcus Bass Boost", eq.preset.name)
        assertEquals(-6.1, eq.preset.preampDb)
        assertEquals(8.2, eq.preset.bands[0].gainDb)
        assertFalse(eq.edited)
    }

    @Test
    fun deletedPresetsDontComeBackAtTheNextStart() {
        equalizer().apply {
            choose("Tin P1's")
            delete()
        }
        val again = equalizer()
        assertFalse(again.presets.any { it.name == "Tin P1's" })
        assertFalse(File(folder, "Tin P1's.peace").exists())
    }

    @Test
    fun turningItOnPlaysThePresetAndAnEditIsHeardAtOnce() {
        val eq = equalizer()
        eq.turn(true)
        assertEquals("Marcus Bass Boost", heard.last()?.name)

        val louder = EqEdit.withGain(eq.preset, 3, 5.0)
        eq.edit(louder)
        assertEquals(5.0, heard.last()?.bands?.get(3)?.gainDb)
        assertTrue(eq.edited)

        eq.turn(false)
        assertNull(heard.last())
    }

    @Test
    fun thePresetInUseIsKeptEditsAndAllAcrossARestart() {
        equalizer().apply {
            turn(true)
            choose("IER-M9 ChatGPT")
            edit(EqEdit.withPreamp(preset, -7.5))
        }
        val again = equalizer()
        assertTrue(again.on)
        assertEquals("IER-M9 ChatGPT", again.preset.name)
        assertEquals(-7.5, again.preset.preampDb)
        assertEquals("IER-M9 ChatGPT", again.source)
        assertTrue(again.edited, "the edit isn't saved to the preset's file")
    }

    @Test
    fun aSlidersEditsAreKeptOnceItRestsNotAtEachMove() {
        // 2026-12-10, the code review: a slider sends dozens of edits a second.
        val eq = Equalizer(
            folder, app.getSharedPreferences(Equalizer.PREFS, Context.MODE_PRIVATE), app.assets, scope,
            main = Dispatchers.Unconfined, serial = Dispatchers.Unconfined, keepAfterMs = 150,
        )
        eq.edit(EqEdit.withPreamp(eq.preset, -1.0))
        eq.edit(EqEdit.withPreamp(eq.preset, -2.0))
        assertEquals(-6.1, equalizer().preset.preampDb, "nothing kept while the slider moves")
        Thread.sleep(600)
        assertEquals(-2.0, equalizer().preset.preampDb, "the last edit kept once it rested")
    }

    @Test
    fun saveWritesTheEditOverItsFileAsPeaceReadsIt() {
        val eq = equalizer()
        eq.choose("Tin P1's")
        eq.edit(EqEdit.withGain(eq.preset, 0, -2.5))
        assertNull(eq.save())

        assertFalse(eq.edited)
        val onDisk = PeacePresetReader.read(File(folder, "Tin P1's.peace"))
        assertEquals(-2.5, onDisk.bands[0].gainDb)
        assertTrue(onDisk.sameAs(eq.preset))
    }

    @Test
    fun saveAsMakesANewPresetAndKeepsTheOldOne() {
        val eq = equalizer()
        eq.edit(EqEdit.withGain(eq.preset, 0, 4.0))
        assertEquals("There's already a preset called Tin P1's.", eq.saveAs("tin p1's"))
        assertNull(eq.saveAs("Bass, gentler"))

        assertEquals("Bass, gentler", eq.preset.name)
        assertEquals("Bass, gentler", eq.source)
        assertTrue("Bass, gentler.peace" in files())
        assertEquals(8.2, PeacePresetReader.read(File(folder, "Marcus Bass Boost.peace")).bands[0].gainDb)
        assertEquals(5, eq.presets.size)
    }

    @Test
    fun renameMovesTheFileAndKeepsEditsAsEdits() {
        val eq = equalizer()
        eq.choose("HD650 Chat GPT")
        eq.edit(EqEdit.withPreamp(eq.preset, -3.0))
        assertNull(eq.rename("HD650"))

        assertEquals(listOf("HD650.peace", "IER-M9 ChatGPT.peace", "Marcus Bass Boost.peace", "Tin P1's.peace"), files())
        assertEquals("HD650", eq.preset.name)
        assertEquals(-3.0, eq.preset.preampDb)
        assertTrue(eq.edited, "the rename saved the name, not the edit")
        assertEquals(0.0, PeacePresetReader.read(File(folder, "HD650.peace")).preampDb)
    }

    @Test
    fun deletingTheLastPresetLeavesAFlatOne() {
        val eq = equalizer()
        repeat(4) { eq.delete() }
        assertTrue(eq.presets.isEmpty())
        assertTrue(files().isEmpty())
        assertTrue(eq.preset.isFlat)
        assertEquals(13, eq.preset.bands.size)
        assertNull(eq.source)
    }

    @Test
    fun anAutoEqFileImportsAndAPeaceFeatureItCantPlayIsRefused() {
        val eq = equalizer()
        assertNull(eq.import("Sennheiser HD 650 ParametricEQ.txt", "Preamp: -6.4 dB\nFilter 1: ON LSC Fc 105 Hz Gain 5.5 dB Q 0.70\nFilter 2: ON PK Fc 2000 Hz Gain -1.2 dB Q 1.41\n"))
        assertEquals("Sennheiser HD 650 ParametricEQ", eq.preset.name)
        assertTrue("Sennheiser HD 650 ParametricEQ.txt" in files(), "shelves go as Equalizer APO's text")

        val refused = eq.import("Graphic.peace", "[Frequencies]\nFrequency1=100\n[Qualities]\nQuality1=1\n[General]\nGraphicEQ=1\n")
        assertNotNull(refused)
        assertTrue(refused.contains("Graphic EQ"), refused)
        assertFalse(files().any { it.startsWith("Graphic") })
    }

    @Test
    fun aPresetImportedTwiceGetsANumber() {
        val eq = equalizer()
        val text = File(folder, "Tin P1's.peace").readText()
        assertNull(eq.import("Tin P1's.peace", text))
        assertEquals("Tin P1's 2", eq.preset.name)
        assertTrue("Tin P1's 2.peace" in files())
    }

    @Test
    fun exportGivesThePresetInUseAsAPeaceFile() {
        val eq = equalizer()
        val (name, text) = eq.exported()
        assertEquals("Marcus Bass Boost.peace", name)
        assertTrue(PeacePresetReader.parse("Marcus Bass Boost", text).sameAs(eq.preset))
    }
}

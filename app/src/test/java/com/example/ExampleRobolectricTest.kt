package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.MockNoorData
import com.example.data.NoorPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.BengaliNoorStrings
import com.example.i18n.EnglishNoorStrings
import com.example.i18n.stringsFor
import com.example.model.NatureSoundId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Noor", appName)
    }

    @Test
    fun `language preference persists locally`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = NoorPreferences(context)
        prefs.saveLanguage(AppLanguage.BENGALI)
        assertEquals(AppLanguage.BENGALI, NoorPreferences(context).loadLanguage())

        prefs.saveLanguage(AppLanguage.ENGLISH)
        assertEquals(AppLanguage.ENGLISH, NoorPreferences(context).loadLanguage())
    }

    @Test
    fun `english and bengali strings are both populated and distinct`() {
        val en = stringsFor(AppLanguage.ENGLISH)
        val bn = stringsFor(AppLanguage.BENGALI)

        assertEquals(EnglishNoorStrings, en)
        assertEquals(BengaliNoorStrings, bn)
        assertNotEquals(en.navHome, bn.navHome)
        assertNotEquals(en.settingsTitle, bn.settingsTitle)
        assertNotEquals(en.soundscapeHeader, bn.soundscapeHeader)
        assertTrue(bn.birdsTitle.isNotBlank())
        assertTrue(bn.waterTitle.isNotBlank())
        assertTrue(bn.rainTitle.isNotBlank())
        assertTrue(bn.windTitle.isNotBlank())
        assertTrue(bn.ducksTitle.isNotBlank())
        assertTrue(bn.forestTitle.isNotBlank())
    }

    @Test
    fun `qari stream urls and nature sounds defaults are valid`() {
        MockNoorData.qaris.forEach { qari ->
            val url = qari.streamUrlFor(1)
            assertTrue(url.startsWith("https://download.quranicaudio.com/quran/"))
            assertTrue(url.endsWith("/001.mp3"))
        }

        assertEquals(6, NatureSoundId.entries.size)
        assertTrue(MockNoorData.initialNatureSounds.none { it.isPlaying })
        assertFalse(MockNoorData.initialNatureSounds.any { it.volume <= 0f })
    }
}

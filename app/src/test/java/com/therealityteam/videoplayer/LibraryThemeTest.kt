package com.therealityteam.videoplayer

import android.content.res.Configuration
import com.therealityteam.videoplayer.data.repository.AppSettings
import com.therealityteam.videoplayer.data.repository.LibraryThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryThemeTest {
    @Test fun missingOrUnknownPreferenceFollowsSystem() {
        assertEquals(LibraryThemeMode.SYSTEM, AppSettings().libraryTheme)
        listOf(null, "", "legacy").forEach {
            assertEquals(LibraryThemeMode.SYSTEM, LibraryThemeMode.read(it))
        }
    }

    @Test fun storedKeysIdentifyTheChoice() {
        assertEquals(listOf("system", "light", "dark"), LibraryThemeMode.entries.map { it.key })
        LibraryThemeMode.entries.forEach { assertEquals(it, LibraryThemeMode.read(it.key)) }
    }

    @Test fun systemSettingReadsOnlyTheNightBits() {
        val type = Configuration.UI_MODE_TYPE_TELEVISION
        assertFalse(LibraryThemeMode.SYSTEM.isDark(type))
        assertFalse(LibraryThemeMode.SYSTEM.isDark(type or Configuration.UI_MODE_NIGHT_NO))
        assertTrue(LibraryThemeMode.SYSTEM.isDark(type or Configuration.UI_MODE_NIGHT_YES))
    }

    @Test fun explicitChoicesStayFixedAcrossSystemChanges() {
        listOf(0, Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES).forEach {
            assertTrue(LibraryThemeMode.DARK.isDark(it))
            assertFalse(LibraryThemeMode.LIGHT.isDark(it))
        }
    }

    @Test fun audioAndLibraryAreIndependent() {
        val settings = AppSettings(nightMode = true).copy(libraryTheme = LibraryThemeMode.LIGHT)
        assertTrue(settings.nightMode)
        assertEquals(LibraryThemeMode.LIGHT, settings.copy(nightMode = false).libraryTheme)
    }
}

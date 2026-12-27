package com.therealityteam.videoplayer.data.repository

import android.content.res.Configuration

/** Store the choice, not the last resolved OS appearance. */
enum class LibraryThemeMode(val key: String) {
    SYSTEM("system"), LIGHT("light"), DARK("dark");

    fun isDark(uiMode: Int): Boolean = when (this) {
        SYSTEM -> (uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        LIGHT -> false
        DARK -> true
    }

    companion object {
        fun read(value: String?) = entries.firstOrNull { it.key == value } ?: SYSTEM
    }
}

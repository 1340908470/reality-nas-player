package com.therealityteam.videoplayer.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.LocalContentColor
import com.pico.spatial.ui.foundation.vibrant.Vibrant
import com.pico.spatial.ui.foundation.vibrant.withVibrant
import com.therealityteam.videoplayer.data.repository.SettingsRepository
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.core.context.GlobalContext

/** The spatial material remains behind the translucent tint. Keep ink legible over any room. */
internal class LibraryPalette(val dark: Boolean) {
    val surface = fixed(0xffeff4fb, 0xff0b111e)
    val ink = fixed(0xff102238, 0xfff4f8ff)
    val secondary = fixed(0xff304760, 0xffd2def0)
    val muted = fixed(0xff48607b, 0xffa7bbd0)
    val accent = fixed(0xff006c76, 0xff96f5e9)
    val softGlass = fixed(0xb5ffffff, 0x32ffffff)
    val field = fixed(0x130a2e57, 0x1fffffff)
    val primary = fixed(0xff122a43, 0xff255d86)
    val action = fixed(0xff122a43, 0xfff4f9ff)
    val onAction = fixed(0xffffffff, 0xff0b1626)
    val selected = fixed(0xff006675, 0xfff4f9ff)
    val tint = surface.copy(alpha = if (dark) .93f else .79f).withVibrant(Vibrant.None)

    private fun fixed(light: Long, night: Long) =
        Color(if (dark) night else light).withVibrant(Vibrant.None)
}

private val Day = LibraryPalette(false)
private val Night = LibraryPalette(true)
internal val LocalLibraryPalette = staticCompositionLocalOf { Day }

@Composable
internal fun LibraryTheme(content: @Composable () -> Unit) {
    val repo = remember { GlobalContext.get().get<SettingsRepository>() }
    val choice by remember(repo) { repo.settings.map { it.libraryTheme }.distinctUntilChanged() }
        .collectAsState(initial = repo.get().libraryTheme)
    val palette = if (choice.isDark(LocalConfiguration.current.uiMode)) Night else Day
    val base = PicoTheme.colorScheme
    val scheme = remember(base, palette) {
        with(palette) {
            base.copy(
                labelPrimary = ink,
                labelSecondary = secondary,
                labelTertiary = muted,
                labelQuaternary = muted,
                labelPrimaryLight = Color.White.withVibrant(Vibrant.None),
                fillPrimary = primary,
                fillLight = softGlass,
                fillSecondary = softGlass,
                fillTertiary = field,
                dividerLine = ink.copy(alpha = .15f).withVibrant(Vibrant.None),
                interaction = if (dark) Color(0xff93d7ff) else Color(0xff005f9f),
            )
        }
    }
    CompositionLocalProvider(LocalLibraryPalette provides palette) {
        PicoTheme(colorScheme = scheme) {
            CompositionLocalProvider(LocalContentColor provides palette.ink) {
                Box(Modifier.fillMaxSize().background(palette.tint)) { content() }
            }
        }
    }
}

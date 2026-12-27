package com.therealityteam.videoplayer.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.therealityteam.videoplayer.R
import com.therealityteam.videoplayer.data.repository.LibraryThemeMode
import com.therealityteam.videoplayer.ui.common.DetailNote
import com.therealityteam.videoplayer.ui.common.DetailPane
import com.therealityteam.videoplayer.ui.common.GroupLabel
import com.therealityteam.videoplayer.ui.theme.LocalLibraryPalette

@get:StringRes
internal val LibraryThemeMode.label: Int
    get() = when (this) {
        LibraryThemeMode.SYSTEM -> R.string.lib_theme_system
        LibraryThemeMode.LIGHT -> R.string.lib_theme_light
        LibraryThemeMode.DARK -> R.string.lib_theme_dark
    }

@Composable
internal fun AppearancePage(mode: LibraryThemeMode, onSelect: (LibraryThemeMode) -> Unit) {
    val palette = LocalLibraryPalette.current
    val osDark = LibraryThemeMode.SYSTEM.isDark(LocalConfiguration.current.uiMode)
    DetailPane(title = stringResource(R.string.set_appearance)) {
        GroupLabel(stringResource(R.string.lib_theme_group))
        Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            LibraryThemeMode.entries.forEach { option ->
                val checked = mode == option
                val outline = RoundedCornerShape(22.dp)
                Column(Modifier.weight(1f).clip(outline)
                    .background(if (checked) palette.softGlass else palette.field)
                    .border(if (checked) 2.dp else 1.dp,
                        if (checked) palette.accent else palette.ink.copy(alpha = .12f), outline)
                    .selectable(checked, role = Role.RadioButton) { if (!checked) onSelect(option) }
                    .padding(14.dp)) {
                    ThemePreview(option)
                    Row(Modifier.fillMaxWidth().padding(start = 5.dp, end = 5.dp, top = 16.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(option.label), style = PicoTheme.typography.titleSmall, color = palette.ink,
                            maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Box(Modifier.size(24.dp).clip(CircleShape)
                            .background(if (checked) palette.accent else Color.Transparent)
                            .border(1.dp, if (checked) palette.accent else palette.muted, CircleShape),
                            contentAlignment = Alignment.Center) {
                            if (checked) Icon(painterResource(R.drawable.ic_line_check), null, Modifier.size(16.dp),
                                tint = if (palette.dark) Color(0xff07202c) else Color.White)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        DetailNote(when (mode) {
            LibraryThemeMode.SYSTEM -> stringResource(R.string.lib_theme_system_note,
                stringResource(if (osDark) R.string.lib_theme_dark else R.string.lib_theme_light))
            LibraryThemeMode.LIGHT -> stringResource(R.string.lib_theme_light_note)
            LibraryThemeMode.DARK -> stringResource(R.string.lib_theme_dark_note)
        })
    }
}

/** The same tiny library in each appearance. No artwork or network request is needed. */
@Composable
private fun ThemePreview(mode: LibraryThemeMode) {
    Canvas(Modifier.fillMaxWidth().aspectRatio(1.83f).clip(RoundedCornerShape(13.dp))) {
        val w = size.width
        val h = size.height
        fun panel(dark: Boolean) {
            val paper = if (dark) Color(0xff101e33) else Color(0xffeff6ff)
            val ink = if (dark) Color(0xfff4f8ff) else Color(0xff1a3656)
            val sky = if (dark) Color(0xff255886) else Color(0xff7ccce1)
            val ridge = if (dark) Color(0xff226270) else Color(0xff57a2b0)
            drawRect(paper)
            drawRect(Brush.horizontalGradient(listOf(paper, sky)), size = Size(w, h * .65f))
            drawCircle(if (dark) Color(0xffd6f3fa) else Color(0xffffe4a0), h * .105f, Offset(w * .77f, h * .22f))
            if (dark) drawCircle(Color(0xff214d75), h * .087f, Offset(w * .745f, h * .18f))
            drawOval(ridge, Offset(w * .47f, h * .35f), Size(w * .91f, h * .62f))
            drawOval(sky, Offset(w * .26f, h * .44f), Size(w * .62f, h * .39f))
            drawRect(Brush.verticalGradient(0f to Color.Transparent, .65f to paper, 1f to paper))
            fun bar(x: Float, y: Float, width: Float, height: Float, color: Color) {
                drawRoundRect(color, Offset(x * w, y * h), Size(width * w, height * h), CornerRadius(h * .024f))
            }
            bar(.043f, .087f, .17f, .06f, ink.copy(alpha = .14f))
            repeat(5) { i -> bar(.06f, .215f + .126f * i, .116f, .029f, ink.copy(alpha = if (i == 0) .72f else .23f)) }
            bar(.268f, .275f, .27f, .064f, ink)
            bar(.268f, .393f, .18f, .028f, ink.copy(alpha = .62f))
            bar(.268f, .51f, .13f, .067f, ink)
            val shades = listOf(0xff347487, 0xff7084c2, 0xffc77956, 0xff4a9390)
            shades.forEachIndexed { i, shade -> bar(.268f + i * .178f, .715f, .155f, .205f, Color(shade)) }
        }
        panel(mode == LibraryThemeMode.DARK)
        if (mode == LibraryThemeMode.SYSTEM) clipRect(left = w / 2) { panel(true) }
    }
}

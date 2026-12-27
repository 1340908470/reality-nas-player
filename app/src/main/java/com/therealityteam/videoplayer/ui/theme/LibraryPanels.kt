package com.therealityteam.videoplayer.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.PopupPositionProvider
import com.pico.spatial.ui.design.LocalContentColor
import com.pico.spatial.ui.design.menu.Menu
import com.pico.spatial.ui.design.windows.AlertDialog
import com.pico.spatial.ui.design.windows.Sheet

/** Spatial popups have their own material window. They inherit the ink, but not the library backdrop. */
@Composable
internal fun Modifier.libraryPanel() = background(LocalLibraryPalette.current.tint)

@Composable
private fun PanelTitle(title: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides LocalLibraryPalette.current.ink) { title() }
}

@Composable
internal fun LibraryAlertDialog(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    content: @Composable () -> Unit,
    buttons: @Composable () -> Unit,
) {
    AlertDialog(
        modifier = Modifier.libraryPanel(),
        onDismissRequest = onDismissRequest,
        title = { PanelTitle(title) },
        content = content,
        buttons = buttons,
    )
}

@Composable
internal fun LibrarySheet(
    onDismissRequest: () -> Unit,
    title: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Sheet(
        modifier = Modifier.libraryPanel(),
        onDismissRequest = onDismissRequest,
        title = { PanelTitle(title) },
    ) { content() }
}

@Composable
internal fun LibraryMenu(
    onDismissRequest: () -> Unit,
    positionProvider: PopupPositionProvider,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Menu(
        modifier = modifier.libraryPanel(),
        onDismissRequest = onDismissRequest,
        positionProvider = positionProvider,
    ) { content() }
}

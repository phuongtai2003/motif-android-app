package dev.taiphuong.motif.shared.pane

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

private val TwoPanesMinWidth = 840.dp
private val TwoPanesMinHeight = 480.dp
private val LargeWindowWidth = 1200.dp
private val ExtraLargeWindowWidth = 1600.dp

internal sealed interface PaneLayout {
    data object OnePane : PaneLayout
    data class TwoPanes(val listPaneWidth: Dp) : PaneLayout
}

internal fun paneLayout(window: DpSize): PaneLayout =
    if (window.width < TwoPanesMinWidth || window.height < TwoPanesMinHeight) {
        PaneLayout.OnePane
    } else {
        PaneLayout.TwoPanes(listPaneWidth(window.width))
    }

private fun listPaneWidth(windowWidth: Dp): Dp = when {
    windowWidth >= ExtraLargeWindowWidth -> 800.dp
    windowWidth >= LargeWindowWidth -> 600.dp
    else -> 400.dp
}

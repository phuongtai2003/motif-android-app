package dev.taiphuong.motif.shared.navigation

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
import dev.taiphuong.motif.shared.pane.PaneLayout

private val WideWindowWidth = 600.dp
private val LowWindowHeight = 480.dp

internal enum class NavigationPlace { BAR, RAIL }

internal fun navigationPlace(window: DpSize): NavigationPlace =
    if (window.width < WideWindowWidth &&
        window.height >= LowWindowHeight
    ) {
        NavigationPlace.BAR
    } else {
        NavigationPlace.RAIL
    }

internal fun showsNavigation(key: NavKey, layout: PaneLayout): Boolean = when (key) {
    FeedNavKey,
    CreateNavKey,
    LibraryNavKey,
    CollectionListNavKey,
    is CollectionNavKey,
    HistoryNavKey,
    PracticeNavKey,
    -> true

    is DetailNavKey, is ReelNavKey -> layout is PaneLayout.TwoPanes

    else -> false
}

internal fun makesRoomForKeyboard(key: NavKey, window: DpSize): Boolean =
    key == PracticeNavKey && window.height < LowWindowHeight

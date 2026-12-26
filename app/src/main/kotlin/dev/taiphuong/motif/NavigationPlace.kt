package dev.taiphuong.motif

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey

private val WideWindowWidth = 600.dp
private val LowWindowHeight = 480.dp
private val keysWithNavigation = setOf<NavKey>(FeedNavKey, LibraryNavKey)

internal enum class NavigationPlace { BAR, RAIL }

internal fun navigationPlace(window: DpSize): NavigationPlace =
    if (window.width < WideWindowWidth &&
        window.height >= LowWindowHeight
    ) {
        NavigationPlace.BAR
    } else {
        NavigationPlace.RAIL
    }

internal fun showsNavigation(key: NavKey): Boolean = key in keysWithNavigation

package dev.taiphuong.motif

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey

@Composable
internal fun rememberBackStacks(startKey: NavKey): Map<NavKey, NavBackStack<NavKey>> = mapOf(
    FeedNavKey to rememberNavBackStack(startKey),
    LibraryNavKey to rememberNavBackStack(LibraryNavKey),
)

@Composable
internal fun rememberNavigator(backStacks: Map<NavKey, NavBackStack<NavKey>>): Navigator {
    val selected = rememberSerializable(stateSerializer = NavKeySerializer()) { mutableStateOf<NavKey>(FeedNavKey) }
    return remember(backStacks, selected) { Navigator(backStacks, selected) }
}

@Composable
internal fun rememberEntriesInUse(
    navigator: Navigator,
    backStacks: Map<NavKey, NavBackStack<NavKey>>,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): List<NavEntry<NavKey>> {
    val entries = backStacks.mapValues { (destination, backStack) ->
        rememberDecoratedEntries(backStack) { key -> entryProvider(key).inDestination(key, destination) }
    }
    return navigator.destinationsInUse.flatMap(entries::getValue)
}

@Composable
private fun rememberDecoratedEntries(
    backStack: NavBackStack<NavKey>,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
): List<NavEntry<NavKey>> = rememberDecoratedNavEntries(
    backStack = backStack,
    entryDecorators = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
        rememberViewModelStoreNavEntryDecorator(),
    ),
    entryProvider = entryProvider,
)

private fun NavEntry<NavKey>.inDestination(key: NavKey, destination: NavKey): NavEntry<NavKey> = NavEntry(
    key = key,
    contentKey = "$destination: $contentKey",
    metadata = metadata + paneMetadata(key, destination) + sheetMetadata(key),
) { Content() }

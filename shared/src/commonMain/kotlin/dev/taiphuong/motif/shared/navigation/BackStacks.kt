package dev.taiphuong.motif.shared.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.onboarding.api.OnboardingNavKey
import dev.taiphuong.motif.shared.pane.paneMetadata

@Composable
internal fun rememberBackStacks(startKey: NavKey): Map<NavKey, NavBackStack<NavKey>> =
    AppDestination.entries.associate { destination ->
        val firstKey = if (destination == AppDestination.FEED) startKey else destination.key
        destination.key to key(destination.name) { rememberSavedBackStack(firstKey) }
    }

@Composable
internal fun rememberNavigator(backStacks: Map<NavKey, NavBackStack<NavKey>>, startKey: NavKey): Navigator {
    val selected = key("selected destination") { rememberSavedDestination(FeedNavKey) }
    return remember(backStacks, selected) {
        val firstStack = backStacks.getValue(FeedNavKey)
        if (!firstStack.fits(startKey)) {
            firstStack.clear()
            firstStack.add(startKey)
            selected.value = FeedNavKey
        }
        Navigator(backStacks, selected)
    }
}

private fun List<NavKey>.fits(startKey: NavKey): Boolean =
    (OnboardingNavKey in this) == (startKey == OnboardingNavKey)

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

@Composable
internal expect fun rememberSavedBackStack(firstKey: NavKey): NavBackStack<NavKey>

@Composable
internal expect fun rememberSavedDestination(first: NavKey): MutableState<NavKey>

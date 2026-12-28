package dev.taiphuong.motif.shared

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator

@Composable
internal fun MotifScreens(startKey: NavKey, entryProvider: (Navigator) -> (NavKey) -> NavEntry<NavKey>) {
    val backStacks = rememberBackStacks(startKey)
    val navigator = rememberNavigator(backStacks)

    MotifShell(navigator = navigator, backStacks = backStacks, entryProvider = entryProvider(navigator))
}

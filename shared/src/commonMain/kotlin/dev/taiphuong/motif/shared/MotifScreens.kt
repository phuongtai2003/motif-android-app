package dev.taiphuong.motif.shared

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.shared.navigation.rememberBackStacks
import dev.taiphuong.motif.shared.navigation.rememberNavigator

@Composable
internal fun MotifScreens(startKey: NavKey, entryProvider: (Navigator) -> (NavKey) -> NavEntry<NavKey>) {
    val backStacks = rememberBackStacks(startKey)
    val navigator = rememberNavigator(backStacks, startKey)

    MotifShell(navigator = navigator, backStacks = backStacks, entryProvider = entryProvider(navigator))
}

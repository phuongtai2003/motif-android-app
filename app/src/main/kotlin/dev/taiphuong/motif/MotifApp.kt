package dev.taiphuong.motif

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.taiphuong.motif.core.designsystem.MotifBackground
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.benchmark.impl.benchmarkEntry
import dev.taiphuong.motif.feature.detail.impl.detailEntry
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.feedEntry

/** The app's screens. Add a feature's entry builder here to make its screen reachable. */
@Composable
fun MotifApp(showDeveloperTools: Boolean) {
    val backStack = rememberNavBackStack(FeedNavKey)
    val navigator = remember(backStack) { Navigator(backStack) }

    MotifTheme {
        MotifBackground {
            NavDisplay(
                backStack = backStack,
                onBack = navigator::goBack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    feedEntry(navigator, showModelBenchmark = showDeveloperTools)
                    detailEntry(navigator)
                    benchmarkEntry(navigator)
                },
            )
        }
    }
}

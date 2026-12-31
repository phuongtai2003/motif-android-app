package dev.taiphuong.motif.feature.feed.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.FeedScreen
import dev.taiphuong.motif.feature.feed.impl.FeedViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.feedEntry(navigator: Navigator, showModelBenchmark: Boolean) {
    entry<FeedNavKey> {
        FeedScreen(
            viewModel = koinViewModel<FeedViewModel>(),
            openDesign = (navigator.keyAbove(FeedNavKey) as? ReelNavKey)?.designId,
            designToShow = (navigator.lastKeyAbove(FeedNavKey) as? ReelNavKey)?.designId,
            isOnTop = navigator.currentKey == FeedNavKey,
            onShowDetail = { id, type -> navigator.showDetail(ReelNavKey(id, DesignList.Feed(type))) },
            onNavigate = navigator::navigate,
            onModelBenchmarkClick = if (showModelBenchmark) {
                { navigator.navigate(BenchmarkNavKey) }
            } else {
                null
            },
        )
    }
}

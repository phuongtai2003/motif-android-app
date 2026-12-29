package dev.taiphuong.motif.feature.feed.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.FeedScreen
import dev.taiphuong.motif.feature.feed.impl.FeedViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.feedEntry(navigator: Navigator, showModelBenchmark: Boolean) {
    entry<FeedNavKey> {
        FeedScreen(
            viewModel = koinViewModel<FeedViewModel>(),
            openDesign = (navigator.keyAbove(FeedNavKey) as? DetailNavKey)?.designId,
            isOnTop = navigator.currentKey == FeedNavKey,
            onShowDetail = { id -> navigator.showDetail(DetailNavKey(id)) },
            onNavigate = navigator::navigate,
            onModelBenchmarkClick = if (showModelBenchmark) {
                { navigator.navigate(BenchmarkNavKey) }
            } else {
                null
            },
        )
    }
}

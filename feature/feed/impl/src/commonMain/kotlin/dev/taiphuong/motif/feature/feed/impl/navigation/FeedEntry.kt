package dev.taiphuong.motif.feature.feed.impl.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.core.ui.SelectFirstDesign
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.FeedScreen
import dev.taiphuong.motif.feature.feed.impl.FeedViewModel
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.feedEntry(navigator: Navigator, showModelBenchmark: Boolean) {
    entry<FeedNavKey> {
        val viewModel = koinViewModel<FeedViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val showsTwoPanes = LocalShowsTwoPanes.current
        val openDesign = (navigator.keyAbove(FeedNavKey) as? DetailNavKey)?.designId
        val showDesign = { id: DesignId -> navigator.showDetail(DetailNavKey(id)) }
        if (showsTwoPanes && navigator.currentKey == FeedNavKey) {
            SelectFirstDesign(firstDesign = state.firstDesign, onSelect = showDesign)
        }
        FeedScreen(
            state = state,
            cells = viewModel.cellsOf(state.selectedType).collectAsLazyPagingItems(),
            selectedDesign = openDesign.takeIf { showsTwoPanes },
            onDesignClick = showDesign,
            onSavedChange = viewModel::onSavedChange,
            onAddToCollection = { id -> navigator.navigate(AddToCollectionNavKey(id)) },
            onTypeSelect = viewModel::onTypeSelect,
            onQuickMix = viewModel::onQuickMix,
            onSettingsClick = { navigator.navigate(SettingsNavKey) },
            onModelBenchmarkClick = if (showModelBenchmark) {
                { navigator.navigate(BenchmarkNavKey) }
            } else {
                null
            },
        )
    }
}

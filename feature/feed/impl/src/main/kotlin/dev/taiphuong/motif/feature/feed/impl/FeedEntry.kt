package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.core.ui.SelectFirstDesign
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey

fun EntryProviderScope<NavKey>.feedEntry(navigator: Navigator, showModelBenchmark: Boolean) {
    entry<FeedNavKey> {
        val viewModel = hiltViewModel<FeedViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val showsTwoPanes = LocalShowsTwoPanes.current
        val openDesign = (navigator.keyAbove(FeedNavKey) as? DetailNavKey)?.designId
        val showDesign = { id: DesignId -> navigator.showDetail(DetailNavKey(id)) }
        if (showsTwoPanes && navigator.currentKey == FeedNavKey) {
            SelectFirstDesign(cells = state.cells, onSelect = showDesign)
        }
        FeedScreen(
            state = state,
            selectedDesign = openDesign.takeIf { showsTwoPanes },
            onDesignClick = showDesign,
            onSavedChange = viewModel::onSavedChange,
            onAddToCollection = { id -> navigator.navigate(AddToCollectionNavKey(id)) },
            onSettingsClick = { navigator.navigate(SettingsNavKey) },
            onModelBenchmarkClick = if (showModelBenchmark) {
                { navigator.navigate(BenchmarkNavKey) }
            } else {
                null
            },
        )
    }
}

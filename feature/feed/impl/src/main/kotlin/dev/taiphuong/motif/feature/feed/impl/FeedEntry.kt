package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey

fun EntryProviderScope<NavKey>.feedEntry(navigator: Navigator, showModelBenchmark: Boolean) {
    entry<FeedNavKey> {
        val viewModel = hiltViewModel<FeedViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        FeedScreen(
            state = state,
            onDesignClick = { id -> navigator.navigate(DetailNavKey(id)) },
            onSavedChange = viewModel::onSavedChange,
            onSettingsClick = { navigator.navigate(SettingsNavKey) },
            onModelBenchmarkClick = if (showModelBenchmark) {
                { navigator.navigate(BenchmarkNavKey) }
            } else {
                null
            },
        )
    }
}

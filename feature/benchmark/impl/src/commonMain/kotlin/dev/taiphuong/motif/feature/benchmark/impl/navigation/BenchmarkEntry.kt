package dev.taiphuong.motif.feature.benchmark.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.benchmark.api.BenchmarkNavKey
import dev.taiphuong.motif.feature.benchmark.impl.BenchmarkScreen
import dev.taiphuong.motif.feature.benchmark.impl.BenchmarkViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.benchmarkEntry(navigator: Navigator) {
    entry<BenchmarkNavKey> {
        BenchmarkScreen(viewModel = koinViewModel<BenchmarkViewModel>(), onGoBack = navigator::goBack)
    }
}

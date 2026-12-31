package dev.taiphuong.motif.feature.detail.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailScreen
import dev.taiphuong.motif.feature.detail.impl.DetailViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.detailEntry(navigator: Navigator) {
    entry<DetailNavKey> { key ->
        DetailScreen(
            viewModel = koinViewModel<DetailViewModel> { parametersOf(key) },
            onNavigate = navigator::navigate,
            onGoBack = { navigator.goBackFrom(key) },
            onLeaveMissingDesign = { navigator.goBackFrom(key) },
        )
    }
}

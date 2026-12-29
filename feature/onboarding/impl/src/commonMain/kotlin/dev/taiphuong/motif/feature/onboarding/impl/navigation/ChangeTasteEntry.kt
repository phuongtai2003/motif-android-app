package dev.taiphuong.motif.feature.onboarding.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.onboarding.api.ChangeTasteNavKey
import dev.taiphuong.motif.feature.onboarding.impl.changetaste.ChangeTasteScreen
import dev.taiphuong.motif.feature.onboarding.impl.changetaste.ChangeTasteViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.changeTasteEntry(navigator: Navigator) {
    entry<ChangeTasteNavKey> { key ->
        ChangeTasteScreen(
            viewModel = koinViewModel<ChangeTasteViewModel> { parametersOf(key) },
            onGoBack = navigator::goBack,
        )
    }
}

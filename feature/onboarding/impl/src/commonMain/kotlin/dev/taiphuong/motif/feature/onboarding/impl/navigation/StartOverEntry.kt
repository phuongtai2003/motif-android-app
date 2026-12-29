package dev.taiphuong.motif.feature.onboarding.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.onboarding.api.StartOverNavKey
import dev.taiphuong.motif.feature.onboarding.impl.startover.StartOverScreen
import dev.taiphuong.motif.feature.onboarding.impl.startover.StartOverViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.startOverEntry(navigator: Navigator) {
    entry<StartOverNavKey> {
        StartOverScreen(viewModel = koinViewModel<StartOverViewModel>(), onGoBack = navigator::goBack)
    }
}

package dev.taiphuong.motif.feature.settings.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import dev.taiphuong.motif.feature.settings.impl.appearance.AppearanceScreen
import dev.taiphuong.motif.feature.settings.impl.appearance.AppearanceViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.appearanceEntry(navigator: Navigator) {
    entry<AppearanceNavKey> {
        AppearanceScreen(viewModel = koinViewModel<AppearanceViewModel>(), onGoBack = navigator::goBack)
    }
}

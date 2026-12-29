package dev.taiphuong.motif.feature.settings.impl.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import dev.taiphuong.motif.feature.settings.impl.appearance.AppearanceScreen
import dev.taiphuong.motif.feature.settings.impl.appearance.AppearanceViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.appearanceEntry(navigator: Navigator) {
    entry<AppearanceNavKey> {
        val viewModel = koinViewModel<AppearanceViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        AppearanceScreen(
            state = state,
            onModePick = viewModel::setMode,
            onLightThemePick = viewModel::setLightTheme,
            onDarkThemePick = viewModel::setDarkTheme,
            onSaveFailureDismiss = viewModel::dismissSaveFailure,
            onBack = navigator::goBack,
        )
    }
}

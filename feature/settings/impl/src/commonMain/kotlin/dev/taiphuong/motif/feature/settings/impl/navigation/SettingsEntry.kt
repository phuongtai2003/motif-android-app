package dev.taiphuong.motif.feature.settings.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import dev.taiphuong.motif.feature.settings.impl.home.SettingsScreen
import dev.taiphuong.motif.feature.settings.impl.home.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.settingsEntry(navigator: Navigator) {
    entry<SettingsNavKey> {
        SettingsScreen(
            viewModel = koinViewModel<SettingsViewModel>(),
            onNavigate = navigator::navigate,
            onGoBack = navigator::goBack,
        )
    }
}

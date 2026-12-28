package dev.taiphuong.motif.feature.settings.impl.home

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey

fun EntryProviderScope<NavKey>.settingsEntry(navigator: Navigator) {
    entry<SettingsNavKey> {
        SettingsScreen(
            onAppearanceClick = { navigator.navigate(AppearanceNavKey) },
            onAiModelsClick = { navigator.navigate(AiModelsNavKey) },
            onBack = navigator::goBack,
        )
    }
}

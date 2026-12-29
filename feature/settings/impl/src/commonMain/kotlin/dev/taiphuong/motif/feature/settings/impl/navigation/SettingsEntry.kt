package dev.taiphuong.motif.feature.settings.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.onboarding.api.TastesNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.api.AppearanceNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import dev.taiphuong.motif.feature.settings.impl.home.SettingsContent

fun EntryProviderScope<NavKey>.settingsEntry(navigator: Navigator) {
    entry<SettingsNavKey> {
        SettingsContent(
            onTastesClick = { navigator.navigate(TastesNavKey) },
            onAppearanceClick = { navigator.navigate(AppearanceNavKey) },
            onAiModelsClick = { navigator.navigate(AiModelsNavKey) },
            onBack = navigator::goBack,
        )
    }
}

package dev.taiphuong.motif.feature.settings.impl.home

import androidx.navigation3.runtime.NavKey

internal data class SettingsUiState(val nightlySwitch: NightlySwitch? = null)

internal data class NightlySwitch(val isOn: Boolean, val hasModel: Boolean)

internal sealed interface SettingsIntent {
    data object OpenTastes : SettingsIntent

    data object OpenAppearance : SettingsIntent

    data object OpenAiModels : SettingsIntent

    data class TurnNightlyDesigns(val isOn: Boolean) : SettingsIntent

    data object OpenPhoneSettings : SettingsIntent

    data object GoBack : SettingsIntent
}

internal sealed interface SettingsEffect {
    data class Navigate(val key: NavKey) : SettingsEffect

    data object ShowSaveFailure : SettingsEffect

    data object ShowNotAllowed : SettingsEffect

    data object OpenPhoneSettings : SettingsEffect

    data object GoBack : SettingsEffect
}

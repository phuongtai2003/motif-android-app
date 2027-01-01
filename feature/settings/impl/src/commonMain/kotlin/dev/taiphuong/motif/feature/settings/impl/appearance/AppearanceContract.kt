package dev.taiphuong.motif.feature.settings.impl.appearance

import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance

internal data class AppearanceUiState(val appearance: Appearance? = null)

internal sealed interface AppearanceIntent {
    data class PickMode(val mode: ThemeMode) : AppearanceIntent

    data class PickLightTheme(val theme: ColorTheme) : AppearanceIntent

    data class PickDarkTheme(val theme: ColorTheme) : AppearanceIntent

    data class PickIcon(val icon: AppIcon) : AppearanceIntent

    data object GoBack : AppearanceIntent
}

internal sealed interface AppearanceEffect {
    data object ShowSaveFailure : AppearanceEffect

    data object GoBack : AppearanceEffect
}

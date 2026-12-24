package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.domain.settings.Appearance

internal fun ComposeContentTestRule.showAppearance(appearance: Appearance, darkTheme: Boolean) = setContent {
    MotifTheme(darkTheme = darkTheme) {
        AppearanceScreen(
            state = AppearanceUiState(appearance),
            onModePick = {},
            onLightThemePick = {},
            onDarkThemePick = {},
            onBack = {},
        )
    }
}

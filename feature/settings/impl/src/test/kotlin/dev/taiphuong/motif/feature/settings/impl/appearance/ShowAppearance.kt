package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.domain.settings.Appearance

internal fun ComposeContentTestRule.showAppearance(
    appearance: Appearance,
    darkTheme: Boolean,
    showsSaveFailure: Boolean = false,
) = setContent {
    var shownAppearance by remember { mutableStateOf(appearance) }
    MotifTheme(darkTheme = darkTheme) {
        AppearanceScreen(
            state = AppearanceUiState(shownAppearance, showsSaveFailure),
            onModePick = { shownAppearance = shownAppearance.copy(mode = it) },
            onLightThemePick = { shownAppearance = shownAppearance.copy(lightTheme = it) },
            onDarkThemePick = { shownAppearance = shownAppearance.copy(darkTheme = it) },
            onSaveFailureDismiss = {},
            onBack = {},
        )
    }
}

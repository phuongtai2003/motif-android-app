package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.domain.settings.Appearance

internal val blueberryInDarkMode = Appearance(darkTheme = ColorTheme.BLUEBERRY)

@Composable
internal fun AppearancePicture(appearance: Appearance, darkTheme: Boolean, showsSaveFailure: Boolean = false) {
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

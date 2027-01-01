package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.settings_save_failure
import org.jetbrains.compose.resources.stringResource

internal val blueberryInDarkMode = Appearance(darkTheme = ColorTheme.BLUEBERRY)

@Composable
internal fun AppearancePicture(appearance: Appearance, darkTheme: Boolean, showsSaveFailure: Boolean = false) {
    var shownAppearance by remember { mutableStateOf(appearance) }
    val snackbarHostState = remember { SnackbarHostState() }
    if (showsSaveFailure) SaveFailure(snackbarHostState)
    MotifTheme(darkTheme = darkTheme) {
        AppearanceContent(
            state = AppearanceUiState(shownAppearance),
            snackbarHostState = snackbarHostState,
            onIntent = { shownAppearance = shownAppearance.after(it) },
        )
    }
}

@Composable
private fun SaveFailure(snackbarHostState: SnackbarHostState) {
    val message = stringResource(Res.string.settings_save_failure)
    LaunchedEffect(message) { snackbarHostState.showSnackbar(message) }
}

private fun Appearance.after(intent: AppearanceIntent): Appearance = when (intent) {
    is AppearanceIntent.PickMode -> copy(mode = intent.mode)
    is AppearanceIntent.PickLightTheme -> copy(lightTheme = intent.theme)
    is AppearanceIntent.PickDarkTheme -> copy(darkTheme = intent.theme)
    is AppearanceIntent.PickIcon -> copy(icon = intent.icon)
    AppearanceIntent.GoBack -> this
}

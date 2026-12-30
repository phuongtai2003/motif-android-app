package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

internal val nightlyOff = NightlySwitch(isOn = false, hasModel = true)
internal val nightlyOn = NightlySwitch(isOn = true, hasModel = true)
internal val nightlyWithoutModel = NightlySwitch(isOn = false, hasModel = false)

@Composable
internal fun SettingsPicture(
    darkTheme: Boolean,
    nightlySwitch: NightlySwitch? = nightlyOff,
    onIntent: (SettingsIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = darkTheme) {
        SettingsContent(
            state = SettingsUiState(nightlySwitch),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = onIntent,
        )
    }
}

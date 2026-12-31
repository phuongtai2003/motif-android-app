package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun SettingsPreview() {
    MotifTheme(darkTheme = false) {
        SettingsContent(
            state = SettingsUiState(NightlySwitch(isOn = true, hasModel = true)),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}

package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.settings.Appearance

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun AppearancePreview() {
    MotifTheme(darkTheme = false) {
        AppearanceContent(
            state = AppearanceUiState(Appearance()),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}

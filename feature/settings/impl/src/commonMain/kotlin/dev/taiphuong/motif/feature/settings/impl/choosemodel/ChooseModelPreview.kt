package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.feature.settings.impl.aimodels.previewModels

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun ChooseModelPreview() {
    MotifTheme(darkTheme = false) {
        ChooseModelContent(
            models = previewModels,
            state = ChooseModelUiState(isAnswered = true),
            snackbarHostState = remember { SnackbarHostState() },
            onModelsIntent = {},
            onIntent = {},
        )
    }
}

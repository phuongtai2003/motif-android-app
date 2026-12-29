package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun AiModelsPreview() {
    MotifTheme(darkTheme = false) {
        AiModelsContent(state = previewModels, snackbarHostState = remember { SnackbarHostState() }, onIntent = {})
    }
}

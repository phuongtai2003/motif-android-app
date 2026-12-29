package dev.taiphuong.motif.feature.onboarding.impl.changetaste

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.previewTaste

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun ChangeTastePreview() {
    MotifTheme(darkTheme = false) {
        ChangeTasteContent(
            state = ChangeTasteUiState(TastePart.THEMES, previewTaste),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}

package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.ui.previewDesigns

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun CollectionPreview() {
    MotifTheme(darkTheme = false) {
        CollectionContent(
            state = CollectionUiState(name = "Music app", cells = previewDesigns, isLoading = false),
            snackbarHostState = remember { SnackbarHostState() },
            selectedDesign = null,
            onIntent = {},
        )
    }
}

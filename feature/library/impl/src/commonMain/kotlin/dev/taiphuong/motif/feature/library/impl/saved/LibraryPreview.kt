package dev.taiphuong.motif.feature.library.impl.saved

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.ui.previewDesigns

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun LibraryPreview() {
    MotifTheme(darkTheme = false) {
        LibraryContent(
            state = LibraryUiState(
                cells = previewDesigns,
                tags = listOf("calm", "warm"),
                isLoading = false,
                showsDesignOfTheDay = true,
            ),
            selectedDesign = null,
            onIntent = {},
        )
    }
}

package dev.taiphuong.motif.feature.library.impl.collection

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.feature.library.impl.savedCells

internal val emptyCollection = CollectionUiState(name = "Music app", isLoading = false)

internal val collectionOfThreeDesigns = emptyCollection.copy(
    cells = savedCells("Tidal Glass", "Slow Harbor", "Rising Tide"),
)

internal val collectionOfTenDesigns = CollectionUiState(
    name = "Midnight Aquarium Lounge Night",
    cells = savedCells(
        "Tidal Glass",
        "Slow Harbor",
        "Midnight Aquarium Lounge Sessions",
        "Velvet Signal",
        "Quiet Orchard",
        "Concrete Hour",
        "Amber Static",
        "Rising Tide",
        "Paper Lantern",
        "Night Shift",
    ),
    isLoading = false,
)

@Composable
internal fun CollectionPicture(
    state: CollectionUiState,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    selectedDesign: DesignId? = null,
) {
    MotifTheme(darkTheme = darkTheme) {
        CollectionContent(
            state = state,
            snackbarHostState = remember { SnackbarHostState() },
            selectedDesign = selectedDesign,
            onIntent = {},
            modifier = modifier,
        )
    }
}

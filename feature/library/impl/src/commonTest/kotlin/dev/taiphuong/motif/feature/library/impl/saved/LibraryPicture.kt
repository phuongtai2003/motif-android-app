package dev.taiphuong.motif.feature.library.impl.saved

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.feature.library.impl.savedCells

internal val nothingSaved = LibraryUiState(isLoading = false)

internal val designsWithSelectedTag = LibraryUiState(
    cells = savedCells("Tidal Glass", "Slow Harbor", "Rising Tide"),
    tags = listOf("calm", "glassmorphism", "ocean"),
    selectedTag = "calm",
    isLoading = false,
)

internal val tenSavedDesigns = LibraryUiState(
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
    tags = listOf("calm", "glassmorphism", "warm", "futuristic", "ocean", "playful"),
    isLoading = false,
)

@Composable
internal fun LibraryPicture(
    state: LibraryUiState,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    selectedDesign: DesignId? = null,
) {
    MotifTheme(darkTheme = darkTheme) {
        LibraryScreen(
            state = state,
            selectedDesign = selectedDesign,
            onDesignClick = {},
            onSavedChange = { _, _ -> },
            onAddToCollection = {},
            onTagSelect = {},
            onShowCollections = {},
            modifier = modifier,
        )
    }
}

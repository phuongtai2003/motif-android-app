package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme

private val cells = listOf(
    cardCell(1, "Tidal Glass", isSaved = true),
    buttonCell(2, "Lemon Press"),
    cardCell(3, "Midnight Aquarium Lounge"),
)

@Composable
internal fun DesignGridPicture(darkTheme: Boolean, isFirstSelected: Boolean, modifier: Modifier = Modifier) {
    MotifTheme(darkTheme = darkTheme) {
        DesignGrid(
            cells = cells,
            onDesignClick = {},
            onSavedChange = { _, _ -> },
            onAddToCollection = {},
            modifier = Modifier.background(MaterialTheme.colorScheme.background).then(modifier),
            selectedDesign = cells.first().id.takeIf { isFirstSelected },
        )
    }
}

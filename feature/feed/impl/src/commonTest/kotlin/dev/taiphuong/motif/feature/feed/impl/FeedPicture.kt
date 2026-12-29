package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.ComponentType

internal const val SWIPES_TO_THE_END = 6

internal val cellsOfThreeTypes = listOf(
    cardCell(1, "Tidal Glass").copy(isSaved = true),
    buttonCell(2, "Lemon Press"),
    cardCell(3, "Rising Tide").withoutBlur().copy(type = ComponentType.CHART),
)

internal val cellsToScroll = List(10) { index -> cardCell(index + 1L, "Tidal Glass") }

internal val cellsOfTenDesigns = listOf(
    cardCell(1, "Tidal Glass").copy(isSaved = true),
    cardCell(2, "Slow Harbor").withoutBlur(),
    cardCell(3, "Midnight Aquarium Lounge Sessions"),
    buttonCell(4, "Lemon Press"),
    cardCell(5, "Velvet Signal"),
    cardCell(6, "Quiet Orchard"),
    cardCell(7, "Concrete Hour"),
    buttonCell(8, "Sunday Market"),
    buttonCell(9, "Night Shift"),
    cardCell(10, "Amber Static"),
)

internal val cellsEndingWithLongestName = cellsOfTenDesigns.dropLast(1) + cardCell(10, "Electric Passport")

internal fun feedStateOf(cells: List<DesignCell>) = FeedUiState(
    types = listOf(ComponentType.CARD, ComponentType.BUTTON),
    firstDesign = cells.firstOrNull()?.id,
)

@Composable
internal fun FeedPicture(
    cells: List<DesignCell>,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    selectedDesign: DesignId? = null,
    mix: MixState = MixState.READY,
    onModelBenchmarkClick: (() -> Unit)? = null,
) {
    MotifTheme(darkTheme = darkTheme) {
        FeedScreen(
            state = feedStateOf(cells).copy(mix = mix),
            cells = cells.asLoadedPages(),
            selectedDesign = selectedDesign,
            onDesignClick = {},
            onSavedChange = { _, _ -> },
            onAddToCollection = {},
            onTypeSelect = {},
            onQuickMix = {},
            onSettingsClick = {},
            onModelBenchmarkClick = onModelBenchmarkClick,
            modifier = modifier,
        )
    }
}

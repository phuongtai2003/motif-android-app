package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.render.widget.LocalClock
import dev.taiphuong.motif.core.testing.fixture.sampleClock
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import org.jetbrains.compose.resources.stringResource

internal const val SWIPES_TO_THE_END = 6
internal const val MILLIS_UNTIL_BAR_MOVED = 1_000L

internal val longestLoadMoreLine = LoadMoreState.Paused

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
    ids = cells.map { it.id },
    firstDesign = cells.firstOrNull()?.id,
    feedNumber = 1,
)

@Composable
internal fun FeedPicture(
    cells: List<DesignCell>,
    darkTheme: Boolean,
    modifier: Modifier = Modifier,
    selectedDesign: DesignId? = null,
    mix: MixState = MixState.READY,
    onModelBenchmarkClick: (() -> Unit)? = null,
    offersUndo: Boolean = false,
    loadMore: LoadMoreState? = null,
    canArrange: Boolean = false,
    selectedType: ComponentType? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    if (offersUndo) OfferUndo(snackbarHostState)
    MotifTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalClock provides sampleClock) {
            FeedContent(
                state = feedStateOf(cells).copy(
                    selectedType = selectedType,
                    mix = mix,
                    hasModel = loadMore != null,
                    canArrange = canArrange,
                    loadMore = loadMore ?: LoadMoreState.Ready,
                ),
                cells = cells.asLoadedPages(),
                selectedDesign = selectedDesign,
                snackbarHostState = snackbarHostState,
                onIntent = {},
                onModelBenchmarkClick = onModelBenchmarkClick,
                modifier = modifier,
            )
        }
    }
}

@Composable
private fun OfferUndo(snackbarHostState: SnackbarHostState) {
    val hidden = stringResource(Res.string.feed_hidden)
    val undo = stringResource(Res.string.feed_hidden_undo)
    LaunchedEffect(hidden, undo) {
        snackbarHostState.showSnackbar(hidden, undo, duration = SnackbarDuration.Indefinite)
    }
}

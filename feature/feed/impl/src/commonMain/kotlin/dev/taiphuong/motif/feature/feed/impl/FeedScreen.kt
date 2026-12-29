package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.component.MotifLoadingIndicator
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.component.TitleBadge
import dev.taiphuong.motif.core.designsystem.component.stickerShape
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.core.ui.PagedDesignGrid
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.feature.feed.impl.component.AfterLoadingWait
import dev.taiphuong.motif.feature.feed.impl.component.FeedFooter
import dev.taiphuong.motif.feature.feed.impl.component.FeedProblem
import dev.taiphuong.motif.feature.feed.impl.component.TypeBar
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FeedScreen(
    state: FeedUiState,
    cells: LazyPagingItems<DesignCell>,
    selectedDesign: DesignId?,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    onTypeSelect: (ComponentType?) -> Unit,
    onQuickMix: () -> Unit,
    onSettingsClick: () -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Box(modifier) {
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                Column {
                    FeedTitleBar(scrollBehavior, onSettingsClick, onModelBenchmarkClick)
                    TypeBar(state.types, state.selectedType, onTypeSelect)
                }
            },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) { barPadding ->
            FeedContent(
                state = state,
                cells = cells,
                selectedDesign = selectedDesign,
                onDesignClick = onDesignClick,
                onSavedChange = onSavedChange,
                onAddToCollection = onAddToCollection,
                onQuickMix = onQuickMix,
                barPadding = barPadding,
            )
        }
        if (state.mix == MixState.ADDED) DesignsAddedForScreenReader()
    }
}

@Composable
private fun FeedContent(
    state: FeedUiState,
    cells: LazyPagingItems<DesignCell>,
    selectedDesign: DesignId?,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    onQuickMix: () -> Unit,
    barPadding: PaddingValues,
) {
    when {
        state.firstDesign == null && !state.isLoading ->
            FeedProblem(Res.string.feed_mix_failed, onRetry = onQuickMix, modifier = Modifier.padding(barPadding))

        cells.loadState.hasError ->
            FeedProblem(Res.string.feed_load_failed, onRetry = cells::retry, modifier = Modifier.padding(barPadding))

        else -> Box {
            key(state.selectedType) {
                PagedDesignGrid(
                    cells = cells,
                    onDesignClick = onDesignClick,
                    onSavedChange = onSavedChange,
                    onAddToCollection = onAddToCollection,
                    contentPadding = barPadding,
                    selectedDesign = selectedDesign,
                    footer = { FeedFooter(state.mix, onQuickMix) },
                    footerWithoutCells = state.firstHasNoCell,
                )
            }
            if (state.isLoading) FeedLoading(Modifier.padding(barPadding))
        }
    }
}

@Composable
private fun FeedLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AfterLoadingWait { MotifLoadingIndicator() }
    }
}

@Composable
private fun DesignsAddedForScreenReader() {
    val message = stringResource(Res.string.feed_mix_added, DESIGNS_IN_A_PAGE.withPhoneDigits())
    Box(
        Modifier.size(1.dp).semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = message
        },
    )
}

@Composable
private fun FeedTitleBar(
    scrollBehavior: TopAppBarScrollBehavior,
    onSettingsClick: () -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
) {
    LargeFlexibleTopAppBar(
        title = { TitleBadge(stringResource(Res.string.feed_title)) },
        actions = {
            if (onModelBenchmarkClick != null) {
                IconButton(onClick = onModelBenchmarkClick) {
                    Icon(
                        painter = painterResource(MotifIcons.Flask),
                        contentDescription = stringResource(Res.string.feed_model_benchmark),
                    )
                }
            }
            SettingsButton(onSettingsClick)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick = onClick,
        shape = stickerShape(StickerShape.COOKIE),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
    ) {
        Icon(
            painter = painterResource(MotifIcons.Settings),
            contentDescription = stringResource(Res.string.feed_settings),
        )
    }
}

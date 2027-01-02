package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.QuietIconButton
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.MotifLoadingIndicator
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.component.TitleBadge
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.designsystem.component.stickerShape
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.core.ui.PagedDesignGrid
import dev.taiphuong.motif.core.ui.SelectFirstDesign
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.feature.feed.impl.component.AfterLoadingWait
import dev.taiphuong.motif.feature.feed.impl.component.FeedFooter
import dev.taiphuong.motif.feature.feed.impl.component.FeedProblem
import dev.taiphuong.motif.feature.feed.impl.component.LoadMoreFooter
import dev.taiphuong.motif.feature.feed.impl.component.TypeBar
import dev.taiphuong.motif.feature.feed.impl.component.reasonLine
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FeedScreen(
    viewModel: FeedViewModel,
    openDesign: DesignId?,
    designToShow: DesignId?,
    isOnTop: Boolean,
    onShowDetail: (DesignId, ComponentType?) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val showsTwoPanes = LocalShowsTwoPanes.current
    val snackbarHostState = remember { SnackbarHostState() }
    val showDetail = { id: DesignId -> onShowDetail(id, state.selectedType) }
    FeedEffects(viewModel, snackbarHostState, showDetail, onNavigate)
    LifecycleResumeEffect(viewModel) {
        viewModel.onIntent(FeedIntent.Shown)
        onPauseOrDispose { viewModel.onIntent(FeedIntent.Left) }
    }
    if (showsTwoPanes && isOnTop) {
        SelectFirstDesign(firstDesign = state.firstDesign.takeUnless { state.firstHasNoCell }, onSelect = showDetail)
    }
    FeedContent(
        state = state,
        cells = state.cells.collectAsLazyPagingItems(),
        selectedDesign = openDesign.takeIf { showsTwoPanes },
        designToShow = designToShow,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        onModelBenchmarkClick = onModelBenchmarkClick,
    )
}

@Composable
private fun FeedEffects(
    viewModel: FeedViewModel,
    snackbarHostState: SnackbarHostState,
    onShowDetail: (DesignId) -> Unit,
    onNavigate: (NavKey) -> Unit,
) {
    val hidden = stringResource(Res.string.feed_hidden)
    val undo = stringResource(Res.string.feed_hidden_undo)
    val hideFailure = stringResource(Res.string.feed_hide_failed)
    val undoFailure = stringResource(Res.string.feed_undo_failed)
    val startAgainFailure = stringResource(Res.string.feed_start_again_failed)
    val retry = stringResource(Res.string.feed_mix_retry)
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is FeedEffect.ShowDetail -> onShowDetail(effect.id)

            is FeedEffect.Navigate -> onNavigate(effect.key)

            is FeedEffect.OfferUndo -> {
                val text = if (effect.hasUndoFailed) undoFailure else hidden
                snackbarScope.showMessage(snackbarHostState, text, undo) {
                    viewModel.onIntent(FeedIntent.UndoNotForMe(effect.id))
                }
            }

            FeedEffect.ShowHideFailure -> snackbarScope.showMessage(snackbarHostState, hideFailure)

            FeedEffect.ShowStartAgainFailure ->
                snackbarScope.showMessage(snackbarHostState, startAgainFailure, retry) {
                    viewModel.onIntent(FeedIntent.StartAgain)
                }
        }
    }
}

@Composable
internal fun FeedContent(
    state: FeedUiState,
    cells: LazyPagingItems<DesignCell>,
    selectedDesign: DesignId?,
    snackbarHostState: SnackbarHostState,
    onIntent: (FeedIntent) -> Unit,
    onModelBenchmarkClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    designToShow: DesignId? = null,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        key(state.feedNumber ?: 0L) { rememberTopAppBarState() },
    )
    Box(modifier) {
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                Column {
                    FeedTitleBar(scrollBehavior, { onIntent(FeedIntent.OpenSettings) }, onModelBenchmarkClick)
                    TypeBar(state.selectedType, { onIntent(FeedIntent.SelectType(it)) })
                }
            },
            snackbarHost = { MessageHost(snackbarHostState) },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) { barPadding ->
            FeedDesigns(state, cells, selectedDesign, designToShow, onIntent, barPadding)
        }
        state.lastResult()?.let { ResultForScreenReader(it) }
    }
}

@Composable
private fun FeedDesigns(
    state: FeedUiState,
    cells: LazyPagingItems<DesignCell>,
    selectedDesign: DesignId?,
    designToShow: DesignId?,
    onIntent: (FeedIntent) -> Unit,
    barPadding: PaddingValues,
) {
    var isStillToShow by rememberSaveable(designToShow) { mutableStateOf(true) }
    val onQuickMix = { onIntent(FeedIntent.QuickMix) }
    when {
        state.firstDesign == null && !state.isLoading ->
            FeedProblem(Res.string.feed_mix_failed, onRetry = onQuickMix, modifier = Modifier.padding(barPadding))

        cells.loadState.hasError ->
            FeedProblem(Res.string.feed_load_failed, onRetry = cells::retry, modifier = Modifier.padding(barPadding))

        else -> Box {
            if (state.feedNumber != null) {
                key(state.selectedType, state.feedNumber) {
                    DisposableEffect(Unit) { onDispose { isStillToShow = false } }
                    PagedDesignGrid(
                        cells = cells,
                        onDesignClick = { onIntent(FeedIntent.OpenDesign(it)) },
                        onSavedChange = { id, isSaved -> onIntent(FeedIntent.SetSaved(id, isSaved)) },
                        onAddToCollection = { onIntent(FeedIntent.AddToCollection(it)) },
                        onNotForMe = { onIntent(FeedIntent.NotForMe(it)) },
                        contentPadding = barPadding,
                        selectedDesign = selectedDesign,
                        designToShow = designToShow.takeIf { isStillToShow },
                        ids = state.ids,
                        footer = { Footer(state, onIntent) },
                        footerWithoutCells = state.firstHasNoCell,
                        onSeen = { onIntent(FeedIntent.Seen(it)) },
                        onNearEnd = if (state.startsNextPageByItself) ({ onIntent(FeedIntent.NearEnd(it)) }) else null,
                    )
                }
            }
            if (state.isLoading) FeedLoading(Modifier.padding(barPadding))
        }
    }
}

@Composable
private fun Footer(state: FeedUiState, onIntent: (FeedIntent) -> Unit) {
    val onQuickMix = { onIntent(FeedIntent.QuickMix) }
    if (state.hasModel) {
        LoadMoreFooter(
            mix = state.mix,
            loadMore = state.loadMore,
            canArrange = state.canArrange,
            onLoadMore = { onIntent(FeedIntent.LoadMore) },
            onQuickMix = onQuickMix,
            onCancel = { onIntent(FeedIntent.CancelLoadMore) },
        )
    } else {
        FeedFooter(state.mix, onQuickMix)
    }
}

@Composable
private fun FeedLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        AfterLoadingWait { MotifLoadingIndicator() }
    }
}

@Composable
private fun ResultForScreenReader(result: StringResource) {
    val message = stringResource(result, DESIGNS_IN_A_PAGE.withPhoneDigits())
    Box(
        Modifier.size(1.dp).semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = message
        },
    )
}

private fun FeedUiState.lastResult(): StringResource? {
    val reason = if (hasModel) loadMore.reasonLine() else null
    return when {
        mix == MixState.FAILED -> Res.string.feed_mix_failed
        mix == MixState.WORKING -> null
        mix == MixState.ADDED -> Res.string.feed_mix_added
        reason != null -> reason
        loadMore is LoadMoreState.Done -> Res.string.feed_mix_added
        else -> null
    }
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
                QuietIconButton(onClick = onModelBenchmarkClick) {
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

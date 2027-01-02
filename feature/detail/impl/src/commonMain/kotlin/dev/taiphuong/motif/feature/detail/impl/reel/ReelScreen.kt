package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.LocalOnStatusBarColor
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.render.widget.colorAtTop
import dev.taiphuong.motif.core.ui.RemoveFromSavedDialog
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_could_not_make_widget
import dev.taiphuong.motif.feature.detail.impl.detail_could_not_save
import dev.taiphuong.motif.feature.detail.impl.detail_next_design
import dev.taiphuong.motif.feature.detail.impl.detail_previous_design
import dev.taiphuong.motif.feature.detail.impl.reel.component.LastPage
import dev.taiphuong.motif.feature.detail.impl.reel.component.NotFoundPage
import dev.taiphuong.motif.feature.detail.impl.reel.component.ReelBarHeight
import dev.taiphuong.motif.feature.detail.impl.reel.component.ReelPage
import dev.taiphuong.motif.feature.detail.impl.reel.component.onPageKey
import dev.taiphuong.motif.feature.detail.impl.reel.component.onWheelStep
import dev.taiphuong.motif.feature.detail.impl.reel.component.pageFling
import dev.taiphuong.motif.feature.feed.api.LastPageOfFeed
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReelScreen(
    viewModel: ReelViewModel,
    openedDesign: DesignId,
    isOnLastPage: Boolean,
    lastPageOfFeed: LastPageOfFeed?,
    onKeepPlace: (DesignId, Boolean) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onGoBack: () -> Unit,
    onLeaveMissingDesign: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    ReelEffects(viewModel, snackbarHostState, onKeepPlace, onNavigate, onGoBack, onLeaveMissingDesign)
    LaunchedEffect(viewModel, openedDesign, isOnLastPage) {
        if (!isOnLastPage) viewModel.onIntent(ReelIntent.Open(openedDesign))
    }
    LifecycleStartEffect(viewModel) {
        onStopOrDispose { viewModel.onIntent(ReelIntent.Left) }
    }
    val showsTwoPanes = LocalShowsTwoPanes.current
    if (!showsTwoPanes) StatusBarFollows(state.shownDesign?.design?.recipe)
    val feed = state.feedWithLastPage
    val lastDesign = state.lastStoredDesign
    if (feed != null && lastDesign != null) lastPageOfFeed?.LoadByItself(feed, state.designsLeft, lastDesign)
    ReelContent(
        state = state,
        snackbarHostState = snackbarHostState,
        showsBack = !showsTwoPanes,
        onIntent = viewModel::onIntent,
        lastPage = { pageActions -> if (feed != null) lastPageOfFeed?.Content(feed, pageActions) },
    )
}

@Composable
private fun StatusBarFollows(recipe: Recipe?) {
    val onStatusBarColor = LocalOnStatusBarColor.current
    val background = remember(recipe) { recipe?.colorAtTop() }
    LifecycleStartEffect(background, onStatusBarColor) {
        onStatusBarColor(background)
        onStopOrDispose { onStatusBarColor(null) }
    }
}

@Composable
private fun ReelEffects(
    viewModel: ReelViewModel,
    snackbarHostState: SnackbarHostState,
    onKeepPlace: (DesignId, Boolean) -> Unit,
    onNavigate: (NavKey) -> Unit,
    onGoBack: () -> Unit,
    onLeaveMissingDesign: () -> Unit,
) {
    val saveFailure = stringResource(Res.string.detail_could_not_save)
    val widgetFailure = stringResource(Res.string.detail_could_not_make_widget)
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is ReelEffect.KeepPlace -> onKeepPlace(effect.id, effect.isOnLastPage)
            is ReelEffect.Navigate -> onNavigate(effect.key)
            ReelEffect.ShowSaveFailure -> snackbarScope.showMessage(snackbarHostState, saveFailure)
            ReelEffect.ShowAddWidgetFailure -> snackbarScope.showMessage(snackbarHostState, widgetFailure)
            ReelEffect.GoBack -> onGoBack()
            ReelEffect.LeaveMissingDesign -> onLeaveMissingDesign()
        }
    }
}

@Composable
internal fun ReelContent(
    state: ReelUiState,
    snackbarHostState: SnackbarHostState,
    showsBack: Boolean,
    onIntent: (ReelIntent) -> Unit,
    modifier: Modifier = Modifier,
    lastPage: @Composable (List<CustomAccessibilityAction>) -> Unit = {},
) {
    var designToUnsave by rememberSaveable { mutableStateOf<Long?>(null) }
    val idToUnsave = designToUnsave?.let(::DesignId)
    val collectionsToLeave = state.designs[idToUnsave]?.design?.collectionsToLeave() ?: 0
    Box(modifier.fillMaxSize()) {
        if (state.ids.isNotEmpty()) {
            ReelPages(
                state = state,
                showsBack = showsBack,
                onIntent = onIntent,
                onSaveClick = { design ->
                    if (design.collectionsToLeave() > 0) {
                        designToUnsave = design.id.value
                    } else {
                        onIntent(ReelIntent.ToggleSave)
                    }
                },
                lastPage = lastPage,
            )
        }
        MessageHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(bottom = ReelBarHeight),
        )
    }
    if (idToUnsave != null && collectionsToLeave > 0) {
        RemoveFromSavedDialog(
            collectionCount = collectionsToLeave,
            onConfirm = {
                designToUnsave = null
                onIntent(ReelIntent.Show(state.ids.indexOf(idToUnsave)))
                onIntent(ReelIntent.ToggleSave)
            },
            onDismiss = { designToUnsave = null },
        )
    }
}

private fun Design.collectionsToLeave(): Int = if (isSaved) collectionCount else 0

@Composable
private fun ReelPages(
    state: ReelUiState,
    showsBack: Boolean,
    onIntent: (ReelIntent) -> Unit,
    onSaveClick: (Design) -> Unit,
    lastPage: @Composable (List<CustomAccessibilityAction>) -> Unit,
) {
    val pagerState = rememberPagerAt(state, onIntent)
    val focusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val moveBy = { pages: Int ->
        val page = pagerState.settledPage + pages
        if (page in 0 until state.pageCount && !pagerState.isScrollInProgress) {
            scope.launch { pagerState.animateScrollToPage(page) }
        }
    }
    if (showsBack) LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
    VerticalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            .onWheelStep(moveBy)
            .onPageKey { pages ->
                focusRequester.requestFocus()
                moveBy(pages)
            }
            .focusRequester(focusRequester)
            .focusTarget(),
        flingBehavior = pageFling(pagerState),
    ) { page ->
        val id = state.ids.getOrNull(page)
        val showThisPage = { if (page != state.shown) onIntent(ReelIntent.Show(page)) }
        val pageActions = pageActions(page, state.pageCount - 1, moveBy)
        val reelDesign = state.designs[id]
        key(id) {
            when {
                id == null -> LastPage(showsBack, pageActions, { onIntent(ReelIntent.GoBack) }, lastPage)

                reelDesign != null -> ReelPage(
                    reelDesign = reelDesign,
                    showsBack = showsBack,
                    widgetKinds = state.widgetKinds,
                    pageActions = pageActions,
                    onIntent = { intent ->
                        showThisPage()
                        onIntent(intent)
                    },
                    onSaveClick = {
                        showThisPage()
                        onSaveClick(reelDesign.design)
                    },
                )

                id in state.designs -> NotFoundPage(showsBack, pageActions, onBack = { onIntent(ReelIntent.GoBack) })
            }
        }
    }
}

@Composable
private fun rememberPagerAt(state: ReelUiState, onIntent: (ReelIntent) -> Unit): PagerState {
    val pageCount by rememberUpdatedState(state.pageCount)
    val keptId by rememberUpdatedState(state.keptId)
    val currentOnIntent by rememberUpdatedState(onIntent)
    val pagerState = remember { PagerState(currentPage = state.shown) { pageCount } }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.drop(1).collect {
            currentOnIntent(ReelIntent.Show(it, from = keptId))
        }
    }
    LaunchedEffect(pagerState, state.shown, state.keptId) {
        if (pagerState.settledPage != state.shown) pagerState.scrollToPage(state.shown)
    }
    return pagerState
}

@Composable
private fun pageActions(page: Int, lastPage: Int, moveBy: (Int) -> Unit): List<CustomAccessibilityAction> {
    val next = stringResource(Res.string.detail_next_design)
    val previous = stringResource(Res.string.detail_previous_design)
    return listOfNotNull(
        pageAction(next) { moveBy(1) }.takeIf { page < lastPage },
        pageAction(previous) { moveBy(-1) }.takeIf { page > 0 },
    )
}

private fun pageAction(label: String, onMove: () -> Unit) = CustomAccessibilityAction(label) {
    onMove()
    true
}

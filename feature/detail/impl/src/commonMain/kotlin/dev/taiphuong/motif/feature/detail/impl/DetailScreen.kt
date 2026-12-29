package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.ui.RemoveFromSavedDialog
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.feature.detail.impl.DetailAction.DismissMessage
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetTemplateLocked
import dev.taiphuong.motif.feature.detail.impl.DetailAction.Shuffle
import dev.taiphuong.motif.feature.detail.impl.DetailAction.TogglePhrase
import dev.taiphuong.motif.feature.detail.impl.DetailAction.ToggleSave
import dev.taiphuong.motif.feature.detail.impl.component.DetailMessageSnackbar
import dev.taiphuong.motif.feature.detail.impl.component.DetailTopBar
import dev.taiphuong.motif.feature.detail.impl.component.LowWindowHeight
import dev.taiphuong.motif.feature.detail.impl.component.RoomForShuffleButton
import dev.taiphuong.motif.feature.detail.impl.component.ShuffleButton
import dev.taiphuong.motif.feature.detail.impl.component.isKeyboardOpen
import dev.taiphuong.motif.feature.detail.impl.component.isKeyboardOpenInLowWindow
import dev.taiphuong.motif.feature.detail.impl.component.panel.ControlPanels
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelCard
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelGap
import dev.taiphuong.motif.feature.detail.impl.component.panel.TemplatePanel
import dev.taiphuong.motif.feature.detail.impl.component.prompt.PromptPanel
import dev.taiphuong.motif.feature.detail.impl.component.stage.ContentFold
import dev.taiphuong.motif.feature.detail.impl.component.stage.SizeButtons
import dev.taiphuong.motif.feature.detail.impl.component.stage.Stage
import dev.taiphuong.motif.feature.detail.impl.component.stage.StageAndPanels
import dev.taiphuong.motif.feature.detail.impl.component.stage.asFoldOf
import dev.taiphuong.motif.feature.detail.impl.component.stage.belowFold
import dev.taiphuong.motif.feature.detail.impl.component.stage.panelsEnter
import dev.taiphuong.motif.feature.detail.impl.component.stage.panelsExit
import dev.taiphuong.motif.feature.detail.impl.component.stage.placeInWindow
import org.jetbrains.compose.resources.stringResource

private val ScreenPadding = 16.dp
private val VerticalPaddingAboveKeyboard = 8.dp

@Composable
internal fun DetailScreen(
    state: DetailUiState,
    onAction: (DetailAction) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    tabletopFold: Rect? = null,
) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.isExpanded && lifecycleState.isAtLeast(Lifecycle.State.STARTED),
        onBackCompleted = { onAction(SetExpanded(false)) },
    )
    var asksToUnsave by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    DetailMessageSnackbar(state.message, snackbarHostState, onMessageDismiss = { onAction(DismissMessage) })
    val hasLittleHeight = isKeyboardOpenInLowWindow()
    val verticalPadding = if (hasLittleHeight) VerticalPaddingAboveKeyboard else ScreenPadding
    Scaffold(
        modifier = modifier,
        topBar = {
            if (!hasLittleHeight) {
                DetailTopBar(
                    state = state,
                    onAction = onAction,
                    onSaveClick = { if (state.collectionsToLeave > 0) asksToUnsave = true else onAction(ToggleSave) },
                    onBack = onBack,
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (state.recipe != null && !isKeyboardOpen()) {
                ShuffleButton(onClick = { onAction(Shuffle) })
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { barPadding ->
        val screenPadding = PaddingValues(horizontal = ScreenPadding, vertical = verticalPadding)
        DetailContent(state, onAction, contentPadding = barPadding + screenPadding, tabletopFold)
    }
    if (asksToUnsave && state.collectionsToLeave > 0) {
        RemoveFromSavedDialog(
            collectionCount = state.collectionsToLeave,
            onConfirm = {
                asksToUnsave = false
                onAction(ToggleSave)
            },
            onDismiss = { asksToUnsave = false },
        )
    }
}

@Composable
private fun DetailContent(
    state: DetailUiState,
    onAction: (DetailAction) -> Unit,
    contentPadding: PaddingValues,
    tabletopFold: Rect?,
) {
    var contentPlace by remember { mutableStateOf(Rect.Zero) }
    val contentFold by remember(tabletopFold) { derivedStateOf { tabletopFold?.asFoldOf(contentPlace) } }
    val fold = if (isKeyboardOpen()) null else contentFold
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isSideBySide = maxWidth >= 600.dp || maxHeight < LowWindowHeight
        val stageHeight = maxOf(maxHeight * 0.45f, 240.dp)
        val panelWidth = minOf((maxWidth - ScreenPadding * 2 - PanelGap) / 2, 480.dp)
        val sizesWidth = maxWidth - contentPadding.horizontal() - PanelGap - panelWidth
        val panelScroll = rememberScrollState()
        var openColor by rememberSaveable { mutableStateOf<String?>(null) }
        val panels: @Composable (Modifier) -> Unit = { panelModifier ->
            Panels(state, openColor, { openColor = it }, onAction, panelModifier.verticalScroll(panelScroll))
        }
        val contentModifier = Modifier
            .padding(contentPadding)
            .onGloballyPositioned { contentPlace = it.placeInWindow() }
        when {
            state.isLoading -> Unit

            state.recipe == null -> NotFound(contentModifier)

            isSideBySide -> SideBySide(
                state,
                state.recipe,
                onAction,
                panels,
                panelWidth,
                sizesWidth,
                fold,
                contentModifier,
            )

            else -> Stacked(state, state.recipe, onAction, panels, stageHeight, fold, contentModifier)
        }
    }
}

@Composable
private fun SideBySide(
    state: DetailUiState,
    recipe: Recipe,
    onAction: (DetailAction) -> Unit,
    panels: @Composable (Modifier) -> Unit,
    panelWidth: Dp,
    sizesWidth: Dp,
    fold: ContentFold?,
    modifier: Modifier = Modifier,
) {
    StageAndPanels(
        fold = fold,
        stage = {
            Column {
                Stage(recipe, state.size, state.highlightedToken, Modifier.fillMaxWidth().weight(1f))
                if (!isKeyboardOpenInLowWindow()) {
                    SizeButtons(
                        selectedSize = state.size,
                        onSizeSelect = { onAction(SelectSize(it)) },
                        modifier = if (state.isExpanded) Modifier.width(sizesWidth) else Modifier,
                    )
                }
            }
        },
        panels = {
            AnimatedVisibility(visible = !state.isExpanded, enter = panelsEnter(fold), exit = panelsExit(fold)) {
                val besideStage = Modifier.padding(start = PanelGap).width(panelWidth)
                panels(if (fold == null) besideStage else Modifier.belowFold(fold))
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun Stacked(
    state: DetailUiState,
    recipe: Recipe,
    onAction: (DetailAction) -> Unit,
    panels: @Composable (Modifier) -> Unit,
    stageHeight: Dp,
    fold: ContentFold?,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val panelHeight = when {
        isKeyboardOpen() -> Modifier.fillMaxHeight(0.5f)
        fold != null -> Modifier.belowFold(fold)
        else -> Modifier.heightWithout(stageHeight)
    }
    Column(modifier = modifier) {
        Stage(recipe, state.size, state.highlightedToken, Modifier.fillMaxWidth().weight(1f))
        SizeButtons(state.size, onSizeSelect = { onAction(SelectSize(it)) })
        AnimatedVisibility(
            visible = !state.isExpanded,
            enter = expandVertically(motion, expandFrom = Alignment.Top),
            exit = shrinkVertically(motion, shrinkTowards = Alignment.Top),
        ) {
            panels(panelHeight)
        }
        AnimatedVisibility(
            visible = state.isExpanded,
            enter = expandVertically(motion, expandFrom = Alignment.Top),
            exit = shrinkVertically(motion, shrinkTowards = Alignment.Top),
        ) {
            Spacer(Modifier.height(RoomForShuffleButton))
        }
    }
}

@Composable
private fun PaddingValues.horizontal(): Dp {
    val direction = LocalLayoutDirection.current
    return calculateStartPadding(direction) + calculateEndPadding(direction)
}

private fun Modifier.heightWithout(stageHeight: Dp): Modifier = layout { measurable, constraints ->
    val height = (constraints.maxHeight - stageHeight.roundToPx()).coerceAtLeast(0)
    val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
    layout(placeable.width, height) { placeable.place(0, 0) }
}

@Composable
private fun Panels(
    state: DetailUiState,
    openColor: String?,
    onOpenColorChange: (String?) -> Unit,
    onAction: (DetailAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(bottom = RoomForShuffleButton),
        verticalArrangement = Arrangement.spacedBy(PanelGap),
    ) {
        if (state.manifest != null) {
            TemplatePanel(
                component = state.manifest.component,
                isLocked = state.isTemplateLocked,
                onLockedChange = { onAction(SetTemplateLocked(it)) },
            )
        }
        if (state.prompt != null) {
            PromptPanel(
                prompt = state.prompt,
                highlightedToken = state.highlightedToken,
                includeScreenSizes = state.includeScreenSizes,
                onPhraseClick = { onAction(TogglePhrase(it)) },
                onIncludeScreenSizesChange = { onAction(SetIncludeScreenSizes(it)) },
            )
        }
        ControlPanels(state, openColor, onOpenColorChange, onAction)
    }
}

@Composable
private fun NotFound(modifier: Modifier = Modifier) {
    PanelCard(modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Sticker(StickerShape.GHOST, MaterialTheme.colorScheme.primaryContainer, Modifier.size(96.dp))
            Text(
                text = stringResource(Res.string.detail_not_found),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

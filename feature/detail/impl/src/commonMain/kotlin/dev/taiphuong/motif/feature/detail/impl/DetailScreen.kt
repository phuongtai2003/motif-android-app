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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.taiphuong.motif.core.designsystem.component.MessageHost
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.designsystem.isKeyboardOpen
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.ui.RemoveFromSavedDialog
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.DiscardChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.GoBack
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.KeepChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectPromptView
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLook
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLooksLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTemplateLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Shuffle
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.StayWithChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.TogglePhrase
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ToggleSave
import dev.taiphuong.motif.feature.detail.impl.component.DetailTopBar
import dev.taiphuong.motif.feature.detail.impl.component.KeepChangesDialog
import dev.taiphuong.motif.feature.detail.impl.component.LowWindowHeight
import dev.taiphuong.motif.feature.detail.impl.component.NotFound
import dev.taiphuong.motif.feature.detail.impl.component.RoomForShuffleButton
import dev.taiphuong.motif.feature.detail.impl.component.ShuffleButton
import dev.taiphuong.motif.feature.detail.impl.component.WaitingPanels
import dev.taiphuong.motif.feature.detail.impl.component.color.OpenColor
import dev.taiphuong.motif.feature.detail.impl.component.color.OpenColorSaver
import dev.taiphuong.motif.feature.detail.impl.component.isKeyboardOpenInLowWindow
import dev.taiphuong.motif.feature.detail.impl.component.panel.BlocksPanel
import dev.taiphuong.motif.feature.detail.impl.component.panel.ControlPanels
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelGap
import dev.taiphuong.motif.feature.detail.impl.component.panel.TemplatePanel
import dev.taiphuong.motif.feature.detail.impl.component.prompt.PromptPanel
import dev.taiphuong.motif.feature.detail.impl.component.remix.RemixPanel
import dev.taiphuong.motif.feature.detail.impl.component.stage.ContentFold
import dev.taiphuong.motif.feature.detail.impl.component.stage.SizeButtons
import dev.taiphuong.motif.feature.detail.impl.component.stage.Stage
import dev.taiphuong.motif.feature.detail.impl.component.stage.StageAndPanels
import dev.taiphuong.motif.feature.detail.impl.component.stage.asFoldOf
import dev.taiphuong.motif.feature.detail.impl.component.stage.belowFold
import dev.taiphuong.motif.feature.detail.impl.component.stage.panelsEnter
import dev.taiphuong.motif.feature.detail.impl.component.stage.panelsExit
import dev.taiphuong.motif.feature.detail.impl.component.stage.placeInWindow
import dev.taiphuong.motif.feature.detail.impl.component.stage.tabletopFold
import dev.taiphuong.motif.feature.detail.impl.detail_could_not_save
import dev.taiphuong.motif.feature.detail.impl.detail_everything_locked
import dev.taiphuong.motif.feature.detail.impl.detail_removed_from_saved
import dev.taiphuong.motif.feature.detail.impl.detail_saved
import dev.taiphuong.motif.feature.detail.impl.detail_saved_as_new
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val ScreenPadding = 16.dp
private val VerticalPaddingAboveKeyboard = 8.dp

@Composable
internal fun DetailScreen(
    viewModel: DetailViewModel,
    onNavigate: (NavKey) -> Unit,
    onGoBack: () -> Unit,
    onLeaveMissingDesign: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = (state.isExpanded || state.isChanged || state.remix.isWorking) &&
            lifecycleState.isAtLeast(Lifecycle.State.STARTED),
        onBackCompleted = { viewModel.onIntent(if (state.isExpanded) SetExpanded(false) else GoBack) },
    )
    val snackbarHostState = remember { SnackbarHostState() }
    DetailEffects(viewModel.effects, snackbarHostState, onNavigate, onGoBack, onLeaveMissingDesign)
    DetailContent(
        state = state,
        snackbarHostState = snackbarHostState,
        tabletopFold = tabletopFold(),
        onIntent = viewModel::onIntent,
    )
}

@Composable
private fun DetailEffects(
    effects: Flow<DetailEffect>,
    snackbarHostState: SnackbarHostState,
    onNavigate: (NavKey) -> Unit,
    onGoBack: () -> Unit,
    onLeaveMissingDesign: () -> Unit,
) {
    val messageTexts = DetailMessage.entries.associateWith { stringResource(it.text) }
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(effects) { effect ->
        when (effect) {
            is DetailEffect.ShowMessage ->
                snackbarScope.showMessage(snackbarHostState, messageTexts.getValue(effect.message))

            is DetailEffect.Navigate -> onNavigate(effect.key)

            DetailEffect.GoBack -> onGoBack()

            DetailEffect.LeaveMissingDesign -> onLeaveMissingDesign()
        }
    }
}

private val DetailMessage.text: StringResource
    get() = when (this) {
        DetailMessage.SAVED -> Res.string.detail_saved
        DetailMessage.SAVED_AS_NEW -> Res.string.detail_saved_as_new
        DetailMessage.REMOVED_FROM_SAVED -> Res.string.detail_removed_from_saved
        DetailMessage.COULD_NOT_SAVE -> Res.string.detail_could_not_save
        DetailMessage.EVERYTHING_LOCKED -> Res.string.detail_everything_locked
    }

@Composable
internal fun DetailContent(
    state: DetailUiState,
    snackbarHostState: SnackbarHostState,
    tabletopFold: Rect?,
    onIntent: (DetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var asksToUnsave by rememberSaveable { mutableStateOf(false) }
    val hasLittleHeight = isKeyboardOpenInLowWindow()
    val verticalPadding = if (hasLittleHeight) VerticalPaddingAboveKeyboard else ScreenPadding
    Scaffold(
        modifier = modifier,
        topBar = {
            if (!hasLittleHeight) {
                DetailTopBar(
                    state = state,
                    onIntent = onIntent,
                    onSaveClick = { if (state.collectionsToLeave > 0) asksToUnsave = true else onIntent(ToggleSave) },
                    onBack = { onIntent(GoBack) },
                )
            }
        },
        snackbarHost = { MessageHost(snackbarHostState) },
        floatingActionButton = {
            if (state.recipe != null && !isKeyboardOpen()) {
                ShuffleButton(onClick = { onIntent(Shuffle) }, enabled = !state.remix.isWorking)
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { barPadding ->
        val screenPadding = PaddingValues(horizontal = ScreenPadding, vertical = verticalPadding)
        DesignAndPanels(state, onIntent, contentPadding = barPadding + screenPadding, tabletopFold)
    }
    if (state.asksBefore != null) {
        KeepChangesDialog(
            onSaveAsNew = { onIntent(KeepChanges) },
            onDiscard = { onIntent(DiscardChanges) },
            onDismiss = { onIntent(StayWithChanges) },
        )
    }
    if (asksToUnsave && state.collectionsToLeave > 0) {
        RemoveFromSavedDialog(
            collectionCount = state.collectionsToLeave,
            onConfirm = {
                asksToUnsave = false
                onIntent(ToggleSave)
            },
            onDismiss = { asksToUnsave = false },
        )
    }
}

@Composable
private fun DesignAndPanels(
    state: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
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
        var openColor by rememberSaveable(stateSaver = OpenColorSaver) { mutableStateOf<OpenColor?>(null) }
        val panels: @Composable (Modifier) -> Unit = { panelModifier ->
            Panels(state, openColor, { change ->
                openColor = change(openColor)
            }, onIntent, panelModifier.verticalScroll(panelScroll))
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
                onIntent,
                panels,
                panelWidth,
                sizesWidth,
                fold,
                contentModifier,
            )

            else -> Stacked(state, state.recipe, onIntent, panels, stageHeight, fold, contentModifier)
        }
    }
}

@Composable
private fun SideBySide(
    state: DetailUiState,
    recipe: Recipe,
    onIntent: (DetailIntent) -> Unit,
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
                if (recipe.blocks?.widget == null && !isKeyboardOpenInLowWindow()) {
                    SizeButtons(
                        selectedSize = state.size,
                        onSizeSelect = { onIntent(SelectSize(it)) },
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
    onIntent: (DetailIntent) -> Unit,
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
        if (recipe.blocks?.widget == null) {
            SizeButtons(state.size, onSizeSelect = { onIntent(SelectSize(it)) })
        } else {
            Spacer(Modifier.height(PanelGap))
        }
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
    openColor: OpenColor?,
    onOpenColorChange: ((OpenColor?) -> OpenColor?) -> Unit,
    onIntent: (DetailIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(bottom = RoomForShuffleButton),
        verticalArrangement = Arrangement.spacedBy(PanelGap),
    ) {
        RemixPanel(state.versions, state.design?.id, state.remix, onIntent)
        WaitingPanels(isWaiting = state.remix.isWorking) {
            Column(verticalArrangement = Arrangement.spacedBy(PanelGap)) {
                val blocks = state.recipe?.blocks
                if (blocks != null) {
                    BlocksPanel(
                        blocks = blocks,
                        isLocked = state.areLooksLocked,
                        onLockedChange = { onIntent(SetLooksLocked(it)) },
                        onLookSelect = { onIntent(SetLook(it)) },
                    )
                } else if (state.manifest != null) {
                    TemplatePanel(
                        component = state.manifest.component,
                        isLocked = state.isTemplateLocked,
                        onLockedChange = { onIntent(SetTemplateLocked(it)) },
                    )
                }
                if (state.prompt != null && state.recipe != null) {
                    PromptPanel(
                        prompt = state.prompt,
                        recipe = state.recipe,
                        vague = state.vague,
                        otherDesigns = state.otherDesigns,
                        view = state.promptView,
                        highlightedToken = state.highlightedToken,
                        includeScreenSizes = state.includeScreenSizes,
                        onPhraseClick = { onIntent(TogglePhrase(it)) },
                        onIncludeScreenSizesChange = { onIntent(SetIncludeScreenSizes(it)) },
                        onViewChange = { onIntent(SelectPromptView(it)) },
                    )
                }
                ControlPanels(state, openColor, onOpenColorChange, onIntent)
            }
        }
    }
}

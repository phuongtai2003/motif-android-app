package dev.taiphuong.motif.feature.create.impl

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation3.runtime.NavKey
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.component.TitleBadge
import dev.taiphuong.motif.core.designsystem.isKeyboardOpen
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.feature.create.impl.component.DoneBanner
import dev.taiphuong.motif.feature.create.impl.component.Examples
import dev.taiphuong.motif.feature.create.impl.component.RequestBox
import dev.taiphuong.motif.feature.create.impl.component.RequestPanel
import dev.taiphuong.motif.feature.create.impl.component.WishTiles
import org.jetbrains.compose.resources.stringResource

private val HalvesMinWidth = 720.dp
private val LowHalvesMinWidth = 480.dp
private val LowHeight = 480.dp
private val HalvesMaxWidth = 1000.dp
private val ColumnMaxWidth = 600.dp
private val HalvesGap = 24.dp
private val ScreenPadding = 16.dp
private val PartGap = 12.dp

private data class CreateWindow(val width: Dp, val height: Dp, val isKeyboardOpen: Boolean) {
    val isLow: Boolean get() = height < LowHeight
    val showsHalves: Boolean get() = width >= if (isLow) LowHalvesMinWidth else HalvesMinWidth
    val showsOnlyRequestBox: Boolean get() = isLow && isKeyboardOpen
    val fillsHeight: Boolean get() = isLow && (showsHalves || isKeyboardOpen)
    val keepsPanelAtBottom: Boolean get() = isLow || !showsHalves
    val contentMaxWidth: Dp get() = if (showsHalves) HalvesMaxWidth else ColumnMaxWidth
}

@Composable
internal fun CreateScreen(
    viewModel: CreateViewModel,
    onShowDetail: (DesignId) -> Unit,
    onNavigate: (NavKey) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is CreateEffect.ShowDetail -> onShowDetail(effect.id)
            is CreateEffect.Navigate -> onNavigate(effect.key)
        }
    }
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = state.chooser != null && lifecycleState.isAtLeast(Lifecycle.State.STARTED),
        onBackCompleted = { viewModel.onIntent(CreateIntent.CloseChooser) },
    )
    CreateContent(state, viewModel::onIntent)
}

@Composable
internal fun CreateContent(state: CreateUiState, onIntent: (CreateIntent) -> Unit, modifier: Modifier = Modifier) {
    val isKeyboardOpen = isKeyboardOpen()
    val hadTitleFocus = rememberSaveable(state.chooser) { mutableStateOf(false) }
    BoxWithConstraints(if (isKeyboardOpen) modifier.leavesTextBoxWithTap() else modifier) {
        val window = CreateWindow(maxWidth, maxHeight, isKeyboardOpen)
        ColorClouds(Modifier.matchParentSize())
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { insets ->
            CreateParts(
                state = state,
                window = window,
                hadTitleFocus = hadTitleFocus,
                onIntent = onIntent,
                modifier = Modifier
                    .padding(insets)
                    .fillMaxSize()
                    .wrapContentWidth()
                    .widthIn(max = window.contentMaxWidth + ScreenPadding * 2)
                    .padding(horizontal = ScreenPadding),
            )
        }
    }
}

@Composable
private fun CreateParts(
    state: CreateUiState,
    window: CreateWindow,
    hadTitleFocus: MutableState<Boolean>,
    onIntent: (CreateIntent) -> Unit,
    modifier: Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(HalvesGap)) {
        Scaffold(
            modifier = Modifier.weight(1f),
            bottomBar = {
                if (!window.isKeyboardOpen && window.keepsPanelAtBottom) {
                    RequestPanel(state, onIntent, Modifier.padding(bottom = PartGap))
                }
            },
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets(0),
        ) { panelPadding ->
            RequestParts(
                state,
                window,
                hadTitleFocus,
                onIntent,
                Modifier.fillWithScroll(state.chooser).padding(panelPadding),
            )
        }
        if (window.showsHalves && !window.showsOnlyRequestBox) {
            WishTiles(
                state = state,
                isOneRow = window.isKeyboardOpen,
                hadTitleFocus = hadTitleFocus,
                onIntent = onIntent,
                modifier = Modifier.weight(1f).fillWithScroll(state.chooser).padding(vertical = PartGap),
            )
        }
    }
}

@Composable
private fun RequestParts(
    state: CreateUiState,
    window: CreateWindow,
    hadTitleFocus: MutableState<Boolean>,
    onIntent: (CreateIntent) -> Unit,
    modifier: Modifier,
) {
    Column(modifier = modifier.padding(vertical = PartGap), verticalArrangement = Arrangement.spacedBy(PartGap)) {
        if (!window.showsOnlyRequestBox) TitleBadge(stringResource(Res.string.create_title))
        Column(if (window.fillsHeight) Modifier.weight(1f) else Modifier) {
            RequestBox(
                state = state,
                fillsHeight = window.fillsHeight,
                isKeyboardOpen = window.isKeyboardOpen,
                onIntent = onIntent,
                modifier = if (window.fillsHeight) Modifier.weight(1f) else Modifier,
            )
            if (window.showsHalves && !window.isKeyboardOpen) DoneBanner(state, onIntent)
        }
        if (!window.isKeyboardOpen && !window.keepsPanelAtBottom) RequestPanel(state, onIntent)
        if (!window.showsHalves && !window.showsOnlyRequestBox) {
            WishTiles(
                state = state,
                isOneRow = window.isKeyboardOpen,
                hadTitleFocus = hadTitleFocus,
                onIntent = onIntent,
                modifier = Modifier.weight(1f, fill = false),
                banner = { onBannerIntent -> DoneBanner(state.copy(openTile = null), onBannerIntent) },
            )
        }
        if (state.showsExamples && !window.isKeyboardOpen) Examples(state.canArrange, onIntent)
    }
}

@Composable
private fun Modifier.leavesTextBoxWithTap(): Modifier {
    val focusManager = LocalFocusManager.current
    return pointerInput(focusManager) { detectTapGestures { focusManager.clearFocus() } }
}

@Composable
private fun Modifier.fillWithScroll(chooser: Wish?): Modifier =
    fillMaxHeight().verticalScroll(scrollThatComesBack(chooser)).height(IntrinsicSize.Max)

@Composable
private fun scrollThatComesBack(chooser: Wish?): ScrollState {
    val scroll = rememberScrollState()
    val scrollSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    var lastChooser by remember { mutableStateOf(chooser) }
    var placeBeforeChooser by rememberSaveable { mutableStateOf<Int?>(null) }
    val isOpened = lastChooser == null && chooser != null
    SideEffect { if (isOpened) placeBeforeChooser = scroll.value }
    LaunchedEffect(chooser) {
        val placeToShow = placeBeforeChooser.takeIf { lastChooser != null && chooser == null }
        lastChooser = chooser
        if (placeToShow != null) scroll.animateScrollTo(placeToShow, scrollSpec)
    }
    return scroll
}

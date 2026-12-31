package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.withoutDoubleTaps
import dev.taiphuong.motif.feature.create.impl.CreateIntent
import dev.taiphuong.motif.feature.create.impl.CreateRequest
import dev.taiphuong.motif.feature.create.impl.CreateUiState
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.Wish
import dev.taiphuong.motif.feature.create.impl.create_finds
import dev.taiphuong.motif.feature.create.impl.create_found
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val UNUSABLE_OPACITY = 0.45f
private const val POP_IN_MILLIS = 80
private const val COLUMNS = 2
private const val SMALLEST_CHOOSER = 0.5f
private val TileGap = 10.dp
private val HighestTile = 188.dp

@Composable
internal fun WishTiles(
    state: CreateUiState,
    isOneRow: Boolean,
    hadTitleFocus: MutableState<Boolean>,
    onIntent: (CreateIntent) -> Unit,
    modifier: Modifier = Modifier,
    banner: @Composable (onIntent: (CreateIntent) -> Unit) -> Unit = {},
) {
    val tileFocus = remember { Wish.entries.associateWith { FocusRequester() } }
    val restingHeight = remember { mutableStateOf<Int?>(null) }
    if (isOneRow) {
        LabelAndTiles(state, isOneRow = true, tileFocus, onIntent, modifier)
    } else {
        TilesOrChooser(state, tileFocus, restingHeight, hadTitleFocus, onIntent, modifier, banner)
    }
}

@Composable
private fun TilesOrChooser(
    state: CreateUiState,
    tileFocus: Map<Wish, FocusRequester>,
    restingHeight: MutableState<Int?>,
    hadTitleFocus: MutableState<Boolean>,
    onIntent: (CreateIntent) -> Unit,
    modifier: Modifier,
    banner: @Composable (onIntent: (CreateIntent) -> Unit) -> Unit,
) {
    val isDismissed = state.doneRequest?.isDismissed == true
    val onSingleTapIntent = withoutDoubleTaps(state.chooser to isDismissed, onIntent)
    var hasChooserFocus by remember { mutableStateOf(false) }
    var lastChooser by remember { mutableStateOf(state.chooser) }
    LaunchedEffect(state.chooser) {
        val closedChooser = lastChooser.takeIf { state.chooser == null && state.canChangeTiles && hasChooserFocus }
        closedChooser?.let { tileFocus.getValue(it).requestFocus() }
        lastChooser = state.chooser
    }
    val chooserChange = updateTransition(state.chooser)
    val isResting = chooserChange.currentState == chooserChange.targetState
    chooserChange.AnimatedContent(
        modifier = modifier,
        transitionSpec = growFromTile(),
    ) { chooser ->
        val found = state.request?.found
        if (chooser == null) {
            Column {
                LabelAndTiles(
                    state = state,
                    isOneRow = false,
                    tileFocus = tileFocus,
                    onIntent = onSingleTapIntent,
                    modifier = if (isResting) {
                        Modifier.weight(1f, fill = false).onSizeChanged { restingHeight.value = it.height }
                    } else {
                        Modifier.height(restingHeight.value)
                    },
                )
                banner(onSingleTapIntent)
            }
        } else if (found != null) {
            Chooser(
                wish = chooser,
                found = found,
                canArrange = state.canArrange,
                hadTitleFocus = hadTitleFocus,
                onIntent = onSingleTapIntent,
                modifier = Modifier.wrapContentHeight(Alignment.Top).onFocusChanged { hasChooserFocus = it.hasFocus },
            )
        }
    }
}

@Composable
private fun Modifier.height(pixels: Int?): Modifier =
    if (pixels == null) this else height(with(LocalDensity.current) { pixels.toDp() })

@Composable
private fun growFromTile(): AnimatedContentTransitionScope<Wish?>.() -> ContentTransform {
    val scale = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return {
        val opened = targetState
        val closed = initialState
        when {
            opened != null -> ContentTransform(
                targetContentEnter = scaleIn(scale, SMALLEST_CHOOSER, opened.corner(isRtl)) + fadeIn(fade),
                initialContentExit = fadeOut(fade),
                targetContentZIndex = 1f,
                sizeTransform = null,
            )

            closed != null -> ContentTransform(
                targetContentEnter = fadeIn(fade),
                initialContentExit = scaleOut(scale, SMALLEST_CHOOSER, closed.corner(isRtl)) + fadeOut(fade),
                sizeTransform = null,
            )

            else -> EnterTransition.None togetherWith ExitTransition.None
        }
    }
}

private fun Wish.corner(isRtl: Boolean): TransformOrigin {
    val isInFirstColumn = ordinal % COLUMNS == 0
    return TransformOrigin(
        pivotFractionX = if (isInFirstColumn == isRtl) 1f else 0f,
        pivotFractionY = if (ordinal < COLUMNS) 0f else 1f,
    )
}

@Composable
private fun LabelAndTiles(
    state: CreateUiState,
    isOneRow: Boolean,
    tileFocus: Map<Wish, FocusRequester>,
    onIntent: (CreateIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val request = state.request.takeUnless { state.needsModel }
    val isUnusable = state.needsModel || (request != null && state.shownRequest == null)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(if (request?.found == null) Res.string.create_finds else Res.string.create_found),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 4.dp),
        )
        EqualGrid(
            columns = if (isOneRow) Wish.entries.size else COLUMNS,
            gap = TileGap,
            modifier = Modifier.weight(1f, fill = false).alpha(if (isUnusable) UNUSABLE_OPACITY else 1f),
            stretchedCell = if (isOneRow) 0.dp else HighestTile,
        ) {
            val isReading = request is CreateRequest.Reading
            Wish.entries.forEachIndexed { index, wish ->
                WishTile(
                    wish = wish,
                    look = tileLook(wish, request?.found, state.canArrange, isReading),
                    isSmall = isOneRow,
                    focusRequester = tileFocus.getValue(wish),
                    onChange = {
                        onIntent(CreateIntent.OpenChooser(wish))
                    }.takeIf { state.canChangeTiles && !isOneRow },
                    modifier = Modifier.popInAfter(isReading, index),
                )
            }
        }
    }
}

@Composable
private fun Modifier.popInAfter(isReading: Boolean, index: Int): Modifier {
    val pop = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val scale = remember { Animatable(1f) }
    LaunchedEffect(isReading) {
        if (isReading) {
            scale.snapTo(0f)
        } else {
            val animationScale = currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f
            if (scale.value < 1f) delay((index * POP_IN_MILLIS * animationScale).toLong())
            scale.animateTo(1f, pop)
        }
    }
    return graphicsLayer {
        val shownScale = if (isReading) 1f else scale.value
        scaleX = shownScale
        scaleY = shownScale
    }
}

package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateBounds
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.feature.create.impl.CreateProblem
import dev.taiphuong.motif.feature.create.impl.CreateRequest
import dev.taiphuong.motif.feature.create.impl.CreateUiState
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.create_finds
import dev.taiphuong.motif.feature.create.impl.create_found
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val UNUSABLE_OPACITY = 0.45f
private const val POP_IN_MILLIS = 80
private const val COLUMNS = 2
private val TileGap = 10.dp
private val HighestTile = 188.dp

@Composable
internal fun WishTiles(state: CreateUiState, isOneRow: Boolean, modifier: Modifier = Modifier) {
    val request = state.request.takeUnless { state.needsModel }
    val isUnusable = state.needsModel || (request != null && state.shownRequest == null)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(if (request?.found == null) Res.string.create_finds else Res.string.create_found),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 4.dp),
        )
        Box(Modifier.weight(1f, fill = false).alpha(if (isUnusable) UNUSABLE_OPACITY else 1f)) {
            FourTiles(request, isOneRow)
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun FourTiles(request: CreateRequest?, isOneRow: Boolean) {
    val isReading = request is CreateRequest.Reading
    val hasNoTemplate = request is CreateRequest.Failed && request.problem is CreateProblem.NoTemplate
    val slide = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    LookaheadScope {
        TileGrid(columns = if (isOneRow) Wish.entries.size else COLUMNS) {
            Wish.entries.forEachIndexed { index, wish ->
                WishTile(
                    wish = wish,
                    look = tileLook(wish, request?.found, isReading, hasNoTemplate),
                    isSmall = isOneRow,
                    modifier = Modifier
                        .animateBounds(this@LookaheadScope, boundsTransform = { _, _ -> slide })
                        .popInAfter(isReading, index),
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

@Composable
private fun TileGrid(columns: Int, content: @Composable () -> Unit) {
    Layout(content) { tiles, constraints ->
        val gap = TileGap.roundToPx()
        val rows = (tiles.size + columns - 1) / columns
        val width = (constraints.maxWidth - gap * (columns - 1)) / columns
        val neededHeight = tiles.maxOf { it.maxIntrinsicHeight(width) }
        val freeHeight = if (constraints.hasBoundedHeight) (constraints.maxHeight - gap * (rows - 1)) / rows else 0
        val stretchedHeight = if (rows == 1) 0 else minOf(freeHeight, HighestTile.roundToPx())
        val height = maxOf(neededHeight, stretchedHeight)
        val placeables = tiles.map { it.measure(Constraints.fixed(width, height)) }
        layout(constraints.maxWidth, height * rows + gap * (rows - 1)) {
            placeables.forEachIndexed { index, tile ->
                tile.placeRelative((width + gap) * (index % columns), (height + gap) * (index / columns))
            }
        }
    }
}

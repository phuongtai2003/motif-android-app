package dev.taiphuong.motif.feature.detail.impl.component.stage

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import kotlin.math.roundToInt

internal data class ContentFold(val height: Int, val heightBelow: Int)

internal fun Rect.asFoldOf(content: Rect): ContentFold? {
    val crossesContent = top > content.top && bottom < content.bottom && left < content.right && right > content.left
    if (!crossesContent) return null
    return ContentFold(height = height.roundToInt(), heightBelow = (content.bottom - bottom).roundToInt())
}

internal fun LayoutCoordinates.placeInWindow(): Rect = Rect(positionInWindow(), size.toSize())

internal fun Modifier.belowFold(fold: ContentFold): Modifier = layout { measurable, constraints ->
    val panels = measurable.measure(constraints.copy(minHeight = fold.heightBelow, maxHeight = fold.heightBelow))
    layout(panels.width, fold.height + fold.heightBelow) { panels.place(0, fold.height) }
}

@Composable
internal fun StageAndPanels(
    fold: ContentFold?,
    stage: @Composable () -> Unit,
    panels: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        contents = listOf(stage, panels),
        modifier = modifier,
        measurePolicy = if (fold == null) PanelsBesideStage else PanelsBelowStage,
    )
}

@Composable
internal fun panelsEnter(fold: ContentFold?): EnterTransition {
    val motion = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    return if (fold == null) expandHorizontally(motion, Alignment.Start) else expandVertically(motion, Alignment.Top)
}

@Composable
internal fun panelsExit(fold: ContentFold?): ExitTransition {
    val motion = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    return if (fold == null) shrinkHorizontally(motion, Alignment.Start) else shrinkVertically(motion, Alignment.Top)
}

private val PanelsBesideStage = MultiContentMeasurePolicy { (stage, panels), constraints ->
    val placedPanels = panels.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
    val stageWidth = constraints.maxWidth - placedPanels.sumOf { it.width }
    val placedStage = stage.single().measure(Constraints.fixed(stageWidth, constraints.maxHeight))
    layout(constraints.maxWidth, constraints.maxHeight) {
        placedStage.place(0, 0)
        placedPanels.forEach { it.place(stageWidth, 0) }
    }
}

private val PanelsBelowStage = MultiContentMeasurePolicy { (stage, panels), constraints ->
    val placedPanels = panels.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
    val stageHeight = constraints.maxHeight - placedPanels.sumOf { it.height }
    val placedStage = stage.single().measure(Constraints.fixed(constraints.maxWidth, stageHeight))
    layout(constraints.maxWidth, constraints.maxHeight) {
        placedStage.place(0, 0)
        placedPanels.forEach { it.place(0, stageHeight) }
    }
}

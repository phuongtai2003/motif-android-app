package dev.taiphuong.motif.feature.feed.impl

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.unit.dp
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val MinimumTouchTarget = 48.dp

internal fun ComposeContentTestRule.assertControlsHaveRoomForAFinger() {
    val minimum = with(density) { MinimumTouchTarget.toPx() }
    val controls = onAllNodes(hasClickAction()).fetchSemanticsNodes()
    val tooSmall = controls.map { it.touchBoundsInRoot }.filter { it.width < minimum || it.height < minimum }
    val overlapping = controls.filter { control -> controls.any { it.sharesTouchTargetWith(control) } }

    assertTrue(controls.isNotEmpty())
    assertEquals(emptyList(), tooSmall, "Smaller than 48 dp")
    assertEquals(emptyList(), overlapping.map { it.touchBoundsInRoot }, "Shares its touch target with another control")
}

private fun SemanticsNode.sharesTouchTargetWith(other: SemanticsNode): Boolean =
    id != other.id &&
        touchBoundsInRoot.overlaps(other.touchBoundsInRoot) &&
        !isSaveButtonInside(other) &&
        !other.isSaveButtonInside(this)

private fun SemanticsNode.isSaveButtonInside(cell: SemanticsNode): Boolean =
    config.getOrNull(SemanticsProperties.ContentDescription) == listOf("Save") &&
        parent?.id == cell.id &&
        cell.touchBoundsInRoot.contains(touchBoundsInRoot)

private fun Rect.contains(other: Rect): Boolean = intersect(other) == other

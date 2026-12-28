package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.unit.dp
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val MinimumTouchTarget = 48.dp

internal fun ComposeContentTestRule.assertControlsHaveRoomForAFinger(controls: SemanticsMatcher = hasClickAction()) {
    val minimum = with(density) { MinimumTouchTarget.toPx() }
    val targets = onAllNodes(controls).fetchSemanticsNodes().map { it.touchBoundsInRoot }
    val tooSmall = targets.filter { it.width < minimum || it.height < minimum }
    val overlapping = targets.filter { target -> targets.any { it !== target && it.overlaps(target) } }

    assertTrue(targets.isNotEmpty())
    assertEquals(emptyList(), tooSmall, "Smaller than 48 dp")
    assertEquals(emptyList(), overlapping, "Shares its touch target with another control")
}

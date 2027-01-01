package dev.taiphuong.motif.core.render.code

import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.Frame
import kotlin.math.roundToInt

private const val LARGEST_CIRCLE = 210f
private const val CIRCLE_BELOW_PANEL = 12f

internal class PanelCircles(val accentSize: Int?, val primarySize: Int?)

internal fun DesignTokens.isSeeThrough(): Boolean = surfaceAlpha < 1f

internal fun DesignTokens.isBlurred(): Boolean = isSeeThrough() && blur > 0.dp

internal fun BlockPage.circlesOf(panel: Frame): PanelCircles {
    val last = panels.last()
    val large = minOf(panels.first().height * 0.9f, LARGEST_CIRCLE)
    val roomAtTheBottom = last.y + last.height + CIRCLE_BELOW_PANEL - bottomOfBlockAbove(last)
    val small = minOf(large * 0.78f, roomAtTheBottom)
    return PanelCircles(
        accentSize = large.roundToInt().takeIf { panel == panels.first() },
        primarySize = small.roundToInt().takeIf { panel == last },
    )
}

private fun BlockPage.bottomOfBlockAbove(panel: Frame): Float = blocks
    .filter { !it.isOnPanel && it.frame.y < panel.y }
    .maxOfOrNull { it.frame.y + it.frame.height }
    ?: Float.NEGATIVE_INFINITY

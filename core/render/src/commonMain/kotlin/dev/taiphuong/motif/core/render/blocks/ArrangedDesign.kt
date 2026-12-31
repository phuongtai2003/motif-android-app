package dev.taiphuong.motif.core.render.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.glassBlur
import dev.taiphuong.motif.core.designsystem.glassSource
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.LocalDesignScale
import dev.taiphuong.motif.core.render.part
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.CountLines
import dev.taiphuong.motif.domain.design.blocks.Frame
import dev.taiphuong.motif.domain.design.blocks.placeBlocks
import kotlin.math.roundToInt

private const val LARGEST_CIRCLE = 210f
private const val CIRCLE_BESIDE_PANEL = 24f
private const val CIRCLE_BESIDE_BLOCKS = 12f

@Composable
internal fun ArrangedDesign(arrangement: BlockArrangement, tokens: DesignTokens) {
    CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.withFontOf(tokens)) {
        val countLines = rememberCountLines()
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val width = with(density) { constraints.maxWidth.toDp().value }
            val height = with(density) { constraints.maxHeight.toDp().value }
            if (width > 0 && height > 0) {
                val page = remember(arrangement, tokens.space, width, height, countLines) {
                    placeBlocks(arrangement, tokens.space.value.roundToInt(), width, height, countLines)
                }
                AtPageScale(page.scale) { Page(page, arrangement, tokens, countLines) }
            }
        }
    }
}

@Composable
private fun AtPageScale(scale: Float, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalDensity provides Density(LocalDensity.current.density * scale, fontScale = 1f),
        LocalDesignScale provides LocalDesignScale.current * scale,
        content = content,
    )
}

@Composable
private fun Page(page: BlockPage, arrangement: BlockArrangement, tokens: DesignTokens, countLines: CountLines) {
    val colors = remember(tokens) { tokens.pageColors() }
    Box(
        Modifier
            .fillMaxSize()
            .part("bg", "space")
            .glassSource()
            .background(tokens.bg),
    ) {
        if (tokens.surfaceAlpha < 1f && page.panels.isNotEmpty()) CirclesBehindPanels(page, colors)
    }
    page.panels.forEach { frame -> Panel(frame, tokens, colors.onPanel.text) }
    page.blocks.forEach { placed ->
        Box(Modifier.placedAt(placed.frame), contentAlignment = Alignment.CenterStart) {
            DrawBlock(
                placed = placed,
                isAloneInRow = arrangement.rows.any { it.blocks.singleOrNull() == placed.block },
                tokens = tokens,
                colors = if (placed.isOnPanel) colors.onPanel else colors.onPage,
                countLines = countLines,
            )
        }
    }
}

@Composable
private fun CirclesBehindPanels(page: BlockPage, colors: PageColors) {
    val first = page.panels.first()
    val last = page.panels.last()
    val large = minOf(first.height * 0.9f, LARGEST_CIRCLE)
    val bottom = last.y + last.height + CIRCLE_BESIDE_BLOCKS
    val small = minOf(large * 0.78f, bottom - page.bottomOfBlockAbove(last))
    Circle(
        x = first.x + first.width - large + CIRCLE_BESIDE_PANEL,
        y = first.y - CIRCLE_BESIDE_BLOCKS,
        size = large,
        color = colors.accentCircle,
        token = "accent",
    )
    Circle(
        x = last.x - CIRCLE_BESIDE_PANEL,
        y = bottom - small,
        size = small,
        color = colors.primaryCircle,
        token = "primary",
    )
}

private fun BlockPage.bottomOfBlockAbove(panel: Frame): Float = blocks
    .filter { !it.isOnPanel && it.frame.y < panel.y && it.frame.x < panel.x + panel.width }
    .filter { it.frame.x + it.frame.width > panel.x }
    .maxOfOrNull { it.frame.y + it.frame.height }
    ?: Float.NEGATIVE_INFINITY

@Composable
private fun Circle(x: Float, y: Float, size: Float, color: Color, token: String) {
    Box(
        Modifier
            .placedAt(Frame(x, y, size, size))
            .part(token)
            .background(color, CircleShape),
    )
}

@Composable
private fun Panel(frame: Frame, tokens: DesignTokens, borderColor: Color) {
    val shape = tokens.shape(largestRadius = tokens.radius)
    Box(
        Modifier
            .placedAt(frame)
            .part("surface", "surfaceAlpha", "blur", "space", "radius", "borderWidth")
            .glassBlur(tokens.blur, shape)
            .background(tokens.surface.copy(alpha = tokens.surfaceAlpha), shape)
            .borderOfDesign(tokens, borderColor, shape),
    )
}

private fun Modifier.placedAt(frame: Frame): Modifier =
    offset(frame.x.dp, frame.y.dp).size(frame.width.dp, frame.height.dp)

package dev.taiphuong.motif.core.render.code

import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.Frame
import kotlin.math.roundToInt

private const val LARGEST_CIRCLE = 210f
private const val CIRCLE_BELOW_PANEL = 12f

internal fun DesignTokens.isSeeThrough(): Boolean = surfaceAlpha < 1f

internal fun DesignTokens.isBlurred(): Boolean = isSeeThrough() && blur > 0.dp

internal fun panelFunctions(tokens: DesignTokens): List<String> = when {
    tokens.isBlurred() -> listOf(blurredPanel, panelCircles)
    tokens.isSeeThrough() -> listOf(seeThroughPanel, panelCircles)
    else -> listOf(opaquePanel)
}

internal fun panelCall(panel: Frame, page: BlockPage, tokens: DesignTokens): String {
    if (!tokens.isSeeThrough()) return "Panel"
    val last = page.panels.last()
    val large = minOf(page.panels.first().height * 0.9f, LARGEST_CIRCLE)
    val roomAtTheBottom = last.y + last.height + CIRCLE_BELOW_PANEL - page.bottomOfBlockAbove(last)
    val small = minOf(large * 0.78f, roomAtTheBottom)
    val circles = listOfNotNull(
        "accentCircle = ${large.roundToInt()}.dp".takeIf { panel == page.panels.first() },
        "primaryCircle = ${small.roundToInt()}.dp".takeIf { panel == last },
    )
    return if (circles.isEmpty()) "Panel" else "Panel(${circles.joinToString()})"
}

private fun BlockPage.bottomOfBlockAbove(panel: Frame): Float = blocks
    .filter { !it.isOnPanel && it.frame.y < panel.y }
    .maxOfOrNull { it.frame.y + it.frame.height }
    ?: Float.NEGATIVE_INFINITY

private val opaquePanel = """
@Composable
private fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PanelColor, Corners)
            .border(BorderWidth, TextColor, Corners)
            .padding(PanelPadding),
        verticalArrangement = Arrangement.spacedBy(PanelGap),
        content = content,
    )
}
"""

private val seeThroughPanel = """
@Composable
private fun Panel(accentCircle: Dp = 0.dp, primaryCircle: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    Box {
        Box(Modifier.matchParentSize().widerThanPanel()) {
            Circle(AccentCircle, accentCircle, Alignment.TopEnd)
            Circle(PrimaryCircle, primaryCircle, Alignment.BottomStart)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PanelColor, Corners)
                .border(BorderWidth, TextColor, Corners)
                .padding(PanelPadding),
            verticalArrangement = Arrangement.spacedBy(PanelGap),
            content = content,
        )
    }
}
"""

private val blurredPanel = """
@Composable
private fun Panel(accentCircle: Dp = 0.dp, primaryCircle: Dp = 0.dp, content: @Composable ColumnScope.() -> Unit) {
    val haze = rememberHazeState()
    Box {
        Box(Modifier.matchParentSize().widerThanPanel().hazeSource(haze).background(Background)) {
            Circle(AccentCircle, accentCircle, Alignment.TopEnd)
            Circle(PrimaryCircle, primaryCircle, Alignment.BottomStart)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(Corners)
                .hazeBlur(
                    input = HazeInput.Backdrop(haze),
                    style = HazeBlurStyle {
                        blurRadius(BlurRadius)
                        noiseFactor(0f)
                    },
                )
                .background(PanelColor, Corners)
                .border(BorderWidth, TextColor, Corners)
                .padding(PanelPadding),
            verticalArrangement = Arrangement.spacedBy(PanelGap),
            content = content,
        )
    }
}
"""

private val panelCircles = """
private fun Modifier.widerThanPanel() = layout { measurable, panel ->
    val left = 24.dp.roundToPx()
    val top = 12.dp.roundToPx()
    val circles = measurable.measure(Constraints.fixed(panel.maxWidth + 2 * left, panel.maxHeight + 2 * top))
    layout(panel.maxWidth, panel.maxHeight) { circles.place(-left, -top) }
}

@Composable
private fun Circle(color: Color, size: Dp, corner: Alignment) {
    Box(
        Modifier
            .fillMaxSize()
            .wrapContentSize(corner, unbounded = true)
            .size(size)
            .background(color, CircleShape),
    )
}
"""

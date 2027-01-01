package dev.taiphuong.motif.core.render.code.compose

import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.code.circlesOf
import dev.taiphuong.motif.core.render.code.isBlurred
import dev.taiphuong.motif.core.render.code.isSeeThrough
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.Frame

internal fun panelFunctions(tokens: DesignTokens): List<String> = when {
    tokens.isBlurred() -> listOf(blurredPanel, panelCircles)
    tokens.isSeeThrough() -> listOf(seeThroughPanel, panelCircles)
    else -> listOf(opaquePanel)
}

internal fun panelCall(panel: Frame, page: BlockPage, tokens: DesignTokens): String {
    if (!tokens.isSeeThrough()) return "Panel"
    val sizes = page.circlesOf(panel)
    val circles = listOfNotNull(
        sizes.accentSize?.let { "accentCircle = $it.dp" },
        sizes.primarySize?.let { "primaryCircle = $it.dp" },
    )
    return if (circles.isEmpty()) "Panel" else "Panel(${circles.joinToString()})"
}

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

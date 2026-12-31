package dev.taiphuong.motif.core.render.blocks

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

private val previewLines = """
    progress: 50 | Step 3 of 6 | 18 min left
    art: 🍜
    title: Rest the eggs in ice water
    > text: Two minutes are enough. The shell comes off in one piece, and the yolk stays soft.
    > stepper: Eggs | 4
    button: Next step
""".trimIndent()

private val previewRecipe = Recipe(
    template = ARRANGED_TEMPLATE,
    title = "Ramen Timer",
    slots = emptyMap(),
    tokens = mapOf(
        "bg" to TokenValue.Color("#FFF4EC"),
        "surface" to TokenValue.Color("#FFFFFF"),
        "primary" to TokenValue.Color("#C8452B"),
        "accent" to TokenValue.Color("#F2A541"),
        "text" to TokenValue.Color("#2B1712"),
        "radius" to TokenValue.Number(32),
        "space" to TokenValue.Number(18),
    ),
    tags = emptyList(),
    blocks = readBlocks(previewLines, ComponentType.SCREEN),
)

@Preview(widthDp = 360, heightDp = 740)
@Composable
private fun ArrangedDesignPreview() {
    DesignView(recipe = previewRecipe, highlightedToken = null)
}

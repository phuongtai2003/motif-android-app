package dev.taiphuong.motif.feature.practice.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue

private val soupBlocks = """
    title: Soup for a rainy day
    art: 🍜
    > item: 🧅 | Onions | cut small | 2
    > item: 🥕 | Carrots | in rings | 4
    > item: 🧄 | Garlic | whole | 3
    stepper: Plates | 4
    button: Start cooking
""".trimIndent()

internal val previewDesign = Design(
    id = DesignId(1),
    recipe = Recipe(
        template = ARRANGED_TEMPLATE,
        title = "Rainy Ladle",
        slots = emptyMap(),
        tokens = mapOf(
            "bg" to TokenValue.Color("#FFF4EC"),
            "surface" to TokenValue.Color("#FFFFFF"),
            "primary" to TokenValue.Color("#C8452B"),
            "accent" to TokenValue.Color("#F2A541"),
            "text" to TokenValue.Color("#2B1712"),
            "surfaceAlpha" to TokenValue.Number(100),
            "blur" to TokenValue.Number(0),
            "radius" to TokenValue.Number(10),
            "space" to TokenValue.Number(24),
            "borderWidth" to TokenValue.Number(1),
            "font" to TokenValue.Option("sans"),
        ),
        tags = listOf("playful", "warm"),
        blocks = readBlocks(soupBlocks, ComponentType.SCREEN),
    ),
)

internal val previewGuess = PracticeUiState(
    design = previewDesign,
    text = "A cooking screen on a cream background with a big picture of a soup bowl, a list of ingredients and a " +
        "red button at the bottom",
    isLoading = false,
)

@Preview(widthDp = 412, heightDp = 915)
@Composable
internal fun PracticePreview() {
    MotifTheme(darkTheme = false) {
        PracticeContent(state = previewGuess, onIntent = {})
    }
}

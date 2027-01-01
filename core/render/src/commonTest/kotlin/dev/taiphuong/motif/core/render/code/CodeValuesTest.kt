package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.render.blocks.BlocksPalette
import dev.taiphuong.motif.core.render.blocks.warm
import dev.taiphuong.motif.core.render.code.compose.ComposeCode
import dev.taiphuong.motif.core.render.code.compose.composeCodeOf
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

private val darkPanelOnLightPage = BlocksPalette("#FFF4EC", "#2B1712", "#C8452B", "#F2A541", "#2B1712")

class CodeValuesTest {
    @Test
    fun `only the values that the code uses are defined and each of them once`() {
        val code = composeCodeOf(recipeOf("title: Soup\ntags: Warm", BlockLook.TAGS_FILLED))

        assertEquals(listOf("Background", "TextColor", "Accent", "OnAccent", "TagCorners"), code.valueNames())
    }

    @Test
    fun `a design without a border has no border and no color for it`() {
        val recipe = recipeOf("art: 🍜", BlockLook.PICTURE_CIRCLE)

        assertFalse("border" in composeCodeOf(recipe.withNumber("borderWidth", 0)).file)
        assertContains(composeCodeOf(recipe.withNumber("borderWidth", 1)).body, ".border(1.dp, TextColor, CircleShape)")
    }

    @Test
    fun `a look with an outline keeps one in a design without a border`() {
        val recipe = recipeOf("tags: Warm", BlockLook.TAGS_OUTLINED)

        listOf(0 to "1.5.dp", 1 to "1.dp", 3 to "3.dp").forEach { (borderWidth, outline) ->
            val code = composeCodeOf(recipe.withNumber("borderWidth", borderWidth))
            assertContains(code.body, ".border($outline, TextColor, TagCorners)")
        }
    }

    @Test
    fun `corners that equal the corners of the design have no name of their own`() {
        val recipe = recipeOf("> tags: Warm", BlockLook.TAGS_FILLED)

        assertContains(composeCodeOf(recipe.withNumber("radius", 16)).valueNames(), "Corners")
        assertFalse("TagCorners" in composeCodeOf(recipe.withNumber("radius", 16)).body)
        assertContains(
            composeCodeOf(recipe.withNumber("radius", 17)).body,
            "private val Corners = RoundedCornerShape(17.dp)\nprivate val TagCorners = RoundedCornerShape(16.dp)",
        )
    }

    @Test
    fun `a color that differs on a panel has its own name there`() {
        val code = composeCodeOf(recipeOf("> title: Soup", palette = darkPanelOnLightPage))

        assertEquals(listOf("Background", "PanelColor", "Corners", "TextColorOnPanel"), code.valueNames())
        assertContains(code.body, "private fun Title(")
    }

    @Test
    fun `a line on a panel follows the color of the text there`() {
        val recipe = recipeOf("> item: Soup\n> item: Stew", BlockLook.LIST_LINES, palette = darkPanelOnLightPage)

        assertContains(
            composeCodeOf(recipe).body,
            "private val LineColorOnPanel = TextColorOnPanel.copy(alpha = 0.18f)",
        )
    }

    @Test
    fun `a look on the page and on a panel is written twice only when its colors differ`() {
        val lines = "title: Soup\n> title: Stew"
        val same = composeCodeOf(recipeOf(lines, palette = warm)).body
        val different = composeCodeOf(recipeOf(lines, palette = darkPanelOnLightPage)).body

        assertFalse("TitleOnPanel" in same)
        assertContains(different, "Title(\"Soup\")")
        assertContains(different, "TitleOnPanel(\"Stew\")")
        assertEquals(
            listOf("Title", "TitleOnPanel"),
            Regex("fun (Title\\w*)").findAll(different).map { it.groupValues[1] }.toList(),
        )
    }

    @Test
    fun `a name of a value in a text of the design stays as it is`() {
        val recipe: Recipe = recipeOf("> title: TextColor by Title", palette = darkPanelOnLightPage)

        assertContains(composeCodeOf(recipe).body, "Title(\"TextColor by Title\")")
    }

    private fun ComposeCode.valueNames(): List<String> =
        Regex("""(?m)^private val (\w+)""").findAll(body).map { it.groupValues[1] }.toList()
}

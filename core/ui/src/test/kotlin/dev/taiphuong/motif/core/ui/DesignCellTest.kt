package dev.taiphuong.motif.core.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.text.TextLayoutResult
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.domain.design.ComponentType
import dev.taiphuong.motif.domain.design.resolved
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h2000dp-xhdpi")
class DesignCellTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val buttonTemplate = musicCard03.copy(id = "cta_button_01", type = ComponentType.BUTTON)
    private val templates = listOf(musicCard03, buttonTemplate).associateBy { it.id }

    private val card = sampleDesign(1, "Tidal Glass").copy(isSaved = true, collectionCount = 2)
    private val button = sampleDesign(2, "Lemon Press").let { design ->
        design.copy(recipe = design.recipe.copy(template = buttonTemplate.id))
    }

    private val titlesThatFitAt360dp = listOf(
        "Tidal Glass",
        "Slow Harbor",
        "Paper Lantern",
        "Velvet Signal",
        "Amber Static",
        "Sunday Market",
        "Night Shift",
        "Lemon Press",
    )

    @Test
    fun `a design becomes a cell with its type, resolved recipe, save mark and number of collections`() {
        val cells = listOf(button, card).toCells(templates)

        val expected = listOf(
            DesignCell(
                button.id,
                "Lemon Press",
                ComponentType.BUTTON,
                button.recipe.resolved(buttonTemplate),
                false,
                0,
            ),
            DesignCell(card.id, "Tidal Glass", ComponentType.CARD, card.recipe.resolved(musicCard03), true, 2),
        )
        assertEquals(expected, cells)
    }

    @Test
    fun `a design with an unknown template is left out`() {
        val unknown = card.copy(recipe = card.recipe.copy(template = "unknown_01"))

        val cells = listOf(unknown, button).toCells(templates)

        assertEquals(listOf(button.id), cells.map { it.id })
    }

    @Test
    @Config(qualifiers = "w412dp-h2000dp-xhdpi")
    fun `no sample title breaks inside a word at 412 dp and 200 percent font size`() {
        val titles = titlesThatFitAt360dp + listOf("Quiet Orchard", "Concrete Hour")

        showWithLargeFont(titles)

        assertEquals(titles.associateWith { it.split(" ") }, titles.associateWith(::linesOf))
    }

    @Test
    fun `no title that fits at the smallest size breaks inside a word at 360 dp and 200 percent font size`() {
        showWithLargeFont(titlesThatFitAt360dp)

        assertEquals(
            titlesThatFitAt360dp.associateWith { it.split(" ") },
            titlesThatFitAt360dp.associateWith(::linesOf),
        )
    }

    @Test
    fun `a title with a word that is too long at the smallest size still shows`() {
        val title = "Electroluminescence"

        showWithLargeFont(listOf(title))

        titleNode(title).assertIsDisplayed()
        assertEquals(2, linesOf(title).size)
    }

    private fun showWithLargeFont(titles: List<String>) {
        RuntimeEnvironment.setFontScale(2f)
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                DesignGrid(
                    cells = titles.mapIndexed { index, title -> cardCell(index + 1L, title) },
                    onDesignClick = {},
                    onSavedChange = { _, _ -> },
                    onAddToCollection = {},
                )
            }
        }
    }

    private fun linesOf(title: String): List<String> {
        val layout = layoutOf(title)
        return List(layout.lineCount) { line ->
            title.substring(layout.getLineStart(line), layout.getLineEnd(line, visibleEnd = true)).trim()
        }
    }

    private fun layoutOf(title: String): TextLayoutResult {
        val layouts = mutableListOf<TextLayoutResult>()
        titleNode(title).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        return layouts.single()
    }

    private fun titleNode(title: String): SemanticsNodeInteraction =
        composeRule.onNodeWithContentDescription("$title, card", useUnmergedTree = true)
}

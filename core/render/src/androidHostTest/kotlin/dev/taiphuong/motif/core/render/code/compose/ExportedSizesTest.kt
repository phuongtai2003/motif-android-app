package dev.taiphuong.motif.core.render.code.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.core.render.code.recipeOf
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.model.Recipe
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val MOST_DIFFERENCE = 2f
private val gapInList = Regex("""spacedBy\((\d+)\.dp\)\) \{\n *Item\(""")
private val heightOfButton = Regex("""MainButton\("Cook", onClick = \{}, height = (\d+)\.dp\)""")

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h740dp-xhdpi")
class ExportedSizesTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a list without pictures has the gaps of the app`() {
        val recipe = recipeOf("item: Eggs\nitem: Milk\nitem: Bread", BlockLook.LIST_STICKERS)
        drawInApp(recipe)
        val eggs = composeRule.onNodeWithText("Eggs").getBoundsInRoot()
        val milk = composeRule.onNodeWithText("Milk").getBoundsInRoot()

        assertEquals((milk.top - eggs.bottom).value, numberIn(recipe, gapInList), MOST_DIFFERENCE)
    }

    @Test
    fun `a button beside a picture is as high as in the app`() {
        val recipe = recipeOf("art: 🍜 || button: Cook", BlockLook.BUTTON_FILLED)
        drawInApp(recipe)
        val button = composeRule.onNode(hasClickAction() and hasText("Cook")).getBoundsInRoot()

        assertEquals(button.height.value, numberIn(recipe, heightOfButton), MOST_DIFFERENCE)
    }

    private fun drawInApp(recipe: Recipe) {
        composeRule.setContent {
            Box(Modifier.requiredSize(360.dp, 740.dp)) { DesignView(recipe, highlightedToken = null) }
        }
    }

    private fun numberIn(recipe: Recipe, pattern: Regex): Float =
        checkNotNull(pattern.find(composeCodeOf(recipe).body)).groupValues[1].toFloat()
}

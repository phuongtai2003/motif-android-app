package dev.taiphuong.motif.core.render.blocks

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.DesignFrame
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h740dp-xhdpi")
class ArrangedDesignTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val openedAddresses = mutableListOf<String>()
    private val uriHandler = object : UriHandler {
        override fun openUri(uri: String) {
            openedAddresses += uri
        }
    }

    @Test
    @Config(qualifiers = "w1300dp-h860dp-land-xhdpi")
    fun `no text of a sample is higher than its frame in any font and at any size`() {
        var sample by mutableStateOf(placedSamples.first())
        composeRule.setContent { key(sample) { DrawAndPlace(sample) } }

        val offenders = placedSamples.flatMap { next ->
            sample = next
            composeRule.waitForIdle()
            val texts = composeRule
                .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes()
            next.textsOutsideTheirFrame(texts, composeRule.density.density)
        }

        assertEquals(emptyList(), offenders)
    }

    @Test
    fun `a press on a switch, a chip, a key and a stepper changes it, and nothing opens`() {
        showBlocks(
            """
                switch: Light | on
                choice: Day | Week
                keys: 1 | 2
                stepper: Eggs | 4
                input: Name
            """.trimIndent(),
        )

        composeRule.onNodeWithText("Light").assertIsOn().performClick().assertIsOff()
        composeRule.onNodeWithText("Week").assertIsNotSelected().performClick().assertIsSelected()
        composeRule.onNodeWithText("Day").assertIsNotSelected()
        composeRule.onNodeWithContentDescription("Plus").performClick()
        composeRule.onNodeWithText("5").assertExists()
        composeRule.onNodeWithContentDescription("Minus").performClick().performClick()
        composeRule.onNodeWithText("3").assertExists()
        composeRule.onNodeWithText("Name").performClick()
        val pixels = pixels()
        composeRule.onNodeWithText("2").performTouchInput { down(center) }
        assertFalse(pixels.contentEquals(pixels()))

        assertEquals(emptyList(), openedAddresses)
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)).assertDoesNotExist()
    }

    @Test
    fun `a font size of 200 percent does not change a design`() {
        var fontScale by mutableFloatStateOf(1f)
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                DesignFrame(sampleRecipes.first(), width = 360.dp, height = 740.dp, highlightedToken = null)
            }
        }
        val pixels = pixels()

        fontScale = 2f

        assertContentEquals(pixels, pixels())
    }

    @Test
    @Config(qualifiers = "w1200dp-h1200dp-xhdpi")
    fun `every tag and every choice in two rows is drawn at any density`() {
        val words =
            listOf("Quiet corner", "By the window", "Dogs welcome", "Before the crowd", "After the last number", "Any")
        val lines = "tags: ${words.take(3).joinToString(" | ")}\nchoice: ${words.drop(3).joinToString(" | ")}"
        val arrangement = checkNotNull(readBlocks(lines, ComponentType.SCREEN))
            .copy(looks = mapOf(BlockKind.CHOICE to BlockLook.CHOICE_CHIPS))
        val recipe = arrangedRecipe(arrangement, BlocksStyle.RETRO, warm)
        var density by mutableFloatStateOf(1f)
        composeRule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density)) {
                DesignFrame(recipe, 360.dp, 740.dp, highlightedToken = null, Modifier.size(360.dp, 740.dp))
            }
        }

        listOf(1f, 1.5f, 2.625f, 3f).forEach { next ->
            density = next
            composeRule.waitForIdle()

            words.forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
            assertTrue(topOf("Dogs welcome") > topOf("Quiet corner"))
            assertTrue(topOf("After the last number") > topOf("Before the crowd"))
        }
    }

    @Test
    fun `a component is drawn at a changed size as if it was opened at that size`() {
        val phone = DpSize(360.dp, 740.dp)
        val foldable = DpSize(670.dp, 840.dp)
        val tablet = DpSize(1280.dp, 800.dp)
        val arrangement = checkNotNull(readBlocks("nav: 🐝 Hives | 🍯 Honey | 🌼 Blooms", ComponentType.NAVIGATION))
        val recipe = arrangedRecipe(arrangement, BlocksStyle.RETRO, warm)
        var size by mutableStateOf(phone)
        var timesOpened by mutableIntStateOf(1)
        composeRule.setContent {
            key(timesOpened) {
                DesignFrame(recipe, size.width, size.height, highlightedToken = null, Modifier.size(328.dp, 350.dp))
            }
        }

        listOf(foldable, tablet, phone).forEach { next ->
            size = next
            val pixelsAfterChange = pixels()
            timesOpened++

            assertContentEquals(pixels(), pixelsAfterChange, "at $next")
        }
    }

    private fun topOf(word: String): Float = composeRule.onNodeWithText(word).fetchSemanticsNode().positionInRoot.y

    private fun showBlocks(lines: String) = composeRule.setContent {
        val arrangement = checkNotNull(readBlocks(lines, ComponentType.SCREEN))
        CompositionLocalProvider(LocalUriHandler provides uriHandler) {
            DesignView(arrangedRecipe(arrangement, BlocksStyle.PLAYFUL, warm), highlightedToken = null)
        }
    }

    private fun pixels(): IntArray = composeRule.onRoot().captureToImage().toPixelMap().buffer
}

package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class DesignGridTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val tidalGlass = cardCell(1, "Tidal Glass", isSaved = true)
    private val lemonPress = buttonCell(2, "Lemon Press")
    private val clickedDesigns = mutableListOf<DesignId>()
    private val savedChanges = mutableListOf<Pair<DesignId, Boolean>>()

    @Test
    fun `a screen reader finds each cell with its title and type`() {
        show(tidalGlass, lemonPress)

        cell("Tidal Glass, card").assertTextEquals("Tidal Glass").assertHasClickAction()
        cell("Lemon Press, button").assertTextEquals("Lemon Press").assertHasClickAction()
    }

    @Test
    fun `a cell has a save button as its only second control, a switch with its state`() {
        show(tidalGlass, lemonPress)

        composeRule.onAllNodes(hasClickAction()).assertCountEquals(4)
        saveButton(0).assert(isSwitch).assert(hasStateDescription("Saved")).assertIsOn()
        saveButton(1).assert(isSwitch).assert(hasStateDescription("Not saved")).assertIsOff()
    }

    @Test
    fun `the title and the save button are below the 4 to 5 preview`() {
        show(tidalGlass)

        val cell = boundsOf(cell("Tidal Glass, card"))
        val previewSide = 12.dp.inPixels()
        val previewBottom = cell.top + previewSide + (cell.width - 2 * previewSide) * 5 / 4
        val title = composeRule.onNodeWithText("Tidal Glass", useUnmergedTree = true)

        assertTrue(boundsOf(title).top >= previewBottom - 1)
        assertTrue(boundsOf(saveButton(0)).top >= previewBottom - 1)
        assertTrue(boundsOf(saveButton(0)).left >= boundsOf(title).right)
    }

    @Test
    fun `a tap anywhere on the preview of a cell opens its design`() {
        val heights = listOf(0.1f, 0.3f, 0.5f, 0.7f)
        show(tidalGlass, lemonPress)

        cell("Lemon Press, button").performTouchInput {
            heights.forEach { click(Offset(centerX, height * it)) }
        }

        assertEquals(heights.map { lemonPress.id }, clickedDesigns)
    }

    @Test
    fun `a tap on the save button asks for the other value and does not open the design`() {
        show(tidalGlass, lemonPress)

        saveButton(0).performClick()
        saveButton(1).performClick()

        assertEquals(listOf(tidalGlass.id to false, lemonPress.id to true), savedChanges)
        assertEquals(emptyList(), clickedDesigns)
    }

    @Test
    fun `a save button has 48 dp to the touch, and none of it opens the design`() {
        show(tidalGlass)
        val target = saveButton(0).fetchSemanticsNode().touchBoundsInRoot

        composeRule.onRoot().performTouchInput {
            click(target.topLeft + Offset(1f, 1f))
            click(target.bottomRight - Offset(1f, 1f))
        }

        assertTrue(target.width >= 48.dp.inPixels() && target.height >= 48.dp.inPixels(), "$target is too small")
        assertEquals(2, savedChanges.size)
        assertEquals(emptyList(), clickedDesigns)
    }

    @Test
    fun `no cell shares its touch target with another cell`() {
        show(tidalGlass, lemonPress)

        val first = cell("Tidal Glass, card").fetchSemanticsNode().touchBoundsInRoot
        val second = cell("Lemon Press, button").fetchSemanticsNode().touchBoundsInRoot

        assertTrue(!first.overlaps(second), "$first overlaps $second")
    }

    @Test
    fun `the header is the first row over all columns`() {
        show(tidalGlass, lemonPress, header = { Text("Header") })

        val header = boundsOf(composeRule.onNodeWithText("Header"))
        val firstRow = listOf("Tidal Glass, card", "Lemon Press, button").map { boundsOf(cell(it)) }

        assertTrue(firstRow.all { it.top >= header.bottom })
        assertEquals(firstRow[0].top, firstRow[1].top)
    }

    @Test
    fun `the cells keep 16 dp to the content padding`() {
        show(tidalGlass, contentPadding = PaddingValues(top = 100.dp))

        val cell = boundsOf(cell("Tidal Glass, card"))

        assertEquals(Offset(16.dp.inPixels(), 116.dp.inPixels()), cell.topLeft)
    }

    @Test
    fun `only the cell of the selected design is read as selected`() {
        show(tidalGlass, lemonPress, selectedDesign = lemonPress.id)

        composeRule.onAllNodes(isSelected()).assertCountEquals(1)
        cell("Lemon Press, button").assertIsSelected()
    }

    @Test
    fun `no cell is read as selected when no design is`() {
        show(tidalGlass, lemonPress)

        composeRule.onAllNodes(isSelected()).assertCountEquals(0)
    }

    @Test
    fun `a tap on the selected cell opens its design`() {
        show(tidalGlass, lemonPress, selectedDesign = tidalGlass.id)

        cell("Tidal Glass, card").performClick()

        assertEquals(listOf(tidalGlass.id), clickedDesigns)
    }

    private val isSwitch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)

    private fun show(
        vararg cells: DesignCell,
        contentPadding: PaddingValues = PaddingValues(),
        selectedDesign: DesignId? = null,
        header: (@Composable () -> Unit)? = null,
    ) = composeRule.setContent {
        MotifTheme(darkTheme = false) {
            DesignGrid(
                cells = cells.toList(),
                onDesignClick = clickedDesigns::add,
                onSavedChange = { id, isSaved -> savedChanges += id to isSaved },
                contentPadding = contentPadding,
                selectedDesign = selectedDesign,
                header = header,
            )
        }
    }

    private fun cell(description: String) = composeRule.onNodeWithContentDescription(description)

    private fun saveButton(index: Int) =
        composeRule.onAllNodes(
            SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Save")),
        )[index]

    private fun boundsOf(node: SemanticsNodeInteraction): Rect = node.fetchSemanticsNode().boundsInRoot

    private fun Dp.inPixels(): Float = with(composeRule.density) { toPx() }
}

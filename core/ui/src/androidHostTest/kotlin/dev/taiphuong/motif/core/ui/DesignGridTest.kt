package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val SAVE = "Save"
private const val UNSAVE = "Remove from saved"
private const val ADD = "Add to collection"
private const val REMOVE = "Remove from this collection"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class DesignGridTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val tidalGlass = cardCell(1, "Tidal Glass", isSaved = true)
    private val lemonPress = buttonCell(2, "Lemon Press")
    private val clickedDesigns = mutableListOf<DesignId>()
    private val savedChanges = mutableListOf<Pair<DesignId, Boolean>>()
    private val designsToAdd = mutableListOf<DesignId>()
    private val designsToRemove = mutableListOf<DesignId>()
    private val tidalGlassInTwoCollections = tidalGlass.copy(collectionCount = 2)
    private val portrait = DpSize(412.dp, 915.dp)
    private val landscape = DpSize(800.dp, 412.dp)
    private var gridSize by mutableStateOf(portrait)
    private var openDesign by mutableStateOf<DesignId?>(null)
    private var listedCells by mutableStateOf(List(12) { cardCell(it + 1L, "Design ${it + 1}") })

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

    @Test
    fun `a long press on a cell that is not saved offers Save and Add to collection`() {
        show(tidalGlass, lemonPress)

        openMenu("Lemon Press, button")

        composeRule.onNodeWithText(SAVE).assertIsDisplayed()
        composeRule.onNodeWithText(ADD).assertIsDisplayed()
        composeRule.onNodeWithText(UNSAVE).assertDoesNotExist()
        composeRule.onNodeWithText(REMOVE).assertDoesNotExist()
        composeRule.onNodeWithText("Not for me").assertDoesNotExist()
        assertEquals(emptyList(), clickedDesigns)
    }

    @Test
    fun `every entry of the menu calls its callback with the design and closes the menu`() {
        show(tidalGlass, lemonPress, onRemoveFromCollection = designsToRemove::add)

        pickFromMenu("Lemon Press, button", SAVE)
        pickFromMenu("Tidal Glass, card", UNSAVE)
        pickFromMenu("Tidal Glass, card", ADD)
        pickFromMenu("Tidal Glass, card", REMOVE)

        assertEquals(listOf(lemonPress.id to true, tidalGlass.id to false), savedChanges)
        assertEquals(listOf(tidalGlass.id), designsToAdd)
        assertEquals(listOf(tidalGlass.id), designsToRemove)
    }

    @Test
    fun `a screen reader gets the entries of the menu as actions of the cell`() {
        show(tidalGlass, lemonPress, onRemoveFromCollection = designsToRemove::add)

        assertEquals(listOf(SAVE, ADD, REMOVE), actionsOf("Lemon Press, button").map { it.label })
        assertEquals(listOf(UNSAVE, ADD, REMOVE), actionsOf("Tidal Glass, card").map { it.label })

        composeRule.runOnIdle { actionsOf("Tidal Glass, card").forEach { it.action() } }

        assertEquals(listOf(tidalGlass.id to false), savedChanges)
        assertEquals(listOf(tidalGlass.id), designsToAdd)
        assertEquals(listOf(tidalGlass.id), designsToRemove)
    }

    @Test
    fun `the save button asks first for a design in collections, and Remove takes its mark`() {
        show(tidalGlassInTwoCollections)

        saveButton(0).performClick()

        composeRule.onNodeWithText("It also leaves its 2 collections.").assertIsDisplayed()
        assertEquals(emptyList(), savedChanges)

        composeRule.onNodeWithText("Remove").performClick()

        assertEquals(listOf(tidalGlass.id to false), savedChanges)
        composeRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun `the menu asks first for a design in collections, and Cancel keeps its mark`() {
        show(tidalGlassInTwoCollections)

        pickFromMenu("Tidal Glass, card", UNSAVE)
        composeRule.onNodeWithText("Cancel").performClick()

        assertEquals(emptyList(), savedChanges)
        composeRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun `no question shows for a saved design in no collection`() {
        show(tidalGlass)

        saveButton(0).performClick()

        composeRule.onNode(isDialog()).assertDoesNotExist()
        assertEquals(listOf(tidalGlass.id to false), savedChanges)
    }

    @Test
    fun `the open question stays when the screen is made again`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Grid(listOf(tidalGlassInTwoCollections)) }
        saveButton(0).performClick()

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("It also leaves its 2 collections.").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `the design that was scrolled to is first again after a turn to 4 columns and back`() {
        val cells = List(12) { index -> cardCell(index + 1L, "Design ${index + 1}") }
        var gridWidth = 412.dp
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Box(Modifier.width(gridWidth)) { Grid(cells) } }
        scrollByOneRow()
        val placeBeforeTurn = boundsOf(cell("Design 3, card"))

        gridWidth = 800.dp
        restoration.emulateSavedInstanceStateRestore()
        gridWidth = 412.dp
        restoration.emulateSavedInstanceStateRestore()

        assertEquals(placeBeforeTurn, boundsOf(cell("Design 3, card")))
        cell("Design 1, card").assertIsNotDisplayed()
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `the design that was scrolled to is first again when the same grid gets 4 columns and 2 again`() {
        var gridSize by mutableStateOf(DpSize(412.dp, 915.dp))
        showTwelveCells { gridSize }
        scrollByOneRow()
        val placeBeforeTurn = boundsOf(cell("Design 3, card"))

        gridSize = DpSize(800.dp, 412.dp)
        composeRule.waitForIdle()
        gridSize = DpSize(412.dp, 915.dp)

        assertEquals(placeBeforeTurn, boundsOf(cell("Design 3, card")))
        cell("Design 1, card").assertIsNotDisplayed()
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `a new size during a drag moves nothing, and the next turn goes back to the end of the drag`() {
        var gridSize by mutableStateOf(DpSize(412.dp, 915.dp))
        showTwelveCells { gridSize }
        val rowHeight = rowHeight()
        composeRule.onRoot().performTouchInput {
            down(Offset(200.dp.toPx(), height * 0.8f))
            moveBy(Offset(0f, -viewConfiguration.touchSlop))
            moveBy(Offset(0f, -rowHeight), delayMillis = 500)
        }
        val placeInDrag = boundsOf(cell("Design 3, card"))

        gridSize = DpSize(412.dp, 851.dp)
        assertEquals(placeInDrag, boundsOf(cell("Design 3, card")))

        composeRule.onRoot().performTouchInput {
            advanceEventTime(500)
            up()
        }
        gridSize = DpSize(800.dp, 412.dp)
        composeRule.waitForIdle()
        gridSize = DpSize(412.dp, 915.dp)

        assertEquals(placeInDrag, boundsOf(cell("Design 3, card")))
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `the design that was scrolled to is first again after a turn when a design above it left the list`() {
        composeRule.setContent { TurningGrid() }
        scrollByOneRow()
        listedCells = listedCells.drop(1)
        composeRule.waitForIdle()
        val placeBeforeTurn = boundsOf(cell("Design 3, card"))

        turnAndTurnBack()

        assertEquals(placeBeforeTurn, boundsOf(cell("Design 3, card")))
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `the design that was scrolled to is first again after a turn when designs came in above it`() {
        composeRule.setContent { TurningGrid() }
        scrollByOneRow()
        listedCells = listOf(cardCell(20, "Design 20"), cardCell(21, "Design 21")) + listedCells
        composeRule.waitForIdle()
        val placeBeforeTurn = boundsOf(cell("Design 3, card"))

        turnAndTurnBack()

        assertEquals(placeBeforeTurn, boundsOf(cell("Design 3, card")))
        cell("Design 1, card").assertIsNotDisplayed()
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `the design that was scrolled to is in the first row again when a design left the list between two turns`() {
        composeRule.setContent { TurningGrid() }
        scrollByOneRow()
        val topBeforeTurn = boundsOf(cell("Design 3, card")).top

        turnAndTurnBack { listedCells = listedCells.drop(1) }

        assertEquals(topBeforeTurn, boundsOf(cell("Design 3, card")).top)
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `the next design takes the place after a turn when the one that was scrolled to left the list`() {
        composeRule.setContent { TurningGrid() }
        scrollByOneRow()
        val placeBeforeTurn = boundsOf(cell("Design 3, card"))
        listedCells = listedCells.filterNot { it.id == DesignId(3) }
        composeRule.waitForIdle()

        turnAndTurnBack()

        assertEquals(placeBeforeTurn, boundsOf(cell("Design 4, card")))
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `a list that was empty and is filled again stays at its start after a turn`() {
        val allCells = listedCells
        composeRule.setContent { TurningGrid() }
        val placeAtStart = boundsOf(cell("Design 1, card"))
        scrollByOneRow()
        listedCells = emptyList()
        composeRule.waitForIdle()
        listedCells = allCells
        composeRule.waitForIdle()

        turnAndTurnBack()

        assertEquals(placeAtStart, boundsOf(cell("Design 1, card")))
    }

    @Test
    @Config(qualifiers = "w800dp-h915dp-xhdpi")
    fun `a screen that is made again after a design above left the list shows the same design first`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { TurningGrid() }
        scrollByOneRow()
        listedCells = listedCells.drop(1)
        composeRule.waitForIdle()
        val placeBeforeTurn = boundsOf(cell("Design 3, card"))

        gridSize = landscape
        restoration.emulateSavedInstanceStateRestore()
        gridSize = portrait
        restoration.emulateSavedInstanceStateRestore()

        assertEquals(placeBeforeTurn, boundsOf(cell("Design 3, card")))
    }

    @Test
    fun `beside the open design the mark follows it and the grid scrolls along`() {
        openDesign = DesignId(1)
        composeRule.setContent { GridBesideOpenDesign() }

        (2L..12).forEach { design ->
            openDesign = DesignId(design)

            cell("Design $design, card").assertIsSelected().assertIsFullyVisible()
        }
        cell("Design 1, card").assertDoesNotExist()
        openDesign = DesignId(1)

        cell("Design 1, card").assertIsSelected().assertIsFullyVisible()
    }

    @Test
    fun `the grid stays at its place when a design opens by itself`() {
        composeRule.setContent { GridBesideOpenDesign() }
        scrollByOneRow()
        val placeBefore = boundsOf(cell("Design 3, card"))

        openDesign = DesignId(1)

        assertEquals(placeBefore, boundsOf(cell("Design 3, card")))
    }

    @Test
    fun `the grid stays at its place when the open design leaves the list`() {
        openDesign = DesignId(1)
        composeRule.setContent { GridBesideOpenDesign() }
        openDesign = DesignId(7)
        composeRule.waitForIdle()
        val placeBefore = boundsOf(cell("Design 5, card"))

        listedCells = listedCells.filterNot { it.id == DesignId(7) }

        assertEquals(placeBefore, boundsOf(cell("Design 5, card")))
    }

    private fun SemanticsNodeInteraction.assertIsFullyVisible() {
        val bounds = boundsOf(this)
        assertEquals(fetchSemanticsNode().size.height.toFloat(), bounds.height)
    }

    @Composable
    private fun GridBesideOpenDesign() = Grid(listedCells, selectedDesign = openDesign, designToShow = openDesign)

    @Composable
    private fun TurningGrid() = Box(Modifier.size(gridSize)) { Grid(listedCells) }

    private fun turnAndTurnBack(betweenTheTurns: () -> Unit = {}) {
        gridSize = landscape
        composeRule.waitForIdle()
        betweenTheTurns()
        composeRule.waitForIdle()
        gridSize = portrait
        composeRule.waitForIdle()
    }

    private fun showTwelveCells(gridSize: () -> DpSize) = composeRule.setContent {
        Box(Modifier.size(gridSize())) { Grid(List(12) { cardCell(it + 1L, "Design ${it + 1}") }) }
    }

    private fun rowHeight() = boundsOf(cell("Design 3, card")).top - boundsOf(cell("Design 1, card")).top

    private fun scrollByOneRow() {
        val rowHeight = rowHeight()
        composeRule.onRoot().performTouchInput {
            val start = Offset(200.dp.toPx(), height * 0.9f)
            swipe(start, start.copy(y = start.y - rowHeight - viewConfiguration.touchSlop), durationMillis = 2_000)
        }
        cell("Design 1, card").assertIsNotDisplayed()
    }

    private fun openMenu(description: String) = cell(description).performTouchInput { longClick() }

    private fun pickFromMenu(description: String, entry: String) {
        openMenu(description)
        composeRule.onNodeWithText(entry).performClick()
        composeRule.onNodeWithText(entry).assertDoesNotExist()
    }

    private fun actionsOf(description: String) =
        cell(description).fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()

    private val isSwitch = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch)

    private fun show(
        vararg cells: DesignCell,
        contentPadding: PaddingValues = PaddingValues(),
        selectedDesign: DesignId? = null,
        onRemoveFromCollection: ((DesignId) -> Unit)? = null,
        header: (@Composable () -> Unit)? = null,
    ) = composeRule.setContent {
        Grid(cells.toList(), contentPadding, selectedDesign, onRemoveFromCollection, header)
    }

    @Composable
    private fun Grid(
        cells: List<DesignCell>,
        contentPadding: PaddingValues = PaddingValues(),
        selectedDesign: DesignId? = null,
        onRemoveFromCollection: ((DesignId) -> Unit)? = null,
        header: (@Composable () -> Unit)? = null,
        designToShow: DesignId? = null,
    ) {
        MotifTheme(darkTheme = false) {
            DesignGrid(
                cells = cells,
                onDesignClick = clickedDesigns::add,
                onSavedChange = { id, isSaved -> savedChanges += id to isSaved },
                onAddToCollection = designsToAdd::add,
                contentPadding = contentPadding,
                selectedDesign = selectedDesign,
                onRemoveFromCollection = onRemoveFromCollection,
                header = header,
                designToShow = designToShow,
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

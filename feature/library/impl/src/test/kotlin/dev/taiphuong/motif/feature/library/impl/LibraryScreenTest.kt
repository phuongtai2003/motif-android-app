package dev.taiphuong.motif.feature.library.impl

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val EMPTY_TITLE = "Nothing saved yet"
private const val EMPTY_HINT = "Tap the bookmark under a design to keep it."

@RunWith(RobolectricTestRunner::class)
class LibraryScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val twoSavedDesigns = LibraryUiState(savedCells("Tidal Glass", "Slow Harbor"), isLoading = false)
    private val clickedDesigns = mutableListOf<DesignId>()
    private val savedChanges = mutableListOf<Pair<DesignId, Boolean>>()

    @Test
    fun `the grid shows the saved designs`() {
        show(twoSavedDesigns)

        composeRule.onNodeWithContentDescription("Tidal Glass, card").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Slow Harbor, card").assertIsDisplayed()
        composeRule.onNodeWithText(EMPTY_TITLE).assertDoesNotExist()
    }

    @Test
    fun `a tap on a design opens it`() {
        show(twoSavedDesigns)

        composeRule.onNodeWithContentDescription("Slow Harbor, card").performClick()

        assertEquals(listOf(DesignId(2)), clickedDesigns)
    }

    @Test
    fun `a tap on the save button of a design asks to remove its save mark and does not open it`() {
        show(twoSavedDesigns)

        composeRule.onAllNodesWithContentDescription("Save")[1].performClick()

        assertEquals(listOf(DesignId(2) to false), savedChanges)
        assertEquals(emptyList(), clickedDesigns)
    }

    @Test
    fun `without a saved design Library says so and how to keep one`() {
        show(LibraryUiState(isLoading = false))

        composeRule.onNodeWithText(EMPTY_TITLE).assertIsDisplayed()
        composeRule.onNodeWithText(EMPTY_HINT).assertIsDisplayed()
    }

    @Test
    fun `while loading only the title shows`() {
        show(LibraryUiState(isLoading = true))

        composeRule.onNodeWithText("Library").assertIsDisplayed()
        composeRule.onNodeWithText(EMPTY_TITLE).assertDoesNotExist()
        composeRule.onNodeWithText(EMPTY_HINT).assertDoesNotExist()
    }

    @Test
    fun `the title is a heading`() {
        show(twoSavedDesigns)

        composeRule.onNodeWithText("Library").assert(isHeading())
    }

    private fun show(state: LibraryUiState) = composeRule.setContent {
        MotifTheme {
            LibraryScreen(
                state = state,
                onDesignClick = { clickedDesigns += it },
                onSavedChange = { id, isSaved -> savedChanges += id to isSaved },
            )
        }
    }
}

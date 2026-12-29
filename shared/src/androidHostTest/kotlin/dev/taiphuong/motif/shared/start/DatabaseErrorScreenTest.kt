package dev.taiphuong.motif.shared.start

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val QUESTION = "Remove all saved designs?"
private const val FAILED_TRY = "Still can't be opened."

@RunWith(RobolectricTestRunner::class)
class DatabaseErrorScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
    private val intents = mutableListOf<MainIntent>()

    @Test
    fun `Try again tries once without a question`() {
        show()

        composeRule.onNodeWithText("Try again").performClick()

        assertEquals(listOf<MainIntent>(MainIntent.TryAgain), intents)
        composeRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun `before a failed try no line about it shows`() {
        show()

        composeRule.onNodeWithText(FAILED_TRY).assertDoesNotExist()
    }

    @Test
    fun `after a failed try a line says so`() {
        show(hasTryAgainFailed = true)

        composeRule.onNodeWithText(FAILED_TRY).assertIsDisplayed()
    }

    @Test
    fun `Start fresh asks first`() {
        show()

        tapStartFresh()

        composeRule.onNodeWithText(QUESTION).assertIsDisplayed()
        assertEquals(emptyList(), intents)
    }

    @Test
    fun `Cancel closes the question and removes nothing`() {
        show()
        tapStartFresh()

        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.onNodeWithText(QUESTION).assertDoesNotExist()
        assertEquals(emptyList(), intents)
    }

    @Test
    fun `the confirming button starts fresh once`() {
        show()
        tapStartFresh()

        composeRule.onNode(confirmingButton()).performClick()

        composeRule.onNodeWithText(QUESTION).assertDoesNotExist()
        assertEquals(listOf<MainIntent>(MainIntent.StartFresh), intents)
    }

    @Test
    fun `the question stays open when the device turns`() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent { Screen() }
        tapStartFresh()

        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText(QUESTION).assertIsDisplayed()
    }

    @Test
    fun `the title is a heading`() {
        show()

        composeRule.onNodeWithText("Your designs can't be opened").assert(isHeading())
    }

    @Test
    fun `the buttons are read as buttons`() {
        show()
        composeRule.onNodeWithText("Try again").assert(isButton)
        composeRule.onNodeWithText("Start fresh").assert(isButton)

        tapStartFresh()

        composeRule.onNodeWithText("Cancel").assert(isButton)
        composeRule.onNode(confirmingButton()).assert(isButton)
    }

    @Test
    fun `Try again is at least 48 dp to the touch`() {
        show()

        val touchBounds = composeRule.onNodeWithText("Try again").fetchSemanticsNode().touchBoundsInRoot

        val smallestTouchTarget = with(composeRule.density) { 48.dp.toPx() }
        assertTrue(touchBounds.width >= smallestTouchTarget, "$touchBounds is too narrow")
        assertTrue(touchBounds.height >= smallestTouchTarget, "$touchBounds is too low")
    }

    private fun confirmingButton() = hasText("Start fresh") and hasAnyAncestor(isDialog())

    private fun tapStartFresh() {
        composeRule.onNodeWithText("Start fresh").performClick()
    }

    private fun show(hasTryAgainFailed: Boolean = false) = composeRule.setContent { Screen(hasTryAgainFailed) }

    @Composable
    private fun Screen(hasTryAgainFailed: Boolean = false) = MotifTheme(darkTheme = false) {
        DatabaseErrorContent(hasTryAgainFailed, onIntent = { intents += it })
    }
}

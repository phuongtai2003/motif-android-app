package dev.taiphuong.motif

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
import dev.taiphuong.motif.core.designsystem.MotifTheme
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val QUESTION = "Remove all saved designs?"

@RunWith(RobolectricTestRunner::class)
class DatabaseErrorScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)
    private var freshStarts = 0

    @Test
    fun `Start fresh asks first`() {
        show()

        tapStartFresh()

        composeRule.onNodeWithText(QUESTION).assertIsDisplayed()
        assertEquals(0, freshStarts)
    }

    @Test
    fun `Cancel closes the question and removes nothing`() {
        show()
        tapStartFresh()

        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.onNodeWithText(QUESTION).assertDoesNotExist()
        assertEquals(0, freshStarts)
    }

    @Test
    fun `the confirming button starts fresh once`() {
        show()
        tapStartFresh()

        composeRule.onNode(confirmingButton()).performClick()

        composeRule.onNodeWithText(QUESTION).assertDoesNotExist()
        assertEquals(1, freshStarts)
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
        composeRule.onNodeWithText("Start fresh").assert(isButton)

        tapStartFresh()

        composeRule.onNodeWithText("Cancel").assert(isButton)
        composeRule.onNode(confirmingButton()).assert(isButton)
    }

    private fun confirmingButton() = hasText("Start fresh") and hasAnyAncestor(isDialog())

    private fun tapStartFresh() {
        composeRule.onNodeWithText("Start fresh").performClick()
    }

    private fun show() = composeRule.setContent { Screen() }

    @Composable
    private fun Screen() = MotifTheme(darkTheme = false) {
        DatabaseErrorScreen(onStartFresh = { freshStarts++ })
    }
}

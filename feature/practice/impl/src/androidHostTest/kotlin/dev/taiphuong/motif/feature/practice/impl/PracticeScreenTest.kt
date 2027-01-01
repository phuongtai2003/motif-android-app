package dev.taiphuong.motif.feature.practice.impl

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val KEYBOARD_DP = 300
private const val MESSAGE = "Your guess couldn't be saved"
private const val MILLIS_UNTIL_MESSAGE_SHOWS = 1_000L
private const val MILLIS_AFTER_A_DOUBLE_TAP = 500L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class PracticeScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val intents = mutableListOf<PracticeIntent>()
    private var state by mutableStateOf(PracticeUiState())
    private val textBox = hasSetTextAction()
    private val isAnnounced = SemanticsMatcher("is announced") { node ->
        node.config.getOrNull(SemanticsProperties.LiveRegion) == LiveRegionMode.Polite
    }

    @Test
    fun `typed text is sent and Check leaves the text box`() {
        show(previewGuess.copy(text = ""))
        composeRule.onNodeWithText("Write the prompt that makes this design").assertIsDisplayed()
        composeRule.onNodeWithText("Check").assertIsNotEnabled()

        composeRule.onNode(textBox).performTextInput("A")
        state = state.copy(text = "A")
        composeRule.onNodeWithText("1/300").assertIsDisplayed()
        composeRule.onNodeWithText("Check").assertIsEnabled().performClick()

        assertEquals(listOf(PracticeIntent.ChangeText("A"), PracticeIntent.Check), intents)
        composeRule.onNode(textBox).assertIsNotFocused()
    }

    @Test
    fun `while the model reads it says so and only Another design can be used`() {
        composeRule.mainClock.autoAdvance = false
        show(previewGuess.copy(check = RunningCheck(isReadByModel = true)))

        composeRule.onNode(isAnnounced).assertTextEquals("The model reads your words")
        composeRule.onNode(textBox).assertDoesNotExist()
        composeRule.onNodeWithText("Check").assertDoesNotExist()
        composeRule.onNodeWithText("Another design").performClick()
        assertEquals(listOf<PracticeIntent>(PracticeIntent.ShowAnotherDesign), intents)
    }

    @Test
    fun `the result is announced once and each detail is read with its group`() {
        show(soupResult)

        composeRule.onNode(isAnnounced).assertTextEquals("6 of 15", "details found")
        composeRule.onNodeWithText("Your last 10 guesses: 48%").assertIsDisplayed()
        composeRule.onNodeWithText("Often left out: font, corners, space").assertIsDisplayed()
        listOf("You named", "You left out", "Your words").forEach {
            composeRule.onNode(hasText(it) and isHeading()).assertExists()
        }
        composeRule.onNodeWithContentDescription("You named: cream background").assertExists()
        composeRule.onNodeWithContentDescription("You left out: white panels").assertExists()
        composeRule.onAllNodesWithContentDescription("You", substring = true).assertCountEquals(15)
        composeRule.onNodeWithText(soupResult.text).assertExists()
        composeRule.onNodeWithText("Another design").assertDoesNotExist()
    }

    @Test
    fun `an empty group and an average that isn't there are left out`() {
        show(nothingFound.copy(checked = nothingFound.checked?.copy(past = null)))
        composeRule.onNodeWithText("You named").assertDoesNotExist()
        composeRule.onNodeWithText("You left out").assertExists()
        composeRule.onNodeWithText("Your last", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Often left out", substring = true).assertDoesNotExist()

        state = everythingFound
        composeRule.onNodeWithText("You named").assertExists()
        composeRule.onNodeWithText("You left out").assertDoesNotExist()
    }

    @Test
    fun `a second quick tap on Check doesn't reach the buttons of the result`() {
        composeRule.mainClock.autoAdvance = false
        show(previewGuess)
        state = soupResult
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithText("Next design").performClick()
        assertEquals(emptyList(), intents)

        composeRule.mainClock.advanceTimeBy(MILLIS_AFTER_A_DOUBLE_TAP)
        composeRule.onNodeWithText("Full prompt").performClick()
        composeRule.onNodeWithText("Next design").performClick()
        assertEquals(listOf(PracticeIntent.ShowPrompt, PracticeIntent.ShowAnotherDesign), intents)
    }

    @Test
    @Config(qualifiers = "w880dp-h400dp-xhdpi")
    fun `in two columns the message leaves the buttons of the result free`() = assertMessageLeavesButtonsFree()

    @Test
    fun `in one column the message leaves the buttons of the result free`() = assertMessageLeavesButtonsFree()

    @Test
    fun `without designs there is a hint and nothing to type`() {
        show(PracticeUiState())
        composeRule.onNodeWithText("No designs yet").assertDoesNotExist()

        state = PracticeUiState(isLoading = false)

        composeRule.onNodeWithText("No designs yet").assertIsDisplayed()
        composeRule.onNode(textBox).assertDoesNotExist()
    }

    @Test
    fun `with the keyboard the design stays in sight above a text of 300 characters`() {
        show(previewGuess.copy(text = "card ".repeat(60)))
        composeRule.onNode(textBox).performClick()

        composeRule.openKeyboard(KEYBOARD_DP)

        composeRule.onNodeWithText("Soup for a rainy day").assertIsDisplayed()
        composeRule.onNodeWithText("Check").assertIsDisplayed()
        composeRule.onAllNodesWithText("Practice").assertCountEquals(1)
    }

    private fun assertMessageLeavesButtonsFree() {
        composeRule.mainClock.autoAdvance = false
        val snackbarHostState = SnackbarHostState()
        composeRule.runOnUiThread {
            composeRule.activity.setContent {
                PracticeContent(soupResult, onIntent = { intents += it }, snackbarHostState = snackbarHostState)
                LaunchedEffect(Unit) { snackbarHostState.showSnackbar(MESSAGE) }
            }
        }
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_MESSAGE_SHOWS)
        composeRule.onNodeWithText(MESSAGE).assertIsDisplayed()

        composeRule.onNodeWithText("Full prompt").performClick()
        composeRule.onNodeWithText("Next design").performClick()

        assertEquals(listOf(PracticeIntent.ShowPrompt, PracticeIntent.ShowAnotherDesign), intents)
    }

    private fun show(first: PracticeUiState) {
        state = first
        composeRule.runOnUiThread {
            composeRule.activity.setContent { PracticePicture(state, onIntent = { intents += it }) }
        }
    }
}

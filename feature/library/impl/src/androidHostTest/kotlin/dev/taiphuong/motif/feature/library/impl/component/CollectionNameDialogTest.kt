package dev.taiphuong.motif.feature.library.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.AnnotatedString
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.rule.CollectionNameProblem
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class CollectionNameDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val confirmedNames = mutableListOf<String>()
    private val nameField get() = composeRule.onNode(hasSetTextAction())
    private val createButton get() = composeRule.onNodeWithText("Create")

    @Test
    fun `the button is off while the name is blank`() {
        show()

        createButton.assertIsNotEnabled()
        nameField.performTextInput("  ")
        createButton.assertIsNotEnabled()
        nameField.performTextInput("Music app")
        createButton.assertIsEnabled()
    }

    @Test
    fun `the counter shows the length, and a 31st character is not taken`() {
        val longestName = "a".repeat(30)
        show()

        nameField.performTextInput("Music")
        composeRule.onNodeWithText("5/30", useUnmergedTree = true).assertIsDisplayed()

        nameField.performTextReplacement(longestName)
        nameField.performTextInput("b")

        nameField.assert(hasText(longestName))
        composeRule.onNodeWithText("30/30", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "ar-rEG")
    fun `the counter has the digits of the phone`() {
        show()

        nameField.performTextInput("Music")
        composeRule.onNodeWithText("٥/٣٠", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `a tap on the button gives the typed text as it is`() {
        show()

        nameField.performTextInput(" Music app ")
        createButton.performClick()

        assertEquals(listOf(" Music app "), confirmedNames)
    }

    @Test
    fun `the action of the keyboard confirms the name once`() {
        show()
        nameField.performTextInput("Music app")

        nameField.performImeAction()

        assertEquals(listOf("Music app"), confirmedNames)
    }

    @Test
    fun `the action of the keyboard confirms nothing while the name is blank`() {
        show()
        nameField.performTextInput("  ")

        nameField.performImeAction()

        assertEquals(emptyList(), confirmedNames)
    }

    @Test
    fun `the action of the keyboard confirms the text that came in the same frame`() {
        show()
        nameField.performTextInput("Teh")
        val field = nameField.fetchSemanticsNode().config

        composeRule.runOnUiThread {
            field[SemanticsActions.SetText].action?.invoke(AnnotatedString("The"))
            field[SemanticsActions.OnImeAction].action?.invoke()
        }

        nameField.assert(hasText("The"))
        assertEquals(listOf("The"), confirmedNames)
    }

    @Test
    fun `an empty name has its error`() =
        assertError("Enter a name.", CollectionWriteResult.NameRefused(CollectionNameProblem.EMPTY))

    @Test
    fun `a taken name has its error`() = assertError(
        "You already have a collection with this name.",
        CollectionWriteResult.NameRefused(CollectionNameProblem.TAKEN),
    )

    @Test
    fun `a name with an invisible character has its error`() = assertError(
        "This name has an invisible character.",
        CollectionWriteResult.NameRefused(CollectionNameProblem.INVISIBLE_CHARACTER),
    )

    @Test
    fun `a name that can't be written has its error`() = assertError("Couldn't save.", CollectionWriteResult.Failed)

    @Test
    fun `without a refused name there is no error`() {
        show(lastResult = null)

        nameField.assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    @Test
    fun `the typed text stays when the screen is made again`() {
        val restoration = StateRestorationTester(composeRule)
        restoration.setContent { Dialog(lastResult = null) }
        nameField.performTextInput("Music app")

        restoration.emulateSavedInstanceStateRestore()

        nameField.assert(hasText("Music app"))
    }

    private fun assertError(text: String, lastResult: CollectionWriteResult) {
        show(lastResult)

        nameField.assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, text))
    }

    private fun show(lastResult: CollectionWriteResult? = null) = composeRule.setContent { Dialog(lastResult) }

    @Composable
    private fun Dialog(lastResult: CollectionWriteResult?) {
        MotifTheme(darkTheme = false) {
            CollectionNameDialog(
                title = "New collection",
                confirmLabel = "Create",
                lastResult = lastResult,
                onConfirm = { confirmedNames += it },
                onDismiss = {},
            )
        }
    }
}

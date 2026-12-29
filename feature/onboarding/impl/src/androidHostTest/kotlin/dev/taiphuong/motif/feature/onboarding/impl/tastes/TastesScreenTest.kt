package dev.taiphuong.motif.feature.onboarding.impl.tastes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.TasteFakes
import dev.taiphuong.motif.feature.onboarding.impl.isButton
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class TastesScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var state by mutableStateOf(filledTastes)
    private val intents = mutableListOf<TastesIntent>()

    @Test
    fun `each row is a button with the picks in their order and opens its part`() {
        showContent()
        composeRule.onNodeWithText("Tastes").assert(isHeading())
        composeRule.onNodeWithText(
            "After a change, Feed starts again with new designs. Designs you didn't save leave it.",
        ).assertIsDisplayed()

        val rows = mapOf(
            "Themes" to "Music, Travel",
            "Styles" to "Glassmorphism",
            "Color tones" to "Warm, Cool, Pastel",
            "Feel" to "Energetic and soft",
        )
        rows.forEach { (title, summary) ->
            composeRule.onNodeWithText(title).assertTextEquals(title, summary).assert(isButton).performClick()
        }

        assertEquals<List<TastesIntent>>(TastePart.entries.map(TastesIntent::Change), intents)
    }

    @Test
    fun `without picks the rows say so and Feel is balanced`() {
        state = emptyTastes
        showContent()

        composeRule.onAllNodes(hasText("Nothing picked yet")).assertCountEquals(3)
        composeRule.onNodeWithText("Feel").assertTextEquals("Feel", "Balanced")
    }

    @Test
    fun `each button asks its question and Back is sent`() {
        showContent()

        composeRule.onNodeWithText("Fill Feed again").assertTextEquals("Fill Feed again", "New designs, same tastes")
            .performClick()
        composeRule.onNodeWithText("Start over").performClick()
        composeRule.onNodeWithText("Reset everything I've taught Motif").performClick()
        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(TasteQuestion.entries.map(TastesIntent::Ask) + TastesIntent.GoBack, intents)
    }

    @Test
    fun `the question of Fill again has its text and both buttons`() = assertQuestion(
        question = TasteQuestion.FILL_AGAIN,
        title = "Fill Feed again?",
        text = "You get 20 new designs. Designs you didn't save leave Feed, and you can't get them back. " +
            "Your tastes stay as they are.",
        confirmLabel = "Fill again",
    )

    @Test
    fun `the question of Start over has its text and both buttons`() = assertQuestion(
        question = TasteQuestion.START_OVER,
        title = "Start over?",
        text = "You pick your themes, styles, colors and feel again. What Motif learned from your saves stays. " +
            "Then Feed starts again, and designs you didn't save leave it.",
        confirmLabel = "Start over",
    )

    @Test
    fun `the question of Reset has its text and both buttons`() = assertQuestion(
        question = TasteQuestion.RESET,
        title = "Reset everything I've taught Motif?",
        text = "This removes your picks and what Motif learned from your saves and from \"Not for me\". " +
            "Saved designs and collections stay. Feed starts again, and designs you didn't save leave it.",
        confirmLabel = "Reset",
    )

    @Test
    fun `Reset empties the rows and a failure of each kind has its own text`() {
        val fakes = TasteFakes(feel = Feel(energy = 0f))
        showScreen(fakes)

        fakes.settings.failsWrites = true
        tapAndConfirm("Fill Feed again", "Fill again")
        composeRule.onNodeWithText("Couldn't fill Feed again. Try again.").assertIsDisplayed()

        tapAndConfirm("Reset everything I've taught Motif", "Reset")
        composeRule.onNodeWithText("Couldn't reset. Try again.").assertIsDisplayed()
        composeRule.onNodeWithText("Music").assertIsDisplayed()

        fakes.settings.failsWrites = false
        tapAndConfirm("Reset everything I've taught Motif", "Reset")
        composeRule.onAllNodes(hasText("Nothing picked yet")).assertCountEquals(3)
        composeRule.onNodeWithText("Feel").assertTextEquals("Feel", "Balanced")
    }

    private fun assertQuestion(question: TasteQuestion, title: String, text: String, confirmLabel: String) {
        state = filledTastes.copy(question = question)
        showContent()

        composeRule.onNodeWithText(title).assertIsDisplayed()
        composeRule.onNodeWithText(text).assertIsDisplayed()
        composeRule.onNode(hasText(confirmLabel) and isInDialog).performClick()
        composeRule.onNode(hasText("Cancel") and isInDialog).performClick()

        assertEquals(listOf(TastesIntent.Confirm, TastesIntent.Dismiss), intents)
    }

    private fun tapAndConfirm(button: String, confirmLabel: String) {
        composeRule.onNodeWithText(button).performClick()
        composeRule.onNode(hasText(confirmLabel) and isInDialog).performClick()
    }

    private val isInDialog = hasAnyAncestor(isDialog())

    private fun showContent() = composeRule.setContent { TastesPicture(state, onIntent = { intents += it }) }

    private fun showScreen(fakes: TasteFakes) {
        val viewModel =
            TastesViewModel(fakes.tastes, fakes.settings, ChangeTaste(fakes.tastes, fakes.settings, fakes.oneAtATime))
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                TastesScreen(viewModel, onShowPart = {}, onShowStartOver = {}, onShowFeed = {}, onGoBack = {})
            }
        }
    }
}

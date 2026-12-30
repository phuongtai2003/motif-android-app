package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class OnboardingScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var state by mutableStateOf(OnboardingUiState())
    private val intents = mutableListOf<OnboardingIntent>()

    @Test
    fun `Welcome says that no account is needed and offers Start and Skip`() {
        show(OnboardingStep.WELCOME)

        composeRule.onNodeWithText("Designs that match your taste").assertIsDisplayed()
        composeRule.onNodeWithText("Press play. It works.").assertIsDisplayed()
        composeRule.onNodeWithText("Your choices stay on this phone. No account needed.").assertIsDisplayed()
        composeRule.onNodeWithText("Start").performClick()
        composeRule.onNodeWithText("Skip").performClick()

        assertEquals(listOf(OnboardingIntent.Start, OnboardingIntent.SkipAll), intents)
    }

    @Test
    fun `the player on Welcome can be pressed`() {
        show(OnboardingStep.WELCOME)

        composeRule.onNodeWithContentDescription("Play").performClick()

        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()
    }

    @Test
    fun `each step shows its title as a heading with the focus and its place among the dots`() {
        val titles = listOf(
            "What are you into?",
            "Which of these do you like?",
            "Pick your colors",
            "How should it feel?",
            "Which one do you prefer?",
        )
        show(OnboardingStep.WELCOME)

        titles.forEachIndexed { index, title ->
            state = stateOf(OnboardingStep.entries[index + 1])

            composeRule.onNodeWithText(title).assertIsDisplayed().assert(isHeading()).assertIsFocused()
            composeRule.onNodeWithContentDescription("Step ${index + 1} of 5").assertIsDisplayed()
        }
    }

    @Test
    fun `each option has its name and tells when it is picked and gets the tap`() {
        show(OnboardingStep.STYLES)

        composeRule.onAllNodes(isToggleable()).assertCountEquals(7)
        composeRule.onNodeWithText("Glassmorphism").assertIsOn()
        composeRule.onNodeWithText("Retro").performClick()

        assertEquals(listOf<OnboardingIntent>(OnboardingIntent.Toggle(Tag(TagKind.STYLE, "retro"))), intents)
    }

    @Test
    fun `the counter follows the picks and at the maximum only the picked ones can be tapped`() {
        show(stateOf(OnboardingStep.TONES).withPicks(music))
        composeRule.onNodeWithText("Pick 1 to 3").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").assertIsNotEnabled()

        state = state.withPicks(music, warm)
        composeRule.onNodeWithText("1 of 3 picked").assertIsDisplayed()
        composeRule.onNodeWithText("Continue").assertIsEnabled()

        state = stateOf(OnboardingStep.TONES)
        composeRule.onNodeWithText("3 of 3 picked. Tap one to swap it out.").assertIsDisplayed()
        composeRule.onNodeWithText("Warm").assertIsEnabled()
        composeRule.onNodeWithText("Neon").assertIsNotEnabled()
    }

    @Test
    fun `the sample card takes a press only in Feel`() {
        show(OnboardingStep.TONES)
        composeRule.onNodeWithText("Play it loud").assertDoesNotExist()

        state = stateOf(OnboardingStep.FEEL)

        composeRule.onNodeWithText("Play it loud").performClick().assertIsOn()
    }

    @Test
    fun `a slider reads five values and a screen reader keeps the value it sets`() {
        show(OnboardingStep.FEEL)

        val words = listOf(0f, 0.3f, 0.5f, 0.7f, 1f).map { energy ->
            state = state.copy(taste = state.taste.copy(feel = Feel(energy = energy)))
            composeRule.onNodeWithContentDescription("Calm to energetic").fetchSemanticsNode()
                .config[SemanticsProperties.StateDescription]
        }
        composeRule.onNodeWithContentDescription("Airy to compact").performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(20f) }
        composeRule.waitForIdle()

        assertEquals(listOf("Calm", "Rather calm", "Balanced", "Rather energetic", "Energetic"), words)
        assertEquals(
            listOf(OnboardingIntent.ShowFeel(Feel(energy = 1f, density = 0.2f)), OnboardingIntent.KeepFeel),
            intents,
        )
    }

    @Test
    fun `Back and Continue are buttons and Continue reads Done when the taste is changed later`() {
        show(OnboardingStep.THEMES)
        composeRule.onNodeWithContentDescription("Back").assert(isButton).performClick()
        composeRule.onNodeWithText("Continue").assert(isButton).performClick()

        state = state.copy(isChangingTaste = true)
        composeRule.onNodeWithText("Done").performClick()

        assertEquals(listOf(OnboardingIntent.Back, OnboardingIntent.Continue, OnboardingIntent.Continue), intents)
    }

    @Test
    fun `while the end is stored no button can be tapped`() {
        show(stateOf(OnboardingStep.WELCOME).copy(isFinishing = true))

        composeRule.onNodeWithText("Start").assertIsNotEnabled()
        composeRule.onNodeWithText("Skip").assertIsNotEnabled()
    }

    @Test
    fun `a pair is two named buttons and the tapped one is marked`() {
        show(OnboardingStep.THIS_OR_THAT)
        val firstAnswer = state.round!!.currentPair.first
        composeRule.onNodeWithText("Pair 1 of 5").assertIsDisplayed()
        composeRule.onAllNodes(isMarked).assertCountEquals(0)

        composeRule.onNodeWithText("Brutalist").assert(isButton).performClick()
        composeRule.onNodeWithText("Skip").assert(isButton).performClick()
        assertEquals(listOf(OnboardingIntent.Answer(firstAnswer), OnboardingIntent.SkipRound), intents)

        state = state.withMarkedAnswer()
        composeRule.onNodeWithText("Brutalist").assert(isMarked)
        composeRule.onAllNodes(isMarked).assertCountEquals(1)
    }

    @Test
    fun `Here's your taste names the taste in four buttons and shows five designs`() {
        show(OnboardingStep.YOUR_TASTE)

        composeRule.onNodeWithText("Here's your taste").assert(isHeading()).assertIsFocused()
        composeRule.onNodeWithText("Energetic and soft").assert(isButton).performClick()
        composeRule.onNodeWithText("Glassmorphism").assert(isButton).performClick()
        composeRule.onNodeWithText("Cool, Pastel").assert(isButton).performClick()
        composeRule.onNodeWithText("for Music, Travel").assert(isButton).performClick()
        composeRule.onNodeWithText("Looks good").performClick()

        assertEquals(5, state.tasteDesigns.size)
        state.tasteDesigns.forEach { design ->
            composeRule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(design.title))
        }
        val steps =
            listOf(OnboardingStep.FEEL, OnboardingStep.STYLES, OnboardingStep.TONES, OnboardingStep.THEMES)
        assertEquals(steps.map(OnboardingIntent::Change) + OnboardingIntent.Finish, intents)
    }

    @Test
    fun `Looks good waits for the designs and for the end`() {
        show(stateOf(OnboardingStep.YOUR_TASTE).copy(tasteDesigns = emptyList()))
        composeRule.onNodeWithText("Looks good").assertIsNotEnabled()

        state = stateOf(OnboardingStep.YOUR_TASTE)
        composeRule.onNodeWithText("Looks good").assertIsEnabled()

        state = state.copy(isFinishing = true)
        composeRule.onNodeWithText("Looks good").assertIsNotEnabled()
    }

    private val isMarked = SemanticsMatcher.expectValue(SemanticsProperties.Selected, true)

    private val isButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button)

    private fun OnboardingUiState.withPicks(vararg tags: Tag) = copy(taste = taste.copy(picks = Picks(tags.toList())))

    private fun show(step: OnboardingStep) = show(stateOf(step))

    private fun show(firstState: OnboardingUiState) {
        state = firstState
        composeRule.setContent { OnboardingPicture(state, onIntent = { intents += it }) }
    }
}

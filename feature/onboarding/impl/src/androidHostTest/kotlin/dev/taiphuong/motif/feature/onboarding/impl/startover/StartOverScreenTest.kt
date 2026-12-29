package dev.taiphuong.motif.feature.onboarding.impl.startover

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.usecase.ChangeTaste
import dev.taiphuong.motif.feature.onboarding.impl.TasteFakes
import dev.taiphuong.motif.feature.onboarding.impl.music
import dev.taiphuong.motif.feature.onboarding.impl.onePickOfEach
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MILLIS_BETWEEN_TAPS = 150L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class StartOverScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var state by mutableStateOf(startOverStateOf(OnboardingStep.THEMES))
    private val intents = mutableListOf<StartOverIntent>()
    private val fakes = TasteFakes()
    private var leaveCount = 0

    @Test
    fun `the steps have four dots and Continue reads Done on the last one`() {
        showContent()
        val steps = listOf(OnboardingStep.THEMES, OnboardingStep.STYLES, OnboardingStep.TONES, OnboardingStep.FEEL)

        steps.forEachIndexed { index, step ->
            state = startOverStateOf(step)

            composeRule.onNodeWithContentDescription("Step ${index + 1} of 4").assertIsDisplayed()
            composeRule.onNodeWithText(if (step == OnboardingStep.FEEL) "Done" else "Continue").assertIsEnabled()
        }
    }

    @Test
    fun `the counter is the one of onboarding and without a pick there is no way on`() {
        showContent()

        state = state.copy(taste = state.taste?.copy(picks = Picks(listOf(music))))
        composeRule.onNodeWithText("1 of 5 picked").assertIsDisplayed()

        state = state.copy(taste = state.taste?.copy(picks = Picks()))
        composeRule.onNodeWithText("Continue").assertIsNotEnabled()
    }

    @Test
    fun `Back and Continue are sent and while the end is stored Done is off`() {
        showContent()
        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Continue").performClick()

        state = startOverStateOf(OnboardingStep.FEEL).copy(isFinishing = true)
        composeRule.onNodeWithText("Done").assertIsNotEnabled()

        assertEquals(listOf(StartOverIntent.Back, StartOverIntent.Continue), intents)
    }

    @Test
    fun `the system Back goes to the step before`() {
        val viewModel = showScreen()
        viewModel.onIntent(StartOverIntent.Toggle(music))
        viewModel.onIntent(StartOverIntent.Continue)
        composeRule.onNodeWithContentDescription("Step 2 of 4").assertIsDisplayed()

        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }

        composeRule.onNodeWithContentDescription("Step 1 of 4").assertIsDisplayed()
        assertEquals(0, leaveCount)
    }

    @Test
    fun `a double tap on Continue in Color tones stops at the sliders and stores nothing`() {
        val viewModel = showScreen()
        onePickOfEach.tags.forEach { pick ->
            composeRule.waitForIdle()
            viewModel.onIntent(StartOverIntent.Toggle(pick))
            if (pick != onePickOfEach.tags.last()) viewModel.onIntent(StartOverIntent.Continue)
        }
        composeRule.onNodeWithContentDescription("Step 3 of 4").assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(1_000)
        val place = composeRule.onNodeWithText("Continue").fetchSemanticsNode().boundsInRoot.center
        composeRule.mainClock.autoAdvance = false

        tapAt(place)
        assertEquals(OnboardingStep.FEEL, viewModel.state.value.step)
        composeRule.mainClock.advanceTimeBy(MILLIS_BETWEEN_TAPS)
        tapAt(place)

        assertEquals(OnboardingStep.FEEL, viewModel.state.value.step)
        assertEquals(false, runBlocking { fakes.settings.wantsFreshFeed() })
        assertEquals(0, leaveCount)
    }

    @Test
    fun `an end that can't be stored says so and a second Done leaves`() {
        val viewModel = showScreen()
        onePickOfEach.tags.forEach { pick ->
            viewModel.onIntent(StartOverIntent.Toggle(pick))
            viewModel.onIntent(StartOverIntent.Continue)
        }
        composeRule.mainClock.advanceTimeBy(1_000)
        fakes.tastes.failsWrites = true

        composeRule.onNodeWithText("Done").performClick()
        composeRule.onNodeWithText("Couldn't save your choice. Try again.").assertIsDisplayed()
        assertEquals(0, leaveCount)

        fakes.tastes.failsWrites = false
        composeRule.onNodeWithText("Done").performClick()
        composeRule.waitForIdle()
        assertEquals(1, leaveCount)
    }

    private fun tapAt(place: Offset) {
        composeRule.onRoot().performTouchInput { click(place) }
        composeRule.waitForIdle()
    }

    private fun showContent() = composeRule.setContent { StartOverPicture(state, onIntent = { intents += it }) }

    private fun showScreen(): StartOverViewModel {
        val viewModel = StartOverViewModel(fakes.templates, ChangeTaste(fakes.tastes, fakes.settings, fakes.oneAtATime))
        composeRule.setContent {
            MotifTheme(darkTheme = false) { StartOverScreen(viewModel, onGoBack = { leaveCount++ }) }
        }
        return viewModel
    }
}

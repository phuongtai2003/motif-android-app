package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MILLIS_BETWEEN_TAPS = 150L
private const val WAIT_MILLIS = 10_000L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class QuickTapsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a double tap on Continue in Color tone stops at the sliders`() =
        assertDoubleTap("Continue", OnboardingStep.TONES, OnboardingStep.FEEL)

    @Test
    fun `a double tap on Continue in Feel stops at This or that`() =
        assertDoubleTap("Continue", OnboardingStep.FEEL, OnboardingStep.THIS_OR_THAT)

    @Test
    fun `a double tap on Skip in This or that stops at Here's your taste`() =
        assertDoubleTap("Skip", OnboardingStep.THIS_OR_THAT, OnboardingStep.YOUR_TASTE)

    private fun assertDoubleTap(button: String, from: OnboardingStep, to: OnboardingStep) {
        val viewModel = OnboardingFakes(from, onePickOfEach).viewModel()
        composeRule.setContent {
            MotifTheme(darkTheme = false) { OnboardingScreen(viewModel, onShowFeed = {}, onShowChooseModel = {}) }
        }
        composeRule.waitUntil(WAIT_MILLIS) {
            composeRule.onAllNodes(hasText(button) and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        val place = composeRule.onNodeWithText(button).fetchSemanticsNode().boundsInRoot.center
        composeRule.mainClock.autoAdvance = false

        tapAt(place)
        composeRule.waitUntil(WAIT_MILLIS) {
            composeRule.waitForIdle()
            viewModel.state.value.run { step == to && canTakeSecondTap }
        }
        composeRule.mainClock.advanceTimeBy(MILLIS_BETWEEN_TAPS)
        tapAt(place)

        assertEquals(to, viewModel.state.value.step)
        assertFalse(viewModel.state.value.isFinishing)
    }

    private val OnboardingUiState.canTakeSecondTap: Boolean
        get() = step != OnboardingStep.YOUR_TASTE || tasteDesigns.isNotEmpty()

    private fun tapAt(place: Offset) {
        composeRule.onRoot().performTouchInput { click(place) }
        composeRule.waitForIdle()
    }
}

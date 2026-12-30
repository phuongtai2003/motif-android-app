package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val FRAMES_FOR_A_NEW_STEP = 4

private object NoAnimations : MotionDurationScale {
    override val scaleFactor = 0f
}

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class NoAnimationsTest {
    @get:Rule
    val composeRule = createComposeRule(ComposeUiTestConfig(effectContext = NoAnimations))

    private var state by mutableStateOf(stateOf(OnboardingStep.THEMES))

    @Test
    fun `without animations the next step stands alone at once`() {
        composeRule.setContent { OnboardingPicture(state) }
        composeRule.mainClock.autoAdvance = false

        state = stateOf(OnboardingStep.STYLES)
        repeat(FRAMES_FOR_A_NEW_STEP) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
        }

        composeRule.onNodeWithText("Which of these do you like?").assertIsDisplayed()
        composeRule.onNodeWithText("What are you into?").assertDoesNotExist()
    }
}

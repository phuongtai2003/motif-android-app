package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class OnboardingScreenshotTest(private val step: OnboardingStep, private val look: PictureLook) {
    init {
        RuntimeEnvironment.setQualifiers("w${look.widthDp}dp-h${look.heightDp}dp-xhdpi")
        RuntimeEnvironment.setFontScale(look.fontScale)
    }

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun step() {
        composeRule.setContent { OnboardingPicture(stateOf(step).withMarkedAnswer(), look.isDark) }
        composeRule.onRoot().captureRoboImage("src/screenshots/androidHostTest/${look.pictureName(step)}.png")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun pictures(): List<Array<Any>> = stepsWithPicture.flatMap { step ->
            PictureLook.entries.map { look -> arrayOf(step, look) }
        }
    }
}

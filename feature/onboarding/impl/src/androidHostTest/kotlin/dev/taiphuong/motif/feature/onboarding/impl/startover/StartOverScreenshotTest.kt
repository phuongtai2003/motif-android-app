package dev.taiphuong.motif.feature.onboarding.impl.startover

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.impl.PictureLook
import dev.taiphuong.motif.feature.onboarding.impl.applyToPhone
import dev.taiphuong.motif.feature.onboarding.impl.picturePath
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class StartOverScreenshotTest(private val look: PictureLook) {
    init {
        look.applyToPhone()
    }

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun feel() {
        composeRule.setContent { StartOverPicture(startOverStateOf(OnboardingStep.FEEL), look.isDark) }
        composeRule.onRoot().captureRoboImage(picturePath(look.pictureName(START_OVER_PICTURE)))
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun pictures(): List<PictureLook> = PictureLook.entries
    }
}

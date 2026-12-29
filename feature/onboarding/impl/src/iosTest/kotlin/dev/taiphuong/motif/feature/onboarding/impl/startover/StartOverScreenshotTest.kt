package dev.taiphuong.motif.feature.onboarding.impl.startover

import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.impl.PictureLook
import dev.taiphuong.motif.feature.onboarding.impl.iosPicture
import kotlin.test.Test

class StartOverScreenshotTest {
    @Test
    fun feel() = PictureLook.entries.forEach { look ->
        iosPicture(look.pictureName(START_OVER_PICTURE), look) {
            StartOverPicture(startOverStateOf(OnboardingStep.FEEL), look.isDark)
        }
    }
}

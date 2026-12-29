package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import kotlin.test.Test

class OnboardingScreenshotTest {
    @Test
    fun welcome() = capture(OnboardingStep.WELCOME)

    @Test
    fun themes() = capture(OnboardingStep.THEMES)

    @Test
    fun styles() = capture(OnboardingStep.STYLES)

    @Test
    fun tones() = capture(OnboardingStep.TONES)

    @Test
    fun feel() = capture(OnboardingStep.FEEL)

    @Test
    fun thisOrThat() = capture(OnboardingStep.THIS_OR_THAT)

    @Test
    fun yourTaste() = capture(OnboardingStep.YOUR_TASTE)

    private fun capture(step: OnboardingStep) = PictureLook.entries.forEach { look ->
        iosPicture(look.pictureName(step), look.widthDp, look.heightDp, density = 2f, look.fontScale) {
            OnboardingPicture(stateOf(step).withMarkedAnswer(), look.isDark)
        }
    }
}

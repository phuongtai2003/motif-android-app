package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.taste.model.OnboardingStep

internal enum class PictureLook(
    val widthDp: Int = 412,
    val heightDp: Int = 915,
    val fontScale: Float = 1f,
    val isDark: Boolean = false,
) {
    LIGHT,
    DARK(isDark = true),
    WIDTH_360(widthDp = 360, heightDp = 800),
    WIDTH_600(widthDp = 600, heightDp = 960),
    WIDTH_1280(widthDp = 1280, heightDp = 800),
    LANDSCAPE(widthDp = 915, heightDp = 412),
    LARGE_FONT(fontScale = 2f),
    ;

    fun pictureName(step: OnboardingStep): String = "onboarding.${step.name.lowercase()}.${name.lowercase()}"
}

internal val stepsWithPicture = OnboardingStep.entries - OnboardingStep.DONE

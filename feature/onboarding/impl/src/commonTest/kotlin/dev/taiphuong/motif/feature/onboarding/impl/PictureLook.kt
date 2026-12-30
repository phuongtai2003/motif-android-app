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
    WIDTH_360_DARK(widthDp = 360, heightDp = 800, isDark = true),
    WIDTH_600_DARK(widthDp = 600, heightDp = 960, isDark = true),
    WIDTH_1280_DARK(widthDp = 1280, heightDp = 800, isDark = true),
    LANDSCAPE_DARK(widthDp = 915, heightDp = 412, isDark = true),
    LARGE_FONT_DARK(fontScale = 2f, isDark = true),
    ;

    fun pictureName(screen: String): String = "$screen.${name.lowercase()}"

    fun pictureName(step: OnboardingStep): String = pictureName("onboarding.${step.name.lowercase()}")
}

internal val stepsWithPicture = OnboardingStep.entries - OnboardingStep.DONE

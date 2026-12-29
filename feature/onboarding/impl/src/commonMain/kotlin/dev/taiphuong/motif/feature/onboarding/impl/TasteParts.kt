package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.api.TastePart
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_feel
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_styles
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_themes
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_tones
import org.jetbrains.compose.resources.StringResource

internal val TastePart.step: OnboardingStep
    get() = when (this) {
        TastePart.THEMES -> OnboardingStep.THEMES
        TastePart.STYLES -> OnboardingStep.STYLES
        TastePart.TONES -> OnboardingStep.TONES
        TastePart.FEEL -> OnboardingStep.FEEL
    }

internal val TastePart.title: StringResource
    get() = when (this) {
        TastePart.THEMES -> Res.string.onboarding_themes
        TastePart.STYLES -> Res.string.onboarding_styles
        TastePart.TONES -> Res.string.onboarding_tones
        TastePart.FEEL -> Res.string.onboarding_feel
    }

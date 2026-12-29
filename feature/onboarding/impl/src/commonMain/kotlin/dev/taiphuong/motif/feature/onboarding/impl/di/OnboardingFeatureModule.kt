package dev.taiphuong.motif.feature.onboarding.impl.di

import dev.taiphuong.motif.feature.onboarding.impl.OnboardingViewModel
import dev.taiphuong.motif.feature.onboarding.impl.changetaste.ChangeTasteViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val onboardingFeatureModule: Module = module {
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::ChangeTasteViewModel)
}

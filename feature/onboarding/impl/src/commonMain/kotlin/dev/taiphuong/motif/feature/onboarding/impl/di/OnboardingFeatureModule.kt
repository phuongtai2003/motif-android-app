package dev.taiphuong.motif.feature.onboarding.impl.di

import dev.taiphuong.motif.feature.onboarding.impl.OnboardingViewModel
import dev.taiphuong.motif.feature.onboarding.impl.changetaste.ChangeTasteViewModel
import dev.taiphuong.motif.feature.onboarding.impl.startover.StartOverViewModel
import dev.taiphuong.motif.feature.onboarding.impl.tastes.TastesViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val onboardingFeatureModule: Module = module {
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::ChangeTasteViewModel)
    viewModelOf(::StartOverViewModel)
    viewModelOf(::TastesViewModel)
}

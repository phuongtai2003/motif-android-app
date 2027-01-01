package dev.taiphuong.motif.feature.practice.impl.di

import dev.taiphuong.motif.feature.practice.impl.PracticeViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val practiceFeatureModule: Module = module {
    viewModelOf(::PracticeViewModel)
}

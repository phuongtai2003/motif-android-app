package dev.taiphuong.motif.feature.settings.impl

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsFeatureModule: Module = module {
    viewModelOf(::AppearanceViewModel)
    viewModelOf(::AiModelsViewModel)
    viewModelOf(::ChooseModelViewModel)
}

package dev.taiphuong.motif.feature.settings.impl.di

import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsViewModel
import dev.taiphuong.motif.feature.settings.impl.appearance.AppearanceViewModel
import dev.taiphuong.motif.feature.settings.impl.choosemodel.ChooseModelViewModel
import dev.taiphuong.motif.feature.settings.impl.home.SettingsViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsFeatureModule: Module = module {
    viewModelOf(::SettingsViewModel)
    viewModelOf(::AppearanceViewModel)
    viewModelOf(::AiModelsViewModel)
    viewModelOf(::ChooseModelViewModel)
}

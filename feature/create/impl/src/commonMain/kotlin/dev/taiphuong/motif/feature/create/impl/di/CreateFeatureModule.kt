package dev.taiphuong.motif.feature.create.impl.di

import dev.taiphuong.motif.feature.create.impl.CreateViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val createFeatureModule: Module = module {
    viewModelOf(::CreateViewModel)
}

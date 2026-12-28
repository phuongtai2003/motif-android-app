package dev.taiphuong.motif.feature.detail.impl.di

import dev.taiphuong.motif.feature.detail.impl.DetailViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val detailFeatureModule: Module = module {
    viewModelOf(::DetailViewModel)
}

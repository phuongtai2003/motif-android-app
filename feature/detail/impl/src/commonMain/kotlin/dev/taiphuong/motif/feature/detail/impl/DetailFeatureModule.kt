package dev.taiphuong.motif.feature.detail.impl

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val detailFeatureModule: Module = module {
    viewModelOf(::DetailViewModel)
}

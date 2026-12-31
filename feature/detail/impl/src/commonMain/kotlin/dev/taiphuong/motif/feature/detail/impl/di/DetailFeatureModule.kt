package dev.taiphuong.motif.feature.detail.impl.di

import dev.taiphuong.motif.feature.detail.impl.DetailViewModel
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptViewModel
import dev.taiphuong.motif.feature.detail.impl.reel.ReelViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val detailFeatureModule: Module = module {
    viewModelOf(::DetailViewModel)
    viewModelOf(::ReelViewModel)
    viewModelOf(::PromptViewModel)
}

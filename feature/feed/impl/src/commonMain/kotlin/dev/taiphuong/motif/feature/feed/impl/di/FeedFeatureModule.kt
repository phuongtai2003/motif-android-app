package dev.taiphuong.motif.feature.feed.impl.di

import dev.taiphuong.motif.feature.feed.impl.FeedViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val feedFeatureModule: Module = module {
    viewModelOf(::FeedViewModel)
}

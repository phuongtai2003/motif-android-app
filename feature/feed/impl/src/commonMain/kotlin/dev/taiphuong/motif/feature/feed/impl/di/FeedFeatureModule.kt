package dev.taiphuong.motif.feature.feed.impl.di

import dev.taiphuong.motif.feature.feed.api.LastPageOfFeed
import dev.taiphuong.motif.feature.feed.impl.FeedViewModel
import dev.taiphuong.motif.feature.feed.impl.lastpage.LastPageViewModel
import dev.taiphuong.motif.feature.feed.impl.navigation.LastPageEntry
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val feedFeatureModule: Module = module {
    viewModelOf(::FeedViewModel)
    viewModelOf(::LastPageViewModel)
    single { LastPageEntry() } bind LastPageOfFeed::class
}

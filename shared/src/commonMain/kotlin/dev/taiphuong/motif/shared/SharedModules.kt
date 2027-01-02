package dev.taiphuong.motif.shared

import dev.taiphuong.motif.data.design.di.designDataModule
import dev.taiphuong.motif.data.generation.di.generationDataModule
import dev.taiphuong.motif.data.practice.di.practiceDataModule
import dev.taiphuong.motif.data.settings.settingsDataModule
import dev.taiphuong.motif.data.taste.di.tasteDataModule
import dev.taiphuong.motif.data.widget.di.widgetDataModule
import dev.taiphuong.motif.domain.design.di.designDomainModule
import dev.taiphuong.motif.domain.generation.di.generationDomainModule
import dev.taiphuong.motif.domain.practice.di.practiceDomainModule
import dev.taiphuong.motif.domain.taste.di.tasteDomainModule
import dev.taiphuong.motif.domain.widget.di.widgetDomainModule
import dev.taiphuong.motif.feature.benchmark.impl.di.benchmarkFeatureModule
import dev.taiphuong.motif.feature.create.impl.di.createFeatureModule
import dev.taiphuong.motif.feature.detail.impl.di.detailFeatureModule
import dev.taiphuong.motif.feature.feed.impl.di.feedFeatureModule
import dev.taiphuong.motif.feature.library.impl.di.libraryFeatureModule
import dev.taiphuong.motif.feature.onboarding.impl.di.onboardingFeatureModule
import dev.taiphuong.motif.feature.practice.impl.di.practiceFeatureModule
import dev.taiphuong.motif.feature.settings.impl.di.settingsFeatureModule
import dev.taiphuong.motif.feature.widget.impl.di.widgetFeatureModule
import dev.taiphuong.motif.shared.start.MainViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

private val startModule: Module = module {
    viewModel { MainViewModel(get(), get(), get(), get(), get(), inject(), inject(), inject(), inject(), inject()) }
}

val sharedModules: List<Module> = listOf(
    startModule,
    designDataModule,
    generationDataModule,
    practiceDataModule,
    settingsDataModule,
    tasteDataModule,
    widgetDataModule,
    designDomainModule,
    generationDomainModule,
    practiceDomainModule,
    tasteDomainModule,
    widgetDomainModule,
    benchmarkFeatureModule,
    createFeatureModule,
    detailFeatureModule,
    feedFeatureModule,
    libraryFeatureModule,
    onboardingFeatureModule,
    practiceFeatureModule,
    settingsFeatureModule,
    widgetFeatureModule,
)

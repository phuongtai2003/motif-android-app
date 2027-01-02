package dev.taiphuong.motif.feature.widget.impl.di

import dev.taiphuong.motif.feature.widget.impl.addwidget.AddWidgetViewModel
import dev.taiphuong.motif.feature.widget.impl.designoftheday.DesignOfTheDayViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val widgetFeatureModule: Module = module {
    includes(widgetHomeScreenModule)
    viewModel { AddWidgetViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { DesignOfTheDayViewModel(get(), get(), get(), get(), get()) }
}

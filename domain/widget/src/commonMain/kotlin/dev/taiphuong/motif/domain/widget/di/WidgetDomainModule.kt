package dev.taiphuong.motif.domain.widget.di

import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.domain.widget.usecase.FollowSavedDesigns
import dev.taiphuong.motif.domain.widget.usecase.KeepForecastsFresh
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.domain.widget.usecase.ObserveDesignsOfTheDay
import org.koin.core.module.Module
import org.koin.dsl.module

val widgetDomainModule: Module = module {
    factory { AddWidget(get(), get(), get()) }
    factory { ObserveDesignsOfTheDay(get(), get()) }
    single { FollowSavedDesigns(get(), get(), get()) }
    single { KeepForecastsFresh(get(), get(), get()) }
    single { KeepWidgetsRight(get(), get(), get(), get()) }
}

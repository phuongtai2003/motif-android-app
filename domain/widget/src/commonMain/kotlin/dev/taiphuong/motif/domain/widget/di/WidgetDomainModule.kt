package dev.taiphuong.motif.domain.widget.di

import dev.taiphuong.motif.domain.widget.usecase.AddWidget
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import org.koin.core.module.Module
import org.koin.dsl.module

val widgetDomainModule: Module = module {
    factory { AddWidget(get(), get(), get()) }
    single { KeepWidgetsRight(get(), get(), get()) }
}

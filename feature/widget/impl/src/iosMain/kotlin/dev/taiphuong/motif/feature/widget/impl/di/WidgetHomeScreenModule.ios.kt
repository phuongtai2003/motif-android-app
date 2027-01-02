package dev.taiphuong.motif.feature.widget.impl.di

import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.feature.widget.impl.homescreen.IosHomeScreen
import dev.taiphuong.motif.feature.widget.impl.homescreen.IosWidgetPainter
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual val widgetHomeScreenModule: Module = module {
    single { IosHomeScreen(get(), get()) } bind HomeScreen::class
    single { IosWidgetPainter() } bind WidgetPainter::class
}

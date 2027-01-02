package dev.taiphuong.motif.feature.widget.impl.di

import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.WidgetPainter
import dev.taiphuong.motif.feature.widget.impl.InvisibleDisplay
import dev.taiphuong.motif.feature.widget.impl.OffScreenDisplay
import dev.taiphuong.motif.feature.widget.impl.OffScreenPainter
import dev.taiphuong.motif.feature.widget.impl.homescreen.AndroidHomeScreen
import dev.taiphuong.motif.feature.widget.impl.homescreen.AppInFront
import dev.taiphuong.motif.feature.widget.impl.homescreen.NextDayAlarm
import dev.taiphuong.motif.feature.widget.impl.homescreen.WidgetViews
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual val widgetHomeScreenModule: Module = module {
    single { AppInFront(androidContext()) }
    single { NextDayAlarm(androidContext()) }
    single { WidgetViews(androidContext()) }
    single { InvisibleDisplay(androidContext()) } bind OffScreenDisplay::class
    single { OffScreenPainter(get()) } bind WidgetPainter::class
    single {
        AndroidHomeScreen(androidContext(), get(), get(), get(), get<AppInFront>().isInFront)
    } bind HomeScreen::class
}

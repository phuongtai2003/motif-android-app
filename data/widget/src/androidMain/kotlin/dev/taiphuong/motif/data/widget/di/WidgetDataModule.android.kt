package dev.taiphuong.motif.data.widget.di

import dev.taiphuong.motif.data.widget.repository.FileHomeWidgetRepository
import dev.taiphuong.motif.data.widget.weather.HttpWeatherConnection
import dev.taiphuong.motif.data.widget.weather.OpenMeteoWeatherService
import dev.taiphuong.motif.data.widget.weather.WeatherConnection
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WeatherService
import kotlin.time.Clock
import okio.Path.Companion.toPath
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

private const val WIDGETS_FOLDER = "widgets"

actual val widgetDataModule: Module = module {
    single {
        val context = androidContext()
        FileHomeWidgetRepository(folder = { context.filesDir.absolutePath.toPath() / WIDGETS_FOLDER })
    } bind HomeWidgetRepository::class
    factory { HttpWeatherConnection() } bind WeatherConnection::class
    single { OpenMeteoWeatherService(get(), Clock.System::now) } bind WeatherService::class
}

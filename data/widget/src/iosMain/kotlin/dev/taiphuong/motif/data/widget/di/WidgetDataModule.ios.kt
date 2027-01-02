package dev.taiphuong.motif.data.widget.di

import dev.taiphuong.motif.data.widget.repository.FileHomeWidgetRepository
import dev.taiphuong.motif.data.widget.weather.OpenMeteoWeatherService
import dev.taiphuong.motif.data.widget.weather.UrlSessionWeatherConnection
import dev.taiphuong.motif.data.widget.weather.WeatherConnection
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.WeatherService
import kotlin.time.Clock
import kotlinx.cinterop.ExperimentalForeignApi
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey

private const val APP_GROUP = "group.dev.taiphuong.motif"
private const val WIDGETS_FOLDER = "widgets"

actual val widgetDataModule: Module = module {
    single { FileHomeWidgetRepository(folder = ::sharedWidgetFolder) } bind HomeWidgetRepository::class
    factory { UrlSessionWeatherConnection() } bind WeatherConnection::class
    single { OpenMeteoWeatherService(get(), Clock.System::now) } bind WeatherService::class
}

internal fun sharedWidgetFolder(): Path {
    val container = NSFileManager.defaultManager
        .containerURLForSecurityApplicationGroupIdentifier(APP_GROUP)
        ?.path
        ?: throw IOException("The shared folder can't be reached.")
    return ensureWidgetFolder(container.toPath())
}

internal fun ensureWidgetFolder(container: Path): Path {
    val folder = container / WIDGETS_FOLDER
    FileSystem.SYSTEM.createDirectories(folder)
    keepOutOfBackup(NSURL.fileURLWithPath(folder.toString()))
    return folder
}

@OptIn(ExperimentalForeignApi::class)
private fun keepOutOfBackup(folder: NSURL) {
    val values = folder.resourceValuesForKeys(listOf(NSURLIsExcludedFromBackupKey), error = null)
    if (values?.get(NSURLIsExcludedFromBackupKey) == true) return
    val isKeptOut = folder.setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    if (!isKeptOut) throw IOException("The widget folder can't be kept out of the backup.")
}

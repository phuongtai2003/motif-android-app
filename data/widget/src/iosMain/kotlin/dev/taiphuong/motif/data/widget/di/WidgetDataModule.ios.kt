package dev.taiphuong.motif.data.widget.di

import dev.taiphuong.motif.data.widget.repository.FileHomeWidgetRepository
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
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
}

internal fun sharedWidgetFolder(): Path {
    val container = NSFileManager.defaultManager
        .containerURLForSecurityApplicationGroupIdentifier(APP_GROUP)
        ?.path
        ?: throw IOException("The shared folder can't be reached.")
    return ensureWidgetFolder(container.toPath())
}

@OptIn(ExperimentalForeignApi::class)
internal fun ensureWidgetFolder(container: Path): Path {
    val folder = container / WIDGETS_FOLDER
    FileSystem.SYSTEM.createDirectories(folder)
    NSURL.fileURLWithPath(folder.toString())
        .setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    return folder
}

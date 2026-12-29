package dev.taiphuong.motif.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineScope
import okio.FileSystem
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

private const val DATA_STORE_FOLDER = "datastore"

fun applicationSupportFolder(): Path {
    val folders =
        NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, expandTilde = true)
    return (folders.first() as String).toPath()
}

fun createPreferencesDataStore(
    supportFolder: Path,
    fileName: String,
    scope: CoroutineScope,
    corruptionHandler: ReplaceFileCorruptionHandler<Preferences> =
        ReplaceFileCorruptionHandler { emptyPreferences() },
): DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath(
    corruptionHandler = corruptionHandler,
    scope = scope,
    produceFile = { (supportFolder / DATA_STORE_FOLDER).also(::makeFolderWithoutBackup) / fileName },
)

@OptIn(ExperimentalForeignApi::class)
private fun makeFolderWithoutBackup(folder: Path) {
    val isPlainFile = FileSystem.SYSTEM.metadataOrNull(folder)?.isRegularFile == true
    if (isPlainFile) FileSystem.SYSTEM.delete(folder)
    NSFileManager.defaultManager.createDirectoryAtPath(
        folder.toString(),
        withIntermediateDirectories = true,
        attributes = null,
        error = null,
    )
    NSURL.fileURLWithPath(folder.toString())
        .setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
}

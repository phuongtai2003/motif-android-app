package dev.taiphuong.motif.core.database.gate

import kotlinx.cinterop.ExperimentalForeignApi
import okio.Path
import okio.Path.Companion.toPath
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUserDomainMask

private const val DATABASE_FOLDER = "database"
private const val DATABASE_FILE = "motif.db"

internal class DatabaseFiles(private val supportFolder: Path = applicationSupportFolder()) {
    fun databaseFile(): Path = (supportFolder / DATABASE_FOLDER).also(::makeFolderWithoutBackup) / DATABASE_FILE

    @OptIn(ExperimentalForeignApi::class)
    private fun makeFolderWithoutBackup(folder: Path) {
        NSFileManager.defaultManager.createDirectoryAtPath(
            folder.toString(),
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        NSURL.fileURLWithPath(folder.toString())
            .setResourceValue(true, forKey = NSURLIsExcludedFromBackupKey, error = null)
    }
}

private fun applicationSupportFolder(): Path {
    val folders =
        NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, expandTilde = true)
    return (folders.first() as String).toPath()
}

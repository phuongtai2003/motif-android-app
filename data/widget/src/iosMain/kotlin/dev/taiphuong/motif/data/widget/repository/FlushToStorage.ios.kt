package dev.taiphuong.motif.data.widget.repository

import kotlinx.cinterop.ExperimentalForeignApi
import okio.FileSystem
import okio.IOException
import okio.Path
import okio.use
import platform.Foundation.NSFileHandle
import platform.Foundation.fileHandleForUpdatingAtPath

@OptIn(ExperimentalForeignApi::class)
internal actual fun flushToStorage(fileSystem: FileSystem, file: Path) {
    fileSystem.openReadWrite(file, mustExist = true).use { it.flush() }
    val handle = NSFileHandle.fileHandleForUpdatingAtPath(file.toString())
        ?: throw IOException("$file can't be opened for syncing.")
    val isFlushed = handle.synchronizeAndReturnError(null)
    handle.closeAndReturnError(null)
    if (!isFlushed) throw IOException("$file didn't reach the storage.")
}

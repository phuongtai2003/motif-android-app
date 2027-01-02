package dev.taiphuong.motif.data.widget.repository

import okio.FileSystem
import okio.Path
import okio.use

internal actual fun flushToStorage(fileSystem: FileSystem, file: Path) {
    fileSystem.openReadWrite(file, mustExist = true).use { it.flush() }
}

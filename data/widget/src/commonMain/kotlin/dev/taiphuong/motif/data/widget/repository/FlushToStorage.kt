package dev.taiphuong.motif.data.widget.repository

import okio.FileSystem
import okio.Path

internal expect fun flushToStorage(fileSystem: FileSystem, file: Path)

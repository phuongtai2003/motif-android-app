package dev.taiphuong.motif.core.database

import kotlin.random.Random
import okio.FileSystem
import okio.Path

internal fun newTestFolder(): Path {
    val folder = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-test-${Random.nextInt(Int.MAX_VALUE)}"
    FileSystem.SYSTEM.createDirectories(folder, mustCreate = true)
    return folder
}

package dev.taiphuong.motif.data.generation

import kotlin.random.Random
import okio.FileSystem
import okio.Path

internal fun newTestFolder(): Path {
    val folder = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "motif-test-${Random.nextInt(Int.MAX_VALUE)}"
    FileSystem.SYSTEM.createDirectories(folder, mustCreate = true)
    return folder
}

internal fun Path.writeBytes(bytes: ByteArray) {
    FileSystem.SYSTEM.write(this) { write(bytes) }
}

internal fun Path.writeModel(sizeBytes: Long) {
    FileSystem.SYSTEM.createDirectories(checkNotNull(parent))
    writeBytes(ByteArray(sizeBytes.toInt()))
}

internal fun Path.readBytes(): ByteArray = FileSystem.SYSTEM.read(this) { readByteArray() }

internal fun Path.exists(): Boolean = FileSystem.SYSTEM.exists(this)

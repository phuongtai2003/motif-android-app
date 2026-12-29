package dev.taiphuong.motif.data.generation.download

import dev.taiphuong.motif.data.generation.ioDispatcher
import dev.taiphuong.motif.data.generation.storage.sizeInBytes
import dev.taiphuong.motif.domain.generation.model.ModelInfo
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okio.Buffer
import okio.FileSystem
import okio.HashingSource
import okio.Path
import okio.use

private const val MAX_BYTES_PER_READ = 1024L * 1024

internal suspend fun Path.isIntactFileOf(info: ModelInfo): Boolean = withContext(ioDispatcher) {
    sizeInBytes() == info.sizeBytes && sha256() == info.sha256
}

private suspend fun Path.sha256(): String = HashingSource.sha256(FileSystem.SYSTEM.source(this)).use { file ->
    val block = Buffer()
    while (file.read(block, MAX_BYTES_PER_READ) >= 0) {
        currentCoroutineContext().ensureActive()
        block.clear()
    }
    file.hash.hex()
}

package dev.taiphuong.motif.data.generation

import dev.taiphuong.motif.domain.generation.ModelInfo
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

private const val BLOCK_BYTES = 1024 * 1024

internal suspend fun File.isIntactFileOf(info: ModelInfo): Boolean = withContext(Dispatchers.IO) {
    length() == info.sizeBytes && inputStream().use { it.sha256() } == info.sha256
}

private suspend fun InputStream.sha256(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    val block = ByteArray(BLOCK_BYTES)
    var readBytes = read(block)
    while (readBytes >= 0) {
        currentCoroutineContext().ensureActive()
        digest.update(block, 0, readBytes)
        readBytes = read(block)
    }
    return digest.digest().toHexString()
}

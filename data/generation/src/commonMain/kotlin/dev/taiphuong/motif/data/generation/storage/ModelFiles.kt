package dev.taiphuong.motif.data.generation.storage

import dev.taiphuong.motif.domain.generation.model.ModelInfo
import okio.FileSystem
import okio.IOException
import okio.Path

internal const val MODELS_FOLDER = "models"
private const val PARTIAL_FILE_ENDING = ".part"
private const val CPU_CACHE_FILE_ENDING = ".xnnpack_cache"

internal class ModelFiles(
    private val cacheFolder: () -> Path? = { null },
    private val filesFolder: () -> Path,
) {
    fun readyFile(info: ModelInfo): Path? = modelsFolder().resolve(info.fileName).takeIf { it.isCompleteFileOf(info) }

    fun partialFile(info: ModelInfo): Path {
        succeeds { FileSystem.SYSTEM.createDirectories(modelsFolder()) }
        return modelsFolder().resolve(info.partialFileName)
    }

    fun partialBytes(info: ModelInfo): Long = modelsFolder().resolve(info.partialFileName).sizeInBytes()

    fun install(info: ModelInfo): Boolean {
        val folder = modelsFolder()
        return succeeds {
            FileSystem.SYSTEM.atomicMove(folder.resolve(info.partialFileName), folder.resolve(info.fileName))
        }
    }

    fun deletePartial(info: ModelInfo) = deleteIfPossible(modelsFolder().resolve(info.partialFileName))

    fun delete(info: ModelInfo) {
        deletePartial(info)
        deleteIfPossible(modelsFolder().resolve(info.fileName))
        engineCacheFiles(info).forEach(::deleteIfPossible)
    }

    fun cpuCacheBytes(info: ModelInfo): Long =
        engineCacheFiles(info).filter { it.name.endsWith(CPU_CACHE_FILE_ENDING) }.sumOf { it.sizeInBytes() }

    private fun engineCacheFiles(info: ModelInfo): List<Path> =
        cacheFolder()?.let(FileSystem.SYSTEM::listOrNull).orEmpty()
            .filter { it.isRegularFile() && it.name.startsWith("${info.fileName}_") }

    private fun modelsFolder(): Path = filesFolder().resolve(MODELS_FOLDER)

    private val ModelInfo.partialFileName get() = fileName + PARTIAL_FILE_ENDING
}

internal fun Path.sizeInBytes(): Long = FileSystem.SYSTEM.metadataOrNull(this)?.size ?: 0

private fun Path.isCompleteFileOf(info: ModelInfo): Boolean =
    isRegularFile() && sizeInBytes() == info.sizeBytes && canBeRead()

private fun Path.isRegularFile(): Boolean = FileSystem.SYSTEM.metadataOrNull(this)?.isRegularFile == true

private fun Path.canBeRead(): Boolean = succeeds { FileSystem.SYSTEM.source(this).close() }

private fun deleteIfPossible(file: Path) {
    succeeds { FileSystem.SYSTEM.delete(file) }
}

private fun succeeds(fileOperation: () -> Unit): Boolean = try {
    fileOperation()
    true
} catch (_: IOException) {
    false
}

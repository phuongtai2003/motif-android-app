package dev.taiphuong.motif.data.generation

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.ModelInfo
import java.io.File
import javax.inject.Inject

private const val MODELS_FOLDER = "models"
private const val PARTIAL_FILE_ENDING = ".part"

internal class ModelFiles(
    private val cacheFolder: () -> File? = { null },
    private val externalFilesFolder: () -> File?,
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(
        cacheFolder = { context.cacheDir },
        externalFilesFolder = { context.getExternalFilesDir(null) },
    )

    fun readyFile(info: ModelInfo): File? =
        modelsFolder()?.resolve(info.fileName)?.takeIf { it.isCompleteFileOf(info) }

    fun partialFile(info: ModelInfo): File? = modelsFolder()?.also { it.mkdirs() }?.resolve(info.partialFileName)

    fun partialBytes(info: ModelInfo): Long = modelsFolder()?.resolve(info.partialFileName)?.length() ?: 0

    fun install(info: ModelInfo): Boolean {
        val folder = modelsFolder() ?: return false
        return folder.resolve(info.partialFileName).renameTo(folder.resolve(info.fileName))
    }

    fun deletePartial(info: ModelInfo) {
        modelsFolder()?.resolve(info.partialFileName)?.delete()
    }

    fun delete(info: ModelInfo) {
        deletePartial(info)
        modelsFolder()?.resolve(info.fileName)?.delete()
        engineCacheFiles(info).forEach { it.delete() }
    }

    private fun engineCacheFiles(info: ModelInfo): List<File> =
        cacheFolder()?.listFiles().orEmpty().filter { it.isFile && it.name.startsWith("${info.fileName}_") }

    private fun modelsFolder(): File? = externalFilesFolder()?.resolve(MODELS_FOLDER)

    private val ModelInfo.partialFileName get() = fileName + PARTIAL_FILE_ENDING

    private fun File.isCompleteFileOf(info: ModelInfo) = isFile && canRead() && length() == info.sizeBytes
}

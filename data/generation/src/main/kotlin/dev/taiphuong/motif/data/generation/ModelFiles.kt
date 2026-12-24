package dev.taiphuong.motif.data.generation

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.taiphuong.motif.domain.generation.ModelInfo
import java.io.File
import javax.inject.Inject

private const val MODELS_FOLDER = "models"

internal class ModelFiles(private val externalFilesFolder: () -> File?) {
    @Inject
    constructor(@ApplicationContext context: Context) : this({ context.getExternalFilesDir(null) })

    fun readyFile(info: ModelInfo): File? {
        val modelsFolder = externalFilesFolder()?.resolve(MODELS_FOLDER) ?: return null
        return modelsFolder.resolve(info.fileName).takeIf { it.isCompleteFileOf(info) }
    }

    private fun File.isCompleteFileOf(info: ModelInfo) = isFile && canRead() && length() == info.sizeBytes
}

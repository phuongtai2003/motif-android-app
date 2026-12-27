package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.ModelDownloadResult
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelRepository

class DownloadModel(private val modelRepository: ModelRepository) {
    suspend operator fun invoke(id: ModelId): ModelDownloadResult {
        val result = modelRepository.download(id)
        if (result == ModelDownloadResult.Started) modelRepository.answerModelChoice()
        return result
    }
}

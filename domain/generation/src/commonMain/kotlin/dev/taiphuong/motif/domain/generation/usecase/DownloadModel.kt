package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.ModelDownloadResult
import dev.taiphuong.motif.domain.generation.repository.ModelRepository

class DownloadModel(private val modelRepository: ModelRepository) {
    suspend operator fun invoke(id: ModelId): ModelDownloadResult {
        val result = modelRepository.download(id)
        if (result == ModelDownloadResult.Started) modelRepository.answerModelChoice()
        return result
    }
}

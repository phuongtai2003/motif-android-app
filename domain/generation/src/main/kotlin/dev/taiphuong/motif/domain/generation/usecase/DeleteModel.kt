package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.ModelEngine
import dev.taiphuong.motif.domain.generation.ModelId
import dev.taiphuong.motif.domain.generation.ModelRepository
import javax.inject.Inject

class DeleteModel @Inject constructor(private val modelRepository: ModelRepository, private val engine: ModelEngine) {
    suspend operator fun invoke(id: ModelId) {
        val pickedId = modelRepository.pickedFile()?.info?.id
        if (id == pickedId) engine.close()
        modelRepository.delete(id)
    }
}

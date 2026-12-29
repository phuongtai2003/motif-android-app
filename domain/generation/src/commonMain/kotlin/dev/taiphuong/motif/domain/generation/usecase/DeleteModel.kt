package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.model.ModelId
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class DeleteModel(private val modelRepository: ModelRepository, private val session: ModelSession) {
    suspend operator fun invoke(id: ModelId) = withContext(NonCancellable) {
        session.withModelClosed(id) { modelRepository.delete(id) }
    }
}

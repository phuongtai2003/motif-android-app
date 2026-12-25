package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.generation.ModelRepository
import dev.taiphuong.motif.domain.generation.ModelState
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class IsModelChoicePending @Inject constructor(private val modelRepository: ModelRepository) {
    suspend operator fun invoke(): Boolean = !modelRepository.isModelChoiceAnswered.first() && !hasReadyModel()

    private suspend fun hasReadyModel(): Boolean = modelRepository.models.first().any { it.state == ModelState.Ready }
}

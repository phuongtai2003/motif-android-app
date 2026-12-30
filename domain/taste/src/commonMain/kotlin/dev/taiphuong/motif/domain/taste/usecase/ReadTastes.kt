package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository

class ReadTastes(
    private val tasteRepository: TasteRepository,
    private val tasteSettingsRepository: TasteSettingsRepository,
) {
    suspend operator fun invoke(): Tastes? {
        val weights = tasteRepository.weights() ?: return null
        return Tastes(weights, tasteSettingsRepository.feel())
    }
}

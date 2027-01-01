package dev.taiphuong.motif.domain.practice.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.practice.repository.GuessRepository
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val NEWEST_DESIGNS = 100

class PickPracticeDesign(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
    private val guessRepository: GuessRepository,
) {
    suspend operator fun invoke(other: DesignId?, random: Random = Random.Default): Design? =
        withContext(Dispatchers.Default) {
            val designs = designRepository.newestNotHidden(NEWEST_DESIGNS).orEmpty()
                .mapNotNull { design ->
                    templateRepository.manifestOf(design.recipe)?.let {
                        design.copy(recipe = design.recipe.resolved(it))
                    }
                }
            val guessed = guessRepository.guessedDesigns().orEmpty()
            val otherDesigns = designs.filter { it.id != other }
            otherDesigns.filter { it.id !in guessed }.randomOrNull(random)
                ?: otherDesigns.randomOrNull(random)
                ?: designs.firstOrNull()
        }
}

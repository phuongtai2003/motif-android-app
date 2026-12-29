package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.ShuffleLocks
import dev.taiphuong.motif.domain.design.rule.ShuffleResult
import dev.taiphuong.motif.domain.design.rule.shuffleRecipe
import kotlin.random.Random

class ShuffleDesign(private val templateRepository: TemplateRepository) {
    suspend operator fun invoke(recipe: Recipe, locks: ShuffleLocks, random: Random = Random.Default): ShuffleResult =
        shuffleRecipe(recipe, locks, templateRepository.templates(), templateRepository.presets(), random)
}

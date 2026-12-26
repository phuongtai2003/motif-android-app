package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.ShuffleLocks
import dev.taiphuong.motif.domain.design.ShuffleResult
import dev.taiphuong.motif.domain.design.TemplateRepository
import dev.taiphuong.motif.domain.design.shuffleRecipe
import javax.inject.Inject
import kotlin.random.Random

class ShuffleDesign @Inject constructor(private val templateRepository: TemplateRepository) {
    suspend operator fun invoke(recipe: Recipe, locks: ShuffleLocks, random: Random = Random.Default): ShuffleResult =
        shuffleRecipe(recipe, locks, templateRepository.templates(), templateRepository.presets(), random)
}

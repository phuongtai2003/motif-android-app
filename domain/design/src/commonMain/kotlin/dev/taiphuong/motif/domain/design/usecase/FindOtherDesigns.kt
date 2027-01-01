package dev.taiphuong.motif.domain.design.usecase

import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.ALMOST_THE_SAME_COLOR_BELOW
import dev.taiphuong.motif.domain.design.rule.ShuffleLocks
import dev.taiphuong.motif.domain.design.rule.ShuffleResult
import dev.taiphuong.motif.domain.design.rule.colorDistance
import dev.taiphuong.motif.domain.design.rule.shuffleRecipe
import kotlin.random.Random

private const val OTHER_DESIGNS = 3
private const val MOST_TRIES = 100

class FindOtherDesigns(private val templateRepository: TemplateRepository) {
    suspend operator fun invoke(recipe: Recipe, random: Random = Random.Default): List<Recipe> {
        val manifest = templateRepository.manifestOf(recipe) ?: return emptyList()
        val design = recipe.resolved(manifest)
        val templates = templateRepository.templates()
        val presets = templateRepository.presets()
        val ownStyle = design.tags.firstNotNullOfOrNull { tag -> presets.styles.find { it.name == tag } }
        val stylePresets = if (ownStyle == null) presets else presets.copy(styles = listOf(ownStyle))
        val found = mutableListOf(design)
        var tries = 0
        while (found.size <= OTHER_DESIGNS && tries < MOST_TRIES) {
            val result = shuffleRecipe(design, ShuffleLocks(), templates, stylePresets, random)
            if (result is ShuffleResult.Shuffled && found.all { it.differsFrom(result.recipe) }) found += result.recipe
            tries++
        }
        return found.drop(1)
    }

    private fun Recipe.differsFrom(other: Recipe): Boolean =
        colorDistance(background(), other.background()) >= ALMOST_THE_SAME_COLOR_BELOW &&
            (
                tokens["font"] != other.tokens["font"] || tokens["radius"] != other.tokens["radius"] ||
                    blocks?.looks != other.blocks?.looks
                )

    private fun Recipe.background(): String = (tokens.getValue("bg") as TokenValue.Color).hex
}

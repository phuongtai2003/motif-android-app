package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random

private const val TASTE_DESIGNS = 5

fun planTaste(material: DesignMaterial, picks: Picks, tastes: Tastes, random: Random): List<Recipe> {
    val pickedMaterial = material.copy(presets = material.presets.onlyPicked(picks))
    val wish = PageWish(type = null, tastes, newestFirst = emptyList())
    return planDesigns(TASTE_DESIGNS, pickedMaterial, wish, random)
}

private fun Presets.onlyPicked(picks: Picks) = Presets(
    styles = styles.filter { it.name in picks.namesOf(TagKind.STYLE) },
    tones = tones.filter { it.name in picks.namesOf(TagKind.TONE) },
)

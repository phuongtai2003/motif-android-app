package dev.taiphuong.motif.feature.create.impl

import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.rule.sampleDesign

internal data class FoundWishes(
    val text: String,
    val wishes: DesignWishes,
    val styleSample: Recipe?,
    val palettes: List<Palette>,
)

internal fun DesignMaterial.foundWishes(text: String, wishes: DesignWishes) = FoundWishes(
    text = text,
    wishes = wishes,
    styleSample = styleSample(wishes),
    palettes = presets.tones.find { it.name == wishes.tone }?.palettes.orEmpty(),
)

private fun DesignMaterial.styleSample(wishes: DesignWishes): Recipe? {
    val style = wishes.styles.firstOrNull() ?: return null
    val picks = listOfNotNull(
        wishes.theme?.let { Tag(TagKind.THEME, it) },
        Tag(TagKind.STYLE, style),
        wishes.tone?.let { Tag(TagKind.TONE, it) },
    )
    return sampleDesign(this, Picks(picks), Feel())
}

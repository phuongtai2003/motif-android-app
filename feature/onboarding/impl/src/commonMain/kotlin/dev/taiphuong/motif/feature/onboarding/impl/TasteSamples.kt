package dev.taiphuong.motif.feature.onboarding.impl

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.rule.sampleDesign

internal fun DesignMaterial.tasteOptions() = TasteOptions(
    themes = texts.themes.map { it.name },
    styles = presets.styles.map { it.name },
    tones = presets.tones,
)

internal fun DesignMaterial.styleSamples(picks: Picks, feel: Feel): Map<String, Recipe> {
    val otherPicks = picks.tags.filter { it.kind != TagKind.STYLE }
    return presets.styles.associate { style ->
        style.name to sampleDesign(this, Picks(otherPicks + Tag(TagKind.STYLE, style.name)), feel)
    }
}

package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.ThemeTexts
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind

internal fun Recipe.tasteTags(presets: Presets, texts: ThemeTexts): Set<Tag> {
    val knownTags = texts.themes.map { Tag(TagKind.THEME, it.name) } +
        presets.styles.map { Tag(TagKind.STYLE, it.name) } +
        presets.tones.map { Tag(TagKind.TONE, it.name) }
    return knownTags.filter { it.name in tags }.toSet()
}

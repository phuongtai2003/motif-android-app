package dev.taiphuong.motif.feature.create.impl

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesKnownToModels
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.rule.sampleDesign

internal data class FoundWishes(
    val text: String,
    val read: DesignWishes,
    val wishes: DesignWishes,
    val choices: TileChoices,
) {
    val styleSample: Recipe? get() = wishes.styles.firstOrNull()?.let(choices.styleSamples::get)
    val palettes: List<Palette> get() = choices.tones.find { it.name == wishes.tone }?.palettes.orEmpty()

    fun canMakeType(canArrange: Boolean): Boolean = when (wishes.component) {
        null -> true
        ComponentType.WIDGET -> canArrange && wishes.widget != null
        else -> wishes.component in choices.typesFor(canArrange)
    }
}

internal data class TileChoices(
    val typesOfTemplates: List<ComponentType>,
    val themes: List<String>,
    val styleSamples: Map<String, Recipe>,
    val tones: List<TonePreset>,
) {
    fun typesFor(canArrange: Boolean): List<ComponentType> =
        if (canArrange) typesKnownToModels else typesOfTemplates
}

internal fun FoundWishes.choicesFor(wish: Wish, canArrange: Boolean): List<Choice> {
    val choicesOfApp = when (wish) {
        Wish.TYPE -> choices.typesFor(canArrange).map(Choice::Type)
        Wish.THEME -> choices.themes.map(Choice::Theme)
        Wish.STYLE -> choices.styleSamples.keys.map(Choice::Style)
        Wish.COLORS -> choices.tones.map { Choice.Tone(it.name) }
    }
    return choicesOfApp + Choice.FromTastes(wish)
}

internal fun DesignMaterial.foundWishes(text: String, read: DesignWishes, wishes: DesignWishes = read) = FoundWishes(
    text = text,
    read = read,
    wishes = wishes,
    choices = TileChoices(
        typesOfTemplates = ComponentType.entries.filter { type -> templates.any { it.type == type } },
        themes = texts.themes.map { it.name },
        styleSamples = styleSamples(wishes),
        tones = presets.tones,
    ),
)

private fun DesignMaterial.styleSamples(wishes: DesignWishes): Map<String, Recipe> {
    val theme = wishes.theme?.let { Tag(TagKind.THEME, it) }
    val tone = wishes.tone?.let { Tag(TagKind.TONE, it) }
    return presets.styles.associate { style ->
        style.name to sampleDesign(this, Picks(listOfNotNull(theme, Tag(TagKind.STYLE, style.name), tone)), Feel())
    }
}

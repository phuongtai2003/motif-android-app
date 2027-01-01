package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.Slots
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.model.Recipe

private class TemplateValues(val slots: Map<String, String>, val pressedScale: Float)

private val templateValues: Map<String, TemplateValues> = mapOf(
    "cta_button_01" to TemplateValues(
        slots = mapOf("LabelSlot" to "label", "SecondarySlot" to "secondary"),
        pressedScale = 0.94f,
    ),
    "music_card_03" to TemplateValues(
        slots = mapOf("TitleSlot" to "title", "SubtitleSlot" to "subtitle"),
        pressedScale = 0.88f,
    ),
    "sampler_01" to TemplateValues(
        slots = mapOf("TitleSlot" to "title", "BodySlot" to "body", "ActionSlot" to "action"),
        pressedScale = 0.94f,
    ),
)

internal class TemplatePieces(
    private val content: String,
    private val functions: List<String>,
    private val wordInBlurLines: String,
    private val blurFunction: String,
) {
    fun isBlurred(tokens: DesignTokens): Boolean = tokens.isBlurred() && wordInBlurLines in content

    fun contentFor(tokens: DesignTokens): String =
        if (isBlurred(tokens)) content else content.lines().filterNot { wordInBlurLines in it }.joinToString("\n")

    fun functionsFor(tokens: DesignTokens): List<String> =
        if (isBlurred(tokens)) functions + blurFunction else functions
}

internal fun templateValuesOf(recipe: Recipe, language: CodeLanguage): CodeValues {
    val tokens = recipe.toDesignTokens()
    val template = templateValues.getValue(recipe.template)
    val texts = Slots(recipe.slots)
    return CodeValues(
        language = language,
        ofPage = mapOf(
            "Background" to language.color(tokens.bg),
            "PanelColor" to language.color(tokens.surface.copy(alpha = tokens.surfaceAlpha)),
            "TextColor" to language.color(tokens.text),
            "Primary" to language.color(tokens.primary),
            "OnPrimary" to language.color(tokens.onPrimary),
            "Accent" to language.color(tokens.accent),
            "Corners" to language.corners(tokens.radius),
            "InnerCorners" to language.corners(tokens.radius * 0.7f),
            "PressMotion" to language.pressMotion(tokens.press),
        ),
        ofPanel = emptyMap(),
        literals = literalsOf(tokens, language) +
            ("PressedScale" to language.factor(template.pressedScale)) +
            template.slots.mapValues { (_, slot) -> language.text(texts[slot]) },
    )
}

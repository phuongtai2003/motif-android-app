package dev.taiphuong.motif.core.render.code.compose.templates

import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.Slots
import dev.taiphuong.motif.core.render.code.CodeValues
import dev.taiphuong.motif.core.render.code.compose.ComposeLanguage
import dev.taiphuong.motif.core.render.code.compose.kotlinText
import dev.taiphuong.motif.core.render.code.isBlurred
import dev.taiphuong.motif.core.render.code.literalsOf

internal class TemplatePieces(
    val slots: Map<String, String>,
    val pressedScale: String,
    val content: String,
    val functions: List<String>,
) {
    fun isBlurred(tokens: DesignTokens): Boolean = tokens.isBlurred() && "haze" in content
}

internal val templatePieces: Map<String, TemplatePieces> = mapOf(
    "cta_button_01" to ctaButton,
    "music_card_03" to musicCard,
    "sampler_01" to sampler,
)

internal fun TemplatePieces.contentFor(tokens: DesignTokens): String =
    if (isBlurred(tokens)) content else content.lines().filterNot { "haze" in it }.joinToString("\n")

internal fun TemplatePieces.functionsFor(tokens: DesignTokens): List<String> =
    if (isBlurred(tokens)) functions + blurredModifier else functions

internal fun TemplatePieces.valuesOf(tokens: DesignTokens, texts: Slots): CodeValues = CodeValues(
    language = ComposeLanguage,
    ofPage = mapOf(
        "Background" to ComposeLanguage.color(tokens.bg),
        "PanelColor" to ComposeLanguage.color(tokens.surface.copy(alpha = tokens.surfaceAlpha)),
        "TextColor" to ComposeLanguage.color(tokens.text),
        "Primary" to ComposeLanguage.color(tokens.primary),
        "OnPrimary" to ComposeLanguage.color(tokens.onPrimary),
        "Accent" to ComposeLanguage.color(tokens.accent),
        "Corners" to ComposeLanguage.corners(tokens.radius),
        "InnerCorners" to ComposeLanguage.corners(tokens.radius * 0.7f),
        "PressMotion" to ComposeLanguage.pressMotion(tokens.press),
    ),
    ofPanel = emptyMap(),
    literals = literalsOf(tokens, ComposeLanguage) +
        ("PressedScale" to pressedScale) +
        slots.mapValues { (_, slot) -> kotlinText(texts[slot]) },
)

private val blurredModifier = """
private fun Modifier.blurred(haze: HazeState) = clip(Corners).hazeBlur(
    input = HazeInput.Backdrop(haze),
    style = HazeBlurStyle {
        blurRadius(BlurRadius)
        noiseFactor(0f)
    },
)
"""

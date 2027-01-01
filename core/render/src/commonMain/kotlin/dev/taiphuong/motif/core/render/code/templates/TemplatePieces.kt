package dev.taiphuong.motif.core.render.code.templates

import dev.taiphuong.motif.core.render.DesignTokens
import dev.taiphuong.motif.core.render.Slots
import dev.taiphuong.motif.core.render.code.CodeValues
import dev.taiphuong.motif.core.render.code.code
import dev.taiphuong.motif.core.render.code.corners
import dev.taiphuong.motif.core.render.code.isBlurred
import dev.taiphuong.motif.core.render.code.kotlinText
import dev.taiphuong.motif.core.render.code.literalsOf
import dev.taiphuong.motif.core.render.code.pressMotion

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
    ofPage = mapOf(
        "Background" to tokens.bg.code(),
        "PanelColor" to tokens.surface.copy(alpha = tokens.surfaceAlpha).code(),
        "TextColor" to tokens.text.code(),
        "Primary" to tokens.primary.code(),
        "OnPrimary" to tokens.onPrimary.code(),
        "Accent" to tokens.accent.code(),
        "Corners" to corners(tokens.radius),
        "InnerCorners" to corners(tokens.radius * 0.7f),
        "PressMotion" to tokens.pressMotion(),
    ),
    ofPanel = emptyMap(),
    literals = literalsOf(tokens) +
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

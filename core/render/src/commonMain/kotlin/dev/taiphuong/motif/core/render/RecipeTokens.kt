package dev.taiphuong.motif.core.render

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.design.rule.strongestTextColor

private const val SMALLEST_TEXT_CONTRAST = 4.5

fun hexToColor(hex: String): Color = Color(0xFF000000 or hex.removePrefix("#").toLong(16))

fun Recipe.textColorOnBackground(): Color {
    val background = backgroundHex()
    val text = textHex()
    val isReadable = contrastRatio(text, background) >= SMALLEST_TEXT_CONTRAST
    return hexToColor(if (isReadable) text else strongestTextColor(background))
}

fun Recipe.toDesignTokens(): DesignTokens {
    val primary = hex("primary", fallback = "#444444")
    return DesignTokens(
        bg = hexToColor(backgroundHex()),
        surface = hexToColor(hex("surface", fallback = "#FFFFFF")),
        surfaceAlpha = number("surfaceAlpha", fallback = 100) / 100f,
        primary = hexToColor(primary),
        onPrimary = hexToColor(strongestTextColor(primary)),
        accent = hexToColor(hex("accent", fallback = "#888888")),
        text = hexToColor(textHex()),
        radius = number("radius", fallback = 0).dp,
        blur = number("blur", fallback = 0).dp,
        space = number("space", fallback = 16).dp,
        borderWidth = number("borderWidth", fallback = 0).dp,
        font = fontFamily(option("font", fallback = "sans")),
        press = pressAnimation(
            ease = option("pressEase", fallback = "spring"),
            durationMillis = number("pressDuration", fallback = 200),
        ),
    )
}

private fun Recipe.backgroundHex(): String = hex("bg", fallback = "#F5F5F5")

private fun Recipe.textHex(): String = hex("text", fallback = "#111111")

private fun Recipe.hex(name: String, fallback: String): String =
    (tokens[name] as? TokenValue.Color)?.hex ?: fallback

private fun Recipe.number(name: String, fallback: Int): Int =
    (tokens[name] as? TokenValue.Number)?.value ?: fallback

private fun Recipe.option(name: String, fallback: String): String =
    (tokens[name] as? TokenValue.Option)?.name ?: fallback

private fun fontFamily(name: String): FontFamily = when (name) {
    "serif" -> FontFamily.Serif
    "mono" -> FontFamily.Monospace
    else -> FontFamily.SansSerif
}

private fun pressAnimation(ease: String, durationMillis: Int): FiniteAnimationSpec<Float> = when (ease) {
    "smooth" -> tween(durationMillis, easing = FastOutSlowInEasing)
    "linear" -> tween(durationMillis, easing = LinearEasing)
    else -> spring(dampingRatio = 0.45f, stiffness = 500f)
}

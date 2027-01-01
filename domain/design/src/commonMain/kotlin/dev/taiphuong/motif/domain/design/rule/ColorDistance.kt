package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.math.cbrt
import kotlin.math.pow
import kotlin.math.sqrt

internal const val ALMOST_THE_SAME_COLOR_BELOW = 12.0
private val comparedColors = listOf("bg", "surface", "primary")

private const val D65_WHITE_X = 0.95047
private const val D65_WHITE_Z = 1.08883
private const val LAB_CUBE_ROOT_ABOVE = 216.0 / 24389.0
private const val LAB_LINEAR_SLOPE = 24389.0 / 27.0

fun Recipe.looksAlmostLike(other: Recipe): Boolean = template == other.template &&
    comparedColors.all { name ->
        val color = tokens[name] as? TokenValue.Color
        val otherColor = other.tokens[name] as? TokenValue.Color
        color == null || otherColor == null || colorDistance(color.hex, otherColor.hex) < ALMOST_THE_SAME_COLOR_BELOW
    }

internal fun colorDistance(first: String, second: String): Double =
    sqrt(toLab(first).zip(toLab(second)) { a, b -> (a - b).pow(2) }.sum())

private fun toLab(hex: String): List<Double> {
    val (r, g, b) = linearChannels(hex)
    val x = labCurve((0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / D65_WHITE_X)
    val y = labCurve(0.2126729 * r + 0.7151522 * g + 0.0721750 * b)
    val z = labCurve((0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / D65_WHITE_Z)
    return listOf(116 * y - 16, 500 * (x - y), 200 * (y - z))
}

private fun labCurve(value: Double): Double =
    if (value > LAB_CUBE_ROOT_ABOVE) cbrt(value) else (LAB_LINEAR_SLOPE * value + 16) / 116

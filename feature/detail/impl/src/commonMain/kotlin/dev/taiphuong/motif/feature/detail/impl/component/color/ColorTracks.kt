package dev.taiphuong.motif.feature.detail.impl.component.color

import androidx.compose.ui.graphics.Color

private const val DEGREES_BETWEEN_HUES = 60

internal fun hueTrack(): List<Color> =
    (0..360 step DEGREES_BETWEEN_HUES).map { hue -> Color.hsv(hue.toFloat(), saturation = 1f, value = 1f) }

internal fun saturationTrack(color: Hsv): List<Color> =
    listOf(color.copy(saturation = 0f).toColor(), color.copy(saturation = 1f).toColor())

internal fun brightnessTrack(color: Hsv): List<Color> =
    listOf(color.copy(brightness = 0f).toColor(), color.copy(brightness = 1f).toColor())

private fun Hsv.toColor(): Color = Color.hsv(hue, saturation, brightness)

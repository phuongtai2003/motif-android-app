package dev.taiphuong.motif.feature.detail.impl.component.color

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

internal data class Hsv(val hue: Float, val saturation: Float, val brightness: Float)

internal fun hexToColor(hex: String): Color = Color(0xFF000000 or hex.removePrefix("#").toLong(16))

internal fun hexToHsv(hex: String): Hsv {
    val (red, green, blue) = hexToColor(hex)
    val max = maxOf(red, green, blue)
    val range = max - minOf(red, green, blue)
    val sixths = when {
        range == 0f -> 0f
        max == red -> (green - blue) / range
        max == green -> (blue - red) / range + 2
        else -> (red - green) / range + 4
    }
    return Hsv(
        hue = (sixths * 60 + 360) % 360,
        saturation = if (max == 0f) 0f else range / max,
        brightness = max,
    )
}

internal fun hsvToHex(hsv: Hsv): String {
    val color = Color.hsv(hsv.hue, hsv.saturation, hsv.brightness)
    return "#" + (color.toArgb() and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')
}

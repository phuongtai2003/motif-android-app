package dev.taiphuong.motif.domain.design.rule

private class Band(val from: Double, val name: String)

private val neutrals = listOf(
    Band(0.0, "black"),
    Band(0.08, "charcoal"),
    Band(0.20, "dark gray"),
    Band(0.40, "gray"),
    Band(0.70, "light gray"),
    Band(0.90, "off-white"),
    Band(0.97, "white"),
)

private val hues = listOf(
    Band(0.0, "red"),
    Band(10.0, "orange"),
    Band(40.0, "amber"),
    Band(48.0, "yellow"),
    Band(65.0, "lime"),
    Band(85.0, "green"),
    Band(160.0, "teal"),
    Band(180.0, "cyan"),
    Band(190.0, "blue"),
    Band(245.0, "violet"),
    Band(285.0, "purple"),
    Band(300.0, "magenta"),
    Band(330.0, "pink"),
    Band(345.0, "red"),
)

fun colorName(hex: String): String {
    val (red, green, blue) = channels(hex).map { it / 255.0 }
    val max = maxOf(red, green, blue)
    val min = minOf(red, green, blue)
    val lightness = (max + min) / 2
    val saturation = saturation(max, min)
    if (saturation < 0.15 || lightness < 0.05 || lightness > 0.97) return neutrals.nameAt(lightness)

    val hue = hue(red, green, blue)
    return when {
        hue in 15.0..65.0 && lightness >= 0.88 -> "cream"
        hue in 5.0..55.0 && lightness < 0.22 -> "dark brown"
        hue in 5.0..55.0 && lightness < 0.42 -> "brown"
        else -> listOfNotNull(toneWord(saturation, lightness), hues.nameAt(hue)).joinToString(" ")
    }
}

private fun List<Band>.nameAt(value: Double): String = last { value >= it.from }.name

private fun toneWord(saturation: Double, lightness: Double): String? = when {
    lightness >= 0.80 -> "pale"
    lightness >= 0.62 -> "soft"
    lightness < 0.22 -> "dark"
    lightness < 0.40 -> "deep"
    saturation >= 0.75 -> "bright"
    saturation < 0.35 -> "muted"
    else -> null
}

private fun saturation(max: Double, min: Double): Double {
    if (max == min) return 0.0
    val sum = max + min
    return (max - min) / minOf(sum, 2 - sum)
}

private fun hue(red: Double, green: Double, blue: Double): Double {
    val max = maxOf(red, green, blue)
    val range = max - minOf(red, green, blue)
    val sixths = when (max) {
        red -> (green - blue) / range
        green -> (blue - red) / range + 2
        else -> (red - green) / range + 4
    }
    return (sixths * 60 + 360) % 360
}

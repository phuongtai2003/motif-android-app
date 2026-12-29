package dev.taiphuong.motif.domain.taste.model

enum class FeelChange(val sharpness: Float, val density: Float) {
    SOFTER_CORNERS(-0.1f, 0f),
    SHARPER_CORNERS(0.1f, 0f),
    MORE_SPACE(0f, -0.1f),
    LESS_SPACE(0f, 0.1f),
}

fun Feel.changedBy(change: FeelChange): Feel = copy(
    sharpness = (sharpness + change.sharpness).coerceIn(0f, 1f),
    density = (density + change.density).coerceIn(0f, 1f),
)

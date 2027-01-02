package dev.taiphuong.motif.domain.widget.model

enum class LiveTextName {
    TIME,
    WEEKDAY,
    MONTH,
    DAY,
    DAYS_LEFT,
    TEMPERATURE,
    HIGH_AND_LOW,
    SKY,
    SOURCE,
    HOUR,
    HOUR_SKY,
    HOUR_DEGREES,
}

data class TextPlate(
    val color: Int,
    val radius: Float,
    val left: Float,
    val top: Float,
    val height: Float,
)

data class LiveText(
    val name: LiveTextName,
    val left: Float,
    val baseline: Float,
    val width: Float,
    val size: Float,
    val isBold: Boolean,
    val letterSpacing: Float,
    val color: Int,
    val isCentered: Boolean,
    val isCapitals: Boolean,
    val plate: TextPlate?,
    val number: Int = 0,
)

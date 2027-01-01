package dev.taiphuong.motif.domain.generation.remix

const val LONGEST_WISH = 100

enum class RemixWish(val words: String, internal val meaning: String) {
    CALMER(
        words = "calmer",
        meaning = "To make it calmer, take each color of today and make it paler and less strong. Keep its hue. " +
            "A dark background stays dark. Use a thin border or none, and more space.",
    ),
    WARMER(
        words = "warmer",
        meaning = "To make it warmer, move each color of today toward red, orange and yellow. " +
            "A dark background stays dark. Only the colors change.",
    ),
    DARKER(
        words = "darker",
        meaning = "To make it darker, use a dark background, darker panels and light text. " +
            "Keep the hues of today. Only the colors change.",
    ),
    LIGHTER(
        words = "lighter",
        meaning = "To make it lighter, use a bright background, bright panels and dark text. " +
            "Keep the hues of today. Only the colors change.",
    ),
    BOLDER(
        words = "bolder",
        meaning = "To make it bolder, take each color of today and make it purer and stronger. " +
            "A dark background stays dark. Use a thick border.",
    ),
    MORE_PLAYFUL(
        words = "more playful",
        meaning = "To make it more playful, use happy colors that differ strongly from each other, " +
            "and round corners.",
    ),
}

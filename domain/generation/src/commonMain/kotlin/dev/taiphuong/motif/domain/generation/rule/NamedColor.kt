package dev.taiphuong.motif.domain.generation.rule

private val wordPattern = Regex("[a-z]+")

private val colorWords = setOf(
    "red",
    "orange",
    "yellow",
    "green",
    "blue",
    "purple",
    "violet",
    "indigo",
    "pink",
    "magenta",
    "fuchsia",
    "cyan",
    "teal",
    "turquoise",
    "aqua",
    "mint",
    "lime",
    "coral",
    "crimson",
    "scarlet",
    "maroon",
    "burgundy",
    "lavender",
    "lilac",
    "mauve",
    "navy",
    "brown",
    "beige",
    "ivory",
    "tan",
    "taupe",
    "khaki",
    "black",
    "white",
    "gray",
    "grey",
    "charcoal",
    "gold",
    "silver",
    "bronze",
)

internal fun namesColor(text: String): Boolean =
    wordPattern.findAll(text.lowercase()).any { it.value in colorWords }

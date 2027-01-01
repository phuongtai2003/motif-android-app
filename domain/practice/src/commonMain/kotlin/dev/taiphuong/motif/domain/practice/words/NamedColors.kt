package dev.taiphuong.motif.domain.practice.words

import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.rule.blendColors
import dev.taiphuong.motif.domain.design.rule.colorDistance
import dev.taiphuong.motif.domain.design.rule.colorName
import dev.taiphuong.motif.domain.practice.model.NamedColor
import dev.taiphuong.motif.domain.practice.model.Tone

private const val NEAR_BELOW = 24.0
private const val LOOKS_THE_SAME_BELOW = 6.0
private const val SHARE_OF_TONE = 0.6

private val hexOfColors = mapOf(
    "red" to "#DC2626",
    "crimson" to "#B91C1C",
    "scarlet" to "#DC2626",
    "burgundy" to "#5E1020",
    "maroon" to "#5E1414",
    "rust" to "#B7410E",
    "orange" to "#F97316",
    "coral" to "#FF7F50",
    "peach" to "#FFCBA4",
    "salmon" to "#FA8072",
    "amber" to "#F59E0B",
    "gold" to "#D9A521",
    "yellow" to "#FACC15",
    "mustard" to "#D4A017",
    "lemon" to "#FFF44F",
    "lime" to "#A3E635",
    "green" to "#22C55E",
    "olive" to "#6B7A3A",
    "sage" to "#7FB08A",
    "mint" to "#A7E8CF",
    "emerald" to "#10B981",
    "teal" to "#14A098",
    "turquoise" to "#40E0D0",
    "cyan" to "#22D3EE",
    "aqua" to "#7FDBE8",
    "blue" to "#3B82F6",
    "navy" to "#14204A",
    "indigo" to "#4338CA",
    "sky" to "#7DD3FC",
    "violet" to "#7C3AED",
    "purple" to "#8B2FD6",
    "plum" to "#5B2A5E",
    "lavender" to "#C4B5FD",
    "lilac" to "#D2B4E8",
    "magenta" to "#D946EF",
    "pink" to "#EC4899",
    "rose" to "#FB7185",
    "brown" to "#78350F",
    "chocolate" to "#4A2C20",
    "coffee" to "#4A3428",
    "tan" to "#D2B48C",
    "beige" to "#EFE3CF",
    "sand" to "#E3CDB6",
    "cream" to "#FFF6E5",
    "ivory" to "#FFFFF0",
    "white" to "#FFFFFF",
    "black" to "#0A0A0A",
    "charcoal" to "#2B2B2B",
    "gray" to "#8E8E93",
    "silver" to "#C0C0C0",
    "off-white" to "#F7F5F0",
)

private val colorsByWord = hexOfColors.keys.associateWith { it } + mapOf(
    "offwhite" to "off-white",
    "golden" to "gold",
    "grey" to "gray",
    "minty" to "mint",
    "reddish" to "red",
    "bluish" to "blue",
    "blueish" to "blue",
    "greenish" to "green",
    "yellowish" to "yellow",
    "pinkish" to "pink",
    "brownish" to "brown",
)

private val namesInTheApp = mapOf("gold" to "amber", "purple" to "violet")

private val tonesByWord =
    listOf("dark", "deep", "darkest", "midnight").associateWith { Tone.DARK } +
        listOf("light", "pale", "pastel", "soft", "lightest", "baby").associateWith { Tone.LIGHT }

private val partsThatStartWithText = listOf("field", "box", "button")

private val toneWords = tonesByWord.keys + setOf("bright", "muted")

internal fun colorsIn(words: List<String>, freeWords: List<String?>): List<NamedColor> =
    freeWords.mapIndexedNotNull { place, word ->
        colorNamed(word)?.let { name ->
            val wordsBefore = freeWords.take(place).takeLastWhile(::isToneOrColor)
            val tone = wordsBefore.mapNotNull { tonesByWord[it] }.lastOrNull()
            val namesBefore = wordsBefore.map { colorNamed(it) ?: it }
            NamedColor(
                hex = hexOf(name, tone),
                name = name,
                tone = tone,
                words = (namesBefore + name).joinToString(" "),
                allowedKinds = kindsAllowedBy(listOf(words.getOrNull(place + 1))),
            )
        }
    }

internal fun saysDarkWithoutColor(words: List<String?>): Boolean = words.indices.any { place ->
    words[place] == "dark" && words.drop(place + 1).takeWhile(::isToneOrColor).none { colorNamed(it) != null }
}

internal fun colorsNamedBy(colors: List<NamedColor>, hexByKind: Map<DetailKind, String>): Set<DetailKind> =
    colors.flatMap { color ->
        val allowed = hexByKind.filterKeys { it in color.allowedKinds }
        val nearest = allowed.values.filter { colorName(it) == color.words }
            .ifEmpty { allowed.values.filter { colorDistance(color.hex, it) < NEAR_BELOW || color.hasNameOf(it) } }
            .minByOrNull { colorDistance(color.hex, it) }
        if (nearest == null) emptySet() else allowed.filterValues { looksTheSame(it, nearest) }.keys
    }.toSet()

internal fun isTextAfterColor(words: List<String>, place: Int): Boolean =
    words[place].isFormOf("text") && colorNamed(words.getOrNull(place - 1)) != null &&
        partsThatStartWithText.none { words.getOrNull(place + 1)?.isFormOf(it) == true }

private fun isToneOrColor(word: String?): Boolean = word in toneWords || colorNamed(word) != null

private fun colorNamed(word: String?): String? =
    word?.let { colorsByWord.entries.find { (colorWord, _) -> it.isFormOf(colorWord) }?.value }

private fun hexOf(name: String, tone: Tone?): String {
    val hex = hexOfColors.getValue(name)
    return when (tone) {
        Tone.DARK -> blendColors("#000000", hex, SHARE_OF_TONE)
        Tone.LIGHT -> blendColors("#FFFFFF", hex, SHARE_OF_TONE)
        null -> hex
    }
}

private fun NamedColor.hasNameOf(hex: String): Boolean {
    if (name == null) return false
    val words = colorName(hex).split(' ')
    val toneOfName = if (words.size > 1) tonesByWord[words.first()] else null
    val hasOtherTone = tone != null && toneOfName != null && tone != toneOfName
    return !hasOtherTone && nameInTheApp(name) in words.map(::nameInTheApp)
}

private fun nameInTheApp(name: String): String = namesInTheApp[name] ?: name

private fun looksTheSame(first: String, second: String): Boolean =
    colorDistance(first, second) < LOOKS_THE_SAME_BELOW || colorName(first) == colorName(second)

package dev.taiphuong.motif.domain.design.rule

const val COLLECTION_NAME_MAX_LENGTH = 30

private const val ZERO_WIDTH_JOINER = "\u200D"
private const val EMOJI_SELECTOR = "\uFE0F"
private const val LEFT_RIGHT_ARROW = "\u2194"

private val symbolCategory = CharCategory.OTHER_SYMBOL
private val skinToneCategory = CharCategory.MODIFIER_SYMBOL
private val invisibleCategories = setOf(
    CharCategory.CONTROL,
    CharCategory.FORMAT,
    CharCategory.LINE_SEPARATOR,
    CharCategory.PARAGRAPH_SEPARATOR,
    CharCategory.SURROGATE,
)

enum class CollectionNameProblem { EMPTY, INVISIBLE_CHARACTER, TOO_LONG, TAKEN }

sealed interface CollectionNameCheck {
    data class Good(val name: String) : CollectionNameCheck

    data class Refused(val problem: CollectionNameProblem) : CollectionNameCheck
}

fun checkCollectionName(typedName: String, otherNames: List<String>): CollectionNameCheck {
    val name = typedName.trim()
    val isTaken = otherNames.any { it.equals(name, ignoreCase = true) }
    return when {
        name.isEmpty() -> CollectionNameCheck.Refused(CollectionNameProblem.EMPTY)
        name.hasInvisibleCharacter() -> CollectionNameCheck.Refused(CollectionNameProblem.INVISIBLE_CHARACTER)
        name.length > COLLECTION_NAME_MAX_LENGTH -> CollectionNameCheck.Refused(CollectionNameProblem.TOO_LONG)
        isTaken -> CollectionNameCheck.Refused(CollectionNameProblem.TAKEN)
        else -> CollectionNameCheck.Good(name)
    }
}

private fun String.hasInvisibleCharacter(): Boolean {
    val characters = wholeCharacters()
    return characters.indices.any { index ->
        categoryOf(characters[index]) in invisibleCategories && !characters.hasEmojiJoinerAt(index)
    }
}

internal fun String.wholeCharacters(): List<String> = indices
    .filterNot { index -> hasSurrogatePairAt(index - 1) }
    .map { index -> if (hasSurrogatePairAt(index)) substring(index, index + 2) else substring(index, index + 1) }

private fun String.hasSurrogatePairAt(index: Int): Boolean =
    index in 0..<lastIndex && this[index].isHighSurrogate() && this[index + 1].isLowSurrogate()

private fun List<String>.hasEmojiJoinerAt(index: Int): Boolean {
    if (this[index] != ZERO_WIDTH_JOINER || index == 0 || index == lastIndex) return false
    return endsEmoji(this[index - 1]) && startsEmoji(this[index + 1])
}

private fun endsEmoji(character: String): Boolean =
    character == EMOJI_SELECTOR || categoryOf(character) in setOf(symbolCategory, skinToneCategory)

private fun startsEmoji(character: String): Boolean =
    character == LEFT_RIGHT_ARROW || categoryOf(character) == symbolCategory

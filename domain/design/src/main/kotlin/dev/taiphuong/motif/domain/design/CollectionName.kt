package dev.taiphuong.motif.domain.design

const val COLLECTION_NAME_MAX_LENGTH = 30

private const val ZERO_WIDTH_JOINER = 0x200D
private const val EMOJI_SELECTOR = 0xFE0F
private const val LEFT_RIGHT_ARROW = 0x2194
private const val SYMBOL_TYPE = Character.OTHER_SYMBOL.toInt()
private const val SKIN_TONE_TYPE = Character.MODIFIER_SYMBOL.toInt()

private val invisibleTypes = setOf(
    Character.CONTROL.toInt(),
    Character.FORMAT.toInt(),
    Character.LINE_SEPARATOR.toInt(),
    Character.PARAGRAPH_SEPARATOR.toInt(),
    Character.SURROGATE.toInt(),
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
    val codePoints = codePoints().toArray()
    return codePoints.indices.any { index ->
        Character.getType(codePoints[index]) in invisibleTypes && !codePoints.hasEmojiJoinerAt(index)
    }
}

private fun IntArray.hasEmojiJoinerAt(index: Int): Boolean {
    if (this[index] != ZERO_WIDTH_JOINER || index == 0 || index == lastIndex) return false
    return endsEmoji(this[index - 1]) && startsEmoji(this[index + 1])
}

private fun endsEmoji(codePoint: Int): Boolean =
    codePoint == EMOJI_SELECTOR || Character.getType(codePoint) in setOf(SYMBOL_TYPE, SKIN_TONE_TYPE)

private fun startsEmoji(codePoint: Int): Boolean =
    codePoint == LEFT_RIGHT_ARROW || Character.getType(codePoint) == SYMBOL_TYPE

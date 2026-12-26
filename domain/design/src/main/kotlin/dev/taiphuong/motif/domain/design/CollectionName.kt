package dev.taiphuong.motif.domain.design

const val COLLECTION_NAME_MAX_LENGTH = 30

enum class CollectionNameProblem { EMPTY, TOO_LONG, TAKEN }

sealed interface CollectionNameCheck {
    data class Good(val name: String) : CollectionNameCheck

    data class Refused(val problem: CollectionNameProblem) : CollectionNameCheck
}

fun checkCollectionName(typedName: String, otherNames: List<String>): CollectionNameCheck {
    val name = typedName.trim()
    val isTaken = otherNames.any { it.equals(name, ignoreCase = true) }
    return when {
        name.isEmpty() -> CollectionNameCheck.Refused(CollectionNameProblem.EMPTY)
        name.length > COLLECTION_NAME_MAX_LENGTH -> CollectionNameCheck.Refused(CollectionNameProblem.TOO_LONG)
        isTaken -> CollectionNameCheck.Refused(CollectionNameProblem.TAKEN)
        else -> CollectionNameCheck.Good(name)
    }
}

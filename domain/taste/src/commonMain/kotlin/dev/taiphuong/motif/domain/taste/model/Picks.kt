package dev.taiphuong.motif.domain.taste.model

data class Picks(val tags: List<Tag> = emptyList()) {
    fun namesOf(kind: TagKind): List<String> = tags.filter { it.kind == kind }.map { it.name }

    fun canAdd(kind: TagKind): Boolean = namesOf(kind).size < kind.mostPicks

    fun toggled(tag: Tag): Picks = when {
        tag in tags -> Picks(tags - tag)
        canAdd(tag.kind) -> Picks(tags + tag)
        else -> this
    }
}

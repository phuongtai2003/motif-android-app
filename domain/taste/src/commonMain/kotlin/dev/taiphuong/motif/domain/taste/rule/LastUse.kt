package dev.taiphuong.motif.domain.taste.rule

internal fun <T> List<T>.designsSinceUseOf(item: T): Int {
    val place = indexOf(item)
    return if (place < 0) Int.MAX_VALUE else place
}

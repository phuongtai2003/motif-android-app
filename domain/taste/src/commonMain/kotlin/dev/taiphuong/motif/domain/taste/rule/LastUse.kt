package dev.taiphuong.motif.domain.taste.rule

import kotlin.random.Random

internal fun <T> List<T>.designsSinceUseOf(item: T): Int {
    val place = indexOf(item)
    return if (place < 0) Int.MAX_VALUE else place
}

internal fun <T> List<T>.pickUsedLongestAgo(usedNewestFirst: List<T>, random: Random): T =
    shuffled(random).maxBy { usedNewestFirst.designsSinceUseOf(it) }

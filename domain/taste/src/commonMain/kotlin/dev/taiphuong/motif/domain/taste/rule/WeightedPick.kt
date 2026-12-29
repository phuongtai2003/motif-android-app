package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random

private const val SHARE_THAT_FOLLOWS_WEIGHTS = 0.8
internal const val WEIGHT_WITHOUT_TASTE = 1.0

internal fun drawWeightsOfOneDesign(tastes: Tastes, random: Random): Map<Tag, Double> =
    if (random.nextDouble() < SHARE_THAT_FOLLOWS_WEIGHTS) tastes.weights else emptyMap()

internal fun Map<Tag, Double>.weightOf(kind: TagKind, name: String): Double =
    this[Tag(kind, name)] ?: WEIGHT_WITHOUT_TASTE

internal fun <T> List<T>.pickByWeight(random: Random, weightOf: (T) -> Double): T {
    val weightsUpToEach = map(weightOf).runningReduce(Double::plus)
    val point = random.nextDouble() * weightsUpToEach.last()
    return this[weightsUpToEach.indexOfFirst { point < it }]
}

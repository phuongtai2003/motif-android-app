package dev.taiphuong.motif.domain.taste.rule

private const val LEAST_WEIGHT = 0.1
private const val WEIGHT_OF_A_PICK = 10.0

fun tagWeight(isPicked: Boolean, learned: Double): Double {
    val pick = if (isPicked) WEIGHT_OF_A_PICK else 0.0
    return maxOf(LEAST_WEIGHT, WEIGHT_WITHOUT_TASTE + pick + learned)
}

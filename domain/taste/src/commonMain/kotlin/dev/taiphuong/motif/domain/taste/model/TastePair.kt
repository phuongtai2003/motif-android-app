package dev.taiphuong.motif.domain.taste.model

import dev.taiphuong.motif.domain.design.model.Recipe

data class TastePair(val first: PairSide, val second: PairSide)

data class PairSide(val recipe: Recipe, val answer: PairAnswer)

sealed interface PairAnswer {
    data class OfTag(val tag: Tag) : PairAnswer

    data class OfFeel(val change: FeelChange) : PairAnswer
}

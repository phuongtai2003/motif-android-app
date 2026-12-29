package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.rule.tagWeight

class FakeTasteRepository(learned: Map<Tag, Double> = emptyMap()) : TasteRepository {
    private val learnedByTag = learned.toMutableMap()
    private val lessons = mutableMapOf<DesignId, Lesson>()
    var failsReads = false

    override suspend fun weights(): Map<Tag, Double>? =
        if (failsReads) null else learnedByTag.mapValues { tagWeight(isPicked = false, learned = it.value) }

    override suspend fun learnFrom(design: DesignId, tags: Set<Tag>, lesson: Lesson) {
        val change = lesson.amount - (lessons[design]?.amount ?: 0.0)
        if (change == 0.0) return
        lessons[design] = lesson
        tags.forEach { learnedByTag[it] = (learnedByTag[it] ?: 0.0) + change }
    }
}

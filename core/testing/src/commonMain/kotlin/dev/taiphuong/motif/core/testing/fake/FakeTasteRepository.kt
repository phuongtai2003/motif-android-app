package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.rule.tagWeight

private const val LEARNED_FROM_AN_ANSWER = 0.5

class FakeTasteRepository(
    learned: Map<Tag, Double> = emptyMap(),
    private var picks: Picks = Picks(),
) : TasteRepository {
    private val learnedByTag = learned.toMutableMap()
    private val lessons = mutableMapOf<DesignId, Lesson>()
    var answers = emptyList<Tag>()
        private set
    var failsReads = false
    var failsWrites = false

    override suspend fun weights(): Map<Tag, Double>? {
        if (failsReads) return null
        return (learnedByTag.keys + picks.tags + answers).associateWith { tag ->
            val answered = answers.count { it == tag } * LEARNED_FROM_AN_ANSWER
            tagWeight(isPicked = tag in picks.tags, learned = (learnedByTag[tag] ?: 0.0) + answered)
        }
    }

    override suspend fun picks(): Picks? = if (failsReads) null else picks

    override suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult = write {
        picks = Picks(if (isPicked) picks.tags - tag + tag else picks.tags - tag)
    }

    override suspend fun replaceAnswers(tags: List<Tag>): TasteWriteResult = write { answers = tags }

    override suspend fun removePicks(): TasteWriteResult = write {
        picks = Picks()
        answers = emptyList()
    }

    override suspend fun learnFrom(design: DesignId, tags: Set<Tag>, lesson: Lesson) {
        val change = lesson.amount - (lessons[design]?.amount ?: 0.0)
        if (change == 0.0) return
        lessons[design] = lesson
        tags.forEach { learnedByTag[it] = (learnedByTag[it] ?: 0.0) + change }
    }

    private fun write(change: () -> Unit): TasteWriteResult {
        if (failsWrites) return TasteWriteResult.Failed
        change()
        return TasteWriteResult.Written
    }
}

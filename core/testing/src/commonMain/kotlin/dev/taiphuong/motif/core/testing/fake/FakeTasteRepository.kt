package dev.taiphuong.motif.core.testing.fake

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.rule.tagWeight
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

private const val LEARNED_FROM_AN_ANSWER = 0.5

class FakeTasteRepository(
    learned: Map<Tag, Double> = emptyMap(),
    picks: Picks = Picks(),
) : TasteRepository {
    private val picks = MutableStateFlow(picks)
    private val learnedByTag = learned.toMutableMap()
    private val lessons = mutableMapOf<DesignId, Lesson>()
    var answers = emptyList<Tag>()
        private set
    var failsReads = false
    var failsWrites = false

    override suspend fun weights(): Map<Tag, Double>? {
        if (failsReads) return null
        return (learnedByTag.keys + picks.value.tags + answers).associateWith { tag ->
            val answered = answers.count { it == tag } * LEARNED_FROM_AN_ANSWER
            tagWeight(isPicked = tag in picks.value.tags, learned = (learnedByTag[tag] ?: 0.0) + answered)
        }
    }

    override suspend fun picks(): Picks? = if (failsReads) null else picks.value

    override fun observePicks(): Flow<Picks> = picks.map { if (failsReads) Picks() else it }

    override suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult = write {
        picks.update { Picks(if (isPicked) it.tags - tag + tag else it.tags - tag) }
    }

    override suspend fun replaceAnswers(tags: List<Tag>): TasteWriteResult = write { answers = tags }

    override suspend fun removePicks(): TasteWriteResult = replacePicks(Picks())

    override suspend fun replacePicks(picks: Picks): TasteWriteResult = write {
        this.picks.update { picks }
        answers = emptyList()
    }

    override suspend fun forgetEverything(): TasteWriteResult = write {
        picks.update { Picks() }
        answers = emptyList()
        learnedByTag.clear()
        lessons.clear()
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

package dev.taiphuong.motif.data.taste.repository

import androidx.sqlite.SQLiteException
import dev.taiphuong.motif.core.database.dao.TasteDao
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.repository.TasteWriteResult
import dev.taiphuong.motif.domain.taste.rule.tagWeight
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val LEARNED_FROM_AN_ANSWER = 0.5
private val TagKind.nameOfAnswers: String get() = "${name}_ANSWER"
private val kindsOfAnswers = TagKind.entries.map { it.nameOfAnswers }

internal class RoomTasteRepository(
    private val tasteDao: TasteDao,
    private val currentTimeMillis: () -> Long,
) : TasteRepository {
    constructor(tasteDao: TasteDao) : this(tasteDao, { Clock.System.now().toEpochMilliseconds() })

    override suspend fun weights(): Map<Tag, Double>? = readOrNull {
        tasteDao.tagWeights()
            .mapNotNull { row -> row.toTag()?.let { tag -> tag to row } }
            .groupBy({ (tag, _) -> tag }, { (_, row) -> row })
            .mapValues { (_, rowsOfTag) -> weightOf(rowsOfTag) }
    }

    override suspend fun picks(): Picks? = readOrNull { picksOf(tasteDao.tagWeights()) }

    override fun observePicks(): Flow<Picks> = tasteDao.observeTagWeights()
        .map(::picksOf)
        .catch { error -> if (error is SQLiteException) emit(Picks()) else throw error }

    override suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult = write {
        tasteDao.setPickedAt(tag.kind.name, tag.name, if (isPicked) timeAfterLastPick() else null)
    }

    override suspend fun replaceAnswers(tags: List<Tag>): TasteWriteResult = write {
        val rows = tags.groupingBy { it }.eachCount().map { (tag, count) ->
            TagWeightEntity(tag.kind.nameOfAnswers, tag.name, learned = count * LEARNED_FROM_AN_ANSWER)
        }
        tasteDao.replaceAnswers(kindsOfAnswers, rows)
    }

    override suspend fun removePicks(): TasteWriteResult = write { tasteDao.removePicksAndAnswers(kindsOfAnswers) }

    override suspend fun replacePicks(picks: Picks): TasteWriteResult = write {
        val firstPickedAt = currentTimeMillis()
        val rows = picks.tags.mapIndexed { index, tag ->
            TagWeightEntity(tag.kind.name, tag.name, pickedAt = firstPickedAt + index)
        }
        tasteDao.replacePicks(kindsOfAnswers, rows)
    }

    override suspend fun forgetEverything(): TasteWriteResult = write { tasteDao.forgetEverything() }

    override suspend fun learnFrom(design: DesignId, tags: Set<Tag>, lesson: Lesson) {
        val rows = tags.map { TagWeightEntity(kind = it.kind.name, tag = it.name) }
        write { tasteDao.learnFrom(DesignLessonEntity(design.value, lesson.amount), rows) }
    }

    private suspend fun timeAfterLastPick(): Long {
        val lastPick = tasteDao.tagWeights().mapNotNull { it.pickedAt }.maxOrNull() ?: return currentTimeMillis()
        return maxOf(currentTimeMillis(), lastPick + 1)
    }

    private fun picksOf(rows: List<TagWeightEntity>): Picks =
        Picks(rows.filter { it.pickedAt != null }.sortedBy { it.pickedAt }.mapNotNull { it.toTag() })

    private fun weightOf(rows: List<TagWeightEntity>): Double =
        tagWeight(isPicked = rows.any { it.pickedAt != null }, learned = rows.sumOf { it.learned })

    private fun TagWeightEntity.toTag(): Tag? =
        TagKind.entries.find { kind == it.name || kind == it.nameOfAnswers }?.let { Tag(it, tag) }

    private inline fun <Result> readOrNull(read: () -> Result): Result? = try {
        read()
    } catch (_: SQLiteException) {
        null
    }

    private inline fun write(write: () -> Unit): TasteWriteResult = try {
        write()
        TasteWriteResult.Written
    } catch (_: SQLiteException) {
        TasteWriteResult.Failed
    }
}

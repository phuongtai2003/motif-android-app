package dev.taiphuong.motif.data.taste.repository

import androidx.sqlite.throwSQLiteException
import dev.taiphuong.motif.core.database.dao.TasteDao
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

private const val SQLITE_IOERR = 10
private const val SQLITE_FULL = 13

internal class FakeTasteDao : TasteDao {
    private val storedRows = MutableStateFlow(emptyList<TagWeightEntity>())
    var rows: List<TagWeightEntity>
        get() = storedRows.value
        set(rows) = storedRows.update { rows }
    var lessons = emptyList<DesignLessonEntity>()
    var failsReads = false
    var failsWrites = false

    override suspend fun tagWeights(): List<TagWeightEntity> = readable(rows)

    override fun observeTagWeights(): Flow<List<TagWeightEntity>> = storedRows.map(::readable)

    override suspend fun lessonAmount(designId: Long): Double? = lessons.find { it.designId == designId }?.amount

    override suspend fun replaceLesson(lesson: DesignLessonEntity) {
        checkWritable()
        lessons = lessons.filter { it.designId != lesson.designId } + lesson
    }

    override suspend fun insertWhenNew(tags: List<TagWeightEntity>) {
        checkWritable()
        rows = rows + tags.filter { new -> rows.none { it.kind == new.kind && it.tag == new.tag } }
    }

    override suspend fun addToLearned(kind: String, tag: String, change: Double) {
        rows = rows.map { if (it.kind == kind && it.tag == tag) it.copy(learned = it.learned + change) else it }
    }

    override suspend fun updatePickedAt(kind: String, tag: String, pickedAt: Long?) {
        rows = rows.map { if (it.kind == kind && it.tag == tag) it.copy(pickedAt = pickedAt) else it }
    }

    override suspend fun updateAnswered(kind: String, tag: String, answered: Double) {
        rows = rows.map { if (it.kind == kind && it.tag == tag) it.copy(answered = answered) else it }
    }

    override suspend fun clearAnswers() {
        checkWritable()
        rows = rows.map { it.copy(answered = 0.0) }
    }

    override suspend fun removePicksAndAnswers() {
        checkWritable()
        rows = rows.map { it.copy(pickedAt = null, answered = 0.0) }
    }

    override suspend fun deleteTagWeights() {
        checkWritable()
        rows = emptyList()
    }

    override suspend fun deleteLessons() {
        lessons = emptyList()
    }

    private fun readable(rows: List<TagWeightEntity>): List<TagWeightEntity> {
        if (failsReads) throwSQLiteException(SQLITE_IOERR, "disk I/O error")
        return rows
    }

    private fun checkWritable() {
        if (failsWrites) throwSQLiteException(SQLITE_FULL, "the disk is full")
    }
}

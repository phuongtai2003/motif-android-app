package dev.taiphuong.motif.data.taste.repository

import androidx.sqlite.throwSQLiteException
import dev.taiphuong.motif.core.database.dao.TasteDao
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity

private const val SQLITE_IOERR = 10
private const val SQLITE_FULL = 13

internal class FakeTasteDao(var rows: List<TagWeightEntity> = emptyList()) : TasteDao {
    var lessons = emptyList<DesignLessonEntity>()
    var failsReads = false
    var failsWrites = false

    override suspend fun tagWeights(): List<TagWeightEntity> {
        if (failsReads) throwSQLiteException(SQLITE_IOERR, "disk I/O error")
        return rows
    }

    override suspend fun lessonAmount(designId: Long): Double? = lessons.find { it.designId == designId }?.amount

    override suspend fun replaceLesson(lesson: DesignLessonEntity) {
        if (failsWrites) throwSQLiteException(SQLITE_FULL, "the disk is full")
        lessons = lessons.filter { it.designId != lesson.designId } + lesson
    }

    override suspend fun insertWhenNew(tags: List<TagWeightEntity>) {
        rows = rows + tags.filter { new -> rows.none { it.kind == new.kind && it.tag == new.tag } }
    }

    override suspend fun addToLearned(kind: String, tag: String, change: Double) {
        rows = rows.map { if (it.kind == kind && it.tag == tag) it.copy(learned = it.learned + change) else it }
    }
}

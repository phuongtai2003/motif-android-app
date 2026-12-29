package dev.taiphuong.motif.data.taste.repository

import androidx.sqlite.SQLiteException
import dev.taiphuong.motif.core.database.dao.TasteDao
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.rule.tagWeight

internal class RoomTasteRepository(private val tasteDao: TasteDao) : TasteRepository {
    override suspend fun weights(): Map<Tag, Double>? = try {
        tasteDao.tagWeights().mapNotNull { row -> row.toTag()?.let { it to row.weight() } }.toMap()
    } catch (_: SQLiteException) {
        null
    }

    override suspend fun learnFrom(design: DesignId, tags: Set<Tag>, lesson: Lesson) {
        val rows = tags.map { TagWeightEntity(kind = it.kind.name, tag = it.name) }
        try {
            tasteDao.learnFrom(DesignLessonEntity(design.value, lesson.amount), rows)
        } catch (_: SQLiteException) {
            return
        }
    }

    private fun TagWeightEntity.toTag(): Tag? = TagKind.entries.find { it.name == kind }?.let { Tag(it, tag) }

    private fun TagWeightEntity.weight(): Double = tagWeight(isPicked = pickedAt != null, learned = learned)
}

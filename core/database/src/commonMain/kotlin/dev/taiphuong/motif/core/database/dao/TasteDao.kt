package dev.taiphuong.motif.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity

@Dao
interface TasteDao {
    @Query("SELECT * FROM tag_weights")
    suspend fun tagWeights(): List<TagWeightEntity>

    @Transaction
    suspend fun learnFrom(lesson: DesignLessonEntity, tags: List<TagWeightEntity>) {
        val change = lesson.amount - (lessonAmount(lesson.designId) ?: 0.0)
        if (change == 0.0) return
        replaceLesson(lesson)
        insertWhenNew(tags)
        tags.forEach { addToLearned(it.kind, it.tag, change) }
    }

    @Transaction
    suspend fun setPickedAt(kind: String, tag: String, pickedAt: Long?) {
        insertWhenNew(listOf(TagWeightEntity(kind, tag)))
        updatePickedAt(kind, tag, pickedAt)
    }

    @Transaction
    suspend fun replaceAnswers(kinds: List<String>, answers: List<TagWeightEntity>) {
        deleteKinds(kinds)
        insertWhenNew(answers)
    }

    @Transaction
    suspend fun removePicksAndAnswers(kindsOfAnswers: List<String>) {
        deleteKinds(kindsOfAnswers)
        clearPicks()
    }

    @Query("SELECT amount FROM design_lessons WHERE designId = :designId")
    suspend fun lessonAmount(designId: Long): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun replaceLesson(lesson: DesignLessonEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWhenNew(tags: List<TagWeightEntity>)

    @Query("UPDATE tag_weights SET learned = learned + :change WHERE kind = :kind AND tag = :tag")
    suspend fun addToLearned(kind: String, tag: String, change: Double)

    @Query("UPDATE tag_weights SET pickedAt = :pickedAt WHERE kind = :kind AND tag = :tag")
    suspend fun updatePickedAt(kind: String, tag: String, pickedAt: Long?)

    @Query("UPDATE tag_weights SET pickedAt = NULL")
    suspend fun clearPicks()

    @Query("DELETE FROM tag_weights WHERE kind IN (:kinds)")
    suspend fun deleteKinds(kinds: List<String>)
}

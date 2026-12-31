package dev.taiphuong.motif.core.database.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import dev.taiphuong.motif.core.database.entity.DesignLessonEntity
import dev.taiphuong.motif.core.database.entity.TagWeightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TasteDao {
    @Query("SELECT * FROM tag_weights")
    suspend fun tagWeights(): List<TagWeightEntity>

    @Query("SELECT * FROM tag_weights")
    fun observeTagWeights(): Flow<List<TagWeightEntity>>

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
    suspend fun replaceAnswers(answers: List<TagWeightEntity>) {
        clearAnswers()
        insertWhenNew(answers)
        answers.forEach { updateAnswered(it.kind, it.tag, it.answered) }
    }

    @Transaction
    suspend fun replacePicks(picks: List<TagWeightEntity>) {
        removePicksAndAnswers()
        insertWhenNew(picks)
        picks.forEach { updatePickedAt(it.kind, it.tag, it.pickedAt) }
    }

    @Transaction
    suspend fun forgetEverything() {
        deleteTagWeights()
        deleteLessons()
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

    @Query("UPDATE tag_weights SET answered = :answered WHERE kind = :kind AND tag = :tag")
    suspend fun updateAnswered(kind: String, tag: String, answered: Double)

    @Query("UPDATE tag_weights SET answered = 0")
    suspend fun clearAnswers()

    @Query("UPDATE tag_weights SET pickedAt = NULL, answered = 0")
    suspend fun removePicksAndAnswers()

    @Query("DELETE FROM tag_weights")
    suspend fun deleteTagWeights()

    @Query("DELETE FROM design_lessons")
    suspend fun deleteLessons()
}

package dev.taiphuong.motif.domain.taste.repository

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import kotlinx.coroutines.flow.Flow

interface TasteRepository {
    suspend fun weights(): Map<Tag, Double>?

    suspend fun picks(): Picks?

    fun observePicks(): Flow<Picks>

    suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult

    suspend fun replaceAnswers(tags: List<Tag>): TasteWriteResult

    suspend fun removePicks(): TasteWriteResult

    suspend fun replacePicks(picks: Picks): TasteWriteResult

    suspend fun forgetEverything(): TasteWriteResult

    suspend fun learnFrom(design: DesignId, tags: Set<Tag>, lesson: Lesson)
}

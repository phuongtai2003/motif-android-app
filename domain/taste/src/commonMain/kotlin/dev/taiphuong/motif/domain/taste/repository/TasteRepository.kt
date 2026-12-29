package dev.taiphuong.motif.domain.taste.repository

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.model.Tag

interface TasteRepository {
    suspend fun weights(): Map<Tag, Double>?

    suspend fun learnFrom(design: DesignId, tags: Set<Tag>, lesson: Lesson)
}

package dev.taiphuong.motif.domain.taste.model

import dev.taiphuong.motif.core.model.CollectionId
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Recipe

sealed interface DesignRating {
    data class Save(val design: DesignId) : DesignRating

    data class Unsave(val design: DesignId) : DesignRating

    data class SaveCopy(val parent: DesignId, val recipe: Recipe) : DesignRating

    data class SaveCreated(val recipe: Recipe, val userPrompt: String) : DesignRating

    data class SaveInCollection(val design: DesignId, val collection: CollectionId) : DesignRating

    data class NotForMe(val design: DesignId) : DesignRating

    data class UndoNotForMe(val design: DesignId) : DesignRating
}

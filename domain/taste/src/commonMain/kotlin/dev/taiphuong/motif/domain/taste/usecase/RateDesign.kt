package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.CollectionRepository
import dev.taiphuong.motif.domain.design.repository.CollectionWriteResult
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.model.Lesson
import dev.taiphuong.motif.domain.taste.repository.TasteRepository
import dev.taiphuong.motif.domain.taste.rule.tasteTags
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class RateDesign(
    private val designRepository: DesignRepository,
    private val collectionRepository: CollectionRepository,
    private val templateRepository: TemplateRepository,
    private val tasteRepository: TasteRepository,
) {
    private val oneAtATime = Mutex()

    suspend operator fun invoke(rating: DesignRating): DesignWriteResult = withContext(NonCancellable) {
        oneAtATime.withLock { rate(rating) }
    }

    private suspend fun rate(rating: DesignRating): DesignWriteResult = when (rating) {
        is DesignRating.Save -> teachSaved(rating.design) { designRepository.save(rating.design) }

        is DesignRating.SaveInCollection -> teachSaved(rating.design) { addToCollection(rating) }

        is DesignRating.Unsave -> takeBack(rating.design)

        is DesignRating.SaveCopy -> teachNew(rating.recipe) {
            designRepository.saveCopy(rating.parent, rating.recipe)
        }

        is DesignRating.SaveCreated -> teachNew(rating.recipe) {
            designRepository.saveCreated(rating.recipe, rating.userPrompt)
        }

        is DesignRating.NotForMe -> teachNotForMe(rating.design)

        is DesignRating.UndoNotForMe -> undoNotForMe(rating.design)
    }

    private suspend fun teachSaved(id: DesignId, write: suspend () -> DesignWriteResult): DesignWriteResult {
        val designBefore = designRepository.design(id)
        val result = write()
        val isNewlySaved = result is DesignWriteResult.Written && designBefore?.isSaved == false
        if (isNewlySaved) learnFrom(id, designBefore.recipe, Lesson.SAVED)
        return result
    }

    private suspend fun takeBack(id: DesignId): DesignWriteResult {
        val design = designRepository.design(id)
        val result = designRepository.unsave(id)
        if (result is DesignWriteResult.Written && design != null) learnFrom(id, design.recipe, Lesson.NOTHING)
        return result
    }

    private suspend fun teachNew(recipe: Recipe, write: suspend () -> DesignWriteResult): DesignWriteResult {
        val result = write()
        if (result is DesignWriteResult.Written) learnFrom(result.id, recipe, Lesson.SAVED)
        return result
    }

    private suspend fun teachNotForMe(id: DesignId): DesignWriteResult {
        val design = designRepository.design(id)
        if (design == null || design.isSaved) return DesignWriteResult.Failed
        val result = designRepository.hide(id)
        if (result is DesignWriteResult.Written) learnFrom(id, design.recipe, Lesson.NOT_FOR_ME)
        return result
    }

    private suspend fun undoNotForMe(id: DesignId): DesignWriteResult {
        val design = designRepository.design(id)
        val result = designRepository.show(id)
        val isStillUnsaved = result is DesignWriteResult.Written && design?.isSaved == false
        if (isStillUnsaved) learnFrom(id, design.recipe, Lesson.NOTHING)
        return result
    }

    private suspend fun addToCollection(rating: DesignRating.SaveInCollection): DesignWriteResult =
        when (collectionRepository.addDesign(rating.collection, rating.design)) {
            is CollectionWriteResult.Written -> DesignWriteResult.Written(rating.design)
            is CollectionWriteResult.NameRefused, CollectionWriteResult.Failed -> DesignWriteResult.Failed
        }

    private suspend fun learnFrom(id: DesignId, recipe: Recipe, lesson: Lesson) {
        val tags = recipe.tasteTags(templateRepository.presets(), templateRepository.themeTexts())
        tasteRepository.learnFrom(id, tags, lesson)
    }
}

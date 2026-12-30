package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.looksAlmostLike
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.PhoneCondition
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.model.FillStep
import dev.taiphuong.motif.domain.generation.model.GenerationRequest
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.generation.rule.completedWith
import dev.taiphuong.motif.domain.generation.rule.filledWith
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import kotlin.random.Random
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

private const val DESIGNS_TO_LOOK_UNLIKE = 30

class FillFeedPage(
    private val planFeedPage: PlanFeedPage,
    private val templateRepository: TemplateRepository,
    private val designRepository: DesignRepository,
    private val generateRecipe: GenerateRecipe,
    private val phoneCondition: PhoneCondition,
) {
    operator fun invoke(type: ComponentType?, random: Random = Random.Default): Flow<FillStep> = flow {
        val page = planFeedPage(type, random)
        val newest = designRepository.newestOfFeed(DESIGNS_TO_LOOK_UNLIKE)
        if (page == null || newest == null) {
            emit(FillStep.NotStored)
        } else {
            fill(page.toMutableList(), newest.map { it.recipe }, random)
        }
    }

    private suspend fun FlowCollector<FillStep>.fill(
        page: MutableList<Recipe>,
        newestOfFeed: List<Recipe>,
        random: Random,
    ) {
        val templates = templateRepository.templates().associateBy { it.id }
        var newest = newestOfFeed
        for (place in page.indices) {
            val reasonToRest = phoneCondition.reasonToRest()
            if (reasonToRest != null) return storeMixed(page.drop(place), ready = page.size, reasonToRest)
            val planned = page[place]
            val template = templates.getValue(planned.template).filledWith(planned)
            val seed = random.nextInt(1, Int.MAX_VALUE)
            val result = askModel(page, place, template, newest, seed)
            if (result is GenerationResult.Failure && result.reason != FailureReason.INVALID_OUTPUT) {
                return emit(FillStep.ModelFailed(result.reason))
            }
            val (recipe, source) = when (result) {
                is GenerationResult.Success -> planned.completedWith(result.recipe) to DesignSource.FEED
                is GenerationResult.Failure -> planned to DesignSource.SHUFFLE
            }
            if (store(listOf(recipe), source) is FeedWriteResult.Failed) return emit(FillStep.NotStored)
            page[place] = recipe
            newest = (listOf(recipe) + newest).take(DESIGNS_TO_LOOK_UNLIKE)
            emit(FillStep.Stored(ready = place + 1))
        }
    }

    private suspend fun FlowCollector<FillStep>.storeMixed(rest: List<Recipe>, ready: Int, reason: RestReason) {
        when (store(rest, DesignSource.SHUFFLE)) {
            is FeedWriteResult.Failed -> emit(FillStep.NotStored)
            else -> emit(FillStep.Stored(ready, mixedBecause = reason))
        }
    }

    private suspend fun askModel(
        page: List<Recipe>,
        place: Int,
        template: TemplateManifest,
        newest: List<Recipe>,
        seed: Int,
    ): GenerationResult {
        val planned = page[place]
        val otherNames = page.filterIndexed { index, _ -> index != place }.map { it.title }
        val request = requestOf(planned, template, namesSoFar = page.take(place).map { it.title })
        return generateRecipe(request, listOf(template), seed) { reply ->
            problemOf(planned.completedWith(reply), otherNames, newest)
        }
    }

    private fun requestOf(planned: Recipe, template: TemplateManifest, namesSoFar: List<String>): GenerationRequest {
        val (theme, style, tone) = planned.tags
        return GenerationRequest(
            component = template.type.requestName,
            styles = listOf(style),
            theme = theme,
            tone = tone,
            recentTitles = namesSoFar,
            requestedBy = RequestedBy.FEED,
        )
    }

    private suspend fun store(recipes: List<Recipe>, source: DesignSource): FeedWriteResult =
        withContext(NonCancellable) { designRepository.addToFeed(recipes, source) }
}

private fun problemOf(design: Recipe, otherNames: List<String>, newest: List<Recipe>): String? = when {
    otherNames.any { it.equals(design.title, ignoreCase = true) } ->
        "The name \"${design.title}\" is already used. Choose another name."

    newest.any { design.looksAlmostLike(it) } ->
        "The colors are almost the same as those of an earlier design. Choose other colors."

    else -> null
}

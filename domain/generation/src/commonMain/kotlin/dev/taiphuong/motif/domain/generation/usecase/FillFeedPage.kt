package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.looksAlmostLike
import dev.taiphuong.motif.domain.design.rule.withRandomLooks
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.arrange.ArrangeRequest
import dev.taiphuong.motif.domain.generation.arrange.ArrangeResult
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.PhoneCondition
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.model.FillStep
import dev.taiphuong.motif.domain.generation.model.GenerationRequest
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.canArrange
import dev.taiphuong.motif.domain.generation.rule.completedWith
import dev.taiphuong.motif.domain.generation.rule.filledWith
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_UNTIL_A_SUBJECT_IS_RESTED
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
    private val modelRepository: ModelRepository,
    private val arrangeDesign: ArrangeDesign,
) {
    operator fun invoke(
        type: ComponentType?,
        random: Random = Random.Default,
        count: Int = DESIGNS_IN_A_PAGE,
        requestedBy: RequestedBy = RequestedBy.FEED,
    ): Flow<FillStep> = flow {
        val canArrange = modelRepository.canArrange()
        val page = planFeedPage(type, random, isForModel = !canArrange)?.take(count)
        val newest = designRepository.newestOfFeed(DESIGNS_TO_LOOK_UNLIKE)
        if (page == null || newest == null) {
            emit(FillStep.NotStored)
        } else {
            fill(page.toMutableList(), newest.map { it.recipe }, PageOrder(canArrange, random, requestedBy))
        }
    }

    private suspend fun FlowCollector<FillStep>.fill(
        page: MutableList<Recipe>,
        newestOfFeed: List<Recipe>,
        order: PageOrder,
    ) {
        var newest = newestOfFeed
        var place = 0
        while (place < page.size) {
            val runLength = page.drop(place).takeWhile { it.blocks != null }.size
            if (runLength > 0 && !order.canArrange) {
                exchangeUsedSubjects(page, place until place + runLength, order.random)
                val readyMade = page.subList(place, place + runLength).toList()
                val source = sourceOf(isByModel = false, order.requestedBy)
                if (store(readyMade, source) is FeedWriteResult.Failed) return emit(FillStep.NotStored)
                newest = (readyMade.asReversed() + newest).take(DESIGNS_TO_LOOK_UNLIKE)
                place += runLength
                emit(FillStep.Stored(ready = place))
                continue
            }
            val reasonToRest = phoneCondition.reasonToRest()
            if (reasonToRest != null) {
                if (order.requestedBy == RequestedBy.NIGHT) return
                exchangeUsedSubjects(page, place until page.size, order.random)
                return storeMixed(page.drop(place), ready = page.size, reasonToRest)
            }
            exchangeUsedSubjects(page, place..place, order.random)
            val planned = page[place]
            val written = write(page, place, newest, order)
            if (written is WrittenDesign.ModelFailed) return emit(FillStep.ModelFailed(written.reason))
            exchangeUsedSubjects(page, place..place, order.random)
            if (page[place] != planned) continue
            val recipe = if (written is WrittenDesign.Done) written.recipe else planned
            val source = sourceOf(isByModel = written is WrittenDesign.Done, order.requestedBy)
            if (store(listOf(recipe), source) is FeedWriteResult.Failed) return emit(FillStep.NotStored)
            page[place] = recipe
            newest = (listOf(recipe) + newest).take(DESIGNS_TO_LOOK_UNLIKE)
            place++
            emit(FillStep.Stored(ready = place))
        }
    }

    private suspend fun write(page: List<Recipe>, place: Int, newest: List<Recipe>, order: PageOrder): WrittenDesign {
        val planned = page[place]
        val blocks = planned.blocks ?: return fillTemplate(page, place, newest, order)
        val readyMade = templateRepository.readyMade()
        val subject = readyMade.first { it.title == planned.title }.subject
        val request = ArrangeRequest(blocks.type, subject, asksForColors = false, order.requestedBy)
        return when (val result = arrangeDesign(request, readyMade, order.random)) {
            is ArrangeResult.Failed -> withoutDesign(result.reason)

            is ArrangeResult.Arranged -> {
                val (_, styleName) = planned.tags
                val style = templateRepository.presets().styles.first { it.name == styleName }
                WrittenDesign.Done(planned.copy(blocks = result.blocks.withRandomLooks(style, order.random)))
            }
        }
    }

    private suspend fun exchangeUsedSubjects(page: MutableList<Recipe>, places: IntRange, random: Random) {
        if (places.all { page[it].blocks == null }) return
        val newest = designRepository.newestOfFeed(DESIGNS_UNTIL_A_SUBJECT_IS_RESTED).orEmpty()
        val usedTitles = newest.map { it.title }.toSet()
        val otherDesigns = mutableMapOf<ComponentType, List<Recipe>>()
        for (place in places.filter { page[it].title in usedTitles }) {
            val type = page[place].blocks?.type ?: continue
            otherDesigns.getOrPut(type) { planFeedPage(type, random).orEmpty() }
                .find { it.blocks != null && it.title !in usedTitles + page.map(Recipe::title) }
                ?.let { page[place] = it }
        }
    }

    private suspend fun FlowCollector<FillStep>.storeMixed(rest: List<Recipe>, ready: Int, reason: RestReason) {
        when (store(rest, DesignSource.SHUFFLE)) {
            is FeedWriteResult.Failed -> emit(FillStep.NotStored)
            else -> emit(FillStep.Stored(ready, mixedBecause = reason))
        }
    }

    private suspend fun fillTemplate(
        page: List<Recipe>,
        place: Int,
        newest: List<Recipe>,
        order: PageOrder,
    ): WrittenDesign {
        val planned = page[place]
        val template = templateRepository.templates().first { it.id == planned.template }.filledWith(planned)
        val otherNames = page.filterIndexed { index, _ -> index != place }.map { it.title }
        val request = requestOf(planned, template, namesSoFar = page.take(place).map { it.title }, order.requestedBy)
        val seed = order.random.nextInt(1, Int.MAX_VALUE)
        val result = generateRecipe(request, listOf(template), seed) { reply ->
            problemOf(planned.completedWith(reply), otherNames, newest)
        }
        return when (result) {
            is GenerationResult.Success -> WrittenDesign.Done(planned.completedWith(result.recipe))
            is GenerationResult.Failure -> withoutDesign(result.reason)
        }
    }

    private fun requestOf(
        planned: Recipe,
        template: TemplateManifest,
        namesSoFar: List<String>,
        requestedBy: RequestedBy,
    ): GenerationRequest {
        val (theme, style, tone) = planned.tags
        return GenerationRequest(
            component = template.type.requestName,
            styles = listOf(style),
            theme = theme,
            tone = tone,
            recentTitles = namesSoFar,
            requestedBy = requestedBy,
        )
    }

    private suspend fun store(recipes: List<Recipe>, source: DesignSource): FeedWriteResult =
        withContext(NonCancellable) { designRepository.addToFeed(recipes, source) }
}

private class PageOrder(val canArrange: Boolean, val random: Random, val requestedBy: RequestedBy)

private sealed interface WrittenDesign {
    data class Done(val recipe: Recipe) : WrittenDesign
    data object Unusable : WrittenDesign
    data class ModelFailed(val reason: FailureReason) : WrittenDesign
}

private fun withoutDesign(reason: FailureReason): WrittenDesign =
    if (reason == FailureReason.INVALID_OUTPUT) WrittenDesign.Unusable else WrittenDesign.ModelFailed(reason)

private fun sourceOf(isByModel: Boolean, requestedBy: RequestedBy): DesignSource = when {
    requestedBy == RequestedBy.NIGHT -> DesignSource.DAILY
    isByModel -> DesignSource.FEED
    else -> DesignSource.SHUFFLE
}

private fun problemOf(design: Recipe, otherNames: List<String>, newest: List<Recipe>): String? = when {
    otherNames.any { it.equals(design.title, ignoreCase = true) } ->
        "The name \"${design.title}\" is already used. Choose another name."

    newest.any { design.looksAlmostLike(it) } ->
        "The colors are almost the same as those of an earlier design. Choose other colors."

    else -> null
}

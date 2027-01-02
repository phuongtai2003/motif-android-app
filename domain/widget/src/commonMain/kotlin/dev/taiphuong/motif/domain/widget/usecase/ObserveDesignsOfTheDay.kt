package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.rule.MAX_DESIGNS_OF_THE_DAY
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ObserveDesignsOfTheDay(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
) {
    operator fun invoke(): Flow<List<DayDesign>> = designRepository.observeSavedDesigns()
        .map { designs -> designs.filter { it.recipe.blocks?.widget == null }.take(MAX_DESIGNS_OF_THE_DAY) }
        .distinctUntilChanged()
        .map { designs -> designs.mapNotNull { it.toDayDesign() } }

    private suspend fun Design.toDayDesign(): DayDesign? =
        templateRepository.manifestOf(recipe)?.let { DayDesign(id, recipe.resolved(it)) }
}

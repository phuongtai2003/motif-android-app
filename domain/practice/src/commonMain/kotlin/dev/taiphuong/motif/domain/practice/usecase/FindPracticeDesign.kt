package dev.taiphuong.motif.domain.practice.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val ALL_DESIGNS = Int.MAX_VALUE

class FindPracticeDesign(
    private val designRepository: DesignRepository,
    private val templateRepository: TemplateRepository,
) {
    suspend operator fun invoke(id: DesignId): Design? = withContext(Dispatchers.Default) {
        designRepository.newestNotHidden(ALL_DESIGNS).orEmpty().find { it.id == id }?.let { design ->
            templateRepository.manifestOf(design.recipe)?.let { design.copy(recipe = design.recipe.resolved(it)) }
        }
    }
}

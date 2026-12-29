package dev.taiphuong.motif.domain.taste.usecase

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.planTaste
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MakeTasteDesigns(private val templateRepository: TemplateRepository, private val readTastes: ReadTastes) {
    suspend operator fun invoke(picks: Picks): List<Recipe> = withContext(Dispatchers.Default) {
        val tastes = readTastes() ?: Tastes()
        planTaste(templateRepository.designMaterial(), picks, tastes, Random.Default)
    }
}

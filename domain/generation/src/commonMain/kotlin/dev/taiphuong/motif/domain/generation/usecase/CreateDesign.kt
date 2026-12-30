package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.softenAccentBehindText
import dev.taiphuong.motif.domain.generation.model.CreateDesignResult
import dev.taiphuong.motif.domain.generation.model.GenerationRequest
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.PlannedDesign
import dev.taiphuong.motif.domain.taste.rule.planDesign
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CreateDesign(
    private val templateRepository: TemplateRepository,
    private val readTastes: ReadTastes,
    private val generateRecipe: GenerateRecipe,
    private val rateDesign: RateDesign,
) {
    suspend operator fun invoke(
        text: String,
        wishes: DesignWishes,
        read: DesignWishes = wishes,
        random: Random = Random.Default,
    ): CreateDesignResult {
        val material = templateRepository.designMaterial()
        val component = wishes.component
        if (component != null && material.templates.none { it.type == component }) {
            return CreateDesignResult.NoTemplate(component)
        }
        val plan = planFor(material, wishes, random)
        val template = material.templates.first { it.id == plan.recipe.template }.filledWith(plan.recipe)
        val request = requestOf(text, plan, template).copy(isThemeChanged = wishes.theme != read.theme)
        val seed = random.nextInt(1, Int.MAX_VALUE)
        return when (val result = generateRecipe(request, listOf(template), seed)) {
            is GenerationResult.Failure -> CreateDesignResult.Failed(result.reason)

            is GenerationResult.Success -> {
                val tokens = if (wishes.tone == read.tone) result.recipe.tokens else plan.recipe.tokens
                save(plan.recipe.completedWith(result.recipe.copy(tokens = tokens)), text)
            }
        }
    }

    private suspend fun planFor(material: DesignMaterial, wishes: DesignWishes, random: Random): PlannedDesign =
        withContext(Dispatchers.Default) { planDesign(material, wishes, readTastes() ?: Tastes(), random) }

    private fun requestOf(text: String, plan: PlannedDesign, template: TemplateManifest) = GenerationRequest(
        component = template.type.requestName,
        styles = listOf(plan.style),
        theme = plan.theme,
        tone = plan.tone,
        userPrompt = text,
    )

    private suspend fun save(recipe: Recipe, text: String): CreateDesignResult =
        when (val result = rateDesign(DesignRating.SaveCreated(recipe, text))) {
            is DesignWriteResult.Written -> CreateDesignResult.Created(result.id)
            DesignWriteResult.Failed -> CreateDesignResult.NotStored
        }
}

private fun TemplateManifest.filledWith(planned: Recipe): TemplateManifest = copy(
    slots = slots.mapValues { (name, slot) -> slot.copy(default = planned.slots.getValue(name)) },
    tokens = planned.tokens,
)

private fun Recipe.completedWith(reply: Recipe): Recipe =
    copy(
        title = reply.title,
        slots = slots + reply.slots,
        tokens = softenAccentBehindText(tokens + reply.tokens),
    )

package dev.taiphuong.motif.domain.generation.usecase

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.blocks.CLEAR_TEXT_CONTRAST
import dev.taiphuong.motif.domain.design.blocks.readableTokens
import dev.taiphuong.motif.domain.design.blocks.withVisiblePrimary
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.repository.DesignWriteResult
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.rule.withRandomLooks
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.arrange.ArrangeRequest
import dev.taiphuong.motif.domain.generation.arrange.ArrangeResult
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import dev.taiphuong.motif.domain.generation.model.CreateDesignResult
import dev.taiphuong.motif.domain.generation.model.GenerationRequest
import dev.taiphuong.motif.domain.generation.model.GenerationResult
import dev.taiphuong.motif.domain.generation.model.requestName
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.canArrange
import dev.taiphuong.motif.domain.generation.rule.completedWith
import dev.taiphuong.motif.domain.generation.rule.filledWith
import dev.taiphuong.motif.domain.generation.rule.namesColor
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.DesignRating
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.PlannedDesign
import dev.taiphuong.motif.domain.taste.rule.planArranged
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
    private val arrangeDesign: ArrangeDesign,
    private val modelRepository: ModelRepository,
    private val rateDesign: RateDesign,
) {
    suspend operator fun invoke(
        text: String,
        wishes: DesignWishes,
        read: DesignWishes = wishes,
        random: Random = Random.Default,
    ): CreateDesignResult {
        val material = templateRepository.designMaterial()
        return if (modelRepository.canArrange()) {
            arrange(material.copy(readyMade = templateRepository.readyMade()), text, wishes, read, random)
        } else {
            fillTemplate(material, text, wishes, read, random)
        }
    }

    private suspend fun arrange(
        material: DesignMaterial,
        text: String,
        wishes: DesignWishes,
        read: DesignWishes,
        random: Random,
    ): CreateDesignResult {
        if (wishes.component == ComponentType.WIDGET && wishes.widget == null) {
            return CreateDesignResult.NoWidgetKind
        }
        val plan = withContext(Dispatchers.Default) {
            planArranged(material, wishes, readTastes() ?: Tastes(), random)
        }
        val (theme, styleName) = plan.tags
        val request = ArrangeRequest(
            type = checkNotNull(plan.blocks).type,
            text = listOfNotNull(
                text.trim(),
                "but about $theme".takeIf { wishes.theme != read.theme },
                wishes.widget?.takeIf { it != read.widget }?.let { "but as a ${it.requestName}" },
            ).joinToString(),
            asksForColors = wishes.tone == null || (wishes.tone == read.tone && namesColor(text)),
            requestedBy = RequestedBy.USER,
            widget = wishes.widget,
        )
        return when (val result = arrangeDesign(request, material.readyMade, random)) {
            is ArrangeResult.Failed -> CreateDesignResult.Failed(result.reason)

            is ArrangeResult.Arranged -> {
                val style = material.presets.styles.first { it.name == styleName }
                val tokens = if (result.colors.isEmpty()) {
                    readableTokens(plan.tokens)
                } else {
                    withVisiblePrimary(readableTokens(plan.tokens + result.colors, CLEAR_TEXT_CONTRAST))
                }
                val recipe = plan.copy(
                    title = result.name,
                    tokens = tokens,
                    tags = listOfNotNull(wishes.theme, styleName, wishes.tone),
                    blocks = result.blocks.withRandomLooks(style, random),
                )
                save(recipe, text)
            }
        }
    }

    private suspend fun fillTemplate(
        material: DesignMaterial,
        text: String,
        wishes: DesignWishes,
        read: DesignWishes,
        random: Random,
    ): CreateDesignResult {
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

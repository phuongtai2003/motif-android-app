package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.typesKnownToModels
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.rule.withRandomLooks
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random

const val DESIGNS_IN_A_PAGE = 20
internal const val NEWEST_DESIGNS_TO_COMPARE = 200
const val DESIGNS_UNTIL_A_SUBJECT_IS_RESTED = 60
private const val SCREENS_IN_A_PAGE = 7
private const val CARDS_IN_A_PAGE = 2
private const val WIDGETS_IN_A_PAGE = 2
private const val CHANCES_TO_ARRANGE_A_SCREEN = 8
private const val CHANCES_TO_ARRANGE_A_CARD = 3

private val typesOfAPage = List(SCREENS_IN_A_PAGE - 1) { ComponentType.SCREEN } +
    List(CARDS_IN_A_PAGE - 1) { ComponentType.CARD } +
    List(WIDGETS_IN_A_PAGE - 1) { ComponentType.WIDGET } +
    ComponentType.entries

private val typesToArrange = List(CHANCES_TO_ARRANGE_A_SCREEN - 1) { ComponentType.SCREEN } +
    List(CHANCES_TO_ARRANGE_A_CARD - 1) { ComponentType.CARD } +
    typesKnownToModels

data class PageWish(
    val type: ComponentType?,
    val tastes: Tastes,
    val newestFirst: List<Design>,
    val isForModel: Boolean = false,
)

fun planPage(
    material: DesignMaterial,
    wish: PageWish,
    random: Random,
    firstDesigns: List<Recipe> = emptyList(),
): List<Recipe> {
    val typesOfModel = if (wish.isForModel) material.templates.map { it.type }.toSet() else emptySet()
    if (material.readyMade.isEmpty() || wish.type in typesOfModel) {
        return planDesigns(DESIGNS_IN_A_PAGE, material, wish, random, firstDesigns)
    }
    val count = DESIGNS_IN_A_PAGE - firstDesigns.size
    val types = if (wish.type == null) {
        mixedTypes(count, material.typesOf(firstDesigns), random)
    } else {
        List(count) { wish.type }
    }
    val planner = PagePlanner(material, wish, typesOfModel, random)
    return types.fold(firstDesigns) { page, type -> page + planner.planDesign(type, page) }
}

fun planArranged(material: DesignMaterial, wishes: DesignWishes, tastes: Tastes, random: Random): Recipe {
    val type = wishes.component ?: typesToArrange.random(random)
    val wishedMaterial = material.copy(templates = emptyList(), presets = material.presets.onlyWished(wishes))
    val wish = PageWish(type, tastes, newestFirst = emptyList())
    val planner = PagePlanner(wishedMaterial, wish, typesOfModel = emptySet(), random)
    val recipe = planner.planDesign(type, page = emptyList())
    val (theme, style, tone) = recipe.tags
    return recipe.copy(tags = listOf(wishes.theme ?: theme, style, tone))
}

private fun DesignMaterial.typesOf(designs: List<Recipe>): List<ComponentType> =
    designs.map { design -> design.blocks?.type ?: templates.first { it.id == design.template }.type }

private fun mixedTypes(count: Int, typesOfFirstDesigns: List<ComponentType>, random: Random): List<ComponentType> {
    val openTypes = typesOfAPage.without(typesOfFirstDesigns)
    val screens = openTypes.filter { it == ComponentType.SCREEN }
    val missingTypes = (openTypes.toSet() - typesOfFirstDesigns.toSet() - ComponentType.SCREEN).shuffled(random)
    val mostWanted = screens + missingTypes
    return (mostWanted + openTypes.without(mostWanted)).take(count).shuffled(random)
}

private fun List<ComponentType>.without(types: List<ComponentType>): List<ComponentType> =
    types.fold(this) { left, type -> left - type }

private sealed interface Subject {
    val name: String

    data class OfTemplate(val template: TemplateManifest) : Subject {
        override val name: String get() = template.id
    }

    data class OfReadyMade(val design: ReadyMade) : Subject {
        override val name: String get() = design.title
    }
}

private val Recipe.subjectName: String get() = if (blocks == null) template else title

private class PagePlanner(
    private val material: DesignMaterial,
    private val wish: PageWish,
    private val typesOfModel: Set<ComponentType>,
    private val random: Random,
) {
    private val storedRecipes = wish.newestFirst.map { it.recipe }

    fun planDesign(type: ComponentType, page: List<Recipe>): Recipe {
        val templates = material.templates.filter { it.type == type }
        if (type in typesOfModel) return designOfTemplates(templates, page)
        val weights = drawWeightsOfOneDesign(wish.tastes, random)
        val newestRecipes = page.asReversed() + storedRecipes
        val subjects = templates.map(Subject::OfTemplate) +
            material.readyMade.filter { it.blocks.type == type }.map(Subject::OfReadyMade)
        return when (val subject = pickSubject(subjects, weights, newestRecipes.map { it.subjectName })) {
            is Subject.OfTemplate -> designOfTemplates(listOf(subject.template), page)
            is Subject.OfReadyMade -> designOf(subject.design, weights, newestRecipes)
        }
    }

    private fun designOfTemplates(templates: List<TemplateManifest>, page: List<Recipe>): Recipe {
        val designsBefore = page.filter { design -> templates.any { it.id == design.template } }
        val onlyTemplates = material.copy(templates = templates)
        return planDesigns(designsBefore.size + 1, onlyTemplates, wish.copy(type = null), random, designsBefore).last()
    }

    private fun pickSubject(subjects: List<Subject>, weights: Map<Tag, Double>, usedNames: List<String>): Subject {
        val rested = subjects.filter { usedNames.designsSinceUseOf(it.name) >= DESIGNS_UNTIL_A_SUBJECT_IS_RESTED }
        if (rested.isEmpty()) return subjects.shuffled(random).maxBy { usedNames.designsSinceUseOf(it.name) }
        val subject = rested.random(random)
        if (subject is Subject.OfTemplate) return subject
        val subjectsByTheme = rested.filterIsInstance<Subject.OfReadyMade>().groupBy { it.design.theme }
        val theme = subjectsByTheme.keys.toList().pickByWeight(random) { weights.weightOf(TagKind.THEME, it) }
        return subjectsByTheme.getValue(theme).random(random)
    }

    private fun designOf(design: ReadyMade, weights: Map<Tag, Double>, newestRecipes: List<Recipe>): Recipe {
        val style = material.presets.styles.pickByWeight(random) { weights.weightOf(TagKind.STYLE, it.name) }
        val tone = material.presets.tones.pickByWeight(random) { weights.weightOf(TagKind.TONE, it.name) }
        val lastDesign = newestRecipes.find { it.subjectName == design.title }
        return Recipe(
            template = ARRANGED_TEMPLATE,
            title = design.title,
            slots = emptyMap(),
            tokens = newTokens(
                defaultTokens,
                style,
                pickPalette(tone, lastDesign, newestRecipes),
                wish.tastes.feel,
                random,
            ),
            tags = listOf(design.theme, style.name, tone.name),
            blocks = design.blocks.withRandomLooks(style, random),
        )
    }

    private fun pickPalette(tone: TonePreset, lastDesign: Recipe?, newestRecipes: List<Recipe>): Palette {
        val usedBackgrounds = newestRecipes.map { it.tokens["bg"] }
        return tone.palettes.filter { it.colors["bg"] != lastDesign?.tokens["bg"] }.ifEmpty { tone.palettes }
            .shuffled(random)
            .maxBy { usedBackgrounds.designsSinceUseOf(it.colors["bg"]) }
    }
}

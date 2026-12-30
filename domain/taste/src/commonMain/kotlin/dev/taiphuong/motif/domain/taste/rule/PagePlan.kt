package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TextTheme
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tastes
import kotlin.random.Random

const val DESIGNS_IN_A_PAGE = 20
internal const val NEWEST_DESIGNS_TO_COMPARE = 200

data class PageWish(val type: ComponentType?, val tastes: Tastes, val newestFirst: List<Design>)

data class PlannedDesign(val recipe: Recipe, val theme: String, val style: String, val tone: String)

fun planPage(
    material: DesignMaterial,
    wish: PageWish,
    random: Random,
    firstDesigns: List<Recipe> = emptyList(),
): List<Recipe> = planDesigns(DESIGNS_IN_A_PAGE, material, wish, random, firstDesigns)

fun planDesign(material: DesignMaterial, wishes: DesignWishes, tastes: Tastes, random: Random): PlannedDesign {
    val pageWish = PageWish(type = null, tastes, newestFirst = emptyList())
    val recipe = planDesigns(count = 1, material.onlyWished(wishes), pageWish, random).single()
    val (theme, style, tone) = recipe.tags
    return PlannedDesign(recipe.copy(tags = listOfNotNull(wishes.theme, style, tone)), theme, style, tone)
}

internal fun planDesigns(
    count: Int,
    material: DesignMaterial,
    wish: PageWish,
    random: Random,
    firstDesigns: List<Recipe> = emptyList(),
): List<Recipe> {
    val planner = DesignPlanner(material, wish, random)
    val page = firstDesigns.map(planner::alreadyPlanned).toMutableList()
    while (page.size < count) page += planner.planDesign(page)
    return page.map { it.recipe }
}

private fun DesignMaterial.onlyWished(wishes: DesignWishes): DesignMaterial {
    val wishedThemes = texts.themes.filter { wishes.theme == null || it.name == wishes.theme }
    return DesignMaterial(
        templates = templatesFor(wishes, wishedThemes),
        presets = presets.onlyWished(wishes),
        texts = texts.copy(themes = wishedThemes),
    )
}

private fun DesignMaterial.templatesFor(
    wishes: DesignWishes,
    wishedThemes: List<TextTheme>,
): List<TemplateManifest> {
    val possibleTemplates = templates
        .filter { wishes.component == null || it.type == wishes.component }
        .filter { template -> wishedThemes.any { template.id in it.sets } }
    require(possibleTemplates.isNotEmpty()) { "No template fits $wishes." }
    val templatesByThemeCount = possibleTemplates.groupBy { template -> texts.themes.count { template.id in it.sets } }
    val themeCounts = templatesByThemeCount.keys
    return templatesByThemeCount.getValue(if (wishes.theme == null) themeCounts.max() else themeCounts.min())
}

private fun Presets.onlyWished(wishes: DesignWishes) = Presets(
    styles = styles.filter { wishes.styles.isEmpty() || it.name in wishes.styles },
    tones = tones.filter { wishes.tone == null || it.name == wishes.tone },
)

private data class NewDesign(val combo: Combo, val recipe: Recipe)

private class DesignPlanner(
    private val material: DesignMaterial,
    private val wish: PageWish,
    private val random: Random,
) {
    private val templatesById = material.templates.associateBy { it.id }
    private val storedRecipes = wish.newestFirst.map { it.recipe }.filter { it.template in templatesById }
    private val comboPicker = ComboPicker(material, wish.type, storedRecipes.map(::usedPairOf), random)

    fun alreadyPlanned(recipe: Recipe): NewDesign {
        val template = templatesById.getValue(recipe.template)
        val style = material.presets.styles.first { it.name in recipe.tags }
        val tone = material.presets.tones.first { it.name in recipe.tags }
        val palette = checkNotNull(paletteOf(recipe, template)) { "No tone has the colors of $recipe." }
        return NewDesign(Combo(template, style, tone, palette), recipe)
    }

    fun planDesign(page: List<NewDesign>): NewDesign {
        val weights = drawWeightsOfOneDesign(wish.tastes, random)
        val combo = comboPicker.pickCombo(weights, page.map { it.combo })
        val theme = comboPicker.pickTheme(weights, combo.template)
        val newestRecipes = page.asReversed().map { it.recipe } + storedRecipes
        return NewDesign(combo, recipeOf(combo, theme, newestRecipes.take(NEWEST_DESIGNS_TO_COMPARE)))
    }

    private fun recipeOf(combo: Combo, theme: TextTheme, newestRecipes: List<Recipe>): Recipe {
        val template = combo.template
        val usedTexts = newestRecipes.filter { it.template == template.id }.map { it.slots }
        val usedNames = newestRecipes.map { it.title }
        return Recipe(
            template = template.id,
            title = material.texts.designNames(combo.tone, theme).pickUsedLongestAgo(usedNames, random),
            slots = theme.sets.getValue(template.id).pickUsedLongestAgo(usedTexts, random),
            tokens = newTokens(template, combo.style, combo.palette, wish.tastes.feel, random),
            tags = listOf(theme.name, combo.style.name, combo.tone.name),
        )
    }

    private fun usedPairOf(recipe: Recipe): UsedPair {
        val template = templatesById.getValue(recipe.template)
        return UsedPair(template, paletteOf(recipe, template))
    }

    private fun paletteOf(recipe: Recipe, template: TemplateManifest): Palette? {
        val colors = recipe.tokens.filterValues { it is TokenValue.Color }
        return material.presets.tones.flatMap { it.palettes }
            .find { palette -> palette.colors.filterKeys { it in template.tokens } == colors }
    }
}

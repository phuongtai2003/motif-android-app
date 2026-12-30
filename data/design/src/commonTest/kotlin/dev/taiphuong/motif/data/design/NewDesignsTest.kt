package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.data.design.repository.AssetTemplateRepository
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignWishes
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.rangeOf
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.domain.taste.rule.PageWish
import dev.taiphuong.motif.domain.taste.rule.planDesign
import dev.taiphuong.motif.domain.taste.rule.planPage
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

private const val PAGES = 50
private const val SEED = 7
private const val NEWEST_DESIGNS = 200
private const val WEIGHT_OF_A_PICK = 11.0
private const val MOST_SHARED_IN_ALL = 0.095
private const val MOST_SHARED_IN_CARDS = 0.135

class NewDesignsTest {
    private val pickedTastes = Tastes(
        mapOf(Tag(TagKind.STYLE, "glassmorphism") to WEIGHT_OF_A_PICK, Tag(TagKind.TONE, "neon") to WEIGHT_OF_A_PICK),
    )

    @Test
    fun `every new design is valid with no repairs`() = runTest {
        val material = readMaterial()

        feedsOf(material).flatMap { it.recipes }.forEach { recipe ->
            val validation = assertIs<ValidationResult.Valid>(validateRecipe(recipe.toRaw(), material.templates))

            assertEquals(emptyList(), validation.repairs, "$recipe")
            assertEquals(recipe, validation.recipe)
        }
    }

    @Test
    fun `a music player card always has the theme music`() = runTest {
        val musicCards = feedsOf(readMaterial()).flatMap { it.recipes }.filter { it.template == "music_card_03" }

        assertEquals(setOf("music"), musicCards.map { it.tags.first() }.toSet())
    }

    @Test
    fun `a page has the same template and palette and style twice only without another choice`() = runTest {
        val material = readMaterial()

        feedsOf(material).forEach { feed ->
            feed.recipes.forEachIndexed { index, recipe ->
                val looksOfPage = feed.recipes.subList(index - index % DESIGNS_IN_A_PAGE, index).map { it.look() }
                val templateBefore = feed.recipes.getOrNull(index - 1)?.template
                val otherLooks = looksToPickFrom(material, feed.type, templateBefore, recipe) - looksOfPage.toSet()

                assertTrue(recipe.look() !in looksOfPage || otherLooks.isEmpty(), "$recipe could be one of $otherLooks")
            }
        }
    }

    @Test
    fun `with one picked style and tone few of 200 designs share a name`() = runTest {
        val material = readMaterial()

        mapOf(null to MOST_SHARED_IN_ALL, ComponentType.CARD to MOST_SHARED_IN_CARDS).forEach { (type, mostShared) ->
            val names = feedOf(material, type, pickedTastes).recipes.take(NEWEST_DESIGNS).map { it.title }
            val designsOfName = names.groupingBy { it }.eachCount()
            val sharedCount = names.count { designsOfName.getValue(it) > 1 }

            assertTrue(sharedCount <= mostShared * NEWEST_DESIGNS, "$sharedCount of $NEWEST_DESIGNS in $type")
        }
    }

    @Test
    fun `each wished theme and type gives that theme with every value in the range of its style`() = runTest {
        val material = readMaterial()
        val typeOfTemplate = material.templates.associate { it.id to it.type }

        material.texts.themes.map { it.name }.forEach { theme ->
            typeOfTemplate.values.distinct().forEach { type ->
                val plan = planDesign(material, DesignWishes(type, theme), Tastes(), Random(SEED))

                assertEquals(theme, plan.theme)
                assertEquals(type, typeOfTemplate[plan.recipe.template])
                val style = material.presets.styles.single { it.name == plan.style }
                plan.recipe.tokens.forEach { (token, value) ->
                    assertTrue(style.rangeOf(token).accepts(value), "$token is $value in $plan")
                }
            }
        }
    }

    private class Feed(val type: ComponentType?, val recipes: List<Recipe>)

    private data class Look(val template: String, val colors: Map<String, TokenValue>, val style: String)

    private suspend fun readMaterial(): DesignMaterial = AssetTemplateRepository().designMaterial()

    private fun feedsOf(material: DesignMaterial): List<Feed> = listOf(
        feedOf(material, type = null, Tastes()),
        feedOf(material, type = null, pickedTastes),
        feedOf(material, ComponentType.CARD, pickedTastes),
        feedOf(material, ComponentType.BUTTON, pickedTastes),
    )

    private fun feedOf(material: DesignMaterial, type: ComponentType?, tastes: Tastes): Feed {
        val random = Random(SEED)
        val recipes = mutableListOf<Recipe>()
        repeat(PAGES) {
            val newestFirst = recipes.asReversed().take(NEWEST_DESIGNS)
                .mapIndexed { index, recipe -> Design(DesignId(index + 1L), recipe) }
            recipes += planPage(material, PageWish(type, tastes, newestFirst), random)
        }
        return Feed(type, recipes)
    }

    private fun Recipe.look(): Look {
        val (_, style, _) = tags
        return Look(template, tokens.filterValues { it is TokenValue.Color }, style)
    }

    private fun looksToPickFrom(
        material: DesignMaterial,
        type: ComponentType?,
        templateBefore: String?,
        recipe: Recipe,
    ): Set<Look> {
        val (_, style, toneName) = recipe.tags
        val templates = material.templates.filter { type == null || it.type == type }.map { it.id }
        val tone = material.presets.tones.single { it.name == toneName }
        return templates.filter { it != templateBefore }.ifEmpty { templates }
            .flatMap { template -> tone.palettes.map { Look(template, it.colors, style) } }
            .toSet()
    }
}

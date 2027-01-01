package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.repository.AssetTemplateRepository
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.blocks.manifestOf
import dev.taiphuong.motif.domain.design.model.PromptSegment
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.detailsOf
import dev.taiphuong.motif.domain.design.prompt.vaguePromptOf
import dev.taiphuong.motif.domain.design.rule.ShuffleLocks
import dev.taiphuong.motif.domain.design.rule.ShuffleResult
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.rule.looksAlmostLike
import dev.taiphuong.motif.domain.design.rule.shuffleRecipe
import dev.taiphuong.motif.domain.design.usecase.FindOtherDesigns
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

private const val DESIGNS = 100
private const val EVERY_NTH_IS_A_TEMPLATE = 10

class VaguePromptOfDesignsTest {
    private val repository = AssetTemplateRepository()
    private val findOtherDesigns = FindOtherDesigns(repository)

    @Test
    fun `every detail of the full prompt is left open once and none is the type`() = runTest {
        val wording = repository.tokenWording()
        val styles = repository.presets().styles.map { it.name }.toSet()

        randomDesigns().forEach { design ->
            val manifest = assertNotNull(repository.manifestOf(design))
            val phrases = compilePrompt(design, manifest, wording, includeScreenSizes = false).segments
                .filterIsInstance<PromptSegment.Phrase>()
                .distinctBy { it.token }
                .map { it.text.substringBefore(" (").removePrefix("a ").removePrefix("an ") }

            val details = detailsOf(design, manifest, wording)
            val leftOpen = vaguePromptOf(design, manifest, wording, styles).leftOpen

            val (partDetails, tokenDetails) = details.filter { it.kind != DetailKind.TYPE }
                .partition { it.kind == DetailKind.PART }
            val type = details.single { it.kind == DetailKind.TYPE }.text
            assertEquals(phrases.size, tokenDetails.size, "$design")
            assertTrue(tokenDetails.all { detail -> phrases.any { detail.text.startsWith(it) } }, "$details")
            assertEquals(design.blocks?.kinds?.size ?: 1, partDetails.size, "$design")
            val namedInText = listOfNotNull(type, "calendar".takeIf { design.blocks?.widget == WidgetKind.MONTH })
            assertEquals((tokenDetails + partDetails).filter { it.text !in namedInText }, leftOpen)
            assertEquals(leftOpen.size, leftOpen.map { it.text }.distinct().size, "$leftOpen")
        }
    }

    @Test
    fun `three other designs keep texts and parts and style but not the colors and the shape`() = runTest {
        val styles = repository.presets().styles.map { it.name }.toSet()

        randomDesigns().forEachIndexed { index, design ->
            val others = findOtherDesigns(design, Random(index))

            assertEquals(3, others.size, "$design")
            val all = listOf(design) + others
            all.forEach { other ->
                assertEquals(design.template, other.template)
                assertEquals(design.title, other.title)
                assertEquals(design.slots, other.slots)
                assertEquals(design.blocks?.rows, other.blocks?.rows)
                assertEquals(design.tags.first { it in styles }, other.tags.first { it in styles }, "$other")
            }
            all.forEachIndexed { first, one ->
                all.drop(first + 1).forEach { two ->
                    assertFalse(one.backgroundOnly().looksAlmostLike(two.backgroundOnly()), "$one $two")
                    assertTrue(
                        one.tokens["font"] != two.tokens["font"] || one.tokens["radius"] != two.tokens["radius"] ||
                            one.blocks?.looks != two.blocks?.looks,
                        "$one $two",
                    )
                }
            }
        }
    }

    private suspend fun randomDesigns(): List<Recipe> {
        val templates = repository.templates()
        val presets = repository.presets()
        val arranged = readReadyMade().map {
            Recipe(ARRANGED_TEMPLATE, it.title, emptyMap(), defaultTokens, emptyList(), it.blocks)
        }
        val templated = templates.map { manifest ->
            val texts = manifest.slots.mapValues { it.value.default }
            Recipe(manifest.id, "Slow Harbor", texts, manifest.tokens, emptyList())
        }
        return List(DESIGNS) { index ->
            val random = Random(index)
            val source = if (index % EVERY_NTH_IS_A_TEMPLATE == 0) {
                templated[index / EVERY_NTH_IS_A_TEMPLATE % templated.size]
            } else {
                arranged.random(random)
            }
            val shuffled = shuffleRecipe(source, ShuffleLocks(), templates, presets, random)
            val recipe = (shuffled as ShuffleResult.Shuffled).recipe
            recipe.resolved(assertNotNull(repository.manifestOf(recipe)))
        }
    }

    private fun Recipe.backgroundOnly() = copy(tokens = tokens.filterKeys { it == "bg" })
}

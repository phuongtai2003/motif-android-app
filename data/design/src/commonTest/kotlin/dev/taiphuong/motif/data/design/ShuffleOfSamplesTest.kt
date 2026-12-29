package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parsePresets
import dev.taiphuong.motif.data.design.repository.sampleRecipes
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.model.usesToken
import dev.taiphuong.motif.domain.design.rule.ShuffleLocks
import dev.taiphuong.motif.domain.design.rule.ShuffleResult
import dev.taiphuong.motif.domain.design.rule.ValidationResult
import dev.taiphuong.motif.domain.design.rule.colorBehindText
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.design.rule.shuffleRecipe
import dev.taiphuong.motif.domain.design.rule.validateRecipe
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val SHUFFLES_PER_DESIGN = 100
private const val MIN_TEXT_CONTRAST = 4.5

class ShuffleOfSamplesTest {
    private val templates = readManifests()
    private val presets = parsePresets(PRESETS_JSON)
    private val styledTokens = presets.styles.flatMap { it.ranges.keys }.toSet()
    private val shuffles by lazy { sampleRecipes.flatMap(::shufflesOf) }

    @Test
    fun `every sample design is shuffled 100 times`() {
        assertEquals(sampleRecipes.size * SHUFFLES_PER_DESIGN, shuffles.size)
    }

    @Test
    fun `locked tokens keep their values`() = shuffles.forEach { shuffle ->
        val kept = shuffle.locks.tokens.filter { it in shuffle.result.tokens && it in shuffle.before.tokens }

        kept.forEach { assertEquals(shuffle.before.tokens[it], shuffle.result.tokens[it], "$it: $shuffle") }
    }

    @Test
    fun `the press duration of a spring keeps its value`() = shuffles
        .filterNot { it.before.usesToken("pressDuration") }
        .forEach { shuffle ->
            assertEquals(shuffle.before.tokens["pressDuration"], shuffle.result.tokens["pressDuration"], "$shuffle")
        }

    @Test
    fun `a locked template stays and an open one keeps its type`() = shuffles.forEach { shuffle ->
        if (shuffle.locks.isTemplateLocked) {
            assertEquals(shuffle.before.template, shuffle.result.template, "$shuffle")
        } else {
            assertEquals(typeOf(shuffle.before), typeOf(shuffle.result), "$shuffle")
        }
    }

    @Test
    fun `open numbers and options are in the range of the picked style or of their shared token`() =
        shuffles.forEach { shuffle ->
            shuffle.openTokens().filterNot(::isColor).forEach { token ->
                val range = if (token in styledTokens) shuffle.pickedStyle().ranges[token] else null
                val value = shuffle.result.tokens.getValue(token)

                assertTrue((range ?: sharedTokens.getValue(token)).accepts(value), "$token is $value: $shuffle")
            }
        }

    @Test
    fun `open colors are of one palette of the picked tone`() = shuffles.forEach { shuffle ->
        val openColors = shuffle.result.tokens.filterKeys { it in shuffle.openTokens() && isColor(it) }
        if (openColors.isEmpty()) return@forEach

        assertTrue(shuffle.pickedTone().palettes.any { it.holds(openColors) }, "$openColors: $shuffle")
    }

    @Test
    fun `the text can be read`() = shuffles.forEach { shuffle ->
        val tokens = shuffle.result.tokens
        val text = assertIs<TokenValue.Color>(tokens["text"])
        val contrast = contrastRatio(text.hex, assertNotNull(colorBehindText(tokens)))

        assertTrue(contrast >= MIN_TEXT_CONTRAST, "$contrast: $shuffle")
    }

    @Test
    fun `every result is valid with no repairs`() = shuffles.forEach { shuffle ->
        val validation = assertIs<ValidationResult.Valid>(validateRecipe(shuffle.result.toRaw(), templates))

        assertEquals(emptyList(), validation.repairs, "$shuffle")
        assertEquals(shuffle.result, validation.recipe, "$shuffle")
    }

    private data class SampleShuffle(val seed: Int, val before: Recipe, val locks: ShuffleLocks, val result: Recipe) {
        fun openTokens(): Set<String> = result.tokens.keys.filter { token ->
            token !in before.tokens || (token !in locks.tokens && before.usesToken(token))
        }.toSet()
    }

    private fun shufflesOf(sample: Recipe): List<SampleShuffle> {
        val recipe = sample.resolved(templates.single { it.id == sample.template })
        return List(SHUFFLES_PER_DESIGN) { seed -> shuffleWithRandomLocks(recipe, seed) }
    }

    private fun shuffleWithRandomLocks(recipe: Recipe, seed: Int): SampleShuffle {
        val random = Random(seed)
        val lockedTokens = recipe.tokens.keys.filter { random.nextBoolean() }.toSet()
        val locks = ShuffleLocks(lockedTokens, isTemplateLocked = random.nextBoolean())
        val result = shuffleRecipe(recipe, locks, templates, presets, random)
        return SampleShuffle(seed, recipe, locks, assertIs<ShuffleResult.Shuffled>(result, "$seed: $locks").recipe)
    }

    private fun SampleShuffle.pickedStyle() = assertNotNull(presets.styles.find { it.name in result.tags }, "$this")

    private fun SampleShuffle.pickedTone() = assertNotNull(presets.tones.find { it.name in result.tags }, "$this")

    private fun typeOf(recipe: Recipe) = templates.single { it.id == recipe.template }.type

    private fun isColor(token: String) = sharedTokens[token] == TokenSpec.Color

    private fun Palette.holds(expected: Map<String, TokenValue>) = expected.all { (token, color) ->
        colors[token] == color
    }
}

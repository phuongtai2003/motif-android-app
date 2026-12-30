package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.repository.AssetTemplateRepository
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.rule.rangeOf
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.FeelChange
import dev.taiphuong.motif.domain.taste.model.PairAnswer
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.TastePair
import dev.taiphuong.motif.domain.taste.repository.designMaterial
import dev.taiphuong.motif.domain.taste.rule.tastePairs
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

private const val SEEDS = 200

class TastePairsTest {
    private val music = Tag(TagKind.THEME, "music")
    private val colorTokens = setOf("bg", "surface", "primary", "accent", "text")
    private val styleTokens = setOf("surfaceAlpha", "radius", "blur", "space", "borderWidth", "font")

    @Test
    fun `a round has style and tone and feel and style and tone and each pair has one difference`() = runTest {
        val tokensThatDiffer = listOf(styleTokens, colorTokens, setOf("radius", "space"), styleTokens, colorTokens)

        everyRound { _, pairs ->
            pairs.zip(tokensThatDiffer).forEach { (pair, allowed) ->
                val (first, second) = pair.first.recipe to pair.second.recipe
                val differences = first.tokens.keys.filter { first.tokens[it] != second.tokens[it] }

                assertEquals(first.template, second.template)
                assertEquals(first.slots, second.slots)
                assertTrue(differences.isNotEmpty() && differences.all { it in allowed }, "$pair")
            }
            assertEquals(5, pairs.size)
            assertEquals(1, tokensOfFeel(pairs).size)
        }
    }

    @Test
    fun `a style or tone pair has a picked one and one that was not picked and never the same twice`() = runTest {
        everyRound { picks, pairs ->
            mapOf(TagKind.STYLE to listOf(0, 3), TagKind.TONE to listOf(1, 4)).forEach { (kind, places) ->
                val others = places.map { place ->
                    val tags = answersOf(pairs[place]).map { assertIs<PairAnswer.OfTag>(it).tag }
                    assertEquals(listOf(kind, kind), tags.map { it.kind })
                    assertEquals(1, tags.count { it in picks.tags }, "$tags")
                    tags.single { it !in picks.tags }
                }
                assertNotEquals(others.first(), others.last())
            }
        }
    }

    @Test
    fun `each answer names what its side shows`() = runTest {
        everyRound { _, pairs ->
            pairs.flatMap { listOf(it.first, it.second) }.forEach { side ->
                val answer = side.answer
                if (answer is PairAnswer.OfTag) assertTrue(answer.tag.name in side.recipe.tags, "$side")
            }
        }
    }

    @Test
    fun `the feel pair shows both ends of the range of the style and corners only from 8`() = runTest {
        val questionsByStyle = mutableMapOf<StylePreset, MutableSet<String>>()

        everyRound { picks, pairs ->
            val token = tokensOfFeel(pairs).single()
            val style = presets().styles.single { it.name in picks.namesOf(TagKind.STYLE) }
            val range = assertIs<TokenSpec.Number>(style.rangeOf(token))
            val valueByAnswer = listOf(pairs[2].first, pairs[2].second)
                .associate { it.answer to it.recipe.tokens.getValue(token) }
            val (most, least) = if (token == "radius") {
                FeelChange.SOFTER_CORNERS to FeelChange.SHARPER_CORNERS
            } else {
                FeelChange.MORE_SPACE to FeelChange.LESS_SPACE
            }

            assertEquals(
                mapOf<PairAnswer, TokenValue>(
                    PairAnswer.OfFeel(most) to TokenValue.Number(range.max),
                    PairAnswer.OfFeel(least) to TokenValue.Number(range.min),
                ),
                valueByAnswer,
            )
            questionsByStyle.getOrPut(style) { mutableSetOf() } += token
        }

        val stylesWithoutCorners = questionsByStyle.filterValues { it == setOf("space") }.keys.map { it.name }
        assertEquals(setOf("brutalist", "editorial"), stylesWithoutCorners.toSet())
    }

    @Test
    fun `three picks leave exactly one picked side in a pair and it changes its place`() = runTest {
        val material = AssetTemplateRepository().designMaterial()
        val styles = material.presets.styles.take(3).map { Tag(TagKind.STYLE, it.name) }
        val tones = material.presets.tones.take(3).map { Tag(TagKind.TONE, it.name) }
        val picks = Picks(listOf(music) + styles + tones)

        val sidesOfThePick = (0 until SEEDS).flatMap { seed ->
            val pairs = tastePairs(material, picks, Feel(), Random(seed))
            (pairs - pairs[2]).map { pair ->
                val picked = answersOf(pair).map { assertIs<PairAnswer.OfTag>(it).tag in picks.tags }
                assertEquals(1, picked.count { it })
                picked.indexOf(true)
            }
        }

        assertEquals(setOf(0, 1), sidesOfThePick.toSet())
    }

    private suspend fun everyRound(check: suspend (Picks, List<TastePair>) -> Unit) {
        val material = AssetTemplateRepository().designMaterial()
        material.presets.styles.forEachIndexed { index, style ->
            val tone = material.presets.tones[index]
            val picks = Picks(listOf(music, Tag(TagKind.STYLE, style.name), Tag(TagKind.TONE, tone.name)))
            repeat(SEEDS) { seed -> check(picks, tastePairs(material, picks, Feel(), Random(seed))) }
        }
    }

    private suspend fun presets(): Presets = AssetTemplateRepository().presets()

    private fun answersOf(pair: TastePair): List<PairAnswer> = listOf(pair.first.answer, pair.second.answer)

    private fun tokensOfFeel(pairs: List<TastePair>): Set<String> {
        val (first, second) = pairs[2].first.recipe to pairs[2].second.recipe
        return first.tokens.keys.filter { first.tokens[it] != second.tokens[it] }.toSet()
    }
}

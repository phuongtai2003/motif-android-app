package dev.taiphuong.motif.domain.taste.rule

import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.rule.rangeOf
import dev.taiphuong.motif.domain.taste.model.DesignMaterial
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.FeelChange
import dev.taiphuong.motif.domain.taste.model.PairAnswer
import dev.taiphuong.motif.domain.taste.model.PairSide
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.model.TastePair
import kotlin.random.Random

private const val LEAST_VISIBLE_CORNER_RANGE = 8

fun tastePairs(material: DesignMaterial, picks: Picks, feel: Feel, random: Random): List<TastePair> {
    val pairMaker = PairMaker(material, picks, feel, random)
    return listOf(
        pairMaker.stylePair(turn = 0, textIndex = 0),
        pairMaker.tonePair(turn = 0, textIndex = 1),
        pairMaker.feelPair(textIndex = 2),
        pairMaker.stylePair(turn = 1, textIndex = 3),
        pairMaker.tonePair(turn = 1, textIndex = 4),
    )
}

private class PairMaker(
    private val material: DesignMaterial,
    picks: Picks,
    private val feel: Feel,
    private val random: Random,
) {
    private val firstTheme = picks.namesOf(TagKind.THEME).firstOrNull()
    private val theme = material.texts.themes.find { it.name == firstTheme }
    private val pickedStyles = material.presets.styles.filter { it.name in picks.namesOf(TagKind.STYLE) }
        .shuffled(random)
    private val otherStyles = (material.presets.styles - pickedStyles.toSet()).shuffled(random)
    private val pickedTones = material.presets.tones.filter { it.name in picks.namesOf(TagKind.TONE) }
        .shuffled(random)
    private val otherTones = (material.presets.tones - pickedTones.toSet()).shuffled(random)

    fun stylePair(turn: Int, textIndex: Int): TastePair {
        val tone = pickedTones.inTurn(turn)
        val seed = random.nextInt()
        val sides = listOf(pickedStyles.inTurn(turn), otherStyles.inTurn(turn)).map { style ->
            PairSide(design(style, tone, seed, textIndex), PairAnswer.OfTag(Tag(TagKind.STYLE, style.name)))
        }
        return onRandomSides(sides)
    }

    fun tonePair(turn: Int, textIndex: Int): TastePair {
        val style = pickedStyles.inTurn(turn)
        val seed = random.nextInt()
        val sides = listOf(pickedTones.inTurn(turn), otherTones.inTurn(turn)).map { tone ->
            PairSide(design(style, tone, seed, textIndex), PairAnswer.OfTag(Tag(TagKind.TONE, tone.name)))
        }
        return onRandomSides(sides)
    }

    fun feelPair(textIndex: Int): TastePair {
        val style = pickedStyles.first()
        val design = design(style, pickedTones.first(), random.nextInt(), textIndex)
        val radius = style.numbersOf("radius")
        val space = style.numbersOf("space")
        val asksCorners = radius.max - radius.min >= LEAST_VISIBLE_CORNER_RANGE && random.nextBoolean()
        val sides = if (asksCorners) {
            listOf(
                design.sideWith("radius", radius.max, FeelChange.SOFTER_CORNERS),
                design.sideWith("radius", radius.min, FeelChange.SHARPER_CORNERS),
            )
        } else {
            listOf(
                design.sideWith("space", space.max, FeelChange.MORE_SPACE),
                design.sideWith("space", space.min, FeelChange.LESS_SPACE),
            )
        }
        return onRandomSides(sides)
    }

    private fun design(style: StylePreset, tone: TonePreset, seed: Int, textIndex: Int): Recipe =
        material.sampleCard(SampleLook(theme, style, tone), feel, Random(seed), textIndex)

    private fun onRandomSides(sides: List<PairSide>): TastePair {
        val (first, second) = sides.shuffled(random)
        return TastePair(first, second)
    }
}

private fun <T> List<T>.inTurn(turn: Int): T = this[turn % size]

private fun StylePreset.numbersOf(token: String): TokenSpec.Number {
    val range = rangeOf(token)
    require(range is TokenSpec.Number) { "Token $token has no numbers but $range." }
    return range
}

private fun Recipe.sideWith(token: String, value: Int, change: FeelChange) =
    PairSide(copy(tokens = tokens + (token to TokenValue.Number(value))), PairAnswer.OfFeel(change))

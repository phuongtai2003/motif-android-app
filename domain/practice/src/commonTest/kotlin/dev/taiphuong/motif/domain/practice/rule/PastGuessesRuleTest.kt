package dev.taiphuong.motif.domain.practice.rule

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.DetailKind.BORDER
import dev.taiphuong.motif.domain.design.prompt.DetailKind.CORNERS
import dev.taiphuong.motif.domain.design.prompt.DetailKind.FONT
import dev.taiphuong.motif.domain.design.prompt.DetailKind.PART
import dev.taiphuong.motif.domain.design.prompt.DetailKind.SPACE
import dev.taiphuong.motif.domain.design.prompt.DetailKind.TYPE
import dev.taiphuong.motif.domain.design.prompt.PromptDetail
import dev.taiphuong.motif.domain.practice.model.GuessResult
import dev.taiphuong.motif.domain.practice.model.PastGuess
import dev.taiphuong.motif.domain.practice.model.PastGuesses
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PastGuessesRuleTest {
    @Test
    fun `one guess has no average yet`() {
        assertNull(pastGuessesOf(listOf(guess(found = 5, FONT))))
    }

    @Test
    fun `two guesses give the average of their percentages and what both left out`() {
        val guesses = listOf(guess(found = 1, FONT, SPACE).copy(total = 3), guess(found = 9, FONT, BORDER))

        assertEquals(PastGuesses(count = 2, averagePercent = 62, listOf(FONT)), pastGuessesOf(guesses))
    }

    @Test
    fun `of ten guesses at most three kinds are named that half of them left out with the most missed first`() {
        val guesses = List(10) { index ->
            val missed = setOfNotNull(
                SPACE.takeIf { index < 7 },
                FONT.takeIf { index < 9 },
                CORNERS.takeIf { index < 5 },
                PART.takeIf { index < 5 },
                BORDER.takeIf { index < 4 },
            )
            guess(found = index).copy(missedKinds = missed)
        }

        assertEquals(PastGuesses(count = 10, averagePercent = 45, listOf(FONT, SPACE, CORNERS)), pastGuessesOf(guesses))
        assertEquals(listOf(FONT, SPACE, CORNERS), pastGuessesOf(guesses.reversed())?.oftenLeftOut)
    }

    @Test
    fun `parts are missed when more than half of them are`() {
        val found = listOf(PromptDetail(TYPE, "screen"), part(BlockKind.TEXT))

        val half = pastGuessOf(DesignId(1), GuessResult(found, listOf(part(BlockKind.LIST))))
        assertEquals(PastGuess(DesignId(1), found = 2, total = 3, emptySet()), half)

        val missed = listOf(PromptDetail(FONT, "mono"), part(BlockKind.LIST), part(BlockKind.RING))
        val more = pastGuessOf(DesignId(1), GuessResult(found, missed))
        assertEquals(PastGuess(DesignId(1), found = 2, total = 5, setOf(FONT, PART)), more)
    }

    private fun part(kind: BlockKind) = PromptDetail(PART, kind.name, kind)

    private fun guess(found: Int, vararg missed: DetailKind) =
        PastGuess(DesignId(1), found, total = 10, missed.toSet())
}

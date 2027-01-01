package dev.taiphuong.motif.domain.practice.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.practice.FakeGuessRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.practice.model.PastGuess
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class PickPracticeDesignTest {
    @Test
    fun `guessed and hidden designs and the one before are left out`() = runTest {
        val designs = FakeDesignRepository(designs(1..5))
        designs.hide(DesignId(5))

        assertEquals(setOf(2L, 4L), picks(designs, guessed = listOf(1), other = 3))
    }

    @Test
    fun `when all were guessed they come back except the one before`() = runTest {
        assertEquals(setOf(1L, 3L), picks(FakeDesignRepository(designs(1..3)), guessed = listOf(1, 2, 3), other = 2))
    }

    @Test
    fun `the one before comes again only when it is the only one`() = runTest {
        assertEquals(setOf(1L), picks(FakeDesignRepository(designs(1..1)), guessed = listOf(1), other = 1))
        assertEquals(setOf(2L), picks(FakeDesignRepository(designs(1..2)), guessed = listOf(2), other = 1))
        assertEquals(setOf(2L), picks(FakeDesignRepository(designs(1..2)), guessed = listOf(1, 2), other = 1))
    }

    @Test
    fun `only the newest hundred are picked from`() = runTest {
        val picks = picks(FakeDesignRepository(designs(1..102)), guessed = (4L..102L).toList(), other = null)

        assertEquals(setOf(3L), picks)
    }

    @Test
    fun `without designs or with unknown templates or a failing database there is none`() = runTest {
        val unknown = sampleDesign(id = 1, title = "Old").let { it.copy(recipe = it.recipe.copy(template = "gone_01")) }
        val failing = FakeDesignRepository(designs(1..3)).apply { failsReads = true }

        listOf(FakeDesignRepository(), FakeDesignRepository(listOf(unknown)), failing).forEach { designs ->
            assertNull(pick(designs, FakeGuessRepository(), other = null))
        }
        assertEquals(
            setOf(2L),
            picks(FakeDesignRepository(listOf(unknown) + designs(2..2)), guessed = listOf(2), other = null),
        )
    }

    @Test
    fun `values that the stored design lacks come from its template`() = runTest {
        val stored = designs(1..1)

        val picked = pick(FakeDesignRepository(stored), FakeGuessRepository(), other = null)

        assertEquals(stored.single().recipe.resolved(musicCard03), picked?.recipe)
    }

    @Test
    fun `when the guesses can't be read none counts as guessed`() = runTest {
        val guesses = FakeGuessRepository(listOf(guessOf(2))).apply { failsReads = true }

        assertEquals(DesignId(2), pick(FakeDesignRepository(designs(1..2)), guesses, other = DesignId(1))?.id)
    }

    private fun designs(ids: IntRange): List<Design> = ids.map { sampleDesign(it.toLong(), title = "Design $it") }

    private fun guessOf(id: Long) = PastGuess(DesignId(id), found = 1, total = 2, emptySet())

    private suspend fun picks(designs: FakeDesignRepository, guessed: List<Long>, other: Long?): Set<Long?> {
        val guesses = FakeGuessRepository(guessed.map(::guessOf))
        return List(40) { seed -> pick(designs, guesses, other?.let(::DesignId), Random(seed))?.id?.value }.toSet()
    }

    private suspend fun pick(
        designs: FakeDesignRepository,
        guesses: FakeGuessRepository,
        other: DesignId?,
        random: Random = Random(1),
    ): Design? = PickPracticeDesign(designs, FakeTemplateRepository(), guesses)(other, random)
}

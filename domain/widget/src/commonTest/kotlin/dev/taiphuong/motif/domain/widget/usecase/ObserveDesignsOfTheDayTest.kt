package dev.taiphuong.motif.domain.widget.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleWidgets
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.resolved
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class ObserveDesignsOfTheDayTest {
    private val designRepository = FakeDesignRepository()
    private val observeDesignsOfTheDay = ObserveDesignsOfTheDay(designRepository, FakeTemplateRepository())

    @Test
    fun `the newest seven saved designs without widgets take turns`() = runTest {
        val screens = (1L..9L).map { savedDesign(it, sampleBlocks.first().recipe) }.reversed()
        val widget = savedDesign(10L, sampleWidgets.first())
        designRepository.setDesigns(listOf(widget) + screens)

        val newest = observeDesignsOfTheDay().first()

        assertEquals((9L downTo 3L).map(::DesignId), newest.map { it.id })
    }

    @Test
    fun `a design that is not saved is left out`() = runTest {
        designRepository.setDesigns(listOf(sampleDesign(1L, "Quiet Tide")))

        assertEquals(emptyList(), observeDesignsOfTheDay().first())
    }

    @Test
    fun `a design of a template gets all values of its template`() = runTest {
        val design = sampleDesign(1L, "Quiet Tide").copy(isSaved = true)
        designRepository.setDesigns(listOf(design))

        assertEquals(design.recipe.resolved(musicCard03), observeDesignsOfTheDay().first().single().recipe)
    }

    private fun savedDesign(id: Long, recipe: Recipe) = Design(DesignId(id), recipe, isSaved = true)
}

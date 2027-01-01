package dev.taiphuong.motif.domain.practice.usecase

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.design.model.resolved
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class FindPracticeDesignTest {
    private val designs = List(102) { sampleDesign(it + 1L, "Design ${it + 1}") }
    private val repository = FakeDesignRepository(designs)
    private val findPracticeDesign = FindPracticeDesign(repository, FakeTemplateRepository())

    @Test
    fun `a design is found also when a hundred newer ones came`() = runTest {
        assertEquals(DesignId(1), findPracticeDesign(DesignId(1))?.id)
    }

    @Test
    fun `values that the stored design lacks come from its template`() = runTest {
        assertEquals(designs.first().recipe.resolved(musicCard03), findPracticeDesign(DesignId(1))?.recipe)
    }

    @Test
    fun `a design that is gone or hidden or has an unknown template is not found`() = runTest {
        val unknown = designs[1].copy(recipe = designs[1].recipe.copy(template = "gone_01"))
        repository.setDesigns(listOf(designs[0], unknown))
        repository.hide(DesignId(1))

        listOf(1L, 2L, 3L).forEach { assertNull(findPracticeDesign(DesignId(it)), "Design $it") }
    }
}

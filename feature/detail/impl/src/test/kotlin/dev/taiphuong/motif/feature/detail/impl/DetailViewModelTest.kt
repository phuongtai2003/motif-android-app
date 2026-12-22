package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.FakeDesignRepository
import dev.taiphuong.motif.core.testing.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.domain.design.musicCard03
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val design = sampleDesign(1, "Tidal Glass")
    private val designs = FakeDesignRepository(listOf(design))

    @Test
    fun `the state shows the design from the nav key`() {
        val viewModel = DetailViewModel(designs, FakeTemplateRepository(), DetailNavKey(DesignId(1)))

        assertEquals("Tidal Glass", viewModel.state.value.design?.title)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `the recipe has the values of the design and the defaults of its template`() {
        val viewModel = DetailViewModel(designs, FakeTemplateRepository(), DetailNavKey(DesignId(1)))

        assertEquals(4, design.recipe.tokens.size)
        assertEquals(musicCard03.tokens + design.recipe.tokens, viewModel.state.value.recipe?.tokens)
    }

    @Test
    fun `an unknown design id shows no design`() {
        val viewModel = DetailViewModel(designs, FakeTemplateRepository(), DetailNavKey(DesignId(99)))

        assertNull(viewModel.state.value.design)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `an unknown template id shows no design`() {
        val viewModel = DetailViewModel(
            designs,
            FakeTemplateRepository(templates = emptyList()),
            DetailNavKey(DesignId(1)),
        )

        assertNull(viewModel.state.value.design)
        assertNull(viewModel.state.value.recipe)
        assertFalse(viewModel.state.value.isLoading)
    }
}

package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.FakeDesignRepository
import dev.taiphuong.motif.core.testing.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.core.testing.sampleTokenWording
import dev.taiphuong.motif.domain.design.compilePrompt
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailAction.TogglePhrase
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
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

    @Test
    fun `the prompt is compiled from the recipe and ends with the screen sizes`() {
        val viewModel = viewModel()

        assertEquals(compiledPrompt(includeScreenSizes = true), viewModel.state.value.prompt)
        assertTrue(viewModel.state.value.includeScreenSizes)
    }

    @Test
    fun `the switch takes the screen sizes out of the prompt and puts them back`() {
        val viewModel = viewModel()

        viewModel.onAction(SetIncludeScreenSizes(false))
        assertEquals(compiledPrompt(includeScreenSizes = false), viewModel.state.value.prompt)
        assertFalse(musicCard03.responsivePrompt in viewModel.state.value.prompt?.text.orEmpty())

        viewModel.onAction(SetIncludeScreenSizes(true))
        assertEquals(compiledPrompt(includeScreenSizes = true), viewModel.state.value.prompt)
    }

    @Test
    fun `a tapped phrase is highlighted, the same phrase again is not, and another phrase takes over`() {
        val viewModel = viewModel()

        viewModel.onAction(TogglePhrase("radius"))
        assertEquals("radius", viewModel.state.value.highlightedToken)

        viewModel.onAction(TogglePhrase("radius"))
        assertNull(viewModel.state.value.highlightedToken)

        viewModel.onAction(TogglePhrase("radius"))
        viewModel.onAction(TogglePhrase("blur"))
        assertEquals("blur", viewModel.state.value.highlightedToken)
    }

    @Test
    fun `a size and Expand change only themselves`() {
        val viewModel = viewModel()
        val first = viewModel.state.value
        assertEquals(DesignSize.PHONE, first.size)

        viewModel.onAction(SelectSize(DesignSize.TABLET))
        assertEquals(first.copy(size = DesignSize.TABLET), viewModel.state.value)

        viewModel.onAction(SetExpanded(true))
        assertEquals(first.copy(size = DesignSize.TABLET, isExpanded = true), viewModel.state.value)

        viewModel.onAction(SetExpanded(false))
        assertEquals(first.copy(size = DesignSize.TABLET), viewModel.state.value)
    }

    @Test
    fun `the choices are kept when the repository gives the same design again`() {
        val viewModel = viewModel()
        viewModel.onAction(SelectSize(DesignSize.FOLDABLE))
        viewModel.onAction(TogglePhrase("radius"))
        val chosen = viewModel.state.value

        designs.setDesigns(listOf(sampleDesign(1, "Slow Harbor")))

        assertEquals(chosen, viewModel.state.value)
    }

    @Test
    fun `a design that disappears leaves no recipe and nothing expanded`() {
        val viewModel = viewModel()
        viewModel.onAction(SetExpanded(true))

        designs.setDesigns(emptyList())

        assertEquals(DetailUiState(isLoading = false), viewModel.state.value)
    }

    private fun viewModel() = DetailViewModel(designs, FakeTemplateRepository(), DetailNavKey(DesignId(1)))

    private fun compiledPrompt(includeScreenSizes: Boolean) =
        compilePrompt(design.recipe, musicCard03, sampleTokenWording, includeScreenSizes)
}

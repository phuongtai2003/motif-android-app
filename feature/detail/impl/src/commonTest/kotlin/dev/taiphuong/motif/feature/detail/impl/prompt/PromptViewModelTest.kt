package dev.taiphuong.motif.feature.detail.impl.prompt

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.usecase.FindOtherDesigns
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PromptViewModelTest {
    private val design = sampleDesign(1, "Tidal Glass")

    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `the prompt of the design is there with and without the screen sizes`() {
        val viewModel = promptOf(design.id)
        assertEquals(prompt(includeScreenSizes = true), viewModel.state.value.prompt)
        assertFalse(viewModel.state.value.isLoading)

        viewModel.onIntent(PromptIntent.SetIncludeScreenSizes(false))

        assertEquals(prompt(includeScreenSizes = false), viewModel.state.value.prompt)
        assertFalse(viewModel.state.value.includeScreenSizes)
    }

    @Test
    fun `a design that is gone has no prompt`() {
        assertEquals(PromptUiState(prompt = null, isLoading = false), promptOf(DesignId(9)).state.value)
    }

    @Test
    fun `the sheet opens with Full and keeps the same three designs while the view and screen sizes change`() {
        val viewModel = promptOf(design.id)
        val opened = viewModel.state.value
        assertEquals(PromptView.FULL, opened.view)
        assertEquals("Design a nice card called “Tidal Glass”.", opened.vague?.text)
        assertEquals(3, opened.otherDesigns.size)

        viewModel.onIntent(PromptIntent.SelectView(PromptView.VAGUE))
        viewModel.onIntent(PromptIntent.SelectView(PromptView.FULL))
        viewModel.onIntent(PromptIntent.SelectView(PromptView.VAGUE))
        viewModel.onIntent(PromptIntent.SetIncludeScreenSizes(false))

        val after = viewModel.state.value
        assertEquals(PromptView.VAGUE, after.view)
        assertEquals(opened.vague, after.vague)
        assertEquals(opened.otherDesigns, after.otherDesigns)
    }

    @Test
    fun `the sheet has the design with all its values for the code`() {
        val viewModel = promptOf(design.id)

        viewModel.onIntent(PromptIntent.SelectView(PromptView.COMPOSE))

        assertEquals(PromptView.COMPOSE, viewModel.state.value.view)
        assertEquals(design.recipe.resolved(musicCard03), viewModel.state.value.recipe)
    }

    private fun promptOf(id: DesignId): PromptViewModel {
        val templates = FakeTemplateRepository(presets = variedPresets)
        return PromptViewModel(
            FakeDesignRepository(listOf(design)),
            templates,
            FindOtherDesigns(templates),
            PromptNavKey(id),
        )
    }

    private fun prompt(includeScreenSizes: Boolean) =
        compilePrompt(design.recipe.resolved(musicCard03), musicCard03, sampleTokenWording, includeScreenSizes)
}

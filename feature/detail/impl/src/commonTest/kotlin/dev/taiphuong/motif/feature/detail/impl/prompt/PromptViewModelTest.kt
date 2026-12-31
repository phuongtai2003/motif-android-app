package dev.taiphuong.motif.feature.detail.impl.prompt

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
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
        assertEquals(PromptUiState(prompt(includeScreenSizes = true), isLoading = false), viewModel.state.value)

        viewModel.onIntent(PromptIntent.SetIncludeScreenSizes(false))

        val expected = PromptUiState(prompt(includeScreenSizes = false), includeScreenSizes = false, isLoading = false)
        assertEquals(expected, viewModel.state.value)
    }

    @Test
    fun `a design that is gone has no prompt`() {
        assertEquals(PromptUiState(prompt = null, isLoading = false), promptOf(DesignId(9)).state.value)
    }

    private fun promptOf(id: DesignId) =
        PromptViewModel(FakeDesignRepository(listOf(design)), FakeTemplateRepository(), PromptNavKey(id))

    private fun prompt(includeScreenSizes: Boolean) =
        compilePrompt(design.recipe.resolved(musicCard03), musicCard03, sampleTokenWording, includeScreenSizes)
}

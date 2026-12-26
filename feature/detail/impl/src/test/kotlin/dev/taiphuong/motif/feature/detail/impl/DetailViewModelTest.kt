package dev.taiphuong.motif.feature.detail.impl

import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.FakeDesignRepository
import dev.taiphuong.motif.core.testing.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.MainDispatcherRule
import dev.taiphuong.motif.core.testing.musicCard03
import dev.taiphuong.motif.core.testing.sampleDesign
import dev.taiphuong.motif.core.testing.sampleTokenWording
import dev.taiphuong.motif.domain.design.Design
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.compilePrompt
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailAction.AddToCollection
import dev.taiphuong.motif.feature.detail.impl.DetailAction.CollectionsOpened
import dev.taiphuong.motif.feature.detail.impl.DetailAction.DismissMessage
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailAction.TogglePhrase
import dev.taiphuong.motif.feature.detail.impl.DetailAction.ToggleSave
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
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

    @Test
    fun `a new number changes the recipe and its phrase in the prompt, and nothing else`() {
        val viewModel = viewModel()
        viewModel.onAction(TogglePhrase("radius"))
        val before = viewModel.state.value

        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))

        val after = viewModel.state.value
        val recipe = checkNotNull(before.recipe)
        assertEquals(recipe.copy(tokens = recipe.tokens + ("radius" to TokenValue.Number(31))), after.recipe)
        assertEquals(before.prompt?.text?.replace("corners (32px)", "corners (31px)"), after.prompt?.text)
        assertTrue("corners (31px)" in after.prompt?.text.orEmpty())
        assertEquals(before.copy(recipe = after.recipe, prompt = after.prompt), after)
    }

    @Test
    fun `a value the template or the shared token does not allow is ignored`() {
        val viewModel = viewModel()
        val before = viewModel.state.value

        viewModel.onAction(SetToken("borderWidth", TokenValue.Number(2)))
        viewModel.onAction(SetToken("glow", TokenValue.Number(2)))
        viewModel.onAction(SetToken("radius", TokenValue.Number(41)))
        viewModel.onAction(SetToken("radius", TokenValue.Option("serif")))
        viewModel.onAction(SetToken("font", TokenValue.Option("comic")))

        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `a new color is in the recipe and in the prompt with its name`() {
        val viewModel = viewModel()

        viewModel.onAction(SetToken("primary", TokenValue.Color("#00FF00")))

        assertEquals(TokenValue.Color("#00FF00"), viewModel.state.value.recipe?.tokens?.get("primary"))
        assertTrue("bright green (#00FF00)" in viewModel.state.value.prompt?.text.orEmpty())
    }

    @Test
    fun `the swatches hold each color of the opened design once, in the order of the rows, also after an edit`() {
        val primaryLikeBackground = "primary" to TokenValue.Color("#0e2a33")
        val recipe = design.recipe.copy(tokens = design.recipe.tokens + primaryLikeBackground)
        designs.setDesigns(listOf(design.copy(recipe = recipe)))
        val viewModel = viewModel()
        val swatches = listOf("#0E2A33", "#FFFFFF", "#F2C38B")
        assertEquals(swatches, viewModel.state.value.swatches)

        viewModel.onAction(SetToken("accent", TokenValue.Color("#00FF00")))

        assertEquals(swatches, viewModel.state.value.swatches)
    }

    @Test
    fun `the prompt has the press duration unless the press is a spring`() {
        val viewModel = viewModel()

        viewModel.onAction(SetToken("pressEase", TokenValue.Option("smooth")))
        assertTrue("(220ms)" in viewModel.state.value.prompt?.text.orEmpty())

        viewModel.onAction(SetToken("pressEase", TokenValue.Option("spring")))
        assertFalse("ms" in viewModel.state.value.prompt?.text.orEmpty())
    }

    @Test
    fun `an edit is kept when the repository gives the design again`() {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        val edited = viewModel.state.value

        designs.setDesigns(listOf(sampleDesign(1, "Slow Harbor")))

        assertEquals(edited, viewModel.state.value)
    }

    @Test
    fun `Save keeps a design that is not changed, and a second tap removes it from saved`() {
        val viewModel = viewModel()
        assertFalse(viewModel.state.value.isSaved)

        viewModel.onAction(ToggleSave)
        assertEquals(design.copy(isSaved = true), stored(design.id))
        assertTrue(viewModel.state.value.isSaved)
        assertEquals(DetailMessage.SAVED, viewModel.state.value.message)

        viewModel.onAction(ToggleSave)
        assertEquals(design, stored(design.id))
        assertFalse(viewModel.state.value.isSaved)
        assertEquals(DetailMessage.REMOVED_FROM_SAVED, viewModel.state.value.message)
    }

    @Test
    fun `a dismissed message no longer shows`() {
        val viewModel = viewModel()
        viewModel.onAction(ToggleSave)

        viewModel.onAction(DismissMessage)

        assertNull(viewModel.state.value.message)
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `a changed value turns the mark of a saved design off, and the old value turns it on again`() {
        designs.setDesigns(listOf(design.copy(isSaved = true)))
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.isSaved)

        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        assertFalse(viewModel.state.value.isSaved)

        viewModel.onAction(SetToken("radius", TokenValue.Number(32)))
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `Save on a changed design keeps the values on the screen as a copy, and Detail shows the copy`() {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("primary", TokenValue.Color("#00FF00")))
        val changed = viewModel.state.value

        viewModel.onAction(ToggleSave)

        val after = viewModel.state.value
        val copy = Design(DesignId(2), checkNotNull(changed.recipe), isSaved = true)
        assertEquals(copy, stored(copy.id))
        assertEquals(design.id, designs.parentOf(copy.id))
        assertEquals(design, stored(design.id))
        assertEquals(copy, after.design)
        assertEquals(changed.recipe, after.recipe)
        assertEquals(changed.recipe.distinctColors(), after.swatches)
        assertTrue(after.isSaved)
        assertEquals(DetailMessage.SAVED_AS_NEW, after.message)
    }

    @Test
    fun `after a copy the mark follows the copy and not the design that was opened`() {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        viewModel.onAction(ToggleSave)
        val copy = checkNotNull(viewModel.state.value.design)

        designs.setDesigns(listOf(design.copy(isSaved = true), copy.copy(isSaved = false)))
        assertFalse(viewModel.state.value.isSaved)

        designs.setDesigns(listOf(design, copy))
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `a second change and Save makes a copy of the first copy`() {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        viewModel.onAction(ToggleSave)

        viewModel.onAction(SetToken("radius", TokenValue.Number(30)))
        assertFalse(viewModel.state.value.isSaved)
        viewModel.onAction(ToggleSave)

        assertEquals(DesignId(3), viewModel.state.value.design?.id)
        assertEquals(DesignId(2), designs.parentOf(DesignId(3)))
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `a write that fails changes nothing and says so`() {
        val viewModel = viewModel()
        designs.failsWrites = true
        val before = viewModel.state.value

        viewModel.onAction(ToggleSave)
        assertEquals(before.copy(message = DetailMessage.COULD_NOT_SAVE), viewModel.state.value)

        viewModel.onAction(DismissMessage)
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value
        viewModel.onAction(ToggleSave)
        assertEquals(changed.copy(message = DetailMessage.COULD_NOT_SAVE), viewModel.state.value)
        assertEquals(design, stored(design.id))
        assertNull(stored(DesignId(2)))
    }

    @Test
    fun `a saved mark that cannot be removed stays on`() {
        designs.setDesigns(listOf(design.copy(isSaved = true)))
        val viewModel = viewModel()
        designs.failsWrites = true

        viewModel.onAction(ToggleSave)

        assertTrue(viewModel.state.value.isSaved)
        assertEquals(DetailMessage.COULD_NOT_SAVE, viewModel.state.value.message)
    }

    @Test
    fun `a second tap while a write runs writes nothing more`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        designs.writeMillis = 1_000

        viewModel.onAction(ToggleSave)
        viewModel.onAction(ToggleSave)
        assertNull(viewModel.state.value.message)
        advanceUntilIdle()

        assertEquals(listOf(DesignId(2)), designs.observeSavedDesigns().first().map { it.id })
        assertEquals(DetailMessage.SAVED_AS_NEW, viewModel.state.value.message)
    }

    @Test
    fun `a value changed while the copy is written stays on the screen and is not saved`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        designs.writeMillis = 1_000

        viewModel.onAction(ToggleSave)
        viewModel.onAction(SetToken("radius", TokenValue.Number(30)))
        advanceUntilIdle()

        assertEquals(TokenValue.Number(31), stored(DesignId(2))?.recipe?.tokens?.get("radius"))
        assertEquals(TokenValue.Number(30), viewModel.state.value.recipe?.tokens?.get("radius"))
        assertFalse(viewModel.state.value.isSaved)
    }

    @Test
    fun `a new row of the design changes the mark and keeps the changed values`() {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value

        designs.setDesigns(listOf(design.copy(isSaved = true)))
        assertEquals(changed.recipe, viewModel.state.value.recipe)
        assertFalse(viewModel.state.value.isSaved)

        viewModel.onAction(SetToken("radius", TokenValue.Number(32)))
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `Save does nothing without a design`() {
        val viewModel = DetailViewModel(designs, FakeTemplateRepository(), DetailNavKey(DesignId(99)))

        viewModel.onAction(ToggleSave)

        assertEquals(DetailUiState(isLoading = false), viewModel.state.value)
    }

    @Test
    fun `Add to collection names the design on the screen until the sheet is open`() {
        val viewModel = viewModel()
        val before = viewModel.state.value

        viewModel.onAction(AddToCollection)
        assertEquals(before.copy(designForCollections = design.id), viewModel.state.value)

        viewModel.onAction(CollectionsOpened)
        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `Add to collection on a changed design saves a copy first and names the copy`() {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value

        viewModel.onAction(AddToCollection)

        val copy = Design(DesignId(2), checkNotNull(changed.recipe), isSaved = true)
        assertEquals(copy, stored(copy.id))
        assertEquals(copy, viewModel.state.value.design)
        assertEquals(copy.id, viewModel.state.value.designForCollections)
        assertEquals(DetailMessage.SAVED_AS_NEW, viewModel.state.value.message)
    }

    @Test
    fun `Add to collection names no design when the copy can't be written`() {
        val viewModel = viewModel()
        viewModel.onAction(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value
        designs.failsWrites = true

        viewModel.onAction(AddToCollection)

        assertEquals(changed.copy(message = DetailMessage.COULD_NOT_SAVE), viewModel.state.value)
    }

    @Test
    fun `the state follows the number of collections of the design`() {
        val saved = design.copy(isSaved = true)
        designs.setDesigns(listOf(saved.copy(collectionCount = 2)))
        val viewModel = viewModel()
        assertEquals(2, viewModel.state.value.design?.collectionCount)

        designs.setDesigns(listOf(saved.copy(collectionCount = 1)))
        assertEquals(1, viewModel.state.value.design?.collectionCount)
    }

    private fun stored(id: DesignId): Design? = runBlocking { designs.observeDesign(id).first() }

    private fun viewModel() = DetailViewModel(designs, FakeTemplateRepository(), DetailNavKey(DesignId(1)))

    private fun compiledPrompt(includeScreenSizes: Boolean) =
        compilePrompt(design.recipe, musicCard03, sampleTokenWording, includeScreenSizes)
}

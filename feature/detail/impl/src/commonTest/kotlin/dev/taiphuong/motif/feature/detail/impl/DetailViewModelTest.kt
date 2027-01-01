package dev.taiphuong.motif.feature.detail.impl

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.render.code.compose.composeCodeOf
import dev.taiphuong.motif.core.render.code.swiftui.swiftUiCodeOf
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.samplePresets
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.testing.fixture.strawberryClock
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.vaguePromptOf
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.design.repository.VersionKind
import dev.taiphuong.motif.domain.design.rule.compilePrompt
import dev.taiphuong.motif.domain.design.usecase.FindOtherDesigns
import dev.taiphuong.motif.domain.design.usecase.ShuffleDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.remix.RemixDesign
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.AddToCollection
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.CancelRemix
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.DiscardChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.GoBack
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.KeepChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.OpenAiModels
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Remix
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectPromptView
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SelectSize
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetIncludeScreenSizes
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLook
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetLooksLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetPanelLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetRemixText
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTemplateLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetToken
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetTokenLocked
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ShowVersion
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Shuffle
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.StayWithChanges
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.TogglePhrase
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ToggleSave
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptView
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private const val MAX_SHUFFLES = 50
private const val REPLY_MILLIS = 5_000L

private val gemmaModels = listOf(smallModel, arrangingModel)

private val cardWithoutBlur = musicCard03.copy(
    id = "note_card_01",
    slots = mapOf("title" to SlotSpec(maxLength = 24, default = "Trail Notes")),
    tokens = musicCard03.tokens - "blur",
    prompt = "Design a note card on a {bg} background with {radius}.",
)

private val ringRing = sampleBlocks.first { it.title == "Ring Ring" }.recipe.copy(tokens = emptyMap())

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {
    private val design = sampleDesign(1, "Tidal Glass")
    private val resolvedDesign = design.copy(recipe = design.recipe.resolved(musicCard03))
    private val designs = FakeDesignRepository(listOf(design))
    private val tasteRepository = FakeTasteRepository()
    private val engine = FakeModelEngine()
    private var models: ModelRepository = gemma()

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `the state shows the design from the nav key`() {
        val viewModel = viewModel()

        assertEquals("Tidal Glass", viewModel.state.value.design?.title)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `the recipe has the values of the design and the defaults of its template`() {
        val viewModel = viewModel()

        assertEquals(4, design.recipe.tokens.size)
        assertEquals(musicCard03.tokens + design.recipe.tokens, viewModel.state.value.recipe?.tokens)
    }

    @Test
    fun `an unknown design id shows no design and leaves once`() {
        val viewModel = viewModel(id = 99)
        val effects = viewModel.recordEffects()

        designs.setDesigns(emptyList())

        assertNull(viewModel.state.value.design)
        assertEquals(DetailUiState(remix = RemixUiState(hasModel = true)), viewModel.state.value)
        assertEquals(listOf<DetailEffect>(DetailEffect.LeaveMissingDesign), effects)
    }

    @Test
    fun `an unknown template id shows no design`() {
        val viewModel = viewModel(templates = emptyList())

        assertEquals(emptyList(), viewModel.recordEffects())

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

        viewModel.onIntent(SetIncludeScreenSizes(false))
        assertEquals(compiledPrompt(includeScreenSizes = false), viewModel.state.value.prompt)
        assertFalse(musicCard03.responsivePrompt in viewModel.state.value.prompt?.text.orEmpty())

        viewModel.onIntent(SetIncludeScreenSizes(true))
        assertEquals(compiledPrompt(includeScreenSizes = true), viewModel.state.value.prompt)
    }

    @Test
    fun `a tapped phrase is highlighted and the same phrase again is not and another phrase takes over`() {
        val viewModel = viewModel()

        viewModel.onIntent(TogglePhrase("radius"))
        assertEquals("radius", viewModel.state.value.highlightedToken)

        viewModel.onIntent(TogglePhrase("radius"))
        assertNull(viewModel.state.value.highlightedToken)

        viewModel.onIntent(TogglePhrase("radius"))
        viewModel.onIntent(TogglePhrase("blur"))
        assertEquals("blur", viewModel.state.value.highlightedToken)
    }

    @Test
    fun `a size and Expand change only themselves`() {
        val viewModel = viewModel()
        val first = viewModel.state.value
        assertEquals(DesignSize.PHONE, first.size)

        viewModel.onIntent(SelectSize(DesignSize.TABLET))
        assertEquals(first.copy(size = DesignSize.TABLET), viewModel.state.value)

        viewModel.onIntent(SetExpanded(true))
        assertEquals(first.copy(size = DesignSize.TABLET, isExpanded = true), viewModel.state.value)

        viewModel.onIntent(SetExpanded(false))
        assertEquals(first.copy(size = DesignSize.TABLET), viewModel.state.value)
    }

    @Test
    fun `the choices are kept when the repository gives the same design again`() {
        val viewModel = viewModel()
        viewModel.onIntent(SelectSize(DesignSize.FOLDABLE))
        viewModel.onIntent(TogglePhrase("radius"))
        val chosen = viewModel.state.value

        designs.setDesigns(listOf(sampleDesign(1, "Slow Harbor")))

        assertEquals(chosen.copy(versions = viewModel.state.value.versions), viewModel.state.value)
    }

    @Test
    fun `a design that disappears leaves once and the screen stays as it is until then`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        viewModel.onIntent(SetExpanded(true))
        val shown = viewModel.state.value

        designs.setDesigns(emptyList())
        designs.setDesigns(listOf(sampleDesign(2, "Lemon Press")))

        assertEquals(shown, viewModel.state.value)
        assertEquals(listOf<DetailEffect>(DetailEffect.LeaveMissingDesign), effects)
    }

    @Test
    fun `a new number changes the recipe and its phrase in the prompt and nothing else`() {
        val viewModel = viewModel()
        viewModel.onIntent(TogglePhrase("radius"))
        val before = viewModel.state.value

        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))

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

        viewModel.onIntent(SetToken("borderWidth", TokenValue.Number(2)))
        viewModel.onIntent(SetToken("glow", TokenValue.Number(2)))
        viewModel.onIntent(SetToken("radius", TokenValue.Number(41)))
        viewModel.onIntent(SetToken("radius", TokenValue.Option("serif")))
        viewModel.onIntent(SetToken("font", TokenValue.Option("comic")))

        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `a new color is in the recipe and in the prompt with its name`() {
        val viewModel = viewModel()

        viewModel.onIntent(SetToken("primary", TokenValue.Color("#00FF00")))

        assertEquals(TokenValue.Color("#00FF00"), viewModel.state.value.recipe?.tokens?.get("primary"))
        assertTrue("bright green (#00FF00)" in viewModel.state.value.prompt?.text.orEmpty())
    }

    @Test
    fun `a new color is in the Compose code before the design is saved`() {
        val viewModel = viewModel()
        viewModel.onIntent(SelectPromptView(PromptView.COMPOSE))

        viewModel.onIntent(SetToken("primary", TokenValue.Color("#00FF00")))

        val state = viewModel.state.value
        assertEquals(PromptView.COMPOSE, state.promptView)
        assertTrue(state.isChanged)
        assertTrue("private val Primary = Color(0xFF00FF00)" in composeCodeOf(checkNotNull(state.recipe)).body)
    }

    @Test
    fun `a new color is in the SwiftUI code before the design is saved`() {
        val viewModel = viewModel()
        viewModel.onIntent(SelectPromptView(PromptView.SWIFT_UI))

        viewModel.onIntent(SetToken("primary", TokenValue.Color("#00FF00")))

        val state = viewModel.state.value
        assertEquals(PromptView.SWIFT_UI, state.promptView)
        assertTrue(state.isChanged)
        assertTrue("private let primary = Color(hex: 0x00FF00)" in swiftUiCodeOf(checkNotNull(state.recipe)))
    }

    @Test
    fun `the swatches hold each color of the opened design once in the order of the rows and also after an edit`() {
        val primaryLikeBackground = "primary" to TokenValue.Color("#0e2a33")
        val recipe = design.recipe.copy(tokens = design.recipe.tokens + primaryLikeBackground)
        designs.setDesigns(listOf(design.copy(recipe = recipe)))
        val viewModel = viewModel()
        val swatches = listOf("#0E2A33", "#FFFFFF", "#F2C38B")
        assertEquals(swatches, viewModel.state.value.swatches)

        viewModel.onIntent(SetToken("accent", TokenValue.Color("#00FF00")))

        assertEquals(swatches, viewModel.state.value.swatches)
    }

    @Test
    fun `the prompt has the press duration unless the press is a spring`() {
        val viewModel = viewModel()

        viewModel.onIntent(SetToken("pressEase", TokenValue.Option("smooth")))
        assertTrue("(220ms)" in viewModel.state.value.prompt?.text.orEmpty())

        viewModel.onIntent(SetToken("pressEase", TokenValue.Option("spring")))
        assertFalse("ms" in viewModel.state.value.prompt?.text.orEmpty())
    }

    @Test
    fun `an edit is kept when the repository gives the design again`() {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        val edited = viewModel.state.value

        designs.setDesigns(listOf(sampleDesign(1, "Slow Harbor")))

        assertEquals(edited.copy(versions = viewModel.state.value.versions), viewModel.state.value)
    }

    @Test
    fun `Save keeps a design that is not changed and a second tap removes it from saved`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        assertFalse(viewModel.state.value.isSaved)

        viewModel.onIntent(ToggleSave)
        assertEquals(design.copy(isSaved = true), stored(design.id))
        assertTrue(viewModel.state.value.isSaved)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.SAVED)), effects)

        viewModel.onIntent(ToggleSave)
        assertEquals(design, stored(design.id))
        assertFalse(viewModel.state.value.isSaved)
        assertEquals(
            listOf<DetailEffect>(
                DetailEffect.ShowMessage(DetailMessage.SAVED),
                DetailEffect.ShowMessage(DetailMessage.REMOVED_FROM_SAVED),
            ),
            effects,
        )
    }

    @Test
    fun `Save teaches the tags of the design and a second tap takes the lesson back`() = runTest {
        designs.setDesigns(listOf(design.withTags("warm")))
        val viewModel = viewModel()

        viewModel.onIntent(ToggleSave)
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 2.0), tasteRepository.weights())

        viewModel.onIntent(ToggleSave)
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 1.0), tasteRepository.weights())
    }

    @Test
    fun `Save on a changed design teaches the tags of the copy`() = runTest {
        designs.setDesigns(listOf(design.withTags("warm")))
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))

        viewModel.onIntent(ToggleSave)

        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 2.0), tasteRepository.weights())
    }

    @Test
    fun `a message that was taken is not sent again`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(ToggleSave)
        assertEquals(DetailEffect.ShowMessage(DetailMessage.SAVED), viewModel.effects.first())

        val effects = viewModel.recordEffects()

        assertEquals(emptyList(), effects)
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `a changed value turns the mark of a saved design off and the old value turns it on again`() {
        designs.setDesigns(listOf(design.copy(isSaved = true)))
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.isSaved)

        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        assertFalse(viewModel.state.value.isSaved)

        viewModel.onIntent(SetToken("radius", TokenValue.Number(32)))
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `Save on a changed design keeps the values on the screen as a copy and Detail shows the copy`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        viewModel.onIntent(SetToken("primary", TokenValue.Color("#00FF00")))
        val changed = viewModel.state.value

        viewModel.onIntent(ToggleSave)

        val after = viewModel.state.value
        val copy = Design(DesignId(2), checkNotNull(changed.recipe), isSaved = true)
        assertEquals(copy, stored(copy.id))
        assertEquals(design.id, designs.parentOf(copy.id))
        assertEquals(design, stored(design.id))
        assertEquals(copy, after.design)
        assertEquals(changed.recipe, after.recipe)
        assertEquals(changed.recipe.distinctColors(), after.swatches)
        assertTrue(after.isSaved)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.SAVED_AS_NEW)), effects)
    }

    @Test
    fun `after a copy the mark follows the copy and not the design that was opened`() {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        viewModel.onIntent(ToggleSave)
        val copy = checkNotNull(viewModel.state.value.design)

        designs.setDesigns(listOf(design.copy(isSaved = true), copy.copy(isSaved = false)))
        assertFalse(viewModel.state.value.isSaved)

        designs.setDesigns(listOf(design, copy))
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `a second change and Save makes a copy of the first copy`() {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        viewModel.onIntent(ToggleSave)

        viewModel.onIntent(SetToken("radius", TokenValue.Number(30)))
        assertFalse(viewModel.state.value.isSaved)
        viewModel.onIntent(ToggleSave)

        assertEquals(DesignId(3), viewModel.state.value.design?.id)
        assertEquals(DesignId(2), designs.parentOf(DesignId(3)))
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `a write that fails changes nothing and says so`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        designs.failsWrites = true
        val before = viewModel.state.value

        viewModel.onIntent(ToggleSave)
        assertEquals(before, viewModel.state.value)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.COULD_NOT_SAVE)), effects)

        effects.clear()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value
        viewModel.onIntent(ToggleSave)
        assertEquals(changed, viewModel.state.value)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.COULD_NOT_SAVE)), effects)
        assertEquals(design, stored(design.id))
        assertNull(stored(DesignId(2)))
    }

    @Test
    fun `a saved mark that cannot be removed stays on`() {
        designs.setDesigns(listOf(design.copy(isSaved = true)))
        val viewModel = viewModel()
        designs.failsWrites = true
        val effects = viewModel.recordEffects()

        viewModel.onIntent(ToggleSave)

        assertTrue(viewModel.state.value.isSaved)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.COULD_NOT_SAVE)), effects)
    }

    @Test
    fun `a second tap while a write runs writes nothing more`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        designs.writeMillis = 1_000
        val effects = viewModel.recordEffects()

        viewModel.onIntent(ToggleSave)
        viewModel.onIntent(ToggleSave)
        assertEquals(emptyList(), effects)
        advanceUntilIdle()

        assertEquals(listOf(DesignId(2)), designs.observeSavedDesigns().first().map { it.id })
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.SAVED_AS_NEW)), effects)
    }

    @Test
    fun `Back without changes goes back and asks nothing`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()

        viewModel.onIntent(GoBack)

        assertNull(viewModel.state.value.asksBefore)
        assertEquals(listOf<DetailEffect>(DetailEffect.GoBack), effects)
    }

    @Test
    fun `Back with changes asks and does not go back until the answer`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))

        viewModel.onIntent(GoBack)
        assertEquals(AfterChanges.GoBack, viewModel.state.value.asksBefore)
        viewModel.onIntent(StayWithChanges)
        assertNull(viewModel.state.value.asksBefore)
        assertEquals(emptyList(), effects)

        viewModel.onIntent(GoBack)
        viewModel.onIntent(DiscardChanges)
        assertEquals(listOf<DetailEffect>(DetailEffect.GoBack), effects)
        assertNull(stored(DesignId(2)))
    }

    @Test
    fun `changes that are kept become one new design before it goes back`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        viewModel.onIntent(GoBack)
        designs.writeMillis = 1_000
        val effects = viewModel.recordEffects()

        repeat(2) { viewModel.onIntent(KeepChanges) }
        assertEquals(emptyList(), effects)
        advanceUntilIdle()

        assertEquals(TokenValue.Number(31), stored(DesignId(2))?.recipe?.tokens?.get("radius"))
        assertNull(stored(DesignId(3)))
        assertEquals(listOf<DetailEffect>(DetailEffect.GoBack), effects)
    }

    @Test
    fun `changes that cannot be kept stay with a message`() {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value
        designs.failsWrites = true
        val effects = viewModel.recordEffects()
        viewModel.onIntent(GoBack)

        viewModel.onIntent(KeepChanges)

        assertEquals(changed, viewModel.state.value)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.COULD_NOT_SAVE)), effects)
    }

    @Test
    fun `a value changed while the copy is written stays on the screen and is not saved`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        designs.writeMillis = 1_000

        viewModel.onIntent(ToggleSave)
        viewModel.onIntent(SetToken("radius", TokenValue.Number(30)))
        advanceUntilIdle()

        assertEquals(TokenValue.Number(31), stored(DesignId(2))?.recipe?.tokens?.get("radius"))
        assertEquals(TokenValue.Number(30), viewModel.state.value.recipe?.tokens?.get("radius"))
        assertFalse(viewModel.state.value.isSaved)
    }

    @Test
    fun `a new row of the design changes the mark and keeps the changed values`() {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value

        designs.setDesigns(listOf(design.copy(isSaved = true)))
        assertEquals(changed.recipe, viewModel.state.value.recipe)
        assertFalse(viewModel.state.value.isSaved)

        viewModel.onIntent(SetToken("radius", TokenValue.Number(32)))
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `Save does nothing without a design`() {
        val viewModel = viewModel(id = 99)

        viewModel.onIntent(ToggleSave)

        assertEquals(DetailUiState(remix = RemixUiState(hasModel = true)), viewModel.state.value)
    }

    @Test
    fun `Add to collection asks for the sheet of the design on the screen`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        val before = viewModel.state.value

        viewModel.onIntent(AddToCollection)

        assertEquals(listOf<DetailEffect>(DetailEffect.Navigate(AddToCollectionNavKey(design.id))), effects)
        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `Add to collection on a changed design saves a copy first and then asks for the sheet of the copy`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value

        viewModel.onIntent(AddToCollection)

        val copy = Design(DesignId(2), checkNotNull(changed.recipe), isSaved = true)
        assertEquals(copy, stored(copy.id))
        assertEquals(copy, viewModel.state.value.design)
        assertEquals(
            listOf(
                DetailEffect.ShowMessage(DetailMessage.SAVED_AS_NEW),
                DetailEffect.Navigate(AddToCollectionNavKey(copy.id)),
            ),
            effects,
        )
    }

    @Test
    fun `Add to collection asks for no sheet when the copy can't be written`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))
        val changed = viewModel.state.value
        designs.failsWrites = true

        viewModel.onIntent(AddToCollection)

        assertEquals(changed, viewModel.state.value)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.COULD_NOT_SAVE)), effects)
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

    @Test
    fun `a design that was just opened has its template locked and no token locked`() {
        val state = viewModel().state.value

        assertTrue(state.isTemplateLocked)
        assertEquals(emptySet(), state.lockedTokens)
    }

    @Test
    fun `the lock of a token closes and opens again`() {
        val viewModel = viewModel()

        viewModel.onIntent(SetTokenLocked("radius", isLocked = true))
        assertEquals(setOf("radius"), viewModel.state.value.lockedTokens)

        viewModel.onIntent(SetTokenLocked("radius", isLocked = false))
        assertEquals(emptySet(), viewModel.state.value.lockedTokens)
    }

    @Test
    fun `the lock of a panel closes and opens every token of the panel that the template has`() {
        val viewModel = viewModel()

        viewModel.onIntent(SetPanelLocked(TokenPanel.SHAPE, isLocked = true))
        assertEquals(setOf("surfaceAlpha", "radius", "blur", "space"), viewModel.state.value.lockedTokens)
        assertTrue(viewModel.state.value.isLocked(TokenPanel.SHAPE))
        assertFalse(viewModel.state.value.isLocked(TokenPanel.COLORS))

        viewModel.onIntent(SetPanelLocked(TokenPanel.SHAPE, isLocked = false))
        assertEquals(emptySet(), viewModel.state.value.lockedTokens)
        assertFalse(viewModel.state.value.isLocked(TokenPanel.SHAPE))
    }

    @Test
    fun `the Motion panel is locked by its Press row alone while the press is a spring`() {
        val viewModel = viewModel()

        viewModel.onIntent(SetTokenLocked("pressEase", isLocked = true))
        assertTrue(viewModel.state.value.isLocked(TokenPanel.MOTION))

        viewModel.onIntent(SetToken("pressEase", TokenValue.Option("smooth")))
        assertFalse(viewModel.state.value.isLocked(TokenPanel.MOTION))
    }

    @Test
    fun `Shuffle changes the recipe and the prompt and keeps a locked token and writes nothing`() {
        designs.setDesigns(listOf(design.copy(isSaved = true)))
        val viewModel = viewModel()
        viewModel.onIntent(SetTokenLocked("radius", isLocked = true))
        val storedBefore = savedDesigns()

        viewModel.onIntent(Shuffle)

        val after = viewModel.state.value
        val recipe = checkNotNull(after.recipe)
        assertEquals(TokenValue.Number(32), recipe.tokens["radius"])
        assertEquals(TokenValue.Number(12), recipe.tokens["space"])
        assertEquals(TokenValue.Color("#C8452B"), recipe.tokens["primary"])
        assertEquals(compilePrompt(recipe, musicCard03, sampleTokenWording, includeScreenSizes = true), after.prompt)
        assertFalse(after.isSaved)
        assertEquals(storedBefore, savedDesigns())
    }

    @Test
    fun `Shuffle with everything locked changes nothing and says so`() {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        TokenPanel.entries.forEach { viewModel.onIntent(SetPanelLocked(it, isLocked = true)) }
        val before = viewModel.state.value

        viewModel.onIntent(Shuffle)

        assertEquals(before, viewModel.state.value)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.EVERYTHING_LOCKED)), effects)
    }

    @Test
    fun `Save after a shuffle keeps the shuffled recipe with its tags as a copy and the locks stay`() {
        val viewModel = viewModel()
        viewModel.onIntent(SetTokenLocked("radius", isLocked = true))
        viewModel.onIntent(SetTemplateLocked(isLocked = false))
        viewModel.onIntent(Shuffle)
        val shuffled = checkNotNull(viewModel.state.value.recipe)

        viewModel.onIntent(ToggleSave)

        val after = viewModel.state.value
        assertEquals(listOf("brutalist", "warm", "calm"), shuffled.tags)
        assertEquals(shuffled, stored(DesignId(2))?.recipe)
        assertEquals(DesignId(2), after.design?.id)
        assertTrue(after.isSaved)
        assertEquals(setOf("radius"), after.lockedTokens)
        assertFalse(after.isTemplateLocked)
    }

    @Test
    fun `a shuffle to another template takes its manifest and texts and clears a highlight that it lacks`() {
        val viewModel = viewModel(templates = listOf(musicCard03, cardWithoutBlur))
        viewModel.onIntent(TogglePhrase("blur"))
        viewModel.onIntent(SetTemplateLocked(isLocked = false))

        viewModel.shuffleUntil(template = cardWithoutBlur.id)

        val after = viewModel.state.value
        assertEquals(cardWithoutBlur, after.manifest)
        assertEquals(cardWithoutBlur.id, after.recipe?.template)
        assertEquals(mapOf("title" to "Trail Notes"), after.recipe?.slots)
        assertNull(after.highlightedToken)
    }

    @Test
    fun `Back while a changed design is still being saved does not lead to a second copy`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(Shuffle)
        designs.writeMillis = 100

        viewModel.onIntent(ToggleSave)
        viewModel.onIntent(GoBack)
        advanceUntilIdle()
        if (viewModel.state.value.asksBefore != null) viewModel.onIntent(KeepChanges)
        advanceUntilIdle()

        assertEquals(1, savedDesigns().size)
    }

    @Test
    fun `Back while kept changes are still being saved does not ask again`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(Shuffle)
        viewModel.onIntent(GoBack)
        designs.writeMillis = 100

        viewModel.onIntent(KeepChanges)
        viewModel.onIntent(GoBack)
        advanceUntilIdle()

        assertNull(viewModel.state.value.asksBefore)
        assertEquals(1, savedDesigns().size)
    }

    @Test
    fun `a picked look changes only the look and the prompt and picked back it is no change`() {
        designs.setDesigns(listOf(design.copy(recipe = ringRing)))
        val viewModel = viewModel()
        val before = viewModel.state.value
        val blocks = checkNotNull(before.recipe?.blocks)
        viewModel.onIntent(SetLooksLocked(isLocked = true))

        viewModel.onIntent(SetLook(BlockLook.SECOND_BUTTON_SOFT))
        viewModel.onIntent(SetLook(BlockLook.LOADER_DOTS))

        val after = viewModel.state.value
        val newBlocks = blocks.copy(looks = blocks.looks + (BlockKind.SECOND_BUTTON to BlockLook.SECOND_BUTTON_SOFT))
        assertEquals(before.recipe.copy(blocks = newBlocks), after.recipe)
        assertEquals(newBlocks.toManifest(ringRing.title), after.manifest)
        assertNotEquals(before.prompt, after.prompt)
        assertTrue(after.isChanged)

        viewModel.onIntent(SetLook(BlockLook.SECOND_BUTTON_UNDERLINED))

        assertEquals(before.copy(areLooksLocked = true), viewModel.state.value)
    }

    @Test
    fun `the swatches of a design made of blocks are only the colors that it shows`() {
        designs.setDesigns(listOf(design.copy(recipe = ringRing)))

        val state = viewModel().state.value

        val shownTokens = checkNotNull(state.manifest).tokens
        val shownColors = shownTokens.values.filterIsInstance<TokenValue.Color>().map { it.hex }.toSet()
        assertEquals(shownColors, state.swatches.toSet())
    }

    @Test
    fun `after a picked look Back asks and Save makes a copy`() {
        designs.setDesigns(listOf(design.copy(recipe = ringRing)))
        val viewModel = viewModel()
        viewModel.onIntent(SetLook(BlockLook.SECOND_BUTTON_SOFT))
        val changed = viewModel.state.value.recipe

        viewModel.onIntent(GoBack)
        assertEquals(AfterChanges.GoBack, viewModel.state.value.asksBefore)
        viewModel.onIntent(StayWithChanges)
        viewModel.onIntent(ToggleSave)

        assertEquals(ringRing, stored(design.id)?.recipe)
        assertEquals(changed, stored(DesignId(2))?.recipe)
        assertTrue(viewModel.state.value.isSaved)
    }

    @Test
    fun `Shuffle leaves locked looks and says so when every token is locked too`() {
        designs.setDesigns(listOf(design.copy(recipe = ringRing)))
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        val before = viewModel.state.value.recipe
        viewModel.onIntent(SetLooksLocked(isLocked = true))

        viewModel.onIntent(Shuffle)
        val shuffled = viewModel.state.value.recipe
        TokenPanel.entries.forEach { viewModel.onIntent(SetPanelLocked(it, isLocked = true)) }
        viewModel.onIntent(Shuffle)

        assertEquals(before?.blocks, shuffled?.blocks)
        assertNotEquals(before?.tokens, shuffled?.tokens)
        assertEquals(shuffled, viewModel.state.value.recipe)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.EVERYTHING_LOCKED)), effects)
    }

    @Test
    fun `a small model or none shows that Remix needs Gemma and a Gemma model that gets ready changes it`() {
        models = FakeModelRepository()
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        assertFalse(viewModel.state.value.remix.hasModel)

        viewModel.onIntent(OpenAiModels)
        assertEquals(listOf<DetailEffect>(DetailEffect.Navigate(AiModelsNavKey)), effects)

        val downloads = FakeModelRepository(emptyList(), pickedModel = arrangingModel, allModels = gemmaModels)
        models = downloads
        val viewModelWithoutModel = viewModel()
        assertFalse(viewModelWithoutModel.state.value.remix.hasModel)
        downloads.show(arrangingModel, ModelState.Ready)
        assertTrue(viewModelWithoutModel.state.value.remix.hasModel)
        downloads.show(arrangingModel, ModelState.NotInstalled())
        assertFalse(viewModelWithoutModel.state.value.remix.hasModel)
    }

    @Test
    fun `the design opens with its model known also while the list of models has not answered`() {
        models = object : ModelRepository by gemma() {
            override val models = MutableSharedFlow<List<ModelItem>>()
        }

        val state = viewModel().state.value

        assertFalse(state.isLoading)
        assertTrue(state.remix.hasModel)
    }

    @Test
    fun `a remix is shown with its row of versions and an empty field`() = runTest {
        reply("corners: 4")
        val viewModel = viewModel()
        viewModel.onIntent(SetRemixText("like a rainy evening"))

        viewModel.onIntent(Remix("like a rainy evening"))
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(
            listOf(VersionKind.First, VersionKind.Remix("like a rainy evening")),
            state.versions.map {
                it.kind
            },
        )
        assertEquals(state.versions.last().design, state.design)
        assertEquals(TokenValue.Number(4), state.recipe?.tokens?.get("radius"))
        assertTrue("corners (4px)" in state.prompt?.text.orEmpty())
        assertFalse(state.isChanged)
        assertEquals(RemixUiState(hasModel = true), state.remix)
    }

    @Test
    fun `a remix of a widget changes its look and keeps its kind and its texts`() = runTest {
        designs.addToFeed(listOf(strawberryClock), DesignSource.SHUFFLE)
        val viewModel = viewModel(id = 2)

        remix(viewModel, "font: serif\ncorners: 4")

        val remixed = viewModel.state.value.recipe
        assertEquals(TokenValue.Option("serif"), remixed?.tokens?.get("font"))
        assertEquals(strawberryClock.blocks?.widget, remixed?.blocks?.widget)
        assertEquals(strawberryClock.blocks?.rows, remixed?.blocks?.rows)
    }

    @Test
    fun `the prompt of a widget names its three sizes only with the screen sizes`() = runTest {
        designs.addToFeed(listOf(strawberryClock), DesignSource.SHUFFLE)
        val viewModel = viewModel(id = 2)

        assertTrue("Show it in three sizes" in viewModel.state.value.prompt?.text.orEmpty())
        viewModel.onIntent(SetIncludeScreenSizes(false))

        assertFalse("Show it in three sizes" in viewModel.state.value.prompt?.text.orEmpty())
    }

    @Test
    fun `the row of versions has the values that a stored design lacks`() = runTest {
        val viewModel = viewModel()

        remix(viewModel, "corners: 4")

        val original = viewModel.state.value.versions.first().design
        assertEquals(resolvedDesign, original)
    }

    @Test
    fun `Original shows the first version with the locks and the size of before and Save keeps the shown one`() =
        runTest {
            val viewModel = viewModel()
            viewModel.onIntent(SetTokenLocked("font", isLocked = true))
            viewModel.onIntent(SelectSize(DesignSize.TABLET))
            remix(viewModel, "corners: 4")

            viewModel.onIntent(ShowVersion(design.id))

            val state = viewModel.state.value
            assertEquals(resolvedDesign, state.design)
            assertEquals(TokenValue.Number(32), state.recipe?.tokens?.get("radius"))
            assertEquals(2, state.versions.size)
            assertEquals(setOf("font"), state.lockedTokens)
            assertEquals(DesignSize.TABLET, state.size)
            viewModel.onIntent(ShowVersion(DesignId(2)))
            viewModel.onIntent(ToggleSave)
            assertEquals(listOf(DesignId(2)), savedDesigns().map { it.id })
            assertTrue(viewModel.state.value.isSaved)
        }

    @Test
    fun `changes by hand stand in the row before the remix that started from them`() = runTest {
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(31)))

        remix(viewModel, "font: serif")

        val versions = viewModel.state.value.versions
        assertEquals(
            listOf(VersionKind.First, VersionKind.ByHand, VersionKind.Remix("calmer")),
            versions.map {
                it.kind
            },
        )
        assertEquals(TokenValue.Number(31), versions[1].design.recipe.tokens["radius"])
        assertEquals(TokenValue.Number(31), viewModel.state.value.recipe?.tokens?.get("radius"))
    }

    @Test
    fun `another version with changes by hand asks and Stay keeps them on the screen`() = runTest {
        val viewModel = viewModel()
        remix(viewModel, "corners: 4")
        viewModel.onIntent(SetToken("radius", TokenValue.Number(9)))
        val changed = viewModel.state.value

        viewModel.onIntent(ShowVersion(DesignId(2)))
        assertEquals(changed, viewModel.state.value)
        viewModel.onIntent(ShowVersion(design.id))
        assertEquals(changed.copy(asksBefore = AfterChanges.ShowVersion(design.id)), viewModel.state.value)
        viewModel.onIntent(StayWithChanges)

        assertEquals(changed, viewModel.state.value)
    }

    @Test
    fun `Discard drops the changes and shows the tapped version and a second tap on it does nothing`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        remix(viewModel, "corners: 4")
        viewModel.onIntent(SetToken("radius", TokenValue.Number(9)))
        viewModel.onIntent(ShowVersion(design.id))

        repeat(2) { viewModel.onIntent(DiscardChanges) }

        assertEquals(resolvedDesign, viewModel.state.value.design)
        assertFalse(viewModel.state.value.isChanged)
        assertNull(viewModel.state.value.asksBefore)
        assertEquals(emptyList(), savedDesigns())
        assertEquals(emptyList(), effects)
    }

    @Test
    fun `Save as new keeps the changes in Library and then shows the tapped version`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        remix(viewModel, "corners: 4")
        viewModel.onIntent(SetToken("radius", TokenValue.Number(9)))
        viewModel.onIntent(ShowVersion(design.id))

        viewModel.onIntent(KeepChanges)

        assertEquals(listOf(TokenValue.Number(9)), savedDesigns().map { it.recipe.tokens["radius"] })
        assertEquals(resolvedDesign, viewModel.state.value.design)
        assertEquals(2, viewModel.state.value.versions.size)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.SAVED_AS_NEW)), effects)
    }

    @Test
    fun `changes that cannot be kept stay and the tapped version is not shown`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        remix(viewModel, "corners: 4")
        viewModel.onIntent(SetToken("radius", TokenValue.Number(9)))
        val changed = viewModel.state.value
        viewModel.onIntent(ShowVersion(design.id))
        designs.failsWrites = true

        viewModel.onIntent(KeepChanges)

        assertEquals(changed, viewModel.state.value)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.COULD_NOT_SAVE)), effects)
    }

    @Test
    fun `a saved copy starts a row of its own`() = runTest {
        val viewModel = viewModel()
        remix(viewModel, "corners: 4")
        viewModel.onIntent(SetToken("radius", TokenValue.Number(9)))

        viewModel.onIntent(ToggleSave)

        assertEquals(listOf(DesignId(3)), viewModel.state.value.versions.map { it.design.id })
    }

    @Test
    fun `while Gemma works nothing changes the design and a second wish is ignored`() = runTest {
        reply("corners: 4")
        engine.replyMillis = REPLY_MILLIS
        val viewModel = viewModel()
        viewModel.onIntent(Remix("calmer"))
        val working = viewModel.state.value
        assertEquals("calmer", working.remix.workingOn)

        listOf(
            SetToken("radius", TokenValue.Number(9)),
            SetTokenLocked("radius", isLocked = true),
            SetPanelLocked(TokenPanel.COLORS, isLocked = true),
            SetTemplateLocked(isLocked = false),
            SetLooksLocked(isLocked = true),
            Shuffle,
            ToggleSave,
            AddToCollection,
            ShowVersion(DesignId(2)),
            SetRemixText("darker"),
            Remix("darker"),
        ).forEach(viewModel::onIntent)
        assertEquals(working, viewModel.state.value)
        viewModel.onIntent(SelectSize(DesignSize.TABLET))
        viewModel.onIntent(SetExpanded(true))
        assertEquals(working.copy(size = DesignSize.TABLET, isExpanded = true), viewModel.state.value)
        advanceUntilIdle()

        assertEquals(1, engine.prompts.size)
        assertEquals(VersionKind.Remix("calmer"), viewModel.state.value.versions.last().kind)
        assertEquals(DesignSize.TABLET, viewModel.state.value.size)
    }

    @Test
    fun `a remix waits for a running write and starts from the saved copy`() = runTest {
        reply("font: serif")
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(9)))
        designs.writeMillis = 1_000
        viewModel.onIntent(ToggleSave)

        viewModel.onIntent(Remix("calmer"))
        assertEquals("calmer", viewModel.state.value.remix.workingOn)
        assertEquals(emptyList(), engine.prompts)
        advanceUntilIdle()

        assertEquals(
            listOf(DesignId(2) to VersionKind.First, DesignId(3) to VersionKind.Remix("calmer")),
            viewModel.state.value.versions.map { it.design.id to it.kind },
        )
    }

    @Test
    fun `Cancel gives the panel back at once with the words and stores nothing`() = runTest {
        reply("corners: 4")
        engine.replyMillis = REPLY_MILLIS
        val viewModel = viewModel()
        viewModel.onIntent(SetRemixText("like a rainy evening"))
        val before = viewModel.state.value
        viewModel.onIntent(Remix("like a rainy evening"))

        viewModel.onIntent(CancelRemix)
        assertEquals(before, viewModel.state.value)
        advanceUntilIdle()

        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun `Back stops a remix and then asks about changes by hand`() = runTest {
        reply("corners: 4")
        engine.replyMillis = REPLY_MILLIS
        val viewModel = viewModel()
        viewModel.onIntent(SetToken("radius", TokenValue.Number(9)))
        val changed = viewModel.state.value
        viewModel.onIntent(Remix("calmer"))

        viewModel.onIntent(GoBack)
        advanceUntilIdle()

        assertEquals(changed.copy(asksBefore = AfterChanges.GoBack), viewModel.state.value)
    }

    @Test
    fun `each error shows its problem and keeps the words and a changed text takes it away`() = runTest {
        val problems = mapOf(
            FailureReason.TIMED_OUT to RemixProblem.TOO_SLOW,
            FailureReason.OUT_OF_MEMORY to RemixProblem.NO_MEMORY,
            FailureReason.NO_SPACE to RemixProblem.NO_SPACE,
            FailureReason.ENGINE_HUNG to RemixProblem.MODEL_HUNG,
            FailureReason.MODEL_MISSING to RemixProblem.OTHER,
            FailureReason.INVALID_OUTPUT to RemixProblem.OTHER,
            FailureReason.UNKNOWN to RemixProblem.OTHER,
        )
        assertEquals(FailureReason.entries.toSet(), problems.keys)
        val viewModel = viewModel()

        problems.forEach { (reason, problem) ->
            viewModel.onIntent(SetRemixText("asdf"))
            assertNull(viewModel.state.value.remix.problem)
            engine.queueReplies(EngineReply.Failed(reason, "planted"))
            viewModel.onIntent(Remix("asdf"))
            advanceUntilIdle()
            assertEquals(RemixUiState("asdf", hasModel = true, problem = problem), viewModel.state.value.remix)
        }
        assertEquals(1, viewModel.state.value.versions.size)
    }

    @Test
    fun `a full disk and a reply without a change have their own problem and all locked has the message`() = runTest {
        val viewModel = viewModel()
        val effects = viewModel.recordEffects()
        designs.failsWrites = true
        remix(viewModel, "corners: 4")
        assertEquals(RemixProblem.NOT_STORED, viewModel.state.value.remix.problem)

        designs.failsWrites = false
        remix(viewModel, "corners: 32")
        assertEquals(RemixProblem.NOTHING_CHANGED, viewModel.state.value.remix.problem)

        viewModel.onIntent(SetTokenLocked("radius", isLocked = true))
        remix(viewModel, "corners: 4")
        assertEquals(RemixProblem.NOTHING_CHANGED_WITH_LOCKS, viewModel.state.value.remix.problem)

        TokenPanel.entries.forEach { viewModel.onIntent(SetPanelLocked(it, isLocked = true)) }
        remix(viewModel, "corners: 4")
        assertEquals(RemixUiState(hasModel = true), viewModel.state.value.remix)
        assertEquals(listOf<DetailEffect>(DetailEffect.ShowMessage(DetailMessage.EVERYTHING_LOCKED)), effects)
    }

    @Test
    fun `a wish has at most 100 characters and no half emoji and keeps its last space while it is typed`() {
        val viewModel = viewModel()
        val texts = mapOf(
            "like " to "like ",
            "a".repeat(100) to "a".repeat(100),
            "a".repeat(120) to "a".repeat(100),
            "a".repeat(99) + "\uD83D\uDE00" to "a".repeat(99),
        )

        texts.forEach { (typed, expected) ->
            viewModel.onIntent(SetRemixText(typed))
            assertEquals(expected, viewModel.state.value.remix.text)
        }
        viewModel.onIntent(Remix("  "))
        assertNull(viewModel.state.value.remix.workingOn)
    }

    @Test
    fun `a new color changes the list of left open details and keeps the three other designs`() {
        val viewModel = viewModel(presets = variedPresets)
        viewModel.onIntent(SelectPromptView(PromptView.VAGUE))
        val before = viewModel.state.value
        assertEquals(PromptView.VAGUE, before.promptView)
        assertEquals(3, before.otherDesigns.size)

        viewModel.onIntent(SetToken("primary", TokenValue.Color("#00FF00")))

        val after = viewModel.state.value
        val mainColor = after.vague?.leftOpen?.single { it.kind == DetailKind.MAIN_COLOR }
        assertEquals("bright green main color", mainColor?.text)
        assertEquals(before.vague?.text, after.vague?.text)
        assertEquals(before.otherDesigns, after.otherDesigns)
    }

    @Test
    fun `Shuffle brings a new vague prompt and list and three new designs in one update`() = runTest {
        val viewModel = viewModel(presets = variedPresets)
        val before = viewModel.state.value
        val states = mutableListOf<DetailUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.toList(states) }

        viewModel.onIntent(Shuffle)

        val after = viewModel.state.value
        assertNotEquals(before.vague?.text, after.vague?.text)
        assertNotEquals(before.vague?.leftOpen, after.vague?.leftOpen)
        assertEquals(3, after.otherDesigns.size)
        assertTrue(after.otherDesigns.none { it in before.otherDesigns })
        assertEquals(listOf(before, after), states)
    }

    @Test
    fun `a remix and Original each come with their own vague prompt and three other designs in one update`() = runTest {
        val backgrounds = listOf("#FFD8C2", "#C9DDF5", "#39FF88", "#0E2A33")
        val palette = samplePresets.tones.single().palettes.single()
        val tones = backgrounds.map { background ->
            TonePreset(background, listOf(palette.copy(palette.colors + ("bg" to TokenValue.Color(background)))))
        }
        val presets = variedPresets.copy(tones = tones)
        val viewModel = viewModel(presets = presets)
        val states = mutableListOf<DetailUiState>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.toList(states) }

        remix(viewModel, "background: #C9DDF5")
        assertEquals("#C9DDF5", viewModel.state.value.recipe?.background())
        viewModel.onIntent(ShowVersion(design.id))
        assertEquals("#0E2A33", viewModel.state.value.recipe?.background())

        val styles = presets.styles.map { it.name }.toSet()
        states.forEach { state ->
            val recipe = checkNotNull(state.recipe)
            assertEquals(backgrounds.toSet() - recipe.background(), state.otherDesigns.map { it.background() }.toSet())
            assertEquals(vaguePromptOf(recipe, musicCard03, sampleTokenWording, styles), state.vague)
        }
    }

    @Test
    fun `a change made while another version opens stays and the question comes`() = runTest {
        val slowTemplates = object : TemplateRepository by FakeTemplateRepository() {
            override suspend fun presets(): Presets {
                delay(REPLY_MILLIS)
                return samplePresets
            }
        }
        val viewModel = viewModel(templateRepository = slowTemplates)
        advanceUntilIdle()
        remix(viewModel, "corners: 4")
        val remixed = viewModel.state.value

        viewModel.onIntent(ShowVersion(design.id))
        assertEquals(remixed, viewModel.state.value)
        viewModel.onIntent(SetToken("radius", TokenValue.Number(9)))
        advanceUntilIdle()
        assertEquals(remixed.design, viewModel.state.value.design)
        assertEquals(TokenValue.Number(9), viewModel.state.value.recipe?.tokens?.get("radius"))
        assertEquals(AfterChanges.ShowVersion(design.id), viewModel.state.value.asksBefore)

        viewModel.onIntent(DiscardChanges)
        viewModel.onIntent(Shuffle)
        advanceUntilIdle()
        assertEquals(remixed.design, viewModel.state.value.design)
        assertEquals(TokenValue.Number(2), viewModel.state.value.recipe?.tokens?.get("radius"))
        assertEquals(AfterChanges.ShowVersion(design.id), viewModel.state.value.asksBefore)

        viewModel.onIntent(DiscardChanges)
        advanceUntilIdle()
        assertEquals(resolvedDesign, viewModel.state.value.design)
        assertFalse(viewModel.state.value.isChanged)
        assertNull(viewModel.state.value.asksBefore)
    }

    private fun Recipe.background(): String = (tokens.getValue("bg") as TokenValue.Color).hex

    private fun gemma() = FakeModelRepository(readyModels = listOf(arrangingModel), allModels = gemmaModels)

    private fun reply(text: String) = engine.queueReplies(EngineReply.Text(text, stats = null))

    private fun TestScope.remix(viewModel: DetailViewModel, text: String) {
        reply(text)
        viewModel.onIntent(Remix("calmer"))
        advanceUntilIdle()
    }

    private fun DetailViewModel.recordEffects(): MutableList<DetailEffect> = mutableListOf<DetailEffect>().also {
        viewModelScope.launch { effects.toList(it) }
    }

    private fun savedDesigns(): List<Design> = runBlocking { designs.observeSavedDesigns().first() }

    private fun stored(id: DesignId): Design? = runBlocking { designs.observeDesign(id).first() }

    private fun viewModel(
        id: Long = 1,
        templates: List<TemplateManifest> = listOf(musicCard03),
        presets: Presets = samplePresets,
        templateRepository: TemplateRepository = FakeTemplateRepository(templates, presets = presets),
    ): DetailViewModel = DetailViewModel(
        designs,
        templateRepository,
        ShuffleDesign(templateRepository),
        FindOtherDesigns(templateRepository),
        RateDesign(designs, FakeCollectionRepository(), templateRepository, tasteRepository),
        RemixDesign(ModelSession(engine, models, MainScope()), designs, templateRepository),
        models,
        DetailNavKey(DesignId(id)),
    )

    private fun Design.withTags(vararg tags: String): Design = copy(recipe = recipe.copy(tags = tags.toList()))

    private fun DetailViewModel.shuffleUntil(template: String) = repeat(MAX_SHUFFLES) {
        if (state.value.recipe?.template != template) onIntent(Shuffle)
    }

    private fun compiledPrompt(includeScreenSizes: Boolean) =
        compilePrompt(design.recipe, musicCard03, sampleTokenWording, includeScreenSizes)
}

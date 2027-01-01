package dev.taiphuong.motif.feature.feed.impl

import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.testing.asSnapshot
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.typesInFeed
import dev.taiphuong.motif.core.testing.fake.FakeCollectionRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakePhoneCondition
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.DesignSource
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.FeedWriteResult
import dev.taiphuong.motif.domain.generation.arrange.ArrangeDesign
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.loadmore.LoadMore
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.generation.usecase.FillFeedPage
import dev.taiphuong.motif.domain.generation.usecase.GenerateRecipe
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.RateDesign
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartFeedAgain
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.job
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {
    private val buttonTemplate = ctaButton01
    private val bothTemplates = listOf(musicCard03, buttonTemplate)
    private val templates = FakeTemplateRepository(bothTemplates)
    private val tasteRepository = FakeTasteRepository()
    private val tasteSettings = FakeTasteSettingsRepository()
    private val readTastes = ReadTastes(tasteRepository, tasteSettings)

    private var models = FakeModelRepository()
    private val engine = EngineOfRefusedReplies()
    private val phoneCondition = FakePhoneCondition()

    private val tidalGlass = sampleDesign(1, "Tidal Glass")
    private val lemonPress = sampleDesign(2, "Lemon Press").withTemplate(buttonTemplate.id)
    private val tidalGlassCell =
        DesignCell(DesignId(1), "Tidal Glass", ComponentType.CARD, tidalGlass.recipe.resolved(musicCard03), false, 0)
    private val lemonPressCell =
        DesignCell(
            DesignId(2),
            "Lemon Press",
            ComponentType.BUTTON,
            lemonPress.recipe.resolved(buttonTemplate),
            false,
            0,
        )

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun `each design becomes a cell with the type of its template`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass, lemonPress)))

        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.shownCells())
    }

    @Test
    fun `the first design is known before any page is read`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(lemonPress, tidalGlass)))

        assertEquals(lemonPress.id, viewModel.state.value.firstDesign)
        assertFalse(viewModel.state.value.firstHasNoCell)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `a screen in the feed has a cell`() = runTest {
        val screen = Design(DesignId(3), sampleBlocks.first().recipe)

        val viewModel = viewModelOf(FakeDesignRepository(listOf(screen, tidalGlass)))

        assertEquals(listOf(ComponentType.SCREEN, ComponentType.CARD), viewModel.shownCells().map { it.type })
        assertFalse(viewModel.state.value.firstHasNoCell)
    }

    @Test
    fun `a selected type has only its own cells and its own first design until All is selected again`() = runTest {
        val viewModel = viewModelOf(repositoryWithBothTypes())

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        val buttons = viewModel.state.value
        assertEquals(listOf(lemonPressCell), viewModel.shownCells())
        assertEquals(lemonPress.id, buttons.firstDesign)
        assertFalse(buttons.isLoading)

        viewModel.onIntent(FeedIntent.SelectType(null))
        val all = viewModel.state.value
        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.shownCells())
        assertEquals(tidalGlass.id, all.firstDesign)
    }

    @Test
    fun `a tap on the selected type changes nothing`() = runTest {
        val viewModel = viewModelOf(repositoryWithBothTypes())
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        val stateBefore = viewModel.state.value

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))

        assertEquals(stateBefore, viewModel.state.value)
    }

    @Test
    fun `the pages of a type stop when another type is picked`() = runTest {
        val repository = repositoryWithBothTypes()
        val openFeeds = mutableListOf<ComponentType?>()
        val repositoryWithOpenFeeds = object : DesignRepository by repository {
            override fun feed(type: ComponentType?): Flow<PagingData<Design>> =
                repository.feed(type).onStart { openFeeds.add(type) }.onCompletion { openFeeds.remove(type) }
        }
        val viewModel = viewModelOf(repositoryWithOpenFeeds)

        listOf(ComponentType.BUTTON, null, ComponentType.BUTTON).forEach { type ->
            viewModel.onIntent(FeedIntent.SelectType(type))
            viewModel.shownCells()

            assertEquals(listOf(type), openFeeds)
        }
    }

    @Test
    fun `a token that a design leaves out has the value of its template`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass)))

        assertFalse("surfaceAlpha" in tidalGlass.recipe.tokens)
        assertEquals(TokenValue.Number(14), viewModel.shownCells().single().recipe.tokens["surfaceAlpha"])
    }

    @Test
    fun `a design whose template does not exist has no cell`() = runTest {
        val lostDesign = sampleDesign(3, "Lost Design").withTemplate("deleted_01")
        val viewModel = viewModelOf(FakeDesignRepository(listOf(lostDesign, tidalGlass)))

        assertEquals(listOf(tidalGlassCell), viewModel.shownCells())
    }

    @Test
    fun `the cells follow changes in the repository`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass))
        val viewModel = viewModelOf(repository)

        assertEquals(listOf(tidalGlassCell), viewModel.shownCells())
        repository.setDesigns(listOf(lemonPress, tidalGlass))

        assertEquals(listOf(lemonPressCell, tidalGlassCell), viewModel.shownCells())
        assertEquals(lemonPress.id, viewModel.state.value.firstDesign)
    }

    @Test
    fun `the cell of a saved design is saved`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass.copy(isSaved = true), lemonPress))
        val viewModel = viewModelOf(repository)

        assertEquals(listOf(true, false), viewModel.savedMarks())
    }

    @Test
    fun `a design is saved and its save mark is removed again`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass, lemonPress)))

        viewModel.onIntent(FeedIntent.SetSaved(lemonPress.id, isSaved = true))
        assertEquals(listOf(false, true), viewModel.savedMarks())

        viewModel.onIntent(FeedIntent.SetSaved(lemonPress.id, isSaved = false))
        assertEquals(listOf(false, false), viewModel.savedMarks())
    }

    @Test
    fun `a save teaches the tags of the design and taking it away takes the lesson back`() = runTest {
        val warmDesign = tidalGlass.copy(recipe = tidalGlass.recipe.copy(tags = listOf("warm")))
        val viewModel = viewModelOf(FakeDesignRepository(listOf(warmDesign)))

        viewModel.onIntent(FeedIntent.SetSaved(warmDesign.id, isSaved = true))
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 2.0), tasteRepository.weights())

        viewModel.onIntent(FeedIntent.SetSaved(warmDesign.id, isSaved = false))
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 1.0), tasteRepository.weights())
    }

    @Test
    fun `Not for me takes the design out of the feed with its lesson and Undo gives both back`() = runTest {
        val warmDesign = tidalGlass.copy(recipe = tidalGlass.recipe.copy(tags = listOf("warm")))
        val viewModel = viewModelOf(FakeDesignRepository(listOf(warmDesign, lemonPress), bothTemplates))
        val cellsBefore = viewModel.shownCells()

        viewModel.onIntent(FeedIntent.NotForMe(warmDesign.id))
        assertEquals(FeedEffect.OfferUndo(warmDesign.id, hasUndoFailed = false), viewModel.effects.first())
        assertEquals(listOf(lemonPressCell), viewModel.shownCells())
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 0.75), tasteRepository.weights())

        viewModel.onIntent(FeedIntent.UndoNotForMe(warmDesign.id))
        assertEquals(cellsBefore, viewModel.shownCells())
        assertEquals(mapOf(Tag(TagKind.TONE, "warm") to 1.0), tasteRepository.weights())
        viewModel.onIntent(FeedIntent.OpenSettings)
        assertEquals(FeedEffect.Navigate(SettingsNavKey), viewModel.effects.first())
    }

    @Test
    fun `a design that can't be hidden stays and an Undo that failed is offered again`() = runTest {
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        repository.failsWrites = true
        viewModel.onIntent(FeedIntent.NotForMe(tidalGlass.id))
        assertEquals(FeedEffect.ShowHideFailure, viewModel.effects.first())
        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.shownCells())

        repository.failsWrites = false
        viewModel.onIntent(FeedIntent.NotForMe(tidalGlass.id))
        assertEquals(FeedEffect.OfferUndo(tidalGlass.id, hasUndoFailed = false), viewModel.effects.first())
        repository.failsWrites = true
        viewModel.onIntent(FeedIntent.UndoNotForMe(tidalGlass.id))

        assertEquals(FeedEffect.OfferUndo(tidalGlass.id, hasUndoFailed = true), viewModel.effects.first())
        assertEquals(listOf(lemonPressCell), viewModel.shownCells())
    }

    @Test
    fun `a type whose last design is hidden is filled and Undo brings the design back before the new ones`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        runCurrent()

        viewModel.onIntent(FeedIntent.NotForMe(lemonPress.id))
        awaitEndOfMix(viewModel, MixState.ADDED)
        assertEquals(listOf(buttonTemplate.id), repository.templateOfEachPage())
        assertEquals(20, viewModel.shownCells().size)

        viewModel.onIntent(FeedIntent.UndoNotForMe(lemonPress.id))
        runCurrent()
        assertEquals(lemonPressCell, viewModel.shownCells().first())
        assertEquals(21, viewModel.shownCells().size)
        assertEquals(lemonPress.id, viewModel.state.value.firstDesign)
        assertEquals(1, repository.addedPages.size)
    }

    @Test
    fun `when a write fails the cells stay as they are`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass.copy(isSaved = true), lemonPress))
        val viewModel = viewModelOf(repository)
        val cellsBefore = viewModel.shownCells()
        repository.failsWrites = true

        viewModel.onIntent(FeedIntent.SetSaved(tidalGlass.id, isSaved = false))
        viewModel.onIntent(FeedIntent.SetSaved(lemonPress.id, isSaved = true))

        assertEquals(cellsBefore, viewModel.shownCells())
    }

    @Test
    fun `a quick mix adds 20 designs of the selected type after the others`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))

        viewModel.onIntent(FeedIntent.QuickMix)
        viewModel.awaitMix(MixState.ADDED)

        val buttons = viewModel.shownCells()
        assertEquals(List(20) { ctaButton01.id }, repository.addedPages.single().map { it.template })
        assertEquals(listOf("Lemon Press") + repository.addedPages.single().map { it.title }, buttons.map { it.title })
    }

    @Test
    fun `a second tap while a quick mix works starts nothing`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.QuickMix)
        val jobsOfFirstTap = viewModel.runningJobs()

        viewModel.onIntent(FeedIntent.QuickMix)

        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        assertEquals(jobsOfFirstTap, viewModel.runningJobs())
        viewModel.awaitMix(MixState.ADDED)
        assertEquals(1, repository.addedPages.size)
    }

    @Test
    fun `a quick mix that can't be written fails and the next tap adds the page`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        repository.failsWrites = true

        viewModel.onIntent(FeedIntent.QuickMix)
        viewModel.awaitMix(MixState.FAILED)
        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.shownCells())

        repository.failsWrites = false
        viewModel.onIntent(FeedIntent.QuickMix)
        viewModel.awaitMix(MixState.ADDED)
        assertEquals(22, viewModel.shownCells().size)
    }

    @Test
    fun `reading the cells to the end adds nothing`() = runTest {
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)

        viewModel.state.value.cells.asSnapshot { scrollTo(1) }

        assertEquals(MixState.READY, viewModel.state.value.mix)
        assertEquals(emptyList(), repository.addedPages)
    }

    @Test
    fun `another type clears the result of the last quick mix`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()

        viewModel.onIntent(FeedIntent.QuickMix)
        viewModel.awaitMix(MixState.ADDED)
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        assertEquals(MixState.READY, viewModel.state.value.mix)

        repository.failsWrites = true
        viewModel.onIntent(FeedIntent.QuickMix)
        viewModel.awaitMix(MixState.FAILED)
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        assertEquals(MixState.READY, viewModel.state.value.mix)
    }

    @Test
    fun `a quick mix goes on after another type is picked and adds the type of its tap`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        viewModel.onIntent(FeedIntent.QuickMix)

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))

        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        viewModel.awaitMix(MixState.ADDED)
        assertEquals(setOf(ctaButton01.id), repository.addedPages.single().map { it.template }.toSet())
    }

    @Test
    fun `a page of the model counts up to 20 designs of its type and a second tap starts no other`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))

        repeat(2) { viewModel.onIntent(FeedIntent.LoadMore) }
        runCurrent()
        assertEquals(LoadMoreState.Working(0), viewModel.state.value.loadMore)
        engine.answerFor(designs = 1)
        viewModel.awaitLoadMore(LoadMoreState.Working(1))
        engine.answerFor(designs = 19)
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))
        runCurrent()

        assertEquals(
            List(20) {
                listOf(ctaButton01.id)
            },
            repository.addedPages.map { page -> page.map { it.template } },
        )
        assertEquals(21, viewModel.shownCells().size)
    }

    @Test
    fun `another chip ends a page and the new type gets its own near the end`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        engine.answerFor(designs = 2)
        viewModel.awaitLoadMore(LoadMoreState.Working(2))

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        runCurrent()
        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
        viewModel.onIntent(FeedIntent.NearEnd(repository.observeFeedIds(ComponentType.CARD).first().last()))
        engine.answerFor(designs = 20)
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))

        assertEquals(List(2) { ctaButton01.id } + List(20) { musicCard03.id }, repository.templateOfEachPage())
    }

    @Test
    fun `another chip right after the end came near starts no page of the old type`() = runTest {
        useQueuedMain()
        val viewModel = viewModelOf(repositoryWithBothTypes())
        runCurrent()

        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        runCurrent()

        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
    }

    @Test
    fun `without a model no page starts near the end`() = runTest {
        useQueuedMain()
        models.show(smallModel, ModelState.NotInstalled())
        val viewModel = viewModelOf(repositoryWithBothTypes())
        runCurrent()

        assertFalse(viewModel.state.value.startsNextPageByItself)
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        runCurrent()

        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
    }

    @Test
    fun `after a quick mix that failed no page starts until a tap`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        repository.failsWrites = true
        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.FAILED)

        assertFalse(viewModel.state.value.startsNextPageByItself)
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        runCurrent()
        assertEquals(LoadMoreState.Paused, viewModel.state.value.loadMore)

        repository.failsWrites = false
        viewModel.onIntent(FeedIntent.LoadMore)
        engine.answerFor(designs = 20)
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))
        assertTrue(viewModel.state.value.startsNextPageByItself)
    }

    @Test
    fun `a quick mix that fails ends a running page`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val writes = HeldWrites(repository, designsAtOnce = 1)
        val viewModel = viewModelOf(writes)
        runCurrent()
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        engine.answerFor(designs = 20)
        writes.started.await()

        repository.failsWrites = true
        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.FAILED)
        repository.failsWrites = false
        writes.mayEnd.complete(Unit)
        runCurrent()

        assertEquals(LoadMoreState.Paused, viewModel.state.value.loadMore)
        assertEquals(MixState.FAILED, viewModel.state.value.mix)
        assertEquals(1, repository.addedPages.size)
    }

    @Test
    fun `a page goes on after the 20 designs of a quick mix and its end takes the result of the mix away`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val writes = HeldWrites(repository, designsAtOnce = 1)
        val viewModel = viewModelOf(writes)
        runCurrent()
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        engine.answerFor(designs = 20)
        writes.started.await()

        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.ADDED)
        assertEquals(LoadMoreState.Working(0), viewModel.state.value.loadMore)
        writes.mayEnd.complete(Unit)
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))

        assertEquals(listOf(20) + List(20) { 1 }, repository.addedPages.map { it.size })
        assertEquals(MixState.READY, viewModel.state.value.mix)
    }

    @Test
    fun `Cancel keeps the designs and only a tap starts a new page`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.LoadMore)
        engine.answerFor(designs = 3)
        viewModel.awaitLoadMore(LoadMoreState.Working(3))

        viewModel.onIntent(FeedIntent.CancelLoadMore)
        runCurrent()
        assertEquals(LoadMoreState.Paused, viewModel.state.value.loadMore)
        assertFalse(viewModel.state.value.startsNextPageByItself)
        engine.answerFor(designs = 1)
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        runCurrent()
        assertEquals(LoadMoreState.Paused, viewModel.state.value.loadMore)
        assertEquals(5, viewModel.shownCells().size)

        viewModel.onIntent(FeedIntent.LoadMore)
        viewModel.awaitLoadMore(LoadMoreState.Working(1))
        viewModel.onIntent(FeedIntent.CancelLoadMore)
    }

    @Test
    fun `no page starts while a quick mix works`() = runTest {
        useQueuedMain()
        val writes = HeldWrites(repositoryWithBothTypes(), designsAtOnce = 20)
        val viewModel = viewModelOf(writes)
        runCurrent()
        viewModel.onIntent(FeedIntent.QuickMix)
        writes.started.await()

        viewModel.onIntent(FeedIntent.LoadMore)
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        runCurrent()

        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        writes.mayEnd.complete(Unit)
        awaitEndOfMix(viewModel, MixState.ADDED)
    }

    @Test
    fun `an empty type is filled at once while the last design of a stopped page is written`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(listOf(tidalGlass), bothTemplates)
        val writes = HeldWrites(repository, designsAtOnce = 1)
        val viewModel = viewModelOf(writes)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        viewModel.onIntent(FeedIntent.LoadMore)
        engine.answerFor(designs = 20)
        writes.started.await()

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        awaitEndOfMix(viewModel, MixState.ADDED)
        assertEquals(listOf(buttonTemplate.id), repository.templateOfEachPage())

        writes.mayEnd.complete(Unit)
        runCurrent()
        assertEquals(listOf(buttonTemplate.id, musicCard03.id), repository.templateOfEachPage())
        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
    }

    @Test
    fun `a page says why its rest was mixed`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()

        phoneCondition.reason = RestReason.BATTERY_SAVER
        viewModel.onIntent(FeedIntent.LoadMore)
        viewModel.awaitLoadMore(LoadMoreState.Done(RestReason.BATTERY_SAVER))

        assertEquals(listOf(20), repository.addedPages.map { it.size })
    }

    @Test
    fun `a page ends with the reason of the model or of the storage`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        val reasons = listOf(FailureReason.OUT_OF_MEMORY, FailureReason.NO_SPACE, FailureReason.UNKNOWN)

        reasons.forEach { reason ->
            engine.reply = EngineReply.Failed(reason, "no reply")
            engine.answerFor(designs = 1)
            viewModel.onIntent(FeedIntent.LoadMore)
            viewModel.awaitLoadMore(LoadMoreState.Failed(reason))
        }
        phoneCondition.reason = RestReason.BATTERY_SAVER
        repository.failsWrites = true
        viewModel.onIntent(FeedIntent.LoadMore)
        viewModel.awaitLoadMore(LoadMoreState.NotStored)

        assertEquals(emptyList(), repository.addedPages)
    }

    @Test
    fun `the reason of a failure stays after Quick mix and another chip until the next tap on Load more`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        val failure = LoadMoreState.Failed(FailureReason.OUT_OF_MEMORY)
        engine.reply = EngineReply.Failed(FailureReason.OUT_OF_MEMORY, "no memory")
        engine.answerFor(designs = 1)
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        viewModel.awaitLoadMore(failure)

        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.ADDED)
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        runCurrent()
        assertEquals(failure, viewModel.state.value.loadMore)
        assertFalse(viewModel.state.value.startsNextPageByItself)
        assertEquals(1, repository.addedPages.size)

        viewModel.onIntent(FeedIntent.LoadMore)
        viewModel.awaitLoadMore(LoadMoreState.Working(0))
    }

    @Test
    fun `a fresh start of the feed cancels the page`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.LoadMore)
        engine.answerFor(designs = 1)
        viewModel.awaitLoadMore(LoadMoreState.Working(1))

        tasteSettings.setWantsFreshFeed(true)
        viewModel.onIntent(FeedIntent.Shown)
        awaitEndOfMix(viewModel, MixState.ADDED)
        engine.answerFor(designs = 1)
        runCurrent()

        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
        assertEquals(1, repository.addedPages.size)
        assertEquals(20, viewModel.shownCells().size)
    }

    @Test
    fun `the state follows whether the picked model can arrange`() = runTest {
        val readyModels = listOf(smallModel, arrangingModel)
        models = FakeModelRepository(readyModels, allModels = readyModels)
        val viewModel = viewModelOf(repositoryWithBothTypes())
        runCurrent()
        assertFalse(viewModel.state.value.canArrange)

        models.pick(arrangingModel.id)
        runCurrent()

        assertTrue(viewModel.state.value.canArrange)
    }

    @Test
    fun `a model that is deleted while a page runs ends it and there is no model any more`() = runTest {
        useQueuedMain()
        val viewModel = viewModelOf(repositoryWithBothTypes())
        runCurrent()
        assertTrue(viewModel.state.value.hasModel)
        viewModel.onIntent(FeedIntent.LoadMore)
        engine.answerFor(designs = 1)
        viewModel.awaitLoadMore(LoadMoreState.Working(1))

        models.show(smallModel, ModelState.NotInstalled())
        engine.answerFor(designs = 1)
        viewModel.awaitLoadMore(LoadMoreState.Failed(FailureReason.MODEL_MISSING))

        assertFalse(viewModel.state.value.hasModel)
    }

    @Test
    fun `an empty feed makes one page by itself`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(templates = bothTemplates)
        val viewModel = viewModelOf(repository)
        assertTrue(viewModel.state.value.isLoading)

        awaitEndOfMix(viewModel, MixState.ADDED)

        assertEquals(20, repository.addedPages.single().size)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `an empty type makes one page of its own designs`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(listOf(tidalGlass), bothTemplates)
        val viewModel = viewModelOf(repository)
        runCurrent()

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        awaitEndOfMix(viewModel, MixState.ADDED)

        assertEquals(List(20) { buttonTemplate.id }, repository.addedPages.single().map { it.template })
    }

    @Test
    fun `each type without a design in Feed fills itself with 20 of its own`() = runTest {
        useQueuedMain()
        typesInFeed.forEach { type ->
            val otherType = if (type == ComponentType.CARD) lemonPress else tidalGlass
            val repository = FakeDesignRepository(listOf(otherType), bothTemplates)
            val viewModel = viewModelOf(repository, FakeTemplateRepository(bothTemplates, readyMade = sampleReadyMade))
            runCurrent()

            viewModel.onIntent(FeedIntent.SelectType(type))
            awaitEndOfMix(viewModel, MixState.ADDED)

            assertEquals(20, repository.addedPages.single().size)
            assertEquals(List(20) { type }, viewModel.shownCells().map { it.type })
        }
    }

    @Test
    fun `an empty report that comes after the written page starts no second page`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(templates = bothTemplates)
        val answers = HeldAnswers(repository)
        val viewModel = viewModelOf(answers)
        runCurrent()
        val report = answers.held.first()
        report.arrive()
        newestAnswer(answers).arrive()
        awaitEndOfMix(viewModel, MixState.ADDED)

        report.arrive()
        val checkAfterReport = newestAnswer(answers)
        assertTrue(viewModel.state.value.isLoading)
        checkAfterReport.arrive()
        runCurrent()

        assertEquals(MixState.ADDED, viewModel.state.value.mix)
        assertEquals(1, repository.addedPages.size)
    }

    @Test
    fun `a check that began before the page was written starts no second page`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(listOf(tidalGlass), bothTemplates)
        val pageMayBeWritten = CompletableDeferred<Unit>()
        val answers = HeldAnswers(repository, pageMayBeWritten)
        val viewModel = viewModelOf(answers)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        viewModel.onIntent(FeedIntent.QuickMix)
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        val reportOfButtons = newestAnswer(answers)
        pageMayBeWritten.complete(Unit)
        awaitEndOfMix(viewModel, MixState.ADDED)
        val checkAfterMix = newestAnswer(answers)
        reportOfButtons.arrive()
        val checkAfterReport = newestAnswer(answers)
        val emptyAnswers = setOf(reportOfButtons, checkAfterMix, checkAfterReport).filter { it.firstDesign == null }
        assertEquals(3, emptyAnswers.size)

        checkAfterReport.arrive()
        runCurrent()
        awaitEndOfMix(viewModel, MixState.ADDED)
        checkAfterMix.arrive()
        runCurrent()

        assertEquals(MixState.ADDED, viewModel.state.value.mix)
        assertEquals(listOf(musicCard03.id, buttonTemplate.id), repository.templateOfEachPage())
    }

    @Test
    fun `an empty type that is picked while a mix works is filled after it`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(listOf(tidalGlass), bothTemplates)
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        viewModel.onIntent(FeedIntent.QuickMix)

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        viewModel.state.first { it.firstDesign != null && it.mix == MixState.ADDED }
        runCurrent()

        assertEquals(MixState.ADDED, viewModel.state.value.mix)
        assertEquals(listOf(musicCard03.id, buttonTemplate.id), repository.templateOfEachPage())
    }

    @Test
    fun `after a failure nothing is tried again until Retry`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(listOf(lemonPress), bothTemplates)
        val viewModel = viewModelOf(repository)
        runCurrent()
        repository.failsWrites = true
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        awaitEndOfMix(viewModel, MixState.FAILED)
        assertFalse(viewModel.state.value.isLoading)

        repository.failsWrites = false
        repository.setDesigns(listOf(lemonPress, lemonPress.copy(id = DesignId(3))))
        runCurrent()
        assertEquals(MixState.FAILED, viewModel.state.value.mix)

        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.ADDED)
        assertEquals(listOf(musicCard03.id), repository.templateOfEachPage())
    }

    @Test
    fun `a check that began before a mix failed does not try again`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(listOf(lemonPress), bothTemplates)
        val answers = HeldAnswers(repository)
        val viewModel = viewModelOf(answers)
        runCurrent()
        repository.failsWrites = true
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        runCurrent()
        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.FAILED)

        answers.held.forEach { it.arrive() }
        runCurrent()

        assertEquals(MixState.FAILED, viewModel.state.value.mix)
    }

    @Test
    fun `another empty type that is picked after a failure is filled`() = runTest {
        useQueuedMain()
        val repository = FakeDesignRepository(templates = bothTemplates)
        repository.failsWrites = true
        val viewModel = viewModelOf(repository)
        awaitEndOfMix(viewModel, MixState.FAILED)

        repository.failsWrites = false
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        awaitEndOfMix(viewModel, MixState.ADDED)

        assertEquals(listOf(buttonTemplate.id), repository.templateOfEachPage())
    }

    @Test
    fun `a type whose only design has no template any more gets no page`() = runTest {
        useQueuedMain()
        val deletedTemplate = musicCard03.copy(id = "deleted_01")
        val lostDesign = sampleDesign(3, "Lost Design").withTemplate(deletedTemplate.id)
        val repository = FakeDesignRepository(listOf(lostDesign), bothTemplates + deletedTemplate)
        val viewModel = viewModelOf(repository)
        runCurrent()

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.CARD))
        runCurrent()

        assertEquals(lostDesign.id, viewModel.state.value.firstDesign)
        assertTrue(viewModel.state.value.firstHasNoCell)
        assertEquals(MixState.READY, viewModel.state.value.mix)
        assertEquals(emptyList(), viewModel.shownCells())
        assertEquals(emptyList(), repository.addedPages)

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        assertFalse(viewModel.state.value.firstHasNoCell)
        awaitEndOfMix(viewModel, MixState.ADDED)
    }

    @Test
    fun `a first design that can't be read has no cell`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass))
        val repositoryWithDamagedRow = object : DesignRepository by repository {
            override fun observeDesign(id: DesignId): Flow<Design?> = flowOf(null)
        }

        assertTrue(viewModelOf(repositoryWithDamagedRow).state.value.firstHasNoCell)
    }

    @Test
    fun `a tap on a design asks for its detail`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass)))

        viewModel.onIntent(FeedIntent.OpenDesign(tidalGlass.id))

        assertEquals(FeedEffect.ShowDetail(tidalGlass.id), viewModel.effects.first())
    }

    @Test
    fun `the state has the ids of the picked type in the order of Feed`() = runTest {
        val repository = FakeDesignRepository(listOf(tidalGlass, lemonPress), bothTemplates)
        val viewModel = viewModelOf(repository)
        assertEquals(listOf(tidalGlass.id, lemonPress.id), viewModel.state.value.ids)

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))

        assertEquals(listOf(lemonPress.id), viewModel.state.value.ids)
    }

    @Test
    fun `the ids are empty until the ones of the picked type or of the new Feed are read`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()

        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        assertEquals(emptyList(), viewModel.state.value.ids)
        runCurrent()
        assertEquals(listOf(lemonPress.id), viewModel.state.value.ids)

        repository.startNewDay(emptyList())
        runCurrent()
        assertEquals(listOf(tidalGlass.id, lemonPress.id), viewModel.state.value.ids)

        repository.startNewDay(emptyList())
        runCurrent()
        assertEquals(listOf(tidalGlass.id, lemonPress.id), viewModel.state.value.ids)
    }

    @Test
    fun `Add to collection asks for the sheet of that design`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass)))

        viewModel.onIntent(FeedIntent.AddToCollection(tidalGlass.id))

        assertEquals(FeedEffect.Navigate(AddToCollectionNavKey(tidalGlass.id)), viewModel.effects.first())
    }

    @Test
    fun `the settings button asks for Settings`() = runTest {
        val viewModel = viewModelOf(FakeDesignRepository(listOf(tidalGlass)))

        viewModel.onIntent(FeedIntent.OpenSettings)

        assertEquals(FeedEffect.Navigate(SettingsNavKey), viewModel.effects.first())
    }

    @Test
    fun `with a wish the feed starts again once and shows the old designs until then`() = runTest {
        useQueuedMain()
        tasteSettings.setWantsFreshFeed(true)
        val repository = repositoryWithBothTypes()
        repository.writeMillis = 100
        val viewModel = viewModelOf(repository)
        viewModel.onIntent(FeedIntent.Shown)
        runCurrent()
        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        assertEquals(tidalGlass.id, viewModel.state.value.firstDesign)
        viewModel.onIntent(FeedIntent.QuickMix)

        awaitEndOfMix(viewModel, MixState.ADDED)

        val freshTitles = repository.freshPages.single().map { it.title }
        assertEquals(20, freshTitles.size)
        assertEquals(freshTitles, viewModel.shownCells().map { it.title })
        assertEquals(emptyList(), repository.addedPages)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `a wish that comes while the feed waits starts it once with All when it shows again`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        viewModel.onIntent(FeedIntent.Shown)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        runCurrent()

        tasteSettings.setWantsFreshFeed(true)
        repeat(2) { viewModel.onIntent(FeedIntent.Shown) }
        awaitEndOfMix(viewModel, MixState.ADDED)
        viewModel.onIntent(FeedIntent.Shown)
        runCurrent()

        val state = viewModel.state.value
        assertEquals(repository.freshPages.single().map { it.title }, viewModel.shownCells().map { it.title })
        assertNull(state.selectedType)
        assertEquals(repository.observeFirstOfFeed(type = null).first(), state.firstDesign)
        assertEquals(2, state.feedNumber)
        assertEquals(emptyList(), repository.addedPages)
    }

    @Test
    fun `without a wish nothing changes when the feed shows or starts again`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.ADDED)
        val stateBefore = viewModel.state.value

        viewModel.onIntent(FeedIntent.Shown)
        viewModel.onIntent(FeedIntent.StartAgain)
        assertEquals(stateBefore, viewModel.state.value)
        runCurrent()

        assertEquals(stateBefore, viewModel.state.value)
        assertEquals(emptyList(), repository.freshPages)
    }

    @Test
    fun `a fresh start that fails keeps the type and the next show tries again`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        runCurrent()
        tasteSettings.setWantsFreshFeed(true)
        repository.failsWrites = true

        repeat(2) {
            viewModel.onIntent(FeedIntent.Shown)
            assertEquals(FeedEffect.ShowStartAgainFailure, viewModel.effects.first())
            awaitEndOfMix(viewModel, MixState.READY)
            assertEquals(ComponentType.BUTTON, viewModel.state.value.selectedType)
            assertEquals(listOf(lemonPressCell), viewModel.shownCells())
        }
        repository.failsWrites = false
        viewModel.onIntent(FeedIntent.Shown)
        awaitEndOfMix(viewModel, MixState.ADDED)

        assertNull(viewModel.state.value.selectedType)
        assertEquals(2, viewModel.state.value.feedNumber)
        assertEquals(1, repository.freshPages.size)
    }

    @Test
    fun `a fresh start that fails keeps the designs and Retry starts the feed again once`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelAfterFailedStart(repository)
        assertEquals(MixState.READY, viewModel.state.value.mix)
        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.shownCells())

        viewModel.onIntent(FeedIntent.StartAgain)
        awaitEndOfMix(viewModel, MixState.ADDED)

        assertEquals(repository.freshPages.single().map { it.title }, viewModel.shownCells().map { it.title })
        assertEquals(emptyList(), repository.addedPages)
    }

    @Test
    fun `a quick mix after a fresh start that failed adds its page and keeps the old designs`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelAfterFailedStart(repository)

        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.ADDED)

        assertEquals(22, viewModel.shownCells().size)
        assertEquals(emptyList(), repository.freshPages)
        assertTrue(tasteSettings.wantsFreshFeed())
    }

    @Test
    fun `an empty feed with a wish shows the error and Retry starts it again with one page`() = runTest {
        useQueuedMain()
        tasteSettings.setWantsFreshFeed(true)
        val repository = FakeDesignRepository(templates = bothTemplates)
        repository.failsWrites = true
        val viewModel = viewModelOf(repository)
        viewModel.onIntent(FeedIntent.Shown)
        awaitEndOfMix(viewModel, MixState.FAILED)
        assertFalse(viewModel.state.value.isLoading)
        viewModel.onIntent(FeedIntent.OpenSettings)
        assertEquals(FeedEffect.Navigate(SettingsNavKey), viewModel.effects.first())

        repository.failsWrites = false
        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.ADDED)

        assertEquals(1, repository.freshPages.size)
        assertEquals(emptyList(), repository.addedPages)
        assertEquals(20, viewModel.shownCells().size)
    }

    @Test
    fun `a wish that comes while a mix works starts the feed again after it`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        repository.writeMillis = 100
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.QuickMix)
        runCurrent()

        tasteSettings.setWantsFreshFeed(true)
        repeat(3) { viewModel.onIntent(FeedIntent.Shown) }
        runCurrent()
        assertEquals(MixState.WORKING, viewModel.state.value.mix)
        viewModel.state.first { it.feedNumber == 2L }
        awaitEndOfMix(viewModel, MixState.ADDED)

        assertEquals(1, repository.addedPages.size)
        assertEquals(1, repository.freshPages.size)
        assertEquals(20, viewModel.shownCells().size)
    }

    @Test
    fun `a wish that can't be taken away keeps the designs and says so on each show`() = runTest {
        useQueuedMain()
        tasteSettings.setWantsFreshFeed(true)
        tasteSettings.failsWrites = true
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        repeat(3) {
            viewModel.onIntent(FeedIntent.Shown)
            assertEquals(FeedEffect.ShowStartAgainFailure, viewModel.effects.first())
            awaitEndOfMix(viewModel, MixState.READY)
        }

        assertEquals(emptyList(), repository.freshPages)
        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.shownCells())
    }

    @Test
    fun `a new feed number shows All with one read and takes the last results away`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val typesRead = mutableListOf<ComponentType?>()
        val viewModel = viewModelOf(
            object : DesignRepository by repository {
                override fun feed(type: ComponentType?): Flow<PagingData<Design>> {
                    typesRead += type
                    return repository.feed(type)
                }
            },
        )
        assertTrue(viewModel.state.value.isLoading)
        runCurrent()
        assertEquals(1, viewModel.state.value.feedNumber)
        assertFalse(viewModel.state.value.isLoading)
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        viewModel.onIntent(FeedIntent.QuickMix)
        awaitEndOfMix(viewModel, MixState.ADDED)
        assertEquals(listOf(null, ComponentType.BUTTON), typesRead)

        repository.startNewDay(emptyList())
        runCurrent()

        val state = viewModel.state.value
        assertEquals(2, state.feedNumber)
        assertNull(state.selectedType)
        assertEquals(tidalGlass.id, state.firstDesign)
        assertEquals(MixState.READY, state.mix)
        assertEquals(listOf(null, ComponentType.BUTTON, null), typesRead)
    }

    @Test
    fun `a new day without designs of the picked type mixes none for it`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.SelectType(ComponentType.BUTTON))
        runCurrent()
        repository.markSeen(setOf(lemonPress.id))

        repository.startNewDay(emptyList())
        runCurrent()

        assertEquals(listOf(tidalGlassCell), viewModel.shownCells())
        assertEquals(emptyList(), repository.addedPages)
    }

    @Test
    fun `a page that waits goes on after a new day and adds its designs at the end`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.LoadMore)
        engine.answerFor(designs = 1)
        viewModel.awaitLoadMore(LoadMoreState.Working(1))

        repository.startNewDay(emptyList())
        runCurrent()
        assertEquals(LoadMoreState.Working(1), viewModel.state.value.loadMore)
        engine.answerFor(designs = 19)
        viewModel.awaitLoadMore(LoadMoreState.Done(mixedBecause = null))
        runCurrent()

        assertEquals(20, repository.addedPages.size)
        assertEquals(listOf(tidalGlassCell, lemonPressCell), viewModel.shownCells().take(2))
        assertEquals(22, viewModel.shownCells().size)
    }

    @Test
    fun `a page that waits ends as soon as the tastes change`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)
        runCurrent()
        viewModel.onIntent(FeedIntent.LoadMore)
        engine.answerFor(designs = 1)
        viewModel.awaitLoadMore(LoadMoreState.Working(1))

        tasteSettings.setWantsFreshFeed(true)
        runCurrent()
        tasteSettings.setWantsFreshFeed(false)
        engine.answerFor(designs = 19)
        runCurrent()

        assertEquals(LoadMoreState.Ready, viewModel.state.value.loadMore)
        assertEquals(1, repository.addedPages.size)
    }

    @Test
    fun `a running page ends when the ViewModel is cleared`() = runTest {
        useQueuedMain()
        val repository = repositoryWithBothTypes()
        val loadMore = loadMoreOf(repository)
        val viewModel = viewModelOf(repository, loadMore = loadMore)
        val store = ViewModelStore().apply { put("feed", viewModel) }
        runCurrent()
        viewModel.onIntent(FeedIntent.NearEnd(lemonPress.id))
        engine.answerFor(designs = 1)
        viewModel.awaitLoadMore(LoadMoreState.Working(1))
        runCurrent()
        val promptsBefore = engine.promptCount

        store.clear()
        engine.answerFor(designs = 19)
        runCurrent()

        assertEquals(LoadMoreState.Ready, loadMore.state.value)
        assertEquals(promptsBefore, engine.promptCount)
        assertEquals(1, repository.addedPages.size)
    }

    @Test
    fun `designs that were seen are written once and together when the feed is left`() = runTest {
        val repository = repositoryWithBothTypes()
        val viewModel = viewModelOf(repository)

        listOf(tidalGlass, lemonPress, tidalGlass).forEach { viewModel.onIntent(FeedIntent.Seen(it.id)) }
        assertEquals(emptyList(), repository.seenWrites)
        repeat(2) { viewModel.onIntent(FeedIntent.Left) }
        assertEquals(listOf(setOf(tidalGlass.id, lemonPress.id)), repository.seenWrites)

        viewModel.onIntent(FeedIntent.Seen(lemonPress.id))
        viewModel.onIntent(FeedIntent.Left)
        assertEquals(setOf(lemonPress.id), repository.seenWrites.last())
    }

    private suspend fun TestScope.viewModelAfterFailedStart(repository: FakeDesignRepository): FeedViewModel {
        tasteSettings.setWantsFreshFeed(true)
        repository.failsWrites = true
        val viewModel = viewModelOf(repository)
        viewModel.onIntent(FeedIntent.Shown)
        assertEquals(FeedEffect.ShowStartAgainFailure, viewModel.effects.first())
        viewModel.awaitMix(MixState.READY)
        repository.failsWrites = false
        return viewModel
    }

    private fun TestScope.useQueuedMain() = Dispatchers.setMain(StandardTestDispatcher(testScheduler))

    private suspend fun TestScope.awaitEndOfMix(viewModel: FeedViewModel, mix: MixState) {
        viewModel.awaitMix(mix)
        runCurrent()
    }

    private fun TestScope.newestAnswer(answers: HeldAnswers): HeldAnswer {
        runCurrent()
        return answers.held.last()
    }

    private fun FakeDesignRepository.templateOfEachPage(): List<String> =
        addedPages.map { page -> page.map { it.template }.distinct().single() }

    private fun TestScope.viewModelOf(
        repository: DesignRepository,
        templates: FakeTemplateRepository = this@FeedViewModelTest.templates,
        loadMore: LoadMore = loadMoreOf(repository, templates),
    ): FeedViewModel {
        val planFeedPage = PlanFeedPage(repository, templates, readTastes)
        return FeedViewModel(
            repository,
            templates,
            tasteSettings,
            models,
            AddQuickMix(repository, planFeedPage),
            loadMore,
            StartFeedAgain(repository, planFeedPage, tasteSettings, OneTasteChangeAtATime()),
            RateDesign(repository, FakeCollectionRepository(), templates, tasteRepository),
        )
    }

    private fun TestScope.loadMoreOf(
        repository: DesignRepository,
        templates: FakeTemplateRepository = this@FeedViewModelTest.templates,
    ): LoadMore {
        val planFeedPage = PlanFeedPage(repository, templates, readTastes)
        val session = ModelSession(engine, models, backgroundScope)
        val fillFeedPage = FillFeedPage(
            planFeedPage,
            templates,
            repository,
            GenerateRecipe(session),
            phoneCondition,
            models,
            ArrangeDesign(session, templates),
        )
        return LoadMore(fillFeedPage, repository, backgroundScope)
    }

    private suspend fun FeedViewModel.awaitMix(mix: MixState) = state.first { it.mix == mix }

    private suspend fun FeedViewModel.awaitLoadMore(loadMore: LoadMoreState) = state.first { it.loadMore == loadMore }

    private fun FeedViewModel.runningJobs(): Int = viewModelScope.coroutineContext.job.children.count()

    private fun repositoryWithBothTypes() =
        FakeDesignRepository(listOf(tidalGlass, lemonPress), bothTemplates)

    private suspend fun FeedViewModel.savedMarks(): List<Boolean> = shownCells().map { it.isSaved }

    private suspend fun FeedViewModel.shownCells(): List<DesignCell> = state.value.cells.asSnapshot()

    private fun Design.withTemplate(id: String): Design = copy(recipe = recipe.copy(template = id))
}

private const val TRIES_FOR_A_DESIGN = 2

private class EngineOfRefusedReplies(private val engine: FakeModelEngine = FakeModelEngine()) : ModelEngine by engine {
    private val answers = Channel<Unit>(Channel.UNLIMITED)
    var reply: EngineReply = EngineReply.Text("no recipe", stats = null)
    var promptCount = 0
        private set

    override suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String?): EngineReply {
        promptCount++
        answers.receive()
        return reply
    }

    fun answerFor(designs: Int) = repeat(designs * TRIES_FOR_A_DESIGN) { answers.trySend(Unit) }
}

private class HeldWrites(
    private val repository: DesignRepository,
    private val designsAtOnce: Int,
) : DesignRepository by repository {
    val started = CompletableDeferred<Unit>()
    val mayEnd = CompletableDeferred<Unit>()

    override suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult {
        if (recipes.size == designsAtOnce) {
            started.complete(Unit)
            mayEnd.await()
        }
        return repository.addToFeed(recipes, source)
    }
}

private class HeldAnswers(
    private val repository: DesignRepository,
    private val pageMayBeWritten: CompletableDeferred<Unit> = CompletableDeferred(Unit),
) : DesignRepository by repository {
    val held = mutableListOf<HeldAnswer>()

    override suspend fun addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult {
        pageMayBeWritten.await()
        return repository.addToFeed(recipes, source)
    }

    override fun observeFirstOfFeed(type: ComponentType?): Flow<DesignId?> = flow {
        val answer = HeldAnswer(repository.observeFirstOfFeed(type).first())
        held += answer
        for (arrival in answer.arrivals) emit(answer.firstDesign)
    }
}

private class HeldAnswer(val firstDesign: DesignId?) {
    val arrivals = Channel<Unit>(Channel.UNLIMITED)

    fun arrive() {
        arrivals.trySend(Unit)
    }
}

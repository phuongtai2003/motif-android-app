package dev.taiphuong.motif.shared.start

import androidx.lifecycle.viewModelScope
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.core.testing.fake.FakeAppearanceRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignStorage
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fake.FakeTemplateRepository
import dev.taiphuong.motif.core.testing.fake.SilentDesignStorage
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeScreen
import dev.taiphuong.motif.core.testing.fake.widget.FakeHomeWidgetRepository
import dev.taiphuong.motif.core.testing.fake.widget.FakeWeatherService
import dev.taiphuong.motif.core.testing.fake.widget.FakeWidgetPainter
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.repository.DesignRepository
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.DesignStorageState
import dev.taiphuong.motif.domain.generation.engine.EngineSettings
import dev.taiphuong.motif.domain.generation.engine.ModelSession
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import dev.taiphuong.motif.domain.generation.repository.ModelRepository
import dev.taiphuong.motif.domain.generation.usecase.IsModelChoicePending
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.rule.OneTasteChangeAtATime
import dev.taiphuong.motif.domain.taste.usecase.PlanFeedPage
import dev.taiphuong.motif.domain.taste.usecase.ReadTastes
import dev.taiphuong.motif.domain.taste.usecase.StartNewDay
import dev.taiphuong.motif.domain.widget.HomeScreen
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidgetId
import dev.taiphuong.motif.domain.widget.model.PlaceId
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.repository.HomeWidgetRepository
import dev.taiphuong.motif.domain.widget.usecase.FollowSavedDesigns
import dev.taiphuong.motif.domain.widget.usecase.KeepForecastsFresh
import dev.taiphuong.motif.domain.widget.usecase.KeepWidgetsRight
import dev.taiphuong.motif.domain.widget.usecase.ObserveDesignsOfTheDay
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
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
    private val picked = Appearance(
        mode = ThemeMode.LIGHT,
        lightTheme = ColorTheme.TANGERINE,
        darkTheme = ColorTheme.BLUEBERRY,
    )

    private val modelRepository = FakeModelRepository(readyModels = emptyList())

    private val engine = FakeModelEngine()

    private val designs = FakeDesignRepository()

    private var today = LocalDate(2026, 12, 30)

    private val viewModels = mutableListOf<MainViewModel>()

    private fun TestScope.readySession() =
        ModelSession(engine, FakeModelRepository(readyModels = listOf(smallModel)), backgroundScope)

    private suspend fun TestScope.viewModel(
        appearanceRepository: AppearanceRepository = FakeAppearanceRepository(picked),
        designStorage: DesignStorage = FakeDesignStorage(),
        tasteSettings: TasteSettingsRepository = FakeTasteSettingsRepository(OnboardingStep.DONE),
        modelRepository: ModelRepository = this@MainViewModelTest.modelRepository,
        modelSession: Lazy<ModelSession> = lazy { readySession() },
        designRepository: Lazy<FakeDesignRepository> = lazy { designs },
        keepWidgetsRight: Lazy<KeepWidgetsRight> = lazy {
            keepWidgetsRight()
        },
        followSavedDesigns: Lazy<FollowSavedDesigns> = lazy { followSavedDesigns(designs) },
        waitsForStart: Boolean = true,
    ) = MainViewModel(
        appearanceRepository,
        designStorage,
        tasteSettings,
        IsModelChoicePending(modelRepository),
        modelRepository,
        modelSession,
        designRepository,
        lazy { startNewDay(tasteSettings) },
        keepWidgetsRight,
        followSavedDesigns,
    ).also { viewModel ->
        viewModels += viewModel
        if (waitsForStart) viewModel.state.first { it.startScreen != null }
    }

    private fun followSavedDesigns(
        designs: DesignRepository,
        widgets: HomeWidgetRepository = FakeHomeWidgetRepository(),
    ) = FollowSavedDesigns(
        ObserveDesignsOfTheDay(designs, FakeTemplateRepository(listOf(musicCard03))),
        widgets,
        keepWidgetsRight(widgets = widgets),
    ) { today }

    private fun keepWidgetsRight(
        homeScreen: HomeScreen = FakeHomeScreen(),
        widgets: HomeWidgetRepository = FakeHomeWidgetRepository(),
    ): KeepWidgetsRight {
        val keepForecastsFresh = KeepForecastsFresh(homeScreen, widgets, FakeWeatherService())
        return KeepWidgetsRight(homeScreen, widgets, FakeWidgetPainter(), keepForecastsFresh) { today }
    }

    private fun startNewDay(tasteSettings: TasteSettingsRepository): StartNewDay {
        val planFeedPage = PlanFeedPage(
            designs,
            FakeTemplateRepository(listOf(musicCard03)),
            ReadTastes(FakeTasteRepository(), tasteSettings),
        )
        return StartNewDay(
            designs,
            planFeedPage,
            tasteSettings,
            OneTasteChangeAtATime(),
            today = { today },
        )
    }

    @BeforeTest
    fun replaceMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun endViewModelsAndResetMainDispatcher() = runTest {
        viewModels.forEach { it.viewModelScope.coroutineContext.job.cancelAndJoin() }
        Dispatchers.resetMain()
    }

    @Test
    fun `a new mode keeps the theme of each mode`() = runTest {
        val repository = FakeAppearanceRepository(picked)
        val viewModel = viewModel(repository)

        repository.setMode(ThemeMode.DARK)

        assertEquals(picked.copy(mode = ThemeMode.DARK), viewModel.state.value.appearance)
    }

    @Test
    fun `there is no appearance until the repository answers`() = runTest {
        val viewModel = viewModel(SilentAppearanceRepository())

        assertNull(viewModel.state.value.appearance)
    }

    @Test
    fun `there is no start screen until the model repository answers`() = runTest {
        val viewModel = viewModel(modelRepository = SilentModelRepository(), waitsForStart = false)

        assertNull(viewModel.state.value.startScreen)
    }

    @Test
    fun `without an answer and a ready model the app starts on Choose a model`() = runTest {
        assertEquals(StartScreen.CHOOSE_MODEL, viewModel().state.value.startScreen)
    }

    @Test
    fun `with a ready model the app starts on Feed`() = runTest {
        val viewModel = viewModel(modelRepository = FakeModelRepository(readyModels = listOf(smallModel)))

        assertEquals(StartScreen.FEED, viewModel.state.value.startScreen)
    }

    @Test
    fun `with an answer the app starts on Feed without a ready model`() = runTest {
        modelRepository.answerModelChoice()

        assertEquals(StartScreen.FEED, viewModel().state.value.startScreen)
    }

    @Test
    fun `an unfinished onboarding comes before the question for a model`() = runTest {
        val viewModel = viewModel(
            tasteSettings = FakeTasteSettingsRepository(OnboardingStep.WELCOME),
            modelRepository = SilentModelRepository(),
        )

        assertEquals(StartScreen.ONBOARDING, viewModel.state.value.startScreen)
    }

    @Test
    fun `the database error comes before onboarding`() = runTest {
        val storage = unreadableStorage()
        val viewModel =
            viewModel(designStorage = storage, tasteSettings = FakeTasteSettingsRepository(OnboardingStep.WELCOME))
        assertEquals(StartScreen.DATABASE_ERROR, viewModel.state.value.startScreen)

        storage.state = DesignStorageState.Ready
        viewModel.onIntent(MainIntent.TryAgain)

        assertEquals(StartScreen.ONBOARDING, viewModel.state.value.startScreen)
    }

    @Test
    fun `after onboarding the start moves on to Choose a model`() = runTest {
        val tasteSettings = FakeTasteSettingsRepository(OnboardingStep.WELCOME)
        val viewModel = viewModel(tasteSettings = tasteSettings)
        tasteSettings.setStep(OnboardingStep.YOUR_TASTE)
        assertEquals(StartScreen.ONBOARDING, viewModel.state.value.startScreen)

        tasteSettings.setStep(OnboardingStep.DONE)

        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)
    }

    @Test
    fun `after onboarding with a ready model the start moves on to Feed`() = runTest {
        val tasteSettings = FakeTasteSettingsRepository(OnboardingStep.WELCOME)
        val viewModel = viewModel(
            tasteSettings = tasteSettings,
            modelRepository = FakeModelRepository(readyModels = listOf(smallModel)),
        )

        tasteSettings.setStep(OnboardingStep.DONE)

        viewModel.awaitStartScreen(StartScreen.FEED)
    }

    @Test
    fun `the first frame of onboarding deletes the old designs`() = runTest {
        val viewModel = viewModel(tasteSettings = FakeTasteSettingsRepository(OnboardingStep.WELCOME))

        viewModel.onIntent(MainIntent.FirstFrameShown)

        assertEquals(1, designs.deleteOldCount)
    }

    @Test
    fun `there is no start screen until the storage answers`() = runTest {
        val viewModel = viewModel(designStorage = SilentDesignStorage(), waitsForStart = false)

        assertNull(viewModel.state.value.startScreen)
    }

    @Test
    fun `an unreadable storage shows the database error without asking for a model`() = runTest {
        val viewModel = viewModel(designStorage = unreadableStorage(), modelRepository = SilentModelRepository())

        assertEquals(StartScreen.DATABASE_ERROR, viewModel.state.value.startScreen)
    }

    @Test
    fun `the first open that fails is not a failed try`() = runTest {
        val viewModel = viewModel(designStorage = unreadableStorage())

        assertFalse(viewModel.state.value.hasTryAgainFailed)
    }

    @Test
    fun `Try again opens the storage once more`() = runTest {
        val storage = unreadableStorage()
        val viewModel = viewModel(designStorage = storage)

        viewModel.onIntent(MainIntent.TryAgain)

        assertEquals(2, storage.openCount)
        assertEquals(0, storage.startFreshCount)
    }

    @Test
    fun `after a try that works the app goes on to Choose a model`() = runTest {
        val storage = unreadableStorage()
        val viewModel = viewModel(designStorage = storage)
        storage.state = DesignStorageState.Ready

        viewModel.onIntent(MainIntent.TryAgain)

        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)
    }

    @Test
    fun `after a try that works with a ready model the app goes on to Feed`() = runTest {
        val storage = unreadableStorage()
        val viewModel = viewModel(
            designStorage = storage,
            modelRepository = FakeModelRepository(readyModels = listOf(smallModel)),
        )
        storage.state = DesignStorageState.Ready

        viewModel.onIntent(MainIntent.TryAgain)

        viewModel.awaitStartScreen(StartScreen.FEED)
    }

    @Test
    fun `after a try that fails the database error stays and says so`() = runTest {
        val viewModel = viewModel(designStorage = unreadableStorage())

        viewModel.onIntent(MainIntent.TryAgain)

        assertEquals(StartScreen.DATABASE_ERROR, viewModel.state.value.startScreen)
        assertTrue(viewModel.state.value.hasTryAgainFailed)
    }

    @Test
    fun `while a try runs a second try and a fresh start do nothing`() = runTest {
        val storage = unreadableStorage()
        val viewModel = viewModel(designStorage = storage)
        storage.openMillis = 1_000

        viewModel.onIntent(MainIntent.TryAgain)
        viewModel.onIntent(MainIntent.TryAgain)
        viewModel.onIntent(MainIntent.StartFresh)
        advanceUntilIdle()

        assertEquals(2, storage.openCount)
        assertEquals(0, storage.startFreshCount)
    }

    @Test
    fun `while a fresh start runs a try does nothing`() = runTest {
        val storage = unreadableStorage().apply { startFreshMillis = 1_000 }
        val viewModel = viewModel(designStorage = storage)

        viewModel.onIntent(MainIntent.StartFresh)
        viewModel.onIntent(MainIntent.TryAgain)
        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)

        assertEquals(1, storage.openCount)
    }

    @Test
    fun `a readable storage is not opened again`() = runTest {
        val storage = FakeDesignStorage()

        viewModel(designStorage = storage).onIntent(MainIntent.TryAgain)

        assertEquals(1, storage.openCount)
    }

    @Test
    fun `after a fresh start the app goes on to Choose a model`() = runTest {
        val viewModel = viewModel(designStorage = unreadableStorage())

        viewModel.onIntent(MainIntent.StartFresh)

        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)
    }

    @Test
    fun `after a fresh start with a ready model the app goes on to Feed`() = runTest {
        val viewModel = viewModel(
            designStorage = unreadableStorage(),
            modelRepository = FakeModelRepository(readyModels = listOf(smallModel)),
        )

        viewModel.onIntent(MainIntent.StartFresh)

        viewModel.awaitStartScreen(StartScreen.FEED)
    }

    @Test
    fun `a second tap while a fresh start runs does nothing`() = runTest {
        val storage = unreadableStorage().apply { startFreshMillis = 1_000 }
        val viewModel = viewModel(designStorage = storage)

        viewModel.onIntent(MainIntent.StartFresh)
        viewModel.onIntent(MainIntent.StartFresh)
        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)

        assertEquals(1, storage.startFreshCount)
    }

    @Test
    fun `a readable storage is never started fresh`() = runTest {
        val storage = FakeDesignStorage()

        viewModel(designStorage = storage).onIntent(MainIntent.StartFresh)

        assertEquals(0, storage.startFreshCount)
    }

    @Test
    fun `the downloads wait until the first screen is known`() = runTest {
        viewModel(modelRepository = SilentModelRepository(modelRepository), waitsForStart = false)

        assertEquals(0, modelRepository.resumeDownloadsCount)
    }

    @Test
    fun `the downloads resume once when the first screen is known`() = runTest {
        viewModel(tasteSettings = FakeTasteSettingsRepository(OnboardingStep.WELCOME))

        assertEquals(1, modelRepository.resumeDownloadsCount)
    }

    @Test
    fun `the downloads resume when the first screen is the database error`() = runTest {
        viewModel(designStorage = unreadableStorage())

        assertEquals(1, modelRepository.resumeDownloadsCount)
    }

    @Test
    fun `Try again and a fresh start do not resume the downloads again`() = runTest {
        val viewModel = viewModel(designStorage = unreadableStorage())

        viewModel.onIntent(MainIntent.TryAgain)
        viewModel.onIntent(MainIntent.StartFresh)
        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)

        assertEquals(1, modelRepository.resumeDownloadsCount)
    }

    @Test
    fun `the opening does not build the model session`() = runTest {
        val session = lazy { readySession() }

        viewModel(modelSession = session)

        assertFalse(session.isInitialized())
    }

    @Test
    fun `entering and leaving before the first screen is known do not build the model session`() = runTest {
        val session = lazy { readySession() }
        val viewModel = viewModel(designStorage = SilentDesignStorage(), modelSession = session, waitsForStart = false)

        viewModel.onIntent(MainIntent.EnterApp)
        viewModel.onIntent(MainIntent.LeaveApp)

        assertFalse(session.isInitialized())
    }

    @Test
    fun `a page goes on when the activity was made anew after leaving`() = runTest {
        val session = readySession()
        viewModel(modelSession = lazy { session }).onIntent(MainIntent.LeaveApp)
        val reply = async { session.replyToFeed() }
        runCurrent()
        val eventsWhileAway = engine.events.toList()

        viewModel(modelSession = lazy { session }).onIntent(MainIntent.EnterApp)

        assertEquals(engine.defaultReply, reply.await())
        assertEquals(emptyList(), eventsWhileAway)
    }

    @Test
    fun `a page goes on only when the first screen is known`() = runTest {
        val session = readySession()
        session.leaveApp()
        val storage = FakeDesignStorage().apply { openMillis = 1_000 }
        val viewModel = viewModel(designStorage = storage, modelSession = lazy { session }, waitsForStart = false)
        viewModel.onIntent(MainIntent.EnterApp)
        val reply = async { session.replyToFeed() }
        runCurrent()
        val eventsBefore = engine.events.toList()

        assertEquals(engine.defaultReply, reply.await())
        assertEquals(emptyList(), eventsBefore)
    }

    @Test
    fun `a page stays paused when the app is left before the first screen is known`() = runTest {
        val session = readySession()
        session.leaveApp()
        val storage = FakeDesignStorage().apply { openMillis = 1_000 }
        val viewModel = viewModel(designStorage = storage, modelSession = lazy { session }, waitsForStart = false)
        viewModel.onIntent(MainIntent.EnterApp)
        viewModel.onIntent(MainIntent.LeaveApp)
        val page = launch { session.replyToFeed() }

        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)
        assertEquals(emptyList(), engine.events)
        page.cancel()
    }

    @Test
    fun `the engine closes when the app goes to the background`() = runTest {
        val session = readySession()
        val viewModel = viewModel(modelSession = lazy { session })
        session.load(EngineSettings())

        viewModel.onIntent(MainIntent.LeaveApp)
        runCurrent()

        assertEquals(listOf("load", "close"), engine.events)
    }

    @Test
    fun `the engine closes after the reply in progress when the app goes to the background`() = runTest {
        val session = readySession()
        val viewModel = viewModel(modelSession = lazy { session })
        engine.replyMillis = 1_000
        val request = launch { session.reply(EngineSettings(), "a prompt", seed = 1) }
        runCurrent()

        viewModel.onIntent(MainIntent.LeaveApp)
        request.join()
        runCurrent()

        assertEquals(listOf("load", "reply", "close"), engine.events)
        assertEquals(0, engine.closesDuringReply)
    }

    @Test
    fun `before the first frame no old design is deleted and the design repository is not built`() = runTest {
        val repository = lazy { designs }

        viewModel(designRepository = repository)

        assertFalse(repository.isInitialized())
    }

    @Test
    fun `the first frame deletes the old designs once and a turn does not delete again`() = runTest {
        val viewModel = viewModel()

        viewModel.onIntent(MainIntent.FirstFrameShown)
        assertEquals(1, designs.deleteOldCount)
        viewModel.onIntent(MainIntent.FirstFrameShown)

        assertEquals(1, designs.deleteOldCount)
    }

    @Test
    fun `nothing is deleted while the storage is not open`() = runTest {
        viewModel(designStorage = SilentDesignStorage(), waitsForStart = false).onIntent(MainIntent.FirstFrameShown)
        viewModel(designStorage = unreadableStorage()).onIntent(MainIntent.FirstFrameShown)

        assertEquals(0, designs.deleteOldCount)
    }

    @Test
    fun `the first frame after a fresh start deletes the old designs`() = runTest {
        val viewModel = viewModel(designStorage = unreadableStorage())
        viewModel.onIntent(MainIntent.FirstFrameShown)

        viewModel.onIntent(MainIntent.StartFresh)
        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)
        viewModel.onIntent(MainIntent.FirstFrameShown)

        assertEquals(1, designs.deleteOldCount)
    }

    @Test
    fun `a cold start on a new day starts the day before the first screen is known`() = runTest {
        designs.writeMillis = 1_000
        val viewModel = viewModel(waitsForStart = false)
        val pagesAtFirstScreen = async {
            viewModel.state.first { it.startScreen != null }
            designs.newDayPages.size
        }

        assertEquals(1, pagesAtFirstScreen.await())
        assertEquals(StartScreen.CHOOSE_MODEL, viewModel.state.value.startScreen)
    }

    @Test
    fun `a day that can't be started opens the app as before and the next opening tries again`() = runTest {
        designs.failsWrites = true
        val session = readySession()
        val viewModel = viewModel(modelSession = lazy { session })
        assertEquals(StartScreen.CHOOSE_MODEL, viewModel.state.value.startScreen)
        assertEquals(emptyList(), designs.newDayPages)

        designs.failsWrites = false
        viewModel.onIntent(MainIntent.LeaveApp)
        viewModel.onIntent(MainIntent.EnterApp)
        session.replyToFeed()

        assertEquals(1, designs.newDayPages.size)
    }

    @Test
    fun `coming back on the next day starts the day before a page goes on`() = runTest {
        val session = readySession()
        val viewModel = viewModel(modelSession = lazy { session })
        viewModel.onIntent(MainIntent.EnterApp)
        viewModel.onIntent(MainIntent.LeaveApp)
        val daysAtReply = async {
            session.replyToFeed()
            designs.newDayPages.size
        }
        runCurrent()
        assertEquals(1, designs.newDayPages.size)

        today = LocalDate(2026, 12, 31)
        designs.writeMillis = 1_000
        viewModel.onIntent(MainIntent.EnterApp)

        assertEquals(2, daysAtReply.await())
    }

    @Test
    fun `leaving again while the day starts keeps a page paused`() = runTest {
        val session = readySession()
        val viewModel = viewModel(modelSession = lazy { session })
        viewModel.onIntent(MainIntent.LeaveApp)
        today = LocalDate(2026, 12, 31)
        designs.writeMillis = 100
        viewModel.onIntent(MainIntent.EnterApp)
        viewModel.onIntent(MainIntent.LeaveApp)
        val page = launch { session.replyToFeed() }

        viewModel.viewModelScope.coroutineContext.job.children.first { it.isCancelled }.join()
        runCurrent()

        assertEquals(2, designs.newDayPages.size)
        assertEquals(emptyList(), engine.events)
        page.cancel()
    }

    @Test
    fun `a turn after midnight starts no day`() = runTest {
        val session = readySession()
        val viewModel = viewModel(modelSession = lazy { session })
        viewModel.onIntent(MainIntent.EnterApp)

        today = LocalDate(2026, 12, 31)
        viewModel.onIntent(MainIntent.EnterApp)
        session.replyToFeed()

        assertEquals(1, designs.newDayPages.size)
    }

    @Test
    fun `during onboarding and with an unreadable database no day starts`() = runTest {
        val session = readySession()
        val welcome = FakeTasteSettingsRepository(OnboardingStep.WELCOME)
        val onboarding = viewModel(tasteSettings = welcome, modelSession = lazy { session })
        val unreadable = viewModel(designStorage = unreadableStorage(), modelSession = lazy { session })

        listOf(onboarding, unreadable).forEach { viewModel ->
            viewModel.onIntent(MainIntent.LeaveApp)
            viewModel.onIntent(MainIntent.EnterApp)
            session.replyToFeed()
        }

        assertEquals(emptyList(), designs.newDayPages)
    }

    @Test
    fun `entering the app refreshes home screen widgets after the first screen is known`() = runTest {
        val place = PlaceId(1)
        val updated = CompletableDeferred<PlaceId>()
        val homeScreen = object : HomeScreen by FakeHomeScreen(currentPlaces = mapOf(place to emptySet())) {
            override suspend fun update(place: PlaceId) {
                updated.complete(place)
            }
        }
        val keepRight = lazy { keepWidgetsRight(homeScreen) }
        val storage = FakeDesignStorage().apply { openMillis = 1_000 }
        val viewModel = viewModel(designStorage = storage, keepWidgetsRight = keepRight, waitsForStart = false)

        viewModel.onIntent(MainIntent.EnterApp)
        assertFalse(keepRight.isInitialized())

        viewModel.awaitStartScreen(StartScreen.CHOOSE_MODEL)
        assertEquals(place, updated.await())
    }

    @Test
    fun `saved designs are followed once after Try again opens the database`() = runTest {
        val watched = WatchedDesigns(designs)
        val storage = unreadableStorage()
        val viewModel = viewModel(designStorage = storage, followSavedDesigns = lazy { followSavedDesigns(watched) })
        assertEquals(0, watched.timesObserved.value)

        storage.state = DesignStorageState.Ready
        viewModel.onIntent(MainIntent.TryAgain)

        viewModel.assertFollowsOnce(watched)
    }

    @Test
    fun `saved designs are followed once after a fresh start`() = runTest {
        val watched = WatchedDesigns(designs)
        val viewModel = viewModel(
            designStorage = unreadableStorage(),
            followSavedDesigns = lazy { followSavedDesigns(watched) },
        )

        viewModel.onIntent(MainIntent.StartFresh)

        viewModel.assertFollowsOnce(watched)
    }

    @Test
    fun `saved designs are followed once from onboarding on`() = runTest {
        val watched = WatchedDesigns(designs)
        val tasteSettings = FakeTasteSettingsRepository(OnboardingStep.WELCOME)
        val viewModel = viewModel(
            tasteSettings = tasteSettings,
            followSavedDesigns = lazy { followSavedDesigns(watched) },
        )

        tasteSettings.setStep(OnboardingStep.DONE)

        viewModel.assertFollowsOnce(watched)
    }

    @Test
    fun `a design that is saved after the app was left still reaches the design of the day`() = runTest {
        val changed = CompletableDeferred<DesignOfTheDay>()
        val storedWidgets = FakeHomeWidgetRepository()
        val widgets = object : HomeWidgetRepository by storedWidgets {
            override suspend fun changeDesigns(widget: DesignOfTheDay) =
                storedWidgets.changeDesigns(widget).also { changed.complete(widget) }
        }
        widgets.makeDesignOfTheDayReady(emptyList(), today)
        designs.setDesigns(listOf(sampleDesign(1, "Tidal Glass")))
        val viewModel = viewModel(followSavedDesigns = lazy { followSavedDesigns(designs, widgets) })
        viewModel.onIntent(MainIntent.EnterApp)

        viewModel.onIntent(MainIntent.LeaveApp)
        designs.save(DesignId(1))

        assertEquals(listOf(DesignId(1)), changed.await().designs.map { it.id })
    }

    @Test
    fun `a removal that could not be written is made before the widgets are drawn when Motif is opened`() = runTest {
        val failed = CompletableDeferred<Unit>()
        val changed = CompletableDeferred<DesignOfTheDay>()
        val storedWidgets = FakeHomeWidgetRepository()
        storedWidgets.makeDesignOfTheDayReady(dayDesigns(1), today)
        val keepRight = lazy { keepWidgetsRight(widgets = storedWidgets) }
        val widgets = object : HomeWidgetRepository by storedWidgets {
            override suspend fun changeDesigns(widget: DesignOfTheDay): Boolean {
                if (failed.complete(Unit)) return false
                assertFalse(keepRight.isInitialized())
                return storedWidgets.changeDesigns(widget).also { changed.complete(widget) }
            }
        }
        val follow = lazy { followSavedDesigns(designs, widgets) }
        val viewModel = viewModel(keepWidgetsRight = keepRight, followSavedDesigns = follow)
        failed.await()

        viewModel.onIntent(MainIntent.EnterApp)

        assertEquals(emptyList(), changed.await().designs)
    }

    @Test
    fun `saved designs are not read when Motif is opened with an unreadable database`() = runTest {
        val watched = WatchedDesigns(designs)
        val widgets = FakeHomeWidgetRepository()
        widgets.makeDesignOfTheDayReady(dayDesigns(1), today)
        val keepRight = lazy { keepWidgetsRight(widgets = widgets) }
        val viewModel = viewModel(
            designStorage = unreadableStorage(),
            keepWidgetsRight = keepRight,
            followSavedDesigns = lazy { followSavedDesigns(watched, widgets) },
        )

        viewModel.onIntent(MainIntent.EnterApp)

        assertTrue(keepRight.isInitialized())
        assertEquals(0, watched.timesObserved.value)
    }

    @Test
    fun `Start fresh empties the design of the day before the database is deleted`() = runTest {
        val widgets = FakeHomeWidgetRepository()
        widgets.makeDesignOfTheDayReady(dayDesigns(1), today)
        val copiesAtDeletion = CompletableDeferred<List<WidgetCopy>>()
        val storage = object : DesignStorage by unreadableStorage() {
            override suspend fun startFresh(): DesignStorageState {
                copiesAtDeletion.complete(widgets.widgets())
                return DesignStorageState.Ready
            }
        }
        val viewModel =
            viewModel(designStorage = storage, followSavedDesigns = lazy { followSavedDesigns(designs, widgets) })

        viewModel.onIntent(MainIntent.StartFresh)

        assertEquals(DesignOfTheDay(HomeWidgetId(1), emptyList(), today), copiesAtDeletion.await().single())
    }

    @Test
    fun `Start fresh updates the home screen also when the database stays unreadable`() = runTest {
        val place = PlaceId(1)
        val updated = CompletableDeferred<PlaceId>()
        val homeScreen = object : HomeScreen by FakeHomeScreen(currentPlaces = mapOf(place to emptySet())) {
            override suspend fun update(place: PlaceId) {
                updated.complete(place)
            }
        }
        val storage = object : DesignStorage by unreadableStorage() {
            override suspend fun startFresh() = DesignStorageState.Unreadable
        }
        val viewModel = viewModel(
            designStorage = storage,
            keepWidgetsRight = lazy {
                keepWidgetsRight(homeScreen)
            },
        )

        viewModel.onIntent(MainIntent.StartFresh)

        assertEquals(place, updated.await())
    }

    private fun dayDesigns(vararg numbers: Long): List<DayDesign> =
        numbers.map { DayDesign(DesignId(it), sampleDesign(it, "Design $it").recipe) }

    private suspend fun MainViewModel.awaitStartScreen(startScreen: StartScreen) =
        state.first { it.startScreen == startScreen }

    private suspend fun MainViewModel.assertFollowsOnce(watched: WatchedDesigns) {
        watched.timesObserved.first { it > 0 }
        listOf(MainIntent.EnterApp, MainIntent.LeaveApp, MainIntent.EnterApp).forEach(::onIntent)
        assertEquals(1, watched.timesObserved.value)
    }

    private suspend fun ModelSession.replyToFeed() =
        reply(EngineSettings(), "a page", seed = 1, requestedBy = RequestedBy.FEED)

    private fun unreadableStorage() = FakeDesignStorage(DesignStorageState.Unreadable)

    private class WatchedDesigns(private val designs: DesignRepository) : DesignRepository by designs {
        val timesObserved = MutableStateFlow(0)

        override fun observeSavedDesigns(): Flow<List<Design>> =
            designs.observeSavedDesigns().onStart { timesObserved.update { it + 1 } }
    }

    private class SilentModelRepository(repository: ModelRepository = FakeModelRepository()) :
        ModelRepository by repository {
        override val isModelChoiceAnswered: Flow<Boolean> = MutableSharedFlow()
    }

    private class SilentAppearanceRepository : AppearanceRepository by FakeAppearanceRepository() {
        override fun observeAppearance(): Flow<Appearance> = MutableSharedFlow()
    }
}

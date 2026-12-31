package dev.taiphuong.motif.shared

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.testing.fake.FakeAppearanceRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeDesignStorage
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fake.FakeTasteSettingsRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.data.design.di.designDataModule
import dev.taiphuong.motif.domain.design.repository.DesignStorage
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.settings.AppearanceRepository
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.repository.TasteSettingsRepository
import dev.taiphuong.motif.domain.taste.usecase.StartNewDay
import dev.taiphuong.motif.shared.start.MainIntent
import dev.taiphuong.motif.shared.start.MainViewModel
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val WAIT_MILLIS = 10_000L
private const val MILLIS_UNTIL_SEEN = 1_500L

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-mdpi")
class NewDayTest {
    private var today = LocalDate(2026, 12, 30)
    private val realTemplates = koinApplication { modules(designDataModule) }.koin.get<TemplateRepository>()
    private val designs = FakeDesignRepository(
        designs = List(12) { sampleDesign(it + 1L, "Harbor ${it + 1}") },
        templates = runBlocking { realTemplates.templates() },
    )
    private val fakesOfTheStart = module {
        single<DesignStorage> { FakeDesignStorage() }
        single<AppearanceRepository> { FakeAppearanceRepository() }
        single<TasteSettingsRepository> { FakeTasteSettingsRepository(OnboardingStep.DONE) }
        factory { StartNewDay(get(), get(), get(), get(), today = { today }) }
    }

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs, realTemplates, FakeModelRepository(), moreFakes = fakesOfTheStart)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `designs that were seen are in History on the next day, and Feed starts with the others`() {
        showApp()
        waitFor(card(1))
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_SEEN)
        leaveApp()
        waitUntil { designs.seenWrites.isNotEmpty() }
        val seen = designs.seenWrites.single().map { it.value.toInt() }
        assertTrue(seen.containsAll(listOf(1, 2, 3, 4)) && 12 !in seen, "$seen")
        val firstUnseen = seen.max() + 1

        today = LocalDate(2026, 12, 31)
        comeBack()
        waitUntil { designs.newDayPages.size == 2 }

        waitFor(card(firstUnseen))
        seen.forEach { assertNotShown(card(it)) }
        tap(hasText("Library") and isSelectable())
        tap(hasText("History"))
        waitFor(card(1))
        assertNotShown(card(firstUnseen))
    }

    @Test
    fun `back from the reel after midnight changes nothing`() {
        showApp()
        waitFor(card(1))
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_SEEN)
        tap(card(1))
        waitFor(hasContentDescription("Customize"))

        today = LocalDate(2026, 12, 31)
        composeRule.runOnIdle { composeRule.activity.onBackPressedDispatcher.onBackPressed() }

        waitFor(card(1))
        assertEquals(1, designs.newDayPages.size)
        assertEquals(2, designs.seenWrites.size)
        assertEquals(setOf(DesignId(1)), designs.seenWrites.last())
    }

    private fun card(number: Int) = hasContentDescription("Harbor $number, card")

    private fun leaveApp() = moveTo(Lifecycle.State.CREATED)

    private fun comeBack() = moveTo(Lifecycle.State.RESUMED)

    private fun moveTo(state: Lifecycle.State) {
        composeRule.activityRule.scenario.moveToState(state)
    }

    private fun waitUntil(condition: () -> Boolean) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.waitForIdle()
        condition()
    }

    private fun waitFor(matcher: SemanticsMatcher) = waitUntil { isShown(matcher) }

    private fun assertNotShown(matcher: SemanticsMatcher) = assertTrue(!isShown(matcher))

    private fun isShown(matcher: SemanticsMatcher) =
        composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        composeRule.onNode(matcher).performClick()
    }

    private fun showApp() = composeRule.runOnUiThread {
        composeRule.activity.setContent { StartedApp() }
    }

    @Composable
    private fun StartedApp() {
        val viewModel = koinViewModel<MainViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onIntent(MainIntent.EnterApp) }
        LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onIntent(MainIntent.LeaveApp) }
        MotifApp(
            appearance = state.appearance ?: return,
            startScreen = state.startScreen ?: return,
            hasTryAgainFailed = false,
            showDeveloperTools = false,
            onIntent = viewModel::onIntent,
        )
    }
}

package dev.taiphuong.motif.shared.start

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.data.design.di.designDataModule
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.domain.taste.usecase.AddQuickMix
import dev.taiphuong.motif.shared.KoinWithFakes
import dev.taiphuong.motif.shared.MotifApp
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.dsl.koinApplication
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val WAIT_MILLIS = 10_000L

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class StartAgainTest {
    private val realTemplates = koinApplication { modules(designDataModule) }.koin.get<TemplateRepository>()
    private val designs = FakeDesignRepository(
        designs = listOf(sampleDesign(1, "Tidal Glass")),
        templates = runBlocking { realTemplates.templates() },
    )

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs, realTemplates)

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private val restoration = StateRestorationTester(composeRule)
    private var startScreen by mutableStateOf(StartScreen.FEED)

    @Test
    fun `a saved Detail gives way to Welcome when onboarding is not done`() {
        show(StartScreen.FEED)
        tap(hasContentDescription("Tidal Glass, card"))
        waitFor(hasContentDescription("Expand"))

        startAgain(StartScreen.ONBOARDING)

        assertWelcomeShows()
    }

    @Test
    fun `a saved Library gives way to Welcome when onboarding is not done`() {
        show(StartScreen.FEED)
        tap(hasText("Library"))

        startAgain(StartScreen.ONBOARDING)

        assertWelcomeShows()
    }

    @Test
    fun `a saved onboarding gives way to Feed when it is done`() {
        show(StartScreen.ONBOARDING)
        tap(hasText("Start"))

        startAgain(StartScreen.FEED)

        waitFor(hasContentDescription("Tidal Glass, card"))
    }

    @Test
    fun `a saved Detail stays when the start fits`() {
        show(StartScreen.FEED)
        tap(hasContentDescription("Tidal Glass, card"))

        startAgain(StartScreen.FEED)

        waitFor(hasContentDescription("Expand"))
    }

    @Test
    fun `a turn in the middle of onboarding keeps the step`() {
        show(StartScreen.ONBOARDING)
        tap(hasText("Start"))
        tap(hasText("Music"))

        startAgain(StartScreen.ONBOARDING)

        waitFor(hasText("What are you into?"))
        waitFor(hasText("1 of 5 picked"))
    }

    @Test
    fun `ten taps lead from Welcome to twenty designs that start with the picked style and tone`() {
        show(StartScreen.ONBOARDING)
        val taps =
            listOf("Start", "Music", "Continue", "Minimal", "Continue", "Warm", "Continue", "Continue", "Skip")

        taps.forEach { tap(hasText(it) and isEnabled()) }
        tap(hasText("Looks good") and isEnabled())
        composeRule.waitUntil(WAIT_MILLIS) { designs.freshPages.isNotEmpty() }
        startScreen = StartScreen.CHOOSE_MODEL
        tap(hasText("Not now"))

        val page = designs.freshPages.single()
        assertEquals(20, page.size)
        assertEquals(List(5) { listOf("minimal", "warm") }, page.take(5).map { it.tags.drop(1) })
        waitFor(hasText("Feed"))

        runBlocking { GlobalContext.get().get<AddQuickMix>()(type = null) }
        assertEquals(20, designs.addedPages.single().size)
    }

    private fun waitFor(matcher: SemanticsMatcher) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    }

    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        composeRule.onNode(matcher).performClick()
    }

    private fun assertWelcomeShows() {
        waitFor(hasText("Designs that match your taste"))
        composeRule.onAllNodes(isSelectable()).assertCountEquals(0)
    }

    private fun startAgain(nextStart: StartScreen) {
        startScreen = nextStart
        restoration.emulateSavedInstanceStateRestore()
    }

    private fun show(firstStart: StartScreen) {
        startScreen = firstStart
        restoration.setContent {
            MotifApp(
                appearance = Appearance(),
                startScreen = startScreen,
                hasTryAgainFailed = false,
                showDeveloperTools = false,
                onIntent = {},
            )
        }
    }
}

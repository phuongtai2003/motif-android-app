package dev.taiphuong.motif.shared

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.smallModel
import dev.taiphuong.motif.data.design.di.designDataModule
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.shared.start.StartScreen
import kotlin.test.assertEquals
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.dsl.koinApplication
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val WAIT_MILLIS = 10_000L
private const val MILLIS_BETWEEN_TAPS = 150L
private const val FRAMES_INTO_FADE = 3
private const val KEYBOARD_PX = 268
private const val BAR_GROWTH_PX = 2f
private const val PHONE_WINDOW = "w412dp-h915dp-mdpi"
private const val PHONE_WINDOW_IN_LANDSCAPE = "w915dp-h412dp-mdpi"
private const val TWO_PANES_WINDOW = "w1280dp-h800dp-mdpi"
private const val WISH = "A music card"
private const val MADE_DESIGN = "Tidal Glass"

private class GatedEngine(private val engine: FakeModelEngine) : ModelEngine by engine {
    var gate = CompletableDeferred<Unit>()

    override suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String?): EngineReply {
        gate.await()
        return engine.reply(prompt, seed, maxOutputTokens, jsonSchema)
    }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = PHONE_WINDOW)
class CreateWayTest {
    private val realTemplates = koinApplication { modules(designDataModule) }.koin.get<TemplateRepository>()
    private val designs = FakeDesignRepository(
        designs = List(40) { sampleDesign(it + 1L, "Slow Harbor ${it + 1}") },
        templates = runBlocking { realTemplates.templates() },
    )
    private val models = FakeModelRepository()
    private val engine = GatedEngine(
        FakeModelEngine().apply {
            queueReplies(EngineReply.Text("""{"component":"card","theme":"music"}""", stats = null))
        },
    )

    private val isInSheet = hasText("Add to collection") and hasAnyAncestor(isDialog())

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs, realTemplates, models, engine)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `a made design opens in the reel, and Back shows it in the panel`() {
        startRequest()

        finishRequest()

        waitForReel()
        pressBack()
        waitForDonePanel()
        tap(hasContentDescription(MADE_DESIGN))
        waitForReel()
    }

    @Test
    fun `Feed stays when the design is ready, and the reel opens back in Create`() {
        startRequest()
        select("Feed")
        waitFor(hasContentDescription("Settings"))

        finishRequest()
        waitForMadeDesigns(count = 1)

        assertFeedShows()
        select("Create")
        waitForReel()
    }

    @Test
    fun `Feed stays when the design is ready while Create fades out, and the reel opens back in Create`() {
        startRequest()
        composeRule.mainClock.autoAdvance = false
        select("Feed")
        repeat(FRAMES_INTO_FADE) { composeRule.mainClock.advanceTimeByFrame() }
        composeRule.onAllNodes(hasText("Reading your request")).assertCountEquals(1)

        finishRequest()
        waitForMadeDesigns(count = 1)
        composeRule.mainClock.autoAdvance = true

        assertFeedShows()
        select("Create")
        waitForReel()
    }

    @Test
    fun `a turn and a resize keep the text and the request`() {
        startRequest()

        listOf(PHONE_WINDOW_IN_LANDSCAPE, TWO_PANES_WINDOW, PHONE_WINDOW).forEach { window ->
            turnTo(window)
            waitFor(hasText(WISH))
            waitFor(hasText("Reading your request"))
        }
        finishRequest()

        waitForReel()
    }

    @Test
    fun `a visit to Feed and Library keeps the text and the request`() {
        startRequest()

        listOf("Feed", "Library", "Create").forEach(::select)

        waitFor(hasText(WISH))
        waitFor(hasText("Reading your request"))
        finishRequest()
        waitForReel()
    }

    @Test
    fun `an open chooser stays after a visit to Feed, and Back closes it before Create`() {
        startRequest()
        finishRequest()
        waitForReel()
        pressBack()
        waitForDonePanel()
        tap(hasText("Theme"))
        waitFor(hasText("Theme") and isHeading())

        listOf("Feed", "Create").forEach(::select)
        waitFor(hasText("Theme") and isHeading())

        pressBack()
        waitForDonePanel()
        composeRule.onAllNodes(hasText("Theme") and isHeading()).assertCountEquals(0)

        pressBack()
        assertFeedShows()
    }

    @Test
    fun `two quick taps on Colors only open its chooser`() {
        startRequest()
        finishRequest()
        waitForReel()
        pressBack()
        waitForDonePanel()
        val tile = composeRule.onNode(hasText("Any colors")).fetchSemanticsNode().boundsInRoot.center
        composeRule.mainClock.autoAdvance = false

        repeat(2) {
            composeRule.onRoot().performTouchInput { click(tile) }
            composeRule.mainClock.advanceTimeBy(MILLIS_BETWEEN_TAPS)
        }
        composeRule.mainClock.autoAdvance = true

        composeRule.onNode(hasText("Colors") and isHeading()).assertIsDisplayed()
    }

    @Test
    fun `without a model AI models opens`() {
        models.show(smallModel, ModelState.NotInstalled())
        showApp()
        select("Create")

        tap(hasText("Open AI models"))

        waitFor(hasText("AI models") and isHeading())
    }

    @Test
    @Config(qualifiers = TWO_PANES_WINDOW)
    fun `in two panes the design takes the place of the text beside Create`() {
        startRequest()
        waitFor(hasText("Your design appears here"))

        finishRequest()

        waitForReel()
        waitForDonePanel()
        composeRule.onAllNodes(hasText("Your design appears here")).assertCountEquals(0)
    }

    @Test
    @Config(qualifiers = TWO_PANES_WINDOW)
    fun `a sheet over Customize stays on top when the next design is ready`() {
        startRequest()
        finishRequest()
        waitForReel()
        engine.gate = CompletableDeferred()
        tap(hasText("Make it again"))
        waitFor(hasText("Making your design"))
        tap(hasContentDescription("Customize"))
        tap(hasContentDescription("Add to collection"))
        waitFor(isInSheet)

        finishRequest()
        waitForMadeDesigns(count = 2)
        waitForDonePanel()

        composeRule.onAllNodes(isInSheet).onFirst().assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = TWO_PANES_WINDOW)
    fun `Customize stays open beside Create when the next design is ready`() {
        startRequest()
        finishRequest()
        waitForReel()
        engine.gate = CompletableDeferred()
        tap(hasText("Make it again"))
        waitFor(hasText("Making your design"))
        tap(hasContentDescription("Customize"))
        waitFor(hasContentDescription("Expand"))

        finishRequest()
        waitForMadeDesigns(count = 2)
        waitForDonePanel()

        composeRule.onNode(hasContentDescription("Expand")).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = TWO_PANES_WINDOW)
    fun `the reel of Create holds only the newest design after Make it again`() {
        startRequest()
        finishRequest()
        waitForReel()

        tap(hasText("Make it again"))
        waitForMadeDesigns(count = 2)
        waitForDonePanel()

        val nextDesign = SemanticsMatcher("has another page") { node ->
            node.config.getOrNull(SemanticsActions.CustomActions).orEmpty().any { it.label == "Next design" }
        }
        composeRule.onAllNodes(nextDesign).assertCountEquals(0)
    }

    @Test
    fun `an open keyboard and the bar don't both take room`() {
        showApp()
        select("Create")
        waitFor(hasSetTextAction())

        openKeyboard()

        val window = composeRule.onRoot().fetchSemanticsNode().boundsInRoot
        val content = composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            .onFirst().fetchSemanticsNode().boundsInRoot
        assertEquals(window.bottom - KEYBOARD_PX, content.bottom, absoluteTolerance = BAR_GROWTH_PX)
    }

    private fun startRequest() {
        showApp()
        select("Create")
        waitFor(hasSetTextAction())
        composeRule.onNode(hasSetTextAction()).performTextInput(WISH)
        tap(hasText("Make it") and isEnabled())
        waitFor(hasText("Reading your request"))
    }

    private fun finishRequest() {
        engine.gate.complete(Unit)
    }

    private fun waitForMadeDesigns(count: Int) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.waitForIdle()
        runBlocking { designs.observeSavedDesigns().first() }.count { it.recipe.title == MADE_DESIGN } == count
    }

    private fun waitForReel() = waitFor(hasContentDescription("Customize"))

    private fun waitForDonePanel() {
        waitFor(hasText(MADE_DESIGN) and hasText("Saved in Library"))
        waitFor(hasText("Make it again"))
    }

    private fun assertFeedShows() {
        composeRule.waitForIdle()
        composeRule.onNode(hasText("Feed") and isSelectable()).assertIsSelected()
        composeRule.onAllNodes(hasContentDescription("Customize")).assertCountEquals(0)
        composeRule.onAllNodes(hasContentDescription("Settings")).assertCountEquals(1)
    }

    private fun openKeyboard() {
        val type = WindowInsetsCompat.Type.ime()
        val keyboard = Insets.of(0, 0, 0, KEYBOARD_PX)
        val insets = WindowInsetsCompat.Builder().setInsets(type, keyboard).setVisible(type, true).build()
        composeRule.runOnUiThread {
            ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
        }
        composeRule.waitForIdle()
    }

    private fun pressBack() = composeRule.runOnIdle { composeRule.activity.onBackPressedDispatcher.onBackPressed() }

    private fun select(destination: String) = tap(hasText(destination) and isSelectable())

    private fun waitFor(matcher: SemanticsMatcher) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    }

    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        composeRule.onNode(matcher).performClick()
    }

    private fun turnTo(window: String) {
        RuntimeEnvironment.setQualifiers(window)
        composeRule.activityRule.scenario.recreate()
        showApp()
    }

    private fun showApp() = composeRule.runOnUiThread {
        composeRule.activity.setContent {
            MotifApp(
                appearance = Appearance(),
                startScreen = StartScreen.FEED,
                hasTryAgainFailed = false,
                showDeveloperTools = false,
                onIntent = {},
            )
        }
    }
}

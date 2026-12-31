package dev.taiphuong.motif.shared

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.data.design.di.designDataModule
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.loadmore.LoadMore
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.shared.start.StartScreen
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.dsl.koinApplication
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val WAIT_MILLIS = 10_000L
private const val WISH = "A music card for the harbor"
private const val SWIPES_TO_THE_END = 10
private const val TRIES_FOR_A_DESIGN = 2

private class RefusingEngine(private val engine: FakeModelEngine = FakeModelEngine()) : ModelEngine by engine {
    private val answers = Channel<Unit>(Channel.UNLIMITED)
    val prompts = CopyOnWriteArrayList<String>()

    override suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String?): EngineReply {
        prompts += prompt
        answers.receive()
        return EngineReply.Text("no recipe", stats = null)
    }

    fun answer(times: Int) = repeat(times) { answers.trySend(Unit) }
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-mdpi")
class LoadMoreTest {
    private val realTemplates = koinApplication { modules(designDataModule) }.koin.get<TemplateRepository>()
    private val designs = FakeDesignRepository(
        designs = List(20) { sampleDesign(it + 1L, "Slow Harbor ${it + 1}") },
        templates = runBlocking { realTemplates.templates() },
    )
    private val engine = RefusingEngine()
    private val loadMore by lazy { GlobalContext.get().get<LoadMore>() }
    private val isGrid = hasScrollToIndexAction() and
        SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs, realTemplates, FakeModelRepository(), engine)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun `a page goes on in the reel and Create, and a request there waits for one reply of it`() {
        showCards()
        scrollToTheEnd()
        waitFor(hasText("0 of 20 designs ready"))

        tap(hasContentDescription("Slow Harbor 20, card"))
        waitFor(hasContentDescription("Customize"))
        engine.answer(TRIES_FOR_A_DESIGN)
        waitUntil { designs.addedPages.size == 1 }
        composeRule.runOnIdle { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        waitUntil { engine.prompts.size == 3 }

        tap(hasText("Create") and isSelectable())
        waitFor(hasSetTextAction())
        composeRule.onNode(hasSetTextAction()).performTextInput(WISH)
        tap(hasText("Make it") and isEnabled())
        waitFor(hasText("Reading your request"))
        assertTrue(engine.prompts.none { WISH in it })
        engine.answer(times = 1)
        waitUntil { engine.prompts.size == 4 }
        assertTrue(WISH in engine.prompts.last())

        engine.answer(times = 100)
        waitUntil { designs.addedPages.size == 20 }
        assertEquals(List(20) { 1 }, designs.addedPages.map { it.size })
    }

    @Test
    fun `Feed asks no model when it opens, and a scroll makes one page also when the reel is opened over its end`() {
        showCards()
        waitFor(hasContentDescription("Slow Harbor 1, card"))
        assertEquals(emptyList(), engine.prompts.toList())

        scrollToTheEnd()
        waitUntil { engine.prompts.size == 1 }
        tap(hasContentDescription("Slow Harbor 20, card"))
        waitFor(hasContentDescription("Customize"))
        engine.answer(times = 100)
        waitUntil { loadMore.state.value == LoadMoreState.Done(mixedBecause = null) }
        composeRule.waitForIdle()

        assertEquals(LoadMoreState.Done(mixedBecause = null), loadMore.state.value)
        assertEquals(20, designs.addedPages.size)
        assertEquals(20 * TRIES_FOR_A_DESIGN, engine.prompts.size)
    }

    @Test
    fun `a swipe near the end of the reel makes one page and its first design takes the place of the last page`() {
        showCards()
        tap(hasContentDescription("Slow Harbor 1, card"))
        waitFor(hasContentDescription("Customize"))
        swipeReel(times = 9)
        assertEquals(emptyList(), engine.prompts.toList())

        swipeReel(times = 1)
        waitUntil { engine.prompts.size == 1 }
        swipeReel(times = 10)
        waitFor(hasText("More are on the way"))
        composeRule.onNode(hasContentDescription("Customize")).assertDoesNotExist()

        engine.answer(TRIES_FOR_A_DESIGN)
        waitFor(hasContentDescription("Customize"))
        composeRule.onNode(hasText("More are on the way")).assertDoesNotExist()
        assertEquals(1, designs.addedPages.size)

        engine.answer(times = 100)
        waitUntil { loadMore.state.value == LoadMoreState.Done(mixedBecause = null) }
        composeRule.waitForIdle()
        assertEquals(20, designs.addedPages.size)
        assertEquals(20 * TRIES_FOR_A_DESIGN, engine.prompts.size)
    }

    @Test
    fun `a flick down on the text of the last page goes one design back`() {
        showCards()
        tap(hasContentDescription("Slow Harbor 1, card"))
        waitFor(hasContentDescription("Customize"))
        swipeReel(times = 20)
        waitFor(hasText("More are on the way"))

        composeRule.onRoot().performTouchInput {
            swipeDown(startY = height * 0.45f, endY = height * 0.6f, durationMillis = 60)
        }

        composeRule.onNode(hasContentDescription("Slow Harbor 20, Card")).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-mdpi")
    fun `in two panes a tap on the last design in Feed leaves the last page`() {
        showCards()
        scrollToTheEnd()
        tap(hasContentDescription("Slow Harbor 20, card"))
        waitFor(hasContentDescription("Slow Harbor 20, Card"))
        composeRule.onNode(hasContentDescription("Slow Harbor 20, Card")).performTouchInput { swipeUp() }
        waitFor(hasText("More are on the way"))

        tap(hasContentDescription("Slow Harbor 20, card"))

        composeRule.onNode(hasContentDescription("Slow Harbor 20, Card")).assertIsDisplayed()
    }

    @Test
    fun `each time the end of Screens comes near in Feed one more page is added`() {
        showApp()
        tap(hasText("Screens"))
        waitFor(startsWithName(firstStoredName()))

        scrollToTheEnd()
        waitUntil { designs.addedPages.size == 2 }
        composeRule.waitForIdle()
        scrollToTheEnd()

        waitUntil { designs.addedPages.size == 3 }
    }

    @Test
    fun `the end of Screens that comes near in the reel adds one page`() {
        showApp()
        tap(hasText("Screens"))
        tap(startsWithName(firstStoredName()))
        waitFor(hasContentDescription("Customize"))

        swipeReel(times = 10)
        waitUntil { loadMore.state.value == LoadMoreState.Done(mixedBecause = null) }

        assertEquals(listOf(20, 20), designs.addedPages.map { it.size })
    }

    private fun firstStoredName(): String {
        waitUntil { designs.addedPages.size == 1 }
        return designs.addedPages.first().first().title
    }

    private fun startsWithName(name: String) = SemanticsMatcher("starts with $name") { node ->
        node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().any { it.startsWith("$name,") }
    }

    private fun swipeReel(times: Int) = repeat(times) {
        composeRule.onRoot().performTouchInput { swipeUp() }
        composeRule.waitForIdle()
    }

    private fun scrollToTheEnd() {
        waitFor(isGrid)
        composeRule.onAllNodes(isGrid).onFirst().performTouchInput { repeat(SWIPES_TO_THE_END) { swipeUp() } }
    }

    private fun waitUntil(condition: () -> Boolean) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.waitForIdle()
        condition()
    }

    private fun waitFor(matcher: SemanticsMatcher) =
        waitUntil { composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }

    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        composeRule.onNode(matcher).performClick()
    }

    private fun showCards() {
        showApp()
        tap(hasText("Cards"))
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

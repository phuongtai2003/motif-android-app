package dev.taiphuong.motif.shared

import android.os.Bundle
import android.os.Parcel
import androidx.activity.ComponentActivity
import androidx.activity.ComponentDialog
import androidx.activity.compose.setContent
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fake.FakeModelEngine
import dev.taiphuong.motif.core.testing.fake.FakeModelRepository
import dev.taiphuong.motif.core.testing.fixture.arrangingModel
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.data.design.di.designDataModule
import dev.taiphuong.motif.domain.design.repository.TemplateRepository
import dev.taiphuong.motif.domain.generation.engine.EngineReply
import dev.taiphuong.motif.domain.generation.engine.ModelEngine
import dev.taiphuong.motif.domain.generation.repository.ModelState
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.shared.start.StartScreen
import kotlin.test.assertEquals
import kotlinx.coroutines.awaitCancellation
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.dsl.koinApplication
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

private const val WAIT_MILLIS = 10_000L
private const val GUESS = "A card with a round button"
private const val KEYBOARD_PX = 242
private const val MILLIS_AFTER_A_DOUBLE_TAP = 500L
private const val PHONE_WINDOW = "w412dp-h915dp-mdpi"
private const val PHONE_WINDOW_IN_LANDSCAPE = "w915dp-h412dp-mdpi"

private class SilentEngine : ModelEngine by FakeModelEngine() {
    override suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String?): EngineReply =
        awaitCancellation()
}

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = PHONE_WINDOW)
class PracticeWayTest {
    private val songs = List(40) { "Song ${it + 1} of 40" }
    private val realTemplates = koinApplication { modules(designDataModule) }.koin.get<TemplateRepository>()
    private val designs = FakeDesignRepository(
        designs = songs.mapIndexed { index, song ->
            sampleDesign(index + 1L, song).let { it.copy(recipe = it.recipe.copy(slots = mapOf("title" to song))) }
        },
    )
    private val models = FakeModelRepository(
        readyModels = emptyList(),
        pickedModel = arrangingModel,
        allModels = listOf(arrangingModel),
    )
    private val isSong = SemanticsMatcher("is the title of a design") { node -> node.texts().any { it in songs } }
    private val isInSheet = hasAnyAncestor(isDialog())

    @get:Rule(order = 0)
    val koin = KoinWithFakes(designs, realTemplates, models, SilentEngine())

    @get:Rule(order = 1)
    val composeRule = createEmptyComposeRule()

    @Test
    fun `an app that the phone killed comes back with the same design and text`() {
        val app = startPractice()
        typeGuess()
        val song = shownSong()

        killAndStartAgain(app)

        waitFor(hasSetTextAction())
        composeRule.onNode(hasSetTextAction()).assertTextContains(GUESS)
        assertEquals(song, shownSong())
    }

    @Test
    fun `an app that the phone killed after Check comes back with another design and no text`() {
        val app = startPractice()
        typeGuess()
        val song = shownSong()
        tap(hasText("Check") and isEnabled())
        waitFor(hasText("You named"))

        killAndStartAgain(app)

        waitFor(hasText("0/300"))
        composeRule.onAllNodes(hasText(GUESS)).assertCountEquals(0)
        composeRule.onAllNodes(hasText(song)).assertCountEquals(0)
    }

    @Test
    fun `an app that the phone killed on Feed during a check comes back without the text`() {
        models.show(arrangingModel, ModelState.Ready)
        val app = startPractice()
        typeGuess()
        tap(hasText("Check") and isEnabled())
        waitFor(hasText("The model reads your words"))
        tap(hasText("Feed") and isSelectable())
        composeRule.waitForIdle()

        killAndStartAgain(app)
        tap(hasText("Practice") and isSelectable())

        waitFor(hasText("0/300"))
        composeRule.onAllNodes(hasText(GUESS)).assertCountEquals(0)
    }

    @Test
    fun `a turn keeps the design and the text`() {
        val app = startPractice()
        typeGuess()
        val song = shownSong()

        RuntimeEnvironment.setQualifiers(PHONE_WINDOW_IN_LANDSCAPE)
        app.recreate()
        app.get().showApp()

        waitFor(hasText(GUESS))
        assertEquals(song, shownSong())
    }

    @Test
    fun `Full prompt opens the sheet and Back shows the result again`() {
        startPractice()
        typeGuess()
        tap(hasText("Check") and isEnabled())
        waitFor(hasText("Full prompt"))
        composeRule.mainClock.advanceTimeBy(MILLIS_AFTER_A_DOUBLE_TAP)

        tap(hasText("Full prompt"))

        waitFor(hasText("Copy") and isInSheet)
        composeRule.runOnIdle {
            (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        composeRule.onAllNodes(isInSheet).assertCountEquals(0)
        waitFor(hasText("You left out"))
    }

    @Test
    @Config(qualifiers = PHONE_WINDOW_IN_LANDSCAPE)
    fun `in landscape the rail and the title make room for the keyboard and the text box keeps the focus`() {
        val app = startPractice()
        composeRule.onAllNodes(hasText("Practice")).assertCountEquals(2)
        typeGuess()

        app.get().openKeyboard()

        composeRule.onAllNodes(hasText("Practice")).assertCountEquals(0)
        composeRule.onNode(hasSetTextAction()).assertIsFocused().assertTextContains(GUESS)
        shownSong()
    }

    private fun startPractice(): ActivityController<ComponentActivity> {
        val app = Robolectric.buildActivity(ComponentActivity::class.java).create()
        app.get().showApp()
        app.start().resume().visible()
        tap(hasText("Practice") and isSelectable())
        waitFor(hasSetTextAction())
        return app
    }

    private fun killAndStartAgain(app: ActivityController<ComponentActivity>) {
        val state = Bundle()
        app.pause().stop().saveInstanceState(state).destroy()
        val stateFromDisk = state.writtenAndRead()
        val newApp = Robolectric.buildActivity(ComponentActivity::class.java).create(stateFromDisk)
        newApp.get().showApp()
        newApp.start().restoreInstanceState(stateFromDisk).resume().visible()
    }

    private fun Bundle.writtenAndRead(): Bundle {
        val written = Parcel.obtain().also { it.writeBundle(this) }
        val bytes = written.marshall()
        val read = Parcel.obtain()
        read.unmarshall(bytes, 0, bytes.size)
        read.setDataPosition(0)
        return checkNotNull(read.readBundle(javaClass.classLoader))
    }

    private fun typeGuess() = composeRule.onNode(hasSetTextAction()).performTextInput(GUESS)

    private fun shownSong(): String {
        waitFor(isSong)
        return composeRule.onNode(isSong).fetchSemanticsNode().texts().first { it in songs }
    }

    private fun SemanticsNode.texts(): List<String> =
        config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text }

    private fun waitFor(matcher: SemanticsMatcher) = composeRule.waitUntil(WAIT_MILLIS) {
        composeRule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()
    }

    private fun tap(matcher: SemanticsMatcher) {
        waitFor(matcher)
        composeRule.onNode(matcher).performClick()
    }

    private fun ComponentActivity.openKeyboard() {
        val type = WindowInsetsCompat.Type.ime()
        val keyboard = Insets.of(0, 0, 0, KEYBOARD_PX)
        val insets = WindowInsetsCompat.Builder().setInsets(type, keyboard).setVisible(type, true).build()
        composeRule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(window.decorView, insets) }
        composeRule.waitForIdle()
    }

    private fun ComponentActivity.showApp() = setContent {
        MotifApp(
            appearance = Appearance(),
            startScreen = StartScreen.FEED,
            hasTryAgainFailed = false,
            showDeveloperTools = false,
            onIntent = {},
        )
    }
}

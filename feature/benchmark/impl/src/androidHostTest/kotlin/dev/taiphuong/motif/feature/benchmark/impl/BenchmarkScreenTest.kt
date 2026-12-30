package dev.taiphuong.motif.feature.benchmark.impl

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.largeModel
import dev.taiphuong.motif.domain.generation.engine.Backend
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.ReplyFormat
import dev.taiphuong.motif.domain.generation.repository.SaveResult
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val BAR_SIZE = 300
private const val NO_MODEL_TEXT = "No model yet. Download one in Settings > AI models."

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class BenchmarkScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val intents = mutableListOf<BenchmarkIntent>()

    private fun show(state: BenchmarkUiState) {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                BenchmarkContent(state = state, onIntent = intents::add)
            }
        }
    }

    private fun shown(text: String): SemanticsNodeInteraction {
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
        return composeRule.onNodeWithText(text)
    }

    private fun setSystemBars(type: Int, size: Insets) = composeRule.runOnUiThread {
        val insets = WindowInsetsCompat.Builder().setInsets(type, size).build()
        ViewCompat.dispatchApplyWindowInsets(composeRule.activity.window.decorView, insets)
    }

    private fun screen(): Rect = composeRule.onRoot().bounds()

    private fun SemanticsNodeInteraction.bounds(): Rect = fetchSemanticsNode().boundsInRoot

    @Test
    fun `a tap on Back goes back`() {
        show(BenchmarkUiState())

        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf<BenchmarkIntent>(BenchmarkIntent.GoBack), intents)
    }

    @Test
    fun `the last card ends above the navigation bar`() {
        show(finishedState)
        setSystemBars(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, BAR_SIZE))

        composeRule.onNode(hasScrollAction()).performTouchInput { swipeUp() }

        assertTrue(
            composeRule.onNodeWithText("Saved to:", substring = true).bounds().bottom <= screen().bottom - BAR_SIZE,
        )
    }

    @Test
    fun `Back, the texts and the switches stay clear of a cutout at the side`() {
        show(BenchmarkUiState(models = oneReadyModel))
        setSystemBars(WindowInsetsCompat.Type.displayCutout(), Insets.of(BAR_SIZE, 0, BAR_SIZE, 0))

        assertTrue(composeRule.onNodeWithContentDescription("Back").bounds().left >= BAR_SIZE)
        assertTrue(composeRule.onNodeWithText("Model:", substring = true).bounds().left >= BAR_SIZE)
        assertTrue(composeRule.onAllNodes(isToggleable())[0].bounds().right <= screen().right - BAR_SIZE)
    }

    @Test
    fun `no ready model points to AI models, says nothing about adb, and Run is disabled`() {
        show(BenchmarkUiState(models = noReadyModel))

        shown(NO_MODEL_TEXT).assertIsDisplayed()
        composeRule.onNodeWithText("adb", substring = true).assertDoesNotExist()
        shown("Run").assertIsNotEnabled()
    }

    @Test
    fun `a picked model shows its name and size, and Run can be tapped`() {
        show(BenchmarkUiState(models = oneReadyModel))

        shown("Model: Small model (2.48 GB)").assertIsDisplayed()
        composeRule.onNodeWithText("Small model").assertDoesNotExist()
        shown("Run").assertIsEnabled().performClick()
        assertEquals(listOf<BenchmarkIntent>(BenchmarkIntent.Run), intents)
    }

    @Test
    fun `two ready models show a picker with the picked one selected, and a tap picks the other`() {
        show(BenchmarkUiState(models = twoReadyModels))

        shown("Small model").assertIsSelected()
        shown("Large model").assertIsNotSelected().performClick()

        assertEquals(listOf<BenchmarkIntent>(BenchmarkIntent.PickModel(largeModel.id)), intents)
    }

    @Test
    fun `during a run the picker is disabled`() {
        show(BenchmarkUiState(models = twoReadyModels, phase = RunPhase.RUNNING))

        shown("Small model").assertIsNotEnabled()
        shown("Large model").assertIsNotEnabled()
    }

    @Test
    fun `no reply format switch is on at first, and turning one on and off goes back to the short reply`() {
        val formats = mutableListOf<ReplyFormat>()
        var state by mutableStateOf(BenchmarkUiState(models = oneReadyModel))
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                BenchmarkContent(
                    state = state,
                    onIntent = { intent ->
                        val format = (intent as BenchmarkIntent.SetReplyFormat).format
                        formats += format
                        state = state.copy(replyFormat = format)
                    },
                )
            }
        }

        val switches = composeRule.onAllNodes(isToggleable())
        repeat(4) { switches[it].assertIsOff() }
        switches[1].performClick()
        switches[1].assertIsOn().performClick()

        assertEquals(listOf(ReplyFormat.FULL, ReplyFormat.SHORT), formats)
    }

    @Test
    fun `the loading state shows a progress indicator text and Cancel`() {
        composeRule.mainClock.autoAdvance = false
        show(BenchmarkUiState(models = oneReadyModel, phase = RunPhase.LOADING_MODEL))
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithText("Loading model").assertExists()
        composeRule.onNodeWithText("Cancel").assertExists()
        composeRule.onNodeWithText("Run").assertDoesNotExist()
    }

    @Test
    fun `a loaded state shows the load time, the backend and the GPU error`() {
        show(
            BenchmarkUiState(
                models = oneReadyModel,
                phase = RunPhase.RUNNING,
                loadMillis = 8_100,
                backend = Backend.CPU,
                gpuError = "LiteRtLmJniException: OpenCL not found",
            ),
        )

        shown("Loaded in 8.1 s on CPU").assertIsDisplayed()
        shown("GPU failed: LiteRtLmJniException: OpenCL not found").assertIsDisplayed()
        shown("Request 1 of 10").assertIsDisplayed()
    }

    @Test
    fun `a run that found the model loaded says so in place of the load time`() {
        show(
            BenchmarkUiState(
                models = oneReadyModel,
                phase = RunPhase.RUNNING,
                loadMillis = 3,
                wasModelAlreadyLoaded = true,
                backend = Backend.CPU,
            ),
        )

        shown("Model was already loaded, on CPU").assertIsDisplayed()
        composeRule.onNodeWithText("Loaded in", substring = true).assertDoesNotExist()
    }

    @Test
    fun `rows show their number, time, validity, retry, repairs and error`() {
        show(finishedState)

        shown("#2 · 3.8 s · valid · 2 repairs").assertIsDisplayed()
        shown("#4 · 4.6 s · invalid · retry · 0 repairs").assertIsDisplayed()
        shown("The JSON object is cut off before its closing brace.").assertIsDisplayed()
    }

    @Test
    fun `the finished state shows the summary, the gate result and the saved path`() {
        show(finishedState)
        shown("PASS").assertIsDisplayed()
        shown("Valid: 9 of 10, retried: 2").assertIsDisplayed()
        shown("Slowest 7.0 s, median 5.2 s").assertIsDisplayed()
        shown("Saved to: ${(finishedState.save as SaveResult.Saved).path}").assertIsDisplayed()
    }

    @Test
    fun `without a model sorting is off`() {
        show(BenchmarkUiState(models = noReadyModel))

        shown("Sort 20 requests").assertIsNotEnabled()
    }

    @Test
    fun `a tap on the sorting button sorts the requests`() {
        show(BenchmarkUiState(models = oneReadyModel))

        shown("Sort 20 requests").assertIsEnabled().performClick()

        assertEquals(listOf<BenchmarkIntent>(BenchmarkIntent.SortRequests), intents)
    }

    @Test
    fun `during sorting the progress counts its own requests and Cancel takes the place of the buttons`() {
        show(sortingState.copy(phase = RunPhase.RUNNING, sortingRows = sampleSortingRows.take(3)))

        composeRule.onNodeWithText("Sort 20 requests").assertDoesNotExist()
        shown("Cancel").assertIsDisplayed()
        shown("Request 4 of 20").assertIsDisplayed()
        composeRule.onNodeWithText("Right type:", substring = true).assertDoesNotExist()
    }

    @Test
    fun `sorted requests show if the type is right, the request and what was found`() {
        show(sortingState)

        shown("#1 · 2.1 s · right").assertIsDisplayed()
        shown("a music player for late night radio").assertIsDisplayed()
        shown("card, music, midnight").assertIsDisplayed()
        shown("#17 · 3.7 s · wrong, expected date picker").assertIsDisplayed()
        shown("nothing found").assertIsDisplayed()
        shown("input, travel, minimal, retro, warm").assertIsDisplayed()
        shown("#19 · 3.9 s · wrong, expected empty state").assertIsDisplayed()
        shown("TIMED_OUT").assertIsDisplayed()
    }

    @Test
    fun `the end of the sorting shows the right types and the times`() {
        show(sortingState)

        shown("Right type: 17 of 20").assertIsDisplayed()
        shown("Slowest 4.0 s, median 3.1 s").assertIsDisplayed()
    }

    @Test
    fun `a failed load shows the reason and Run is enabled again`() {
        show(
            BenchmarkUiState(
                models = oneReadyModel,
                phase = RunPhase.FAILED,
                failureReason = FailureReason.OUT_OF_MEMORY,
                failureDetail = "GPU: out of memory. CPU: out of memory",
            ),
        )

        shown("The model could not start: GPU: out of memory. CPU: out of memory").assertIsDisplayed()
        shown("Run").assertIsEnabled()
    }

    @Test
    fun `a run that failed without a model points to AI models`() {
        show(
            BenchmarkUiState(
                models = oneReadyModel,
                phase = RunPhase.FAILED,
                failureReason = FailureReason.MODEL_MISSING,
                failureDetail = "No model is ready.",
            ),
        )

        shown(NO_MODEL_TEXT).assertIsDisplayed()
    }

    @Test
    fun `a cancelled run says nothing was saved`() {
        show(finishedState.copy(phase = RunPhase.CANCELLED, summary = null, save = null, rows = sampleRows.take(3)))

        shown("Cancelled. Nothing was saved.").assertIsDisplayed()
        shown("#3 · 4.2 s · valid · 0 repairs").assertIsDisplayed()
    }
}

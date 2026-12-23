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
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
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
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.testing.FOUND_MODEL_FILE
import dev.taiphuong.motif.domain.generation.Backend
import dev.taiphuong.motif.domain.generation.FailureReason
import dev.taiphuong.motif.domain.generation.ModelFileStatus
import dev.taiphuong.motif.domain.generation.ReplyFormat
import dev.taiphuong.motif.domain.generation.SaveResult
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val BAR_SIZE = 300

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class BenchmarkScreenTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var backClicks = 0
    private var runClicks = 0

    private fun show(state: BenchmarkUiState) {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                BenchmarkScreen(
                    state = state,
                    onBack = { backClicks++ },
                    onMultiTokenPredictionChange = {},
                    onReplyFormatChange = {},
                    onRun = { runClicks++ },
                    onCancel = {},
                )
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

        assertEquals(1, backClicks)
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
        show(BenchmarkUiState(modelFile = FOUND_MODEL_FILE))
        setSystemBars(WindowInsetsCompat.Type.displayCutout(), Insets.of(BAR_SIZE, 0, BAR_SIZE, 0))

        assertTrue(composeRule.onNodeWithContentDescription("Back").bounds().left >= BAR_SIZE)
        assertTrue(composeRule.onNodeWithText("Model file", substring = true).bounds().left >= BAR_SIZE)
        assertTrue(composeRule.onAllNodes(isToggleable())[0].bounds().right <= screen().right - BAR_SIZE)
    }

    @Test
    fun `a missing model file shows the expected path and the adb push command, and Run is disabled`() {
        val path = "/storage/emulated/0/Android/data/dev.taiphuong.motif/files/models/gemma-4-E2B-it.litertlm"
        show(BenchmarkUiState(modelFile = ModelFileStatus.Missing(path)))

        shown("Expected at: $path").assertIsDisplayed()
        shown("adb push models/gemma-4-E2B-it.litertlm $path").assertIsDisplayed()
        shown("Run").assertIsNotEnabled()
    }

    @Test
    fun `a found model file shows its name and size, and Run can be tapped`() {
        show(BenchmarkUiState(modelFile = FOUND_MODEL_FILE))

        shown("Model file: gemma-4-E2B-it.litertlm (2.48 GB)").assertIsDisplayed()
        shown("Run").assertIsEnabled().performClick()
        assertEquals(1, runClicks)
    }

    @Test
    fun `no reply format switch is on at first, and turning one on and off goes back to the short reply`() {
        val formats = mutableListOf<ReplyFormat>()
        var state by mutableStateOf(BenchmarkUiState(modelFile = FOUND_MODEL_FILE))
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                BenchmarkScreen(
                    state = state,
                    onBack = {},
                    onMultiTokenPredictionChange = {},
                    onReplyFormatChange = {
                        formats += it
                        state = state.copy(replyFormat = it)
                    },
                    onRun = {},
                    onCancel = {},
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
        show(BenchmarkUiState(modelFile = FOUND_MODEL_FILE, phase = RunPhase.LOADING_MODEL))
        composeRule.mainClock.advanceTimeByFrame()

        composeRule.onNodeWithText("Loading model").assertExists()
        composeRule.onNodeWithText("Cancel").assertExists()
        composeRule.onNodeWithText("Run").assertDoesNotExist()
    }

    @Test
    fun `a loaded state shows the load time, the backend and the GPU error`() {
        show(
            BenchmarkUiState(
                modelFile = FOUND_MODEL_FILE,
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
    fun `a failed load shows the reason and Run is enabled again`() {
        show(
            BenchmarkUiState(
                modelFile = FOUND_MODEL_FILE,
                phase = RunPhase.FAILED,
                failureReason = FailureReason.OUT_OF_MEMORY,
                failureDetail = "GPU: out of memory. CPU: out of memory",
            ),
        )

        shown("The model could not start: GPU: out of memory. CPU: out of memory").assertIsDisplayed()
        shown("Run").assertIsEnabled()
    }

    @Test
    fun `a cancelled run says nothing was saved`() {
        show(finishedState.copy(phase = RunPhase.CANCELLED, summary = null, save = null, rows = sampleRows.take(3)))

        shown("Cancelled. Nothing was saved.").assertIsDisplayed()
        shown("#3 · 4.2 s · valid · 0 repairs").assertIsDisplayed()
    }
}

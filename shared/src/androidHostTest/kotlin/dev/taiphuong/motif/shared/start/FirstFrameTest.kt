package dev.taiphuong.motif.shared.start

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.taiphuong.motif.core.testing.fake.FakeDesignRepository
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.shared.KoinWithFakes
import dev.taiphuong.motif.shared.MotifApp
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp")
class FirstFrameTest {
    @get:Rule(order = 0)
    val koin = KoinWithFakes(FakeDesignRepository(listOf(sampleDesign(1, "Tidal Glass"))))

    @get:Rule(order = 1)
    val composeRule = createComposeRule()

    private val intents = mutableListOf<MainIntent>()
    private var startScreen by mutableStateOf(StartScreen.FEED)

    @Test
    fun `the app says once that its first frame was shown, and not before`() {
        composeRule.mainClock.autoAdvance = false
        show()
        composeRule.waitForIdle()
        assertEquals(emptyList(), intents)

        repeat(3) {
            composeRule.mainClock.advanceTimeByFrame()
            composeRule.waitForIdle()
        }

        assertEquals(listOf<MainIntent>(MainIntent.FirstFrameShown), intents)
    }

    @Test
    fun `the database error is no first frame, but the screen after it is`() {
        startScreen = StartScreen.DATABASE_ERROR
        show()
        composeRule.onNodeWithText("Your designs can't be opened").assertIsDisplayed()
        assertEquals(emptyList(), intents)

        startScreen = StartScreen.FEED
        composeRule.waitForIdle()

        assertEquals(listOf<MainIntent>(MainIntent.FirstFrameShown), intents)
    }

    private fun show() = composeRule.setContent {
        MotifApp(
            appearance = Appearance(),
            startScreen = startScreen,
            hasTryAgainFailed = false,
            showDeveloperTools = false,
            onIntent = intents::add,
        )
    }
}

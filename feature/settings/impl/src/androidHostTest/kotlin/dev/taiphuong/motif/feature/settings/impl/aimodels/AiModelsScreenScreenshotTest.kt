package dev.taiphuong.motif.feature.settings.impl.aimodels

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val MILLIS_UNTIL_BAR_MOVED = 1_000L

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class AiModelsScreenScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aiModelsLight() = capture(darkTheme = false)

    @Test
    fun aiModelsDark() = capture(darkTheme = true)

    @Test
    @Config(qualifiers = FIVE_CARDS_IN_VIEW)
    fun fiveModelsLight() = capture(darkTheme = false, fiveModels)

    @Test
    @Config(qualifiers = FIVE_CARDS_IN_VIEW)
    fun fiveModelsDark() = capture(darkTheme = true, fiveModels)

    private fun capture(darkTheme: Boolean, state: AiModelsUiState = oneInUseAndOneDownloading) {
        composeRule.mainClock.autoAdvance = false
        composeRule.showAiModels(state, darkTheme)
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
        composeRule.onRoot().captureRoboImage()
    }
}

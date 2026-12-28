package dev.taiphuong.motif.feature.settings.impl.choosemodel

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val MILLIS_UNTIL_BAR_MOVED = 1_000L

private val smallModelDownloading = noModelInstalled.copy(
    models = listOf(
        ModelItem(smallModel, ModelState.Downloading(300_000_000), isPicked = false, isRecommended = true),
        ModelItem(largeModel, ModelState.NotInstalled(), isPicked = false),
    ),
)

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChooseModelSizesScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun width360() {
        composeRule.showChooseModel()

        composeRule.onNodeWithText("Not now").assertIsDisplayed()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    @Config(qualifiers = "w915dp-h412dp-xhdpi")
    fun landscape() {
        composeRule.showChooseModel()

        composeRule.onNodeWithText("Not now").assertIsDisplayed()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun largeFont() {
        RuntimeEnvironment.setFontScale(2f)
        composeRule.showChooseModel()

        composeRule.onNodeWithText("Not now").assertIsDisplayed()
        composeRule.onRoot().captureRoboImage()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xhdpi")
    fun downloading() {
        composeRule.mainClock.autoAdvance = false
        composeRule.showChooseModel(smallModelDownloading, isAnswered = true)
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)

        composeRule.onNodeWithText("Open Motif").assertIsDisplayed()
        composeRule.onRoot().captureRoboImage()
    }
}

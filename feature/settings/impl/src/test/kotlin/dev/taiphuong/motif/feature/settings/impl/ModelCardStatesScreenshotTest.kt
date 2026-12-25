package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.testing.largeModel
import dev.taiphuong.motif.core.testing.smallModel
import dev.taiphuong.motif.domain.generation.DownloadFailure
import dev.taiphuong.motif.domain.generation.ModelInfo
import dev.taiphuong.motif.domain.generation.ModelItem
import dev.taiphuong.motif.domain.generation.ModelState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SAVED_BYTES = 1_900_000_000L
private const val MILLIS_UNTIL_BAR_MOVED = 1_000L

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class ModelCardStatesScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val downloadCards = listOf(
        card(ModelState.NotInstalled()),
        card(ModelState.NotInstalled(SAVED_BYTES)),
        card(ModelState.WaitingForWifi(SAVED_BYTES)),
        card(ModelState.Downloading(SAVED_BYTES)),
    )
    private val fileCards = listOf(
        card(ModelState.Checking),
        card(ModelState.Ready),
        card(ModelState.Ready, model = smallModel, isPicked = true),
        card(ModelState.NotInstalled(), model = largeModel.copy(isSlow = true)),
    )
    private val errorCards = listOf(
        card(ModelState.Failed(DownloadFailure.NoSpace(missingBytes = 1_300_000_000), SAVED_BYTES)),
        card(ModelState.Failed(DownloadFailure.NoAccess, SAVED_BYTES)),
        card(ModelState.Failed(DownloadFailure.CheckFailed, savedBytes = 0)),
        card(ModelState.Failed(DownloadFailure.ServerError, savedBytes = 0)),
    )

    @Test
    fun downloadLight() = capture(downloadCards, darkTheme = false)

    @Test
    fun downloadDark() = capture(downloadCards, darkTheme = true)

    @Test
    fun fileLight() = capture(fileCards, darkTheme = false)

    @Test
    fun fileDark() = capture(fileCards, darkTheme = true)

    @Test
    fun errorLight() = capture(errorCards, darkTheme = false)

    @Test
    fun errorDark() = capture(errorCards, darkTheme = true)

    private fun card(state: ModelState, model: ModelInfo = largeModel, isPicked: Boolean = false) =
        ModelItem(model, state, isPicked)

    private fun capture(cards: List<ModelItem>, darkTheme: Boolean) {
        composeRule.mainClock.autoAdvance = false
        composeRule.showModelCards(cards, darkTheme)
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
        composeRule.onRoot().captureRoboImage()
    }
}

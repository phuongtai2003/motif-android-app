package dev.taiphuong.motif.feature.settings.impl.aimodels.component

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.domain.generation.repository.ModelItem
import dev.taiphuong.motif.feature.settings.impl.aimodels.MILLIS_UNTIL_BAR_MOVED
import dev.taiphuong.motif.feature.settings.impl.aimodels.downloadCards
import dev.taiphuong.motif.feature.settings.impl.aimodels.errorCards
import dev.taiphuong.motif.feature.settings.impl.aimodels.fileCards
import dev.taiphuong.motif.feature.settings.impl.aimodels.showModelCards
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi")
class ModelCardStatesScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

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

    private fun capture(cards: List<ModelItem>, darkTheme: Boolean) {
        composeRule.mainClock.autoAdvance = false
        composeRule.showModelCards(cards, darkTheme)
        composeRule.mainClock.advanceTimeBy(MILLIS_UNTIL_BAR_MOVED)
        composeRule.onRoot().captureRoboImage()
    }
}

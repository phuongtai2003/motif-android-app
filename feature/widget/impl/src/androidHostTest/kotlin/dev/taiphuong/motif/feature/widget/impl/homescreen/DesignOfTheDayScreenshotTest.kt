package dev.taiphuong.motif.feature.widget.impl.homescreen

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xhdpi", fontScale = 2f)
class DesignOfTheDayScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun noDesignSmall() = capture(smallArea)

    @Test
    fun noDesignWide() = capture(wideArea)

    @Test
    fun noDesignLarge() = capture(largeArea)

    private fun capture(area: WidgetArea) {
        composeRule.setContent { NoDesignPicture(area) }
        composeRule.onRoot().captureRoboImage()
    }
}

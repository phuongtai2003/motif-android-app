package dev.taiphuong.motif.core.render.widget

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.render.blocks.BlocksPicture
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class HomeWidgetScreenshotTest(private val picture: BlocksPicture) {
    init {
        val densityName = if (picture.density == 2f) "xhdpi" else "hdpi"
        val orientation = if (picture.widthDp > picture.heightDp) "land" else "port"
        RuntimeEnvironment.setQualifiers("w${picture.widthDp}dp-h${picture.heightDp}dp-$orientation-$densityName")
    }

    @get:Rule
    val composeRule = createComposeRule()

    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun homeWidgets() {
        composeRule.setContent { picture.content(Modifier.drawBehind { drawnFrame.intValue }) }
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()
        composeRule.onRoot().captureRoboImage("src/screenshots/androidHostTest/home_widget.${picture.name}.png")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun pictures(): List<Array<Any>> = homeWidgetPictures.map { arrayOf(it) }
    }
}

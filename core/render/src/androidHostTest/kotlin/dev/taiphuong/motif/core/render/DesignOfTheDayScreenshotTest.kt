package dev.taiphuong.motif.core.render

import androidx.compose.ui.Modifier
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
internal class DesignOfTheDayScreenshotTest(private val picture: BlocksPicture) {
    init {
        val orientation = if (picture.widthDp > picture.heightDp) "land" else "port"
        RuntimeEnvironment.setQualifiers("w${picture.widthDp}dp-h${picture.heightDp}dp-$orientation-xhdpi")
    }

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun designOfTheDay() {
        composeRule.setContent { picture.content(Modifier) }
        composeRule.onRoot().captureRoboImage("src/screenshots/androidHostTest/design_of_the_day.${picture.name}.png")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun pictures(): List<Array<Any>> = designOfTheDayPictures.map { arrayOf(it) }
    }
}

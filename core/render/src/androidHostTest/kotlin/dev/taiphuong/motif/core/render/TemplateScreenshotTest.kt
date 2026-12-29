package dev.taiphuong.motif.core.render

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class TemplateScreenshotTest(private val template: TemplateFile, private val look: TemplateLook) {
    init {
        RuntimeEnvironment.setQualifiers("w${look.widthDp}dp-h${look.heightDp}dp-xhdpi")
        RuntimeEnvironment.setFontScale(look.fontScale)
    }

    @get:Rule
    val composeRule = createComposeRule()

    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun template() {
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                DesignView(
                    recipe = look.recipeOf(template.defaults),
                    highlightedToken = null,
                    modifier = Modifier.drawBehind { drawnFrame.intValue },
                )
            }
        }
        drawSecondFrame()
        composeRule.onRoot()
            .captureRoboImage("src/screenshots/androidHostTest/${look.pictureName(template.id)}.png")
    }

    private fun drawSecondFrame() {
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun looks(): List<Array<Any>> = templateFiles.flatMap { template ->
            TemplateLook.entries.map { arrayOf(template, it) }
        }
    }
}

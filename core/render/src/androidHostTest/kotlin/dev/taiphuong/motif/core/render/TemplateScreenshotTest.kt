package dev.taiphuong.motif.core.render

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.domain.design.Recipe
import dev.taiphuong.motif.domain.design.TokenSpec
import dev.taiphuong.motif.domain.design.TokenValue
import dev.taiphuong.motif.domain.design.readableTextColor
import dev.taiphuong.motif.domain.design.sharedTokens
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

internal enum class Look(val qualifiers: String, val fontScale: Float = 1f) {
    WIDTH_280("w280dp-h653dp-xhdpi"),
    WIDTH_600("w600dp-h840dp-xhdpi"),
    WIDTH_1200("w1200dp-h800dp-xhdpi"),
    LARGE_FONT("w360dp-h740dp-xhdpi", fontScale = 2f),
    SMALLEST_VALUES("w360dp-h740dp-xhdpi"),
    LARGEST_VALUES("w360dp-h740dp-xhdpi"),
}

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class TemplateScreenshotTest(private val template: TemplateFile, private val look: Look) {
    init {
        RuntimeEnvironment.setQualifiers(look.qualifiers)
        RuntimeEnvironment.setFontScale(look.fontScale)
    }

    @get:Rule
    val composeRule = createComposeRule()

    private val drawnFrame = mutableIntStateOf(0)

    @Test
    fun template() {
        val recipe = when (look) {
            Look.SMALLEST_VALUES -> template.defaults.withNumbers { it.min }
            Look.LARGEST_VALUES -> template.defaults.withNumbers { it.max }.withTextReadableOnSurface()
            else -> template.defaults
        }
        composeRule.setContent {
            MotifTheme(darkTheme = false) {
                DesignView(
                    recipe = recipe,
                    highlightedToken = null,
                    modifier = Modifier.drawBehind { drawnFrame.intValue },
                )
            }
        }
        drawSecondFrame()
        composeRule.onRoot()
            .captureRoboImage("src/screenshots/androidHostTest/${template.id}.${look.name.lowercase()}.png")
    }

    private fun drawSecondFrame() {
        composeRule.waitForIdle()
        drawnFrame.intValue++
        composeRule.waitForIdle()
    }

    private fun Recipe.withNumbers(pick: (TokenSpec.Number) -> Int): Recipe = copy(
        tokens = tokens.mapValues { (name, value) ->
            (sharedTokens[name] as? TokenSpec.Number)?.let { TokenValue.Number(pick(it)) } ?: value
        },
    )

    private fun Recipe.withTextReadableOnSurface(): Recipe {
        val surface = tokens.getValue("surface") as TokenValue.Color
        return copy(tokens = tokens + ("text" to TokenValue.Color(readableTextColor(surface.hex))))
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun looks(): List<Array<Any>> = templateFiles.flatMap { template -> Look.entries.map { arrayOf(template, it) } }
    }
}

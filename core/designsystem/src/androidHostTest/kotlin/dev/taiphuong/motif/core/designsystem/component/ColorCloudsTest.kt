package dev.taiphuong.motif.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import dev.taiphuong.motif.core.designsystem.theme.MINIMUM_TEXT_CONTRAST
import dev.taiphuong.motif.core.designsystem.theme.contrastRatio
import dev.taiphuong.motif.core.designsystem.theme.ownDarkSchemes
import dev.taiphuong.motif.core.designsystem.theme.ownLightSchemes
import kotlin.math.abs
import kotlin.test.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val COLOR_TOLERANCE = 0.05f

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w90dp-h200dp-mdpi")
class ColorCloudsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val schemes = ownLightSchemes() + ownDarkSchemes()

    private var shownScheme by mutableStateOf(schemes.values.first())

    @Before
    fun showClouds() {
        composeRule.setContent {
            MaterialTheme(colorScheme = shownScheme) { ColorClouds(Modifier.fillMaxSize()) }
        }
    }

    @Test
    fun `text has at least 4_5 to 1 contrast on every spot of the clouds in every scheme`() {
        schemes.forEach { (name, scheme) ->
            val spots = drawnColors(scheme)

            assertTextIsReadable("$name: onSurface", scheme.onSurface, spots)
            assertTextIsReadable("$name: onSurfaceVariant", scheme.onSurfaceVariant, spots)
        }
    }

    @Test
    fun `the clouds show all three container colors of every scheme`() {
        schemes.forEach { (name, scheme) ->
            val spots = drawnColors(scheme)

            assertColorIsFound("$name: primaryContainer", scheme.primaryContainer, spots)
            assertColorIsFound("$name: secondaryContainer", scheme.secondaryContainer, spots)
            assertColorIsFound("$name: tertiaryContainer", scheme.tertiaryContainer, spots)
        }
    }

    private fun drawnColors(scheme: ColorScheme): List<Color> {
        shownScheme = scheme
        return composeRule.onRoot().captureToImage().toPixelMap().buffer.distinct().map(::Color)
    }

    private fun assertTextIsReadable(textName: String, text: Color, spots: List<Color>) {
        val lowestRatio = spots.minOf { contrastRatio(text, it) }
        assertTrue(lowestRatio >= MINIMUM_TEXT_CONTRAST, "$textName has a contrast of $lowestRatio to 1")
    }

    private fun assertColorIsFound(colorName: String, color: Color, spots: List<Color>) {
        assertTrue(spots.any { it.isCloseTo(color) }, "$colorName is not in the clouds")
    }

    private fun Color.isCloseTo(other: Color): Boolean =
        maxOf(abs(red - other.red), abs(green - other.green), abs(blue - other.blue)) <= COLOR_TOLERANCE
}

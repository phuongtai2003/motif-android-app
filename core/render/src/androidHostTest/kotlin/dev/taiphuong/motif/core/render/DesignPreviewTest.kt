package dev.taiphuong.motif.core.render

import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.templates.ctaButton01PreviewRecipe
import kotlin.test.assertContentEquals
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class DesignPreviewTest {
    @get:Rule
    val composeRule = createComposeRule()

    private var showsExpectedFrame by mutableStateOf(false)
    private var fontScale by mutableFloatStateOf(1f)

    @Test
    fun `a preview 180 dp wide is 4 to 5 and shows the design laid out at 360 x 450 dp`() {
        showPreview(width = 180.dp)

        assertPreviewSize(width = 180.dp, height = 225.dp)
        assertPreviewLooksAsExpected()
    }

    @Test
    fun `a preview 300 dp wide is 4 to 5 and shows the design laid out at 360 x 450 dp`() {
        showPreview(width = 300.dp)

        assertPreviewSize(width = 300.dp, height = 375.dp)
        assertPreviewLooksAsExpected()
    }

    @Test
    fun `a font size of 200 percent does not change a preview`() {
        showPreview(width = 180.dp, fontScale = 2f)

        assertPreviewLooksAsExpected()
    }

    @Test
    fun `a preview has no click action and no text for a screen reader`() {
        showPreview(width = 180.dp)

        composeRule.onAllNodes(hasClickAction()).assertCountEquals(0)
        composeRule.onAllNodes(hasText).assertCountEquals(0)
        composeRule.onAllNodes(hasContentDescription).assertCountEquals(0)
    }

    @Test
    fun `a preview of another size keeps the ratio of that size`() {
        composeRule.setContent {
            DesignPreview(
                ctaButton01PreviewRecipe,
                Modifier.width(180.dp).testTag("preview"),
                size = DpSize(360.dp, 380.dp),
            )
        }

        assertPreviewSize(width = 180.dp, height = 190.dp)
    }

    @Test
    fun `a live design fills its place, takes touches and ignores the font size of the phone`() {
        composeRule.setContent {
            WithFontScale(fontScale) {
                LiveDesign(
                    ctaButton01PreviewRecipe,
                    size = DpSize(360.dp, 450.dp),
                    modifier = Modifier.size(300.dp, 200.dp).testTag("preview"),
                )
            }
        }

        assertPreviewSize(width = 300.dp, height = 200.dp)
        assertTrue(composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes().isNotEmpty())
        val pixels = pixelsOf("preview")
        fontScale = 2f
        assertContentEquals(pixels, pixelsOf("preview"))
    }

    private val hasText = SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)
    private val hasContentDescription = SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription)

    private fun showPreview(width: Dp, fontScale: Float = 1f) = composeRule.setContent {
        if (showsExpectedFrame) {
            DesignFrame(
                recipe = ctaButton01PreviewRecipe,
                width = 360.dp,
                height = 450.dp,
                highlightedToken = null,
                modifier = Modifier.width(width).aspectRatio(360f / 450f).testTag("expected"),
            )
        } else {
            WithFontScale(fontScale) {
                DesignPreview(ctaButton01PreviewRecipe, Modifier.width(width).testTag("preview"))
            }
        }
    }

    @Composable
    private fun WithFontScale(fontScale: Float, content: @Composable () -> Unit) {
        val density = Density(LocalDensity.current.density, fontScale)
        CompositionLocalProvider(LocalDensity provides density, content = content)
    }

    private fun assertPreviewSize(width: Dp, height: Dp) {
        composeRule.onNodeWithTag("preview").assertWidthIsEqualTo(width).assertHeightIsEqualTo(height)
    }

    private fun assertPreviewLooksAsExpected() {
        val previewPixels = pixelsOf("preview")
        showsExpectedFrame = true
        assertContentEquals(pixelsOf("expected"), previewPixels)
    }

    private fun pixelsOf(tag: String): IntArray {
        val image = composeRule.onNodeWithTag(tag).captureToImage()
        return IntArray(image.width * image.height).also(image::readPixels)
    }
}

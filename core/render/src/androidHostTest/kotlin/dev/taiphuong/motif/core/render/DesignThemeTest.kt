package dev.taiphuong.motif.core.render

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import kotlin.test.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h740dp-xhdpi")
internal class DesignThemeTest(private val template: TemplateFile) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `a design looks the same inside and outside the app theme`() {
        var inTheme by mutableStateOf(false)
        composeRule.setContent {
            if (inTheme) MotifTheme(darkTheme = true) { Design() } else Design()
        }
        val outside = picture()
        inTheme = true
        val inside = picture()

        assertTrue(outside.hasSeveralColors(), "Nothing was drawn.")
        assertTrue(outside.sameAs(inside), "The app theme changes the design.")
    }

    @Composable
    private fun Design() = DesignView(template.defaults, highlightedToken = null)

    private fun picture(): Bitmap = composeRule.onRoot().captureToImage().asAndroidBitmap()

    private fun Bitmap.hasSeveralColors(): Boolean {
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        return pixels.distinct().size > 2
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun templates(): List<TemplateFile> = templateFiles
    }
}

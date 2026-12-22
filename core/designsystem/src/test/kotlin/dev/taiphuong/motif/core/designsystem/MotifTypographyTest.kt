package dev.taiphuong.motif.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MotifTypographyTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the app theme uses the app typography`() {
        lateinit var typography: Typography
        composeRule.setContent {
            MotifTheme { typography = MaterialTheme.typography }
        }
        composeRule.waitForIdle()

        assertEquals(MotifTypography, typography)
    }

    @Test
    fun `every style uses the app font and keeps the Material size and line height`() {
        val materialStyles = Typography().styles()

        MotifTypography.styles().forEach { (name, style) ->
            val material = materialStyles.getValue(name)
            assertEquals(GoogleSansFlex, style.fontFamily, name)
            assertEquals(material.fontSize, style.fontSize, name)
            assertEquals(material.lineHeight, style.lineHeight, name)
        }
    }

    @Test
    fun `the app font is drawn and each weight has its own width`() {
        lateinit var measurer: TextMeasurer
        composeRule.setContent { measurer = rememberTextMeasurer() }
        composeRule.waitForIdle()

        val systemWidth = measurer.width(FontFamily.Default, FontWeight.Normal)
        val widths = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
            .map { measurer.width(GoogleSansFlex, it) }

        assertNotEquals(systemWidth, widths.first(), "The font file is not used.")
        assertEquals(widths.distinct(), widths, "The weight axis is not applied.")
    }

    private fun TextMeasurer.width(family: FontFamily, weight: FontWeight): Int = measure(
        text = "Google Sans Flex sets the text of every screen",
        style = TextStyle(fontFamily = family, fontWeight = weight, fontSize = 100.sp),
        softWrap = false,
    ).size.width

    private fun Typography.styles(): Map<String, TextStyle> = mapOf(
        "displayLarge" to displayLarge,
        "displayMedium" to displayMedium,
        "displaySmall" to displaySmall,
        "headlineLarge" to headlineLarge,
        "headlineMedium" to headlineMedium,
        "headlineSmall" to headlineSmall,
        "titleLarge" to titleLarge,
        "titleMedium" to titleMedium,
        "titleSmall" to titleSmall,
        "bodyLarge" to bodyLarge,
        "bodyMedium" to bodyMedium,
        "bodySmall" to bodySmall,
        "labelLarge" to labelLarge,
        "labelMedium" to labelMedium,
        "labelSmall" to labelSmall,
    )
}

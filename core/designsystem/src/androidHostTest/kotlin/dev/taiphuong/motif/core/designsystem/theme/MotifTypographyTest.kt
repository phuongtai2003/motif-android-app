package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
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
    private val roundedStyles = setOf(
        "headlineMediumEmphasized",
        "titleLargeEmphasized",
        "titleMediumEmphasized",
        "titleSmallEmphasized",
    )

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `the app theme uses the app typography`() {
        lateinit var themeTypography: Typography
        val typography = valueOf {
            MotifTheme { themeTypography = MaterialTheme.typography }
            motifTypography()
        }

        assertEquals(typography, themeTypography)
    }

    @Test
    fun `every style keeps the Material size, line height and weight`() {
        val materialStyles = Typography(fontFamily = FontFamily.Default).styles()

        valueOf { motifTypography() }.styles().forEach { (name, style) ->
            val material = materialStyles.getValue(name)
            assertEquals(material.fontSize, style.fontSize, name)
            assertEquals(material.lineHeight, style.lineHeight, name)
            assertEquals(material.fontWeight, style.fontWeight, name)
        }
    }

    @Test
    fun `the four emphasized titles use the rounded app font`() {
        val (typography, rounded) = valueOf { motifTypography() to googleSansFlexRounded() }
        val styles = typography.styles()

        roundedStyles.forEach { name ->
            assertEquals(rounded, styles.getValue(name).fontFamily, name)
        }
    }

    @Test
    fun `every other style uses the plain app font`() {
        val (typography, plain) = valueOf { motifTypography() to googleSansFlex() }
        val otherStyles = typography.styles() - roundedStyles

        otherStyles.forEach { (name, style) ->
            assertEquals(plain, style.fontFamily, name)
        }
    }

    @Test
    fun `the app font is drawn and each weight has its own width`() {
        val (measurer, plain) = valueOf { rememberTextMeasurer() to googleSansFlex() }

        val systemWidth = measurer.width(FontFamily.Default, FontWeight.Normal)
        val widths = listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold)
            .map { measurer.width(plain, it) }

        assertNotEquals(systemWidth, widths.first(), "The font file is not used.")
        assertEquals(widths.distinct(), widths, "The weight axis is not applied.")
    }

    private fun <T> valueOf(composable: @Composable () -> T): T {
        val values = mutableListOf<T>()
        composeRule.setContent { values += composable() }
        composeRule.waitForIdle()
        return values.last()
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
        "displayLargeEmphasized" to displayLargeEmphasized,
        "displayMediumEmphasized" to displayMediumEmphasized,
        "displaySmallEmphasized" to displaySmallEmphasized,
        "headlineLargeEmphasized" to headlineLargeEmphasized,
        "headlineMediumEmphasized" to headlineMediumEmphasized,
        "headlineSmallEmphasized" to headlineSmallEmphasized,
        "titleLargeEmphasized" to titleLargeEmphasized,
        "titleMediumEmphasized" to titleMediumEmphasized,
        "titleSmallEmphasized" to titleSmallEmphasized,
        "bodyLargeEmphasized" to bodyLargeEmphasized,
        "bodyMediumEmphasized" to bodyMediumEmphasized,
        "bodySmallEmphasized" to bodySmallEmphasized,
        "labelLargeEmphasized" to labelLargeEmphasized,
        "labelMediumEmphasized" to labelMediumEmphasized,
        "labelSmallEmphasized" to labelSmallEmphasized,
    )
}

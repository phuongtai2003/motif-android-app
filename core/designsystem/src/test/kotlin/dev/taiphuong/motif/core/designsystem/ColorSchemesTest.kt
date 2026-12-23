package dev.taiphuong.motif.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import dev.taiphuong.motif.core.model.ColorTheme
import kotlin.reflect.KProperty1
import kotlin.test.assertTrue
import org.junit.Test

private const val MINIMUM_TEXT_CONTRAST = 4.5f

private typealias ColorRole = KProperty1<ColorScheme, Color>

class ColorSchemesTest {
    private val surfaceRoles: List<ColorRole> = listOf(
        ColorScheme::background,
        ColorScheme::surface,
        ColorScheme::surfaceVariant,
        ColorScheme::surfaceBright,
        ColorScheme::surfaceDim,
        ColorScheme::surfaceContainer,
        ColorScheme::surfaceContainerHigh,
        ColorScheme::surfaceContainerHighest,
        ColorScheme::surfaceContainerLow,
        ColorScheme::surfaceContainerLowest,
    )

    private val backgroundsByTextRole: Map<ColorRole, List<ColorRole>> = mapOf(
        ColorScheme::onPrimary to listOf(ColorScheme::primary),
        ColorScheme::onPrimaryContainer to listOf(ColorScheme::primaryContainer),
        ColorScheme::onSecondary to listOf(ColorScheme::secondary),
        ColorScheme::onSecondaryContainer to listOf(ColorScheme::secondaryContainer),
        ColorScheme::onTertiary to listOf(ColorScheme::tertiary),
        ColorScheme::onTertiaryContainer to listOf(ColorScheme::tertiaryContainer),
        ColorScheme::onError to listOf(ColorScheme::error),
        ColorScheme::onErrorContainer to listOf(ColorScheme::errorContainer),
        ColorScheme::onBackground to listOf(ColorScheme::background),
        ColorScheme::onSurface to surfaceRoles,
        ColorScheme::onSurfaceVariant to surfaceRoles,
        ColorScheme::inverseOnSurface to listOf(ColorScheme::inverseSurface),
        ColorScheme::inversePrimary to listOf(ColorScheme::inverseSurface),
        ColorScheme::onPrimaryFixed to listOf(ColorScheme::primaryFixed, ColorScheme::primaryFixedDim),
        ColorScheme::onPrimaryFixedVariant to listOf(ColorScheme::primaryFixed, ColorScheme::primaryFixedDim),
        ColorScheme::onSecondaryFixed to listOf(ColorScheme::secondaryFixed, ColorScheme::secondaryFixedDim),
        ColorScheme::onSecondaryFixedVariant to listOf(ColorScheme::secondaryFixed, ColorScheme::secondaryFixedDim),
        ColorScheme::onTertiaryFixed to listOf(ColorScheme::tertiaryFixed, ColorScheme::tertiaryFixedDim),
        ColorScheme::onTertiaryFixedVariant to listOf(ColorScheme::tertiaryFixed, ColorScheme::tertiaryFixedDim),
        ColorScheme::primary to listOf(ColorScheme::background, ColorScheme::surfaceContainer),
        ColorScheme::error to listOf(ColorScheme::surfaceContainer),
    )

    @Test
    fun `text has at least 4_5 to 1 contrast in every light scheme`() {
        ColorTheme.entries.forEach { theme ->
            assertTextIsReadable("$theme light", theme.lightScheme())
        }
    }

    @Test
    fun `text has at least 4_5 to 1 contrast in every dark scheme`() {
        ColorTheme.entries.forEach { theme ->
            assertTextIsReadable("$theme dark", theme.darkScheme())
        }
    }

    private fun assertTextIsReadable(schemeName: String, scheme: ColorScheme) {
        backgroundsByTextRole.forEach { (text, backgrounds) ->
            backgrounds.forEach { background ->
                val ratio = contrastRatio(text.get(scheme), background.get(scheme))
                assertTrue(
                    ratio >= MINIMUM_TEXT_CONTRAST,
                    "$schemeName: ${text.name} on ${background.name} has a contrast of $ratio to 1",
                )
            }
        }
    }

    private fun contrastRatio(first: Color, second: Color): Float {
        val lighter = maxOf(first.luminance(), second.luminance())
        val darker = minOf(first.luminance(), second.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}

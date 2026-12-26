package dev.taiphuong.motif.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.reflect.KProperty1
import kotlin.test.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

private typealias ColorRole = KProperty1<ColorScheme, Color>

@RunWith(RobolectricTestRunner::class)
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
        ownLightSchemes(RuntimeEnvironment.getApplication()).forEach(::assertTextIsReadable)
    }

    @Test
    fun `text has at least 4_5 to 1 contrast in every dark scheme`() {
        ownDarkSchemes(RuntimeEnvironment.getApplication()).forEach(::assertTextIsReadable)
    }

    @Test
    fun `the outline of a selected cell has at least 3 to 1 contrast to its card in every scheme`() {
        val context = RuntimeEnvironment.getApplication()

        (ownLightSchemes(context) + ownDarkSchemes(context)).forEach { (schemeName, scheme) ->
            val ratio = contrastRatio(scheme.primary, scheme.surfaceContainerLowest)
            assertTrue(ratio >= MINIMUM_OUTLINE_CONTRAST, "$schemeName: the outline has a contrast of $ratio to 1")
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
}

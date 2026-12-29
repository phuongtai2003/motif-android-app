package dev.taiphuong.motif.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import dev.taiphuong.motif.core.designsystem.Res
import dev.taiphuong.motif.core.designsystem.google_sans_flex
import org.jetbrains.compose.resources.Font

private const val DEFAULT_OPTICAL_SIZE = 18f

@Composable
internal fun googleSansFlex(): FontFamily = flexFamily(roundness = 0f)

@Composable
internal fun googleSansFlexRounded(): FontFamily = flexFamily(roundness = 100f)

@Composable
internal fun motifTypography(): Typography {
    val plain = googleSansFlex()
    val rounded = googleSansFlexRounded()
    return remember(plain, rounded) {
        val typography = Typography(fontFamily = plain)
        typography.copy(
            headlineMediumEmphasized = typography.headlineMediumEmphasized.copy(fontFamily = rounded),
            titleLargeEmphasized = typography.titleLargeEmphasized.copy(fontFamily = rounded),
            titleMediumEmphasized = typography.titleMediumEmphasized.copy(fontFamily = rounded),
            titleSmallEmphasized = typography.titleSmallEmphasized.copy(fontFamily = rounded),
        )
    }
}

@Composable
private fun flexFamily(roundness: Float) = FontFamily(
    flexFont(FontWeight.Normal, roundness),
    flexFont(FontWeight.Medium, roundness),
    flexFont(FontWeight.SemiBold, roundness),
    flexFont(FontWeight.Bold, roundness),
)

@Composable
private fun flexFont(weight: FontWeight, roundness: Float) = Font(
    resource = Res.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("ROND", roundness),
        FontVariation.Setting("opsz", DEFAULT_OPTICAL_SIZE),
    ),
)

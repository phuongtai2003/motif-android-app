package dev.taiphuong.motif.core.designsystem

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

internal val GoogleSansFlex = flexFamily(roundness = 0f)

internal val GoogleSansFlexRounded = flexFamily(roundness = 100f)

private val PlainTypography = Typography(fontFamily = GoogleSansFlex)

internal val MotifTypography = PlainTypography.copy(
    headlineMediumEmphasized = PlainTypography.headlineMediumEmphasized.copy(fontFamily = GoogleSansFlexRounded),
    titleLargeEmphasized = PlainTypography.titleLargeEmphasized.copy(fontFamily = GoogleSansFlexRounded),
    titleMediumEmphasized = PlainTypography.titleMediumEmphasized.copy(fontFamily = GoogleSansFlexRounded),
    titleSmallEmphasized = PlainTypography.titleSmallEmphasized.copy(fontFamily = GoogleSansFlexRounded),
)

private fun flexFamily(roundness: Float) = FontFamily(
    flexFont(FontWeight.Normal, roundness),
    flexFont(FontWeight.Medium, roundness),
    flexFont(FontWeight.SemiBold, roundness),
    flexFont(FontWeight.Bold, roundness),
)

private fun flexFont(weight: FontWeight, roundness: Float) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(
        FontVariation.weight(weight.weight),
        FontVariation.Setting("ROND", roundness),
    ),
)

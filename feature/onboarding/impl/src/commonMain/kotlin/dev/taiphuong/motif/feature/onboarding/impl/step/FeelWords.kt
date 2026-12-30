package dev.taiphuong.motif.feature.onboarding.impl.step

import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_airy
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_balanced
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_calm
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_compact
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_density
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_energetic
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_energy
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_rather_airy
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_rather_calm
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_rather_compact
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_rather_energetic
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_rather_sharp
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_rather_soft
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_sharp
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_sharpness
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_soft
import org.jetbrains.compose.resources.StringResource

private const val VERY_LOW = 0.2f
private const val RATHER_LOW = 0.4f
private const val RATHER_HIGH = 0.6f
private const val VERY_HIGH = 0.8f

internal data class FeelWords(
    val name: StringResource,
    val low: StringResource,
    val ratherLow: StringResource,
    val ratherHigh: StringResource,
    val high: StringResource,
) {
    fun wordFor(value: Float): StringResource = when {
        value < VERY_LOW -> low
        value < RATHER_LOW -> ratherLow
        value <= RATHER_HIGH -> Res.string.onboarding_balanced
        value <= VERY_HIGH -> ratherHigh
        else -> high
    }
}

internal val energyWords = FeelWords(
    name = Res.string.onboarding_energy,
    low = Res.string.onboarding_calm,
    ratherLow = Res.string.onboarding_rather_calm,
    ratherHigh = Res.string.onboarding_rather_energetic,
    high = Res.string.onboarding_energetic,
)

internal val sharpnessWords = FeelWords(
    name = Res.string.onboarding_sharpness,
    low = Res.string.onboarding_soft,
    ratherLow = Res.string.onboarding_rather_soft,
    ratherHigh = Res.string.onboarding_rather_sharp,
    high = Res.string.onboarding_sharp,
)

internal val densityWords = FeelWords(
    name = Res.string.onboarding_density,
    low = Res.string.onboarding_airy,
    ratherLow = Res.string.onboarding_rather_airy,
    ratherHigh = Res.string.onboarding_rather_compact,
    high = Res.string.onboarding_compact,
)

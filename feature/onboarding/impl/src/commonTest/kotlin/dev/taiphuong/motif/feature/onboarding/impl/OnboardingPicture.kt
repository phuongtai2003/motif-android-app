package dev.taiphuong.motif.feature.onboarding.impl

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.domain.taste.rule.sampleDesign
import dev.taiphuong.motif.domain.taste.rule.welcomeDesign

private val glassmorphism = Tag(TagKind.STYLE, "glassmorphism")
private val pastel = Tag(TagKind.TONE, "pastel")

private val picksByStep = mapOf(
    OnboardingStep.THEMES to Picks(listOf(music, travel)),
    OnboardingStep.STYLES to Picks(listOf(music, travel, glassmorphism)),
    OnboardingStep.TONES to Picks(listOf(music, travel, glassmorphism, warm, cool, pastel)),
)

internal fun stateOf(step: OnboardingStep): OnboardingUiState {
    val picks = picksByStep[step] ?: Picks(listOf(music, travel, glassmorphism, cool, pastel))
    val feel = Feel(energy = 0.75f, sharpness = 0.2f)
    return OnboardingUiState(
        step = step,
        options = pictureMaterial.tasteOptions(),
        picks = picks,
        feel = feel,
        welcomeDesign = welcomeDesign(pictureMaterial),
        sample = sampleDesign(pictureMaterial, picks, feel),
        styleSamples = pictureMaterial.styleSamples(picks, feel),
    )
}

@Composable
internal fun OnboardingPicture(
    state: OnboardingUiState,
    darkTheme: Boolean = false,
    onIntent: (OnboardingIntent) -> Unit = {},
) {
    MotifTheme(darkTheme = darkTheme) {
        OnboardingContent(state, remember { SnackbarHostState() }, onIntent)
    }
}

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
import dev.taiphuong.motif.domain.taste.model.Tastes
import dev.taiphuong.motif.domain.taste.rule.planTaste
import dev.taiphuong.motif.domain.taste.rule.sampleDesign
import dev.taiphuong.motif.domain.taste.rule.tastePairs
import dev.taiphuong.motif.domain.taste.rule.welcomeDesign
import kotlin.random.Random

private val glassmorphism = Tag(TagKind.STYLE, "glassmorphism")
private val pastel = Tag(TagKind.TONE, "pastel")

private const val SEED = 7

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
        round = if (step == OnboardingStep.THIS_OR_THAT) roundFor(picks, feel) else null,
        tasteDesigns = if (step == OnboardingStep.YOUR_TASTE) designsFor(picks, feel) else emptyList(),
    )
}

private fun roundFor(picks: Picks, feel: Feel) =
    ThisOrThatRound(tastePairs(pictureMaterial, picks, feel, Random(SEED)))

private fun designsFor(picks: Picks, feel: Feel) =
    planTaste(pictureMaterial, picks, Tastes(feel = feel), Random(SEED))

internal fun OnboardingUiState.withMarkedAnswer(): OnboardingUiState =
    copy(round = round?.run { copy(answers = listOf(currentPair.first.answer), isShowingAnswer = true) })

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

package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import kotlin.math.sign

private val SlideDistance = 48.dp

@Composable
internal fun StepChange(
    step: OnboardingStep,
    modifier: Modifier = Modifier,
    contentKey: (OnboardingStep) -> Any = { it },
    content: @Composable (OnboardingStep) -> Unit,
) {
    val slideDistance = with(LocalDensity.current) { SlideDistance.roundToPx() }
    val slideMotion = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val fadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedContent(
        targetState = step,
        modifier = modifier,
        transitionSpec = { slideAndFade(slideDistance, slideMotion, fadeMotion) },
        contentKey = contentKey,
        label = "Step",
    ) { shownStep ->
        content(shownStep)
    }
}

private fun AnimatedContentTransitionScope<OnboardingStep>.slideAndFade(
    slideDistance: Int,
    slideMotion: FiniteAnimationSpec<IntOffset>,
    fadeMotion: FiniteAnimationSpec<Float>,
): ContentTransform {
    val direction = if (targetState > initialState) SlideDirection.Start else SlideDirection.End
    val enter = slideIntoContainer(direction, slideMotion) { it.sign * slideDistance } + fadeIn(fadeMotion)
    val exit = slideOutOfContainer(direction, slideMotion) { it.sign * slideDistance } + fadeOut(fadeMotion)
    return enter togetherWith exit using SizeTransform(clip = false)
}

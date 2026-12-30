package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalViewConfiguration
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import kotlinx.coroutines.delay

@Composable
internal fun <Tap> withoutDoubleTaps(step: OnboardingStep, onTap: (Tap) -> Unit): (Tap) -> Unit {
    val doubleTapMillis = LocalViewConfiguration.current.doubleTapTimeoutMillis
    var stepThatTakesTaps by remember { mutableStateOf(step) }
    LaunchedEffect(step) {
        delay(doubleTapMillis)
        stepThatTakesTaps = step
    }
    return { tap -> if (step == stepThatTakesTaps) onTap(tap) }
}

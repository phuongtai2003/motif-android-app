package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.slider.EdgeSafeSlider
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.Feel
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.ScreenPadding
import dev.taiphuong.motif.feature.onboarding.impl.component.StepTitle
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_feel_hint
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_feel_title
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private const val SLIDER_STEPS = 100
private const val SMALLEST_HOP = 0.8f
private val HopStickerSize = 32.dp
private val RoomBesideSlider = 8.dp

@Composable
internal fun FeelStep(feel: Feel, sample: Recipe?, onFeelChange: (Feel) -> Unit, onFeelKept: () -> Unit) {
    val hopScale = remember { Animatable(1f) }
    val hopScope = rememberCoroutineScope()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        StepTitle(
            title = stringResource(Res.string.onboarding_feel_title),
            help = stringResource(Res.string.onboarding_feel_hint),
            modifier = Modifier.padding(vertical = 8.dp),
        )
        FeelSlider(
            words = energyWords,
            value = feel.energy,
            onValueChange = { onFeelChange(feel.copy(energy = it)) },
            onValueKept = {
                onFeelKept()
                if (sample != null) hopScope.launch { hopScale.hop(sample.toDesignTokens().press) }
            },
            sticker = { HopSticker(hopScale.value) },
        )
        FeelSlider(sharpnessWords, feel.sharpness, { onFeelChange(feel.copy(sharpness = it)) }, onFeelKept)
        FeelSlider(densityWords, feel.density, { onFeelChange(feel.copy(density = it)) }, onFeelKept)
    }
}

private suspend fun Animatable<Float, *>.hop(press: FiniteAnimationSpec<Float>) {
    animateTo(SMALLEST_HOP, press)
    animateTo(1f, press)
}

@Composable
private fun HopSticker(scale: Float) {
    Sticker(
        shape = StickerShape.BURST,
        color = MaterialTheme.colorScheme.tertiary,
        modifier = Modifier.size(HopStickerSize).graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
    )
}

@Composable
private fun FeelSlider(
    words: FeelWords,
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueKept: () -> Unit,
    sticker: @Composable () -> Unit = {},
) {
    val name = stringResource(words.name)
    val spokenValue = stringResource(words.wordFor(value))
    Column(Modifier.padding(horizontal = RoomBesideSlider)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = HopStickerSize).clearAndSetSemantics { },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(words.low), style = MaterialTheme.typography.labelLarge)
            sticker()
            Text(stringResource(words.high), style = MaterialTheme.typography.labelLarge)
        }
        EdgeSafeSlider(
            value = (value * SLIDER_STEPS).roundToInt(),
            range = 0..SLIDER_STEPS,
            onValueChange = { onValueChange(it / SLIDER_STEPS.toFloat()) },
            modifier = Modifier.semantics {
                contentDescription = name
                stateDescription = spokenValue
            },
            onValueChangeFinished = onValueKept,
        )
    }
}

package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.pick.PickButton
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.domain.taste.model.FeelChange
import dev.taiphuong.motif.domain.taste.model.PairAnswer
import dev.taiphuong.motif.domain.taste.model.PairSide
import dev.taiphuong.motif.domain.taste.model.TastePair
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.ThisOrThatRound
import dev.taiphuong.motif.feature.onboarding.impl.component.ScreenPadding
import dev.taiphuong.motif.feature.onboarding.impl.component.StepTitle
import dev.taiphuong.motif.feature.onboarding.impl.component.displayName
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_less_space
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_more_space
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_pair
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_pair_title
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_sharper_corners
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_softer_corners
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val PREVIEW_RATIO = 4f / 5f
private val LargestCard = 320.dp
private val SmallestCard = 120.dp
private val PairGap = 8.dp
private val RoomForName = 44.dp

@Composable
internal fun ThisOrThatStep(round: ThisOrThatRound, onAnswer: (PairSide) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        StepTitle(
            title = stringResource(Res.string.onboarding_pair_title),
            help = stringResource(
                Res.string.onboarding_pair,
                (round.currentIndex + 1).withPhoneDigits(),
                round.pairs.size.withPhoneDigits(),
            ),
            modifier = Modifier.padding(vertical = 8.dp),
        )
        BoxWithConstraints(Modifier.weight(1f)) {
            val widthForHeight = (maxHeight - RoomForName - ScreenPadding) * PREVIEW_RATIO
            val cardWidth = minOf((maxWidth - PairGap) / 2, widthForHeight, LargestCard).coerceAtLeast(SmallestCard)
            Crossfade(
                targetState = round.currentPair,
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                label = "Pair",
            ) { pair ->
                PairCards(pair, round.shownAnswer, cardWidth, onAnswer)
            }
        }
    }
}

@Composable
private fun PairCards(pair: TastePair, shownAnswer: PairAnswer?, cardWidth: Dp, onAnswer: (PairSide) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = ScreenPadding),
        horizontalArrangement = Arrangement.spacedBy(PairGap, Alignment.CenterHorizontally),
    ) {
        listOf(pair.first, pair.second).forEach { side ->
            PickButton(
                name = stringResource(side.answer.displayName),
                isPicked = side.answer == shownAnswer,
                onClick = { onAnswer(side) },
                modifier = Modifier.width(cardWidth),
            ) {
                DesignPreview(side.recipe, Modifier.clip(MaterialTheme.shapes.medium))
            }
        }
    }
}

private val PairAnswer.displayName: StringResource
    get() = when (this) {
        is PairAnswer.OfTag -> tag.displayName
        is PairAnswer.OfFeel -> change.displayName
    }

private val FeelChange.displayName: StringResource
    get() = when (this) {
        FeelChange.SOFTER_CORNERS -> Res.string.onboarding_softer_corners
        FeelChange.SHARPER_CORNERS -> Res.string.onboarding_sharper_corners
        FeelChange.MORE_SPACE -> Res.string.onboarding_more_space
        FeelChange.LESS_SPACE -> Res.string.onboarding_less_space
    }

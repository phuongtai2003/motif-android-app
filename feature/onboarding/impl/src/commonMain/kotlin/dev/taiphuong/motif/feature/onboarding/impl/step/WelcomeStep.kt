package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.core.designsystem.component.TitleBadge
import dev.taiphuong.motif.core.designsystem.text.focusedHeading
import dev.taiphuong.motif.core.render.LiveDesign
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.ContentMaxWidth
import dev.taiphuong.motif.feature.onboarding.impl.component.HalvesGap
import dev.taiphuong.motif.feature.onboarding.impl.component.ScaffoldWithClouds
import dev.taiphuong.motif.feature.onboarding.impl.component.ScreenPadding
import dev.taiphuong.motif.feature.onboarding.impl.component.StepWindow
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_skip
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_start
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_welcome_play
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_welcome_privacy
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_welcome_title
import org.jetbrains.compose.resources.stringResource

private const val PLAYER_PART_OF_HEIGHT = 0.42f
private val PlayerSize = DpSize(360.dp, 450.dp)
private val TitleMaxWidth = 320.dp
private val RoomForTilt = 8.dp

@Composable
internal fun WelcomeStep(
    player: Recipe?,
    window: StepWindow,
    isEnabled: Boolean,
    snackbarHostState: SnackbarHostState,
    onStart: () -> Unit,
    onSkip: () -> Unit,
) {
    ScaffoldWithClouds(snackbarHostState) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding).padding(ScreenPadding)
        val playerHeight = (window.height * PLAYER_PART_OF_HEIGHT).coerceIn(200.dp, 400.dp)
        if (window.showsHalves) {
            Row(
                modifier = modifier.wrapContentWidth().widthIn(max = ContentMaxWidth),
                horizontalArrangement = Arrangement.spacedBy(HalvesGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    PlayerCard(player, playerHeight)
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    WelcomeTexts()
                    WelcomeButtons(isEnabled, onStart, onSkip, Modifier.padding(top = 24.dp))
                }
            }
        } else {
            Column(modifier) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
                ) {
                    PlayerCard(player, playerHeight)
                    WelcomeTexts()
                }
                WelcomeButtons(isEnabled, onStart, onSkip, Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
private fun PlayerCard(player: Recipe?, height: Dp) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .heightIn(max = height)
                    .aspectRatio(PlayerSize.width / PlayerSize.height)
                    .clip(MaterialTheme.shapes.large),
            ) {
                if (player != null) LiveDesign(player, PlayerSize, Modifier.fillMaxSize())
            }
            Text(
                text = stringResource(Res.string.onboarding_welcome_play),
                style = MaterialTheme.typography.titleSmallEmphasized,
            )
        }
    }
}

@Composable
private fun WelcomeTexts() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = RoomForTilt),
    ) {
        TitleBadge(
            text = stringResource(Res.string.onboarding_welcome_title),
            modifier = Modifier.widthIn(max = TitleMaxWidth).focusedHeading(),
        )
        Text(
            text = stringResource(Res.string.onboarding_welcome_privacy),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun WelcomeButtons(isEnabled: Boolean, onStart: () -> Unit, onSkip: () -> Unit, modifier: Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        MainButton(onClick = onStart, modifier = Modifier.fillMaxWidth(), enabled = isEnabled) {
            Text(stringResource(Res.string.onboarding_start))
        }
        QuietButton(onClick = onSkip, enabled = isEnabled) {
            Text(stringResource(Res.string.onboarding_skip))
        }
    }
}

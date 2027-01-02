package dev.taiphuong.motif.feature.onboarding.impl.tastes.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.QuietButton
import dev.taiphuong.motif.core.designsystem.button.SoftButton
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_fill_again
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_fill_again_hint
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_reset_everything
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_start_over
import dev.taiphuong.motif.feature.onboarding.impl.tastes.TasteQuestion
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TasteButtons(onAsk: (TasteQuestion) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FillAgainButton { onAsk(TasteQuestion.FILL_AGAIN) }
        OutlinedButton(onClick = { onAsk(TasteQuestion.START_OVER) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.onboarding_start_over))
        }
        QuietButton(
            onClick = { onAsk(TasteQuestion.RESET) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Text(text = stringResource(Res.string.onboarding_reset_everything), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun FillAgainButton(onClick: () -> Unit) {
    SoftButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = stringResource(Res.string.onboarding_fill_again), textAlign = TextAlign.Center)
            Text(
                text = stringResource(Res.string.onboarding_fill_again_hint),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

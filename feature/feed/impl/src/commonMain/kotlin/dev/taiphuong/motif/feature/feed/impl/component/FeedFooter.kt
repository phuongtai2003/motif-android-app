package dev.taiphuong.motif.feature.feed.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.MotifLoadingIndicator
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.feature.feed.impl.MixState
import dev.taiphuong.motif.feature.feed.impl.Res
import dev.taiphuong.motif.feature.feed.impl.feed_mix
import dev.taiphuong.motif.feature.feed.impl.feed_mix_failed
import dev.taiphuong.motif.feature.feed.impl.feed_mix_ready
import dev.taiphuong.motif.feature.feed.impl.feed_mix_retry
import dev.taiphuong.motif.feature.feed.impl.feed_mix_working
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val MinimumFooterHeight = 112.dp
private val LoadingIndicatorWait = 300.milliseconds

@Composable
internal fun FeedFooter(mix: MixState, onQuickMix: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().heightIn(min = MinimumFooterHeight),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MixButton(mix, onQuickMix)
        MixLine(mix)
    }
}

@Composable
private fun MixButton(mix: MixState, onQuickMix: () -> Unit) {
    Button(onClick = onQuickMix, enabled = mix != MixState.WORKING) {
        if (mix == MixState.FAILED) {
            Text(stringResource(Res.string.feed_mix_retry))
        } else {
            if (mix == MixState.WORKING) WorkingIcon() else ShuffleIcon()
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
            Text(stringResource(Res.string.feed_mix))
        }
    }
}

@Composable
private fun WorkingIcon() {
    val isWaitOver by produceState(initialValue = false) {
        delay(LoadingIndicatorWait)
        value = true
    }
    if (isWaitOver) MotifLoadingIndicator(Modifier.size(ButtonDefaults.IconSize)) else ShuffleIcon()
}

@Composable
private fun ShuffleIcon() {
    Icon(
        painter = painterResource(MotifIcons.Shuffle),
        contentDescription = null,
        modifier = Modifier.size(ButtonDefaults.IconSize),
    )
}

@Composable
private fun MixLine(mix: MixState) {
    Box(contentAlignment = Alignment.TopCenter) {
        MixState.entries.map { it.lineResource() }.distinct().forEach { line ->
            Text(
                text = stringResource(line, DESIGNS_IN_A_PAGE.withPhoneDigits()),
                modifier = if (line == mix.lineResource()) Modifier else Modifier.onlyKeepsItsRoom(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

private fun Modifier.onlyKeepsItsRoom(): Modifier = alpha(0f).clearAndSetSemantics {}

private fun MixState.lineResource(): StringResource = when (this) {
    MixState.READY, MixState.ADDED -> Res.string.feed_mix_ready
    MixState.WORKING -> Res.string.feed_mix_working
    MixState.FAILED -> Res.string.feed_mix_failed
}

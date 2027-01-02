package dev.taiphuong.motif.feature.feed.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.feature.feed.impl.Res
import dev.taiphuong.motif.feature.feed.impl.feed_mix_retry
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FeedProblem(text: StringResource, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Sticker(StickerShape.GHOST, MaterialTheme.colorScheme.primaryContainer, Modifier.size(96.dp))
        Text(
            text = stringResource(text),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
        MainButton(onClick = onRetry) { Text(stringResource(Res.string.feed_mix_retry)) }
    }
}

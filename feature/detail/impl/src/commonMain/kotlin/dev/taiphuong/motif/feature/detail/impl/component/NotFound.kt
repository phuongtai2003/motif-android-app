package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.Sticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelCard
import dev.taiphuong.motif.feature.detail.impl.detail_not_found
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NotFound(modifier: Modifier = Modifier) {
    PanelCard(modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Sticker(StickerShape.GHOST, MaterialTheme.colorScheme.primaryContainer, Modifier.size(96.dp))
            Text(
                text = stringResource(Res.string.detail_not_found),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

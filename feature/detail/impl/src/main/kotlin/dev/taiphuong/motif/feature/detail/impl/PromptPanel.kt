package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.Sticker
import dev.taiphuong.motif.core.designsystem.StickerShape
import dev.taiphuong.motif.domain.design.CompiledPrompt

@Composable
internal fun PromptPanel(
    prompt: CompiledPrompt,
    highlightedToken: String?,
    includeScreenSizes: Boolean,
    onPhraseClick: (String) -> Unit,
    onIncludeScreenSizesChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                PromptHeading()
                CopyButton(prompt.text, includeScreenSizes, onIncludeScreenSizesChange)
            }
            PromptText(prompt, highlightedToken, onPhraseClick)
        }
    }
}

@Composable
private fun PromptHeading() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Sticker(StickerShape.COOKIE, MaterialTheme.colorScheme.primaryContainer, Modifier.size(24.dp))
        Text(
            text = stringResource(R.string.detail_prompt),
            style = MaterialTheme.typography.titleSmallEmphasized,
            modifier = Modifier.semantics { heading() },
        )
    }
}

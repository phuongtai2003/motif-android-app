package dev.taiphuong.motif.feature.detail.impl.component.prompt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.component.panel.Panel
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelHeading
import dev.taiphuong.motif.feature.detail.impl.detail_prompt
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PromptPanel(
    prompt: CompiledPrompt,
    highlightedToken: String?,
    includeScreenSizes: Boolean,
    onPhraseClick: ((String) -> Unit)?,
    onIncludeScreenSizesChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Panel(
        heading = { PromptHeading(prompt.text, includeScreenSizes, onIncludeScreenSizesChange) },
        modifier = modifier,
    ) {
        PromptText(prompt, highlightedToken, onPhraseClick)
    }
}

@Composable
private fun PromptHeading(prompt: String, includeScreenSizes: Boolean, onIncludeScreenSizesChange: (Boolean) -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        PanelHeading(
            text = stringResource(Res.string.detail_prompt),
            sticker = StickerShape.COOKIE,
            stickerColor = MaterialTheme.colorScheme.primaryContainer,
        )
        CopyButton(prompt, includeScreenSizes, onIncludeScreenSizesChange)
    }
}

package dev.taiphuong.motif.feature.detail.impl.component.prompt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ChoiceButtons
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.domain.design.model.CompiledPrompt
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.prompt.VaguePrompt
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.component.panel.Panel
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelGap
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelHeading
import dev.taiphuong.motif.feature.detail.impl.detail_full
import dev.taiphuong.motif.feature.detail.impl.detail_prompt
import dev.taiphuong.motif.feature.detail.impl.detail_vague
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptView
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PromptPanel(
    prompt: CompiledPrompt,
    vague: VaguePrompt?,
    otherDesigns: List<Recipe>,
    view: PromptView,
    highlightedToken: String?,
    includeScreenSizes: Boolean,
    onPhraseClick: ((String) -> Unit)?,
    onIncludeScreenSizesChange: (Boolean) -> Unit,
    onViewChange: (PromptView) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shownVague = vague.takeIf { view == PromptView.VAGUE }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(PanelGap)) {
        Panel(
            heading = {
                PromptHeading {
                    if (shownVague == null) {
                        CopyButton(prompt.text, includeScreenSizes, onIncludeScreenSizesChange)
                    } else {
                        PlainCopyButton(shownVague.text)
                    }
                }
            },
        ) {
            ViewButtons(view, onViewChange)
            if (shownVague == null) {
                PromptText(prompt, highlightedToken, onPhraseClick)
            } else {
                VaguePromptText(shownVague.text, otherDesigns)
            }
        }
        if (shownVague != null) LeftOpenPanel(shownVague.leftOpen)
    }
}

@Composable
private fun PromptHeading(copyButton: @Composable () -> Unit) {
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
        copyButton()
    }
}

@Composable
private fun ViewButtons(view: PromptView, onViewChange: (PromptView) -> Unit) {
    ChoiceButtons(
        labels = listOf(stringResource(Res.string.detail_full), stringResource(Res.string.detail_vague)),
        selectedIndex = view.ordinal,
        onSelect = { onViewChange(PromptView.entries[it]) },
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    )
}

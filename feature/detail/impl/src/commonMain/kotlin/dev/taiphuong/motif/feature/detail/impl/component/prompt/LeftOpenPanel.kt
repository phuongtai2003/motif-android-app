package dev.taiphuong.motif.feature.detail.impl.component.prompt

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.design.prompt.PromptDetail
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.TokenPanel
import dev.taiphuong.motif.feature.detail.impl.component.panel.Panel
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelHeading
import dev.taiphuong.motif.feature.detail.impl.detail_left_open
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LeftOpenPanel(details: List<PromptDetail>) {
    Panel(
        heading = {
            PanelHeading(
                text = stringResource(Res.string.detail_left_open),
                sticker = StickerShape.BURST,
                stickerColor = MaterialTheme.colorScheme.tertiaryContainer,
            )
        },
    ) {
        Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            details.groupBy { it.kind.panel }.forEach { (panel, group) -> Chips(group, panel) }
        }
    }
}

@Composable
private fun Chips(details: List<PromptDetail>, panel: TokenPanel?) {
    val colors = MaterialTheme.colorScheme
    val containerColor = panel?.containerColor?.invoke(colors) ?: colors.surfaceContainerHighest
    val contentColor = panel?.contentColor?.invoke(colors) ?: colors.onSurface
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        details.forEach { detail ->
            Text(
                text = detail.text,
                modifier = Modifier
                    .background(containerColor, MaterialTheme.shapes.small)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
            )
        }
    }
}

private val DetailKind.panel: TokenPanel?
    get() = when (this) {
        DetailKind.BACKGROUND,
        DetailKind.PANELS,
        DetailKind.MAIN_COLOR,
        DetailKind.SECOND_COLOR,
        DetailKind.TEXT_COLOR,
        -> TokenPanel.COLORS

        DetailKind.CORNERS, DetailKind.SPACE, DetailKind.BORDER, DetailKind.GLASS -> TokenPanel.SHAPE

        DetailKind.FONT, DetailKind.MOTION -> TokenPanel.TYPE

        DetailKind.TYPE, DetailKind.PART -> null
    }

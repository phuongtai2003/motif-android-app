package dev.taiphuong.motif.feature.detail.impl.component.panel

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ChoiceButtons
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_blocks
import dev.taiphuong.motif.feature.detail.impl.detail_blocks_hint
import dev.taiphuong.motif.feature.detail.impl.detail_lock_looks
import dev.taiphuong.motif.feature.detail.impl.label
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BlocksPanel(
    blocks: BlockArrangement,
    isLocked: Boolean,
    onLockedChange: (Boolean) -> Unit,
    onLookSelect: (BlockLook) -> Unit,
) {
    Panel(heading = { BlocksHeading(isLocked, onLockedChange) }) {
        Text(
            text = stringResource(Res.string.detail_blocks_hint),
            style = MaterialTheme.typography.bodyMedium,
        )
        blocks.kinds.forEach { kind -> LookButtons(blocks.looksFor(kind), blocks.lookOf(kind), onLookSelect) }
    }
}

@Composable
private fun BlocksHeading(isLocked: Boolean, onLockedChange: (Boolean) -> Unit) {
    LineWithLock(lock = { LockButton(stringResource(Res.string.detail_lock_looks), isLocked, onLockedChange) }) {
        PanelHeading(
            text = stringResource(Res.string.detail_blocks),
            sticker = StickerShape.COOKIE,
            stickerColor = MaterialTheme.colorScheme.primaryContainer,
        )
    }
}

@Composable
private fun LookButtons(looks: List<BlockLook>, selectedLook: BlockLook, onLookSelect: (BlockLook) -> Unit) {
    Column(Modifier.padding(top = 8.dp)) {
        Text(text = stringResource(selectedLook.kind.label), style = MaterialTheme.typography.bodyMedium)
        ChoiceButtons(
            labels = looks.map { stringResource(it.label) },
            selectedIndex = looks.indexOf(selectedLook),
            onSelect = { onLookSelect(looks[it]) },
        )
    }
}

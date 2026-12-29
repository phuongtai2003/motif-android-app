package dev.taiphuong.motif.feature.detail.impl.component.panel

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_lock_template
import dev.taiphuong.motif.feature.detail.impl.detail_template
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun TemplatePanel(component: String, isLocked: Boolean, onLockedChange: (Boolean) -> Unit) {
    Panel(heading = { TemplateHeading(isLocked, onLockedChange) }) {
        Text(
            text = component.replaceFirstChar(Char::uppercase),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun TemplateHeading(isLocked: Boolean, onLockedChange: (Boolean) -> Unit) {
    LineWithLock(lock = { LockButton(stringResource(Res.string.detail_lock_template), isLocked, onLockedChange) }) {
        PanelHeading(
            text = stringResource(Res.string.detail_template),
            sticker = StickerShape.COOKIE,
            stickerColor = MaterialTheme.colorScheme.primaryContainer,
        )
    }
}

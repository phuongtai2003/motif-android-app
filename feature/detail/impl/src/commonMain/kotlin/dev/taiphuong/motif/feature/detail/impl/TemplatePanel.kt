package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.taiphuong.motif.core.designsystem.StickerShape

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
    LineWithLock(lock = { LockButton(stringResource(R.string.detail_lock_template), isLocked, onLockedChange) }) {
        PanelHeading(
            text = stringResource(R.string.detail_template),
            sticker = StickerShape.COOKIE,
            stickerColor = MaterialTheme.colorScheme.primaryContainer,
        )
    }
}

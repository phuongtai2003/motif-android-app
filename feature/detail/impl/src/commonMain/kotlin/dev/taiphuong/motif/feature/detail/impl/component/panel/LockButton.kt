package dev.taiphuong.motif.feature.detail.impl.component.panel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.StickerToggleButton
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_locked
import dev.taiphuong.motif.feature.detail.impl.detail_not_locked
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LockButton(
    name: String,
    isLocked: Boolean,
    onLockedChange: (Boolean) -> Unit,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    StickerToggleButton(
        isOn = isLocked,
        onChange = onLockedChange,
        icon = MotifIcons.LockOpen,
        iconWhenOn = MotifIcons.Lock,
        name = name,
        stateName = stringResource(if (isLocked) Res.string.detail_locked else Res.string.detail_not_locked),
        containerColor = containerColor,
        contentColor = contentColor,
    )
}

@Composable
internal fun LineWithLock(lock: @Composable () -> Unit, content: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { content() }
        lock()
    }
}

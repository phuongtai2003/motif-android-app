package dev.taiphuong.motif.core.designsystem.button

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.Res
import dev.taiphuong.motif.core.designsystem.component.StickerToggleButton
import dev.taiphuong.motif.core.designsystem.designsystem_not_saved
import dev.taiphuong.motif.core.designsystem.designsystem_save
import dev.taiphuong.motif.core.designsystem.designsystem_saved
import org.jetbrains.compose.resources.stringResource

@Composable
fun SaveButton(
    isSaved: Boolean,
    onSavedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColorWhenOff: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    StickerToggleButton(
        isOn = isSaved,
        onChange = onSavedChange,
        icon = MotifIcons.Bookmark,
        iconWhenOn = MotifIcons.BookmarkFilled,
        name = stringResource(Res.string.designsystem_save),
        stateName = stringResource(if (isSaved) Res.string.designsystem_saved else Res.string.designsystem_not_saved),
        modifier = modifier,
        enabled = enabled,
        contentColorWhenOff = contentColorWhenOff,
    )
}

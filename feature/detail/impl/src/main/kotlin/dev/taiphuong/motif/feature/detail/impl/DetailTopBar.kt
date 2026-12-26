package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.taiphuong.motif.core.designsystem.BackButton
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.StickerShape
import dev.taiphuong.motif.core.designsystem.StickerToggleButton
import dev.taiphuong.motif.core.designsystem.stickerShape
import dev.taiphuong.motif.feature.detail.impl.DetailAction.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailAction.ToggleSave

@Composable
internal fun DetailTopBar(
    state: DetailUiState,
    onAction: (DetailAction) -> Unit,
    onBack: (() -> Unit)?,
) {
    TopAppBar(
        title = { FittingTitle(state.design?.title.orEmpty()) },
        navigationIcon = {
            if (onBack != null) {
                BackButton(onClick = onBack)
            }
        },
        actions = {
            if (state.recipe != null) {
                SaveButton(isSaved = state.isSaved, onToggle = { onAction(ToggleSave) })
                ExpandButton(state.isExpanded, onExpandedChange = { onAction(SetExpanded(it)) })
            }
        },
    )
}

@Composable
private fun FittingTitle(title: String) {
    val style = MaterialTheme.typography.titleLargeEmphasized
    Text(
        text = title,
        style = style,
        autoSize = TextAutoSize.StepBased(
            minFontSize = MaterialTheme.typography.titleSmall.fontSize,
            maxFontSize = style.fontSize,
        ),
        modifier = Modifier.heightIn(max = TopAppBarDefaults.TopAppBarExpandedHeight),
    )
}

@Composable
private fun SaveButton(isSaved: Boolean, onToggle: () -> Unit) {
    StickerToggleButton(
        isOn = isSaved,
        onChange = { onToggle() },
        icon = MotifIcons.Bookmark,
        iconWhenOn = MotifIcons.BookmarkFilled,
        name = stringResource(R.string.detail_save),
        stateName = stringResource(if (isSaved) R.string.detail_saved else R.string.detail_not_saved),
    )
}

@Composable
private fun ExpandButton(isExpanded: Boolean, onExpandedChange: (Boolean) -> Unit) {
    FilledTonalIconButton(
        onClick = { onExpandedChange(!isExpanded) },
        shape = stickerShape(StickerShape.COOKIE),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        ),
    ) {
        Icon(
            painter = painterResource(if (isExpanded) MotifIcons.Collapse else MotifIcons.Expand),
            contentDescription = stringResource(if (isExpanded) R.string.detail_collapse else R.string.detail_expand),
        )
    }
}

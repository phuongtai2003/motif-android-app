package dev.taiphuong.motif.feature.detail.impl.component

import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.BackButton
import dev.taiphuong.motif.core.designsystem.component.FittingTitle
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.designsystem.component.StickerToggleButton
import dev.taiphuong.motif.core.designsystem.component.stickerShape
import dev.taiphuong.motif.feature.detail.impl.DetailIntent
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.AddToCollection
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetExpanded
import dev.taiphuong.motif.feature.detail.impl.DetailUiState
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_add_to_collection
import dev.taiphuong.motif.feature.detail.impl.detail_collapse
import dev.taiphuong.motif.feature.detail.impl.detail_expand
import dev.taiphuong.motif.feature.detail.impl.detail_not_saved
import dev.taiphuong.motif.feature.detail.impl.detail_save
import dev.taiphuong.motif.feature.detail.impl.detail_saved
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DetailTopBar(
    state: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    onSaveClick: () -> Unit,
    onBack: () -> Unit,
) {
    TopAppBar(
        title = { FittingTitle(state.design?.title.orEmpty()) },
        navigationIcon = { BackButton(onClick = onBack) },
        actions = {
            if (state.recipe != null) {
                SaveButton(isSaved = state.isSaved, enabled = !state.remix.isWorking, onToggle = onSaveClick)
                AddToCollectionButton(enabled = !state.remix.isWorking, onClick = { onIntent(AddToCollection) })
                ExpandButton(state.isExpanded, onExpandedChange = { onIntent(SetExpanded(it)) })
            }
        },
    )
}

@Composable
private fun SaveButton(isSaved: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    StickerToggleButton(
        isOn = isSaved,
        onChange = { onToggle() },
        icon = MotifIcons.Bookmark,
        iconWhenOn = MotifIcons.BookmarkFilled,
        name = stringResource(Res.string.detail_save),
        stateName = stringResource(if (isSaved) Res.string.detail_saved else Res.string.detail_not_saved),
        enabled = enabled,
    )
}

@Composable
private fun AddToCollectionButton(enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            painter = painterResource(MotifIcons.AddToCollection),
            contentDescription = stringResource(Res.string.detail_add_to_collection),
        )
    }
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
            contentDescription = stringResource(
                if (isExpanded) Res.string.detail_collapse else Res.string.detail_expand,
            ),
        )
    }
}

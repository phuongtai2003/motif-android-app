package dev.taiphuong.motif.core.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.StickerToggleButton
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.domain.design.ComponentType

@Composable
internal fun DesignGridCell(
    cell: DesignCell,
    isSelected: Boolean,
    onClick: () -> Unit,
    onSavedChange: (Boolean) -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = if (isSelected) Modifier.semantics { selected = true } else Modifier,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        DesignPreview(
            recipe = cell.recipe,
            modifier = Modifier
                .padding(start = 12.dp, top = 12.dp, end = 12.dp)
                .clip(MaterialTheme.shapes.large),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 4.dp, end = 8.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CellTitle(cell = cell, modifier = Modifier.weight(1f))
            SaveButton(isSaved = cell.isSaved, onSavedChange = onSavedChange)
        }
    }
}

@Composable
private fun CellTitle(cell: DesignCell, modifier: Modifier) {
    val description = stringResource(cell.type.descriptionId(), cell.title)
    Text(
        text = cell.title,
        modifier = modifier.semantics { contentDescription = description },
        overflow = TextOverflow.Ellipsis,
        maxLines = 2,
        style = MaterialTheme.typography.titleSmallEmphasized,
    )
}

@Composable
private fun SaveButton(isSaved: Boolean, onSavedChange: (Boolean) -> Unit) {
    StickerToggleButton(
        isOn = isSaved,
        onChange = onSavedChange,
        icon = MotifIcons.Bookmark,
        iconWhenOn = MotifIcons.BookmarkFilled,
        name = stringResource(R.string.design_grid_save),
        stateName = stringResource(if (isSaved) R.string.design_grid_saved else R.string.design_grid_not_saved),
    )
}

@StringRes
private fun ComponentType.descriptionId(): Int = when (this) {
    ComponentType.CARD -> R.string.design_grid_card
    ComponentType.BUTTON -> R.string.design_grid_button
    ComponentType.INPUT -> R.string.design_grid_input
    ComponentType.TOGGLE -> R.string.design_grid_toggle
    ComponentType.NAVIGATION -> R.string.design_grid_navigation
    ComponentType.LIST -> R.string.design_grid_list
    ComponentType.CHART -> R.string.design_grid_chart
    ComponentType.LOADER -> R.string.design_grid_loader
    ComponentType.DATE_PICKER -> R.string.design_grid_date_picker
    ComponentType.EMPTY_STATE -> R.string.design_grid_empty_state
}

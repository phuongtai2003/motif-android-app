package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.component.StickerToggleButton
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.DesignPreview
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val PREVIEW_RATIO = 4f / 5f

private val PreviewPadding = PaddingValues(start = 12.dp, top = 12.dp, end = 12.dp)
private val TitleRowPadding = PaddingValues(start = 12.dp, top = 4.dp, end = 8.dp, bottom = 12.dp)
private val SaveButtonHeight = 48.dp

@Composable
internal fun EmptyGridCell() {
    Column(Modifier.background(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.shapes.extraLarge)) {
        Spacer(Modifier.padding(PreviewPadding).fillMaxWidth().aspectRatio(PREVIEW_RATIO))
        Spacer(Modifier.padding(TitleRowPadding).height(SaveButtonHeight))
    }
}

@Composable
internal fun DesignGridCell(
    cell: DesignCell,
    isSelected: Boolean,
    onClick: () -> Unit,
    onSavedChange: (Boolean) -> Unit,
    onAddToCollection: () -> Unit,
    onRemoveFromCollection: (() -> Unit)?,
    onNotForMe: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var isMenuOpen by remember { mutableStateOf(false) }
    val actions = cellActions(cell.isSaved, onSavedChange, onAddToCollection, onRemoveFromCollection, onNotForMe)
    val shape = MaterialTheme.shapes.extraLarge
    Card(
        modifier = modifier,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = if (isSelected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(
            Modifier
                .cellSemantics(isSelected, actions)
                .combinedClickable(
                    interactionSource = null,
                    indication = ripple(focusRingShape = shape),
                    onLongClick = { isMenuOpen = true },
                    onClick = onClick,
                ),
        ) {
            CellContent(cell, onSavedChange)
        }
        DesignCellMenu(isOpen = isMenuOpen, actions = actions, onClose = { isMenuOpen = false })
    }
}

private fun Modifier.cellSemantics(isSelected: Boolean, actions: List<CellAction>): Modifier = semantics {
    if (isSelected) selected = true
    customActions = actions.map { action ->
        CustomAccessibilityAction(action.label) {
            action.onPick()
            true
        }
    }
}

@Composable
private fun CellContent(cell: DesignCell, onSavedChange: (Boolean) -> Unit) {
    val description = stringResource(cell.type.descriptionResource(), cell.title)
    DesignPreview(
        recipe = cell.recipe,
        modifier = Modifier
            .padding(PreviewPadding)
            .clip(MaterialTheme.shapes.large),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(TitleRowPadding),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CellTitle(
            title = cell.title,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = description },
        )
        SaveButton(isSaved = cell.isSaved, onSavedChange = onSavedChange)
    }
}

@Composable
private fun SaveButton(isSaved: Boolean, onSavedChange: (Boolean) -> Unit) {
    StickerToggleButton(
        isOn = isSaved,
        onChange = onSavedChange,
        icon = MotifIcons.Bookmark,
        iconWhenOn = MotifIcons.BookmarkFilled,
        name = stringResource(Res.string.design_grid_save),
        stateName = stringResource(if (isSaved) Res.string.design_grid_saved else Res.string.design_grid_not_saved),
    )
}

private fun ComponentType.descriptionResource(): StringResource = when (this) {
    ComponentType.SCREEN -> Res.string.design_grid_screen
    ComponentType.WIDGET -> Res.string.design_grid_widget
    ComponentType.CARD -> Res.string.design_grid_card
    ComponentType.BUTTON -> Res.string.design_grid_button
    ComponentType.INPUT -> Res.string.design_grid_input
    ComponentType.TOGGLE -> Res.string.design_grid_toggle
    ComponentType.NAVIGATION -> Res.string.design_grid_navigation
    ComponentType.LIST -> Res.string.design_grid_list
    ComponentType.CHART -> Res.string.design_grid_chart
    ComponentType.LOADER -> Res.string.design_grid_loader
    ComponentType.DATE_PICKER -> Res.string.design_grid_date_picker
    ComponentType.EMPTY_STATE -> Res.string.design_grid_empty_state
}

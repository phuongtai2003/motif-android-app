package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.model.DesignId

private const val HEADER = "header"

@Composable
fun DesignGrid(
    cells: List<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    onAddToCollection: (DesignId) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    selectedDesign: DesignId? = null,
    onRemoveFromCollection: ((DesignId) -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
) {
    val headerKeys = if (header != null) listOf(HEADER) else emptyList()
    var designToUnsave by rememberSaveable { mutableStateOf<Long?>(null) }
    LazyVerticalGrid(
        columns = AtLeastColumns(),
        modifier = modifier.fillMaxSize().hideAbove(contentPadding.calculateTopPadding()),
        state = rememberGridStateAtLastScroll(headerKeys + cells.map { it.id.value }),
        contentPadding = contentPadding + PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (header != null) {
            item(key = HEADER, span = { GridItemSpan(maxLineSpan) }, contentType = HEADER) { header() }
        }
        items(cells, key = { it.id.value }, contentType = { "cell" }) { cell ->
            DesignGridCell(
                cell = cell,
                isSelected = cell.id == selectedDesign,
                onClick = { onDesignClick(cell.id) },
                onSavedChange = { isSaved ->
                    if (!isSaved && cell.collectionCount > 0) {
                        designToUnsave = cell.id.value
                    } else {
                        onSavedChange(cell.id, isSaved)
                    }
                },
                onAddToCollection = { onAddToCollection(cell.id) },
                onRemoveFromCollection = onRemoveFromCollection?.let { remove -> { remove(cell.id) } },
            )
        }
    }
    cells.find { it.id.value == designToUnsave && it.collectionCount > 0 }?.let { cell ->
        RemoveFromSavedDialog(
            collectionCount = cell.collectionCount,
            onConfirm = {
                designToUnsave = null
                onSavedChange(cell.id, false)
            },
            onDismiss = { designToUnsave = null },
        )
    }
}

private fun Modifier.hideAbove(top: Dp): Modifier = drawWithContent {
    clipRect(top = top.toPx()) {
        this@drawWithContent.drawContent()
    }
}

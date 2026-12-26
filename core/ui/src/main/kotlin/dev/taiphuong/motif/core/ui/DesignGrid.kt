package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.model.DesignId

@Composable
fun DesignGrid(
    cells: List<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    selectedDesign: DesignId? = null,
    header: (@Composable () -> Unit)? = null,
) {
    LazyVerticalGrid(
        columns = AtLeastColumns(),
        modifier = modifier.fillMaxSize().hideAbove(contentPadding.calculateTopPadding()),
        contentPadding = contentPadding + PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (header != null) {
            item(span = { GridItemSpan(maxLineSpan) }, contentType = "header") { header() }
        }
        items(cells, key = { it.id.value }, contentType = { "cell" }) { cell ->
            DesignGridCell(
                cell = cell,
                isSelected = cell.id == selectedDesign,
                onClick = { onDesignClick(cell.id) },
                onSavedChange = { isSaved -> onSavedChange(cell.id, isSaved) },
            )
        }
    }
}

private fun Modifier.hideAbove(top: Dp): Modifier = drawWithContent {
    clipRect(top = top.toPx()) {
        this@drawWithContent.drawContent()
    }
}

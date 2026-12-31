package dev.taiphuong.motif.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.LayoutBoundsHolder
import androidx.compose.ui.layout.layoutBounds
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.model.DesignId

@Composable
internal fun DesignGridFrame(
    itemKeys: List<Any>,
    loadedCells: List<DesignCell>,
    onDesignClick: (DesignId) -> Unit,
    onSavedChange: (DesignId, Boolean) -> Unit,
    contentPadding: PaddingValues,
    selectedDesign: DesignId?,
    designToShow: DesignId?,
    ids: List<DesignId>,
    modifier: Modifier = Modifier,
    boundsBetweenBars: LayoutBoundsHolder? = null,
    content: LazyGridScope.(onDesignClick: (DesignId) -> Unit, onSavedChange: (DesignCell, Boolean) -> Unit) -> Unit,
) {
    val place = rememberDesignGridPlace(itemKeys)
    ShowDesignOnce(place, designToShow, ids, hasSelection = selectedDesign != null)
    val openWithoutScroll = { id: DesignId ->
        place.lastShownDesign = id
        onDesignClick(id)
    }
    var designToUnsave by rememberSaveable { mutableStateOf<Long?>(null) }
    val askOrChangeSaved = { cell: DesignCell, isSaved: Boolean ->
        if (!isSaved && cell.collectionCount > 0) {
            designToUnsave = cell.id.value
        } else {
            onSavedChange(cell.id, isSaved)
        }
    }
    Box(modifier.fillMaxSize()) {
        if (boundsBetweenBars != null) {
            Spacer(Modifier.matchParentSize().padding(contentPadding).layoutBounds(boundsBetweenBars))
        }
        LazyVerticalGrid(
            columns = AtLeastColumns(),
            modifier = Modifier.fillMaxSize().hideAbove(contentPadding.calculateTopPadding()),
            state = place.gridState,
            contentPadding = contentPadding + PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content(openWithoutScroll, askOrChangeSaved)
        }
    }
    loadedCells.find { it.id.value == designToUnsave && it.collectionCount > 0 }?.let { cell ->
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

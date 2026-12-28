package dev.taiphuong.motif.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import dev.taiphuong.motif.core.model.DesignId

@Composable
fun SelectFirstDesign(cells: List<DesignCell>, onSelect: (DesignId) -> Unit) {
    val currentOnSelect by rememberUpdatedState(onSelect)
    val firstDesign = cells.firstOrNull()?.id ?: return
    LaunchedEffect(firstDesign) { currentOnSelect(firstDesign) }
}

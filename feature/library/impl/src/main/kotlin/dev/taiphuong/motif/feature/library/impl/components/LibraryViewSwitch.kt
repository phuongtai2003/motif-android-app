package dev.taiphuong.motif.feature.library.impl.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.ChoiceButtons
import dev.taiphuong.motif.feature.library.impl.R

internal val LibraryContentMaxWidth = 600.dp

internal enum class LibraryView(@param:StringRes val label: Int) {
    SAVED(R.string.library_view_saved),
    COLLECTIONS(R.string.library_view_collections),
}

@Composable
internal fun LibraryViewSwitch(selected: LibraryView, onSwitch: () -> Unit, modifier: Modifier = Modifier) {
    ChoiceButtons(
        labels = LibraryView.entries.map { stringResource(it.label) },
        selectedIndex = selected.ordinal,
        onSelect = { if (it != selected.ordinal) onSwitch() },
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth()
            .widthIn(max = LibraryContentMaxWidth),
    )
}

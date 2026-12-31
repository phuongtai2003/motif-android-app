package dev.taiphuong.motif.feature.library.impl.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.component.ChoiceButtons
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.library_view_collections
import dev.taiphuong.motif.feature.library.impl.library_view_history
import dev.taiphuong.motif.feature.library.impl.library_view_saved
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val LibraryContentMaxWidth = 600.dp

internal enum class LibraryView(val key: NavKey, val label: StringResource) {
    SAVED(LibraryNavKey, Res.string.library_view_saved),
    COLLECTIONS(CollectionListNavKey, Res.string.library_view_collections),
    HISTORY(HistoryNavKey, Res.string.library_view_history),
}

@Composable
internal fun LibraryViewSwitch(selected: LibraryView, onSelect: (NavKey) -> Unit, modifier: Modifier = Modifier) {
    ChoiceButtons(
        labels = LibraryView.entries.map { stringResource(it.label) },
        selectedIndex = selected.ordinal,
        onSelect = { if (it != selected.ordinal) onSelect(LibraryView.entries[it].key) },
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth()
            .widthIn(max = LibraryContentMaxWidth),
    )
}

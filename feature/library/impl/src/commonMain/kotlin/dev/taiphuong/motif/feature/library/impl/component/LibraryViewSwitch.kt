package dev.taiphuong.motif.feature.library.impl.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ChoiceButtons
import dev.taiphuong.motif.feature.library.impl.Res
import dev.taiphuong.motif.feature.library.impl.library_view_collections
import dev.taiphuong.motif.feature.library.impl.library_view_saved
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val LibraryContentMaxWidth = 600.dp

internal enum class LibraryView(val label: StringResource) {
    SAVED(Res.string.library_view_saved),
    COLLECTIONS(Res.string.library_view_collections),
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

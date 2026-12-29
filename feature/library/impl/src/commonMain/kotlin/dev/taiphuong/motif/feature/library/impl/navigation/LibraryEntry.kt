package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.core.ui.SelectFirstDesign
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.library.impl.saved.LibraryScreen
import dev.taiphuong.motif.feature.library.impl.saved.LibraryViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.libraryEntry(navigator: Navigator) {
    entry<LibraryNavKey> {
        val viewModel = koinViewModel<LibraryViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val showsTwoPanes = LocalShowsTwoPanes.current
        val openDesign = (navigator.keyAbove(LibraryNavKey) as? DetailNavKey)?.designId
        val showDesign = { id: DesignId -> navigator.showDetail(DetailNavKey(id)) }
        if (showsTwoPanes && navigator.currentKey == LibraryNavKey) {
            SelectFirstDesign(firstDesign = state.cells.firstOrNull()?.id, onSelect = showDesign)
        }
        LibraryScreen(
            state = state,
            selectedDesign = openDesign.takeIf { showsTwoPanes },
            onDesignClick = showDesign,
            onSavedChange = viewModel::onSavedChange,
            onAddToCollection = { id -> navigator.navigate(AddToCollectionNavKey(id)) },
            onTagSelect = viewModel::onTagSelect,
            onShowCollections = { navigator.showAsFirstScreen(CollectionListNavKey) },
        )
    }
}

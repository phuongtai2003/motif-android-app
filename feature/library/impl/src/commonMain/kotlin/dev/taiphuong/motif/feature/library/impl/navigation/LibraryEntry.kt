package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.library.impl.saved.LibraryScreen
import dev.taiphuong.motif.feature.library.impl.saved.LibraryViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.libraryEntry(navigator: Navigator) {
    entry<LibraryNavKey> {
        LibraryScreen(
            viewModel = koinViewModel<LibraryViewModel>(),
            openDesign = (navigator.keyAbove(LibraryNavKey) as? DetailNavKey)?.designId,
            isOnTop = navigator.currentKey == LibraryNavKey,
            onShowDetail = { id -> navigator.showDetail(DetailNavKey(id)) },
            onNavigate = navigator::navigate,
            onShowCollections = { navigator.showAsFirstScreen(CollectionListNavKey) },
        )
    }
}

package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.library.impl.saved.LibraryScreen
import dev.taiphuong.motif.feature.library.impl.saved.LibraryViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.libraryEntry(navigator: Navigator) {
    entry<LibraryNavKey> {
        LibraryScreen(
            viewModel = koinViewModel<LibraryViewModel>(),
            openDesign = (navigator.keyAbove(LibraryNavKey) as? ReelNavKey)?.designId,
            designToShow = (navigator.lastKeyAbove(LibraryNavKey) as? ReelNavKey)?.designId,
            isOnTop = navigator.currentKey == LibraryNavKey,
            onShowDetail = { id, tag -> navigator.showDetail(ReelNavKey(id, DesignList.Saved(tag))) },
            onNavigate = navigator::navigate,
            onShowView = navigator::showAsFirstScreen,
        )
    }
}

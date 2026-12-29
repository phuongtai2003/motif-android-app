package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.library.impl.collectionlist.CollectionListScreen
import dev.taiphuong.motif.feature.library.impl.collectionlist.CollectionListViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.collectionListEntry(navigator: Navigator) {
    entry<CollectionListNavKey> {
        CollectionListScreen(
            viewModel = koinViewModel<CollectionListViewModel>(),
            onNavigate = navigator::navigate,
            onShowSaved = { navigator.showAsFirstScreen(LibraryNavKey) },
        )
    }
}

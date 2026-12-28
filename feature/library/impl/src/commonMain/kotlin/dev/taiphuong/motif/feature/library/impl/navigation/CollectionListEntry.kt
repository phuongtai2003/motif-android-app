package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.library.impl.collectionlist.CollectionListScreen
import dev.taiphuong.motif.feature.library.impl.collectionlist.CollectionListViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.collectionListEntry(navigator: Navigator) {
    entry<CollectionListNavKey> {
        val viewModel = koinViewModel<CollectionListViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        CollectionListScreen(
            state = state,
            onShowSaved = { navigator.showAsFirstScreen(LibraryNavKey) },
            onCollectionClick = { id -> navigator.navigate(CollectionNavKey(id)) },
            onNewCollection = viewModel::onNewCollection,
            onCreate = viewModel::onCreate,
            onNamingDismiss = viewModel::onNamingDismiss,
        )
    }
}

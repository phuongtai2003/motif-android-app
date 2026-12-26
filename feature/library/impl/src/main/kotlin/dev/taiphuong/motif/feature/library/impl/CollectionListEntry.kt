package dev.taiphuong.motif.feature.library.impl

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.library.api.CollectionListNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey

fun EntryProviderScope<NavKey>.collectionListEntry(navigator: Navigator) {
    entry<CollectionListNavKey> {
        val viewModel = hiltViewModel<CollectionListViewModel>()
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

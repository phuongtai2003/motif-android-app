package dev.taiphuong.motif.feature.library.impl

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey

fun EntryProviderScope<NavKey>.libraryEntry(navigator: Navigator) {
    entry<LibraryNavKey> {
        val viewModel = hiltViewModel<LibraryViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        LibraryScreen(
            state = state,
            onDesignClick = { id -> navigator.navigate(DetailNavKey(id)) },
            onSavedChange = viewModel::onSavedChange,
            onTagSelect = viewModel::onTagSelect,
        )
    }
}

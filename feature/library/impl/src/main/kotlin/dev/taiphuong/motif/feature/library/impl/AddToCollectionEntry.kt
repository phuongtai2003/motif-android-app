package dev.taiphuong.motif.feature.library.impl

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey

fun EntryProviderScope<NavKey>.addToCollectionEntry() {
    entry<AddToCollectionNavKey> { key ->
        val viewModel = hiltViewModel<AddToCollectionViewModel, AddToCollectionViewModel.Factory>(
            creationCallback = { factory -> factory.create(key) },
        )
        val state by viewModel.state.collectAsStateWithLifecycle()
        AddToCollectionSheet(
            state = state,
            onCollectionChange = viewModel::onCollectionChange,
            onNewCollection = viewModel::onNewCollection,
            onCreate = viewModel::onCreate,
            onNamingDismiss = viewModel::onNamingDismiss,
        )
    }
}

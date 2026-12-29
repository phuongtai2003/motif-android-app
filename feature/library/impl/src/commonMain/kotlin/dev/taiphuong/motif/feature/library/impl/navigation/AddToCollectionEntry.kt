package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.impl.addtocollection.AddToCollectionSheet
import dev.taiphuong.motif.feature.library.impl.addtocollection.AddToCollectionViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.addToCollectionEntry() {
    entry<AddToCollectionNavKey> { key ->
        val viewModel = koinViewModel<AddToCollectionViewModel> { parametersOf(key) }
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

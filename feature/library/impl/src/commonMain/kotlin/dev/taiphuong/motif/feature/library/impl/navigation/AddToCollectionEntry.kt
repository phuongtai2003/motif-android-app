package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey
import dev.taiphuong.motif.feature.library.impl.addtocollection.AddToCollectionScreen
import dev.taiphuong.motif.feature.library.impl.addtocollection.AddToCollectionViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.addToCollectionEntry() {
    entry<AddToCollectionNavKey> { key ->
        AddToCollectionScreen(viewModel = koinViewModel<AddToCollectionViewModel> { parametersOf(key) })
    }
}

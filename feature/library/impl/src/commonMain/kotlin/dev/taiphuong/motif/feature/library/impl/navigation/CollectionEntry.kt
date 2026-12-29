package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.compose.runtime.LaunchedEffect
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
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.impl.collection.CollectionScreen
import dev.taiphuong.motif.feature.library.impl.collection.CollectionViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.collectionEntry(navigator: Navigator) {
    entry<CollectionNavKey> { key ->
        val viewModel = koinViewModel<CollectionViewModel> { parametersOf(key) }
        val state by viewModel.state.collectAsStateWithLifecycle()
        val showsTwoPanes = LocalShowsTwoPanes.current
        val openDesign = (navigator.keyAbove(key) as? DetailNavKey)?.designId
        val showDesign = { id: DesignId -> navigator.showDetail(DetailNavKey(id)) }
        LaunchedEffect(state.isGone) {
            if (state.isGone) navigator.goBackFrom(key)
        }
        if (showsTwoPanes && navigator.currentKey == key) {
            SelectFirstDesign(firstDesign = state.cells.firstOrNull()?.id, onSelect = showDesign)
        }
        CollectionScreen(
            state = state,
            selectedDesign = openDesign.takeIf { showsTwoPanes },
            onBack = { navigator.goBackFrom(key) },
            onDesignClick = showDesign,
            onAddToCollection = { id -> navigator.navigate(AddToCollectionNavKey(id)) },
            onAction = viewModel::onAction,
        )
    }
}

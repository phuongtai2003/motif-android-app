package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.DetailNavKey
import dev.taiphuong.motif.feature.library.api.AddToCollectionNavKey

fun EntryProviderScope<NavKey>.detailEntry(navigator: Navigator) {
    entry<DetailNavKey> { key ->
        val viewModel = hiltViewModel<DetailViewModel, DetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(key) },
        )
        val state by viewModel.state.collectAsStateWithLifecycle()
        val showsTwoPanes = LocalShowsTwoPanes.current
        LaunchedEffect(state.designForCollections) {
            state.designForCollections?.let { id ->
                viewModel.onAction(DetailAction.CollectionsOpened)
                navigator.navigate(AddToCollectionNavKey(id))
            }
        }
        DetailScreen(
            state = state,
            onAction = viewModel::onAction,
            onBack = if (showsTwoPanes) null else navigator::goBack,
            tabletopFold = tabletopFold(),
        )
    }
}

package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.library.api.CollectionNavKey
import dev.taiphuong.motif.feature.library.impl.collection.CollectionScreen
import dev.taiphuong.motif.feature.library.impl.collection.CollectionViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.collectionEntry(navigator: Navigator) {
    entry<CollectionNavKey> { key ->
        CollectionScreen(
            viewModel = koinViewModel<CollectionViewModel> { parametersOf(key) },
            openDesign = (navigator.keyAbove(key) as? ReelNavKey)?.designId,
            designToShow = (navigator.lastKeyAbove(key) as? ReelNavKey)?.designId,
            isOnTop = navigator.currentKey == key,
            onShowDetail = { id -> navigator.showDetail(ReelNavKey(id, DesignList.InCollection(key.collectionId))) },
            onNavigate = navigator::navigate,
            onGoBack = { navigator.goBackFrom(key) },
        )
    }
}

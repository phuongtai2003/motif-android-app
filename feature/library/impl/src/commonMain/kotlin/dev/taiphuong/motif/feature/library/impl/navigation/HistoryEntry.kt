package dev.taiphuong.motif.feature.library.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.library.api.HistoryNavKey
import dev.taiphuong.motif.feature.library.impl.history.HistoryScreen
import dev.taiphuong.motif.feature.library.impl.history.HistoryViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.historyEntry(navigator: Navigator) {
    entry<HistoryNavKey> {
        HistoryScreen(
            viewModel = koinViewModel<HistoryViewModel>(),
            openDesign = (navigator.keyAbove(HistoryNavKey) as? ReelNavKey)?.designId,
            designToShow = (navigator.lastKeyAbove(HistoryNavKey) as? ReelNavKey)?.designId,
            isOnTop = navigator.currentKey == HistoryNavKey,
            onShowDetail = { id -> navigator.showDetail(ReelNavKey(id, DesignList.History)) },
            onNavigate = navigator::navigate,
            onShowView = navigator::showAsFirstScreen,
        )
    }
}

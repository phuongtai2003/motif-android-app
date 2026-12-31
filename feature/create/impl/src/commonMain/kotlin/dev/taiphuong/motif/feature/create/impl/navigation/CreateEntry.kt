package dev.taiphuong.motif.feature.create.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.create.impl.CreateScreen
import dev.taiphuong.motif.feature.create.impl.CreateViewModel
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.createEntry(navigator: Navigator) {
    entry<CreateNavKey> {
        CreateScreen(
            viewModel = koinViewModel<CreateViewModel>(),
            onShowDetail = { id ->
                if (navigator.hasCreateOnTop()) navigator.showDetail(ReelNavKey(id, DesignList.OnlyThisOne))
            },
            onNavigate = navigator::navigate,
        )
    }
}

private fun Navigator.hasCreateOnTop(): Boolean =
    currentKey == CreateNavKey || (currentKey is ReelNavKey && currentKey == keyAbove(CreateNavKey))

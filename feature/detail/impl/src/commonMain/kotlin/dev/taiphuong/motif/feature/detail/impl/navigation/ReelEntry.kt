package dev.taiphuong.motif.feature.detail.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.model.DesignList
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.ReelNavKey
import dev.taiphuong.motif.feature.detail.impl.reel.ReelScreen
import dev.taiphuong.motif.feature.detail.impl.reel.ReelViewModel
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.reelEntry(navigator: Navigator) {
    entry<ReelNavKey>(clazzContentKey = { "reel ${it.list}" }) { key ->
        ReelScreen(
            viewModel = koinViewModel<ReelViewModel> { parametersOf(key) },
            openedDesign = key.designId,
            lastPageOfFeed = if (key.list is DesignList.Feed) koinInject() else null,
            onKeepPlace = { id -> navigator.changeKey(from = key, to = ReelNavKey(id, key.list)) },
            onNavigate = navigator::navigate,
            onGoBack = navigator::goBack,
            onLeaveMissingDesign = { navigator.goBackFrom(key) },
        )
    }
}

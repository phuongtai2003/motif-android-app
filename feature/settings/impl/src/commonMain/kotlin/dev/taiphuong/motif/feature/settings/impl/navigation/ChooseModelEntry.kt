package dev.taiphuong.motif.feature.settings.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsViewModel
import dev.taiphuong.motif.feature.settings.impl.choosemodel.ChooseModelScreen
import dev.taiphuong.motif.feature.settings.impl.choosemodel.ChooseModelViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.chooseModelEntry(navigator: Navigator) {
    entry<ChooseModelNavKey> {
        ChooseModelScreen(
            aiModelsViewModel = koinViewModel<AiModelsViewModel>(),
            chooseModelViewModel = koinViewModel<ChooseModelViewModel>(),
            onOpenFeed = { navigator.replaceCurrent(FeedNavKey) },
        )
    }
}

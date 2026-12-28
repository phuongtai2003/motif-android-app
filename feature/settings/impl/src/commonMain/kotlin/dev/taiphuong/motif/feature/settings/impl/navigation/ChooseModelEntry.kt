package dev.taiphuong.motif.feature.settings.impl.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsViewModel
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.withNotificationQuestion
import dev.taiphuong.motif.feature.settings.impl.choosemodel.ChooseModelScreen
import dev.taiphuong.motif.feature.settings.impl.choosemodel.ChooseModelViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.chooseModelEntry(navigator: Navigator) {
    entry<ChooseModelNavKey> {
        val aiModelsViewModel = koinViewModel<AiModelsViewModel>()
        val chooseModelViewModel = koinViewModel<ChooseModelViewModel>()
        val models by aiModelsViewModel.state.collectAsStateWithLifecycle()
        val state by chooseModelViewModel.state.collectAsStateWithLifecycle()
        LaunchedEffect(state.hasLeft) {
            if (state.hasLeft) navigator.replaceCurrent(FeedNavKey)
        }
        ChooseModelScreen(
            models = models,
            isAnswered = state.isAnswered,
            onAction = withNotificationQuestion(aiModelsViewModel::onAction),
            onLeave = chooseModelViewModel::leave,
        )
    }
}

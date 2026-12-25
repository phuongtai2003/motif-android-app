package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey

fun EntryProviderScope<NavKey>.chooseModelEntry(navigator: Navigator) {
    entry<ChooseModelNavKey> {
        val aiModelsViewModel = hiltViewModel<AiModelsViewModel>()
        val chooseModelViewModel = hiltViewModel<ChooseModelViewModel>()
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

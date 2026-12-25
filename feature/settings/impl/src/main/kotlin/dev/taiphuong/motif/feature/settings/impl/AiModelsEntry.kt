package dev.taiphuong.motif.feature.settings.impl

import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey

fun EntryProviderScope<NavKey>.aiModelsEntry(navigator: Navigator) {
    entry<AiModelsNavKey> {
        val viewModel = hiltViewModel<AiModelsViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        AiModelsScreen(
            state = state,
            onAction = withNotificationQuestion(viewModel::onAction),
            onBack = navigator::goBack,
        )
    }
}

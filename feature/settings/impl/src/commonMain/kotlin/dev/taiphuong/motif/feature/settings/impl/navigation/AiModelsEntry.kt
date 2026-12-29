package dev.taiphuong.motif.feature.settings.impl.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsScreen
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsViewModel
import dev.taiphuong.motif.feature.settings.impl.aimodels.component.withNotificationQuestion
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.aiModelsEntry(navigator: Navigator) {
    entry<AiModelsNavKey> {
        val viewModel = koinViewModel<AiModelsViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        AiModelsScreen(
            state = state,
            onAction = withNotificationQuestion(viewModel::onAction),
            onBack = navigator::goBack,
        )
    }
}

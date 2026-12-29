package dev.taiphuong.motif.feature.settings.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.settings.api.AiModelsNavKey
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsScreen
import dev.taiphuong.motif.feature.settings.impl.aimodels.AiModelsViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.aiModelsEntry(navigator: Navigator) {
    entry<AiModelsNavKey> {
        AiModelsScreen(viewModel = koinViewModel<AiModelsViewModel>(), onGoBack = navigator::goBack)
    }
}

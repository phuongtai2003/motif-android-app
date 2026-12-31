package dev.taiphuong.motif.feature.detail.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptScreen
import dev.taiphuong.motif.feature.detail.impl.prompt.PromptViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.promptEntry() {
    entry<PromptNavKey> { key ->
        PromptScreen(viewModel = koinViewModel<PromptViewModel> { parametersOf(key) })
    }
}

package dev.taiphuong.motif.feature.practice.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.detail.api.PromptNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
import dev.taiphuong.motif.feature.practice.impl.PracticeScreen
import dev.taiphuong.motif.feature.practice.impl.PracticeViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.practiceEntry(navigator: Navigator) {
    entry<PracticeNavKey> {
        PracticeScreen(
            viewModel = koinViewModel<PracticeViewModel>(),
            onShowPrompt = { id -> navigator.navigate(PromptNavKey(id)) },
        )
    }
}

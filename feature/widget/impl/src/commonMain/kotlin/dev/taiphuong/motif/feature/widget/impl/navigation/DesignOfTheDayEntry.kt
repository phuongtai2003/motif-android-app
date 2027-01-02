package dev.taiphuong.motif.feature.widget.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.widget.api.DesignOfTheDayNavKey
import dev.taiphuong.motif.feature.widget.impl.designoftheday.DesignOfTheDayScreen
import dev.taiphuong.motif.feature.widget.impl.designoftheday.DesignOfTheDayViewModel
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.designOfTheDayEntry(navigator: Navigator) {
    entry<DesignOfTheDayNavKey> { key ->
        DesignOfTheDayScreen(
            viewModel = koinViewModel<DesignOfTheDayViewModel>(),
            onDismiss = { navigator.goBackFrom(key) },
        )
    }
}

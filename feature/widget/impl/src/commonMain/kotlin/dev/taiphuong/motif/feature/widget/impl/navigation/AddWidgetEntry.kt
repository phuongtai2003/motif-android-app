package dev.taiphuong.motif.feature.widget.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.widget.api.AddWidgetNavKey
import dev.taiphuong.motif.feature.widget.impl.addwidget.AddWidgetScreen
import dev.taiphuong.motif.feature.widget.impl.addwidget.AddWidgetViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

fun EntryProviderScope<NavKey>.addWidgetEntry(navigator: Navigator) {
    entry<AddWidgetNavKey> { key ->
        AddWidgetScreen(
            viewModel = koinViewModel<AddWidgetViewModel> { parametersOf(key) },
            onDismiss = { navigator.goBackFrom(key) },
        )
    }
}

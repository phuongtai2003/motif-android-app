package dev.taiphuong.motif.feature.onboarding.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.onboarding.api.ChangeTasteNavKey
import dev.taiphuong.motif.feature.onboarding.api.StartOverNavKey
import dev.taiphuong.motif.feature.onboarding.api.TastesNavKey
import dev.taiphuong.motif.feature.onboarding.impl.tastes.TastesScreen
import dev.taiphuong.motif.feature.onboarding.impl.tastes.TastesViewModel
import dev.taiphuong.motif.feature.settings.api.SettingsNavKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.tastesEntry(navigator: Navigator) {
    entry<TastesNavKey> {
        val showsTwoPanes = LocalShowsTwoPanes.current
        TastesScreen(
            viewModel = koinViewModel<TastesViewModel>(),
            onShowPart = { navigator.navigate(ChangeTasteNavKey(it)) },
            onShowStartOver = { navigator.navigate(StartOverNavKey) },
            onShowFeed = {
                if (showsTwoPanes) navigator.goBackFrom(SettingsNavKey) else navigator.showAsFirstScreen(FeedNavKey)
            },
            onGoBack = navigator::goBack,
        )
    }
}

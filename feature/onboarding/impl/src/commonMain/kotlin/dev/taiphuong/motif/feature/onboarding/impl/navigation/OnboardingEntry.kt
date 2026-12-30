package dev.taiphuong.motif.feature.onboarding.impl.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.onboarding.api.OnboardingNavKey
import dev.taiphuong.motif.feature.onboarding.impl.OnboardingScreen
import dev.taiphuong.motif.feature.onboarding.impl.OnboardingViewModel
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.onboardingEntry(navigator: Navigator) {
    entry<OnboardingNavKey> {
        OnboardingScreen(
            viewModel = koinViewModel<OnboardingViewModel>(),
            onShowFeed = { navigator.replaceCurrent(FeedNavKey) },
            onShowChooseModel = { navigator.replaceCurrent(ChooseModelNavKey) },
        )
    }
}

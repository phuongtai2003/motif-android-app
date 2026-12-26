package dev.taiphuong.motif

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.benchmark.impl.benchmarkEntry
import dev.taiphuong.motif.feature.detail.impl.detailEntry
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.feedEntry
import dev.taiphuong.motif.feature.library.impl.libraryEntry
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.impl.aiModelsEntry
import dev.taiphuong.motif.feature.settings.impl.appearanceEntry
import dev.taiphuong.motif.feature.settings.impl.chooseModelEntry
import dev.taiphuong.motif.feature.settings.impl.settingsEntry

@Composable
internal fun MotifApp(
    appearance: Appearance,
    startScreen: StartScreen,
    hasTryAgainFailed: Boolean,
    showDeveloperTools: Boolean,
    onTryAgain: () -> Unit,
    onStartFresh: () -> Unit,
) {
    val androidReportsDarkMode = isSystemInDarkTheme()

    MotifTheme(
        darkTheme = appearance.usesDarkMode(androidReportsDarkMode),
        colorTheme = appearance.themeInUse(androidReportsDarkMode),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val startKey = startScreen.navKey()
            if (startKey == null) {
                DatabaseErrorScreen(hasTryAgainFailed, onTryAgain, onStartFresh)
            } else {
                MotifScreens(startKey, showDeveloperTools)
            }
        }
    }
}

@Composable
private fun MotifScreens(startKey: NavKey, showDeveloperTools: Boolean) {
    val backStack = rememberNavBackStack(startKey)
    val navigator = remember(backStack) { Navigator(backStack) }
    val fadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    NavDisplay(
        backStack = backStack,
        onBack = navigator::goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { fade(fadeMotion) },
        popTransitionSpec = { fade(fadeMotion) },
        entryProvider = entryProvider {
            feedEntry(navigator, showModelBenchmark = showDeveloperTools)
            detailEntry(navigator)
            libraryEntry(navigator)
            benchmarkEntry(navigator)
            settingsEntry(navigator)
            appearanceEntry(navigator)
            aiModelsEntry(navigator)
            chooseModelEntry(navigator)
        },
    )
}

private fun StartScreen.navKey(): NavKey? = when (this) {
    StartScreen.DATABASE_ERROR -> null
    StartScreen.CHOOSE_MODEL -> ChooseModelNavKey
    StartScreen.FEED -> FeedNavKey
}

private fun fade(motion: FiniteAnimationSpec<Float>): ContentTransform = fadeIn(motion) togetherWith fadeOut(motion)

package dev.taiphuong.motif.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import dev.taiphuong.motif.core.designsystem.LocalOnStatusBarColor
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.benchmark.impl.navigation.benchmarkEntry
import dev.taiphuong.motif.feature.create.impl.navigation.createEntry
import dev.taiphuong.motif.feature.detail.impl.navigation.detailEntry
import dev.taiphuong.motif.feature.detail.impl.navigation.promptEntry
import dev.taiphuong.motif.feature.detail.impl.navigation.reelEntry
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.navigation.feedEntry
import dev.taiphuong.motif.feature.library.impl.navigation.addToCollectionEntry
import dev.taiphuong.motif.feature.library.impl.navigation.collectionEntry
import dev.taiphuong.motif.feature.library.impl.navigation.collectionListEntry
import dev.taiphuong.motif.feature.library.impl.navigation.historyEntry
import dev.taiphuong.motif.feature.library.impl.navigation.libraryEntry
import dev.taiphuong.motif.feature.onboarding.api.OnboardingNavKey
import dev.taiphuong.motif.feature.onboarding.impl.navigation.changeTasteEntry
import dev.taiphuong.motif.feature.onboarding.impl.navigation.onboardingEntry
import dev.taiphuong.motif.feature.onboarding.impl.navigation.startOverEntry
import dev.taiphuong.motif.feature.onboarding.impl.navigation.tastesEntry
import dev.taiphuong.motif.feature.practice.impl.navigation.practiceEntry
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.impl.navigation.aiModelsEntry
import dev.taiphuong.motif.feature.settings.impl.navigation.appearanceEntry
import dev.taiphuong.motif.feature.settings.impl.navigation.chooseModelEntry
import dev.taiphuong.motif.feature.settings.impl.navigation.settingsEntry
import dev.taiphuong.motif.feature.widget.impl.navigation.addWidgetEntry
import dev.taiphuong.motif.feature.widget.impl.navigation.designOfTheDayEntry
import dev.taiphuong.motif.shared.start.DatabaseErrorContent
import dev.taiphuong.motif.shared.start.MainIntent
import dev.taiphuong.motif.shared.start.StartScreen

private const val HIGHEST_LUMINANCE_FOR_WHITE_ICONS = 0.18f

@Composable
fun MotifApp(
    appearance: Appearance,
    startScreen: StartScreen,
    hasTryAgainFailed: Boolean,
    showDeveloperTools: Boolean,
    onIntent: (MainIntent) -> Unit,
    onDarkStatusBar: (Boolean?) -> Unit = {},
) {
    val systemUsesDarkMode = isSystemInDarkTheme()

    MotifTheme(
        darkTheme = appearance.usesDarkMode(systemUsesDarkMode),
        colorTheme = appearance.themeInUse(systemUsesDarkMode),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val startKey = startScreen.navKey()
            if (startKey == null) {
                DatabaseErrorContent(hasTryAgainFailed, onIntent)
            } else {
                CompositionLocalProvider(
                    LocalOnStatusBarColor provides { color -> onDarkStatusBar(color?.isDark()) },
                ) {
                    Screens(startKey, showDeveloperTools)
                }
                LaunchedEffect(Unit) {
                    withFrameNanos { }
                    onIntent(MainIntent.FirstFrameShown)
                }
            }
        }
    }
}

@Composable
private fun Screens(startKey: NavKey, showDeveloperTools: Boolean) {
    MotifScreens(startKey) { navigator ->
        entryProvider {
            onboardingEntry(navigator)
            changeTasteEntry(navigator)
            startOverEntry(navigator)
            tastesEntry(navigator)
            feedEntry(navigator, showModelBenchmark = showDeveloperTools)
            createEntry(navigator)
            reelEntry(navigator)
            promptEntry()
            detailEntry(navigator)
            libraryEntry(navigator)
            collectionListEntry(navigator)
            historyEntry(navigator)
            collectionEntry(navigator)
            addToCollectionEntry()
            benchmarkEntry(navigator)
            practiceEntry(navigator)
            settingsEntry(navigator)
            appearanceEntry(navigator)
            aiModelsEntry(navigator)
            chooseModelEntry(navigator)
            addWidgetEntry(navigator)
            designOfTheDayEntry(navigator)
        }
    }
}

private fun Color.isDark(): Boolean = luminance() < HIGHEST_LUMINANCE_FOR_WHITE_ICONS

private fun StartScreen.navKey(): NavKey? = when (this) {
    StartScreen.DATABASE_ERROR -> null
    StartScreen.ONBOARDING -> OnboardingNavKey
    StartScreen.CHOOSE_MODEL -> ChooseModelNavKey
    StartScreen.FEED -> FeedNavKey
}

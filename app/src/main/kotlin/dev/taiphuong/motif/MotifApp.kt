package dev.taiphuong.motif

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.benchmark.impl.benchmarkEntry
import dev.taiphuong.motif.feature.detail.impl.detailEntry
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.feedEntry
import dev.taiphuong.motif.feature.library.impl.addtocollection.addToCollectionEntry
import dev.taiphuong.motif.feature.library.impl.collection.collectionEntry
import dev.taiphuong.motif.feature.library.impl.collectionlist.collectionListEntry
import dev.taiphuong.motif.feature.library.impl.saved.libraryEntry
import dev.taiphuong.motif.feature.settings.api.ChooseModelNavKey
import dev.taiphuong.motif.feature.settings.impl.aiModelsEntry
import dev.taiphuong.motif.feature.settings.impl.appearanceEntry
import dev.taiphuong.motif.feature.settings.impl.chooseModelEntry
import dev.taiphuong.motif.feature.settings.impl.settingsEntry
import dev.taiphuong.motif.shared.DatabaseErrorScreen
import dev.taiphuong.motif.shared.StartScreen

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
    val backStacks = rememberBackStacks(startKey)
    val navigator = rememberNavigator(backStacks)

    MotifShell(
        navigator = navigator,
        backStacks = backStacks,
        entryProvider = entryProvider {
            feedEntry(navigator, showModelBenchmark = showDeveloperTools)
            detailEntry(navigator)
            libraryEntry(navigator)
            collectionListEntry(navigator)
            collectionEntry(navigator)
            addToCollectionEntry()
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

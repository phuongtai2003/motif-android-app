package dev.taiphuong.motif.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import dev.taiphuong.motif.core.designsystem.BackButton
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.detail.impl.detailEntry
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.feedEntry
import dev.taiphuong.motif.feature.library.impl.addtocollection.addToCollectionEntry
import dev.taiphuong.motif.feature.library.impl.collection.collectionEntry
import dev.taiphuong.motif.feature.library.impl.collectionlist.collectionListEntry
import dev.taiphuong.motif.feature.library.impl.saved.libraryEntry
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MotifIosApp(
    appearance: Appearance,
    startScreen: StartScreen,
    hasTryAgainFailed: Boolean,
    onTryAgain: () -> Unit,
    onStartFresh: () -> Unit,
) {
    val phoneUsesDarkMode = isSystemInDarkTheme()

    MotifTheme(
        darkTheme = appearance.usesDarkMode(phoneUsesDarkMode),
        colorTheme = appearance.themeInUse(phoneUsesDarkMode),
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (startScreen) {
                StartScreen.DATABASE_ERROR -> DatabaseErrorScreen(hasTryAgainFailed, onTryAgain, onStartFresh)
                StartScreen.CHOOSE_MODEL, StartScreen.FEED -> IosScreens()
            }
        }
    }
}

@Composable
private fun IosScreens() {
    MotifScreens(FeedNavKey) { navigator ->
        entryProvider(
            fallback = { key -> NavEntry(key) { NotOnIosYetScreen(onBack = navigator::goBack) } },
        ) {
            feedEntry(navigator, showModelBenchmark = false)
            detailEntry(navigator)
            libraryEntry(navigator)
            collectionListEntry(navigator)
            collectionEntry(navigator)
            addToCollectionEntry()
        }
    }
}

@Composable
private fun NotOnIosYetScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BackButton(onClick = onBack)
        Text(stringResource(Res.string.not_on_ios_yet))
    }
}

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.taiphuong.motif.core.designsystem.BackButton
import dev.taiphuong.motif.core.designsystem.MotifTheme
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.detail.impl.detailEntry
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.feed.impl.feedEntry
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
                StartScreen.CHOOSE_MODEL, StartScreen.FEED -> MotifScreens()
            }
        }
    }
}

@Composable
private fun MotifScreens() {
    val backStack = rememberNavBackStack(savedNavKeys, FeedNavKey)
    val navigator = remember(backStack) {
        Navigator(mapOf(FeedNavKey to backStack), mutableStateOf(FeedNavKey))
    }

    NavDisplay(
        backStack = backStack,
        onBack = navigator::goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider(
            fallback = { key -> NavEntry(key) { NotOnIosYetScreen(onBack = navigator::goBack) } },
        ) {
            feedEntry(navigator, showModelBenchmark = false)
            detailEntry(navigator)
        },
    )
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

package dev.taiphuong.motif.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.feature.create.api.CreateNavKey
import dev.taiphuong.motif.feature.feed.api.FeedNavKey
import dev.taiphuong.motif.feature.library.api.LibraryNavKey
import dev.taiphuong.motif.feature.practice.api.PracticeNavKey
import dev.taiphuong.motif.shared.navigation.AppDestination
import dev.taiphuong.motif.shared.navigation.MotifNavigation
import dev.taiphuong.motif.shared.navigation.rememberBackStacks
import dev.taiphuong.motif.shared.navigation.rememberNavigator

@Composable
internal fun NavigationPicture(darkTheme: Boolean, modifier: Modifier = Modifier) {
    MotifTheme(darkTheme = darkTheme) {
        MotifNavigation(AppDestination.FEED, isVisible = true, onSelect = {}) {
            ColorClouds(modifier.fillMaxSize())
        }
    }
}

@Composable
internal fun PaneShellPicture(darkTheme: Boolean) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            val backStacks = rememberBackStacks(FeedNavKey)
            MotifShell(
                navigator = rememberNavigator(backStacks, FeedNavKey),
                backStacks = backStacks,
                entryProvider = entryProvider {
                    entry<FeedNavKey> { StandInList() }
                    entry<CreateNavKey> { StandInList() }
                    entry<LibraryNavKey> { StandInList() }
                    entry<PracticeNavKey> { StandInList() }
                },
            )
        }
    }
}

@Composable
private fun StandInList() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.secondaryContainer) {
        Text("List pane", modifier = Modifier.padding(16.dp))
    }
}

package dev.taiphuong.motif.shared

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.navigation.Navigator

@Composable
internal fun MotifShell(
    navigator: Navigator,
    backStacks: Map<NavKey, NavBackStack<NavKey>>,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
) {
    val layout = paneLayout(LocalWindowInfo.current.containerDpSize)
    val entries = rememberEntriesInUse(navigator, backStacks, entryProvider)
    val screenBelowSheets = backStacks.getValue(navigator.destination).screenBelowSheets()
    val sheetStrategy = remember { SheetSceneStrategy() }
    val fadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    MotifNavigation(
        selected = AppDestination.entries.first { it.key == navigator.destination },
        isVisible = showsNavigation(screenBelowSheets, layout),
        onSelect = { navigator.selectDestination(it.key) },
    ) {
        CompositionLocalProvider(LocalShowsTwoPanes provides (layout is PaneLayout.TwoPanes)) {
            NavDisplay(
                entries = entries,
                sceneStrategies = listOf(sheetStrategy, rememberPaneSceneStrategy(layout)),
                onBack = navigator::goBack,
                transitionSpec = { fade(fadeMotion) },
                popTransitionSpec = { fade(fadeMotion) },
            )
        }
    }
}

private fun fade(motion: FiniteAnimationSpec<Float>): ContentTransform = fadeIn(motion) togetherWith fadeOut(motion)

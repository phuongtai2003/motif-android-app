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
import dev.taiphuong.motif.core.designsystem.isKeyboardOpen
import dev.taiphuong.motif.core.navigation.LocalShowsTwoPanes
import dev.taiphuong.motif.core.navigation.Navigator
import dev.taiphuong.motif.shared.navigation.AppDestination
import dev.taiphuong.motif.shared.navigation.MotifNavigation
import dev.taiphuong.motif.shared.navigation.SheetSceneStrategy
import dev.taiphuong.motif.shared.navigation.makesRoomForKeyboard
import dev.taiphuong.motif.shared.navigation.rememberEntriesInUse
import dev.taiphuong.motif.shared.navigation.screenBelowSheets
import dev.taiphuong.motif.shared.navigation.showsNavigation
import dev.taiphuong.motif.shared.pane.PaneLayout
import dev.taiphuong.motif.shared.pane.paneLayout
import dev.taiphuong.motif.shared.pane.rememberPaneSceneStrategy

@Composable
internal fun MotifShell(
    navigator: Navigator,
    backStacks: Map<NavKey, NavBackStack<NavKey>>,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
) {
    val window = LocalWindowInfo.current.containerDpSize
    val layout = paneLayout(window)
    val entries = rememberEntriesInUse(navigator, backStacks, entryProvider)
    val screenBelowSheets = backStacks.getValue(navigator.destination).screenBelowSheets()
    val sheetStrategy = remember { SheetSceneStrategy() }
    val hidesForKeyboard = makesRoomForKeyboard(screenBelowSheets, window) && isKeyboardOpen()
    val fadeMotion = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    MotifNavigation(
        selected = AppDestination.entries.first { it.key == navigator.destination },
        isVisible = showsNavigation(screenBelowSheets, layout) && !hidesForKeyboard,
        onSelect = { navigator.selectDestination(it.key) },
    ) {
        CompositionLocalProvider(LocalShowsTwoPanes provides (layout is PaneLayout.TwoPanes)) {
            NavDisplay(
                entries = entries,
                sceneStrategies = listOf(sheetStrategy, rememberPaneSceneStrategy(layout, screenBelowSheets)),
                onBack = navigator::goBack,
                transitionSpec = { fade(fadeMotion) },
                popTransitionSpec = { fade(fadeMotion) },
            )
        }
    }
}

private fun fade(motion: FiniteAnimationSpec<Float>): ContentTransform = fadeIn(motion) togetherWith fadeOut(motion)

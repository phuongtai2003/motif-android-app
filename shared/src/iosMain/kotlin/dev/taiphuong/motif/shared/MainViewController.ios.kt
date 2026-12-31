package dev.taiphuong.motif.shared

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.shared.start.MainIntent
import dev.taiphuong.motif.shared.start.MainViewModel
import kotlin.experimental.ExperimentalNativeApi
import org.koin.compose.viewmodel.koinViewModel
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController

fun mainViewController(): UIViewController = ComposeUIViewController { StartedApp() }

@OptIn(ExperimentalNativeApi::class)
@Composable
private fun StartedApp() {
    val viewModel = koinViewModel<MainViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val viewController = LocalUIViewController.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onIntent(MainIntent.EnterApp) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onIntent(MainIntent.LeaveApp) }

    val appearance = state.appearance ?: return
    val startScreen = state.startScreen ?: return
    var hasDarkStatusBar by remember { mutableStateOf<Boolean?>(null) }
    val composeReportsDarkMode = isSystemInDarkTheme()
    val modeInUse = remember(appearance.mode, composeReportsDarkMode, hasDarkStatusBar) {
        if (appearance.mode == ThemeMode.SYSTEM) viewController.modeOfPhone() else appearance.mode
    }
    LaunchedEffect(viewController, appearance.mode, modeInUse, hasDarkStatusBar) {
        val modeOfView = if (hasDarkStatusBar == null) appearance.mode else modeInUse
        viewController.view.overrideUserInterfaceStyle = modeOfView.userInterfaceStyle
        viewController.view.window?.overrideUserInterfaceStyle = when (hasDarkStatusBar) {
            null -> appearance.mode
            true -> ThemeMode.DARK
            false -> ThemeMode.LIGHT
        }.userInterfaceStyle
    }
    MotifApp(
        appearance = appearance.copy(mode = modeInUse),
        startScreen = startScreen,
        hasTryAgainFailed = state.hasTryAgainFailed,
        showDeveloperTools = Platform.isDebugBinary,
        onIntent = viewModel::onIntent,
        onDarkStatusBar = { hasDarkStatusBar = it },
    )
}

private fun UIViewController.modeOfPhone(): ThemeMode =
    when (view.window?.screen?.traitCollection?.userInterfaceStyle) {
        UIUserInterfaceStyle.UIUserInterfaceStyleDark -> ThemeMode.DARK
        UIUserInterfaceStyle.UIUserInterfaceStyleLight -> ThemeMode.LIGHT
        else -> ThemeMode.SYSTEM
    }

private val ThemeMode.userInterfaceStyle: UIUserInterfaceStyle
    get() = when (this) {
        ThemeMode.SYSTEM -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
        ThemeMode.LIGHT -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
        ThemeMode.DARK -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
    }

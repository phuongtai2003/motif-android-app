package dev.taiphuong.motif.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.window.ComposeUIViewController
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.model.AppIcon
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.shared.start.MainIntent
import dev.taiphuong.motif.shared.start.MainViewModel
import kotlin.experimental.ExperimentalNativeApi
import org.koin.compose.viewmodel.koinViewModel
import platform.UIKit.NSLayoutConstraint
import platform.UIKit.UIApplication
import platform.UIKit.UIStatusBarStyle
import platform.UIKit.UIStatusBarStyleDarkContent
import platform.UIKit.UIStatusBarStyleDefault
import platform.UIKit.UIStatusBarStyleLightContent
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIViewController
import platform.UIKit.addChildViewController
import platform.UIKit.alternateIconName
import platform.UIKit.bottomAnchor
import platform.UIKit.didMoveToParentViewController
import platform.UIKit.leadingAnchor
import platform.UIKit.setAlternateIconName
import platform.UIKit.topAnchor
import platform.UIKit.trailingAnchor
import platform.UIKit.translatesAutoresizingMaskIntoConstraints

fun mainViewController(): UIViewController = StatusBarViewController().apply {
    contain(ComposeUIViewController { StartedApp(onDarkStatusBar = { hasDarkStatusBar = it }) })
}

internal class StatusBarViewController : UIViewController(nibName = null, bundle = null) {
    var hasDarkStatusBar: Boolean? = null
        set(value) {
            field = value
            setNeedsStatusBarAppearanceUpdate()
        }

    override fun preferredStatusBarStyle(): UIStatusBarStyle = when (hasDarkStatusBar) {
        null -> UIStatusBarStyleDefault
        true -> UIStatusBarStyleLightContent
        false -> UIStatusBarStyleDarkContent
    }

    fun contain(child: UIViewController) {
        addChildViewController(child)
        view.addSubview(child.view)
        child.view.translatesAutoresizingMaskIntoConstraints = false
        NSLayoutConstraint.activateConstraints(
            listOf(
                child.view.topAnchor.constraintEqualToAnchor(view.topAnchor),
                child.view.bottomAnchor.constraintEqualToAnchor(view.bottomAnchor),
                child.view.leadingAnchor.constraintEqualToAnchor(view.leadingAnchor),
                child.view.trailingAnchor.constraintEqualToAnchor(view.trailingAnchor),
            ),
        )
        child.didMoveToParentViewController(this)
    }
}

@OptIn(ExperimentalNativeApi::class)
@Composable
private fun StartedApp(onDarkStatusBar: (Boolean?) -> Unit) {
    val viewModel = koinViewModel<MainViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val viewController = LocalUIViewController.current

    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onIntent(MainIntent.EnterApp) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onIntent(MainIntent.LeaveApp) }

    val appearance = state.appearance ?: return
    val startScreen = state.startScreen ?: return
    LaunchedEffect(viewController, appearance.mode) {
        viewController.view.window?.overrideUserInterfaceStyle = appearance.mode.userInterfaceStyle
    }
    LaunchedEffect(appearance.icon) { UIApplication.sharedApplication.showAppIcon(appearance.icon) }
    MotifApp(
        appearance = appearance,
        startScreen = startScreen,
        hasTryAgainFailed = state.hasTryAgainFailed,
        showDeveloperTools = Platform.isDebugBinary,
        onIntent = viewModel::onIntent,
        onDarkStatusBar = onDarkStatusBar,
    )
}

private val ThemeMode.userInterfaceStyle: UIUserInterfaceStyle
    get() = when (this) {
        ThemeMode.SYSTEM -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
        ThemeMode.LIGHT -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
        ThemeMode.DARK -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
    }

private fun UIApplication.showAppIcon(icon: AppIcon) {
    val iconSet = icon.iconSet
    if (alternateIconName != iconSet) setAlternateIconName(iconSet, completionHandler = null)
}

private val AppIcon.iconSet: String?
    get() = when (this) {
        AppIcon.LIME_SODA -> null
        AppIcon.BUBBLEGUM -> "AppIcon-Bubblegum"
        AppIcon.TANGERINE -> "AppIcon-Tangerine"
        AppIcon.BLUEBERRY -> "AppIcon-Blueberry"
    }

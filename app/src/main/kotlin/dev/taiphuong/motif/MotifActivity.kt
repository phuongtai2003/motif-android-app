package dev.taiphuong.motif

import android.app.ActivityManager
import android.app.UiModeManager
import android.content.pm.ApplicationInfo
import android.graphics.Color
import android.os.Bundle
import android.os.PowerManager
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.shared.MotifApp
import dev.taiphuong.motif.shared.start.MainIntent
import dev.taiphuong.motif.shared.start.MainViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MotifActivity : ComponentActivity() {
    private val viewModel by viewModel<MainViewModel>()

    private val showsDeveloperTools: Boolean
        get() = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0

    override fun onCreate(savedInstanceState: Bundle?) {
        intent.replaceExtras(Bundle.EMPTY)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val androidReportsDarkMode = isSystemInDarkTheme()
            var hasDarkStatusBar by remember { mutableStateOf<Boolean?>(null) }
            val state by viewModel.state.collectAsStateWithLifecycle()
            val appearance = state.appearance
            val startScreen = state.startScreen
            if (appearance == null || startScreen == null) {
                KeepSplashVisible()
            } else {
                val usesDarkMode = appearance.usesDarkMode(androidReportsDarkMode)
                val showsDarkStatusBar = hasDarkStatusBar ?: usesDarkMode
                SideEffect { drawBehindSystemBars(showsDarkStatusBar, usesDarkMode) }
                LaunchedEffect(appearance.mode) { tellAndroidTheMode(appearance.mode) }
                MotifApp(
                    appearance = appearance,
                    startScreen = startScreen,
                    hasTryAgainFailed = state.hasTryAgainFailed,
                    showDeveloperTools = showsDeveloperTools,
                    onIntent = viewModel::onIntent,
                    onDarkStatusBar = { hasDarkStatusBar = it },
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.onIntent(MainIntent.EnterApp)
    }

    override fun onStop() {
        super.onStop()
        if (isChangingConfigurations) return
        viewModel.onIntent(MainIntent.LeaveApp)
        showPickedIconWhenLeft()
    }

    private fun showPickedIconWhenLeft() {
        val appearance = viewModel.state.value.appearance ?: return
        if (isLeftByTheUser()) showAppIcon(appearance.icon)
    }

    private fun isLeftByTheUser(): Boolean {
        val screenIsOn = getSystemService(PowerManager::class.java).isInteractive
        val tasks = getSystemService(ActivityManager::class.java).appTasks
        return screenIsOn && tasks.mapNotNull { it.taskInfo }.none { it.numActivities > 1 }
    }

    private fun drawBehindSystemBars(hasDarkStatusBar: Boolean, hasDarkNavigationBar: Boolean) =
        enableEdgeToEdge(barStyle(hasDarkStatusBar), barStyle(hasDarkNavigationBar))

    private fun barStyle(isDark: Boolean) = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark }

    private fun tellAndroidTheMode(mode: ThemeMode) {
        getSystemService(UiModeManager::class.java).setApplicationNightMode(mode.applicationNightMode)
    }
}

@Composable
private fun KeepSplashVisible() {
    val view = LocalView.current
    DisposableEffect(view) {
        val stopFrame = ViewTreeObserver.OnPreDrawListener { false }
        view.viewTreeObserver.addOnPreDrawListener(stopFrame)
        onDispose { view.viewTreeObserver.removeOnPreDrawListener(stopFrame) }
    }
}

package dev.taiphuong.motif.feature.settings.impl.home

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.component.rememberNotificationQuestion
import dev.taiphuong.motif.feature.settings.impl.component.rememberPhoneSettings
import dev.taiphuong.motif.feature.settings.impl.settings_nightly_not_allowed
import dev.taiphuong.motif.feature.settings.impl.settings_save_failure
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource

private val turnOn = SettingsIntent.TurnNightlyDesigns(isOn = true)

@Composable
internal fun SettingsScreen(viewModel: SettingsViewModel, onNavigate: (NavKey) -> Unit, onGoBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val askAndTurnOn = rememberNotificationQuestion { viewModel.onIntent(turnOn) }
    SettingsEffects(viewModel.effects, snackbarHostState, onNavigate, onGoBack)
    SettingsContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = { intent -> if (intent == turnOn) askAndTurnOn() else viewModel.onIntent(intent) },
    )
}

@Composable
private fun SettingsEffects(
    effects: Flow<SettingsEffect>,
    snackbarHostState: SnackbarHostState,
    onNavigate: (NavKey) -> Unit,
    onGoBack: () -> Unit,
) {
    val saveFailure = stringResource(Res.string.settings_save_failure)
    val notAllowed = stringResource(Res.string.settings_nightly_not_allowed)
    val snackbarScope = rememberCoroutineScope()
    val openPhoneSettings = rememberPhoneSettings()
    CollectEffects(effects) { effect ->
        when (effect) {
            is SettingsEffect.Navigate -> onNavigate(effect.key)
            SettingsEffect.ShowSaveFailure -> snackbarScope.showMessage(snackbarHostState, saveFailure)
            SettingsEffect.ShowNotAllowed -> snackbarScope.showMessage(snackbarHostState, notAllowed)
            SettingsEffect.OpenPhoneSettings -> openPhoneSettings()
            SettingsEffect.GoBack -> onGoBack()
        }
    }
}

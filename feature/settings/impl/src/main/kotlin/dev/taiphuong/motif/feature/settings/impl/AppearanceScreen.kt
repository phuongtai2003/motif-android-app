package dev.taiphuong.motif.feature.settings.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.BackButton
import dev.taiphuong.motif.core.designsystem.ChoiceButtons
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance

@Composable
internal fun AppearanceScreen(
    state: AppearanceUiState,
    onModePick: (ThemeMode) -> Unit,
    onLightThemePick: (ColorTheme) -> Unit,
    onDarkThemePick: (ColorTheme) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { AppearanceTopBar(onBack) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        if (state.appearance != null) {
            AppearanceGroups(
                appearance = state.appearance,
                onModePick = onModePick,
                onLightThemePick = onLightThemePick,
                onDarkThemePick = onDarkThemePick,
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding)
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun AppearanceTopBar(onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.settings_appearance),
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
        },
        navigationIcon = { BackButton(onClick = onBack) },
    )
}

@Composable
private fun AppearanceGroups(
    appearance: Appearance,
    onModePick: (ThemeMode) -> Unit,
    onLightThemePick: (ColorTheme) -> Unit,
    onDarkThemePick: (ColorTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        ModeGroup(pickedMode = appearance.mode, onModePick = onModePick)
        ThemeList(
            heading = stringResource(R.string.settings_light_theme),
            isForDarkMode = false,
            pickedTheme = appearance.lightTheme,
            onThemePick = onLightThemePick,
        )
        ThemeList(
            heading = stringResource(R.string.settings_dark_theme),
            isForDarkMode = true,
            pickedTheme = appearance.darkTheme,
            onThemePick = onDarkThemePick,
        )
    }
}

@Composable
private fun ModeGroup(pickedMode: ThemeMode, onModePick: (ThemeMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GroupHeading(stringResource(R.string.settings_mode))
        ChoiceButtons(
            labels = ThemeMode.entries.map { stringResource(it.label) },
            selectedIndex = pickedMode.ordinal,
            onSelect = { onModePick(ThemeMode.entries[it]) },
        )
    }
}

@Composable
internal fun GroupHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmallEmphasized,
        modifier = Modifier.semantics { heading() },
    )
}

@get:StringRes
private val ThemeMode.label: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.settings_mode_system
        ThemeMode.LIGHT -> R.string.settings_mode_light
        ThemeMode.DARK -> R.string.settings_mode_dark
    }

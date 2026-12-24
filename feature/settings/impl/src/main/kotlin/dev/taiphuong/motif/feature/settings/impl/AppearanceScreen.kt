package dev.taiphuong.motif.feature.settings.impl

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.BackButton
import dev.taiphuong.motif.core.designsystem.ChoiceButtons
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.domain.settings.Appearance
import kotlinx.coroutines.launch

private val WideScreenMinWidth = 600.dp
private val SectionGap = 24.dp

@Composable
internal fun AppearanceScreen(
    state: AppearanceUiState,
    onModePick: (ThemeMode) -> Unit,
    onLightThemePick: (ColorTheme) -> Unit,
    onDarkThemePick: (ColorTheme) -> Unit,
    onSaveFailureDismiss: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    SaveFailureMessage(state.showsSaveFailure, snackbarHostState, onSaveFailureDismiss)
    Scaffold(
        modifier = modifier,
        topBar = { AppearanceTopBar(onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        if (state.appearance != null) {
            TilesAndGroups(
                tiles = { tilesModifier ->
                    PreviewTiles(state.appearance.lightTheme, state.appearance.darkTheme, tilesModifier)
                },
                groups = { groupsModifier ->
                    AppearanceGroups(
                        appearance = state.appearance,
                        onModePick = onModePick,
                        onLightThemePick = onLightThemePick,
                        onDarkThemePick = onDarkThemePick,
                        modifier = groupsModifier,
                    )
                },
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(contentPadding)
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun SaveFailureMessage(
    showsSaveFailure: Boolean,
    snackbarHostState: SnackbarHostState,
    onSaveFailureDismiss: () -> Unit,
) {
    val message = stringResource(R.string.settings_save_failure)
    val messageScope = rememberCoroutineScope()
    LaunchedEffect(showsSaveFailure) {
        if (showsSaveFailure) {
            messageScope.launch { snackbarHostState.showSnackbar(message) }
            onSaveFailureDismiss()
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
        modifier = Modifier.background(MaterialTheme.colorScheme.background),
        navigationIcon = { BackButton(onClick = onBack) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent,
        ),
    )
}

@Composable
private fun TilesAndGroups(
    tiles: @Composable (Modifier) -> Unit,
    groups: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints {
        if (maxWidth >= WideScreenMinWidth) {
            Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(SectionGap)) {
                tiles(Modifier.weight(1f))
                groups(Modifier.weight(1f))
            }
        } else {
            Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SectionGap)) {
                tiles(Modifier)
                groups(Modifier)
            }
        }
    }
}

@Composable
private fun AppearanceGroups(
    appearance: Appearance,
    onModePick: (ThemeMode) -> Unit,
    onLightThemePick: (ColorTheme) -> Unit,
    onDarkThemePick: (ColorTheme) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SectionGap)) {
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

package dev.taiphuong.motif.feature.settings.impl.appearance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.component.ChoiceButtons
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.designsystem.settings.SettingsTopBar
import dev.taiphuong.motif.core.model.ColorTheme
import dev.taiphuong.motif.core.model.ThemeMode
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.domain.settings.Appearance
import dev.taiphuong.motif.feature.settings.impl.Res
import dev.taiphuong.motif.feature.settings.impl.appearance.component.AppIconList
import dev.taiphuong.motif.feature.settings.impl.appearance.component.GroupHeading
import dev.taiphuong.motif.feature.settings.impl.appearance.component.PreviewTiles
import dev.taiphuong.motif.feature.settings.impl.appearance.component.ThemeList
import dev.taiphuong.motif.feature.settings.impl.settings_appearance
import dev.taiphuong.motif.feature.settings.impl.settings_dark_theme
import dev.taiphuong.motif.feature.settings.impl.settings_light_theme
import dev.taiphuong.motif.feature.settings.impl.settings_mode
import dev.taiphuong.motif.feature.settings.impl.settings_mode_dark
import dev.taiphuong.motif.feature.settings.impl.settings_mode_light
import dev.taiphuong.motif.feature.settings.impl.settings_mode_system
import dev.taiphuong.motif.feature.settings.impl.settings_save_failure
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val WideScreenMinWidth = 600.dp
private val SectionGap = 24.dp

@Composable
internal fun AppearanceScreen(viewModel: AppearanceViewModel, onGoBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    AppearanceEffects(viewModel.effects, snackbarHostState, onGoBack)
    AppearanceContent(state = state, snackbarHostState = snackbarHostState, onIntent = viewModel::onIntent)
}

@Composable
private fun AppearanceEffects(
    effects: Flow<AppearanceEffect>,
    snackbarHostState: SnackbarHostState,
    onGoBack: () -> Unit,
) {
    val saveFailure = stringResource(Res.string.settings_save_failure)
    val snackbarScope = rememberCoroutineScope()
    CollectEffects(effects) { effect ->
        when (effect) {
            AppearanceEffect.ShowSaveFailure -> snackbarScope.showMessage(snackbarHostState, saveFailure)
            AppearanceEffect.GoBack -> onGoBack()
        }
    }
}

@Composable
internal fun AppearanceContent(
    state: AppearanceUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (AppearanceIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            SettingsTopBar(stringResource(Res.string.settings_appearance)) { onIntent(AppearanceIntent.GoBack) }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { contentPadding ->
        if (state.appearance != null) {
            TilesAndGroups(
                tiles = { tilesModifier ->
                    PreviewTiles(state.appearance.lightTheme, state.appearance.darkTheme, tilesModifier)
                },
                groups = { groupsModifier ->
                    AppearanceGroups(state.appearance, onIntent, groupsModifier)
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
    onIntent: (AppearanceIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SectionGap)) {
        ModeGroup(appearance.mode) { onIntent(AppearanceIntent.PickMode(it)) }
        ThemeList(
            heading = stringResource(Res.string.settings_light_theme),
            isForDarkMode = false,
            pickedTheme = appearance.lightTheme,
            onThemePick = { onIntent(AppearanceIntent.PickLightTheme(it)) },
        )
        ThemeList(
            heading = stringResource(Res.string.settings_dark_theme),
            isForDarkMode = true,
            pickedTheme = appearance.darkTheme,
            onThemePick = { onIntent(AppearanceIntent.PickDarkTheme(it)) },
        )
        AppIconList(appearance.icon) { onIntent(AppearanceIntent.PickIcon(it)) }
    }
}

@Composable
private fun ModeGroup(pickedMode: ThemeMode, onModePick: (ThemeMode) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GroupHeading(stringResource(Res.string.settings_mode))
        ChoiceButtons(
            labels = ThemeMode.entries.map { stringResource(it.label) },
            selectedIndex = pickedMode.ordinal,
            onSelect = { onModePick(ThemeMode.entries[it]) },
        )
    }
}

private val ThemeMode.label: StringResource
    get() = when (this) {
        ThemeMode.SYSTEM -> Res.string.settings_mode_system
        ThemeMode.LIGHT -> Res.string.settings_mode_light
        ThemeMode.DARK -> Res.string.settings_mode_dark
    }

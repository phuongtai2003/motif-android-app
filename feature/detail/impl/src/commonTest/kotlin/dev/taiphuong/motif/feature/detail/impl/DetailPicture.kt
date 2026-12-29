package dev.taiphuong.motif.feature.detail.impl

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.rule.compilePrompt

internal val musicCardDesign = sampleDesign(1, "Tidal Glass")
internal val musicCardState = stateOf(musicCardDesign.recipe)
internal val savedState = musicCardState.copy(design = musicCardDesign.copy(isSaved = true))
internal val notFoundState = DetailUiState(isLoading = false)
internal val smoothPressState = stateOf(
    musicCardDesign.recipe.copy(
        tokens = musicCardDesign.recipe.tokens + ("pressEase" to TokenValue.Option("smooth")),
    ),
)
internal val stateWithLocks = smoothPressState.copy(
    lockedTokens = setOf("bg", "surface", "primary", "accent", "text", "radius", "font", "pressDuration"),
    isTemplateLocked = false,
)

@Composable
internal fun DetailPicture(
    state: DetailUiState,
    darkTheme: Boolean,
    showsBack: Boolean = true,
    tabletopFold: Rect? = null,
) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            DetailContent(
                state = state,
                snackbarHostState = remember { SnackbarHostState() },
                showsBack = showsBack,
                tabletopFold = tabletopFold,
                onIntent = {},
            )
        }
    }
}

private fun stateOf(recipe: Recipe) = DetailUiState(
    design = musicCardDesign,
    recipe = recipe.resolved(musicCard03),
    manifest = musicCard03,
    swatches = recipe.resolved(musicCard03).distinctColors(),
    prompt = compilePrompt(recipe, musicCard03, sampleTokenWording, includeScreenSizes = true),
    isLoading = false,
)

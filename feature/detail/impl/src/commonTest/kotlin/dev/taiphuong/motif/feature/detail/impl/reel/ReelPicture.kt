package dev.taiphuong.motif.feature.detail.impl.reel

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.core.render.widget.LocalClock
import dev.taiphuong.motif.core.testing.fixture.ctaButton01
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleClock
import dev.taiphuong.motif.core.testing.fixture.sampleDesign
import dev.taiphuong.motif.core.ui.previewDesigns
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.feature.detail.impl.brothBuddyState
import dev.taiphuong.motif.feature.detail.impl.widgetState

private val card = sampleDesign(1, "Tidal Glass")
private val button = previewDesigns[1]

internal val cardPage = ReelDesign(
    design = card.copy(
        recipe = card.recipe.copy(tags = listOf("music", "glassmorphism", "cool")).resolved(musicCard03),
    ),
    manifest = musicCard03,
)
internal val buttonPage = ReelDesign(
    design = Design(button.id, button.recipe.copy(title = button.title, tags = listOf("food", "playful", "warm"))),
    manifest = ctaButton01,
)
internal val blocksPage = ReelDesign(
    design = checkNotNull(brothBuddyState.design),
    manifest = checkNotNull(brothBuddyState.manifest),
)
internal val widgetPage = ReelDesign(
    design = checkNotNull(widgetState.design),
    manifest = checkNotNull(widgetState.manifest),
)

internal fun reelOf(vararg pages: ReelDesign, shown: Int = 0) =
    ReelUiState(ids = pages.map { it.design.id }, shown = shown, designs = pages.associateBy { it.design.id })

internal fun ReelDesign.saved() = copy(design = design.copy(isSaved = true))

internal val pageWithoutDesign = ReelUiState(ids = listOf(DesignId(1)), designs = mapOf(DesignId(1) to null))

@Composable
internal fun ReelPicture(state: ReelUiState, darkTheme: Boolean, showsBack: Boolean = true) {
    MotifTheme(darkTheme = darkTheme) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CompositionLocalProvider(LocalClock provides sampleClock) {
                ReelContent(
                    state = state,
                    snackbarHostState = remember { SnackbarHostState() },
                    showsBack = showsBack,
                    onIntent = {},
                )
            }
        }
    }
}

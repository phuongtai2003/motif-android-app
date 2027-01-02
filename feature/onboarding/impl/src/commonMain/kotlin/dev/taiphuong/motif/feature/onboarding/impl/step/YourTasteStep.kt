package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.component.MotifLoadingIndicator
import dev.taiphuong.motif.core.designsystem.text.focusedHeading
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.ui.AtLeastColumns
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.OnboardingStep
import dev.taiphuong.motif.feature.onboarding.impl.OnboardingUiState
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.ButtonBar
import dev.taiphuong.motif.feature.onboarding.impl.component.ContentMaxWidth
import dev.taiphuong.motif.feature.onboarding.impl.component.ScaffoldWithClouds
import dev.taiphuong.motif.feature.onboarding.impl.component.ScreenPadding
import dev.taiphuong.motif.feature.onboarding.impl.component.TasteLine
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_done
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_taste_title
import org.jetbrains.compose.resources.stringResource

private val GridGap = 12.dp

@Composable
internal fun YourTasteStep(
    state: OnboardingUiState,
    isLow: Boolean,
    snackbarHostState: SnackbarHostState,
    onChange: (OnboardingStep) -> Unit,
    onFinish: () -> Unit,
) {
    val canFinish = state.tasteDesigns.isNotEmpty() && !state.isFinishing
    ScaffoldWithClouds(
        snackbarHostState = snackbarHostState,
        bottomBar = {
            if (!isLow) ButtonBar { FinishButton(canFinish, onFinish, Modifier.fillMaxWidth()) }
        },
    ) { barPadding ->
        LazyVerticalGrid(
            columns = AtLeastColumns(),
            modifier = Modifier
                .fillMaxSize()
                .padding(barPadding)
                .wrapContentWidth()
                .widthIn(max = ContentMaxWidth + ScreenPadding * 2),
            contentPadding = PaddingValues(ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(GridGap),
            horizontalArrangement = Arrangement.spacedBy(GridGap),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                TasteHeader(state, onChange) {
                    if (isLow) FinishButton(canFinish, onFinish)
                }
            }
            items(state.tasteDesigns) { design -> TasteDesign(design) }
            if (state.tasteDesigns.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    MotifLoadingIndicator(Modifier.padding(ScreenPadding).wrapContentSize())
                }
            }
        }
    }
}

@Composable
private fun FinishButton(canFinish: Boolean, onFinish: () -> Unit, modifier: Modifier = Modifier) {
    MainButton(onClick = onFinish, modifier = modifier, enabled = canFinish) {
        Text(stringResource(Res.string.onboarding_taste_done))
    }
}

@Composable
private fun TasteHeader(state: OnboardingUiState, onChange: (OnboardingStep) -> Unit, button: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.onboarding_taste_title),
                modifier = Modifier.weight(1f).focusedHeading(),
                style = MaterialTheme.typography.headlineMediumEmphasized,
            )
            button()
        }
        TasteLine(state.picks, state.feel, onChange)
    }
}

@Composable
private fun TasteDesign(design: Recipe) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DesignPreview(design, Modifier.clip(MaterialTheme.shapes.large))
            Text(
                text = design.title,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                style = MaterialTheme.typography.titleSmallEmphasized,
            )
        }
    }
}

package dev.taiphuong.motif.feature.widget.impl.designoftheday

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.taiphuong.motif.core.designsystem.component.showMessage
import dev.taiphuong.motif.core.navigation.CollectEffects
import dev.taiphuong.motif.core.render.DesignOfTheDayPage
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.domain.widget.model.DayDesign
import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.component.ByHandSteps
import dev.taiphuong.motif.feature.widget.impl.component.WideWidgetCard
import dev.taiphuong.motif.feature.widget.impl.component.WidgetSheet
import dev.taiphuong.motif.feature.widget.impl.component.byHandTexts
import dev.taiphuong.motif.feature.widget.impl.component.sheetPadding
import dev.taiphuong.motif.feature.widget.impl.widget_add_to_home_screen
import dev.taiphuong.motif.feature.widget.impl.widget_could_not_make
import dev.taiphuong.motif.feature.widget.impl.widget_design_of_the_day
import dev.taiphuong.motif.feature.widget.impl.widget_design_of_the_day_body
import dev.taiphuong.motif.feature.widget.impl.widget_save_a_design_first
import org.jetbrains.compose.resources.stringResource

private val DesignWidth = 72.dp
private val DesignShape = RoundedCornerShape(12.dp)

@Composable
internal fun DesignOfTheDayScreen(viewModel: DesignOfTheDayViewModel, onDismiss: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val failureText = stringResource(Res.string.widget_could_not_make)
    val scope = rememberCoroutineScope()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            DesignOfTheDayEffect.Dismiss -> onDismiss()
            DesignOfTheDayEffect.ShowFailure -> scope.showMessage(snackbarHostState, failureText)
        }
    }
    DesignOfTheDayContent(state, snackbarHostState, viewModel::onIntent)
}

@Composable
internal fun DesignOfTheDayContent(
    state: DesignOfTheDayUiState,
    snackbarHostState: SnackbarHostState,
    onIntent: (DesignOfTheDayIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val designs = state.designs ?: return
    val newest = designs.firstOrNull()
    WidgetSheet(snackbarHostState, modifier) {
        if (newest != null && state.isByHand) {
            val title = stringResource(Res.string.widget_design_of_the_day)
            ByHandSteps(byHandTexts(title, showsSavedDesigns = true), Modifier.sheetPadding()) { WidgetCard(newest) }
        } else {
            Explanation()
            if (newest == null) {
                NoDesign()
            } else {
                WidgetCard(newest, Modifier.sheetPadding())
                DesignRow(designs)
                AddButton(isEnabled = !state.isAdding, onClick = { onIntent(DesignOfTheDayIntent.Add) })
            }
        }
    }
}

@Composable
private fun Explanation() {
    Text(
        text = stringResource(Res.string.widget_design_of_the_day),
        modifier = Modifier.sheetPadding().semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
    Text(
        text = stringResource(Res.string.widget_design_of_the_day_body),
        modifier = Modifier.sheetPadding(),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun NoDesign() {
    Text(
        text = stringResource(Res.string.widget_save_a_design_first),
        modifier = Modifier.sheetPadding(),
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun WidgetCard(design: DayDesign, modifier: Modifier = Modifier) = WideWidgetCard(modifier) { area, shape ->
    DesignOfTheDayPage(design.recipe, area, shape)
}

@Composable
private fun DesignRow(designs: List<DayDesign>) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).sheetPadding(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        designs.forEach { design ->
            key(design.id) { DesignPreview(design.recipe, Modifier.width(DesignWidth).clip(DesignShape)) }
        }
    }
}

@Composable
private fun AddButton(isEnabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.sheetPadding().fillMaxWidth().heightIn(min = 48.dp),
        enabled = isEnabled,
    ) {
        Text(stringResource(Res.string.widget_add_to_home_screen))
    }
}

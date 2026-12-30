package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.MotifBusyProgressBar
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.domain.design.model.ComponentType
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.feature.create.impl.CreateIntent
import dev.taiphuong.motif.feature.create.impl.CreateProblem
import dev.taiphuong.motif.feature.create.impl.CreateRequest
import dev.taiphuong.motif.feature.create.impl.CreateUiState
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.create_bad_answer
import dev.taiphuong.motif.feature.create.impl.create_bad_answer_text
import dev.taiphuong.motif.feature.create.impl.create_cancel
import dev.taiphuong.motif.feature.create.impl.create_hung
import dev.taiphuong.motif.feature.create.impl.create_hung_text
import dev.taiphuong.motif.feature.create.impl.create_make
import dev.taiphuong.motif.feature.create.impl.create_make_again
import dev.taiphuong.motif.feature.create.impl.create_make_button
import dev.taiphuong.motif.feature.create.impl.create_make_card
import dev.taiphuong.motif.feature.create.impl.create_making
import dev.taiphuong.motif.feature.create.impl.create_no_chart
import dev.taiphuong.motif.feature.create.impl.create_no_date_picker
import dev.taiphuong.motif.feature.create.impl.create_no_empty_state
import dev.taiphuong.motif.feature.create.impl.create_no_input
import dev.taiphuong.motif.feature.create.impl.create_no_list
import dev.taiphuong.motif.feature.create.impl.create_no_loader
import dev.taiphuong.motif.feature.create.impl.create_no_memory
import dev.taiphuong.motif.feature.create.impl.create_no_memory_text
import dev.taiphuong.motif.feature.create.impl.create_no_model
import dev.taiphuong.motif.feature.create.impl.create_no_model_text
import dev.taiphuong.motif.feature.create.impl.create_no_navigation
import dev.taiphuong.motif.feature.create.impl.create_no_space
import dev.taiphuong.motif.feature.create.impl.create_no_space_text
import dev.taiphuong.motif.feature.create.impl.create_no_template_text
import dev.taiphuong.motif.feature.create.impl.create_no_toggle
import dev.taiphuong.motif.feature.create.impl.create_not_stored
import dev.taiphuong.motif.feature.create.impl.create_not_stored_text
import dev.taiphuong.motif.feature.create.impl.create_open_models
import dev.taiphuong.motif.feature.create.impl.create_reading
import dev.taiphuong.motif.feature.create.impl.create_reading_first
import dev.taiphuong.motif.feature.create.impl.create_retry
import dev.taiphuong.motif.feature.create.impl.create_saved
import dev.taiphuong.motif.feature.create.impl.create_timed_out
import dev.taiphuong.motif.feature.create.impl.create_timed_out_text
import dev.taiphuong.motif.feature.create.impl.create_unknown
import dev.taiphuong.motif.feature.create.impl.create_unknown_text
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val PreviewWidth = 80.dp

private data class PanelTexts(val title: StringResource, val text: StringResource, val actions: List<PanelAction>)

private enum class PanelAction(val label: StringResource, val intent: CreateIntent, val isTonal: Boolean = false) {
    RETRY(Res.string.create_retry, CreateIntent.Make),
    OPEN_MODELS(Res.string.create_open_models, CreateIntent.OpenModels),
    MAKE_CARD(Res.string.create_make_card, CreateIntent.MakeAs(ComponentType.CARD), isTonal = true),
    MAKE_BUTTON(Res.string.create_make_button, CreateIntent.MakeAs(ComponentType.BUTTON), isTonal = true),
}

private val noModelTexts =
    PanelTexts(Res.string.create_no_model, Res.string.create_no_model_text, listOf(PanelAction.OPEN_MODELS))

private val templateActions = listOf(PanelAction.MAKE_CARD, PanelAction.MAKE_BUTTON)

@Composable
internal fun RequestPanel(state: CreateUiState, onIntent: (CreateIntent) -> Unit, modifier: Modifier = Modifier) {
    val request = state.shownRequest
    if (state.needsModel) {
        Panel(modifier) { TextsPart(noModelTexts, onIntent) }
    } else if (state.chooser != null) {
        Panel(modifier) { WideMakeButton(isAgain = request is CreateRequest.Done, onIntent) }
    } else if (request != null) {
        Panel(modifier) { RequestPart(request, onIntent) }
    }
}

@Composable
private fun Panel(modifier: Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        content = content,
    )
}

@Composable
private fun RequestPart(request: CreateRequest, onIntent: (CreateIntent) -> Unit) {
    when (request) {
        is CreateRequest.Reading ->
            StepPart(
                title = stringResource(Res.string.create_reading),
                text = stringResource(Res.string.create_reading_first),
                onCancel = { onIntent(CreateIntent.Cancel) },
            )

        is CreateRequest.Making ->
            StepPart(
                title = stringResource(Res.string.create_making),
                text = null,
                onCancel = { onIntent(CreateIntent.Cancel) },
            )

        is CreateRequest.Canceled -> WideMakeButton(isAgain = false, onIntent)

        is CreateRequest.Done -> DonePart(request.design, onIntent)

        is CreateRequest.Failed -> TextsPart(request.problem.texts(), onIntent)
    }
}

@Composable
private fun WideMakeButton(isAgain: Boolean, onIntent: (CreateIntent) -> Unit) {
    Button(onClick = { onIntent(CreateIntent.Make) }, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
        Text(stringResource(if (isAgain) Res.string.create_make_again else Res.string.create_make))
    }
}

@Composable
private fun StepPart(title: String, text: String?, onCancel: () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                Text(title, style = MaterialTheme.typography.titleMediumEmphasized)
                if (text != null) SecondText(text)
            }
            FilledTonalButton(onClick = onCancel) { Text(stringResource(Res.string.create_cancel)) }
        }
        MotifBusyProgressBar(Modifier.fillMaxWidth())
    }
}

@Composable
private fun DonePart(design: DesignCell, onIntent: (CreateIntent) -> Unit) {
    Row(
        modifier = Modifier.padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(PreviewWidth)
                .clip(MaterialTheme.shapes.large)
                .clickable(role = Role.Button) { onIntent(CreateIntent.OpenDesign) }
                .semantics { contentDescription = design.title },
        ) {
            DesignPreview(design.recipe)
        }
        Column(Modifier.weight(1f)) {
            Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                Text(design.title, style = MaterialTheme.typography.titleMediumEmphasized)
                if (design.isSaved) SecondText(stringResource(Res.string.create_saved))
            }
            Button(onClick = { onIntent(CreateIntent.Make) }, modifier = Modifier.padding(top = 8.dp)) {
                Text(stringResource(Res.string.create_make_again))
            }
        }
    }
}

@Composable
private fun TextsPart(texts: PanelTexts, onIntent: (CreateIntent) -> Unit) {
    Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
            Text(stringResource(texts.title), style = MaterialTheme.typography.titleLargeEmphasized)
            SecondText(stringResource(texts.text))
        }
        if (texts.actions.isNotEmpty()) {
            FlowRow(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                texts.actions.forEach { action -> ActionButton(action, onIntent) }
            }
        }
    }
}

@Composable
private fun ActionButton(action: PanelAction, onIntent: (CreateIntent) -> Unit) {
    val onClick = { onIntent(action.intent) }
    if (action.isTonal) {
        FilledTonalButton(onClick) { Text(stringResource(action.label)) }
    } else {
        Button(onClick) { Text(stringResource(action.label)) }
    }
}

@Composable
private fun SecondText(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}

private fun CreateProblem.texts(): PanelTexts = when (this) {
    is CreateProblem.Model -> reason.texts()

    is CreateProblem.NoTemplate ->
        PanelTexts(component.noTemplateTitle(), Res.string.create_no_template_text, templateActions)

    CreateProblem.NotStored ->
        PanelTexts(Res.string.create_not_stored, Res.string.create_not_stored_text, listOf(PanelAction.RETRY))
}

private fun FailureReason.texts(): PanelTexts = when (this) {
    FailureReason.MODEL_MISSING -> noModelTexts

    FailureReason.OUT_OF_MEMORY ->
        PanelTexts(Res.string.create_no_memory, Res.string.create_no_memory_text, listOf(PanelAction.RETRY))

    FailureReason.NO_SPACE ->
        PanelTexts(Res.string.create_no_space, Res.string.create_no_space_text, listOf(PanelAction.RETRY))

    FailureReason.TIMED_OUT ->
        PanelTexts(Res.string.create_timed_out, Res.string.create_timed_out_text, listOf(PanelAction.RETRY))

    FailureReason.ENGINE_HUNG ->
        PanelTexts(Res.string.create_hung, Res.string.create_hung_text, actions = emptyList())

    FailureReason.INVALID_OUTPUT ->
        PanelTexts(Res.string.create_bad_answer, Res.string.create_bad_answer_text, listOf(PanelAction.RETRY))

    FailureReason.UNKNOWN ->
        PanelTexts(Res.string.create_unknown, Res.string.create_unknown_text, listOf(PanelAction.RETRY))
}

private fun ComponentType.noTemplateTitle(): StringResource = when (this) {
    ComponentType.CARD, ComponentType.BUTTON -> Res.string.create_unknown
    ComponentType.INPUT -> Res.string.create_no_input
    ComponentType.TOGGLE -> Res.string.create_no_toggle
    ComponentType.NAVIGATION -> Res.string.create_no_navigation
    ComponentType.LIST -> Res.string.create_no_list
    ComponentType.CHART -> Res.string.create_no_chart
    ComponentType.LOADER -> Res.string.create_no_loader
    ComponentType.DATE_PICKER -> Res.string.create_no_date_picker
    ComponentType.EMPTY_STATE -> Res.string.create_no_empty_state
}

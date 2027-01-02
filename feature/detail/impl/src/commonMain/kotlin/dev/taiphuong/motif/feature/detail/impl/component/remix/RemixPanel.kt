package dev.taiphuong.motif.feature.detail.impl.component.remix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.button.RoundButton
import dev.taiphuong.motif.core.designsystem.button.SoftButton
import dev.taiphuong.motif.core.designsystem.component.MotifBusyProgressBar
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.model.DesignId
import dev.taiphuong.motif.domain.design.repository.DesignVersion
import dev.taiphuong.motif.domain.generation.remix.RemixWish
import dev.taiphuong.motif.feature.detail.impl.DetailIntent
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.CancelRemix
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.OpenAiModels
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.Remix
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.SetRemixText
import dev.taiphuong.motif.feature.detail.impl.DetailIntent.ShowVersion
import dev.taiphuong.motif.feature.detail.impl.RemixProblem
import dev.taiphuong.motif.feature.detail.impl.RemixUiState
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.component.RoomForShuffleButton
import dev.taiphuong.motif.feature.detail.impl.component.panel.Panel
import dev.taiphuong.motif.feature.detail.impl.component.panel.PanelHeading
import dev.taiphuong.motif.feature.detail.impl.component.staysAboveKeyboard
import dev.taiphuong.motif.feature.detail.impl.detail_remix
import dev.taiphuong.motif.feature.detail.impl.detail_remix_bolder
import dev.taiphuong.motif.feature.detail.impl.detail_remix_calmer
import dev.taiphuong.motif.feature.detail.impl.detail_remix_cancel
import dev.taiphuong.motif.feature.detail.impl.detail_remix_darker
import dev.taiphuong.motif.feature.detail.impl.detail_remix_failed
import dev.taiphuong.motif.feature.detail.impl.detail_remix_hint
import dev.taiphuong.motif.feature.detail.impl.detail_remix_hung
import dev.taiphuong.motif.feature.detail.impl.detail_remix_lighter
import dev.taiphuong.motif.feature.detail.impl.detail_remix_more_playful
import dev.taiphuong.motif.feature.detail.impl.detail_remix_no_memory
import dev.taiphuong.motif.feature.detail.impl.detail_remix_no_model
import dev.taiphuong.motif.feature.detail.impl.detail_remix_no_space
import dev.taiphuong.motif.feature.detail.impl.detail_remix_not_stored
import dev.taiphuong.motif.feature.detail.impl.detail_remix_nothing_changed
import dev.taiphuong.motif.feature.detail.impl.detail_remix_nothing_changed_locks
import dev.taiphuong.motif.feature.detail.impl.detail_remix_open_models
import dev.taiphuong.motif.feature.detail.impl.detail_remix_too_slow
import dev.taiphuong.motif.feature.detail.impl.detail_remix_warmer
import dev.taiphuong.motif.feature.detail.impl.detail_remix_working
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val MILLIS_BEFORE_WISHES_TAKE_TAPS = 500L

@Composable
internal fun RemixPanel(
    versions: List<DesignVersion>,
    shownDesign: DesignId?,
    remix: RemixUiState,
    onIntent: (DetailIntent) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val onWish = { wish: String ->
        focusManager.clearFocus()
        onIntent(Remix(wish))
    }
    val bringPanelIntoView = remember { BringIntoViewRequester() }
    Panel(heading = { RemixHeading() }, modifier = Modifier.bringIntoViewRequester(bringPanelIntoView)) {
        if (versions.size > 1) {
            VersionRow(
                versions = versions,
                shownDesign = shownDesign,
                enabled = !remix.isWorking,
                onVersionClick = { onIntent(ShowVersion(it)) },
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )
        }
        when {
            remix.workingOn != null -> Working(
                wish = remix.workingOn,
                bringPanelIntoView = bringPanelIntoView,
                onCancel = { onIntent(CancelRemix) },
            )

            !remix.hasModel -> NoModel(onOpenModels = { onIntent(OpenAiModels) })

            else -> {
                WishChips(onWish)
                WishField(
                    text = remix.text,
                    problem = remix.problem,
                    onTextChange = { onIntent(SetRemixText(it)) },
                    onSend = { if (remix.text.isNotBlank()) onWish(remix.text) },
                )
            }
        }
    }
}

@Composable
private fun RemixHeading() {
    PanelHeading(
        text = stringResource(Res.string.detail_remix),
        sticker = StickerShape.CLOVER,
        stickerColor = MaterialTheme.colorScheme.tertiaryContainer,
    )
}

@Composable
private fun Working(wish: String, bringPanelIntoView: BringIntoViewRequester, onCancel: () -> Unit) {
    val bringIntoView = remember { BringIntoViewRequester() }
    var size by remember { mutableStateOf(IntSize.Zero) }
    val roomForShuffle = with(LocalDensity.current) { RoomForShuffleButton.toPx() }
    val isMeasured = size != IntSize.Zero
    LaunchedEffect(isMeasured) {
        if (isMeasured) {
            bringPanelIntoView.bringIntoView()
            bringIntoView.bringAboveShuffle(size, roomForShuffle)
        }
    }
    Column(Modifier.bringIntoViewRequester(bringIntoView).onSizeChanged { size = it }) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.detail_remix_working, wish),
                style = MaterialTheme.typography.titleMediumEmphasized,
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            )
            SoftButton(onClick = onCancel) { Text(stringResource(Res.string.detail_remix_cancel)) }
        }
        MotifBusyProgressBar(Modifier.padding(top = 8.dp).fillMaxWidth())
    }
}

private suspend fun BringIntoViewRequester.bringAboveShuffle(size: IntSize, roomForShuffle: Float) {
    bringIntoView(Rect(Offset.Zero, Size(size.width.toFloat(), size.height + roomForShuffle)))
}

@Composable
private fun NoModel(onOpenModels: () -> Unit) {
    Text(text = stringResource(Res.string.detail_remix_no_model), style = MaterialTheme.typography.bodyMedium)
    MainButton(onClick = onOpenModels, modifier = Modifier.padding(top = 8.dp)) {
        Text(stringResource(Res.string.detail_remix_open_models))
    }
}

@Composable
private fun WishChips(onWish: (String) -> Unit) {
    var takesTaps by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(MILLIS_BEFORE_WISHES_TAKE_TAPS)
        takesTaps = true
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        RemixWish.entries.forEach { wish ->
            SuggestionChip(
                onClick = { if (takesTaps) onWish(wish.words) },
                label = { Text(stringResource(wish.displayName)) },
            )
        }
    }
}

@Composable
private fun WishField(text: String, problem: RemixProblem?, onTextChange: (String) -> Unit, onSend: () -> Unit) {
    val bringIntoView = remember { BringIntoViewRequester() }
    var fieldSize by remember { mutableStateOf(IntSize.Zero) }
    val roomForShuffle = with(LocalDensity.current) { RoomForShuffleButton.toPx() }
    LaunchedEffect(problem, fieldSize) {
        if (problem != null) bringIntoView.bringAboveShuffle(fieldSize, roomForShuffle)
    }
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .staysAboveKeyboard(bringIntoView)
            .onSizeChanged { fieldSize = it },
        placeholder = { Text(stringResource(Res.string.detail_remix_hint)) },
        trailingIcon = {
            RoundButton(onClick = onSend, enabled = text.isNotBlank()) {
                Icon(
                    painter = painterResource(MotifIcons.Draw),
                    contentDescription = stringResource(Res.string.detail_remix),
                )
            }
        },
        supportingText = problem?.let { { ProblemText(it) } },
        isError = problem != null,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Send,
        ),
        keyboardActions = KeyboardActions(onSend = { onSend() }),
        singleLine = true,
        shape = MaterialTheme.shapes.large,
    )
}

@Composable
private fun ProblemText(problem: RemixProblem) {
    Text(
        text = stringResource(problem.text),
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

internal val RemixWish.displayName: StringResource
    get() = when (this) {
        RemixWish.CALMER -> Res.string.detail_remix_calmer
        RemixWish.WARMER -> Res.string.detail_remix_warmer
        RemixWish.DARKER -> Res.string.detail_remix_darker
        RemixWish.LIGHTER -> Res.string.detail_remix_lighter
        RemixWish.BOLDER -> Res.string.detail_remix_bolder
        RemixWish.MORE_PLAYFUL -> Res.string.detail_remix_more_playful
    }

private val RemixProblem.text: StringResource
    get() = when (this) {
        RemixProblem.NOTHING_CHANGED -> Res.string.detail_remix_nothing_changed
        RemixProblem.NOTHING_CHANGED_WITH_LOCKS -> Res.string.detail_remix_nothing_changed_locks
        RemixProblem.TOO_SLOW -> Res.string.detail_remix_too_slow
        RemixProblem.NO_MEMORY -> Res.string.detail_remix_no_memory
        RemixProblem.NO_SPACE -> Res.string.detail_remix_no_space
        RemixProblem.MODEL_HUNG -> Res.string.detail_remix_hung
        RemixProblem.NOT_STORED -> Res.string.detail_remix_not_stored
        RemixProblem.OTHER -> Res.string.detail_remix_failed
    }

package dev.taiphuong.motif.feature.feed.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.button.SoftButton
import dev.taiphuong.motif.core.designsystem.component.DisplayOnly
import dev.taiphuong.motif.core.designsystem.component.MotifBusyProgressBar
import dev.taiphuong.motif.core.designsystem.component.MotifProgressBar
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.generation.engine.FailureReason
import dev.taiphuong.motif.domain.generation.engine.RestReason
import dev.taiphuong.motif.domain.generation.loadmore.LoadMoreState
import dev.taiphuong.motif.domain.generation.loadmore.startsByItself
import dev.taiphuong.motif.domain.taste.rule.DESIGNS_IN_A_PAGE
import dev.taiphuong.motif.feature.feed.impl.MixState
import dev.taiphuong.motif.feature.feed.impl.Res
import dev.taiphuong.motif.feature.feed.impl.feed_load_more
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_battery_saver
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_cancel
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_failed
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_hung
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_no_memory
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_no_space
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_progress
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_ready
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_ready_arranged
import dev.taiphuong.motif.feature.feed.impl.feed_load_more_too_slow
import dev.taiphuong.motif.feature.feed.impl.feed_mix
import dev.taiphuong.motif.feature.feed.impl.feed_mix_failed
import dev.taiphuong.motif.feature.feed.impl.feed_mix_working
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val ProgressBarHeight = 10.dp

private val allLines: List<StringResource> = buildSet {
    add(Res.string.feed_load_more_ready)
    add(Res.string.feed_load_more_ready_arranged)
    add(Res.string.feed_mix_working)
    add(Res.string.feed_mix_failed)
    RestReason.entries.forEach { add(it.lineResource()) }
    FailureReason.entries.forEach { add(it.lineResource()) }
}.toList()

@Composable
internal fun LoadMoreFooter(
    mix: MixState,
    loadMore: LoadMoreState,
    canArrange: Boolean,
    onLoadMore: () -> Unit,
    onQuickMix: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().heightIn(min = MinimumFooterHeight),
        contentAlignment = Alignment.Center,
    ) {
        val readyDesigns = readyDesignsOfPage(loadMore)
        if (readyDesigns != null) {
            OnlyKeepsRoom {
                ButtonsAndLine(MixState.READY, Res.string.feed_load_more_ready, onLoadMore = {}, onQuickMix = {})
            }
            PageProgress(readyDesigns, mix, onCancel, onQuickMix) { ProgressBar(readyDesigns) }
        } else {
            OnlyKeepsRoom {
                PageProgress(readyDesigns = DESIGNS_IN_A_PAGE, MixState.READY, onCancel = {}, onQuickMix = {}) {
                    Spacer(Modifier.height(ProgressBarHeight))
                }
            }
            ButtonsAndLine(mix, lineOf(mix, loadMore, canArrange), onLoadMore, onQuickMix)
        }
    }
}

private fun readyDesignsOfPage(loadMore: LoadMoreState): Int? = when {
    loadMore is LoadMoreState.Working -> loadMore.readyDesigns
    loadMore.startsByItself -> 0
    else -> null
}

internal fun LoadMoreState.reasonLine(): StringResource? = when (this) {
    LoadMoreState.Ready, is LoadMoreState.Working, LoadMoreState.Paused -> null
    is LoadMoreState.Done -> mixedBecause?.lineResource()
    is LoadMoreState.Failed -> reason.lineResource()
    LoadMoreState.NotStored -> Res.string.feed_mix_failed
}

@Composable
private fun OnlyKeepsRoom(content: @Composable () -> Unit) {
    DisplayOnly(Modifier.alpha(0f), content)
}

@Composable
private fun ButtonsAndLine(mix: MixState, shownLine: StringResource, onLoadMore: () -> Unit, onQuickMix: () -> Unit) {
    FooterColumn {
        ButtonRow {
            LoadMoreButton(isEnabled = mix != MixState.WORKING, onLoadMore)
            QuickMixButton(isMixing = mix == MixState.WORKING, onQuickMix)
        }
        Box(contentAlignment = Alignment.TopCenter) {
            allLines.forEach { line ->
                FooterLine(
                    text = stringResource(line, DESIGNS_IN_A_PAGE.withPhoneDigits()),
                    modifier = if (line == shownLine) Modifier else Modifier.onlyKeepsItsRoom(),
                )
            }
        }
    }
}

@Composable
private fun PageProgress(
    readyDesigns: Int,
    mix: MixState,
    onCancel: () -> Unit,
    onQuickMix: () -> Unit,
    bar: @Composable () -> Unit,
) {
    FooterColumn {
        FooterLine(
            stringResource(
                Res.string.feed_load_more_progress,
                readyDesigns.withPhoneDigits(),
                DESIGNS_IN_A_PAGE.withPhoneDigits(),
            ),
        )
        bar()
        ButtonRow {
            SoftButton(onClick = onCancel, colors = cardButtonColors()) {
                Text(stringResource(Res.string.feed_load_more_cancel))
            }
            QuickMixButton(isMixing = mix == MixState.WORKING, onQuickMix)
        }
    }
}

@Composable
private fun ButtonRow(buttons: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { buttons() }
}

@Composable
private fun ProgressBar(readyDesigns: Int) {
    val size = Modifier.fillMaxWidth().height(ProgressBarHeight)
    if (readyDesigns == 0) {
        MotifBusyProgressBar(size)
    } else {
        MotifProgressBar(fraction = readyDesigns.toFloat() / DESIGNS_IN_A_PAGE, isWaving = true, modifier = size)
    }
}

@Composable
private fun FooterColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}

@Composable
private fun LoadMoreButton(isEnabled: Boolean, onClick: () -> Unit) {
    MainButton(onClick = onClick, enabled = isEnabled) {
        Icon(
            painter = painterResource(MotifIcons.Model),
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize),
        )
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(stringResource(Res.string.feed_load_more))
    }
}

@Composable
private fun QuickMixButton(isMixing: Boolean, onClick: () -> Unit) {
    SoftButton(onClick = onClick, enabled = !isMixing, colors = cardButtonColors()) {
        if (isMixing) WorkingIcon() else ShuffleIcon()
        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        Text(stringResource(Res.string.feed_mix))
    }
}

@Composable
private fun cardButtonColors(): ButtonColors =
    ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)

private fun lineOf(mix: MixState, loadMore: LoadMoreState, canArrange: Boolean): StringResource = when (mix) {
    MixState.WORKING -> Res.string.feed_mix_working
    MixState.FAILED -> Res.string.feed_mix_failed
    MixState.READY, MixState.ADDED -> loadMore.reasonLine() ?: readyLine(canArrange)
}

private fun readyLine(canArrange: Boolean): StringResource =
    if (canArrange) Res.string.feed_load_more_ready_arranged else Res.string.feed_load_more_ready

private fun RestReason.lineResource(): StringResource = when (this) {
    RestReason.BATTERY_SAVER -> Res.string.feed_load_more_battery_saver
}

private fun FailureReason.lineResource(): StringResource = when (this) {
    FailureReason.OUT_OF_MEMORY -> Res.string.feed_load_more_no_memory

    FailureReason.NO_SPACE -> Res.string.feed_load_more_no_space

    FailureReason.TIMED_OUT -> Res.string.feed_load_more_too_slow

    FailureReason.ENGINE_HUNG -> Res.string.feed_load_more_hung

    FailureReason.MODEL_MISSING, FailureReason.INVALID_OUTPUT, FailureReason.UNKNOWN ->
        Res.string.feed_load_more_failed
}

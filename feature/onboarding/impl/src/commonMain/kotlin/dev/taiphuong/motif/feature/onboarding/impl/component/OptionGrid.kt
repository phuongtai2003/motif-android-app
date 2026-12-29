package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.pick.PickCard
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.ui.AtLeastColumns
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.kind
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_pick_range
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_picked_count
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_picked_last
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_picked_most
import org.jetbrains.compose.resources.stringResource

private const val LARGE_FONT_SCALE = 1.5f
private val GridGap = 8.dp

@Composable
internal fun OptionGrid(
    title: String,
    help: String,
    columns: AtLeastColumns,
    modifier: Modifier = Modifier,
    options: LazyGridScope.() -> Unit,
) {
    LazyVerticalGrid(
        columns = columns,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(GridGap),
        horizontalArrangement = Arrangement.spacedBy(GridGap),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            StepTitle(title, help, Modifier.padding(vertical = 8.dp))
        }
        options()
    }
}

@Composable
internal fun pickCounter(kind: TagKind, picks: Picks, keepsLastPick: Boolean): String {
    val count = picks.namesOf(kind).size
    val countText = count.withPhoneDigits()
    val mostText = kind.mostPicks.withPhoneDigits()
    return when {
        count == 0 -> stringResource(Res.string.onboarding_pick_range, mostText)
        count == 1 && keepsLastPick -> stringResource(Res.string.onboarding_picked_last, countText, mostText)
        count == kind.mostPicks -> stringResource(Res.string.onboarding_picked_most, countText, mostText)
        else -> stringResource(Res.string.onboarding_picked_count, countText, mostText)
    }
}

@Composable
internal fun hasLargeFont(): Boolean = LocalDensity.current.fontScale >= LARGE_FONT_SCALE

@Composable
internal fun TagCard(tag: Tag, picks: Picks, onToggle: (Tag) -> Unit, picture: @Composable () -> Unit) {
    val isPicked = tag in picks.tags
    PickCard(
        name = stringResource(tag.displayName),
        isPicked = isPicked,
        onPickedChange = { onToggle(tag) },
        enabled = isPicked || picks.canAdd(tag.kind),
        picture = picture,
    )
}

package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.text.focusedHeading
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.create.impl.CreateIntent
import dev.taiphuong.motif.feature.create.impl.FoundWishes
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.Wish
import dev.taiphuong.motif.feature.create.impl.choicesFor
import dev.taiphuong.motif.feature.create.impl.create_close
import dev.taiphuong.motif.feature.create.impl.create_pick_most
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val LARGE_FONT_SCALE = 1.5f
private const val FEWEST_COLUMNS = 2
private val NarrowestChoice = 88.dp
private val ChoiceGap = 8.dp
private val ChooserPadding = 16.dp

private val Wish.columns: Int
    get() = when (this) {
        Wish.COLORS -> 2
        Wish.TYPE, Wish.THEME, Wish.STYLE -> 3
    }

@Composable
internal fun Chooser(
    wish: Wish,
    found: FoundWishes,
    canArrange: Boolean,
    hadTitleFocus: MutableState<Boolean>,
    onIntent: (CreateIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasLargeFont = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    Surface(modifier = modifier, shape = RoundedCornerShape(TileCorner), color = wish.ground()) {
        Column(Modifier.padding(start = ChooserPadding, top = 4.dp, bottom = ChooserPadding)) {
            ChooserTitle(wish, hadTitleFocus, onClose = { onIntent(CreateIntent.CloseChooser) })
            EqualGrid(
                columns = if (hasLargeFont) FEWEST_COLUMNS else wish.columns,
                gap = ChoiceGap,
                modifier = Modifier
                    .padding(end = ChooserPadding)
                    .then(if (wish == Wish.STYLE) Modifier else Modifier.selectableGroup()),
                narrowestCell = NarrowestChoice,
            ) {
                found.choicesFor(wish, canArrange).forEach { choice ->
                    ChoiceCard(choice, found, onPick = { onIntent(CreateIntent.Pick(choice)) })
                }
            }
        }
    }
}

@Composable
private fun ChooserTitle(wish: Wish, hadTitleFocus: MutableState<Boolean>, onClose: () -> Unit) {
    Row(modifier = Modifier.padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(wish.label),
                modifier = Modifier.alignByBaseline().focusedHeading(hadTitleFocus),
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
            if (wish == Wish.STYLE) {
                Text(
                    text = stringResource(Res.string.create_pick_most, TagKind.STYLE.mostPicks.withPhoneDigits()),
                    modifier = Modifier.alignByBaseline(),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        IconButton(onClick = onClose) {
            Icon(painterResource(MotifIcons.Close), contentDescription = stringResource(Res.string.create_close))
        }
    }
}

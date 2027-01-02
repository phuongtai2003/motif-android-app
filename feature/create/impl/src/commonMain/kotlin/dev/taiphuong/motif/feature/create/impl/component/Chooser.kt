package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.QuietIconButton
import dev.taiphuong.motif.core.designsystem.text.focusedHeading
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.create.impl.Choice
import dev.taiphuong.motif.feature.create.impl.CreateIntent
import dev.taiphuong.motif.feature.create.impl.FoundWishes
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.Wish
import dev.taiphuong.motif.feature.create.impl.choicesFor
import dev.taiphuong.motif.feature.create.impl.create_close
import dev.taiphuong.motif.feature.create.impl.create_other_types
import dev.taiphuong.motif.feature.create.impl.create_pick_most
import dev.taiphuong.motif.feature.create.impl.create_type_widget
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private const val LARGE_FONT_SCALE = 1.5f
private const val FEWEST_COLUMNS = 2
private val NarrowestChoice = 88.dp
private val ChoiceGap = 8.dp
private val ChooserPadding = 16.dp

private data class ChoiceGroup(val heading: StringResource?, val choices: List<Choice>)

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
    val groups = choiceGroupsFor(wish, found, canArrange)
    Surface(modifier = modifier, shape = RoundedCornerShape(TileCorner), color = wish.ground()) {
        Column(Modifier.padding(start = ChooserPadding, top = 4.dp, bottom = ChooserPadding)) {
            ChooserTitle(wish, hadTitleFocus, onClose = { onIntent(CreateIntent.CloseChooser) })
            Column(
                modifier = if (wish == Wish.STYLE) Modifier else Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(ChoiceGap),
            ) {
                groups.forEach { group ->
                    if (group.heading != null) {
                        Text(
                            text = stringResource(group.heading),
                            modifier = Modifier.padding(top = ChoiceGap).semantics { heading() },
                            style = MaterialTheme.typography.titleMediumEmphasized,
                        )
                    }
                    EqualGrid(
                        columns = if (hasLargeFont) FEWEST_COLUMNS else wish.columns,
                        gap = ChoiceGap,
                        modifier = Modifier.padding(end = ChooserPadding),
                        narrowestCell = NarrowestChoice,
                    ) {
                        group.choices.forEach { choice ->
                            ChoiceCard(choice, found, onPick = { onIntent(CreateIntent.Pick(choice)) })
                        }
                    }
                }
            }
        }
    }
}

private fun choiceGroupsFor(wish: Wish, found: FoundWishes, canArrange: Boolean): List<ChoiceGroup> {
    val standard = found.choicesFor(wish, canArrange)
    if (wish != Wish.TYPE || !canArrange) return listOf(ChoiceGroup(heading = null, standard))
    val widgets = ChoiceGroup(Res.string.create_type_widget, WidgetKind.entries.map(Choice::Widget))
    return if (found.read.component == ComponentType.WIDGET) {
        listOf(widgets, ChoiceGroup(Res.string.create_other_types, standard))
    } else {
        listOf(ChoiceGroup(heading = null, standard), widgets)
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
        QuietIconButton(onClick = onClose) {
            Icon(painterResource(MotifIcons.Close), contentDescription = stringResource(Res.string.create_close))
        }
    }
}

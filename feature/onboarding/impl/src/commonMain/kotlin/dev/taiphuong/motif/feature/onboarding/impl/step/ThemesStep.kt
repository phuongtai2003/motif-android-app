package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.ui.AtLeastColumns
import dev.taiphuong.motif.core.ui.taste.ThemeSticker
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.OptionGrid
import dev.taiphuong.motif.feature.onboarding.impl.component.TagCard
import dev.taiphuong.motif.feature.onboarding.impl.component.hasLargeFont
import dev.taiphuong.motif.feature.onboarding.impl.component.pickCounter
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_themes_title
import org.jetbrains.compose.resources.stringResource

private val StickerSize = 48.dp
private val SmallestCard = 150.dp

@Composable
internal fun ThemesStep(themes: List<String>, picks: Picks, keepsLastPick: Boolean, onToggle: (Tag) -> Unit) {
    OptionGrid(
        title = stringResource(Res.string.onboarding_themes_title),
        help = pickCounter(TagKind.THEME, picks, keepsLastPick),
        columns = AtLeastColumns(SmallestCard, minColumns = if (hasLargeFont()) 2 else 3),
    ) {
        itemsIndexed(themes) { index, theme ->
            TagCard(Tag(TagKind.THEME, theme), picks, onToggle) {
                ThemeSticker(theme, index, Modifier.size(StickerSize))
            }
        }
    }
}

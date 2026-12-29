package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.IconSticker
import dev.taiphuong.motif.core.designsystem.component.StickerShape
import dev.taiphuong.motif.core.ui.AtLeastColumns
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.OptionGrid
import dev.taiphuong.motif.feature.onboarding.impl.component.TagCard
import dev.taiphuong.motif.feature.onboarding.impl.component.hasLargeFont
import dev.taiphuong.motif.feature.onboarding.impl.component.pickCounter
import dev.taiphuong.motif.feature.onboarding.impl.component.themeIcons
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_themes_title
import org.jetbrains.compose.resources.stringResource

private val StickerSize = 48.dp
private val SmallestCard = 150.dp
private val stickerShapes = listOf(StickerShape.COOKIE, StickerShape.CLOVER, StickerShape.BURST)

@Composable
internal fun ThemesStep(themes: List<String>, picks: Picks, onToggle: (Tag) -> Unit) {
    OptionGrid(
        title = stringResource(Res.string.onboarding_themes_title),
        help = pickCounter(TagKind.THEME, picks),
        columns = AtLeastColumns(SmallestCard, minColumns = if (hasLargeFont()) 2 else 3),
    ) {
        itemsIndexed(themes) { index, theme ->
            TagCard(Tag(TagKind.THEME, theme), picks, onToggle) { ThemeSticker(theme, index) }
        }
    }
}

@Composable
private fun ThemeSticker(theme: String, index: Int) {
    val colors = MaterialTheme.colorScheme
    val stickerColors = listOf(colors.primaryContainer, colors.secondaryContainer, colors.tertiaryContainer)
    IconSticker(
        icon = themeIcons.getValue(theme),
        shape = stickerShapes[index % stickerShapes.size],
        color = stickerColors[index % stickerColors.size],
        modifier = Modifier.size(StickerSize),
    )
}

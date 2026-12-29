package dev.taiphuong.motif.feature.onboarding.impl.step

import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.ui.AtLeastColumns
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.taste.model.Picks
import dev.taiphuong.motif.domain.taste.model.Tag
import dev.taiphuong.motif.domain.taste.model.TagKind
import dev.taiphuong.motif.feature.onboarding.impl.Res
import dev.taiphuong.motif.feature.onboarding.impl.component.OptionGrid
import dev.taiphuong.motif.feature.onboarding.impl.component.TagCard
import dev.taiphuong.motif.feature.onboarding.impl.component.hasLargeFont
import dev.taiphuong.motif.feature.onboarding.impl.component.pickCounter
import dev.taiphuong.motif.feature.onboarding.impl.onboarding_styles_title
import org.jetbrains.compose.resources.stringResource

private val SmallestCard = 96.dp
private val SmallestCardWithLargeFont = 140.dp
private val SmallSampleSize = DpSize(360.dp, 360.dp)

@Composable
internal fun StylesStep(
    styles: List<String>,
    samples: Map<String, Recipe>,
    picks: Picks,
    keepsLastPick: Boolean,
    onToggle: (Tag) -> Unit,
) {
    OptionGrid(
        title = stringResource(Res.string.onboarding_styles_title),
        help = pickCounter(TagKind.STYLE, picks, keepsLastPick),
        columns = AtLeastColumns(if (hasLargeFont()) SmallestCardWithLargeFont else SmallestCard),
    ) {
        items(styles) { style ->
            TagCard(Tag(TagKind.STYLE, style), picks, onToggle) {
                samples[style]?.let { sample ->
                    DesignPreview(sample, Modifier.clip(MaterialTheme.shapes.medium), SmallSampleSize)
                }
            }
        }
    }
}

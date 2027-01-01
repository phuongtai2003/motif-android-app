package dev.taiphuong.motif.feature.detail.impl.component.prompt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.render.designPageSize
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.feature.detail.impl.Res
import dev.taiphuong.motif.feature.detail.impl.detail_other_designs
import dev.taiphuong.motif.feature.detail.impl.detail_these_fit
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun VaguePromptText(text: String, otherDesigns: List<Recipe>) {
    Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    if (otherDesigns.isNotEmpty()) {
        Text(
            text = stringResource(Res.string.detail_these_fit),
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleSmallEmphasized,
        )
        OtherDesigns(otherDesigns)
    }
}

@Composable
private fun OtherDesigns(designs: List<Recipe>) {
    val description = stringResource(Res.string.detail_other_designs)
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        designs.forEach { WholeDesign(it, Modifier.weight(1f).clip(MaterialTheme.shapes.medium)) }
    }
}

@Composable
private fun WholeDesign(design: Recipe, modifier: Modifier) {
    val type = design.blocks?.type
    if (type == null) {
        DesignPreview(design, modifier)
    } else {
        DesignPreview(design, modifier, designPageSize(type))
    }
}

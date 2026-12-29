package dev.taiphuong.motif.feature.onboarding.impl.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.DisplayOnly
import dev.taiphuong.motif.core.render.LiveDesign
import dev.taiphuong.motif.domain.design.model.Recipe

internal val SampleSize = DpSize(360.dp, 380.dp)

@Composable
internal fun SampleCard(recipe: Recipe, isLive: Boolean, modifier: Modifier = Modifier) {
    val shape = MaterialTheme.shapes.extraLarge
    Box(modifier.clip(shape).border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)) {
        if (isLive) {
            LiveDesign(recipe, SampleSize, Modifier.fillMaxSize())
        } else {
            DisplayOnly(Modifier.fillMaxSize()) { LiveDesign(recipe, SampleSize, Modifier.fillMaxSize()) }
        }
    }
}

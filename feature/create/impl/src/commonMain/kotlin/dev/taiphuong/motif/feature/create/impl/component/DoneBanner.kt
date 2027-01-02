package dev.taiphuong.motif.feature.create.impl.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.MotifIcons
import dev.taiphuong.motif.core.designsystem.button.MainButton
import dev.taiphuong.motif.core.designsystem.button.QuietIconButton
import dev.taiphuong.motif.core.render.DesignPreview
import dev.taiphuong.motif.core.ui.DesignCell
import dev.taiphuong.motif.feature.create.impl.CreateIntent
import dev.taiphuong.motif.feature.create.impl.CreateUiState
import dev.taiphuong.motif.feature.create.impl.Res
import dev.taiphuong.motif.feature.create.impl.create_dismiss
import dev.taiphuong.motif.feature.create.impl.create_make_again
import dev.taiphuong.motif.feature.create.impl.create_saved
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val PreviewWidth = 80.dp
private val GapAbove = 12.dp

@Composable
internal fun DoneBanner(state: CreateUiState, onIntent: (CreateIntent) -> Unit) {
    val done = state.doneRequest ?: return
    AnimatedVisibility(
        visible = !done.isDismissed,
        enter = EnterTransition.None,
        exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()),
    ) {
        Panel(Modifier.shrinkOnExit(this).padding(top = GapAbove)) {
            DesignAndActions(done.design, canMakeAgain = state.chooser == null && done.hasSameTiles, onIntent)
        }
    }
}

@Composable
private fun Modifier.shrinkOnExit(visibilityScope: AnimatedVisibilityScope): Modifier {
    val shrinking = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val shownPart by visibilityScope.transition.animateFloat({ shrinking }) { step ->
        if (step == EnterExitState.PostExit) 0f else 1f
    }
    return clipToBounds().layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        layout(placeable.width, (placeable.height * shownPart).roundToInt()) { placeable.place(0, 0) }
    }
}

@Composable
private fun DesignAndActions(design: DesignCell, canMakeAgain: Boolean, onIntent: (CreateIntent) -> Unit) {
    Row(
        modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(PreviewWidth)
                .clip(MaterialTheme.shapes.large)
                .clickable(role = Role.Button) { onIntent(CreateIntent.OpenDesign) }
                .semantics { contentDescription = design.title },
        ) {
            DesignPreview(design.recipe)
        }
        Column(Modifier.weight(1f).align(Alignment.Top)) {
            Row {
                NameAndPlace(design, Modifier.weight(1f))
                QuietIconButton(onClick = { onIntent(CreateIntent.DismissBanner) }) {
                    Icon(
                        painter = painterResource(MotifIcons.Close),
                        contentDescription = stringResource(Res.string.create_dismiss),
                    )
                }
            }
            if (canMakeAgain) {
                MainButton(
                    onClick = { onIntent(CreateIntent.Make) },
                    modifier = Modifier.padding(top = 8.dp, end = 12.dp),
                ) {
                    Text(stringResource(Res.string.create_make_again))
                }
            }
        }
    }
}

@Composable
private fun NameAndPlace(design: DesignCell, modifier: Modifier) {
    Column(modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        Text(design.title, style = MaterialTheme.typography.titleMediumEmphasized)
        if (design.isSaved) SecondText(stringResource(Res.string.create_saved))
    }
}

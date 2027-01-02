package dev.taiphuong.motif.feature.detail.impl.reel.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.ColorClouds
import dev.taiphuong.motif.core.render.LiveDesign
import dev.taiphuong.motif.core.render.designPageSize
import dev.taiphuong.motif.core.render.textColorOnBackground
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.core.render.widget.WidgetHomeScreen
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.feature.detail.impl.component.NotFound
import dev.taiphuong.motif.feature.detail.impl.component.isLowWindow
import dev.taiphuong.motif.feature.detail.impl.reel.ReelDesign
import dev.taiphuong.motif.feature.detail.impl.reel.ReelIntent
import dev.taiphuong.motif.feature.detail.impl.reel.showsAddToHomeScreen

private const val LARGEST_SCALE = 1.5f
private const val SMALLEST_SCALE = 0.1f

@Composable
internal fun ReelPage(
    reelDesign: ReelDesign,
    showsBack: Boolean,
    widgetKinds: Set<WidgetKind>,
    pageActions: List<CustomAccessibilityAction>,
    onIntent: (ReelIntent) -> Unit,
    onSaveClick: () -> Unit,
) {
    val recipe = reelDesign.design.recipe
    val background = remember(recipe) { recipe.toDesignTokens().bg }
    val textColor = remember(recipe) { recipe.textColorOnBackground() }
    val description = "${reelDesign.design.title}, ${reelDesign.typeStyleAndTone()}"
    val showsAddButton = reelDesign.showsAddToHomeScreen(widgetKinds)
    val isLow = isLowWindow()
    Column(Modifier.fillMaxSize().background(background)) {
        FittingDesign(
            reelDesign = reelDesign,
            modifier = Modifier.weight(1f).fillMaxWidth().clearAndSetSemantics {
                contentDescription = description
                customActions = pageActions
            },
        )
        if (showsAddButton && !isLow) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
            ) {
                AddToHomeScreenButton(
                    recipe = recipe,
                    onClick = { onIntent(ReelIntent.AddToHomeScreen) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        CompositionLocalProvider(LocalContentColor provides textColor) {
            ReelBar(
                reelDesign = reelDesign,
                showsBack = showsBack,
                showsAddToHomeScreen = showsAddButton && isLow,
                onIntent = onIntent,
                onSaveClick = onSaveClick,
            )
        }
    }
}

@Composable
private fun FittingDesign(reelDesign: ReelDesign, modifier: Modifier = Modifier) {
    val recipe = reelDesign.design.recipe
    val blocks = recipe.blocks
    when {
        blocks == null -> FittingTemplate(reelDesign, modifier)
        blocks.widget != null -> FittingWidget(recipe, modifier)
        else -> FittingBlocks(recipe, modifier)
    }
}

@Composable
private fun FittingWidget(recipe: Recipe, modifier: Modifier) {
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    WidgetHomeScreen(recipe, modifier, contentPadding = insets.asPaddingValues())
}

@Composable
private fun FittingBlocks(recipe: Recipe, modifier: Modifier) {
    val insets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
    BoxWithConstraints(modifier.windowInsetsPadding(insets)) {
        LiveDesign(recipe, size = DpSize(maxWidth, maxHeight), Modifier.fillMaxSize())
    }
}

@Composable
private fun FittingTemplate(reelDesign: ReelDesign, modifier: Modifier) {
    val statusBarHeight = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    val size = designPageSize(reelDesign.manifest.type)
    BoxWithConstraints(modifier) {
        val heightBetweenBars = maxHeight - statusBarHeight * 2
        LiveDesign(
            recipe = reelDesign.design.recipe,
            size = size,
            modifier = Modifier.fillMaxSize(),
            largestScale = (heightBetweenBars / size.height).coerceIn(SMALLEST_SCALE, LARGEST_SCALE),
        )
    }
}

@Composable
internal fun NotFoundPage(showsBack: Boolean, pageActions: List<CustomAccessibilityAction>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            Modifier
                .weight(1f)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                )
                .padding(16.dp),
        ) {
            NotFound(Modifier.semantics(mergeDescendants = true) { customActions = pageActions })
        }
        BarRow(showsBack, onBack) { }
    }
}

@Composable
internal fun LastPage(
    showsBack: Boolean,
    pageActions: List<CustomAccessibilityAction>,
    onBack: () -> Unit,
    content: @Composable (List<CustomAccessibilityAction>) -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        ColorClouds(Modifier.matchParentSize())
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .weight(1f)
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                    ),
            ) {
                content(pageActions)
            }
            BarRow(showsBack, onBack) { }
        }
    }
}

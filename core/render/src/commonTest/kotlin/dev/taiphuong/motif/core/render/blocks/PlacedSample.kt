package dev.taiphuong.motif.core.render.blocks

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.render.DesignView
import dev.taiphuong.motif.core.render.designTextStyle
import dev.taiphuong.motif.core.render.toDesignTokens
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.pageSizeOf
import dev.taiphuong.motif.domain.design.blocks.placeBlocks
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import kotlin.math.roundToInt

private const val MOST_ROUNDING_PIXELS = 2f

internal class PlacedSample(val recipe: Recipe, val width: Float, val height: Float) {
    lateinit var page: BlockPage

    override fun toString(): String = "${recipe.title}, ${recipe.tokens["font"]}, $width x $height"
}

internal val placedSamples: List<PlacedSample> = sampleRecipes.flatMap { recipe ->
    val type = checkNotNull(recipe.blocks).type
    val sizes = if (type == ComponentType.SCREEN) {
        listOf(360f to 740f, 670f to 840f, 1280f to 800f, 800f to 360f)
    } else {
        listOf(pageSizeOf(type).let { it.width to it.height })
    }
    listOf("sans", "serif", "mono").flatMap { font ->
        val recipeInFont = recipe.copy(tokens = recipe.tokens + ("font" to TokenValue.Option(font)))
        sizes.map { (width, height) -> PlacedSample(recipeInFont, width, height) }
    }
}

@Composable
internal fun DrawAndPlace(sample: PlacedSample) {
    val tokens = sample.recipe.toDesignTokens()
    CompositionLocalProvider(LocalTextStyle provides designTextStyle.withFontOf(tokens)) {
        sample.page = placeBlocks(
            arrangement = checkNotNull(sample.recipe.blocks),
            space = tokens.space.value.roundToInt(),
            width = sample.width,
            height = sample.height,
            countLines = rememberCountLines(),
        )
    }
    Box(Modifier.wrapContentSize(Alignment.TopStart).requiredSize(sample.width.dp, sample.height.dp)) {
        DesignView(sample.recipe, highlightedToken = null)
    }
}

internal fun PlacedSample.textsOutsideTheirFrame(texts: List<SemanticsNode>, density: Float): List<String> {
    val pixels = density * page.scale
    val frames = page.blocks.map { it.frame }
    return texts.filter { node ->
        val top = node.positionInRoot.y
        val bottom = top + node.size.height
        val middle = node.positionInRoot.x + node.size.width / 2
        frames.none { frame ->
            middle in frame.x * pixels..(frame.x + frame.width) * pixels &&
                top >= frame.y * pixels - MOST_ROUNDING_PIXELS &&
                bottom <= (frame.y + frame.height) * pixels + MOST_ROUNDING_PIXELS
        }
    }.map { node -> "$this: ${node.config.getOrNull(SemanticsProperties.Text)}" }
}

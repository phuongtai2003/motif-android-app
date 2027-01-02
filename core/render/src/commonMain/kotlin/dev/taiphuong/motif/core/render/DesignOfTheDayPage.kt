package dev.taiphuong.motif.core.render

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.widget.WidgetSize
import dev.taiphuong.motif.domain.widget.model.WidgetArea

private const val MAX_NAME_LINES = 3

@Composable
fun DesignOfTheDayPage(recipe: Recipe, area: WidgetArea, modifier: Modifier = Modifier) {
    val size = area.size
    val scale = minOf(area.width.toFloat() / size.width, area.height.toFloat() / size.height)
    val page = DpSize((area.width / scale).dp, (area.height / scale).dp)
    CompositionLocalProvider(
        LocalDensity provides Density(LocalDensity.current.density * scale, fontScale = 1f),
        LocalDesignMoves provides false,
    ) {
        Box(modifier.size(page)) {
            when (size) {
                WidgetSize.SMALL -> ShortDesign(recipe, Modifier.fillMaxSize())
                WidgetSize.WIDE -> DesignWithName(recipe, page)
                WidgetSize.LARGE -> LiveDesign(recipe, recipe.pageSize, Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun ShortDesign(recipe: Recipe, modifier: Modifier) = Box(modifier) {
    if (recipe.blocks?.type == ComponentType.SCREEN) {
        TopOfScreen(recipe)
    } else {
        LiveDesign(recipe, recipe.pageSize, Modifier.fillMaxSize())
    }
}

@Composable
private fun DesignWithName(recipe: Recipe, page: DpSize) {
    val tokens = remember(recipe) { recipe.toDesignTokens() }
    Row(Modifier.fillMaxSize().background(tokens.bg), verticalAlignment = Alignment.CenterVertically) {
        ShortDesign(recipe, Modifier.size(width = minOf(page.height, page.width / 2), height = page.height))
        Text(
            text = recipe.title,
            modifier = Modifier.weight(1f).padding(16.dp),
            color = recipe.textColorOnBackground(),
            fontSize = 20.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = tokens.font,
            maxLines = MAX_NAME_LINES,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

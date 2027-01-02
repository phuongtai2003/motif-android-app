package dev.taiphuong.motif.feature.widget.impl.homescreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.theme.MotifTheme
import dev.taiphuong.motif.core.render.DesignOfTheDayPage
import dev.taiphuong.motif.core.render.widget.DayNames
import dev.taiphuong.motif.core.render.widget.HomeWidgetPage
import dev.taiphuong.motif.core.render.widget.LiveTexts
import dev.taiphuong.motif.domain.widget.model.DesignOfTheDay
import dev.taiphuong.motif.domain.widget.model.HomeWidget
import dev.taiphuong.motif.domain.widget.model.WeatherTexts
import dev.taiphuong.motif.domain.widget.model.WidgetArea
import dev.taiphuong.motif.domain.widget.model.WidgetCopy
import dev.taiphuong.motif.domain.widget.rule.daysLeftOn
import dev.taiphuong.motif.domain.widget.rule.recipeOn
import dev.taiphuong.motif.domain.widget.rule.weatherWithoutForecast
import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.widget_save_a_design_first
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WidgetCopyPage(
    widget: WidgetCopy,
    area: WidgetArea,
    day: LocalDate,
    liveTexts: LiveTexts?,
    names: DayNames,
    weather: WeatherTexts? = null,
) {
    when (widget) {
        is HomeWidget ->
            HomeWidgetPage(
                recipe = widget.recipe,
                area = area,
                day = day,
                liveTexts = liveTexts,
                daysLeft = widget.daysLeftOn(day),
                names = names,
                weather = weather ?: widget.weatherWithoutForecast(),
            )

        is DesignOfTheDay -> {
            val recipe = widget.recipeOn(day)
            if (recipe == null) NoDesignPage(area) else DesignOfTheDayPage(recipe, area)
        }
    }
}

@Composable
private fun NoDesignPage(area: WidgetArea) {
    val fixedTextSize = Density(LocalDensity.current.density, fontScale = 1f)
    CompositionLocalProvider(LocalDensity provides fixedTextSize) {
        MotifTheme(darkTheme = false) {
            Box(
                modifier = Modifier
                    .size(area.width.dp, area.height.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.widget_save_a_design_first),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

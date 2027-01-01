package dev.taiphuong.motif.feature.practice.impl.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.taiphuong.motif.core.designsystem.component.DisplayOnly
import dev.taiphuong.motif.core.designsystem.component.MotifProgressBar
import dev.taiphuong.motif.core.designsystem.withPhoneDigits
import dev.taiphuong.motif.domain.design.model.Design
import dev.taiphuong.motif.domain.design.prompt.DetailKind
import dev.taiphuong.motif.domain.practice.model.CheckedGuess
import dev.taiphuong.motif.domain.practice.model.GuessResult
import dev.taiphuong.motif.domain.practice.model.PastGuesses
import dev.taiphuong.motif.domain.practice.usecase.GUESSES_OF_THE_AVERAGE
import dev.taiphuong.motif.feature.practice.impl.Res
import dev.taiphuong.motif.feature.practice.impl.practice_average
import dev.taiphuong.motif.feature.practice.impl.practice_details_found
import dev.taiphuong.motif.feature.practice.impl.practice_kind_background
import dev.taiphuong.motif.feature.practice.impl.practice_kind_border
import dev.taiphuong.motif.feature.practice.impl.practice_kind_corners
import dev.taiphuong.motif.feature.practice.impl.practice_kind_font
import dev.taiphuong.motif.feature.practice.impl.practice_kind_glass
import dev.taiphuong.motif.feature.practice.impl.practice_kind_main_color
import dev.taiphuong.motif.feature.practice.impl.practice_kind_motion
import dev.taiphuong.motif.feature.practice.impl.practice_kind_panels
import dev.taiphuong.motif.feature.practice.impl.practice_kind_parts
import dev.taiphuong.motif.feature.practice.impl.practice_kind_second_color
import dev.taiphuong.motif.feature.practice.impl.practice_kind_space
import dev.taiphuong.motif.feature.practice.impl.practice_kind_text_color
import dev.taiphuong.motif.feature.practice.impl.practice_kind_type
import dev.taiphuong.motif.feature.practice.impl.practice_often_left_out
import dev.taiphuong.motif.feature.practice.impl.practice_score
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val SmallDesignWidth = 110.dp

@Composable
internal fun ScoreCard(design: Design, checked: CheckedGuess) {
    val page = design.recipe.pageSize
    ResultCard {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            DisplayOnly(Modifier.width(SmallDesignWidth).aspectRatio(page.width / page.height)) {
                WholeDesign(design.recipe, Modifier.fillMaxSize())
            }
            Column(Modifier.weight(1f)) {
                Score(checked.result)
                checked.past?.let { Average(it) }
            }
        }
    }
}

@Composable
private fun Score(result: GuessResult) {
    val found = result.found.size
    val total = found + result.missed.size
    Column(Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
        Text(
            text = stringResource(Res.string.practice_score, found.withPhoneDigits(), total.withPhoneDigits()),
            style = MaterialTheme.typography.displaySmallEmphasized,
        )
        Text(
            text = stringResource(Res.string.practice_details_found),
            style = MaterialTheme.typography.titleMediumEmphasized,
        )
    }
    MotifProgressBar(
        fraction = found / total.toFloat(),
        isWaving = false,
        modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth().clearAndSetSemantics { },
    )
}

@Composable
private fun Average(past: PastGuesses) {
    Text(
        text = stringResource(
            Res.string.practice_average,
            GUESSES_OF_THE_AVERAGE.withPhoneDigits(),
            past.averagePercent.withPhoneDigits(),
        ),
        style = MaterialTheme.typography.titleSmallEmphasized,
    )
    if (past.oftenLeftOut.isNotEmpty()) {
        val kinds = past.oftenLeftOut.map { stringResource(it.label) }.joinToString()
        Text(
            text = stringResource(Res.string.practice_often_left_out, kinds),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private val DetailKind.label: StringResource
    get() = when (this) {
        DetailKind.TYPE -> Res.string.practice_kind_type
        DetailKind.BACKGROUND -> Res.string.practice_kind_background
        DetailKind.PANELS -> Res.string.practice_kind_panels
        DetailKind.MAIN_COLOR -> Res.string.practice_kind_main_color
        DetailKind.SECOND_COLOR -> Res.string.practice_kind_second_color
        DetailKind.TEXT_COLOR -> Res.string.practice_kind_text_color
        DetailKind.CORNERS -> Res.string.practice_kind_corners
        DetailKind.SPACE -> Res.string.practice_kind_space
        DetailKind.BORDER -> Res.string.practice_kind_border
        DetailKind.GLASS -> Res.string.practice_kind_glass
        DetailKind.FONT -> Res.string.practice_kind_font
        DetailKind.MOTION -> Res.string.practice_kind_motion
        DetailKind.PART -> Res.string.practice_kind_parts
    }

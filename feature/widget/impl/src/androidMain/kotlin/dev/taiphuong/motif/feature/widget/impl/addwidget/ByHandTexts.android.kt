package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.widget_by_hand_body
import dev.taiphuong.motif.feature.widget.impl.widget_by_hand_title
import dev.taiphuong.motif.feature.widget.impl.widget_step_one
import dev.taiphuong.motif.feature.widget.impl.widget_step_three
import dev.taiphuong.motif.feature.widget.impl.widget_step_two
import org.jetbrains.compose.resources.stringResource

@Composable
internal actual fun byHandTexts(designTitle: String): ByHandTexts = ByHandTexts(
    title = stringResource(Res.string.widget_by_hand_title),
    body = stringResource(Res.string.widget_by_hand_body),
    steps = listOf(
        stringResource(Res.string.widget_step_one),
        stringResource(Res.string.widget_step_two),
        stringResource(Res.string.widget_step_three),
    ),
)

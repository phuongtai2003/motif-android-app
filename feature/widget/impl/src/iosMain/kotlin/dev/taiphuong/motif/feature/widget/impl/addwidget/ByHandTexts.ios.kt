package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.runtime.Composable
import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.widget_ready_body
import dev.taiphuong.motif.feature.widget.impl.widget_ready_step_three
import dev.taiphuong.motif.feature.widget.impl.widget_ready_step_two
import dev.taiphuong.motif.feature.widget.impl.widget_ready_title
import dev.taiphuong.motif.feature.widget.impl.widget_step_one
import org.jetbrains.compose.resources.stringResource

@Composable
internal actual fun byHandTexts(designTitle: String): ByHandTexts = ByHandTexts(
    title = stringResource(Res.string.widget_ready_title),
    body = stringResource(Res.string.widget_ready_body),
    steps = listOf(
        stringResource(Res.string.widget_step_one),
        stringResource(Res.string.widget_ready_step_two),
        stringResource(Res.string.widget_ready_step_three, designTitle),
    ),
)

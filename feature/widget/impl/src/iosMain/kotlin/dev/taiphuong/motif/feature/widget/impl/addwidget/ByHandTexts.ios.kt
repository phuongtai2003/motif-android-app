package dev.taiphuong.motif.feature.widget.impl.addwidget

import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.widget_ready_body
import dev.taiphuong.motif.feature.widget.impl.widget_ready_step_three
import dev.taiphuong.motif.feature.widget.impl.widget_ready_step_two
import dev.taiphuong.motif.feature.widget.impl.widget_ready_title
import dev.taiphuong.motif.feature.widget.impl.widget_step_one

internal actual val byHandTexts: ByHandTexts = ByHandTexts(
    title = Res.string.widget_ready_title,
    body = Res.string.widget_ready_body,
    steps = listOf(Res.string.widget_step_one, Res.string.widget_ready_step_two, Res.string.widget_ready_step_three),
)

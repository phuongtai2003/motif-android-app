package dev.taiphuong.motif.feature.widget.impl.addwidget

import dev.taiphuong.motif.feature.widget.impl.Res
import dev.taiphuong.motif.feature.widget.impl.widget_by_hand_body
import dev.taiphuong.motif.feature.widget.impl.widget_by_hand_title
import dev.taiphuong.motif.feature.widget.impl.widget_step_one
import dev.taiphuong.motif.feature.widget.impl.widget_step_three
import dev.taiphuong.motif.feature.widget.impl.widget_step_two

internal actual val byHandTexts: ByHandTexts = ByHandTexts(
    title = Res.string.widget_by_hand_title,
    body = Res.string.widget_by_hand_body,
    steps = listOf(Res.string.widget_step_one, Res.string.widget_step_two, Res.string.widget_step_three),
)

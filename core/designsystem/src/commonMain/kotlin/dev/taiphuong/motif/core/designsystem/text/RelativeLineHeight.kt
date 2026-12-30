package dev.taiphuong.motif.core.designsystem.text

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.em

fun TextStyle.withRelativeLineHeight(): TextStyle = copy(lineHeight = (lineHeight.value / fontSize.value).em)

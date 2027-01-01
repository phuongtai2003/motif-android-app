package dev.taiphuong.motif.core.render

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.SystemFont

@OptIn(ExperimentalTextApi::class)
internal actual val EmojiFont: FontFamily = FontFamily(SystemFont("Apple Color Emoji"))

package dev.taiphuong.motif.feature.widget.impl.addwidget

import androidx.compose.runtime.Composable

internal class ByHandTexts(val title: String, val body: String, val steps: List<String>)

@Composable
internal expect fun byHandTexts(designTitle: String): ByHandTexts

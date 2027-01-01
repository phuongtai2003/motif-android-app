package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.domain.design.blocks.Block

internal class NavigationItem(val icon: String, val name: String)

internal fun Block.numbers(): List<String> =
    lines.first().map { number -> number.toFloat().toString().removeSuffix(".0") }

internal fun Block.rowsOfEqualLength(): List<List<String>> {
    val columns = lines.maxOf { it.size }
    return lines.map { cells -> List(columns) { cells.getOrElse(it) { "" } } }
}

internal fun Block.navigationItems(): List<NavigationItem> = lines.first().map { item ->
    if (item.first().isLetterOrDigit()) {
        NavigationItem(icon = item.take(1), name = item)
    } else {
        NavigationItem(icon = item.substringBefore(' '), name = item.substringAfter(' ', ""))
    }
}

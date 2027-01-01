package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockPage
import dev.taiphuong.motif.domain.design.blocks.PlacedBlock

internal class BlockCode(val calls: List<String>, val functions: List<String>) {
    constructor(call: String, vararg functions: String) : this(listOf(call), functions.toList())
}

internal class BlocksCode(
    arrangement: BlockArrangement,
    page: BlockPage,
    private val language: CodeLanguage,
    private val values: CodeValues,
    pieceOf: (placed: PlacedBlock, isAloneInRow: Boolean) -> BlockCode,
) {
    private val codes: Map<PlacedBlock, BlockCode> = page.blocks.associateWith { placed ->
        pieceOf(placed, arrangement.rows.any { it.blocks.singleOrNull() == placed.block })
    }

    private val namesWithTwoLooks: Set<String> = functionsOn(isPanel = false)
        .intersect(functionsOn(isPanel = true))
        .filter { values.putInto(it, isOnPanel = false) != values.putInto(it, isOnPanel = true) }
        .flatMap { function -> language.declaredName.findAll(function).map { it.groupValues[1] } }
        .toSet()

    val functions: List<String> = codes
        .flatMap { (placed, code) -> code.functions.map { named(values.putInto(it, placed.isOnPanel), placed) } }
        .distinct()

    fun callsOf(placed: PlacedBlock): List<String> = codes.getValue(placed).calls.map { named(it, placed) }

    private fun functionsOn(isPanel: Boolean): Set<String> =
        codes.filterKeys { it.isOnPanel == isPanel }.values.flatMap { it.functions }.toSet()

    private fun named(code: String, placed: PlacedBlock): String = code.replaceWords { word ->
        if (placed.isOnPanel && word in namesWithTwoLooks) word + ON_PANEL else word
    }
}

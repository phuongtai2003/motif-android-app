package dev.taiphuong.motif.core.render.blocks

import dev.taiphuong.motif.domain.design.model.sharedTokens
import java.io.File
import kotlin.test.assertEquals
import org.junit.Test

class BlockPartsTest {
    private val lines = File("src/commonMain/kotlin/dev/taiphuong/motif/core/render/blocks").walk()
        .filter { it.extension == "kt" }
        .flatMap { it.readLines() }
        .toList()

    @Test
    fun `every part name of a block is a token`() {
        assertEquals(emptySet(), namesIn(lines.filter { "part(" in it }) - sharedTokens.keys)
    }

    @Test
    fun `every token that a prompt can name is a part of a block`() {
        assertEquals(emptySet(), sharedTokens.keys - namesIn(lines))
    }

    private fun namesIn(lines: List<String>): Set<String> =
        lines.flatMap { line -> Regex(""""(\w+)"""").findAll(line).map { it.groupValues[1] } }.toSet()
}

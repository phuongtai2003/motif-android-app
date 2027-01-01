package dev.taiphuong.motif.core.render.code

import dev.taiphuong.motif.core.render.projectRoot
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

private const val EXPORTED_FOLDER = "core/render/src/androidHostTest/kotlin/exported"
private const val NEW_FOLDER = "core/render/build/exported"

class ExportedCodeTest {
    @Test
    fun `the exported files are what the app copies today`() {
        val changed = exportedDesigns.filter { it.codeInPackage() != it.fileIn(EXPORTED_FOLDER).textOrNull() }
        changed.forEach { design ->
            val newFile = design.fileIn(NEW_FOLDER)
            newFile.parentFile.mkdirs()
            newFile.writeText(design.codeInPackage())
        }
        val names = changed.joinToString(" ") { "$NEW_FOLDER/${it.name}" }
        assertTrue(changed.isEmpty(), "The exported code changed. Look at it, then run: cp -r $names $EXPORTED_FOLDER/")
    }

    @Test
    fun `the four designs show every look of the blocks for reading`() {
        val looks = designsWithEveryLook.flatMap { design ->
            val arrangement = checkNotNull(design.recipe.blocks)
            arrangement.kinds.map(arrangement::lookOf)
        }

        assertEquals(BlockLook.entries.filter { it.kind <= BlockKind.CHAT }.toSet(), looks.toSet())
    }

    @Test
    fun `the blur library has the version that the app uses`() {
        val version = projectRoot.resolve("gradle/libs.versions.toml").readLines()
            .first { it.startsWith("haze = ") }
            .substringAfter('"')
            .substringBefore('"')
        val glass = exportedDesigns.first { it.name == "glass" }

        assertEquals("dev.chrisbanes.haze:haze-blur:$version", composeCodeOf(glass.recipe).library)
    }
}

private fun ExportedDesign.fileIn(folder: String): File =
    projectRoot.resolve("$folder/$name/${name.replaceFirstChar(Char::uppercase)}.kt")

private fun ExportedDesign.codeInPackage(): String =
    composeCodeOf(recipe).file.replaceFirst("import ", "package exported.$name\n\nimport ")

private fun File.textOrNull(): String? = if (exists()) readText() else null

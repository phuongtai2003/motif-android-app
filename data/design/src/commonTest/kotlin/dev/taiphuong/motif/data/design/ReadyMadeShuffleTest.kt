package dev.taiphuong.motif.data.design

import dev.taiphuong.motif.data.design.mapper.parsePresets
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.Block
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.BlockRow
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.rule.ShuffleLocks
import dev.taiphuong.motif.domain.design.rule.ShuffleResult
import dev.taiphuong.motif.domain.design.rule.colorBehindText
import dev.taiphuong.motif.domain.design.rule.contrastRatio
import dev.taiphuong.motif.domain.design.rule.shuffleRecipe
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

private const val SHUFFLES_PER_DESIGN = 100
private const val MIN_TEXT_CONTRAST = 4.5

class ReadyMadeShuffleTest {
    private val presets = parsePresets(PRESETS_JSON)
    private val designs = readReadyMade()
    private val designsOnPages = designs.filter { it.blocks.widget == null }

    @Test
    fun `every shuffle keeps the rows and has valid tokens and readable text`() = designs.forEach { design ->
        shufflesOf(design).forEach { (recipe) ->
            val text = assertIs<TokenValue.Color>(recipe.tokens["text"]).hex
            val page = assertIs<TokenValue.Color>(recipe.tokens["bg"]).hex
            val panel = assertNotNull(colorBehindText(recipe.tokens))

            assertEquals(design.blocks.rows, recipe.blocks?.rows)
            assertEquals(defaultTokens.keys, recipe.tokens.keys)
            recipe.tokens.forEach { (token, value) ->
                assertTrue(sharedTokens.getValue(token).accepts(value), "$token is $value: $recipe")
            }
            assertTrue(contrastRatio(text, page) >= MIN_TEXT_CONTRAST, "$recipe")
            assertTrue(contrastRatio(text, panel) >= MIN_TEXT_CONTRAST, "$recipe")
        }
    }

    @Test
    fun `the prompt of every shuffle names each block once and in its order`() = designsOnPages.forEach { design ->
        val sentences = mutableMapOf<Pair<Block, BlockLook>, String>()
        shufflesOf(design).forEach { (recipe, manifest) ->
            val blocks = checkNotNull(recipe.blocks)
            val positions = blocks.rows.flatMap { it.blocks }.map { block ->
                val look = blocks.lookOf(block.kind)
                val sentence = sentences.getOrPut(block to look) { blocks.sentenceOf(block, look) }
                val position = manifest.prompt.indexOf(sentence)

                assertTrue(position >= 0, "\"$sentence\" is missing: ${manifest.prompt}")
                assertEquals(position, manifest.prompt.lastIndexOf(sentence), "\"$sentence\": ${manifest.prompt}")
                position
            }
            assertEquals(positions.sorted(), positions, manifest.prompt)
        }
    }

    private fun shufflesOf(design: ReadyMade): Sequence<ShuffleResult.Shuffled> {
        val recipe = Recipe(ARRANGED_TEMPLATE, design.title, emptyMap(), defaultTokens, emptyList(), design.blocks)
        return (0 until SHUFFLES_PER_DESIGN).asSequence().map { seed ->
            assertIs<ShuffleResult.Shuffled>(
                shuffleRecipe(recipe, ShuffleLocks(), emptyList(), presets, Random(seed)),
            )
        }
    }

    private fun BlockArrangement.sentenceOf(block: Block, look: BlockLook): String =
        BlockArrangement(type, listOf(BlockRow(listOf(block), isOnPanel = false)), mapOf(block.kind to look))
            .toManifest("Alone").prompt
            .substringAfter("From top to bottom: ")
            .substringBefore(". The panel color is ")
            .substringBefore(". Everything has ")
            .drop(1)
}

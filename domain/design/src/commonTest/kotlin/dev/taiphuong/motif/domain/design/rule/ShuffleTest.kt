package dev.taiphuong.motif.domain.design.rule

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.musicCard03
import dev.taiphuong.motif.core.testing.fixture.sampleBlocks
import dev.taiphuong.motif.core.testing.fixture.samplePresets
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.Presets
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.model.SlotSpec
import dev.taiphuong.motif.domain.design.model.StylePreset
import dev.taiphuong.motif.domain.design.model.TemplateManifest
import dev.taiphuong.motif.domain.design.model.TokenSpec
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.design.model.TonePreset
import dev.taiphuong.motif.domain.design.model.resolved
import dev.taiphuong.motif.domain.design.model.sharedTokens
import dev.taiphuong.motif.domain.design.widget.WidgetKind
import dev.taiphuong.motif.domain.design.widget.sampleWidget
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ShuffleTest {
    private val seeds = 0 until 20
    private val brutalist = samplePresets.styles.single()
    private val warm = samplePresets.tones.single()
    private val warmPalette = warm.palettes.single()

    private val glass = StylePreset("glassmorphism", mapOf("surfaceAlpha" to TokenSpec.Number(10, 10)))
    private val midnight = TonePreset(
        name = "midnight",
        palettes = listOf(
            Palette(
                mapOf(
                    "bg" to TokenValue.Color("#14161F"),
                    "surface" to TokenValue.Color("#1F2330"),
                    "primary" to TokenValue.Color("#8FA3FF"),
                    "accent" to TokenValue.Color("#D98BA0"),
                    "text" to TokenValue.Color("#EDEFF7"),
                ),
            ),
        ),
    )
    private val twoTonePresets = Presets(listOf(brutalist, glass), listOf(warm, midnight))

    private val blockPresets = twoTonePresets.copy(styles = twoTonePresets.styles + variedPresets.styles)

    private val sampler = musicCard03.copy(
        id = "sampler_01",
        slots = mapOf("body" to SlotSpec(maxLength = 64, default = "Three friends and a ferry.")),
        tokens = musicCard03.tokens - "blur" + ("borderWidth" to TokenValue.Number(1)),
        prompt = "",
    )
    private val button = musicCard03.copy(id = "cta_button_01", type = ComponentType.BUTTON)
    private val allTemplates = listOf(musicCard03, sampler, button)

    private val recipe = Recipe(
        template = "music_card_03",
        title = "Tidal Glass",
        slots = mapOf("title" to "Slow Harbor"),
        tokens = emptyMap(),
        tags = listOf("calm"),
    ).resolved(musicCard03)
    private val everyToken = musicCard03.tokens.keys

    private fun shuffle(
        recipe: Recipe = this.recipe,
        locks: ShuffleLocks = ShuffleLocks(),
        templates: List<TemplateManifest> = allTemplates,
        presets: Presets = samplePresets,
        seed: Int = 0,
    ): ShuffleResult = shuffleRecipe(recipe, locks, templates, presets, Random(seed))

    private fun shuffled(
        recipe: Recipe = this.recipe,
        locks: ShuffleLocks = ShuffleLocks(),
        presets: Presets = samplePresets,
        seed: Int = 0,
    ): Recipe = assertIs<ShuffleResult.Shuffled>(shuffle(recipe, locks, presets = presets, seed = seed)).recipe

    private fun shuffledToSampler(locks: ShuffleLocks): Recipe =
        seeds.map { shuffled(locks = locks, seed = it) }.first { it.template == sampler.id }

    private fun recipeWith(vararg tokens: Pair<String, TokenValue>) = recipe.copy(tokens = recipe.tokens + tokens)

    private fun recipeOnGray(gray: String) =
        recipeWith("bg" to TokenValue.Color(gray), "surface" to TokenValue.Color(gray))

    @Test
    fun `locked tokens keep their values`() {
        val locked = setOf("primary", "radius", "font")

        val result = shuffled(locks = ShuffleLocks(tokens = locked))

        locked.forEach { assertEquals(recipe.tokens[it], result.tokens[it], it) }
    }

    @Test
    fun `a locked template stays with its texts and its title`() {
        seeds.forEach { seed ->
            val result = shuffled(seed = seed)

            assertEquals(recipe.template, result.template)
            assertEquals(recipe.slots, result.slots)
            assertEquals(recipe.title, result.title)
        }
    }

    @Test
    fun `open tokens that the style names get values of the style`() {
        val result = shuffled()

        assertEquals(TokenValue.Number(100), result.tokens["surfaceAlpha"])
        assertEquals(TokenValue.Number(0), result.tokens["blur"])
        assertEquals(TokenValue.Number(2), result.tokens["radius"])
        assertEquals(TokenValue.Number(12), result.tokens["space"])
        assertEquals(TokenValue.Option("mono"), result.tokens["font"])
    }

    @Test
    fun `both ends of a range of the style can be picked`() {
        val style = StylePreset("minimal", mapOf("radius" to TokenSpec.Number(4, 5)))
        val presets = Presets(listOf(style), listOf(warm))

        val picked = seeds.map { shuffled(presets = presets, seed = it).tokens["radius"] }.toSet()

        assertEquals(setOf<TokenValue?>(TokenValue.Number(4), TokenValue.Number(5)), picked)
    }

    @Test
    fun `open colors are the colors of the palette`() {
        val result = shuffled()

        assertEquals<Map<String, TokenValue>>(warmPalette.colors, result.tokens.filterKeys { it in warmPalette.colors })
    }

    @Test
    fun `an open token that the style does not name gets a value of its shared range`() {
        val smooth = recipeWith("pressEase" to TokenValue.Option("smooth"))

        val picked = seeds.map { shuffled(smooth, seed = it).tokens }

        listOf("pressEase", "pressDuration").forEach { name ->
            val values = picked.map { it.getValue(name) }
            assertTrue(values.all { sharedTokens.getValue(name).accepts(it) }, name)
            assertTrue(values.distinct().size > 1, name)
        }
    }

    @Test
    fun `a locked white text gets a dark tone`() {
        seeds.forEach { seed ->
            val result = shuffled(locks = ShuffleLocks(setOf("text")), presets = twoTonePresets, seed = seed)

            assertEquals(TokenValue.Color("#FFFFFF"), result.tokens["text"])
            assertEquals(midnight.palettes.single().colors["bg"], result.tokens["bg"])
        }
    }

    @Test
    fun `an open text that no palette makes readable becomes black`() {
        val locks = ShuffleLocks(setOf("bg", "surface"))

        val result = shuffled(recipeOnGray("#777777"), locks, twoTonePresets)

        assertEquals(TokenValue.Color("#000000"), result.tokens["text"])
    }

    @Test
    fun `an open text becomes white where black can not be read`() {
        val locks = ShuffleLocks(setOf("bg", "surface"))

        val result = shuffled(recipeOnGray("#737373"), locks, twoTonePresets)

        assertEquals(TokenValue.Color("#FFFFFF"), result.tokens["text"])
    }

    @Test
    fun `a locked gray text on a locked gray background stays and gets the best contrast`() {
        val gray = TokenValue.Color("#777777")
        val grayOnGray = recipeWith("bg" to gray, "text" to gray)

        seeds.forEach { seed ->
            val result = shuffled(grayOnGray, ShuffleLocks(setOf("bg", "text")), twoTonePresets, seed)

            assertEquals(gray, result.tokens["bg"])
            assertEquals(gray, result.tokens["text"])
            assertEquals(listOf("brutalist", "warm", "calm"), result.tags)
        }
    }

    @Test
    fun `an open template lock picks any template of the same type`() {
        val picked = seeds.map { shuffled(locks = ShuffleLocks(isTemplateLocked = false), seed = it).template }.toSet()

        assertEquals(setOf(musicCard03.id, sampler.id), picked)
    }

    @Test
    fun `the result holds the manifest of the picked template`() {
        seeds.forEach { seed ->
            val result = shuffle(locks = ShuffleLocks(isTemplateLocked = false), seed = seed)

            val shuffled = assertIs<ShuffleResult.Shuffled>(result)
            assertEquals(shuffled.recipe.template, shuffled.manifest.id)
        }
    }

    @Test
    fun `a new template brings its default texts`() {
        val result = shuffledToSampler(ShuffleLocks(isTemplateLocked = false))

        assertEquals(mapOf("body" to "Three friends and a ferry."), result.slots)
    }

    @Test
    fun `a new template keeps the locked tokens that it has and drops the others`() {
        val result = shuffledToSampler(ShuffleLocks(setOf("radius", "blur"), isTemplateLocked = false))

        assertEquals(recipe.tokens["radius"], result.tokens["radius"])
        assertFalse("blur" in result.tokens)
    }

    @Test
    fun `a token that only the new template has gets a value of the style`() {
        val result = shuffledToSampler(ShuffleLocks(everyToken, isTemplateLocked = false))

        assertEquals(TokenValue.Number(4), result.tokens["borderWidth"])
    }

    @Test
    fun `the only template of its type stays when its lock is open`() {
        val result = shuffle(locks = ShuffleLocks(isTemplateLocked = false), templates = listOf(musicCard03, button))

        assertEquals(musicCard03, assertIs<ShuffleResult.Shuffled>(result).manifest)
    }

    @Test
    fun `nothing changes when every token and the template are locked`() {
        assertEquals(ShuffleResult.EverythingLocked, shuffle(locks = ShuffleLocks(everyToken)))
    }

    @Test
    fun `nothing changes when every token is locked and the type has one template`() {
        val locks = ShuffleLocks(everyToken, isTemplateLocked = false)

        assertEquals(ShuffleResult.EverythingLocked, shuffle(locks = locks, templates = listOf(musicCard03, button)))
    }

    @Test
    fun `nothing changes when only the press duration of a spring is open`() {
        assertEquals(ShuffleResult.EverythingLocked, shuffle(locks = ShuffleLocks(everyToken - "pressDuration")))
    }

    @Test
    fun `the press duration of a spring keeps its value`() {
        seeds.forEach { assertEquals(recipe.tokens["pressDuration"], shuffled(seed = it).tokens["pressDuration"]) }
    }

    @Test
    fun `the picked style and tone replace the style tags and the tone tags`() {
        val tagged = recipe.copy(tags = listOf("glassmorphism", "calm", "warm", "ocean"))

        seeds.forEach { seed ->
            val result = shuffled(tagged, ShuffleLocks(setOf("text")), twoTonePresets, seed)

            assertTrue(result.tags.first() in listOf("brutalist", "glassmorphism"))
            assertEquals(listOf("midnight", "calm", "ocean"), result.tags.drop(1))
        }
    }

    @Test
    fun `the tone tags stay when every color is locked`() {
        val tagged = recipe.copy(tags = listOf("warm", "calm"))

        val result = shuffled(tagged, ShuffleLocks(warmPalette.colors.keys))

        assertEquals(listOf("brutalist", "warm", "calm"), result.tags)
    }

    @Test
    fun `the style tags stay when no open token is named by the style`() {
        val tagged = recipe.copy(tags = listOf("brutalist", "calm"))

        val result = shuffled(tagged, ShuffleLocks(brutalist.ranges.keys))

        assertEquals(listOf("warm", "brutalist", "calm"), result.tags)
    }

    @Test
    fun `a design keeps at most four tags with the new ones first`() {
        val tagged = recipe.copy(tags = listOf("calm", "ocean", "harbor", "night"))

        assertEquals(listOf("brutalist", "warm", "calm", "ocean"), shuffled(tagged).tags)
    }

    @Test
    fun `100 shuffles of a design made of blocks keep its rows and stay readable`() = sampleBlocks.forEach { sample ->
        repeat(100) { seed ->
            val result = shuffled(sample.recipe, presets = blockPresets, seed = seed)

            val blocks = checkNotNull(result.blocks)
            assertEquals(sample.arrangement.rows, blocks.rows)
            assertEquals(blocks.kinds, blocks.looks.keys)
            assertEquals(sharedTokens.keys, result.tokens.keys)
            assertTrue(result.tokens.all { (name, value) -> sharedTokens.getValue(name).accepts(value) }, "$result")
            assertTrue(result.textContrast() >= MIN_TEXT_CONTRAST, "$result")
            val hasLoudStyle = result.tags.first() in listOf("brutalist", "retro", "playful")
            assertTrue(hasLoudStyle || blocks.looks.values.none { it.isLoud }, "$result")
        }
    }

    @Test
    fun `locked looks and colors stay and an open text gets readable on them`() = sampleBlocks.forEach { sample ->
        val gray = TokenValue.Color("#777777")
        val onGray = sample.recipe.copy(tokens = sample.recipe.tokens + mapOf("bg" to gray, "surface" to gray))
        val locks = ShuffleLocks(setOf("bg", "surface"), areLooksLocked = true)
        val shownColors = sample.arrangement.toManifest(sample.title).tokens.keys.intersect(locks.tokens)

        seeds.forEach { seed ->
            val result = shuffled(onGray, locks, blockPresets, seed)

            assertEquals(onGray.blocks, result.blocks)
            shownColors.forEach { assertEquals(gray, result.tokens[it], "$it of $result") }
            assertTrue(result.textContrast() >= MIN_TEXT_CONTRAST, "$result")
        }
    }

    @Test
    fun `a design made of blocks changes until its looks and all its shown tokens are locked`() {
        val sample = sampleBlocks.first()
        val shownTokens = sample.arrangement.toManifest(sample.title).tokens.keys

        val lockedTokens = shuffle(sample.recipe, ShuffleLocks(shownTokens))
        val everythingLocked = shuffle(sample.recipe, ShuffleLocks(shownTokens, areLooksLocked = true))

        val recipe = assertIs<ShuffleResult.Shuffled>(lockedTokens).recipe
        shownTokens.forEach { assertEquals(sample.recipe.tokens[it], recipe.tokens[it], it) }
        assertEquals(ShuffleResult.EverythingLocked, everythingLocked)
    }

    @Test
    fun `a locked token keeps its value while a look hides it`() = sampleBlocks.forEach { sample ->
        val tokens = sample.recipe.tokens

        seeds.forEach { seed ->
            val result = shuffled(sample.recipe, ShuffleLocks(tokens.keys), blockPresets, seed)

            assertEquals(tokens, result.tokens.filterKeys { it in tokens }, sample.title)
        }
    }

    @Test
    fun `a shuffled widget gets new looks for own and filled blocks and keeps its texts`() =
        WidgetKind.entries.forEach { kind ->
            val widget = widgetRecipe(kind)

            val results = (0 until 100).map { shuffled(widget, presets = blockPresets, seed = it) }

            val arrangements = results.map { checkNotNull(it.blocks) }
            assertEquals(setOf(widget.blocks?.rows), arrangements.map { it.rows }.toSet())
            (kind.own + kind.filled).forEach { block ->
                assertTrue(arrangements.map { it.looks.getValue(block) }.distinct().size > 1, "$block of $kind")
            }
            assertTrue(results.all { it.textContrast() >= MIN_TEXT_CONTRAST }, "$kind")
        }

    @Test
    fun `locked looks and a locked token of a widget stay`() = WidgetKind.entries.forEach { kind ->
        val widget = shuffled(widgetRecipe(kind), presets = blockPresets)
        val locks = ShuffleLocks(setOf("primary"), areLooksLocked = true)

        val results = seeds.map { shuffled(widget, locks, blockPresets, it) }

        results.forEach { result ->
            assertEquals(widget.blocks, result.blocks)
            assertEquals(widget.tokens["primary"], result.tokens["primary"])
        }
        assertTrue(results.map { it.tokens["bg"] }.distinct().size > 1, "$kind")
    }

    @Test
    fun `a widget without room for a scene never gets one`() {
        val loudPresets = blockPresets.copy(styles = listOf(brutalist))

        val kindsWithScene = WidgetKind.entries.filter { kind ->
            (0 until 100).any { seed ->
                val widget = shuffled(widgetRecipe(kind), presets = loudPresets, seed = seed).blocks
                widget?.lookOf(BlockKind.PICTURE) == BlockLook.PICTURE_SCENE
            }
        }

        assertEquals(
            listOf(WidgetKind.CLOCK, WidgetKind.DATE, WidgetKind.COUNTDOWN, WidgetKind.QUOTE),
            kindsWithScene,
        )
    }

    @Test
    fun `every look is open to a design that is no widget`() = sampleBlocks.forEach { sample ->
        sample.arrangement.kinds.forEach { assertEquals(it.looks, sample.arrangement.looksFor(it)) }
    }

    private fun widgetRecipe(kind: WidgetKind) =
        Recipe(ARRANGED_TEMPLATE, "Sample", emptyMap(), defaultTokens, emptyList(), sampleWidget(kind))

    private fun Recipe.textContrast(): Double {
        val (text, page) = listOf("text", "bg").map { (tokens.getValue(it) as TokenValue.Color).hex }
        return minOf(contrastRatio(text, page), contrastRatio(text, checkNotNull(colorBehindText(tokens))))
    }
}

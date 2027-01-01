package dev.taiphuong.motif.domain.design.widget

import dev.taiphuong.motif.core.testing.fixture.sampleTokenWording
import dev.taiphuong.motif.domain.design.blocks.ARRANGED_TEMPLATE
import dev.taiphuong.motif.domain.design.blocks.BlockArrangement
import dev.taiphuong.motif.domain.design.blocks.BlockLook
import dev.taiphuong.motif.domain.design.blocks.defaultTokens
import dev.taiphuong.motif.domain.design.blocks.toManifest
import dev.taiphuong.motif.domain.design.model.Recipe
import dev.taiphuong.motif.domain.design.prompt.vaguePromptOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

private const val PAGE = "on a {bg} background, with {text} text in {font}."
private const val GLASS = "The widget itself is {surfaceAlpha}, with {blur} behind it. " +
    "Where it is see-through, a large {accent} circle and a large {primary} circle lie behind it."

class WidgetPromptTest {
    @Test
    fun `the prompt of a clock`() = assertPrompt(
        "Design a home screen widget “Sample”, a clock, $PAGE " +
            "It shows a large drawn 🍓 on a {accent} flower shape, a small caption “Strawberry o'clock” " +
            "and a huge {primary} “9:41”. " +
            "The time is an example: the widget always shows the current one. It has {space}. $GLASS",
        WidgetKind.CLOCK,
        BlockLook.PICTURE_FLOWER,
        BlockLook.BIG_VALUE_COLORED,
    )

    @Test
    fun `the prompt of a date`() = assertPrompt(
        "Design a home screen widget “Sample”, today's date, $PAGE " +
            "It shows a large drawn 🌿, a large bold {primary} heading “Friday”, a small caption “May” " +
            "and a huge “14” on a {primary} block. " +
            "The date is an example: the widget always shows today. It has {space}. " +
            "Its shapes have {radius} and {borderWidth}. $GLASS",
        WidgetKind.DATE,
        BlockLook.PICTURE_PLAIN,
        BlockLook.HEADING_COLORED,
        BlockLook.BIG_VALUE_FILLED,
    )

    @Test
    fun `the prompt of a month`() = assertPrompt(
        "Design a home screen widget “Sample”, a calendar of the month, $PAGE " +
            "It shows a large drawn 🐢 on a {accent} flower shape, a small caption “Slow and steady” " +
            "and a calendar of “May” with a small tile in the panel color for each day " +
            "and day 14 picked in {primary}. " +
            "The month is an example: the widget always shows the current one, with today picked. " +
            "The panel color is {surface}. It has {space}. Its shapes have {radius}. $GLASS",
        WidgetKind.MONTH,
        BlockLook.PICTURE_FLOWER,
        BlockLook.CALENDAR_TILES,
    )

    @Test
    fun `the prompt of the weather`() = assertPrompt(
        "Design a home screen widget “Sample”, the weather of a city, $PAGE " +
            "It shows a small caption “Hoi An”, a huge “28°” with the caption “▲ 31°  ▼ 24°” " +
            "and a large drawn ⛅ on a {accent} flower shape. " +
            "The weather is an example: the widget shows the forecast of now. " +
            "Its largest size has a {surface} panel with the next four times, such as “12:00”, ⛅ and “30°”. " +
            "It has {space}. Its shapes have {radius} and {borderWidth}. $GLASS",
        WidgetKind.WEATHER,
        BlockLook.PICTURE_FLOWER,
    )

    @Test
    fun `the prompt of a countdown`() = assertPrompt(
        "Design a home screen widget “Sample”, a countdown to a day, $PAGE " +
            "It shows a large drawn ⛩️ on a wide picture that fades from {primary} to {accent}, " +
            "a small caption “days until Japan” and a huge “12”. " +
            "The number is an example: the widget counts down each day. It has {space}. " +
            "Its shapes have {radius} and {borderWidth}. $GLASS",
        WidgetKind.COUNTDOWN,
        BlockLook.PICTURE_SCENE,
    )

    @Test
    fun `the prompt of the progress of the year`() = assertPrompt(
        "Design a home screen widget “Sample”, the progress of the year, $PAGE " +
            "It shows a large drawn 🚀 on a {accent} circle, " +
            "a thick {primary} ring at 36% with the caption “of 2027” " +
            "and a wavy {primary} progress line at 36% with “Day 134” and “231 days left”. " +
            "The numbers are examples: the widget counts on each day. It has {space}. " +
            "Its shapes have {borderWidth}. $GLASS",
        WidgetKind.PROGRESS,
        BlockLook.RING_THICK,
        BlockLook.PROGRESS_WAVE,
    )

    @Test
    fun `the prompt of a quote`() {
        val line = sampleWidget(WidgetKind.QUOTE).blocksAt(LocalDate(2027, 5, 14)).last().value(0)

        assertPrompt(
            "Design a home screen widget “Sample”, a new line to read each day, $PAGE " +
                "It shows a large drawn 📖 on a {accent} flower shape, " +
                "a small caption “Today's line” in spaced capitals and a large bold heading “$line” " +
                "on a {primary} marker. " +
                "The line is an example: each day brings another one. It has {space}. Its shapes have {radius}. $GLASS",
            WidgetKind.QUOTE,
            BlockLook.PICTURE_FLOWER,
            BlockLook.CAPTION_CAPITALS,
            BlockLook.HEADING_MARKER,
        )
    }

    @Test
    fun `corners and border are only there with a look that shows them`() {
        val withoutShapes = widget(WidgetKind.CLOCK, BlockLook.PICTURE_FLOWER)
        val withBorder = widget(WidgetKind.CLOCK, BlockLook.PICTURE_CIRCLE)
        val withBoth = widget(WidgetKind.CLOCK, BlockLook.PICTURE_SCENE)

        assertEquals(emptySet(), withoutShapes.shapeTokens())
        assertEquals(setOf("borderWidth"), withBorder.shapeTokens())
        assertEquals(setOf("radius", "borderWidth"), withBoth.shapeTokens())
    }

    @Test
    fun `the vague prompt names style and kind and title`() {
        val recipe = recipeOf(widget(WidgetKind.CLOCK), "Strawberry O'Clock", tags = listOf("food", "playful"))
        val manifest = checkNotNull(recipe.blocks).toManifest(recipe.title)

        val vague = vaguePromptOf(recipe, manifest, sampleTokenWording, styles = setOf("playful"))

        assertEquals("Design a nice playful clock widget called “Strawberry O'Clock”.", vague.text)
        val details = vague.leftOpen.map { it.text }
        assertTrue("mostly see-through widget" in details, "$details")
        assertEquals(listOf("picture", "caption", "big number"), details.takeLast(3))
    }

    @Test
    fun `the vague prompt of a month does not leave open the calendar that it names`() {
        val recipe = recipeOf(widget(WidgetKind.MONTH), "Slow Month", tags = emptyList())
        val manifest = checkNotNull(recipe.blocks).toManifest(recipe.title)

        val vague = vaguePromptOf(recipe, manifest, sampleTokenWording, styles = emptySet())

        assertEquals("Design a nice calendar widget called “Slow Month”.", vague.text)
        assertEquals(listOf("picture", "caption"), vague.leftOpen.map { it.text }.takeLast(2))
    }

    @Test
    fun `each kind says how it looks in three sizes`() {
        val clock = "Show it in three sizes: 4 by 2 cells with the words on the left and the picture on the right, " +
            "2 by 2 with a small picture in the top corner, and 4 by 4 with everything larger and the picture on top."

        val weather = "Show it in three sizes: 4 by 2 cells with the words on the left and the picture on the right, " +
            "2 by 2 with a small picture in the top corner, " +
            "and 4 by 4 with the picture on the right and the panel with the next four times below."

        assertEquals(clock, widget(WidgetKind.CLOCK).toManifest("Sample").responsivePrompt)
        assertEquals(weather, widget(WidgetKind.WEATHER).toManifest("Sample").responsivePrompt)
        WidgetKind.entries.forEach { kind ->
            val sizes = widget(kind).toManifest("Sample").responsivePrompt
            listOf("4 by 2 cells with", ", 2 by 2 with", ", and 4 by 4 with").forEach { assertTrue(it in sizes, sizes) }
        }
    }

    private fun assertPrompt(expected: String, kind: WidgetKind, vararg looks: BlockLook) =
        assertEquals(expected, widget(kind, *looks).toManifest("{Sample}").prompt)

    private fun widget(kind: WidgetKind, vararg looks: BlockLook): BlockArrangement =
        sampleWidget(kind).copy(looks = looks.associateBy { it.kind })

    private fun BlockArrangement.shapeTokens(): Set<String> =
        toManifest("Sample").tokens.keys.intersect(setOf("radius", "borderWidth"))

    private fun recipeOf(blocks: BlockArrangement, title: String, tags: List<String>) =
        Recipe(ARRANGED_TEMPLATE, title, emptyMap(), defaultTokens, tags, blocks)
}

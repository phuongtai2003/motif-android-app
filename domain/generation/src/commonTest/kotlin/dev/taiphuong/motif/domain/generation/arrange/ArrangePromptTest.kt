package dev.taiphuong.motif.domain.generation.arrange

import dev.taiphuong.motif.core.model.ComponentType
import dev.taiphuong.motif.core.testing.fixture.sampleReadyMade
import dev.taiphuong.motif.core.testing.fixture.variedPresets
import dev.taiphuong.motif.domain.design.blocks.BlockKind
import dev.taiphuong.motif.domain.design.blocks.readBlocks
import dev.taiphuong.motif.domain.design.model.Palette
import dev.taiphuong.motif.domain.design.model.ReadyMade
import dev.taiphuong.motif.domain.design.model.TokenValue
import dev.taiphuong.motif.domain.generation.engine.RequestedBy
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

private val triedPartsPrompt = """
What is on a phone screen? Pick 2 or 3 parts to look at and 0 to 2 parts to touch, the most important one first. Pick only what this exact screen is about.

Parts to look at:
big: one huge number, time or word
versus: two sides with a number each
art: one large picture
item: rows with picture, title, detail and value
check: things to tick off
cells: a table with columns
lines: words of a song, a poem or steps
text: a paragraph to read
bars: a bar chart
curve: a line chart
ring: a circle with a percentage
progress: how far something is
chat: messages between two people
tags: a few short words
stars: a rating
Parts to touch:
keys: a grid of keys, with digits, letters or words
player: play and pause
choice: pick one of a few words
stepper: a number with minus and plus
days: a calendar
input: a field to type in
switch: on or off
slider: set a level
button: one main action

Screen: remote control for the TV
Look: item. Touch: keys, slider
Screen: the tide at a small beach
Look: big, curve, item. Touch: switch
Screen: a quiz question about whales
Look: art, text, progress. Touch: choice
Screen: things to pack for the lake
Look: check, progress. Touch: input
Screen: tickets for the opera tonight
Look: cells, art, big. Touch: button
Screen: my running week
Look: bars, big, item. Touch: none
Screen: a login screen for a plant shop
""".trim()

private val triedScreenPrompt = """
You are a designer. Design one phone screen: a login screen for a plant shop

You write it as short lines of text. Each line is one block: "kind: value | value". The kinds you may use:
title: heading
label: small caption
text: one or two sentences to read
input: what to type, such as Your email   (one line for each field)

Write || between blocks to put them side by side. Start a line with > to put it on a panel.

First write "name:", a short name. Then "colors:", five colors #RRGGBB that fit the subject: a calm background, panels, buttons, a second color and texts. Then 6 to 9 lines with the blocks, text and input among them, the most important one first, then stop. Show the thing itself, not a text about it. Say nothing twice. Names, texts and numbers are invented, specific and agree with each other.

Example, a day with too many meetings:
name: Soft Monday
colors: #E3CDB6 #F7EBDD #96472B #C98A2B #33201A
label: Monday, May 14
title: Four things, then nothing
item: ☕ | Coffee with Jo | the corner place | 09:30
item: 📞 | Call the landlord | about the radiator | 11:00
item: 🦷 | Dentist | bring courage | 14:15
progress: 25 | 1 of 4 done | Free at 15:00
input: One more, if you must
nav: 📅 Day | 🗓️ Week | ✅ Done

Example, a jar of coins for a kayak:
name: Kayak Jar
colors: #141414 #282828 #F2F2F2 #8C8C8C #F5F5F5
label: The jar by the door
title: Enough for half a kayak
ring: 48 | 120 of 250
stepper: Coins a day | 2
text: At two a day, you paddle in 65 days.
button: Drop in two

Now design one phone screen: a login screen for a plant shop
""".trim()

private val triedButtonPrompt = """
You are a designer. Design one button: the release of a game

You write it as short lines of text. Each line is one block: "kind: value | value". The kinds you may use:
button: main action
link: second action
label: small caption

First write "name:", a short name. Then 1 or 2 lines with the blocks, then stop. Show the thing itself, not a text about it. Say nothing twice. Names, texts and numbers are invented, specific and agree with each other.

Example, turning the amplifier up:
name: Louder Knob
label: The knob says ten
button: Make it eleven

Example, a book that is late:
name: Quiet Return
label: 3 weeks late
button: Return it quietly

Now design one button: the release of a game
""".trim()

class ArrangePromptTest {
    private val palettes = variedPresets.tones.flatMap { it.palettes }

    @Test
    fun `the parts of a screen are asked with the words that were tried`() {
        assertEquals("$triedPartsPrompt\n", buildPartsPrompt("a login screen\n for a plant shop"))
    }

    @Test
    fun `a screen with colors is asked with the words that were tried`() {
        val examples = listOf(
            example(
                ComponentType.SCREEN,
                "a day with too many meetings",
                "Soft Monday",
                "#E3CDB6 #F7EBDD #96472B #C98A2B #33201A",
                """
                    label: Monday, May 14
                    title: Four things, then nothing
                    item: ☕ | Coffee with Jo | the corner place | 09:30
                    item: 📞 | Call the landlord | about the radiator | 11:00
                    item: 🦷 | Dentist | bring courage | 14:15
                    progress: 25 | 1 of 4 done | Free at 15:00
                    input: One more, if you must
                    nav: 📅 Day | 🗓️ Week | ✅ Done
                """,
            ),
            example(
                ComponentType.SCREEN,
                "a jar of coins for a kayak",
                "Kayak Jar",
                "#141414 #282828 #F2F2F2 #8C8C8C #F5F5F5",
                """
                    label: The jar by the door
                    title: Enough for half a kayak
                    ring: 48 | 120 of 250
                    stepper: Coins a day | 2
                    text: At two a day, you paddle in 65 days.
                    button: Drop in two
                """,
            ),
        )
        val request = request(ComponentType.SCREEN, "a login screen for a plant shop", asksForColors = true)

        val prompt = buildArrangePrompt(request, listOf(BlockKind.TEXT, BlockKind.FIELD), examples)

        assertEquals("$triedScreenPrompt\n", prompt)
    }

    @Test
    fun `a button without colors is asked with the words that were tried`() {
        val examples = listOf(
            example(
                ComponentType.BUTTON,
                "turning the amplifier up",
                "Louder Knob",
                lines = "label: The knob says ten\nbutton: Make it eleven",
            ),
            example(
                ComponentType.BUTTON,
                "a book that is late",
                "Quiet Return",
                lines = "label: 3 weeks late\nbutton: Return it quietly",
            ),
        )

        val prompt = buildArrangePrompt(request(ComponentType.BUTTON, "the release of a game"), emptyList(), examples)

        assertEquals("$triedButtonPrompt\n", prompt)
    }

    @Test
    fun `parts are read in their order and once and at most five`() {
        val reply = "Look: big, Chat, big. Touch: none\n\nScreen: a farm\nLook: ring"

        assertEquals(listOf(BlockKind.BIG_VALUE, BlockKind.CHAT), readParts(reply))
        assertEquals(5, readParts("art, item, check, cells, lines, text").size)
        assertEquals(emptyList(), readParts("I can't say."))
    }

    @Test
    fun `a screen with a field is offered a button and names it and other parts stay`() {
        val parts = readParts("Look: text. Touch: input")

        val prompt = buildArrangePrompt(request(ComponentType.SCREEN, "a login"), parts, emptyList())

        assertTrue("\nbutton: main action\n" in prompt, prompt)
        assertTrue("text and input and button among them" in prompt, prompt)
        assertEquals(listOf(BlockKind.BUTTON, BlockKind.FIELD), readParts("Touch: button, input"))
        assertEquals(listOf(BlockKind.BARS, BlockKind.KEYS), readParts("Look: bars. Touch: keys"))
    }

    @Test
    fun `a screen is offered its parts and the fixed blocks and a component the blocks of its type`() {
        val fixed = listOf(BlockKind.HEADING, BlockKind.CAPTION)
        val buttons = listOf(BlockKind.BUTTON, BlockKind.SECOND_BUTTON)
        val chatAndField = listOf(BlockKind.CHAT, BlockKind.FIELD)
        val twoToLookAt = listOf(BlockKind.RING, BlockKind.TEXT)

        assertEquals(fixed + chatAndField, offeredKinds(ComponentType.SCREEN, chatAndField))
        assertEquals(fixed + twoToLookAt + buttons, offeredKinds(ComponentType.SCREEN, twoToLookAt))
        assertEquals(
            fixed + BlockKind.BUTTON + BlockKind.LIST + BlockKind.SECOND_BUTTON,
            offeredKinds(ComponentType.SCREEN, emptyList()),
        )
        assertEquals(
            listOf(BlockKind.SWITCH, BlockKind.CHOICE, BlockKind.CAPTION),
            offeredKinds(ComponentType.TOGGLE, emptyList()),
        )
    }

    @Test
    fun `two examples are of the type and of different themes and never the design of the asked subject`() {
        val asked = sampleReadyMade.first { it.blocks.type == ComponentType.CARD }

        repeat(50) { seed ->
            val examples = pickExamples(ComponentType.CARD, asked.subject, seed)

            assertEquals(List(2) { ComponentType.CARD }, examples.map { it.design.blocks.type })
            assertEquals(2, examples.distinctBy { it.design.theme }.size)
            assertTrue(examples.none { it.design == asked })
        }
    }

    @Test
    fun `another seed gives other examples and other colors`() {
        val examples = List(10) { seed -> pickExamples(ComponentType.CARD, "the tide", seed) }

        assertNotEquals(1, examples.distinctBy { pair -> pair.map { it.design } }.size)
        assertNotEquals(1, examples.distinctBy { pair -> pair.map { it.palette } }.size)
        assertEquals(examples.first(), pickExamples(ComponentType.CARD, "the tide", seed = 0))
    }

    @Test
    fun `the examples of a screen have the named parts first`() {
        val withRing = List(3) { number ->
            readyMade(ComponentType.SCREEN, "ring $number", "Ring $number", "title: Hi\nring: 5\nbutton: Go")
                .copy(theme = "theme $number")
        }
        val kinds = offeredKinds(ComponentType.SCREEN, listOf(BlockKind.RING, BlockKind.TEXT))
        val others = List(20) { number ->
            readyMade(ComponentType.SCREEN, "keys $number", "Keys $number", "title: Hi\nkeys: 1 | 2\nnav: A | B")
                .copy(theme = "other $number")
        }

        val shown = (0 until 50).flatMap { seed ->
            pickExamples(request(ComponentType.SCREEN, "sleep"), kinds, withRing + others, palettes, Random(seed))
        }

        assertTrue(shown.count { it.design in withRing } > shown.size / 3)
    }

    private fun pickExamples(type: ComponentType, text: String, seed: Int): List<ArrangeExample> =
        pickExamples(request(type, text), offeredKinds(type, emptyList()), sampleReadyMade, palettes, Random(seed))

    private fun request(type: ComponentType, text: String, asksForColors: Boolean = false) =
        ArrangeRequest(type, text, asksForColors, RequestedBy.USER)

    private fun example(
        type: ComponentType,
        subject: String,
        title: String,
        colors: String = "#000001 #000002 #000003 #000004 #000005",
        lines: String,
    ) = ArrangeExample(
        readyMade(type, subject, title, lines.trimIndent()),
        Palette(colorNames.zip(colors.split(' ').map { TokenValue.Color(it) }).toMap()),
    )

    private fun readyMade(type: ComponentType, subject: String, title: String, lines: String) =
        ReadyMade("nature", subject, title, checkNotNull(readBlocks(lines, type)))
}

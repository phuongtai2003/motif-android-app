# Milestone 9: designs that Gemma arranges and the reel, overall plan

Status: Approved

A tap on a design opens it in full screen, and a swipe shows the next one (F23). Feed mixes screens and all component types, and Create makes any of them, because Gemma arranges them from about 30 blocks (F17). This plan holds what all parts share. The parts are in `parts.md`, and each one gets its own plan with steps and test cases just before it is built. The screens are in `design.md`.

## Criteria

AC-1 to AC-18 in `requirements.md`, and from the brief: 100 random shuffles of each ready-made arrangement pass validation.

## Approach

**A design is a template or an arrangement.** `Recipe` gets a sealed content with these two. An arrangement is a list of rows, a row holds one or two blocks, and rows that follow each other can share a panel. Each kind of block has a manifest in `blocks.json`: its values, looks, prompt sentence, hint for Gemma and the types that may use it.

**The rest of the app goes on working,** because code makes a `TemplateManifest` out of an arrangement. So the prompt, Shuffle, the controls in Detail and the validator read arrangements as they read templates. Looks are one more thing that Shuffle and the controls change. Order and texts never change.

**Heights are decided in the domain, not while drawing.** Each block has a height that follows from its look and the length of its texts. So plain code knows what fits on a page and where two columns are cut, and the drawing gives each block exactly that height.

**Gemma arranges in two short steps.** First it names the parts that this screen needs. Then it writes the lines, with only those parts on offer. One reader turns lines into blocks, for Gemma's replies and for our ready-made arrangements.

**Code brings the randomness into Feed.** A page is planned as today, now with types and subjects. Each plan starts from a ready-made arrangement, which is also the design to fall back on.

**The reel is a second screen in `:feature:detail`.** It gets a design and the name of its list, reads the ids of that list once, and shows one page for each. Detail stays as it is and opens from "Customize".

```mermaid
graph LR
    ready[Ready-made arrangements] --> reader[Reader of lines]
    gemma[Gemma, two steps] --> reader
    reader --> fit[Fit into the page, repair colors]
    fit --> recipe[Recipe]
    recipe --> view[DesignView]
    recipe --> prompt[Prompt]
    recipe --> shuffle[Shuffle and controls]
    view --> feed[Feed, Library] --> reel[Reel] --> detail[Customize]
```

What lost:

- **More handwritten templates,** one for each type. Simple to draw, but it never gives "buttons inside an elevator".
- **Offering Gemma all blocks at once.** Tested: it uses too many, such as a keypad on most screens.
- **Measuring the blocks while drawing.** More exact, but then the prompt could name a block that a phone left out.
- **The reel inside `DetailScreen`,** as one more mode. `DetailViewModel` would then own a list, a page and unsaved edits at the same time.
- **The reel on top of Paging.** Paging drops and loads pages while the user swipes. A list of ids is small, and each page reads its own design.

## Signatures

```kotlin
// :core:model. ComponentType moves here from :domain:design, because the key of the reel needs it
enum class ComponentType { SCREEN, CARD, BUTTON, /* as today */ }
sealed interface DesignList {
    data class Feed(val type: ComponentType?) : DesignList
    data object Saved : DesignList
    data class InCollection(val id: CollectionId) : DesignList
    data object History : DesignList
    data object OnlyThisOne : DesignList
}

// :feature:detail:api
@Serializable data class ReelNavKey(val designId: DesignId, val list: DesignList) : NavKey

// :domain:design
data class Recipe(val title: String, val content: DesignContent, val tokens: Map<String, TokenValue>, val tags: List<String>)
sealed interface DesignContent {
    data class Template(val id: String, val slots: Map<String, String>) : DesignContent
    data class Arrangement(val type: ComponentType, val rows: List<BlockRow>) : DesignContent
}
data class BlockRow(val blocks: List<Block>, val isOnPanel: Boolean)
data class Block(val kind: String, val look: String, val values: List<String>)
data class BlockManifest(/* kind, values, looks with sentence and height, hint, types */)
data class ReadyMade(val type: ComponentType, val theme: String, val subject: String, val title: String, val rows: List<BlockRow>)

fun readBlockLines(reply: String, offered: List<BlockManifest>): BlockLines
fun fitIntoPage(arrangement: DesignContent.Arrangement, blocks: List<BlockManifest>): DesignContent.Arrangement
fun columnsOf(arrangement: DesignContent.Arrangement, blocks: List<BlockManifest>): List<List<BlockRow>>
interface BlockRepository { suspend fun blocks(): List<BlockManifest>; suspend fun readyMade(): List<ReadyMade> }
interface DesignRepository { /* as today, and */ suspend fun idsOf(list: DesignList): List<DesignId>? }

// :domain:generation
interface ModelEngine { suspend fun reply(prompt: String, seed: Int?, jsonSchema: String?, maxOutputTokens: Int): EngineReply }
class ArrangeDesign { suspend operator fun invoke(request: ArrangeRequest): GenerationResult }
class LoadMore { val state: StateFlow<LoadMoreState>; fun start(type: ComponentType?); fun cancel() }
```

`designs` gets one column, `blocksJson`, empty for templates. An arranged design has the template id "arranged". That is version 3 of the database, with an automatic migration.

## Behavior

**Blocks**

- **About 30 kinds.** For reading: title, text, label, big value, two values side by side, lines with one lit up, art, row, checklist, table, tags, chat bubbles. For numbers: bars, curve, ring, progress, player, stars. For touching: button, link, input, switch, slider, stepper, keys, choice, days, navigation, loader. Each has 2 to 4 looks.
- **Two page sizes.** A screen is 360 x 740 dp. A component is on a 4:5 page, and small controls (button, input, toggle, navigation, loader, date picker) on a narrower one, so that they are drawn larger in Feed and in the reel.
- **Wider than high:** two columns, cut where both are most equal in height, never inside keys, a table or a list. The prompt says the same in its last sentence.
- **Colors:** code repairs the text on background and panels to 4.5:1, and picks black or white for text on the main and second color.
- **An arranged design ignores the font size of the phone.** It is a picture of a screen, and AC-7 needs it to look the same everywhere.

**Gemma**

- **Usable** means at least three blocks for a screen, or the main block of its type for a component. Otherwise one more try, then the error in Create or the ready-made design in Feed.
- **The reply ends at a token limit,** which belongs to one reply and so needs no new load of the model. Code ignores what comes after 14 lines, or after an empty line behind the blocks. Stopping the model earlier needs streaming on both platforms, so part 4 adds that only if AC-5 fails without it.
- **`models.json` says which models can arrange:** the two Gemmas. With a small model, Load more keeps filling the templates and takes ready-made arrangements as they are. Create goes on making cards and buttons as today, and says for everything else that this model can't, with "Open AI models".

**Feed**

- **A page of 20** has 8 screens, 3 cards and one of each other type, in random order. Types are not a taste.
- **Subjects** are written by us, at least two for each type and theme, each with its ready-made arrangement. That makes about 280. No subject comes twice in a page. When a type is picked and all that fit are used, a subject can return with other colors and looks.
- **The three templates stay** and count as one more ready-made design of their type.
- **Colors come from the tone,** also when Gemma arranges for Feed, so that AC-12 doesn't depend on the model. In Create, Gemma picks them, with the tone as a hint, as today.

**Reel**

- **The list is read once.** Designs that arrive later are added at the end, and nothing moves. A design that was unsaved stays until the reel closes.
- **The page comes back** after a turn, a fold and an app kill, because the key holds the design that is shown.
- **The grid behind it** scrolls to the design shown last, and in two panes the mark follows the swipe.
- **A design seen in the reel counts as seen** for the next day.
- **Load more** has one owner for Feed and reel, so both show the same page of 20 and either can cancel it.

## Decisions

1. **Gemma names the parts first.** It costs about a second and gives much cleaner screens (see Risks).
2. **Tablets get two columns** instead of a phone page that is only scaled. The brief says "scales".
3. **AC-5 counts from the tap on "Make it"** with the model already loaded, and includes sorting and both steps.
4. **Small models don't arrange.** Tested with Qwen3 1.7B, which only had to put new texts into a ready-made arrangement: 2 of 8 replies could be used.
5. **The final test of AC-2 uses 10 of the 20 screens below and 10 new ones,** so that the wording isn't tuned to a list.
6. **Create opens the reel too,** with this one design. So a tap on a design does the same everywhere.
7. **Existing Feeds aren't changed.** The new types come with the next page, or the next day.
8. **In Feed, colors come from code,** although the brief says that Gemma writes them. AC-12 needs the tone to be right.

The parts change the lines of the brief that say otherwise (1, 2 and 8).

## Needs approval

- **Version 3 of the database,** with an automatic migration and a test.
- No new library, no new module, no network.

## Risks

- **The content is the biggest risk,** so it was tried again on 31 December 2026: the same 20 typed screens, the real Gemma 4 E2B on a computer. Times are tokens x 45 ms, the speed of the vivo. It is one run each, judged once by eye.

  | | Works | Small flaw | Misses the point | Time, average and longest |
  |---|---|---|---|---|
  | All blocks offered (30 December) | 10 | 6 | 4 | 9 s, 20 s |
  | Gemma names the parts first | 11 | 8 | 1 | 6 s, 9 s, and about 1 s for the names |

  The one that misses is a chess clock. Flaws are a time without a meaning on a tarot card, or a calculator without a plus. AC-2 asks for 16 of 20 and has some room, but not much.
- **Components were tested without the first step,** and only 12 of them. Part 4 starts with AC-3, before any screen of the app changes.
- **30 kinds with 2 to 4 looks are a lot to draw** on two platforms. Part 2 can ship with fewer looks, and the pictures show each look once.
- **About 280 ready-made arrangements** are written once and looked at once, on sheets. If that takes too long, one for each type and theme is enough to start, and Feed repeats itself sooner.
- **Heights from a rule can differ from real text,** such as in a wide font. The rule counts generously, and a text that is still too long gets an ellipsis.
- **No phone shows AC-5 and AC-18.** The tokens leave out how long the model reads a prompt, and how a warm phone slows down. The emulator draws with the computer's power, so it finds a swipe that is slow everywhere, but not one that is slow only on a phone. Both stay known gaps.
- **The reel draws whole screens while swiping.** If AC-18 fails, the neighbors are drawn before the swipe, or as a still picture.

## How it is proven

| Criteria | Proof |
|---|---|
| AC-1, AC-4 | Unit tests of reader, `ArrangeDesign` and Create with `FakeModelEngine` and saved replies of the real model |
| AC-2, AC-3 | The real model on a computer: 20 screens and 20 components, drawn by the app's own code and judged once. The developer sees the sheets |
| AC-5 | The tokens of all replies from the runs for AC-2 and AC-3, sorting included. On the emulator once, that Create works from the tap to the design with the real model |
| AC-18 | Frame times on the emulator, release build, once |
| AC-6, AC-9, AC-10 | Unit tests with random colors and shuffles, 100 each. In part 2 over sample arrangements that use every block, in part 3 over every ready-made one |
| AC-7, AC-8 | Pictures on phone, foldable and tablet on both platforms, a UI test in Robolectric for the press |
| AC-11 to AC-13 | Unit tests of planned pages with fixed seeds, for no taste, one and several |
| AC-14 to AC-17 | ViewModel tests, tests of the reel in Robolectric, pictures on both platforms |

## Checks

The tests of each changed module, `spotlessApply`, `:architecture-tests:test` and `koverVerify`. At the end of each part `./gradlew check` and `verifyRoborazziDebug` once.

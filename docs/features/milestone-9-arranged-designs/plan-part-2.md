# Milestone 9, part 2: the blocks, plan

Status: Approved

The app learns to draw, shuffle, describe and store designs that are made of blocks. Three pull requests, all hidden: no user gets such a design before part 3. The list of blocks with their lines and looks is `blocks.md`. Pictures: `1-customize-flow.png` to `6-sizes-and-long-texts.png`, drawn by a throwaway version of this plan's Compose code, and the screens around the designs by the real ones of the reel and Detail.

## Criteria

AC-6 to AC-10 of `requirements.md`, over sample arrangements that use every block. Part 3 repeats them with every ready-made one.

## Approach

- **An arrangement is one more field of `Recipe`.** Code makes a `TemplateManifest` out of it, so the prompt, Shuffle, the controls and the reel read it like a template.
- **The domain knows what a block is:** its lines, looks, sentence, height and place. `:core:render` only draws it into the frame it gets.
- **Placing is one plain function,** tested without Compose. It gets the number of lines of each text from outside. While drawing, Compose counts the real lines, so nothing overlaps in any font. While storing, a rule guesses them, because only then the prompt can name what fits.
- **Tried with real Compose code** on 31 December 2026 (thrown away, kept in `part-2/source/` of the project's files). With 869 different blocks from 151 replies of the real Gemma, each look and all three fonts, the rule was too low in 3 of 6,846 cases. Of the 20 screens that Gemma arranged in the approved two steps, 19 keep every block, and a chess clock with 11 rows loses two. Of all 151 replies, also those where Gemma was offered every block, 108 keep every block.

## Signatures

```kotlin
// :core:model
enum class ComponentType { SCREEN, CARD, /* as today */ }

// :domain:design
data class Recipe(/* as today, */ val blocks: BlockArrangement? = null)   // template is "arranged", slots are empty

// :domain:design, blocks/
enum class BlockKind { HEADING, TEXT, /* 29, see blocks.md */ }
enum class BlockLook(val kind: BlockKind, val isLoud: Boolean = false) { HEADING_LARGE(HEADING), /* 74 */ }
data class Block(val kind: BlockKind, val lines: List<List<String>>)
data class BlockRow(val blocks: List<Block>, val isOnPanel: Boolean)
data class BlockArrangement(val type: ComponentType, val rows: List<BlockRow>, val looks: Map<BlockKind, BlockLook>)

fun readBlocks(lines: String, type: ComponentType): BlockArrangement?
fun BlockArrangement.fitIntoPage(): BlockArrangement
fun BlockArrangement.toManifest(title: String): TemplateManifest
suspend fun TemplateRepository.manifestOf(recipe: Recipe): TemplateManifest?
fun readableTokens(tokens: Map<String, TokenValue>): Map<String, TokenValue>

fun interface CountLines { operator fun invoke(text: String, size: Float, width: Float, isBold: Boolean): Int }
fun placeBlocks(arrangement: BlockArrangement, space: Int, width: Float, height: Float, countLines: CountLines): BlockPage
data class BlockPage(val scale: Float, val panels: List<Frame>, val blocks: List<PlacedBlock>)

// :domain:design, rule/
data class ShuffleLocks(val tokens: Set<String>, val isTemplateLocked: Boolean, val areLooksLocked: Boolean = false)

// :core:render
fun designPageSize(type: ComponentType): DpSize     // reelPageSize, with 360 x 740 dp for a screen
@Composable internal fun ArrangedDesign(arrangement: BlockArrangement, tokens: DesignTokens)

// :core:database
data class DesignEntity(/* as today, */ val blocksJson: String? = null)

// :feature:detail:impl
data class DetailUiState(/* as today, */ val areLooksLocked: Boolean = false)
sealed interface DetailIntent { /* and */ data class SetLook(val look: BlockLook); data class SetLooksLocked(val isLocked: Boolean) }
```

## Behavior

**Reading lines**

- One line for each block, `big: 2.4 m | High tide`. `>` puts it on a panel, `||` puts two side by side. Lines of one kind that follow each other become one block, such as the rows of a list.
- Dropped: unknown kinds, lines with too few values, a line that is there twice, and everything after 14 lines. `{` and `}` leave the texts, because the prompt uses them. A value ends after 160 characters.
- Numbers are repaired: percent to 0 to 100, stars to 0 to 5, at most 12 bars. `1,200` is one number, and a minus belongs to it. The first row of a table is a header only if it has no digit.
- Nothing readable gives `null`.

**Placing**

- **Page:** 360 dp wide, small controls 280 dp, margin 24. The page grows up to 1.5 times and shrinks when its blocks are higher than the room.
- **Screens:** headings and captions at the start stay at the top. Buttons and navigation at the end go to the bottom, in a chat also the field. The rest is between them.
- **Free room** first goes to blocks that can grow (picture, bars, curve, ring, keys, calendar, lists), then up to 16 dp to each gap.
- **Wider than high:** a screen with more than two rows gets two columns, cut where both are most equal, never inside a block. Smaller screens and components stay one column.
- **Too much:** lines leave from the end, such as the last rows of a list, until the design is drawn at 75% of its size or more, with the widest font, any space and the highest looks. So no later Shuffle makes it smaller than that.
- **In a grid,** a screen shows its top in the full width of the cell, and a component shows all of itself.
- The font size of the phone changes nothing, and a heading ends after three lines.

**Colors**

- When a design is stored, text that isn't readable on the page or on a panel becomes black or white. If no color can be read on both, the panel moves toward the page.
- While drawing: text on the main and second color is black or white, quiet text and colored headings move toward the text color until they have 4.5:1.
- The prompt keeps a color that the user picks in Customize. A picked text color that can't be read is drawn in black or white (AC-6).
- Colored circles lie behind panels only where these are see-through, softened as in the glass templates.

**Touch**

- Buttons, keys, chips, switches, stepper, player, calendar, navigation, stars and checklists react and remember it only while they are shown. The slider doesn't follow a finger, because a drag moves the reel. The field doesn't open a keyboard.
- The loader moves in the reel and in Customize, and stands still in the grids.

**Prompt**

- One sentence for type, title, page, text and font, one for each block in its order, then panels, shapes and press. The last sentence, about screen sizes, names the two columns for a screen that can have them, and the largest width for everything else.
- A block's sentence depends on its look, so a changed look changes the prompt. A tap on a phrase marks the blocks that use it, as today.

**Shuffle and Customize**

- Shuffle picks new looks and tokens. Order and texts stay. Loud looks (11, marked in `blocks.md`) come only in brutalist, retro and playful. The panel offers all looks.
- With the lock on, Shuffle leaves the looks. The lock starts open, and lives only in `DetailViewModel`. "Everything is locked" appears when the looks and all tokens are.
- A changed look counts as a change: Back asks, Save makes a copy.
- **Phone, Foldable, Tablet:** a screen is drawn with the exact shape of the picked device. A component fills the stage, as today.

**Stored:** version 3 of the database with one new column, empty for all designs of today. A design whose blocks can't be read is left out, like one with broken tokens today.

## Work packages

One after the other, because each uses the one before. The first starts when the reel (393, second pull request) is merged.

| # | Pull request | Branch | May change | Done when |
|---|---|---|---|---|
| 1 | What a block is | `milestone-9/2a-blocks` | `:core:model`, `:domain:design`, `:core:database`, `:data:design`, `:core:testing`, and one line in each reader of a manifest | T-1 to T-11 |
| 2 | Drawing | `milestone-9/2b-draw-blocks` | `:core:render`, `:core:ui` | T-12 to T-16 |
| 3 | Looks | `milestone-9/2c-looks` | `rule/Shuffle.kt`, `:feature:detail:impl` | T-17 to T-21 |

## Steps

Check for each step: the tests of the changed module, on Android here and compiled for iOS. At the end of each pull request: `spotlessApply`, `:architecture-tests:test`, `koverVerify` and `updateKotlinAbi`.

### Pull request 1: what a block is

- [x] 1. `ComponentType.SCREEN` with its texts in `TypeBar.kt`, `DesignGridCell.kt`, `WishTile.kt`, `RequestPanel.kt`, `ReelBar.kt` and `SortingPrompt.kt`. Feed and Create show only types with a template, as today. `SortingPrompt` and `WishParser` leave it out.
- [x] 2. `blocks/` in `:domain:design`: `BlockKind.kt`, `BlockLook.kt`, `BlockArrangement.kt`, `ReadBlocks.kt` (AC-9).
- [x] 3. `BlockSentences.kt`, `ArrangementManifest.kt` with `toManifest` and `manifestOf` (AC-9). `manifestOf` replaces `template(recipe.template)` in `RoomDesignRepository`, `DesignCell.kt`, `FeedViewModel`, `DetailViewModel`, `ReelViewModel` and `PromptViewModel`.
- [x] 4. `TextWidth.kt`, `BlockHeights.kt`, `PlaceBlocks.kt`, `FitIntoPage.kt` (AC-7).
- [x] 5. `ReadableTokens.kt` (AC-6).
- [x] 6. `blocksJson`, `AutoMigration(2, 3)`, `3.json`, `DesignRows.kt`, `BlocksJson.kt`.
- [x] 7. `SampleBlocks.kt` in `:core:testing`: the 20 designs of the pictures, which use every kind.
- [x] 8. The lines about a JSON manifest for blocks in `docs/motif.md` (5, 6.9) and the signatures in `plan.md`.

### Pull request 2: drawing

- [x] 9. `core/render/blocks/`: `ArrangedDesign.kt`, `BlockColors.kt`, `BlockText.kt`, `BlockShapes.kt`, `DrawBlock.kt`, and one file for each kind in `reading/` (12), `numbers/` (6) and `touching/` (11). Only Foundation and Canvas, no experimental Material parts (AC-6, AC-8).
- [x] 10. `DesignView`, `DesignFrame`, `DesignPreview` and `designPageSize` (AC-7). `RenderRulesTest` covers `blocks/` too.
- [x] 11. Pictures on Android, then on iOS on the Mac.

### Pull request 3: looks

- [x] 12. `Shuffle.kt`: looks, their lock, and text that is readable on page and panel (AC-10).
- [x] 13. `BlocksPanel.kt`, `BlockTexts.kt` with the names of kinds and looks, `DetailContract.kt`, `DetailViewModel.kt`, `DetailScreen.kt`, `DetailPreview.kt` (AC-10).
- [ ] 14. Pictures of Detail on Android (done), then on iOS on the Mac.

## Test cases

| ID | Covers | Level | Given, when, then | Test file |
|---|---|---|---|---|
| T-1 | AC-9 | Unit | Lines with panels, pairs and repeated kinds: the rows in their order | `ReadBlocksTest` |
| T-2 | AC-9 | Unit | Unknown kind, too few values, double line, line 15, `{text}`, 300%, no line: dropped, repaired or `null` | `ReadBlocksTest` |
| T-3 | AC-9 | Unit | Each sample with 100 random looks: the prompt names every block once, in its order, and every placeholder is a token | `ArrangementManifestTest` |
| T-4 | AC-7 | Unit | Samples at 360 x 740, 670 x 840, 1280 x 800, 800 x 360 and as components: no frame overlaps or leaves the page, two columns only for screens wider than high | `PlaceBlocksTest` |
| T-5 | AC-7 | Unit | Heading first, buttons last, chat with a field: top, bottom, bottom | `PlaceBlocksTest` |
| T-6 | AC-7 | Unit | Too many blocks: they leave from the end, and any font, space and look then gives 75% or more | `FitIntoPageTest` |
| T-7 | AC-6 | Unit | 100 random color sets: `text` has 4.5:1 on page and panel. Readable ones stay as they are | `ReadableTokensTest` |
| T-8 | F17 | Unit | An arrangement goes into the database and comes back equal. Broken JSON is left out | `RoomDesignRepositoryTest` |
| T-9 | F17 | Room | Version 2 with designs opens as 3, and all are there | `MigrationTest`, `SchemaFileTest` |
| T-10 | F17 | Unit | Feed's types, Create's types and the sorting prompt don't name the screen | `FeedViewModelTest`, `CreateViewModelTest`, `SortingPromptTest` |
| T-11 | F17 | Unit | `manifestOf` for a template, a missing template and an arrangement | `ArrangementManifestTest` |
| T-12 | AC-6 | Unit | 100 random color sets: each text of a block has 4.5:1 on what is behind it, also on circles behind a see-through panel | `BlockColorsTest` |
| T-13 | AC-7 | UI | Every sample in each font and at each size of T-4: no text is higher than its frame | `ArrangedDesignTest` |
| T-14 | AC-8 | UI | A press on a switch, chip, key and stepper changes it, and nothing opens | `ArrangedDesignTest` |
| T-15 | AC-7 | UI | 200% font of the phone: the same picture | `ArrangedDesignTest` |
| T-16 | AC-7 | Pictures | All looks on three sheets, 20 samples, four sizes, two cells of a grid, long texts | `BlocksScreenshotTest` |
| T-17 | AC-10 | Unit | 100 shuffles of each sample: rows equal, tokens valid, text readable, loud looks only in the three styles | `ShuffleTest` |
| T-18 | AC-10 | Unit | Looks locked: they stay. Everything locked: `EverythingLocked` | `ShuffleTest` |
| T-19 | AC-10 | Unit | A look is picked: design and prompt change, order and texts don't, Back asks, Save makes a copy | `DetailViewModelTest` |
| T-20 | AC-10 | UI | The panel shows only the kinds of the design, in their order, and no panel "Template" | `DetailScreenTest` |
| T-21 | AC-7, AC-10 | Pictures | Customize with a screen, a button, the lock, Tablet picked, 200% font and a wide window. Light, and dark once. The reel with a screen on a phone and on a wide window | `DetailScreenScreenshotTest`, `ReelScreenshotTest` |

## Decisions

Different from the approved overall plan, all to keep it simple:

1. **Blocks are described in Kotlin, not in `blocks.json`.** A forgotten look, sentence or drawing then doesn't compile, and no parser, repository and fake are needed.
2. **`Recipe` gets one field instead of a sealed type.** The sealed type would change 58 files and gain little, because everybody reads the manifest.
3. **One look for each kind in a design,** not for each block. Two buttons of a design always look alike, and the panel has one row for a kind.
4. **Compose counts the lines while drawing.** With the rule alone, gaps were uneven, and nobody can promise the width of Apple's fonts.
5. **Hints for Gemma and the kinds that a type may use** come with the parts that need them, 3 and 4. Their first wording is in the throwaway code.

## Needs approval

Approved on 31 December 2026:

- The design: `blocks.md` and the six pictures.
- Version 3 of the database, one new empty column with an automatic migration.
- No new library.

## Risks

**This is safe because** every design of today keeps `blocks = null` and takes the same way as before. Check: all pictures of today stay the same.

- **Fonts on iPhones** are wider. Nothing can overlap, but a design may be drawn smaller than 75%. T-13 runs on the simulator too.
- **74 looks on two platforms** are a lot to draw and to look at. All of them exist in the throwaway code already, so the builder improves instead of inventing.
- **Pictures are emoji.** One that is newer than the phone shows as an empty box. Parts 3 and 4 should offer only older ones.
- **The reel is still open.** Its thread knows the shared files (`ReelViewModel`, `DetailViewModel`, `DetailScreen`, `DesignFrame`, `reelPageSize`).

## Checks

Pull request 1:

- [x] Review: ready, its four problems are fixed, 31 December 2026, 24380bb4
- [x] Testing: ready on Android and the iOS simulator, 31 December 2026, 24380bb4
- [x] Security testing: ready, 31 December 2026, 7a3dbc19

Pull request 2:

- [x] Testing: ready on Android and the iOS simulator, 31 December 2026, 50725af3

Pull request 3:

- [ ] Review
- [ ] Testing

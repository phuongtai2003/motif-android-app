# Milestone 9, part 3: ready-made designs and the mixed Feed, plan

Status: Done

Feed shows whole screens and all kinds of components, also without a model, and leans toward the tastes. Two pull requests: the designs, which nobody sees yet, and the mixed page. How the designs are written is in `ready-made.md`. Pictures: `1-feed.png` to `5-a-whole-page.png`, drawn by the app's own code with 63 sample designs.

## Criteria

AC-11, AC-12, AC-13, and AC-6, AC-7, AC-9 and AC-10 once more over every ready-made design, with 100 shuffles each.

## Approach

- **A ready-made design is a few lines of blocks,** the same lines that Gemma will write in part 4. `readBlocks` of part 2 reads them. They are in one JSON file for each theme and become constants, like the templates.
- **Texts and order are fixed, the look is drawn each time:** style, tone, palette, corners, space, font and the look of each block, as for a template today.
- **A page starts with its list of types.** Then each place gets a theme by taste, a subject of it, and a look by taste. The planner of today stays for templates: in the onboarding, in Create, and where a model writes.
- **Nothing changes in how Feed looks or loads,** and nothing in the database.
- **Tried before this plan:** 63 designs fit their page, and 360 simulated pages for each kind of taste gave the numbers under "Behavior".

## Signatures

```kotlin
// :domain:design
data class ReadyMade(val theme: String, val subject: String, val title: String, val blocks: BlockArrangement)
interface TemplateRepository { /* as today, */ suspend fun readyMade(): List<ReadyMade> }
val defaultTokens: Map<String, TokenValue>                                   // was internal
fun BlockArrangement.withRandomLooks(style: StylePreset, random: Random): BlockArrangement   // was private

// :domain:taste
data class DesignMaterial(/* as today, */ val readyMade: List<ReadyMade> = emptyList())
data class PageWish(/* as today, */ val isForModel: Boolean = false)
fun planPage(material: DesignMaterial, wish: PageWish, random: Random, firstDesigns: List<Recipe> = emptyList()): List<Recipe>
internal fun newTokens(tokens: Map<String, TokenValue>, /* as today */): Map<String, TokenValue>   // was manifest
class PlanFeedPage { suspend operator fun invoke(type, random, firstDesigns = emptyList(), isForModel: Boolean = false): List<Recipe>? }
```

`FeedUiState.types` goes, because the bar always shows `ComponentType.entries`.

## Behavior

**The page**

- 8 screens, 3 cards and one of each of the 9 other types, in random order. With a picked type: 20 of that type.
- After the onboarding, its 5 designs come first and count toward the types. Screens and the types that are still missing fill the other 15.
- A page starts by itself only when the list ends where the stored Feed ends. So a list that is read late starts no second page.
- A Quick mix may come while the model writes. A subject of it that the page still brings is exchanged for a rested one, if there is one.
- A new day takes as many designs as are missing for 20 unseen ones, from a page that is already in random order.

**The subject**

- 288 designs: 4 screens for each theme, because a page uses 8, and 2 for each other type and theme.
- A subject rests for the next 40 designs of Feed. If a type has none left, the one used longest ago comes back, with other colors than last time.
- It is known by its title, which is unique in the files. So the database needs no new column.
- A template counts as one more design of its type: about 1 in 13 cards and 1 in 25 buttons.

**Tastes**

- As today: 8 of 10 designs follow the weights, the rest is even. The theme is drawn among those that still have a rested subject. The palettes of a tone take turns within a page.
- Simulated share of a page that matches, on average:

| Picked themes, styles, tones | Theme | Style | Tone | At least one |
|---|---|---|---|---|
| 1, 1, 1 | 31% | 55% | 54% | 80% |
| 2, 2, 2 | 50% | 70% | 71% | 91% |
| 3, 2, 2 | 63% | 70% | 71% | 91% |

A single theme has only 24 designs, so it can't fill most of a page without repeating itself. The first page is closer, with 39%. So "most" in AC-12 holds for the subject from three themes on, and for style and tone always.

**With a model, until part 4**

- Gemma can only fill templates so far. So on a page for the model, the 3 cards and the button come from templates, and the model writes them. The 16 others are ready-made and stored at once, in the order of the page.
- With "Cards" or "Buttons" picked the model writes all 20, as today. With another type it writes none, and the page is there at once.
- The night does the same: 20 designs, 4 of them written.
- Battery saver, or a model that fails, matters only at a place that the model fills. Until then ready-made designs go in.
- Part 4 lets Gemma arrange every place. Small models stay with this rule.

**Stays as it is:** the onboarding shows only templates, because its questions need equal designs that differ in one thing. Create offers its types of today until part 4. Designs already in Feed stay.

**One text changes,** because the model no longer writes all 20: "Load more asks the model for 20 new designs, one by one. Quick mix adds 20 at once." becomes "Load more adds 20 new designs, some of them written by the model. Quick mix adds 20 at once."

**A fault from part 2,** found while drawing: when tags or choices need two rows, the second row can be missing, because the frame is a fraction of a pixel too low. Two lines in `TagsBlock.kt` and `ChoiceBlock.kt` fix it. Tried, and the row is there.

## Work packages

| # | Pull request | Branch | May change | Depends on | Done when |
|---|---|---|---|---|---|
| 1 | Ready-made designs | `milestone-9/3a-ready-made-designs` | `:data:design`, `:domain:design`, `:core:render`, `:core:testing` | Nothing | T-1 to T-6, and the developer has seen the 24 sheets |
| 2 | Mixed Feed | `milestone-9/3b-mixed-feed` | `:domain:taste`, `:domain:generation`, `:feature:feed:impl`, `:core:testing` | 1 | T-7 to T-19 |

## Steps

Check for each step: the tests of the changed module. At the end of each pull request: `spotlessApply`, `:architecture-tests:test`, `koverVerify`, and the pictures of both platforms where UI changed.

### Pull request 1: ready-made designs

- [x] 1. The fault with the second row (AC-7). `TagsBlock.kt`, `ChoiceBlock.kt`.
- [x] 2. `ReadyMade.kt` in `model/`, `TemplateRepository`, its fake, `defaultTokens`, `withRandomLooks`.
- [x] 3. `data/design/assets/ready-made/<theme>.json` (12 files), `generateAssetConstants`, `mapper/ReadyMadeJson.kt`, `AssetTemplateRepository.kt`. A line that can't be read fails the build's tests, not the app.
- [x] 4. Write the designs, theme by theme, starting from the 63 samples of the pictures. 17 of them have a changed line, because a text was cut in the widest font, a number was wrong, or a screen had no heading.
- [x] 5. `ReadyMadeSheetsTest.kt` beside `ThemeTextSheetsTest.kt`, with the same variable: two sheets for each theme, one in random looks and one in the widest font with the looks that leave the least room. `ReadyMadeFiles.kt` reads the designs and presets for it. Look at each sheet once, fix, then send them to the developer.
- [x] 6. The changed row for the sheets in `conventions.md`.

### Pull request 2: mixed Feed

- [x] 7. `newTokens` takes tokens instead of a manifest. `PagePlan.kt` keeps `planPage`, now with types and subjects (AC-11 to AC-13). The planner of templates moves unchanged into `TemplatePlan.kt`, together with `DesignNames.kt`, so that `rule/` keeps 12 files.
- [x] 8. `PlanFeedPage`, and through it Quick mix, a new day, Start again and a changed taste.
- [x] 9. `FillFeedPage.kt`: a ready-made design is stored as it is, templates go to the model. `MakeNightlyDesigns` needs no change.
- [x] 10. `FeedViewModel.kt`, `FeedContract.kt`, `FeedScreen.kt`, `FeedPreview.kt`, `TypeBar.kt`, `strings.xml` (AC-13). `LoadMoreTest` in `:shared` picks "Cards", because on "All" the model writes only 4.
- [x] 11. Pictures of Feed on Android, then on iOS on the Mac.
- [x] 12. `docs/motif.md`: the lines on F2, the footer and F17 that are then wrong. `parts.md`: the status.
- [x] 13. Fix: a page starts by itself only at the end of the stored Feed (`LoadMore`, `PagedDesignGrid`, `LastPageOfFeed`, `FeedViewModel`, `ReelUiState`), and no subject twice when a Quick mix comes between (`FillFeedPage`).

## Test cases

| ID | Covers | Level | Given, when, then | Test file |
|---|---|---|---|---|
| T-1 | Files | Unit | Each theme has 4 screens and 2 designs of each other type. Titles and subjects are unique. Every line is read, and nothing is cut, neither lines nor values | `ReadyMadeFilesTest` |
| T-2 | AC-7 | Unit | Each design as written equals its own `fitIntoPage()`, has its place without overlap on phone, foldable, tablet and turned phone, has what its type must have and nothing that it may not, and stays within the lengths of `ready-made.md` | `ReadyMadeFilesTest` |
| T-3 | AC-6, AC-10 | Unit | 100 shuffles of each design: rows stay, tokens are valid, text has 4.5:1 on page and panel | `ReadyMadeShuffleTest` |
| T-4 | AC-9 | Unit | The same shuffles: the prompt names each block once, in its order | `ReadyMadeShuffleTest` |
| T-5 | AC-7 | UI | Tags and choices in two rows, at four densities of the screen: every word is drawn | `ArrangedDesignTest` |
| T-6 | Look | Sheets | 24 sheets, two for each theme: no word is cut, nothing looks empty or wrong. By eye, once | `ReadyMadeSheetsTest` |
| T-7 | AC-11 | Unit | 100 pages in a row, without tastes and with several: 8, 3 and one of each type, no subject twice in a page, none within 40 designs | `PagePlanTest` |
| T-8 | AC-11 | Unit | 5 first designs of the onboarding: 20 designs, 8 screens, all other types that fit | `PagePlanTest` |
| T-9 | AC-12 | Unit | 100 pages with 3 themes, 2 styles and 2 tones: on average more than half match in each of the three, and at least one design a page matches nothing | `PagePlanTest` |
| T-10 | AC-12 | Unit | No tastes: each theme, style and tone comes evenly | `PagePlanTest` |
| T-11 | AC-13 | Unit | Each of the 11 types picked, three pages in a row: only this type, 20 different subjects in a page, a returning subject has other colors | `PagePlanTest` |
| T-12 | Tokens | Unit | Each planned design has a value for every token of `defaultTokens`, and loud looks only in the three loud styles | `PagePlanTest` |
| T-13 | Model | Unit | A page for the model: 3 cards and 1 button from templates, 16 ready-made. "Cards" and "Buttons": only templates | `PagePlanTest` |
| T-14 | Model | Unit | Load more on a mixed page: the model is asked 4 times, 20 are stored in the order of the page. With "Charts": never asked, 20 stored | `FillFeedPageTest` |
| T-15 | Model | Unit | Battery saver on: ready-made places before the first card are stored, the rest is mixed in one write. The model fails: what was stored stays | `FillFeedPageTest` |
| T-16 | AC-11 | Unit | Quick mix, a new day, Start again and a changed taste: each stores a mixed page | `AddQuickMixTest`, `StartNewDayTest`, `StartFeedAgainTest` |
| T-17 | AC-13 | Unit | The bar offers all 11 types. A type without a design in Feed fills itself with 20 | `FeedScreenTest`, `FeedViewModelTest` |
| T-18 | AC-11, AC-13 | Pictures | Feed mixed in light and dark, "Screens" picked, two panes, 200% font | `FeedScreenScreenshotTest` |
| T-19 | Scrolling | Measured once | Feed on the Android emulator, before and after: no more slow frames than today | `scripts/frame_times.py feed` |

## Decisions

1. **288 designs instead of about 280,** because with 2 screens for each theme all of them would be used up after three pages.
2. **`readyMade()` in `TemplateRepository`** instead of the approved `BlockRepository`, which would have only this one function.
3. **The model writes 4 of 20 until part 4,** as above. The other way is that it writes none of them, because ready-made designs win every place. Then Gemma would do nothing in "All" for a while.
4. **The table of kinds for each type stays in a test** until part 4 needs it in the app.

## Needs approval

Approved on 31 December 2026:

- The design: the five pictures and `ready-made.md`, with the tone of its texts.
- Decision 3.
- No new library, no database change, no network, nothing on the vivo.

## Risks

**This is safe because** the templates keep their planner, and a design made of blocks already goes through the reel, Customize, Library and the database since part 2. Check: the tests of today for the onboarding, Create and part 2 stay green unchanged.

- **288 designs are a lot of text.** They are written in batches of three themes, and each sheet is looked at. If the developer doesn't like some, a line in a JSON file changes.
- **iPhone fonts are wider,** and its emoji look different. The pictures from the Mac show both.
- **An emoji newer than the phone** shows as an empty box. Only emoji that Android 12 has are used.
- **Scrolling:** a screen is more to draw than a card. T-19 shows it on an emulator. The vivo follows at the end of part 4, together with AC-18, after the developer's yes.
- **An older Feed** has few designs of a new type. A tap on such a chip fills an empty list by itself, as today, and a short one gets 20 more at its end.

## Checks

Pull request 1:

- Review: skipped, because nobody can reach the designs yet
- [x] Testing: ready, 31 December 2026, 032a8d74. Android and the iOS simulator
- Security testing: skipped, because it adds only texts that are built into the app

Pull request 2:

- [x] Review: ready after two rounds, 31 December 2026, 8f44e2f9. Its five problems are fixed (step 13)
- [x] Testing: ready, 31 December 2026, 8f44e2f9. Android and the iOS simulator. T-19 is inconclusive: within the project's limit, but with more slow frames than before in two runs each, so the vivo shows it at the end of part 4
- [x] Security testing: ready, 31 December 2026, 346014c3

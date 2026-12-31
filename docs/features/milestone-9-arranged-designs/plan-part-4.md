# Milestone 9, part 4: Gemma arranges, plan

Status: Approved

With a Gemma model, Create makes a screen or any component from typed words, and Load more and the night let Gemma make all 20 designs instead of 4. Pictures: `1-create.png` to `5-other-sizes.png`, drawn by the app's own code with real replies of Gemma 4 E2B.

## Criteria

AC-1 to AC-5 and AC-18. AC-6, AC-7 and AC-9 hold once more for what Gemma writes.

## Approach

- **Code decides what is allowed, Gemma writes the lines.** For a screen it first names 2 to 5 parts, then writes 6 to 9 lines with only those blocks. A component skips the first step, because its type already says which blocks it may have.
- **Examples come from the 288 ready-made designs.** Each request shows two of the same type, drawn at random and with the named parts first. So two requests of one type differ.
- **One use case for Create, Load more and the night:** `ArrangeDesign`. Create also asks for colors. Feed gives the subject, the name and the colors itself, as today.
- **A small model keeps today's way:** it fills templates, in Create and in Feed.
- **The sorting doesn't name the parts,** although that would save about a second: Feed has no sorting, and a changed Type tile needs the parts anew.

**Tried with the real model on a computer,** once for each request, judged by eye. Times are tokens x 45 ms, not measured on the phone:

| | Result | Time without the sorting, average and longest |
|---|---|---|
| 20 screens of the milestone's plan | 20 usable, 18 show what was asked. Weak: chess clock, calculator | 7.5 s, 11 s |
| 12 more screens, final wording | 12 usable, 11 show what was asked. Weak: seats in a cinema | 8.5 s, 11 s |
| 20 components | 20 of the right type, all show what was asked | 3 s, 7.5 s |
| 8 screens for Feed | 8 usable | 6 s, 11 s |
| 20 screens by the app's own code, 10 of them new | 20 usable, 17 show what was asked. Weak: a queue number, a recipe, a translation. The karaoke screen first showed the words of the prompt, "line before". With real words there instead, 9 of 9 more tries wrote their own | 6.6 s, 10 s |
| 20 components by the app's own code, 10 of them new | 20 of the right type, all show what was asked | 3.1 s, 5 s |
| The same 40, with the type that the sorting finds | All usable. 16 of 20 screens show what was asked, 8 of them as a component. Weak: a scoreboard, a countdown, a translation, a recipe. **Only 13 of 20 components get the type we expected,** because a request that names none, such as "a lost cat in our street", can become another one. 17 of 20 show what was asked. Weak: a choice of units, a passport date, a planet spinner. So AC-3 holds when the type is named or chosen, not for every request. Two other wordings were no better | As above |
| Sorting | 18 of 20 components stay right, 15 of 20 screens become one. The other five get a component, such as a card for a boarding pass | up to 2.4 s, measured in Milestone 7 |
| Sorting by a small model, Qwen3 1.7B | Names no type for most requests, with today's wording (7 of 20 right) and with the new one (6 of 20). So one wording is enough for all models | |

## Signatures

```kotlin
// :domain:generation
interface ModelEngine { suspend fun reply(prompt: String, seed: Int?, maxOutputTokens: Int, jsonSchema: String? = null): EngineReply }
class ModelSession { suspend fun reply(/* as today, */ maxOutputTokens: Int = settings.maxOutputTokens): EngineReply }
data class ModelInfo(/* as today, */ val canArrange: Boolean = false)            // "canArrange" in models.json
suspend fun ModelRepository.canArrange(): Boolean                                 // of the picked model

// :domain:generation, folder arrange/
data class ArrangeRequest(val type: ComponentType, val text: String, val asksForColors: Boolean, val requestedBy: RequestedBy)
class ArrangeDesign { suspend operator fun invoke(request: ArrangeRequest, readyMade: List<ReadyMade>, random: Random): ArrangeResult }
sealed interface ArrangeResult {
    data class Arranged(val name: String, val colors: Map<String, TokenValue>, val blocks: BlockArrangement) : ArrangeResult
    data class Failed(val reason: FailureReason) : ArrangeResult
}
internal fun buildPartsPrompt(text: String): String
internal fun readParts(reply: String): List<BlockKind>
internal fun buildArrangePrompt(request: ArrangeRequest, kinds: List<BlockKind>, examples: List<ReadyMade>): String
internal fun readArrangedReply(reply: String, request: ArrangeRequest): ArrangeResult.Arranged?

// :domain:design, rule/
data class BlocksOfType(val main: List<BlockKind>, val others: List<BlockKind>)
val ComponentType.blocks: BlocksOfType                                            // moves out of ReadyMadeFilesTest
fun BlockArrangement.onlyBlocksOfType(): BlockArrangement?

// :domain:taste, rule/
fun planArranged(material: DesignMaterial, wishes: DesignWishes, tastes: Tastes, random: Random): Recipe
```

`CreateUiState` and `FeedUiState` get `canArrange`. `CreateDesignResult.NoTemplate` stays, for small models only.

## Behavior

**What counts as usable:** a name, and 3 blocks for a screen or one main block of the type for a component. Otherwise one more try. After that Create shows today's error, and Feed takes the planned ready-made design.

**Reading a reply**

- It ends at a second name or a second heading, because Gemma sometimes starts again.
- A component keeps only the blocks of its type, and only one kind of main block: a list has rows, a checklist or a table, never two of them.
- A picture without an emoji, such as `art: bowl`, is left out. A row that starts without one keeps its text. An emoji newer than Android 12 is left out too.
- At most 220 tokens for a screen, 110 for a component and 40 for the parts. That keeps the longest screen at 13.5 s and the longest component at 7.5 s, with the sorting. When a reply reaches its limit, its last line is dropped, because it may be half.

**Create with Gemma**

- The sorting knows "screen". A request that names no type becomes a screen, because a screen can show anything. The Type tile shows it and can change it. "From my tastes" there draws a type like a page of Feed.
- Cards and buttons are arranged too, no longer filled into templates. So one type has more than a few layouts.
- Colors: a wished or picked tone uses its palettes, the ones that the tile shows. Without a tone Gemma picks five colors that fit the subject, and the design gets no tone tag, so that a save teaches nothing wrong.

**Create with a small model:** today's field text, examples and types. A request without a type is filled into a card or button, as today. Only when the sorting names another type, Create says that this model can't make it.

**Load more and the night with Gemma**

- The page is planned like a Quick mix: 8 screens, 3 cards, one of each other type. Gemma rewrites each ready-made place for its subject. Name, theme, style, tone and colors stay as planned, so subjects still rest for 40 designs, and the database doesn't change.
- About 1 in 13 cards and 1 in 25 buttons is a template. Gemma fills it as today.
- Each design is stored when it is ready. A page takes about a minute and a half, as before part 3.
- Battery saver, Cancel, a failing model and the 9 minutes at night stay as today.

**Texts**

| Where | With Gemma | With a small model |
|---|---|---|
| Create, empty field | "Describe a screen or a component" | As today |
| Create, examples | "A login screen for a plant shop", "A bold button for a game", "The weather on Mars" | As today |
| Create, type it can't make | | "This model can't make a screen". "It makes cards and buttons. A larger model makes every type." With "Open AI models", "Make a card", "Make a button" |
| Feed, stopped | "Load more lets the model make 20 new designs, one by one. Quick mix adds 20 at once." | As today |
| AI models | "Makes every type. Fast, for most phones", "Makes every type. Larger and slower" | "Makes cards and buttons. Small", "Makes cards and buttons. Very small" |

## Work packages

| # | Pull request | Branch | May change | Depends on | Done when |
|---|---|---|---|---|---|
| 1 | Gemma arranges Load more and the night | `milestone-9/4a-gemma-arranges-feed` | `:domain:design`, `:domain:taste`, `:domain:generation`, `:data:generation`, `:data:design` tests, `:feature:feed:impl`, `:core:testing`, `:shared` tests | Nothing | T-1 to T-12 |
| 2 | Create makes every type | `milestone-9/4b-create-every-type` | `:domain:generation`, `:domain:taste`, `:core:designsystem`, `:feature:create:impl`, the docs | 1 | T-13 to T-22 |

## Steps

Check for each step: the tests of the changed module. At the end of each pull request: `spotlessApply`, `:architecture-tests:test`, `koverVerify`, and the changed pictures of both platforms.

### Pull request 1: Gemma arranges Load more and the night

- [x] 1. The limit for each reply. `ModelEngine.kt`, `ModelSession.kt`, `LiteRtModelEngine.android.kt`, `LiteRtModelEngine.ios.kt`, the fake engine.
- [x] 2. `canArrange` and the new descriptions. `Model.kt`, `ModelCatalog.kt`, `models.json`, `ModelRepository.kt`.
- [x] 3. `rule/BlocksOfType.kt` in `:domain:design`, with the table that `ReadyMadeFilesTest` has today, and the pictures and emoji in `ReadBlocks.kt` (AC-1, AC-3).
- [x] 4. `arrange/` in `:domain:generation`: `ArrangeDesign.kt`, `ArrangeRequest.kt`, `ArrangeResult.kt`, `PartsPrompt.kt`, `ArrangePrompt.kt`, `ArrangedReply.kt` (AC-1, AC-4).
- [x] 5. The wording with the real model (AC-2, AC-3): prompts and drawing by the app's code, 10 of the 20 screens new. `docs/sample-prompts.md`.
- [x] 6. `FillFeedPage.kt` arranges the ready-made places. `MakeNightlyDesigns.kt` needs no change.
- [x] 7. `FeedViewModel.kt`, `FeedContract.kt`, `LoadMoreFooter.kt`, `lastpage/`, `strings.xml`.
- [x] Fix: a row with too many values joins the middle ones and keeps its last value.
- [x] Fix: `FillFeedPage.kt` asks for each place whether the picked model arranges.
- [x] Fix: a keycap such as 1️⃣ counts as an emoji.
- [x] Fix: a new emoji goes together with its skin tone and the emoji joined to it.

### Pull request 2: Create makes every type

- [x] 8. "screen" in the sorting. `SortingPrompt.kt`, `WishParser.kt`, `ReadDesignRequest.kt`.
- [x] 9. `planArranged` in `PagePlan.kt`, and `CreateDesign.kt` arranges with Gemma (AC-1).
- [x] 10. An icon for each type, from Material Symbols like the others: `composeResources/drawable/ic_type_*.xml` (11 files), `MotifIcons.kt`.
- [x] 11. `CreateContract.kt`, `CreateViewModel.kt`, `FoundWishes.kt`, `component/Chooser.kt`, `ChoiceCard.kt`, `TilePicture.kt`, `RequestPanel.kt`, `Examples.kt`, `RequestBox.kt`, `strings.xml`. The drawn card and button go.
- [x] 12. Pictures of Create on Android, then on iOS on the Mac.
- [x] 13. A real Android phone, at most 15 minutes, after the developer's typed yes right before it (AC-5, AC-18). Screens took 4.0 to 6.1 s, components 2.6 to 4.1 s, sorting included. The first one, which loads the model, took 9.9 s. Frames within 32 ms: 99.9% in the reel, 99.6% in Feed, 100% in Feed during Load more.
- [x] 14. `docs/motif.md` (F2, F4, 5.4, 7.7, the row of Milestone 9), `docs/history.md`, `parts.md`, and line 59 of `requirements.md`: code ignores what comes after 14 lines, it doesn't stop the model there.
- [x] Fix: Create moves Gemma's `primary` toward the text color until it has 1.9:1 against the page and the panel.
- [x] Fix: a value can't leave its quotes in the copied prompt, and the month of a calendar has quotes.
- [x] Fix: a name from Gemma has at most 60 characters.

## Test cases

| ID | Covers | Level | Given, when, then | Test file |
|---|---|---|---|---|
| T-1 | Limit | Unit | Two replies with different limits: the engine gets each one, and the model is loaded once | `ModelSessionTest` |
| T-2 | Models | Unit | `models.json`: both Gemma models can arrange, the others can't | `ModelCatalogTest` |
| T-3 | AC-3 | Unit | Every ready-made design fits `BlocksOfType` of its type. A list with rows and a table keeps the rows | `ReadyMadeFilesTest`, `BlocksOfTypeTest` |
| T-4 | AC-1 | Unit | `art: bowl` and an emoji newer than Android 12 are left out, a row without an emoji keeps its text | `ReadBlocksTest` |
| T-5 | AC-1 | Unit | The 60 real replies of this plan: each gives a design that fits its page, or is refused for a reason that the test names | `ArrangedReplyTest` |
| T-6 | AC-1 | Unit | A second name or heading ends the reply. A reply at its limit loses its last line | `ArrangedReplyTest` |
| T-7 | AC-4 | Unit | Parts named: only these blocks and the fixed ones are offered, two examples of the type from different themes. Another seed gives other examples | `ArrangePromptTest` |
| T-8 | AC-1 | Unit | First reply unusable: one more try with another seed. Twice: failed. A component asks once, a screen asks for its parts first | `ArrangeDesignTest` |
| T-9 | AC-2, AC-3 | Real model | 20 screens and 20 components: 20 and 16, 18, as the criteria say. By eye, once | Script outside the repository, pictures in the pull request |
| T-10 | Feed | Unit | Gemma: 20 stored one by one with name, tags and colors of the plan. Unusable twice: the ready-made design. Small model: as before, 4 of 20 | `FillFeedPageTest` |
| T-11 | Feed | Unit | Battery saver, Cancel, a failing model and a Quick mix in between: as before | `FillFeedPageTest`, `LoadMoreTest` |
| T-12 | Text | UI | The line of Feed and of the reel's last page with Gemma and with a small model | `FeedScreenTest`, `FeedScreenScreenshotTest` |
| T-13 | Sorting | Unit | "screen" is read. No type or an unknown one becomes a screen with Gemma, and stays open with a small model | `WishParserTest`, `ReadDesignRequestTest` |
| T-14 | AC-1 | Unit | Create with Gemma for each of the 11 types: a saved design with the request, its type and its style | `CreateDesignTest` |
| T-15 | AC-6 | Unit | Without a tone: Gemma's colors, repaired to 4.5:1, and no tone tag. With a tone: one of its palettes | `CreateDesignTest` |
| T-16 | AC-1 | Unit | Unusable twice: today's error, nothing saved | `CreateDesignTest` |
| T-17 | Small model | Unit | A card is filled as today, a screen gives `NoTemplate` | `CreateDesignTest` |
| T-18 | Create | Unit | The chooser offers 11 types with Gemma and 2 with a small model, and follows a changed model | `CreateViewModelTest` |
| T-19 | Create | UI | The message for a small model opens AI models or makes a card. "Screen" in the chooser and "Make it again" ask for a screen | `CreateScreenTest` |
| T-20 | Look | Pictures | Create as in the five pictures: light, dark, 360 dp, wide, 200% font | `CreateScreenScreenshotTest`, `CreateSizesScreenshotTest` |
| T-21 | AC-5 | A real Android phone, once | 3 screens and 3 components, model loaded: under 15 and 8 seconds from the tap | By hand |
| T-22 | AC-18 | A real Android phone, once | 20 swipes in the reel, and one scroll through the mixed Feed, which part 3 left open: 90% of the frames within 32 ms | `scripts/frame_times.py` |

## Decisions

1. **A request without a type becomes a screen.** The other way is a type by taste, as today.
2. **A wished tone uses the palettes of its tile.** The approved plan gave the tone to Gemma as a hint. Then the design can have other colors than the tile shows.
3. **Feed keeps the planned names,** although Gemma writes one. The name tells the app which subject to rest.
4. **AC-5 counts with the model loaded.** The first design after a pause needs about 5 seconds more, and the very first one after the download about 13.
5. **An icon for each type also in the tile,** where a card and a button were drawn before. So all 11 look alike.

## Needs approval

Approved on 31 December 2026:

- The design: the five pictures and the texts above.
- Decisions 1 and 2.
- No new library, no database change, no network, no new permission.

## Risks

**This is safe because** an arranged design already goes through the reel, Customize, Library, the prompt and the database since part 2, and Gemma's reply is read by the same `readBlocks` as the ready-made ones.

- **The phone may be slower than 45 ms a token.** Then the limits go down. T-21 shows it.
- **Some designs will be odd,** such as a chess clock with one clock. "Make it again" gives another one.
- **Not tried:** Gemma 4 E4B, which needs a phone with 12 GB, and a real iPhone.

## Checks

Pull request 1:

- [x] Review: ready, 31 December 2026, dff352f1. Its four problems are fixed
- [x] Testing: ready, 31 December 2026, 58130c91 on Android, eae8cb6b on the iOS simulator. By a second look 16 of the 20 screens and 19 of the 20 components show what was asked
- [x] Security testing: ready, 31 December 2026, together with pull request 2

Pull request 2:

- [x] Review: ready, 31 December 2026, 1e12c91f. Its problem with pale buttons is fixed. A second one is accepted: a request without a type that Gemma read as a screen stays a screen after a change to a small model
- [x] Security testing: ready, 31 December 2026, 1e12c91f, for both pull requests. Its two low findings are fixed
- [x] Testing: ready, 31 December 2026, 33e1eaae on Android, 3c98739f on the iOS simulator, only documents changed after that. AC-3 is met only for a named or chosen type, which the developer accepted on the same day

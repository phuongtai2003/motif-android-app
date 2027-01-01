# Milestone 11, part 1: widgets as designs, plan

Status: Approved on 1 January 2027

Issue #442. Feed, the reel, Customize, Library and Practice get a new type of design: home screen widgets, each in three sizes. Ready-made ones come with the app, so no model is needed. "Add to home screen" comes with part 3, typed requests with part 2.

## Criteria

AC-3 of `plan.md`: widgets have their own type in Feed. The reel, Customize, Shuffle, locks, prompt and Library work as for every design.

## Approach

- **A widget is a `BlockArrangement` with a `WidgetKind`.** It stores only what was designed: picture, caption, lines of a quote, looks. Motif fills in the values from the day. Looks, locks, Shuffle, the panel "Blocks" and the prompt work on both groups together, so they need no code of their own.
- **Each kind is drawn with rows and columns of Compose,** out of the blocks that exist. Sizes of pictures and texts are fixed for 160 x 160, 338 x 160 and 338 x 338 dp, and the caller scales them.
- **One small home screen shows the three sizes** in the colors of the design. Feed, Library, the reel, Customize and Practice all use it.
- What lost: frames worked out by `placeBlocks`, as for screens. That puts blocks below each other and shrinks them until they fit. 21 layouts as lists of numbers would be harder to read than as rows and columns.

**Tried** with throwaway code: all kinds and sizes in 42 combinations of style, looks and long texts, and every screen below.

| Question | Answer |
|---|---|
| A real month | The calendar block gets the year as a third value, which only code writes. 28 days fill four rows, 31 August 2026 stands in the sixth |
| Values that change width | The size of a value comes from its widest text, such as "00:00" or "Wednesday", so nothing jumps |
| The loudest looks at the widest spacing | Everything stays inside. Captions in a chip are cut after about 18 characters in a typewriter font |
| Sliders without effect | Corners and border are in the prompt, and so in Customize, only when a look shows them |

## Signatures

```kotlin
// :core:model
enum class ComponentType { SCREEN, WIDGET, CARD, /* as today */ }

// :domain:design, new folder widget/
enum class WidgetKind(val own: List<BlockKind>, val filled: List<BlockKind>) {
    CLOCK, DATE, MONTH, WEATHER, COUNTDOWN, PROGRESS, QUOTE
}
enum class WidgetSize(val width: Int, val height: Int) { SMALL, WIDE, LARGE }
fun BlockArrangement.blocksAt(day: LocalDate): List<Block>          // own and filled
fun readWidget(lines: String, kind: WidgetKind): BlockArrangement?  // null when a block is missing
data class WeatherHour(val hour: String, val sky: String, val degrees: String)
val exampleHours: List<WeatherHour>
internal fun BlockArrangement.widgetPrompt(title: String): String
internal fun WidgetKind.sizesPrompt(): String

// :domain:design, blocks/
data class BlockArrangement(/* as today */ val widget: WidgetKind? = null)   // only with the type WIDGET
fun daysInMonth(month: String, year: Int? = null): Int              // also emptyDaysBefore, weeksInMonth

// :core:render, new folder widget/
val LocalClock: ProvidableCompositionLocal<Clock>                   // a set clock in tests
@Composable fun WidgetHomeScreen(recipe: Recipe, modifier: Modifier, contentPadding: PaddingValues, showsLarge: Boolean)
@Composable internal fun WidgetView(arrangement: BlockArrangement, tokens: DesignTokens, size: WidgetSize, modifier: Modifier)
fun Recipe.colorAtTop(): Color                                      // for the icons of the status bar

// :feature:detail:impl
internal val Recipe.promptViews: List<PromptView>                   // FULL and VAGUE for a widget
```

## The seven kinds

| Kind | The design brings | Motif fills in | In Motif it shows |
|---|---|---|---|
| Clock | Picture, caption | Time | Always 9:41 |
| Date | Picture | Weekday, month, day | Today |
| Month | Picture, caption | Calendar | This month, today marked |
| Weather | City as caption | Sky, temperature, high and low, next four times | Always 28° |
| Countdown | Picture, caption | Days | Always 12 |
| Progress | Picture | Percent, day of the year, days left | Today |
| Quote | Picture, caption, 7 lines | Nothing | Today's line |

Progress is `day * 100 / days in the year`, rounded down. On 2 January it says 0%.

## The prompt

> Design a home screen widget “Strawberry O'Clock”, a clock, on a {bg} background, with {text} text in {font}. It shows a large drawn 🍓 on a {accent} flower shape, a small caption “Strawberry o'clock” and a huge {primary} “9:41”. The time is an example: the widget always shows the current one. It has {space}. The widget itself is {surfaceAlpha}, with {blur} behind it. Where it is see-through, a soft {accent} circle and a soft {primary} circle lie behind it.

- The parts come from `Block.sentence(look)`, as for every design. Each kind has its own words for what it is and what is an example. The day in the prompt is always Friday, 14 May 2027, so a copied prompt never depends on the date.
- "Its shapes have {radius} and {borderWidth}." stands there only when a look shows them. "The panel color is {surface}." only for weather and a month with tiles.
- **With "screen sizes":** one sentence for each kind on its three sizes, such as "Show it in three sizes: 4 by 2 cells with the words on the left and the picture on the right, 2 by 2 with a small picture in the top corner, and 4 by 4 with everything larger and the picture on top."
- **Vague:** "Design a nice playful clock widget called “Strawberry O'Clock”."

## Behavior

- **Colors:** the widget has the color `bg`. Below 100% `surfaceAlpha`, two soft circles shine through. Their edge gets softer with `blur`. They are drawn as a color fade, so the picture for the home screen in part 3 needs no blur effect. `surface` is the color of panels inside.
- **The small home screen:** 4 x 2, then 2 x 2 beside four empty icons, then 4 x 4. Below each other or 4 x 4 on the left, whichever gets larger. A cell shows 4 x 2 and 2 x 2 only. The background goes from `accent` to `primary`, lightened, or darkened for dark widgets, and in the reel it runs under the status bar.
- **In 2 x 2** a caption is always plain. A clock or countdown leaves it out when the value is filled. A month shows its caption only in 4 x 4.
- **Today** is read when a design is first drawn. A design that stays open over midnight keeps its day.
- **Display only:** nothing inside a widget can be pressed or focused, so the prompt has no press animation.
- **Customize** shows all three sizes at once, so "Phone", "Foldable" and "Tablet" are not there.
- **Code:** the prompt sheet and Customize offer "Full" and "Vague". Nothing calls the code export for a widget.
- **Feed:** a page has 7 screens, 2 cards, 2 widgets and one of each other type. Widgets stay ready-made also with a model and at night, until part 2 teaches the model their kinds.
- **Create** doesn't offer widgets until part 2. A typed "clock widget" becomes what it becomes today.
- **Practice:** "widget" in a guess names the type. For a card it still counts too, as today.

## Ready-made widgets

84: each of the 12 themes has each kind once. Two for each theme, as for other types, would repeat on the second page of "Widgets".

- In `assets/ready-made/<theme>.json`: `"type": "widget", "widget": "clock"`, then subject, title and lines as for the others.
- Captions have at most 18 characters. A quote has 7 lines of at most 45, in Motif's own words and without names. A countdown's caption reads on from the number, such as "days until the fair". Cities are real, with words of at most 7 letters, because a longer one breaks in 2 x 2.
- The widgets of one theme have different pictures, and so have those of one kind. Pictures are from Unicode 12 or older, because the font of the picture tests lacks newer ones.
- The developer gets a picture of all 84 with the second pull request.

## Steps

Check of each step: the tests of the changed modules. Each pull request ends with `spotlessApply`, `:architecture-tests:test` and `koverVerify`.

**1. `milestone-11/1a-widget-drawing`, hidden**

- [x] 1. `ComponentType.WIDGET` and its branch in every `when`: `ReelBar.kt`, `WishTile.kt`, `TilePicture.kt`, `RequestPanel.kt`, `TypeBar.kt`, `DesignGridCell.kt`, `ArrangePrompt.kt`, `SortingPrompt.kt`, `NamedComponent.kt`, `BlocksOfType.kt`, `PlaceBlocks.kt`, `GuessPhrases.kt`, `strings.xml`. Left out where all types are listed: `TypeBar.kt` and `PagePlan.kt` until step 8, `FoundWishes.kt`, `SortingPrompt.kt`, `WishParser.kt` and `planArranged` until part 2
- [x] 2. `domain/design/widget/` (new): `WidgetKind.kt`, `WidgetSize.kt`, `WidgetBlocks.kt`, `ReadWidget.kt`. `BlockArrangement.kt`, `CalendarMonth.kt`, `build.gradle.kts` (kotlinx-datetime, also in `:core:render`)
- [x] 3. `WidgetPrompt.kt` (new), `ArrangementManifest.kt`, `VaguePrompt.kt`, `PromptDetail.kt` ("fully solid widget" in place of "panels"), `ShuffleBlocks.kt`, `BlocksPanel.kt`
- [x] 4. `data/design/mapper/BlocksJson.kt`: the optional member `widget`. Without it a design reads as today
- [x] 5. `core/render/widget/` (new): `WidgetHomeScreen.kt`, `WidgetView.kt`, `WidgetParts.kt`, `LocalClock.kt`, one file for each of value, date, month, weather, progress and quote, and a preview. `DesignView.kt`, `DesignPreview.kt`, `CalendarBlock.kt`. The size of a text comes from one measured text, not from a search, because cells draw while scrolling
- [x] 6. Pictures on Android and iOS

**2. `milestone-11/1b-widgets-in-feed`**

- [x] 7. The 84 widgets, `ReadyMadeJson.kt`, `SampleReadyMade.kt` in `:core:testing`
- [x] 8. `PagePlan.kt`, `FillFeedPage.kt`, `TypeBar.kt`
- [x] 9. `ReelPage.kt`, `ReelScreen.kt`, `Stage.kt`, `DetailScreen.kt`, `PromptPanel.kt`, `PromptContract.kt`, previews
- [x] 10. `GuessPrompt.kt`, `GuessReply.kt`. `WholeDesign.kt` shows the three sizes without a change
- [x] 11. Pictures on Android and iOS, this folder's docs

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-3 | Unit | Each kind on 1 January, 29 February 2028, 31 August 2026 and 31 December: its values, and the next line of a quote each day | `WidgetBlocksTest` (new) |
| T-2 | AC-3 | Unit | Months with a year: first weekday, days and weeks. Without one as today | `CalendarMonthTest` (new) |
| T-3 | AC-3 | Unit | A missing block gives null, repeated lines become one quote, other blocks are dropped | `ReadWidgetTest` (new) |
| T-4 | AC-3 | Unit | The whole prompt of each kind, corners and border only with looks that show them, the vague one, the sentence on sizes | `WidgetPromptTest` (new) |
| T-5 | AC-3 | Unit | A widget is stored and read back. Stored designs without the new member stay equal | `DesignRowsTest` |
| T-6 | AC-3 | Unit | Shuffle changes looks of own and filled blocks. A locked look or token stays | `ShuffleTest` |
| T-7 | AC-3 | UI | For each kind, size and font with the loudest looks: no text or picture leaves the widget, and no value is cut | `WidgetViewTest` (new) |
| T-8 | AC-3 | Pictures | 7 kinds in 3 sizes, 3 other styles, glass, 2 January. Android and iOS | `WidgetScreenshotTest` (new) |
| T-9 | AC-3 | Unit | Each theme has each kind once. Limits of the texts, unique titles and subjects | `ReadyMadeFilesTest` |
| T-10 | AC-3 | Unit | 100 mixed pages with 7, 2, 2 and 1 of each. Two pages of "Widgets" without a repeated title. `planArranged` never picks a widget | `PagePlanTest` |
| T-11 | AC-3 | Unit | With a model that arranges, widgets are stored without asking it, and the other places still ask | `FillFeedPageTest` |
| T-12 | AC-3 | Unit | The list of types in Create and in the sorting prompt is the same as before | `CreateViewModelTest`, `SortingPromptTest` |
| T-13 | AC-3 | UI | The bar lists "Widgets" second. The reel says "Widget". Customize has no size buttons, the prompt two buttons | `FeedScreenTest`, `ReelScreenTest`, `DetailScreenTest`, `PromptScreenTest` |
| T-14 | AC-3 | Pictures | Feed with widgets, reel (phone, landscape), Customize (phone, landscape, tablet), prompt, Practice. Light and dark, Android and iOS | the screenshot tests of each feature |
| T-15 | AC-3 | By hand | Emulator and simulator: find, open, save, shuffle with a lock, copy the prompt, find it in Library and History | |

Measured once on the emulator: frame times while "Widgets" scrolls, with `scripts/frame_times.py feed`.

## Decisions

1. **Two widgets on a page of Feed.** One is easy to miss, and a third would take the place of a screen. Picked by the developer on 1 January 2027.
2. **No code for widgets.** Compose code can't run on an Android home screen. SwiftUI code would be one more pull request. Picked by the developer on 1 January 2027.
3. **Date, month, progress and quote show the real day in Motif.** Clock, countdown and weather show examples, because a moving clock says nothing about a design, and day and city are only known on the home screen.
4. **84 ready-made widgets** instead of 24.
5. **The places of the texts that change move to part 3.** `parts.md` had them here, but the Android widget is the first to use them.
6. **"Scene" only where there is room for it:** clock, date, countdown and quote. Shuffle and the panel "Blocks" don't offer it for the others.

## Needs approval

Nothing new. kotlinx-datetime was approved on 30 December 2026. No database migration: the type is stored by name and the blocks as JSON.

## Risks

- **Designs that people have already:** they are stored without `widget`, and only a design with it takes the new way. T-5 reads today's JSON.
- **The new type slips into a list** of Create or of the model's prompt and changes what Gemma finds. T-12 compares the lists.
- **Apple's font is wider.** Values measure themselves, captions have room for it. The iOS pictures show it.
- **Pictures that change with the day** would fail tomorrow. Every test that draws a widget sets `LocalClock`.
- **The same example everywhere:** a page of "Widgets" has about three clocks with 9:41. Name, picture and colors tell them apart.

## Checks

- [x] Review: first pull request five problems, second one, all fixed (1 January 2027, 70feba45)
- [x] Testing: 5,590 tests without a failure on both platforms, and T-15 by hand on the emulator and the simulator (1 January 2027, e2d9a333). Open, older than this part: in the typewriter font an iPhone draws a few emoji, such as ☔, black and small
- [x] Security testing: nothing to fix, the release build works (1 January 2027, 653beea2)

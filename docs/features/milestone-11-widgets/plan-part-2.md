# Milestone 11, part 2: a widget from a typed request, plan

Status: Approved on 2 January 2027

Issue #443. "A clock widget in pastel pink", typed in Create, becomes a saved widget. Needs a model that arranges, such as Gemma 4 E2B. "Add to home screen" comes with part 3.

## Criteria

- **AC-1** Of 20 typed widget requests, Gemma 4 E2B finds the widget and its kind in 18. The 20 requests of Milestone 7 still reach 18.
- **AC-2** The model writes name, emoji and the widget's own texts, never a time, a date, a temperature or how much of the year is over.

## Approach

- **Two calls, as for every design.** The sorting prompt finds type and kind, then a prompt for one kind asks only for the lines that this kind has. Motif fills in the values, as in part 1.
- **The sorting prompt changes only when the text names a widget:** "widget", "widgets" or "home screen". Every other request gets today's prompt, letter by letter, so nothing found today can get lost.
- **The word "widget" decides the type in code, the model decides the kind.** A widget without a kind is a request that Motif can't make, and Create says so.
- What lost: a call of its own for the kind, because one call was good enough. Also widgets in every list, which turned "calendar to choose my vacation start" of Milestone 7 into a widget.

**Tried** with throwaway code and the real Gemma 4 E2B on a computer's processor:

| Requests | Right |
|---|---|
| 20 for a widget | 20 |
| 20 more, written after the prompt was finished | 19. "The weekday and the day number" became a clock |
| 10 for a widget that Motif doesn't have | 9. A step counter became "Progress" |
| 10 more of these | 10 |
| 6 and 10 that are no widget, such as "home screen of a banking app" | 6 and 10 |
| 20 of Milestone 7, the model alone | 18, as today |
| The same with the filter for names of Milestone 9 | 17, as today |

With that filter at most 18 are possible: two of the 20 want a card without saying "card". The test screen measures the model alone, as in Milestone 7.

**79 widgets written:** all usable at the first reply. None had a digit, temperature or percent in its caption or lines. One named a time in words: "Always five", for "it is always 5 o'clock there". Of 15 quotes counted, 13 had seven lines and two had six. No line had a person's name, also not when the request named one.

Weak: some cities are none, such as "Alpine Retreat". Three names repeat a number of the request, such as "Tea Time 5". One line was a well-known saying.

## Signatures

```kotlin
// :domain:design
data class DesignWishes(/* as today */ val widget: WidgetKind? = null)     // only with the type WIDGET

// :domain:generation
val WidgetKind.requestName: String                                         // "clock widget", MONTH is "calendar widget"
internal fun DesignWishes.withWidgetNamedIn(text: String): DesignWishes    // for every model
data class ArrangeRequest(/* as today */ val widget: WidgetKind? = null)
internal fun buildWidgetPrompt(request: ArrangeRequest, kind: WidgetKind, examples: List<ArrangeExample>): String
internal fun BlockArrangement.withCheckedTexts(requestText: String): BlockArrangement?   // null: try again
data object NoWidgetKind : CreateDesignResult
data class SortingCase(val text: String, val component: ComponentType, val widget: WidgetKind? = null)

// :feature:create:impl
data class Widget(val kind: WidgetKind) : Choice
data object NoWidgetKind : CreateProblem
```

`typesKnownToModels` stays without `WIDGET`, because Feed uses it too.

## Finding the kind

When the text names a widget, the list of components gets these after the eleven types:

> clock widget (the time), date widget (which day is today), calendar widget (the days of the month), weather widget (the weather of a city, such as sun, rain or temperature), countdown widget (days until something), progress widget (how much of the year is over), quote widget (a line to read each day, such as a saying or some motivation), other widget (any other thing, such as a battery, steps, music, a photo or money)

and two examples after today's:

```
Request: "my unread mail as a widget"
{"component":"other widget","theme":"none","styles":["none"],"tone":"none"}
Request: "widget with a daily thought about cooking, retro"
{"component":"quote widget","theme":"food","styles":["retro"],"tone":"none"}
```

`withWidgetNamedIn`, before today's filter for names:

| The text has | Type and kind |
|---|---|
| The word "widget" | `WIDGET`, with the kind from the model, or none |
| "widgets" or "home screen" | What the model says |
| None of them | Never a widget. An answer with one counts as no answer |

## Writing the widget

```
You are a designer. Design one clock widget: a clock widget in pastel pink

It stands on the home screen of a phone. The app itself puts the time into it. You write:
name: a short name
art: one emoji that fits the subject
label: a small caption, two or three words

Write only these lines, in this order, then stop. Never write a time, a date or a number.
```

Then two ready-made widgets of the same kind and of different themes, and "Now design one clock widget: …". Without a tone it also asks for `colors:`, with the words of today's prompt.

| Kind | The app puts in | Lines after the name |
|---|---|---|
| Clock, month | "the time", "the calendar" | `art`, `label` as above |
| Date, progress | "the day of today", "how much of the year is over" | `art` |
| Weather | "the weather" | `label: the city of the request, or a real city that fits` |
| Countdown | "the number of days" | `art`, `label: days to the event of the request, such as days to the fair` |
| Quote | "one of your lines each day" | `art`, `label`, `title: a line to read, at most eight words   (seven of them, each new, in your own words, without names)` |

At most 110 tokens, a quote 220. The longest reply had 139.

**Checks by code,** after `readWidget`:

- A caption is unusable with a digit, a weekday, a month, a number from one to twelve as a word, "noon" or "midnight", or with more than 24 characters. A countdown may repeat a number of the request, such as "GTA 6".
- A line of a quote is dropped with a digit, more than 60 characters, or a name: a signature after a dash, or two capitalized words in a row after the first word. The first seven stay. Fewer than three are unusable.
- Unusable means one more try, then today's "That didn't work out".
- The name of the design may repeat what was typed, because it never stands on the widget.

## Behavior

Pictures: `evidence/part-2/plan/1-flow.png` to `5-no-kind.png`.

- **Flow:** as today. Type, "Make it", the tiles fill, the reel opens with the saved widget in three sizes.
- **Type tile:** "Clock widget", "Date widget", "Month widget", "Weather widget", "Countdown widget", "Progress widget", "Quote widget", each with its own icon.
- **Chooser:** the seven kinds under "Widget", as "Clock", "Date", "Month", "Weather", "Countdown", "Progress", "Quote", because "Countdown widget" doesn't fit. A screen reader says the full name. After a request for a widget they come first, with "Other types" above the rest. Otherwise they stand below today's cards. "From my tastes" never picks a widget.
- **Changing the kind:** "Make it" appears, after a finished design "Make it again", as today. The model gets "a clock widget in pastel pink, but as a weather widget", next to today's "but about …".
- **No kind fits,** such as "a battery widget": nothing is written. The type tile says "Widget" in the error color. The panel says "Motif has no widget for that" and "It makes clock, date, month, weather, countdown, progress and quote widgets." "Pick a widget" opens the chooser, "Make a card" makes a card about a battery. The problem goes with a picked kind or another type.
- **A small model** can't arrange: "This model can't make a widget", with today's text and buttons. Its chooser shows no widgets. Qwen3 1.7B found 6 of 20 by itself, so the word in the text has to decide.
- **No model:** "Create needs a model", as today.
- **Start:** the field says "Describe a screen, a component or a widget". "A clock widget in pastel pink" takes the place of "The weather on Mars". A small model keeps "Describe a card or a button".
- **Load more, the last page of the reel and the night** keep ready-made widgets. There the model would only change picture and caption, for about 2 seconds each, and `plan.md` lets it run only in Create.

## Steps

One pull request: `milestone-11/2-typed-widget`. Check of each step: the tests of the changed modules.

- [x] 1. `DesignWishes.kt`. In `:domain:generation` the kind is found: `SortingCases.kt` (`requestName`), `SortingPrompt.kt`, `WishParser.kt`, `NamedComponent.kt`, `ReadDesignRequest.kt`
- [x] 2. The kind is written: `arrange/WidgetPrompt.kt` and `arrange/WidgetTexts.kt` (new, prompt and checks), `ArrangeRequest.kt`, `ArrangeDesign.kt`, `ArrangeExample.kt` (only examples of the same kind), `ArrangePrompt.kt` (`textOf` becomes internal), `ArrangedReply.kt` (a second `title` of a quote starts no second design)
- [x] 3. `CreateDesign.kt`, `CreateDesignResult.kt`: the changed kind in the text, and `NoWidgetKind` before the model is asked
- [x] 4. Seven icons and `widgets` for no kind, in `:core:designsystem`: `MotifIcons.kt` and drawables from Material Symbols (`schedule`, `today`, `calendar_month`, `hourglass_top`, `donut_large`, `format_quote`, `widgets`). Weather uses `ic_partly_cloudy_day.xml`, which is there
- [x] 5. Create: `Wish.kt`, `FoundWishes.kt`, `CreateContract.kt`, `CreateViewModel.kt` (`make`, `isGoneWith`), `Chooser.kt`, `ChoiceCard.kt`, `WishTile.kt`, `TilePicture.kt`, `RequestPanel.kt`, `Examples.kt`, `strings.xml`, `CreatePreview.kt`
- [x] 6. The test screen: the 20 widget requests in `SortingCases.kt`, `SortingRow.kt` also compares the kind. The numbers in the tests and pictures of `:feature:benchmark:impl` follow
- [x] 7. Prompts of a clock and a quote in `SamplePromptsTest.kt`, then `docs/sample-prompts.md`. Pictures on Android and iOS, the status in `parts.md`
- [x] 8. The colors that the text names (decision 5): `rule/NamedColor.kt` (new, `namesColor(text)` with the common English color words as whole words) and `asksForColors` in `CreateDesign.kt`
- [x] 9. Fix: a widget that a small model couldn't name is read again by a model that arranges (`CreateViewModel.kt`)
- [x] 10. Fix: "Pick a widget" goes when a small model is picked (`CreateViewModel.kt`)

At the end `spotlessApply`, `:architecture-tests:test`, `koverVerify` and `lint`.

The 20 requests and the real replies for the tests are in `evidence/part-2/plan/trial/`.

**Files that part 3 may change too:** `MotifIcons.kt` and its drawables, `parts.md`. Whoever merges second adds their lines again. This part doesn't touch `ReelPage.kt`.

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-1 | Unit | A text without the three names gives today's prompt, compared as a whole. With one, the kinds and both examples are there | `SortingPromptTest` |
| T-2 | AC-1 | Unit | Each kind and "other widget" are read. Any other text is no widget | `WishParserTest` |
| T-3 | AC-1 | Unit | Each row of the table "Finding the kind", with a model that arranges and with a small one | `ReadDesignRequestTest`, `NamedComponentTest` |
| T-4 | AC-1 | Unit | 40 requests. A widget with the wrong kind counts as wrong | `SortingCasesTest`, `RunSortingBenchmarkTest` |
| T-5 | AC-2 | Unit | The prompt of each kind asks for its lines only, with two examples of this kind, and for colors only without a tone | `WidgetPromptTest` (new) |
| T-6 | AC-2 | Unit | Real replies of each kind become widgets of this kind. A quote keeps its lines, a second design is cut off | `ArrangedReplyTest` |
| T-7 | AC-2 | Unit | Each rule of "Checks by code" with a text just inside and just outside, and "GTA 6" with and without the request naming it | `WidgetTextsTest` (new) |
| T-8 | AC-2 | Unit | An unusable caption asks once more, a second one fails | `ArrangeDesignTest` |
| T-9 | AC-1, AC-2 | Unit | A typed clock is saved with its kind, name and request. A changed kind is in the text for the model. No kind and a small model ask for nothing | `CreateDesignTest` |
| T-10 | AC-1 | Unit | The tile gets the kind and the reel opens. A pick changes kind or type. "No kind" goes with a pick and stays with another theme. A small model offers no widget | `CreateViewModelTest` |
| T-11 | AC-1 | UI | Order and headings of both choosers, full names for a screen reader, both buttons of "no kind" | `CreateScreenTest` |
| T-12 | AC-1 | Pictures | Found widget, both choosers (also 360 dp and 200% font), no kind, small model, start. Light and dark, Android and iOS | `CreateScreenScreenshotTest`, `CreateSizesScreenshotTest` |
| T-13 | AC-1 | By hand | The test screen with Gemma 4 E2B on the emulator: at least 18 of the 20 widgets and 18 of the 20 older ones | |
| T-14 | AC-2 | By hand | Emulator, Gemma: one request for each kind, "a battery widget" with both buttons, one changed kind. No text of the model is a time, date, temperature or percent | |
| T-15 | Decision 5 | Unit | A tone and a named color: the model is asked for colors, and the tags keep the tone. No named color, or a tone picked in the tile: a palette of the tone. "Fred" names no red | `CreateDesignTest`, `NamedColorTest` (new) |

The model is not checked on iOS, because prompts and code are the same.

## Decisions

1. **No kind stops and asks,** instead of making the nearest kind. A ring for "battery" would show the year.
2. **Month is "calendar widget" for the model,** because people type that, and "Month widget" on the screen, as in `design.md`.
3. **Ready-made widgets stay** in Load more, on the last page and at night.
4. **The text "widget" wins over the model.** "A settings screen for a widget" then counts as a widget. Picking a type corrects it.
5. **The model writes the colors when the text names one,** for every type. Otherwise "pastel pink" can come out mint, because the tone "Pastel" has a pink, a mint and a yellow palette. In the trial 4 of 4 requests for pastel pink came out pink, with slightly duller text colors. The tone stays in the tile and the tags. A tone picked in the tile still wins over the words. Setting the tile back to the tone that was read counts as not picked, as with the theme and the kind. Unreadable colors fall back to a palette. What lost: taking the nearest palette, because "pastel blue" has none. It changes a rule of Milestone 9, that a wished tone uses the palettes of its tile. Picked by the developer on 2 January 2027.

## Needs approval

Nothing open. No new library, permission or connection. No database migration: the request and the blocks are stored as today.

## Risks

- **The numbers are from a computer.** A phone's graphics chip can answer a little differently. T-13 is the proof. If it misses 18, the wording of the kinds changes, not the filter.
- **Time on a phone is not measured.** From the tokens of the trial, about 2.5 seconds for a widget and 6 for a quote.
- **The checks are strict:** "One slow morning" asks once more. In the trial 1 of 79 would have.
- **Names in quotes:** code finds "Albert Einstein", not a single "Einstein".
- **Gemma 4 E4B and the texts of small models** were not tried. Small models never write a widget.

## Checks

- [x] Review: three problems, two fixed, one is part of decision 5 (2 January 2027, 17f90d73)
- [x] Testing: AC-1 and AC-2 met, 20 of 20 requests for widgets and 18 of 20 others (2 January 2027, 4cd9a7ad)
- [x] Security testing: nothing found (2 January 2027, 4cd9a7ad)

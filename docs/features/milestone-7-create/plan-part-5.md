# Milestone 7, part 5: the tiles can be changed, plan

Status: Approved by the developer on 30 December 2026

Issue #345. A tap on one of the four tiles opens its choices, so the user corrects what Motif understood, and the next design follows. The look is in `design.md`.

## Criteria

AC-14 and AC-15 of `plan.md`. Also, on an iPhone the panel of a finished design no longer covers the names of the two lower tiles.

## Approach

- **`CreateViewModel` owns the open chooser and the changed tiles,** because Back, the panel and a changed text all depend on them. The shape that lost: a chooser that lives in the screen and sends finished wishes. Two quick taps on styles could then lose one, and the limit of three would sit in the UI.
- **Pictures of the tiles are derived from the tiles.** `FoundWishes` holds the choices, and the style sample and the palettes are read from them, so a changed tile can't keep an old picture.
- **`FoundWishes` keeps what was read beside what the tiles say now.** `CreateDesign` gets both, because a design does not follow a changed tile by itself (see "The wording").
- **`Make` stays as it is.** It already skips the reading when the text was read.

## The wording

Tried on 30 December 2026 with the real Gemma 4 E2B (Linux, CPU), with requests whose words contradict one tile:

| Changed tile | Today | With this plan |
|---|---|---|
| Theme | 0 of 6 designs are about the new theme | 12 of 12 |
| Colors | 3 of 8 keep colors of the words, such as brown for "neon" | The planned palette is kept, so all follow |
| Type, Style | Follow already, because code decides them | No change |

When the theme differs from what was read, two lines of the prompt change:

```
Goal: a {card or button} about {theme}, for this request, style {style}, colors {tone} ({hint}).
The name and the texts are about {theme}, also when the request is about something else.
```

When the tone differs from what was read, the five planned colors replace those of the reply. They are one of the three palettes that the chooser shows. Asking the model for the right colors was tried in two wordings and still missed 2 to 3 of 8.

## Signatures

```kotlin
// :domain:generation
class CreateDesign { suspend operator fun invoke(text: String, wishes: DesignWishes, read: DesignWishes = wishes, random: Random = Random.Default): CreateDesignResult }
data class GenerationRequest(/* as today */ val isThemeChanged: Boolean = false)

// :feature:create:impl
internal data class FoundWishes(val text: String, val read: DesignWishes, val wishes: DesignWishes, val choices: TileChoices) {
    val styleSample: Recipe?
    val palettes: List<Palette>
}
internal data class TileChoices(
    val types: List<ComponentType>,             // those with a template
    val themes: List<String>,
    val styleSamples: Map<String, Recipe>,      // each style, in the theme and tone of the tiles
    val tones: List<TonePreset>,
)
internal sealed interface Choice { Type(type), Theme(name), Style(name), Tone(name), FromTastes(wish) }
DesignWishes.with(choice): DesignWishes         // a style is switched on or off, at most TagKind.STYLE.mostPicks
FoundWishes.choicesFor(wish): List<Choice>      // the last one is FromTastes

CreateUiState: openTile: Wish?                  // chooser: Wish? is openTile while the tiles can be changed
               canChangeTiles                   // something was found for this text, a model, and nothing runs
CreateIntent: OpenChooser(wish), CloseChooser, Pick(choice), MakeAs(type)

// :core:designsystem
PickCard(..., color), PickButton(..., color, role), Modifier.focusedHeading() out of onboarding, MotifIcons.Close
```

`Wish` moves from `component/` to `Wish.kt` beside the contract, with `Choice`.

## Behavior

- **The chooser closes** after one pick, by its close button, by Back, when the text changes and when a request starts. Style stays open after a pick. A tap on the picked card of Type, Theme or Colors closes it without a change.
- **"From my tastes"** is picked while its tile is open. In Style it takes all styles away and the chooser stays.
- **A design that is done keeps its banner** after a change, and follows Library as before. It must not bring back the tiles that it was made from.
- **A failure stays** after a change, with one exception: "Motif can't make a chart yet" goes when Type changes, and "Make it" is in the text box.
- **The type tile is red** whenever its type has no template, not only after the failure.
- **"Make a card" and "Make a button"** change the tile and start at once.
- **While the chooser is open** the label above the tiles is gone, there is no panel, and the button is in the text box.
- **Keyboard open:** the small tiles show and can't be tapped. The chooser comes back when the keyboard closes and the text is the same.
- **Arrows** (`MotifIcons.ArrowDown`) only on tiles that can be tapped, so not while a design is made.
- **Focus:** the title of the chooser gets it once, not again after a turn. On closing, the tile gets it, also in touch mode and without a gray shade, but only if the focus was in the chooser. It never leaves the text box by itself.
- **Motion:** `AnimatedContent` with a scale from the corner of the tile (0.5 to 1) and a fade. Only the drawing is scaled, so nothing is measured again and iOS can't jump as it did with `animateBounds`. The tiles keep their size meanwhile.
- **The chooser isn't lazy,** because the screen around it scrolls and asks for its intrinsic height. Its pictures need fixed sizes: `DesignPreview` has no intrinsic size. One grid for tiles and choices, with 2 columns instead of 3 for large text (from 1.5, as in onboarding) and for cells under 88 dp.

## The banner of a finished design

Changed on 30 December 2026: the developer wanted it dismissible and picked "End of the screen" on a decision card. The rules are in `design.md` under "Screen".

- **`CreateRequest.Done` knows what it was made from and whether its banner is dismissed.** A changed text and back keeps the dismissal, and a new design shows a banner again.
- **Not on the card, and decided here:** steps, failures and no model stay fixed at the bottom. After a changed tile the button is in the text box, so that nobody has to scroll for it on a small phone.
- **The banner is inside the content that a chooser replaces,** so it can't jump when the chooser closes.

## Steps

Check for each step: the tests of the changed modules. At the end `spotlessApply`, `:architecture-tests:test` and `koverVerify`. One pull request on `milestone-7/5-change-the-tiles`, "Closes #345".

- [x] 1. `CreateDesign.kt`, `GenerationRequest.kt`, `ShortRecipe.kt`. T-1, T-2
- [x] 2. `Wish.kt` (new), `FoundWishes.kt`, `CreateContract.kt`, `CreateViewModel.kt`, `CreatePreview.kt`. T-3 to T-6
- [x] 3. `PickCard.kt`, `text/FocusedHeading.kt` (new, out of `StepTitle.kt`), `MotifIcons.kt` with `ic_close.xml`. No picture of onboarding changes.
- [x] 4. `component/`: `Chooser.kt`, `ChoiceCard.kt`, `EqualGrid.kt` (new, out of `WishTiles.kt`), `WishTile.kt`, `WishTiles.kt`, `TilePicture.kt`, `RequestPanel.kt`, and `CreateScreen.kt`, `strings.xml`. T-7 to T-9
- [x] 5. The banner: `DoneBanner.kt` (new, out of `RequestPanel.kt`), `RequestBox.kt`, `WishTiles.kt`, the contract, the ViewModel and the screen. T-14 to T-16
- [x] 6. Pictures on Android and iOS. T-10
- [x] 7. T-11 to T-13. The ticks here and in `parts.md`, its line "Changes only `:feature:create:impl`", and in `design.md` what this plan settles.

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-15 | A tone other than the read one / created / the colors are a palette of that tone. The same tone / the colors of the reply | `CreateDesignTest` |
| T-2 | AC-15 | A theme other than the read one, also none instead of one / prompt built / the two lines above. The same theme / the prompt of today | `CreateDesignTest`, `ShortRecipeTest` |
| T-3 | AC-14 | A request that is done / each tile opened, picked and set back / the tile, its style sample and its palettes follow. One pick closes, Style stays and refuses a fourth | `CreateViewModelTest` |
| T-4 | AC-15 | A changed tile after done, canceled and failed / `Make` / a design of that type and theme in those colors, still one sorting. A changed text / sorted again. The first text again / its changed tiles are back | `CreateViewModelTest` |
| T-5 | AC-14 | Reading, making, no model, a changed text / a tile opened / nothing opens. An open chooser, then a new text or `Make` / closed. A changed tile, then the design taken out of Library / the tile stays changed | `CreateViewModelTest` |
| T-6 | AC-15 | A chart / `MakeAs(CARD)` / a card, still one sorting. Type changed / the failure is gone. Theme changed / it stays | `CreateViewModelTest` |
| T-7 | AC-14 | Each chooser / shown / its choices, the picked ones, radio buttons or checkboxes, and what a tap sends. Three styles / the others are off. Close and Back / `CloseChooser`. The button is in the text box. "Make a card", "Make a button" | `CreateScreenTest` |
| T-8 | AC-14 | A chooser opened and closed / the focus is on its title, then on the tile. Closed by typing / it stays in the text box | `CreateScreenTest` |
| T-9 | iPhone | 402 x 714 dp, the room on an iPhone 18 Pro / a chooser opened, scrolled and closed / the tiles keep their size, and the scroll comes back in small steps. A tap beside the text box closes the keyboard | `CreateScreenTest` |
| T-10 | AC-14 | Four choosers light and dark. Style also in landscape and with 200% font size, both modes, and light at 360 and 800 dp. 14 new pictures, and those with arrows change | The two screenshot tests, both platforms |
| T-11 | AC-14 | The whole app, a chooser open / Feed and back / still open. Back / the tiles. Back again / Feed | `CreateWayTest` |
| T-12 | AC-15 | 12 requests with a changed tile / created with the code and the real model in the cloud / each follows its tile, looked at once as pictures | By hand, result in the pull request |
| T-13 | AC-14, 15 | A real model / one request, one changed tile, "Make it again" / the new design. The chooser grows out of its tile without a jump | By hand, Android emulator and iOS simulator |
| T-14 | Banner | A dismissed banner / a changed text and back, an update from Library / still dismissed. "Make it again" / a new banner. A changed tile, then set back / the place of the button follows | `CreateViewModelTest` |
| T-15 | Banner | A done request in 402 x 714 dp / shown / the banner is below the tiles, covers none and can be scrolled to. Each state / one button to make a design | `CreateScreenTest` |
| T-16 | Banner | Dismissed, light and dark. 2 new pictures, and those with a banner or a chooser change | The two screenshot tests, both platforms |

## Decisions

1. **A changed Colors tile gives exactly one of the three palettes on its card.** Colors that the words name and the tile agrees with stay the model's own.
2. **A changed Theme wins over the topic of the words:** "A card for my grandma's birthday" with Food becomes "Grandma's Feast".
3. **Part 5 also changes `:domain:generation`,** unlike `parts.md` says. Without it AC-15 fails for Theme and Colors.

## Needs approval

- The pull request on the branch above. No new library, module or change of the database.
- The Mac for the iOS tests and pictures, and for T-13. The vivo waits for part 6.

## Risks

- **What makes this safe:** without a changed tile the prompt and the design are as today. T-2 checks it.
- **The wording is tried with one model.** With the others a changed theme may show less.

## Checks

- [x] Review, 30 December 2026: twice, because the banner came later. Five problems with quick double taps, a jump and a scroll position, all fixed with a test
- [x] Testing, 30 December 2026: passes on Android and iOS, and the changed tiles were followed with the real model. By hand the banner was tried only on the iPhone simulator
- [x] Security testing, 30 December 2026: ready, nothing new is stored, sent or allowed

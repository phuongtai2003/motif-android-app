# Milestone 7, part 4: the Create screen, plan

Status: Approved by the developer on 30 December 2026

Issue #344. A third place in the bar and the rail: the user types a wish, watches it being read and made, and the saved design opens. The look is in `design.md`.

## Criteria

AC-7 to AC-13 of `plan.md`.

## Approach

- **A new feature, `:feature:create`,** in the shape of Feed. `CreateViewModel` calls `ReadDesignRequest`, then `CreateDesign`, and owns the text and the request.
- **The state holds the text and one request, which remembers its own text.** Tiles and panel show only while both texts are the same. So a changed text hides them, the same text brings them back, and "Making without having read" can't be written.
- **The shape that lost:** text, tiles, step and failure as fields beside each other. Every change of the text would have to reset three of them.
- **One intent, `Make`,** stands behind "Make it", "Make it again" and "Retry": if this text was read already, make the design, otherwise read it first. Part 5 uses it for changed tiles.
- **Names, icons and small pictures of themes, styles and tones** move from onboarding to `:core:ui`, because Create shows the same ones.

## Signatures

```kotlin
// :feature:create:api
@Serializable data object CreateNavKey : NavKey

// :feature:create:impl
internal data class CreateUiState(
    val text: String = "",
    val hasModel: Boolean? = null,              // null until it is known
    val request: CreateRequest? = null,
) {
    val shownRequest: CreateRequest?            // the request, if it has this text
    val canMake: Boolean                        // a text that isn't blank, a model, and nothing runs
}
internal data class FoundWishes(
    val text: String, val wishes: DesignWishes, val styleSample: Recipe?, val palettes: List<Palette>,
)
internal sealed interface CreateRequest {
    val text: String
    val found: FoundWishes?
    data class Reading(text)
    data class Making(found)
    data class Canceled(found)                  // only while making. Canceled while reading is no request
    data class Done(found, val design: DesignCell)
    data class Failed(text, found: FoundWishes?, val problem: CreateProblem)
}
internal sealed interface CreateProblem {
    data class Model(val reason: FailureReason)
    data class NoTemplate(val component: ComponentType)
    data object NotStored
}
CreateIntent: ChangeText(text), Make, Cancel, OpenDesign, OpenModels
CreateEffect: ShowDetail(id), Navigate(key)

// :core:ui, folder taste/, out of :feature:onboarding:impl
TagKind.displayNames, ThemeSticker(theme, index, modifier), PaletteBlocks(palettes, modifier)

// :core:designsystem, out of :feature:detail:impl
@Composable expect fun isKeyboardOpen(): Boolean
```

## Behavior

- **300 characters:** a full text box refuses more. Before that, a longer paste is cut at its own end, never inside an emoji, and the words around it stay. A text of only spaces can't be made.
- **The text goes to the use cases as typed.** It is never in saved state, so it is gone when the system ends the app (decision 6 of `plan.md`).
- **While a request runs,** `Make` and `ChangeText` do nothing.
- **Cancel** shows at once. The model may need up to 10 seconds to stop, and a new request waits for it under "Reading your request". A write that has begun ends, so that design is in Library.
- **"No model"** means that no model is ready. It comes before every other state, and the text stays. It ends by itself when a download is done, and so does the failure `MODEL_MISSING`.
- **The style tile** draws `sampleDesign` with the first style, the theme and the tone that were found.
- **Done** follows the stored design: its name, whether it is saved, and whether it still exists. When it is gone, the panel is "Make it" alone, as after a cancel, because the text box has no button for a text that was read.
- **Detail opens by itself** only when Create, or its Detail beside it, is on top. Behind a sheet or during the fade to Feed it would land in the wrong place. Then the panel is the way to it. A request that ends while Feed or Library shows opens Detail when Create shows again.
- **Keyboard open:** one row of small tiles and never a panel. "Make it" closes the keyboard. Enter makes a new line.
- **`NoTemplate`** has a title and a text, and no button before part 5. The way on is another text. Tiles have no arrow and can't be tapped before part 5.

## Work packages

| # | Branch, on top of the one before | Done when |
|---|---|---|
| 1 | `milestone-7/4a-create-requests` | The ViewModel does all of it. Nothing shows |
| 2 | `milestone-7/4b-create-screen` | The screen exists with its pictures. Nothing opens it |
| 3 | `milestone-7/4c-create-in-the-bar`, "Closes #344" | Users have Create |

One builder does them one after the other.

## Steps

Check for each step: the tests of the changed modules. For each pull request also `spotlessApply` and `:architecture-tests:test`.

### Pull request 1: requests
- [x] 1. `feature/create/api`, `feature/create/impl` (new), `settings.gradle.kts`, two lines in `docs/project-overview.md`, the ABI dump, `NavKeys.ios.kt`, `NavKeysTest.kt`.
- [x] 2. `CreateContract.kt`, `CreateViewModel.kt`, `di/CreateFeatureModule.kt` (new), `SharedModules.kt`, `MotifGraphTest`, `IosGraphTest`. T-1 to T-7

### Pull request 2: the screen
- [x] 3. The two moves above, with their strings. No onboarding or Detail picture changes.
- [x] 4. `MotifIcons.Draw` and `Dashboard`, from Material Symbols Rounded like the others.
- [x] 5. `CreateScreen.kt`, `CreatePreview.kt`, `strings.xml`, and in `component/`: `RequestBox`, `WishTiles`, `WishTile`, `TilePicture`, `RequestPanel`, `Examples` (all new). The value-based `TextField`, as in `CollectionNameDialog`. T-8, T-9
- [x] 6. Motion: the tiles pop in 80 ms apart, and change to one row at once.
- [x] 7. Pictures on Android and iOS. T-10

### Pull request 3: in the bar
- [x] 8. `navigation/CreateEntry.kt` (new), `MotifApp.kt`, `AppDestination.kt` (Feed, Create, Library), `BackStacks.kt`, `NavigationPlace.kt`, `PaneScenes.kt`, and `PickADesign.kt` with the text "Your design appears here" for Create. T-11 to T-13, new pictures of bar, rail and panes
- [x] 9. T-14. Line 131 of `docs/motif.md`, the ticks here and in `parts.md`, and in `design.md` what this plan settles

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-7 | No text, spaces, 1 and 300 characters, a paste of 350 with an emoji at the edge / typed / `canMake` off, off, on, on, on with at most 300 | `CreateViewModelTest` |
| T-2 | AC-7 | A text / `Make` twice / Reading, then Making with what was found, and one request | `CreateViewModelTest` |
| T-3 | AC-8 | Reading, and Making / `Cancel` / the engine stops, nothing is stored, the text stays. `Make` after the second / no second sorting | `CreateViewModelTest` |
| T-4 | AC-9 | Each `FailureReason` in each step, a chart, a failed write / made / its own problem. `Make` / only the failed step runs again | `CreateViewModelTest` |
| T-5 | AC-10 | No model / shown / `hasModel` false, `Make` does nothing, `OpenModels` goes to "AI models". A model gets ready / `canMake` | `CreateViewModelTest` |
| T-6 | AC-11 | A text / made / the stored design has the text, and Detail opens. Its save taken away, then the design deleted / the panel follows | `CreateViewModelTest` |
| T-7 | AC-7 | A request that is done / text changed, then changed back / hidden, then back | `CreateViewModelTest` |
| T-8 | AC-7 to 10 | Each state / shown / its texts, its buttons and what they send, each failure and each of the eight types, no button for `ENGINE_HUNG`. Tiles read as one, steps and failures announced | `CreateScreenTest` |
| T-9 | AC-12 | A typed text / the screen saves its state / the text isn't in it | `CreateScreenTest` |
| T-10 | AC-13 | See decision 1 | `CreateScreenScreenshotTest`, `CreateSizesScreenshotTest`, both platforms |
| T-11 | AC-7 | Bar and rail / shown / Feed, Create, Library, each with room for a finger | `MotifNavigationTest`, `NavigationPlaceTest` |
| T-12 | AC-10 to 12 | The whole app with a fake engine / a text is made / Detail opens. Feed shows when it ends / Feed stays, and Detail opens back in Create. A turn and a resize while it runs / text and request go on. No model / "AI models" opens | `CreateWayTest` (new, like `TastesWayTest`) |
| T-13 | AC-11 | Two panes / Create without a design / "Your design appears here". A sheet over Detail when the design is ready / the sheet stays on top | `PaneScenesTest`, `CreateWayTest` |
| T-14 | AC-11 | Airplane mode and a real model / one typed request / the saved design in Detail, and in Library after a restart | By hand, Android emulator and iOS simulator |

## Decisions

1. **Pictures:** all ten states on a phone, also the small tiles after reading, and six of the states (start, keyboard open, making, done, failure, no model) also in landscape and with 200% font size. Start, done and failure at the other five widths. All light and dark, 76 for each platform. Every state at every size would be 160, and at the pace of onboarding's 164 that adds about 15 minutes to each iOS comparison instead of about 7.
2. **In two panes the new design takes the place of the one beside it,** also when that one has edits that weren't saved, as a tap in Feed does.
3. **The issue is closed by the last pull request.** After the first two, users see nothing new.

## Needs approval

- The pull requests on the branches above, and the modules `:feature:create:api` and `impl`. No new library, no change of the database.
- The Mac: iOS tests and pictures, and T-14 on `emulator-5554`, which has a model, and on an iOS simulator, which gets a copy of one (2.5 GB). The vivo waits for part 6.

## Risks

- **What makes this safe:** the ViewModels of all three places stay while another one shows, as Library's does today. T-12 checks it for a request that runs.
- **A real Android keyboard may offer typed words again.** No app can fully prevent that.
- **The start of the app** builds one more back stack. Part 6 measures it on the vivo.

## Checks

- [x] Review, 30 December 2026: a request that runs in the background and stored data. Two problems, both fixed with a test: a crash when Android restores the app after the update (`UpdateWayTest`), and a paste in front of a long text that cut the typed words
- [x] Testing, 30 December 2026: passes on Android and iOS. T-14 passes in airplane mode on the Android emulator. The iOS simulator has no airplane mode, so there the app was watched and opened no connection
- [x] Security testing, 30 December 2026: ready. Open: the typed text can be seen in the picture that the list of recent apps keeps

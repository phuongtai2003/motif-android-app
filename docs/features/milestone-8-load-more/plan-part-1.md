# Milestone 8, part 1: Load more, plan

Status: Approved by the developer on 30 December 2026

Issue #376. With a model on the phone, a tap at the end of Feed makes 20 designs with it, one after the other.

## Criteria

AC-1 to AC-10 of `plan.md`.

## Approach

- **`FillFeedPage` plans 20 designs as Quick mix does,** then asks the model for name, texts and colors of one after the other and stores each. It reports each step in a `Flow`, and `FeedViewModel` collects it. So a turn, another chip or another tab doesn't stop the page.
- **It shares two things instead of copying them:** the plan of a page with Quick mix (`PlanFeedPage`), and the step from a planned to a finished design with `CreateDesign` (two functions in `rule/`).
- **`ModelSession` holds the page back,** as `plan.md` says. The use case knows nothing about Create or the background.
- What lost: a wait inside `FillFeedPage` before each design. A request of Create that comes during the wait would then stand behind the page, and the nightly job of part 3 would need the same code again.

## Signatures

```kotlin
// :domain:taste
class PlanFeedPage(designRepository, templateRepository, readTastes) {
    suspend operator fun invoke(type: ComponentType?, random: Random, firstDesigns: List<Recipe> = emptyList()): List<Recipe>?
}   // null: Feed or the tastes can't be read. AddQuickMix and StartFeedAgain use it too

// :domain:design
fun Recipe.looksAlmostLike(other: Recipe): Boolean
DesignRepository.addToFeed(recipes: List<Recipe>, source: DesignSource): FeedWriteResult
enum class DesignSource { /* as today, and */ FEED }

// :domain:generation
class FillFeedPage { operator fun invoke(type: ComponentType?, random: Random = Random.Default): Flow<FillStep> }
sealed interface FillStep { Stored(ready, mixedBecause: RestReason?); ModelFailed(reason); NotStored }
GenerateRecipe(request, templates, seed, settings, problemOf: (Recipe) -> String? = { null })
enum class RequestedBy { USER, FEED }          // a field of GenerationRequest, USER if nothing is said
enum class RestReason { BATTERY_SAVER, TOO_HOT }
interface PhoneCondition { fun reasonToRest(): RestReason? }
ModelSession.leaveApp()                        // was closeAfterCurrentReply()
ModelSession.enterApp()

// :shared
MainIntent.EnterApp                            // onStart on Android, ON_START on iOS

// :feature:feed:impl
FeedUiState(..., hasModel: Boolean, loadMore: LoadMoreState)
sealed interface LoadMoreState { Ready; Working(readyDesigns); Done(mixedBecause); Failed(reason); NotStored }
FeedIntent.LoadMore, FeedIntent.CancelLoadMore
```

`count` and `NIGHT` of `plan.md` come with part 3, which is the first to need them.

## The wording

The third one of the test in `plan.md`. It replaces the wording without a typed text. From "Reply with one line" on, everything stays.

```
Choose names and colors for a UI design.
Goal: a {type} about {theme}, style {style}, colors {tone} ({hint of the tone, as in sorting}).
The name and the texts are about one concrete thing from {theme}.
The name and the texts never describe the style, the colors or the design itself.
Choose other colors and other texts than the example.
Reply with one line of minified JSON. ...
Do not reuse these names: {names of this page so far}.
```

## The footer

"Load more" is the main button, "Quick mix" the tonal one beside it, or below it when there is no room. All states have one height, as today.

| State | Line |
|---|---|
| Ready | Load more asks the model for 20 new designs, one by one. Quick mix adds 20 at once. |
| Page runs | 7 of 20 designs ready, a progress bar and "Cancel" |
| Quick mix runs | Mixing 20 designs. Both buttons are off |
| Battery saver | The phone is saving battery, so the rest was mixed without the model. |
| Too hot | The phone is too hot, so the rest was mixed without the model. |
| Memory | Not enough free memory for the model. Close other apps and try again. |
| Space | Not enough space for the model. Free up some space and try again. |
| Too slow | The model took too long and stopped. Try again. |
| Hung | The model doesn't stop. Close Motif and open it again. |
| Other failure | The model stopped. Try again. |
| Not stored | The line of Quick mix today |
| No model | The footer of today |

A screen reader hears the end of a page, not each design.

## Behavior

- **A bad reply** is a broken one, one with a name that this page has already, planned names included, or one that looks almost like one of the last 30 designs of Feed. The second try is told what was wrong.
- **Almost the same** means: same template, and background, surface and main color each less than 12 apart in Lab. That is the measure of the test in `plan.md`.
- **Battery saver and heat** are checked before each design. The rest of the page is then stored in one write. If they start while a design waits for its turn, the model still writes that one.
- **Requests of the page wait** until no request of the user runs or waits, and the app is in front.
- **A reply that fails after the user left** is asked for again when they are back. Android freezes an app [10 seconds after it is cached](https://source.android.com/docs/core/perf/cached-apps-freezer), and then the limit of 60 seconds can run out without the model having worked.
- **A model that is deleted meanwhile** ends the page, and the footer is the one without a model.
- **An empty type** is filled by Quick mix at once, also while a page runs.
- **A fresh start of Feed** cancels the page. **Cancel** stops the model, and a write that has begun ends.
- **The last result** is shown until the next tap on a button or a chip.

## Steps

Check for each step: the tests of the changed modules. For each pull request also `spotlessApply`, `:architecture-tests:test`, `koverVerify`, and the iOS tests on the Mac.

### Pull request 1: `milestone-8/1a-fill-a-page`, hidden
- [x] 1. `usecase/PlanFeedPage.kt` (new), `AddQuickMix.kt`, `StartFeedAgain.kt`, `TasteDomainModule.kt` and the tests that build them. Same behavior
- [x] 2. `rule/ColorDistance.kt` (new), `DesignSource.kt`, `DesignRepository.kt`, `RoomDesignRepository.kt`, `FakeDesignRepository.kt`. T-1, T-2
- [x] 3. `ShortRecipe.kt`, `GenerateRecipe.kt`, `rule/PlannedRecipe.kt` (new, out of `CreateDesign.kt`). T-3
- [x] 4. `usecase/FillFeedPage.kt`, `model/FillStep.kt` (new), `GenerationDomainModule.kt`, `MotifApplicationTest.kt`. T-4 to T-7
- [x] 5. T-8. In `docs/motif.md`: 4.2 no longer says that Load more mixes without a model, and 7.6 names the last 30

### Pull request 2: `milestone-8/1b-who-goes-first`, on top of the first, hidden
- [x] 6. `engine/ModelSession.kt`, `model/GenerationRequest.kt`, `GenerateRecipe.kt`. T-9, T-10
- [x] 7. `MainContract.kt`, `MainViewModel.kt`, `MainActivity.kt`, `MainViewController.ios.kt`. T-11
- [x] 8. `engine/PhoneCondition.kt` (new), `AndroidDevice.android.kt`, `IosDevice.ios.kt`, both platform modules, `FakePhoneCondition.kt` (new), `FillFeedPage.kt`. T-12, T-13

### Pull request 3: `milestone-8/1c-load-more`, on top of the second, "Closes #376"
- [x] 9. `FeedContract.kt`, `FeedViewModel.kt`, `FeedFeatureModule.kt`, `build.gradle.kts`. T-14, T-15
- [x] 10. `component/FeedFooter.kt`, `component/LoadMoreFooter.kt` (new), `FeedScreen.kt`, `strings.xml`. T-16, T-17, T-19
- [x] 11. T-18, T-20, T-21. `docs/project-overview.md`, `docs/motif.md` 7.2, ticks here and in `parts.md`

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-3 | Colors with a known Lab distance / compared / that distance. One of three colors 12 apart, or another template / not almost the same | `ColorDistanceTest` |
| T-2 | AC-1 | Recipes with source FEED / added through the repository over the fake DAO / at the end of Feed, with that source | `RoomDesignRepositoryTest` |
| T-3 | AC-3 | No typed text / prompt built / the wording above, with the names used. `problemOf` finds something / asked / it stands in the second prompt | `ShortRecipeTest`, `GenerateRecipeTest` |
| T-4 | AC-1, 3 | Good replies / a page of one type and of all / 20 designs, each stored before the next request, with the model's name, texts and colors and the planned sizes | `FillFeedPageTest` |
| T-5 | AC-3, 4 | A name of this page, a design like one of the last 30, one like the 31st / filled / the first two are asked again, the third is taken. Two bad replies / the planned design, still 20 | `FillFeedPageTest` |
| T-6 | AC-6 | The model fails at the fourth / filled / its reason, three stay, no more request. A failed write, unreadable tastes / `NotStored` | `FillFeedPageTest` |
| T-7 | AC-2 | A reply runs / canceled / the model stops, nothing more is stored | `FillFeedPageTest` |
| T-8 | AC-3 | The code and the real Gemma 4 E2B in the cloud / two pages in a row / 40 designs, no name twice in a page, looked at once as pictures | By hand, result in the pull request |
| T-9 | AC-8 | A page reply runs, its next request and one of the user wait / the reply ends / the user's goes first | `ModelSessionTest` |
| T-10 | AC-7 | A page reply runs / the app is left / the reply arrives, the model closes, the next one waits for the return. A reply that fails after leaving / asked again. One that fails without leaving / fails. Left and back at once / not closed | `ModelSessionTest` |
| T-11 | AC-7 | The app starts / before the first screen is known / no session is built. Left, activity made anew, back / the page goes on | `MainViewModelTest` |
| T-12 | AC-5 | Battery saver or heat, from the start and after 5 designs / filled / 20 and 15 mixed ones in one write, the reason, no more request | `FillFeedPageTest` |
| T-13 | AC-5 | Each heat level and battery saver / read / a reason from "moderate" (Android) and "serious" (iOS) on | `AndroidDeviceTest`, `IosDeviceTest` |
| T-14 | AC-1, 2 | A tap, a second one, another chip, Cancel / the state / counts up, one page, goes on, Ready and the designs stay | `FeedViewModelTest` |
| T-15 | AC-5, 6 | Each end of a page, a fresh start of Feed, the model deleted / the state / as in the table above, page canceled, no model | `FeedViewModelTest` |
| T-16 | AC-1, 2, 5, 6 | Each state, font 1 and 2 / drawn / its buttons and line, one height | `FeedScreenTest` |
| T-17 | AC-1 | The grid at its end / one design comes in / no design on screen moves | `PagedDesignGridTest` |
| T-18 | AC-2, 8, 9 | The whole app with fakes, a page runs / Detail, Create, a request there / the page goes on, the request waits for one design. Feed scrolled without a tap / no model call | `LoadMoreTest` in `:shared` |
| T-19 | AC-1, 2, 5, 6 | Ready, running, battery, memory in light and dark. The longest line at 360 dp, 800 dp, landscape and font 2 / pictures on both platforms | `FeedScreenScreenshotTest`, `FeedSizesScreenshotTest` |
| T-20 | AC-7 | Emulator on the Mac with the model, a page runs / left for 2 minutes, then back / the page goes on to 20 | By hand |
| T-21 | AC-10 | The vivo, a page runs / Feed scrolled / 90% of the frames within 32 ms | `scripts/frame_times.py` |

## Decisions

1. **New designs push the footer down.** Nothing on screen may move, so after two or three designs the progress and "Cancel" are below the screen, and the user meets them again at the end of Feed. The developer chose this over a bar that stays at the bottom, as in Create.
2. **The test screen for models uses the new wording too.** It has the same prompt, and it should measure the one that is really used. Old results stay, but can't be compared exactly.
3. **"Too hot" starts at Android's level "moderate".** Taken out again in part 5. Android says that apps should ["reduce power immediately"](https://source.android.com/docs/core/power/thermal-mitigation) there. One page alone brought the vivo only to "light".

## Needs approval

- Three pull requests on the branches above. No new library, module or change of the database.
- The Mac: iOS tests and pictures, and the emulator for T-20.
- **The vivo, about 15 minutes, once, before pull request 3.** A second app "Motif measure" is installed beside Motif, the model is copied into it, Feed is scrolled by a script while a page runs, and the app is removed. The real Motif stays untouched. The phone asks to allow each install.

## Risks

- **The model's own colors stay close to what it saw.** In T-8 it wrote 38 of 40 designs. The other two places got their planned design, because both tries looked almost like an earlier one. No name came twice in a page, and all 40 had a contrast of at least 7.4:1. A design took 4.9 seconds on the cloud computer.
- **The change is safe as long as every request of the user keeps its place in `ModelSession`.** `USER` is the default, and the tests of sorting, creating and the benchmark stay as they are.
- **Scrolling is close to the limit while the model writes.** On the vivo 91.7% of the frames came within 32 ms (T-21), and 100% without a page. If it gets worse, the next design can wait until the grid stands still.
- **The page holds the model in memory** for one to two minutes, about 0.9 GB. If the system ends the app, the stored designs stay.
- **A second `MainActivity` that opens over the first one** starts before the first one stops. The page would then wait until the app is left and opened again. Nothing in Motif does this, so it is not handled. The notification of part 3 must not open a second one.
- **Back on Feed ends the page if Motif was not opened by its icon.** Android then closes the screen instead of moving it to the back. It happened only with a start by `adb`. The notification of part 3 must open Motif as the icon does.
- **No real iPhone was tried.** On the simulator the model runs on the CPU.

## Checks

- [x] Review: one small finding, accepted under "Behavior" (30 December, `bfc7897`)
- [x] Testing: passes on Android, iOS and the emulator with a real model, AC-10 on the vivo (30 December, `d5f8ef4`)
- [x] Security testing: ready (30 December, `8e8acc4`)

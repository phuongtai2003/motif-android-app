# Milestone 10, part 3: Remix, plan

Status: Done. Open: the speed on a real phone (AC-13), at the end of part 5

In Customize, a tap on "Calmer" or a few typed words give a new version of the design, and a tap goes back to an earlier one. Pictures: `1-flow.png` to `4-calmer.png` in the pull request.

## Criteria

AC-8 to AC-12 and AC-14. AC-13 is measured at the end of part 5.

## Approach

- **One use case, `RemixDesign`.** It asks Gemma, reads the reply, checks it and stores the version, like `CreateDesign`. Code decides what may change, Gemma only names values.
- **`DetailViewModel` stays the one owner of the open design.** It starts the remix, and opens the version that comes back as it opens a saved copy today. A `RemixViewModel` of its own lost: then the recipe and the locks would have two owners that talk through the screen.
- **The tables stay as they are.** `source`, `parentId` and `userPrompt` hold all that a version needs.
- **Each of the six wishes gets one sentence that says what it means,** for example: "To make it calmer, take each color of today and make it paler and less strong. Keep its hue. A dark background stays dark. Use a thin border or none, and more space." Typed wishes go as they are, except when they are one of the six words.

**Tried with the real Gemma 4 E2B on a computer,** 8 designs, 4 of them new. Code measures the version after all repairs:

| | Old wording | New wording |
|---|---|---|
| Calmer, each design twice | 7 of 16. Mostly gray, and dark designs became light | 16 of 16 |
| The other five wishes | 18 of 20, 4 designs | 37 of 40, 8 designs |

**What "goes where the wish says" means,** fixed before AC-12 is run. Strength is the average chroma of the background, panel, button and second color, lightness the average of background and panel (both CIELAB).

| Wish | Counts when |
|---|---|
| Calmer | Strength falls by 10% or more but stays above 4, and light stays light or dark stays dark. A gray design: strength rises by at most 5, and the border gets thinner, the corners rounder or the space bigger |
| Warmer | The colors move toward orange by 5 or more |
| Darker, lighter | Lightness changes by 5 or more. When it was under 15 or over 90 already: all four colors by 3 |
| Bolder | Strength rises by 10%, or the border gets thicker |
| More playful | Strength rises by 10%, or corners by 4 |

## Signatures

```kotlin
// :domain:design
data class DesignVersion(val design: Design, val kind: VersionKind)
sealed interface VersionKind { data object First; data object ByHand; data class Remix(val wish: String) }
interface DesignRepository {
    fun observeVersions(id: DesignId): Flow<List<DesignVersion>>
    suspend fun addRemix(of: DesignId, remix: Recipe, wish: String, changedByHand: Recipe?): DesignWriteResult
}

// :domain:generation, folder remix/
const val LONGEST_WISH = 100
enum class RemixWish(val words: String, internal val meaning: String) { CALMER, WARMER, DARKER, LIGHTER, BOLDER, MORE_PLAYFUL }
data class RemixRequest(val design: DesignId, val recipe: Recipe, val isChangedByHand: Boolean, val wish: String, val lockedTokens: Set<String>)
class RemixDesign { suspend operator fun invoke(request: RemixRequest, random: Random = Random.Default): RemixResult }
sealed interface RemixResult {
    data class Remixed(val design: Design); data object NothingChanged; data object EverythingLocked
    data object NotStored; data class Failed(val reason: FailureReason)
}

// :feature:detail:impl
data class DetailUiState(/* as today */ val versions: List<DesignVersion> = emptyList(), val remix: RemixUiState = RemixUiState(), val asksBefore: AfterChanges? = null)
data class RemixUiState(val text: String = "", val hasModel: Boolean = false, val workingOn: String? = null, val problem: RemixProblem? = null)
enum class RemixProblem { NOTHING_CHANGED, NOTHING_CHANGED_WITH_LOCKS, TOO_SLOW, NO_MEMORY, NO_SPACE, MODEL_HUNG, NOT_STORED, OTHER }
sealed interface AfterChanges { data object GoBack; data class ShowVersion(val id: DesignId) }   // replaces asksToKeepChanges
```

## Behavior

**Reading the reply**

- At most 100 tokens, one try. A reply at its limit loses its last line.
- Lines: `corners`, `space`, `border`, `font`, `colors` with five colors, or one color by its name. Corners 0 to 40, space 12 to 32 (or from the space of today, when that is smaller), border 0 to 4. "monospace" is mono, "sans-serif" is sans. What can't be read is left out.
- When every word of the wish is about a shape or a font ("much rounder corners"), its colors are ignored. Any other word keeps them: "like outer space", "pastel with round corners".
- Locked values stay. New colors get texts with 9:1, if that needs a locked color 4.5:1, and the button is moved until it stands out (1.9:1), as in Create. On a template the second color gets softer until the text over its circle has 4.5:1. If a locked color still makes that impossible, all five colors stay as they are. Without new colors nothing is repaired.
- Nothing changed when no value that the prompt of the design names is different. All nine values locked: "Everything is locked", without asking Gemma.
- New colors take the tone word, such as "warm", off the design, as in Create. So Save teaches nothing wrong.

**Versions**

- The first version is the parent of all its remixes, also of a remix of a remix. The row stands in the order in which they were made, and shows only when there are two or more.
- **Changes by hand** that were on the screen when a remix starts are stored with it, as "By hand". So nothing gets lost when the user goes back. Cancel and errors store neither.
- Tapping another version with unsaved changes by hand asks "Keep your changes?". "Save as new" saves them in Library, "Discard" drops them, and both then show the tapped version.
- "Saved as a new design" is a design of its own, as today, and starts its own row.
- Locks, size and the open color stay when another version is shown. A tap on the shown version does nothing.
- "Save as new" on the way to another version shows "Saved as a new design", then the tapped version.
- **Two panes:** the mark in the list stays on the design that was opened, as after "Save as new" today. A remix isn't in that list.

**While Gemma works**

- The controls, Shuffle, the versions, Save and Add to collection are dimmed and take no taps. Shuffle stays solid, so that no text shines through it. Size, full screen, scrolling and Back work. Back first stops the remix, then asks about changes by hand as today. Leaving Customize stops it too.
- "Making it …", the progress bar and Cancel scroll into view. The wishes take taps half a second after they came back, so that a late tap on Cancel starts no remix.
- The request is one of the user: before Load more and the night.

**Keyboard**

- The button in the field and "Send" on the keyboard start the remix and close the keyboard. After a success the field is empty.
- In a low window the field goes to the top of the panels, as the hex field does today. Both use the same code.

**Texts** beside those in `design.md`: "By hand". Under the field: "The model didn't change anything. Try other words.", with locks "Nothing changed. Try other words, or open a lock.", "That took too long. Try again.", "Not enough free memory. Close other apps and try again.", "Not enough space. Free up some space and try again.", "The model doesn't stop. Close Motif and open it again.", "Couldn't save the version. Free up some space and try again.", "Something went wrong. Try again." For the screen reader: "Warmer, version 2 of 3".

## Steps

Check for each step: the tests of the changed module.

### Pull request 1: remix without a screen, `milestone-10/3a-remix`

- [x] 1. `observeVersions` and `addRemix` (AC-8 to AC-10). `DesignVersion.kt` (new), `DesignRepository.kt`, `RoomDesignRepository.kt`, `DesignDao.kt`, `FakeDesignRepository.kt`, `FakeDesignDao.kt`
- [x] 2. `remix/` in `:domain:generation` (new): `RemixWish.kt`, `RemixPrompt.kt`, `RemixReply.kt`, `RemixTokens.kt`, `RemixRequest.kt`, `RemixResult.kt`, `RemixDesign.kt`, and `GenerationDomainModule.kt` (AC-8, AC-11, AC-14)
- [x] 3. AC-12 with the prompts of the app's own code and the real model on a computer: the six wishes on four designs whose colors were not used so far. The 24 replies go into the tests (`RealRemixReplies.kt`, new). `docs/sample-prompts.md` and `prompts.md` get the final wording
- [x] Fix (review): on see-through templates a remix left text unreadable over the circle (AC-11)
- [x] Fix (review): "like outer space" and "pastel with round corners" lost their colors
- [x] Fix (review): "font: monospace" and "sans-serif" were ignored
- [x] Fix (review): "tighter" made a design with a small space wider

### Pull request 2: Remix in Customize, `milestone-10/3b-remix-panel`

- [x] 4. `DetailContract.kt`, `DetailViewModel.kt`, `DetailEntry.kt`, `build.gradle.kts` of Detail, which may now use `:domain:generation` and `:feature:settings:api`
- [x] 5. `component/remix/RemixPanel.kt` and `VersionRow.kt` (new), `DetailScreen.kt`, `DetailTopBar.kt`, `ShuffleButton.kt`, `KeepChangesDialog.kt`, `PickButton` with `enabled`, the keyboard code of `ColorPicker.kt` in a file of its own, `strings.xml`, `DetailPreview.kt`
- [x] 6. `DetailRulesTest.kt`: in Detail only Customize names generation, and only `RemixDesign`, its types, `FailureReason` and `ModelRepository`, with a planted fault
- [x] 7. Pictures on Android, then on iOS on the Mac
- [x] 8. The line of `:feature:detail` in `docs/project-overview.md`, and the status in `parts.md`
- [x] Fix (review): on low screens and with large text, Cancel was out of view while the model worked
- [x] Fix (testing): two tests stayed green without the code they check
- [x] Fix (by hand): a late tap on Cancel started another remix, the new version was out of view after a typed wish, and a screen reader got its name twice

## Test cases

| ID | Covers | Level | Given, when, then | Test file |
|---|---|---|---|---|
| T-1 | AC-9 | Repository | A remix, then a remix of it: both have the first version as parent, `observeVersions` of each of the three gives all three in order with their wishes. A new repository on the same database gives the same | `RoomDesignRepositoryTest` |
| T-2 | AC-10 | Repository | A remix is not in Feed, History or Library. After Save it is in Library only | `RoomDesignRepositoryTest` |
| T-3 | AC-9 | Repository | With changes by hand both are stored, or neither when writing fails. After 30 days an unsaved remix is gone, a saved one stays and so does its first version | `RoomDesignRepositoryTest` |
| T-4 | AC-8 | Unit | Each of the 72 older real replies on a design with blocks and on a template: texts, order, looks, name and every locked value stay | `RemixReplyTest` |
| T-5 | AC-11 | Unit | 1,000 random replies with random locks, solid and see-through panels: texts 4.5:1 and buttons 1.9:1, or the colors of before | `RemixTokensTest` |
| T-6 | Reading | Unit | Limits, single colors, a half last line, an unknown font, a wish for a shape only | `RemixReplyTest` |
| T-7 | AC-14 | Unit | Same values, nothing readable, all locked, an error, a cancel: no version is stored. All locked: the engine gets no request | `RemixDesignTest` |
| T-8 | AC-12 | Unit, real replies | 24 replies of the new wording: 20 or more go where the wish says | `RemixWishesTest` |
| T-9 | AC-14 | Unit | No model or a small one: the panel says so, and the button opens AI models. A Gemma model that gets ready changes it | `DetailViewModelTest` |
| T-10 | AC-9 | Unit | Remix shows the new version and empties the field. A tap on "Original" shows it, locks stay, Save keeps the shown one | `DetailViewModelTest` |
| T-11 | Changes | Unit | Another version with changes by hand: Save as new, Discard and Stay. The same with Back, as before | `DetailViewModelTest` |
| T-12 | Working | Unit | While Gemma works nothing changes the design, a second wish is ignored. Cancel gives the panel back at once. Each error has its text, and the words stay | `DetailViewModelTest` |
| T-13 | Panel | UI | "Send" and the button start the typed wish, at most 100 characters. Dimmed controls are disabled for the screen reader, a version reads its place | `DetailScreenTest` |
| T-14 | Look | Pictures, both platforms | The states of the three boards, light and dark, and 360 dp, landscape with keyboard, a pane, 200% font | `DetailScreenScreenshotTest`, `DetailSizesScreenshotTest` |
| T-15 | The whole way | Emulator with Gemma, and the simulator, by hand | Calmer, a typed wish, Original, Save, close the app, open it: the row is there | By hand |

## Decisions

1. **Changes by hand become a version too, "By hand".** The milestone's plan only says that a remix starts from what the user sees. Without this, a tap on "Original" would drop what they did by hand.
2. **Detail may use the model now.** Two architecture rules forbid that today, because nothing in Customize needed it. The new rule is narrow: changes by hand, Shuffle, the reel and the prompt still never call it.
3. **A remix without readable colors keeps the old ones,** instead of breaking a lock.
4. **100 tokens instead of 90,** because one of 128 replies was cut at 90. The longest then takes 4.5 s (calculated).
5. **The versions show the top of a screen,** as the cells of Feed do, so that they stay readable.

## Needs approval

The changed architecture rule (decision 2). No new library, no change of the tables, no network.

## Risks

**This is safe because** a remix is stored as a saved copy is today, and every screen already reads such designs. T-2 checks that it stays out of Feed and History.

- **"Lighter" on a light design and "Bolder" on a strong one** sometimes change little. All three misses of the trial were of this kind.
- **Gemma 4 E4B and the speed on a phone** are not tried. Speed comes at the end of part 5.
- **Issue 421 changes the Prompt panel in Customize at the same time.** Pull request 2 takes its changes in before it is merged. Whoever merges second records the pictures again.

## Checks

Pull request 1, 2027-01-01:
- [x] Review: four problems, all fixed (4e2c5ef)
- [x] Testing: ready on both platforms (4e2c5ef). That the versions are still there after the app was closed is tried by hand in T-15
- [x] Security testing: ready, no problem (dc3c799)

Pull request 2, 2027-01-01:
- [x] Review: one problem, fixed. Accepted: a Cancel in the few milliseconds after a version is stored leaves it in the row
- [x] Testing: ready on both platforms, also by hand with the real model (T-15)
- [x] Security testing: ready, no problem

# Milestone 9, part 1: the reel, plan

Status: Done

A tap on a design opens it in full screen, a swipe up or down shows the next or previous one of the same list, and today's controls open only from "Customize". Three pull requests. Pictures: `reel-flow.png`, `reel-states.png` and `reel-wide.png`, drawn by the app's own code with today's templates.

## Criteria

AC-14 to AC-17 of `requirements.md`. AC-18 (smooth on the vivo) is measured at the end of part 4.

## Approach

- **The key is the owner of the place.** `ReelNavKey` holds the shown design, its list, and whether the last page after it shows. Each swipe replaces the key, but the screen keeps its ViewModel, because the name of the entry comes from the list alone. So a turn, a fold, an app kill, the mark in the grid and the way back all read one value.
- **The list is a list of ids,** read once from the same queries as the grids. Each page reads its own design. Paging lost, because it drops and loads pages during a swipe.
- **Prompt is a sheet with its own key,** like "Add to collection". Customize is `DetailNavKey` as today, on top of the reel.
- **Tried with the real app code** on 31 December 2026 (thrown away again): the ViewModel survives the changed key and a turn, and a tap in the grid closes Customize. In two panes, today's Back in Customize would close the app, so the pane scenes need the change below.

## Signatures

```kotlin
// :core:model. ComponentType moves here unchanged
@Serializable sealed interface DesignList {
    data class Feed(val type: ComponentType?) : DesignList
    data class Saved(val tag: String?) : DesignList
    data class InCollection(val id: CollectionId) : DesignList
    data object History : DesignList
    data object OnlyThisOne : DesignList
}

// :domain:design
interface DesignRepository { /* and */ fun observeFeedIds(type: ComponentType?): Flow<List<DesignId>>; fun observeHistoryIds(): Flow<List<DesignId>> }
class ObserveIdsOfList(designs: DesignRepository, collections: CollectionRepository) { operator fun invoke(list: DesignList): Flow<List<DesignId>> }

// :feature:detail:api
@Serializable data class ReelNavKey(val designId: DesignId, val list: DesignList, val isOnLastPage: Boolean = false) : NavKey
@Serializable data class PromptNavKey(val designId: DesignId) : NavKey

// :core:navigation, Navigator
fun showDetail(key: NavKey)              // changed: with a key of this class below, drops what is above it and replaces it
fun changeKey(from: NavKey, to: NavKey)  // replaces exactly this key on any stack, and leaves what is above it
fun lastKeyAbove(key: NavKey): NavKey?   // the key above, or the one that Back just closed

// :core:render
fun DesignFrame(/* as today, */ largestScale: Float = 1f)
fun reelPageSize(type: ComponentType): DpSize      // 360 x 450 dp, small controls 280 x 350 dp
fun Recipe.textColorOnBackground(): Color          // "text" if it has 4.5:1 on "bg", else black or white

// :core:ui
fun DesignGrid(/* as today, */ designToShow: DesignId?)
fun PagedDesignGrid(/* as today, */ designToShow: DesignId?, ids: List<DesignId>)

// :core:designsystem
val LocalOnStatusBarColor: ProvidableCompositionLocal<(Color?) -> Unit>

// :feature:detail:impl, reel/
data class ReelUiState(val ids: List<DesignId>, val shown: Int, val designs: Map<DesignId, ReelDesign?>)
sealed interface ReelIntent { Open(id), Show(page, from), ToggleSave, ShowPrompt, Customize, Left, GoBack }
sealed interface ReelEffect { KeepPlace(id, isOnLastPage), Navigate(key), ShowSaveFailure, GoBack, LeaveMissingDesign }

// :feature:feed:api, third pull request
interface LastPageOfFeed {
    @Composable fun LoadByItself(list: DesignList.Feed, designsLeft: Int)   // draws nothing, asks for the next page near the end
    @Composable fun Content(list: DesignList.Feed, pageActions: List<CustomAccessibilityAction>)   // the actions go onto the title
}
```

## Behavior

**The list**

- New designs go to the end, also those of a new day. Nothing moves, and nothing leaves until the reel closes, not even after "Unsave".
- If the opened design isn't in its list any more, such as after an app kill and a new day, it comes first. If it is deleted, the reel closes as Detail does today. A deleted design in the middle shows today's "not found" page.
- The designs of two pages before and after are read ahead.
- The order comes from the queries of the grids, so a type or tag that was picked counts too.

**The page**

- The design is as wide as the page, at most 1.5 times its size, and never higher than the room between status bar and bar. It ignores the font size of the phone, as in Feed.
- One design for each swipe, however fast. The mouse wheel, the arrow keys and Page Up and Down move one too. The screen reader reads the page as one thing and has "Next design" and "Previous design".
- Parts of a design can be pressed. A drag that starts on one moves the page.
- **Status bar:** its icons get light or dark with the shown design, and return when the reel closes. In two panes they stay. The reel only reports the color, and the start files of both apps apply it, because only they may use platform code for this.
- **Save** works as in Feed. In a collection it asks first with `RemoveFromSavedDialog`.
- **Seen:** the pages that came to rest are marked once, when the reel is left, and only in Feed. Elsewhere it would change the order of History.

**Back**

- From the reel to the grid: the grid scrolls to the design shown last, unless it is visible already. It scrolls once for each design, so a later turn doesn't move it again. A design far away works too, because its place comes from the ids.
- From Customize to the same page of the reel, in one pane and in two. In two panes, Back in the reel does what it does in Detail today. Customize now shows its Back button there too.
- **With changes, Back asks "Keep your changes?"** with "Save as new" and "Discard". A tap beside it stays in Customize. Today the changes are lost without a question. If saving fails, Customize stays open with today's message.

**Two panes**

- The mark follows the swipe, and the grid scrolls along. The first design opens by itself, as today, now in the reel.
- A tap in the grid while Customize is open closes it and shows that design. Changes are lost, as today: the tap is a clear choice for another design, and a question there would need a second owner of the back stack.

**Create** opens the reel with only this design. If Customize is open there, a finished design doesn't take its place, as today.

**The last page** comes with the third pull request and only after Feed. New designs start by themselves before the end, as in Feed, so the page shows progress and Cancel, or the reason why it stopped with the buttons of Feed. Without a model it shows Quick mix. The first new design takes its place. Other lists simply end.

## Work with "Load more by itself"

The developer asked on 31 December 2026 that Feed loads more without a tap. The thread "Load more designs automatically in Feed" plans that and builds the one owner, `LoadMore` in `:domain:generation`. Agreed with it: the third pull request here comes after that one, adds only the page, and calls the owner's `startByItself(type)` when fewer than its limit of designs are left. All rules about starting and stopping stay in the owner. The first two pull requests don't depend on it.

The developer wants the same in the reel (31 December 2026). So the third pull request also changes "A swipe alone never makes designs" in `requirements.md`, `plan.md` and `design.md`.

## Steps

Check for each step: the tests of the changed module, on Android here and compiled for iOS. At the end of each pull request: `spotlessApply`, `:architecture-tests:test`, `koverVerify` and `updateKotlinAbi`.

### Pull request 1: the list of a design (hidden)

- [x] 1. `ComponentType` to `:core:model`, imports in about 65 files.
- [x] 2. `DesignList`, the two id queries in `DesignDao` and `RoomDesignRepository`, `ObserveIdsOfList` (AC-15).

### Pull request 2: the reel

- [x] 3. `Navigator`, `PaneScenes.kt` (Back takes only Customize from the stack), both keys in `paneMetadata`, `isSheet()`, `showsNavigation`, `NavKeys.ios.kt` and the graph tests.
- [x] 4. `:core:render`: larger scale, page size, text color. `MotifIcons.Prompt`.
- [x] 5. `feature/detail/impl/reel/`: contract, ViewModel, screen, bar, preview. `ReelEntry.kt` (AC-14 to AC-16).
- [x] 6. `feature/detail/impl/prompt/`: the sheet with prompt and Copy.
- [x] 7. Grids scroll to the design shown last. Feed, Saved, collections, History and Create open the reel (AC-15).
- [x] 8. The question in Customize (AC-17). Status bar icons on Android and iOS, looked at on the iOS simulator on 31 December 2026.
- [x] 9. Pictures on Android and iOS, the iOS ones recorded on 31 December 2026. `design.md`, `plan.md` and AC-17 lose "as today" where today doesn't ask.

### Pull request 3: the last page, after the owner of Load more is merged

- [x] 10. `LastPageOfFeed` in `:feature:feed:api`, built in `:feature:feed:impl` from the footer of Feed. The reel shows it as its last page.

## Test cases

| ID | Covers | Level | Given, when, then | Test file |
|---|---|---|---|---|
| T-1 | AC-15 | Unit | Each kind of list, with a tag or type picked: ids in the order of its grid | `ObserveIdsOfListTest` |
| T-2 | AC-15 | Room | Feed with hidden, old and other types, History: the ids equal the pages of the grid | `RoomDesignRepositoryTest` |
| T-3 | AC-14, 15 | Unit | Open the third of five: it shows, with the second before and the fourth after it | `ReelViewModelTest` |
| T-4 | AC-15 | Unit | A design arrives, one is unsaved, one is hidden: the shown page stays, the new one is last | `ReelViewModelTest` |
| T-5 | AC-15 | Unit | Opened design not in the list, and deleted: comes first, and closes the reel | `ReelViewModelTest` |
| T-6 | AC-15 | Unit | A swipe changes the key, an open from outside jumps, the same design does nothing | `ReelViewModelTest` |
| T-7 | F23 | Unit | Save, unsave, failed write, design in collections: as in Feed, with the question | `ReelViewModelTest` |
| T-8 | F23 | Unit | Three pages seen in Feed: marked once on leaving. In Saved: none | `ReelViewModelTest` |
| T-9 | AC-14 | UI | The reel shows Back, Save, Prompt and Customize, and no control for changing | `ReelScreenTest` |
| T-10 | AC-15 | UI | A hard fling, a wheel step, Page Down, the arrow keys and the action "Next design": exactly one page each | `ReelScreenTest` |
| T-11 | AC-16 | UI | A drag that starts on a button of the design moves the page, a tap presses it. The design fits at 412 x 915, 915 x 412, 360 x 640 and 600 x 800 dp | `ReelScreenTest` |
| T-12 | AC-17 | UI | Customize, then Back: the same page, on one pane and two. Back again: the grid, or the app closes | `PaneScenesTest` |
| T-13 | AC-17 | UI | Back with changes asks. "Save as new", "Discard", a tap beside it and a failed save do what they say. Without changes: no question | `DetailScreenTest`, `DetailViewModelTest` |
| T-14 | AC-17 | UI | Two panes, Customize open, tap on another design: the reel shows it | `PaneScenesTest` |
| T-15 | F23 | UI | Back after 150 swipes: the grid shows that design. Already visible: the grid stays. After a turn: it stays where the user scrolled | `PagedDesignGridTest`, `DesignGridTest` |
| T-16 | F23 | UI | Two panes: a swipe moves the mark, and the grid scrolls along | `DesignGridTest` |
| T-17 | F23 | Unit, UI | The keys survive the saved state on both platforms, and the same design shows after a restart | `NavKeysTest`, `PaneScenesTest` |
| T-18 | F23 | Unit | 100 random recipes for each template: the bar has at least 4.5:1 | `RecipeTokensTest` |
| T-19 | F23 | UI | Light and dark design, then Back: the icons of the status bar follow and return | `MainActivityTest` |
| T-20 | F23 | Unit | `showDetail`, `changeKey` and `lastKeyAbove`, also after another tab and Settings | `NavigatorTest` |
| T-21 | F23 | Pictures | Card, button, saved, 200% font, turned, two panes, prompt sheet, question, not found. Light, and dark where the app's colors show | `ReelScreenshotTest`, `PromptScreenshotTest`, `DetailScreenScreenshotTest` |
| T-22 | F23 | Unit, UI, pictures | Last page: running, stopped, no model, first design ready, not after Saved | `LastPageViewModelTest`, `ReelViewModelTest`, `ReelScreenTest`, `LastPageScreenshotTest`, `LoadMoreTest` (`:shared`) |

## Decisions

1. **Back in Customize asks only when something changed.** The approved picture says that it asks. Today's app doesn't.
2. **A tap in the grid of a tablet doesn't ask.** See "Two panes".
3. **At most 1.5 times larger.** Without a limit, a button on a tablet would fill the pane.
4. **The bar shows Save, Prompt and Customize only.** "Add to collection" stays in the grid and in Customize, "Not for me" in the grid.
5. **Small controls get larger only in the reel.** Feed follows in part 3.
6. **`DesignList.Saved` holds the picked tag.** It is one of our fixed words, never a text of the user.

## Needs approval

- The question in decision 1: approved on 31 December 2026.
- `:feature:feed:api` gets Compose for one interface, in the third pull request.
- No new library, no change of the database, no network, no test on the vivo.

## Risks

- **What makes this safe:** one screen is added, and Detail, the grids and the database keep their behavior. T-12 proves the one changed rule for Back.
- **Status bar on iPhone:** Compose has no way for it that isn't deprecated. The way to try is the mode of the window, with Motif's own mode kept on its view. If that doesn't work on the simulator, the icons follow the app's mode as today, and the pull request says so.
- **Two live designs with blur during a swipe.** Feed draws more of them today. AC-18 checks it on the vivo in part 4.
- **The other thread changes Feed at the same time.** This part touches only its entry, the ids in its state and one parameter of the grid.

## Checks

- [x] Review (navigation and shared grids)
- [x] Testing
- [x] Security testing

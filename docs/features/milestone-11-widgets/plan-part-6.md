# Milestone 11, part 6: design of the day, plan

Status: Approved on 2 January 2027

Issue #447. A button in Library opens a sheet, and the sheet adds a widget that shows another of the newest 7 saved designs each day, on Android and iPhone. One pull request: `milestone-11/6-design-of-the-day`.

## Criteria

AC-12 of `plan.md`.

## Approach

- **A second type of copy, not an eighth kind.** `DesignOfTheDay` holds up to 7 designs and its first day. It and `HomeWidget` are both a `WidgetCopy`. Create, Feed and the model never hear of it.
- **One page for each design,** with its number as the page key. Seven pages are enough for 400 days, and the code that changes the day stays as it is.
- **One copy for the whole app.** While Motif is open, the copy follows Saved, and `KeepWidgetsRight` draws what is missing and deletes what is left over.
- **"Save a design first" is a drawn page too,** so the home screen has no special case.

What lost:

- A new `WidgetKind`: the model's prompt, the chooser in Create and the ready-made widgets would each have to leave it out.
- The day's number modulo the number of designs: each save moves all turns.

**Tried** on 2 January 2027 in a copy of the project, on the computer and on a simulator with iOS 27.3 (release build). Code and results: `evidence/part-6/trial/`.

| Question | Answer |
|---|---|
| Is it another design each day? | With 2 to 7 designs never the same on two following days, in 402 days. With 1 always the same |
| And while designs are saved and removed? | 2,000 random runs, 242,000 days, 160,397 changes: never twice in a row, never blank, always the newest 7. The modulo rule showed today's design again tomorrow after 68,814 of 80,757 saves |
| How long is the main thread busy on iPhone? | 21 pictures: 143 to 243 ms in 22 pieces, the longest 13 to 48 ms. All drawn after 0.6 s. Slowest of 288 ready-made designs: 73 ms |
| How big are the files? | iPhone: 0.9 MB for seven designs, at most 2.5 MB with seven of the largest. Android, three sizes: 1.2 MB, at most 3.5 MB |
| An eighth design is saved | Stored after 64 ms, 3 pictures drawn in 37 ms. Today's design stays, the oldest one's pictures are gone |
| Today's design is removed | Stored after 11 ms, the next one shows at once |
| All are removed | "Save a design first" |
| Does the day change while Motif is closed? | Twice at midnight, 2 s later at most. The last design was followed by the first |
| Does the Swift code need a change for pages that repeat? | No |
| Do the architecture tests pass? | 197 of 202. The other five fail because of trial code |

## Signatures

```kotlin
// :domain:widget, new
sealed interface WidgetCopy { val id: HomeWidgetId; val title: String }      // HomeWidget is one, otherwise unchanged
data class DayDesign(val id: DesignId, val recipe: Recipe)
data class DesignOfTheDay(override val id: HomeWidgetId, val designs: List<DayDesign>, val firstDay: LocalDate) : WidgetCopy   // title: "Design of the day"

const val MAX_DESIGNS_OF_THE_DAY = 7
fun DesignOfTheDay.designOn(day: LocalDate): DayDesign?                       // null without a design
fun DesignOfTheDay.withNewest(newest: List<DayDesign>, today: LocalDate): DesignOfTheDay
fun WidgetCopy.recipeOn(day: LocalDate): Recipe?
fun WidgetCopy.canHavePage(key: PageKey): Boolean

class ObserveDesignsOfTheDay(designRepository, templateRepository) { operator fun invoke(): Flow<List<DayDesign>> }
class FollowSavedDesigns(observeDesignsOfTheDay, repository, keepWidgetsRight, today) {
    suspend operator fun invoke()
    suspend fun catchUp()
    suspend fun forgetDesigns()                                               // for "Start fresh"
}

// :domain:widget, changed
interface HomeWidgetRepository {
    suspend fun makeDesignOfTheDayReady(designs: List<DayDesign>, firstDay: LocalDate): DesignOfTheDay?  // the same copy again, if there is one
    suspend fun changeDesigns(widget: DesignOfTheDay): Boolean                // false when the copy is gone or can't be written
    suspend fun widgets(): List<WidgetCopy>
}
class AddWidget { suspend fun addDesignOfTheDay(designs: List<DayDesign>): AddWidgetResult }
// HomeWidget becomes WidgetCopy in HomeScreen.askToAdd, WidgetPainter, WidgetAtPlace.Found, KeepWidgetsRight, pageKeyOn, daysToDrawAhead

// :core:render
@Composable fun DesignOfTheDayPage(recipe: Recipe, area: WidgetArea, modifier: Modifier = Modifier)
// :feature:widget:api
@Serializable data object DesignOfTheDayNavKey : NavKey
// :feature:widget:impl
@Composable internal fun WidgetCopyPage(widget: WidgetCopy, area: WidgetArea, day: LocalDate, liveTexts: LiveTexts?, names: DayNames)
internal data class DesignOfTheDayUiState(val designs: List<DayDesign>? = null, val isByHand: Boolean = false, val isAdding: Boolean = false)
@Composable internal expect fun byHandTexts(designTitle: String, showsSavedDesigns: Boolean = false): ByHandTexts
// :feature:library:impl
LibraryUiState.showsDesignOfTheDay, LibraryIntent.OpenDesignOfTheDay, LibraryScaffold(actions: @Composable RowScope.() -> Unit = {})
```

`widget.json` of the new type: `{"version", "firstDay", "designs": [{"id", "recipe"}]}`. A file without `designs` is read as before, so widgets on the home screen stay.

## Behavior

**Which design on which day:** the list starts on `firstDay` with the newest design and goes on to older ones, one each day, then starts over.

| What happens | The widget |
|---|---|
| A design is saved | Shows it tomorrow. Today's stays. With seven, the oldest leaves, and if that is today's, the new one shows at once |
| Another design is removed from Saved | Leaves it out. An older one that moves up comes after the others, and yesterday's design last, so it shows again only when no other is left |
| Today's design is removed | Shows the next one at once |
| All are removed | "Save a design first". The next saved design shows at once |
| One design is saved | Shows it each day |
| "Not for me" | No change, a saved design can't get it |
| "Start over" | No change, it keeps Saved |
| "Start fresh" | "Save a design first" |
| A saved widget design | Isn't among the seven |

**Noticing it:** `FollowSavedDesigns` runs while Motif is open, which is the only time designs are saved. `catchUp()` also runs each time Motif is opened, so a write that failed is tried again, and after the sheet has added the widget. It compares numbers only, because a saved recipe never changes. Before `KeepWidgetsRight` deletes old pictures it reads the copy again, so a run that is still drawing keeps the picture of a design saved meanwhile. What isn't drawn when Motif stops is drawn at its next opening, on Android also by the hourly update.

**Motif closed for weeks:** Android has all pages, so nothing runs out. The iPhone has a list of 400 days, then "Open Motif once".

**Look:** 2 x 2 shows the top of a screen as Library does, 4 x 2 the same with the name beside it, 4 x 4 the whole design. Components are always whole.

**Library:** the button is in "Saved", also without a saved design, and hidden on a phone that has no widgets.

**The sheet** shows the newest design in 4 x 2, the seven in a row, and "Add to home screen", or "Save a design first" in place of the button. When Android asks, the sheet closes. On iPhone, and when the home screen can't ask, it shows the three steps. Closing it doesn't stop the drawing (`drawingScope` as in `AddWidgetViewModel`). When a home screen refuses without a word, `askToAdd` answers "only by hand" as since part 3, and the steps open by themselves.

**Several of them** show the same design. "Edit Widget" has one row for it: "Design of the day", below it "Your saved designs". A new iPhone widget with nothing picked shows the copy with the highest number. That is this one, unless another widget was made ready after its first time. Then the user picks it, as step three says.

**Android:** alarm, hourly update, restart and tap stay as they are. When a phone deletes the alarm, the hourly update brings the new day. TalkBack reads "Design of the day, Fair Share", new each day.

**Outside the encrypted database** lie, for up to seven designs, the recipe (title, texts, look, tags), its pictures and the sentence with its title, but not the typed request. Folder and backup are as before. A removed design leaves with the change itself: `changeDesigns` deletes the list of days, then its pictures, then writes the copy. When that stops in the middle, the next catch-up does the rest. A picture or list that comes late isn't stored. "Start fresh" empties the copy before it deletes the database. iOS keeps only "Design of the day" as the picked title.

**Earlier points that stay open,** because this part doesn't touch them: copies of other widgets stay until ten newer ones exist, a month needs up to 15 MB, and a widget whose setting can't be read counts as "nothing picked".

## Steps

All for AC-12. Check of each step: the tests of the changed modules. After step 1, `:data:widget` compiles again with step 3 and `:feature:widget:impl` with step 5. At the end as in part 4, and `verifyRoborazziDebug`.

- [x] 1. `:domain:widget`, types: `model/WidgetCopy.kt` and `rule/DesignsOfTheDay.kt` (new), `model/HomeWidget.kt`, `HomeScreen.kt`, `WidgetPainter.kt`, `repository/HomeWidgetRepository.kt`, `repository/WidgetAtPlace.kt`, `rule/PageKey.kt`, `rule/PagesToDraw.kt`, `usecase/KeepWidgetsRight.kt`. The three fakes in `core/testing`
- [x] 2. `:domain:widget`, use cases: `ObserveDesignsOfTheDay.kt`, `FollowSavedDesigns.kt` (new), `AddWidget.kt`, `di/WidgetDomainModule.kt`
- [x] 3. `:data:widget`: `mapper/WidgetJson.kt`, `repository/FileHomeWidgetRepository.kt`. When an old copy is made ready again, `nextId` must not go back, or a number that an iPhone widget was set to is given away twice
- [x] 4. `:core:render`: `DesignOfTheDayPage.kt` (new, beside `DesignPreview.kt`, because `widget/` is full). In `DesignPreview.kt` `TopOfScreen` and `pageSize` become `internal`
- [x] 5. `:feature:widget:impl`, home screens: `homescreen/WidgetCopyPage.kt` (new, with the page "Save a design first"). Android: `OffScreenPainter`, `AndroidHomeScreen`, `WidgetViews`, `WidgetDescription`, `res/values/strings.xml`. iOS: `IosWidgetPainter`, `IosHomeScreen`. Without a design the two colors are those of "Make a widget in Motif". Swift: one line each in `MotifShared/Design.swift` and `MotifWidget/MotifWidget.swift`
- [x] 6. The sheet: `DesignOfTheDayNavKey.kt` in `api`, then `updateKotlinAbi`. In `impl` `designoftheday/` (contract, ViewModel, screen, preview), `navigation/DesignOfTheDayEntry.kt`, `component/` with `ByHandSteps.kt`, `WidgetSheet.kt` and `WideWidgetCard.kt` (new, moved out of `addwidget/AddWidgetScreen.kt`) and `ByHandTexts.kt` for each platform (moved from `addwidget/`), `di/WidgetFeatureModule.kt`, `strings.xml`. In `:shared` `MotifApp.kt`, `SheetScenes.kt`, `NavKeys.ios.kt`
- [x] 7. Library: `build.gradle.kts` (`:domain:widget` and `:feature:widget:api`), `component/LibraryScaffold.kt`, `saved/` (contract, ViewModel, screen, preview), `strings.xml`
- [x] 8. `:shared`: `start/MainViewModel.kt`, `SharedModules.kt`. `FollowSavedDesigns` starts once and isn't stopped by `leaveApp`
- [x] 9. Docs that would be wrong: the row of the sheet in `CLAUDE.md`, the status in `parts.md`, "its own kind and key" in `plan.md`, and in `design.md` the two texts by hand and "The design was deleted"

**Part 5 also changes** `WidgetJson.kt`, `PageKey.kt`, `IosHomeScreen`, `WidgetDescription`, `WidgetDomainModule.kt`, `strings.xml`, `MotifWidget.swift` and maybe `MainViewModel.kt`. The changes here only add a case or widen a type.

## Test cases

| ID | Level | Given, when, then | File |
|---|---|---|---|
| T-1 | Unit | 0 to 7 designs over 400 days: none, always the same, or never the same twice in a row. After the last comes the first | `DesignsOfTheDayTest` (new) |
| T-2 | Unit | Each row of the table under "Behavior". Yesterday's design never comes back today, unless it is the only one left | the same |
| T-3 | Unit | At most 7 pages for 400 days, one without a design. The keys of other widgets are as before | `PageKeyTest`, `PagesToDrawTest` |
| T-4 | Unit | Stored and read again. Made ready twice: one copy, and the next widget gets a new number. A copy that is gone isn't written. Old files are read | `FileHomeWidgetRepositoryTest` |
| T-5 | Unit | Newest 7 without widgets. Asked, by hand (also after a silent refusal), failed | `ObserveDesignsOfTheDayTest` (new), `AddWidgetTest` |
| T-6 | Unit | A save draws only the new design, a removal shows the next, no copy does nothing. After an empty list a design with an old number is drawn anew | `FollowSavedDesignsTest` (new) |
| T-7 | Unit | The sheet with and without designs, by hand, failed, closed while drawing. The button opens it, and is hidden without widgets. Following starts only with an open database | `DesignOfTheDayViewModelTest` (new), `LibraryViewModelTest`, `MainViewModelTest` |
| T-8 | Unit | Page, colors and sentence of today and tomorrow, and without a design | `WidgetViewsTest`, `AndroidHomeScreenTest`, `IosHomeScreenTest` |
| T-9 | Pictures, both platforms | A screen and a component in three sizes, and without a design. The sheet light, dark, at 200%, empty, by hand. Library with the button | `DesignOfTheDayScreenshotTest`, `DesignOfTheDaySheetScreenshotTest` (new), `LibraryScreenScreenshotTest` |
| T-10 | Unit | The new key is saved and restored, and its screen is built | `NavKeysTest`, `MotifGraphTest`, `IosGraphTest` |
| T-11 | By hand | Android emulator and own iOS simulator: add it in three sizes, close Motif, change the day twice by the time zone, save one, remove today's, remove all, read its sentence | |

On the emulator, once: `frame_times.py feed` right after a save, because up to three pictures are then drawn during the scroll.

## Decisions

Approved: the first option of each. Pictures: `evidence/part-6/plan/`.

1. **A screen in 2 x 2 and 4 x 2** (picture 3, A): its top, as in Library. Cost: the lower half is missing. Or the whole screen, too small to read. Or a small page on a colored ground, smaller still.
2. **A new design shows tomorrow.** Cost: who saves each day sees mostly new ones. Or at once: then the widget changes with each save.
3. **A removed design leaves the widget, and with none left it says "Save a design first".** Cost: differs from `design.md`, where a widget stays when its design is deleted. That still holds for all other widgets. Or the last design stays.
4. **Saved widgets aren't among the seven,** because a picture of a clock would show a wrong time. Cost: who saved only widgets sees "Save a design first".
5. **One copy for the app.** Cost: on iPhone it has to be picked when another widget was made ready after it. Or a new copy each time: several rows with the same name, and each needs its own pictures.
6. **Locked iPhone:** the widget can be hidden, like countdown and quote. Cost: an empty widget in StandBy, if the owner set it so. Or always visible.
7. **The text above the three steps** ends with "and the widget then shows your saved designs." Cost: two more texts. Or "this design", which is wrong here.
8. **Up to seven saved designs lie outside the encrypted database,** in the app's private folder, on iPhone in the folder shared with the widget: title, texts, look and pictures. The same was approved for one widget at a time. Cost: less protected than Saved. There is no other way, because the home screen can't open the database.

**New texts:** "Design of the day" (button and sheet), "Your home screen shows another of your saved designs each day." and "Save a design first" (both from `design.md`), the two texts of decision 7, "Design of the day, Fair Share" for TalkBack and VoiceOver, and "Your saved designs" in "Edit Widget".

## Risks

- **Motif is left within a second after a save:** tomorrow's picture may be missing. Then the iPhone shows "Open Motif once" tomorrow.
- **Scrolling while pictures are drawn** may drop frames. The times above are from a simulator.
- **Android was only drawn on the computer.** T-11 is the first time on a home screen there.
- **Ten newer widgets on iPhone** push the copy out if no widget was set to it, as with all others.

**Only a real iPhone can show:** StandBy and the locked screen, dropped frames, and iOS's own limits over many days.

## Checks

- [x] Review: eight problems, five fixed. A second look found rare cases that stay, such as a write that fails (2 January 2027, 9610cad1)
- [x] Testing: T-1 to T-11 pass on both platforms, on an emulator and a simulator (2 January 2027, 9610cad1). Open: a real iPhone
- [x] Security testing: eight points, the two serious ones fixed (2 January 2027, 9610cad1)

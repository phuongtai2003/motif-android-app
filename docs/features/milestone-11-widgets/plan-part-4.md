# Milestone 11, part 4: widgets on the iPhone home screen, plan

Status: Approved on 2 January 2027

Issue #445. "Add to home screen" in the reel makes a design ready, and the Motif widget on the iPhone home screen shows it. Android does what it did before.

## Criteria

AC-5, and on iOS AC-6 to AC-9 of `plan.md`.

## Approach

- **A second target shows files.** `MotifWidget` is a WidgetKit extension in Swift, because WidgetKit has no other language. Kotlin writes pictures and a list of days, Swift shows the day that is due.
- **Motif and the extension share one folder,** the App Group `group.dev.taiphuong.motif`. Only `widgets/` lies there.
- **Motif draws while it is open,** with `ImageComposeScene` of Compose.
- **Clock, date and countdown are put together from small pictures:** each digit and each word once, with its exact distance to the next character.
- **A copy made ready counts as a place,** because iOS doesn't tell Motif which widget is which. So `KeepWidgetsRight`, the files and the cleaning stay shared.

What lost:

- Text by SwiftUI: narrower than in the design, and white with tinted icons.
- One picture for each minute: 1,440 pictures instead of 12.
- Kotlin in the extension: a second framework, and iOS stops an extension at 30 MB.
- The extension reports its size, and Motif draws for it: exact, but the first widget would wait until Motif is opened again.

**Tried** on 2 January 2027 with a copy of the project, on a simulator with iOS 27.3:

| Question | Answer |
|---|---|
| Does the second target build without a signing team? | Yes, simulator and release. The extension adds 0.3 MB. Both reach the shared folder, and an update of the app keeps it |
| Which thread can draw? | Only the main one. On another thread Compose crashed once, because all texts share one unguarded cache |
| How long is the main thread busy? | 2 to 23 ms for each picture (release) |
| How long until all is drawn? (debug) | Today 0.1 to 0.8 s. All days of a clock or date 3 s, of a month 7 s |
| How big are the files? | Clock and countdown 0.3 MB, date 0.6 MB, progress up to 11 MB, month up to 15 MB, depending on the design |
| Do the small pictures fit together? | At most 2 pixels off, at 3 pixels for each point |
| Is the clock right each minute? | Yes, 16 minutes on two clocks, 3 s after the change. At two of them both were late at 1 s |
| Does the day change? | Date, month and countdown within 1 s, in another time zone |
| When does iOS read the files again? | While Motif is in front, one widget at once. The others when Motif is left, else 90 s later |
| How much memory does the extension need? | 18 MB at most. The limit is about 30 MB |
| Does iOS ask `defaultResult()` for each new widget? | No, once for each build of the app. New widgets then got an old design |
| Does the picture in iOS's widget list follow a new design? | No, it stays until the next build |
| Dark, tinted and clear icons? | All colors stay |
| Does Android stay as it is? | Its 122 widget tests pass with the changed shared code |

## Signatures

```kotlin
// :domain:widget, changed
interface HomeScreen {
    val kinds: Set<WidgetKind>                            // was showsWidgets. iOS: clock and date, in pull request 2 all but weather
    suspend fun showUpdates()                             // new: iOS reads all files again. Android does nothing
    suspend fun cleanUp(repository: HomeWidgetRepository) // default calls keepOnly; iOS asks findPicked before taking the file lock
}
class WidgetPage(/* as before */, val pieces: List<TextPicture> = emptyList())   // Android has none
interface HomeWidgetRepository {
    suspend fun widgets(): List<HomeWidget>               // new, newest first. Without the lock, because keepOnly asks under it
    suspend fun saveDays(id: HomeWidgetId, days: WidgetDays): Boolean   // new
    suspend fun keepCopies(newest: Int, picked: Set<HomeWidgetId>)      // new: keeps newest, picked and unreadable copies even after a damaged home.json
}
// :domain:widget, new
class TextPicture(val name: LiveTextName, val text: String, val left: Float, val top: Float, val width: Float, val height: Float,
    val advance: Float, val advances: Map<String, Float>, val picture: ByteArray)   // advances: distance to each next character
class WidgetDay(val day: LocalDate, val page: PageKey, val texts: Map<LiveTextName, List<String>>, val sentence: String)
class WidgetDays(val areas: List<WidgetArea>, val background: Int, val textColor: Int, val days: List<WidgetDay>)

// :core:render, widget/pieces/ (new folder, because widget/ holds 12 files)
class TextPiece(val live: LiveText, val text: String, val isBetweenDigits: Boolean = false)   // true for the colon
@Composable fun TextPieces(recipe: Recipe, pieces: List<TextPiece>, onPlaced: (Int, PiecePlace) -> Unit)

// :feature:widget:api, iosMain (new). Swift implements it, because Kotlin can't call WidgetKit
interface PhoneWidgets {
    fun reload()
    fun findPicked(answer: (List<Long>?) -> Unit)         // the copies that widgets were set to. null: iOS didn't answer
}
// :feature:widget:impl
@Composable internal expect fun byHandTexts(designTitle: String): ByHandTexts   // title, body and three steps of each platform
// :shared, iosMain
fun startMotif(phoneWidgets: PhoneWidgets)
```

```swift
struct Design: AppEntity { let id: String; let title: String; let kind: String }   // id holds number and title
struct PickDesign: WidgetConfigurationIntent { @Parameter(title: "Design") var design: Design? }
```

## Behavior

**Making one ready**

1. A tap makes the copy and draws it once in 4 x 2, as on Android. `askToAdd` answers "only by hand".
2. The sheet "Ready for your home screen" opens. `KeepWidgetsRight` draws today's pictures in three sizes, then the days ahead, also when the sheet is closed. When Motif is left before the end, the rest follows at its next opening.
3. Whoever leaves Motif too early gets the missing days at the next opening.

**Reading again:** `KeepWidgetsRight` calls `showUpdates` once after today's pictures, and once more if it drew ahead.

**Which widget shows which design**

| Widget | Shows |
|---|---|
| New, nothing picked | The design made ready last, also after the next one is made ready |
| Picked in "Design" | This design when both number and title fit, also after newer ones |
| The picked copy is gone | "Make a widget in Motif", never another design |
| No design made ready yet | "Make a widget in Motif" |

The picker lists only copies that can be shown, newest first (from the same function that finds the newest one), with the title and the kind below it. A countdown shows its days and text there, such as “12 days until Japan”, because two countdowns can come from one design.

**What iOS gets**

| Widget | Entries | iOS is asked to come back | If it doesn't |
|---|---|---|---|
| Clock | 120, one for each minute | After one hour | After two hours the clock shows "––:––" |
| All others | 40, one for each day | At midnight | After 40 days "Open Motif once" |

- The last entry never has a time or day, so a widget never shows a wrong one.
- When no readable design is found, iOS is asked to come back after 15 minutes (not at midnight), so "Make a widget in Motif" doesn't stay after a restart before first unlock.
- Days start two days before today (for westward travel), then list 400 days ahead for clock, date, countdown and quote, and 40 for month and progress. `KeepWidgetsRight.deleteOldPages` keeps the two days before today for month and progress without drawing them.

**Drawing**

- **Three fixed areas:** 160 x 160, 338 x 160 and 338 x 354. Swift stretches them to the real size.
- **Threads:** the main thread draws one picture after the other, with 3 pixels for each point and font scale 1. Cutting, PNG and files run on other threads.
- **Set of pictures for each area:** the page without its changing texts, then the digits 0 to 9, ":" and "–" for a clock, 7 weekdays, 12 months and 10 digits for a date, 10 digits for a countdown. Month and progress are 40 whole pages, a quote has one for each line.
- **Place of a character:** the first starts at the left end that `liveText` reports, or the row is centered. Each next one follows after `advances`, so "11" is as narrow as the font wants.
- **Language:** `preferredLanguages.first()`. After a change the old words stay until Motif is opened.
- **12 or 24 hours** follow the phone, asked for in Swift. Not tried.

**Files**

```
home.json, 7/widget.json            as on Android
7/days.json                         areas, colors, and the page, texts and sentence of each day
7/338x160 vi-VN.png, .json          the page, the places of its texts and pieces
7/338x160 vi-VN/0.png, 1.png ...    its digits and words
```

- The `.json` is written last. `IosHomeScreen.update` writes `days.json` only once today's page exists in all three areas. Swift never reads `home.json`: it picks the highest-numbered folder with a readable `days.json`, so an undrawn copy never blanks existing widgets.
- **Real flush:** okio calls only `fflush` on iOS, which doesn't reach the storage. So iOS calls `NSFileHandle.synchronizeAndReturnError` before the rename.
- **Kept:** the ready copy, the newest ten, and each one that a widget was set to. iOS is asked for picked copies before taking the file lock with a 5-second limit; no answer deletes nothing. Cleaning up never deletes a picked copy (even after a damaged `home.json`) or a copy whose `widget.json` throws `IOException`: only copies that were read, are missing or are damaged may go.
- **Out of the backup:** `widgets/` gets `NSURLIsExcludedFromBackupKey` each time Motif opens it.
- **What lies there:** pictures, recipe and day of the copies, nothing else of Motif.

**Tap:** iOS opens Motif where it was. The widget has no address.

**Locked iPhone,** from Apple's documentation, not tried: widgets show in StandBy and in the Today view. Countdown and quote get `.privacySensitive()` on the whole content, so iOS hides them while the iPhone is locked, if its owner set it so; clock, date, month and progress do not. The files keep iOS's normal protection: readable after the first unlock.

**VoiceOver** reads one sentence for each widget, such as "Countdown, 12 days until Japan" and "Countdown, 1 day until Japan" (not "1 days", on iOS and Android).

## Steps

Check of each step: the tests of the changed modules. Each pull request ends with `spotlessApply`, `:architecture-tests:test`, `koverVerify`, `lint`, `scripts/run_ios.sh` and the release build without signing. `./gradlew check` doesn't build the second target.

### Pull request 1: `milestone-11/4a-iphone-clock`

All Motif widgets show the design made ready last.

- [x] 1. `:domain:widget`: `WidgetPage.kt` (pieces), `WidgetDays.kt` (new), `HomeScreen.kt`, `HomeWidgetRepository.kt`, `KeepWidgetsRight.kt` (`showUpdates`). The fakes in `core/testing`. `kinds` in `AndroidHomeScreen`, `ReelContract.kt` and `ReelViewModel.kt` (AC-8)
- [x] 2. `:data:widget`: pieces and `days.json` in `FileHomeWidgetRepository.kt` and `mapper/`, `FlushToStorage.kt` (`expect`, Android as before). `WidgetDataModule.ios.kt`: the shared folder, out of the backup (AC-9)
- [x] 3. `:core:render`: `widget/pieces/TextPieces.kt` (AC-6)
- [x] 4. `:feature:widget`, `iosMain`: `PhoneWidgets.kt` in `api`, `IosWidgetPainter`, `IosHomeScreen` with the days, `PhoneLanguage.ios.kt` in `impl`. Until then a date throws on iOS, because `language` is empty. `MotifApplication.ios.kt`, `IosGraphTest`. `SharedCodeRulesTest` lets `PhoneLanguage.ios.kt` use Foundation (AC-5, AC-7, AC-8)
- [x] 5. `addwidget/`: `ByHandTexts.kt` for each platform, `strings.xml`, and `AddWidgetViewModel` runs `KeepWidgetsRight` while the steps show (AC-5)
- [x] 6. `iosApp/`: target `MotifWidget` in the project (bundle `dev.taiphuong.motif.widget`, iOS 18, embedded in Motif, only extension API), `Motif.entitlements` for both, `MotifWidget/Info.plist`, `MotifWidget.swift` with entries, view and gallery text, `MotifApp.swift` with `PhoneWidgets`. Swift reads files with `FileManager.contents(atPath:)`, because `NetworkRulesTest` forbids `Data(contentsOf:)`. `IosProjectRulesTest` knows the second property list and allows only the App Group (AC-5 to AC-9)
- [x] 7. Pictures of the sheet on iOS. `plan.md`: the iOS row of the table. `conventions.md`, `ios.md`, `project-overview.md`: the lines about Swift and the folder of the widgets

### Pull request 2: `milestone-11/4b-iphone-edit-widget`

- [x] 8. `IosHomeScreen`: all kinds but weather, and the sentences for VoiceOver (AC-6, AC-8)
- [x] 9. `iosApp/MotifShared/` (`WidgetStorage.swift`, `Design.swift`) in both targets: `Design` (id holds number and title), its query, `PickDesign`. `iosApp/MotifWidget/` split into `WidgetEntries.swift` and `MotifWidget.swift`: `AppIntentConfiguration`, asks right after adding, 15-minute reload when missing. `findPicked` and the cleaning in `cleanUp()` / `keepCopies()` (AC-5, AC-9)
- [x] 10. `.privacySensitive()` for countdown and quote (AC-9)
- [x] 11. `strings.xml`: step three names the design. Pictures, `project-overview.md`, ticks

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-8 | Unit | `showUpdates` once after today, once more only when days were drawn ahead, also with 10 places | `KeepWidgetsRightTest` |
| T-2 | AC-9 | Unit | Pieces and days are stored and replaced. A page without its `.json` is missing, its pieces go with it. Newest first | `FileHomeWidgetRepositoryTest` |
| T-3 | AC-9 | Unit | The flushed file has its content. A failed flush keeps the old file | `FlushToStorageTest` (new, iOS) |
| T-4 | AC-6 | Unit | Clock, date and countdown put together from pieces beside the drawn widget: at most 2 pixels off, 3 pixels for each point | `IosWidgetPainterTest` (new, iOS) |
| T-5 | AC-8 | Unit | Days of each kind on 31 December and 29 February 2028. Countdown 1, 0, 0. Month ends after 40 days. Words in Vietnamese | `IosHomeScreenTest` (new, iOS) |
| T-6 | AC-5, AC-9 | Unit | 12 copies, one old one picked: 11 stay. No answer: all stay | the same |
| T-7 | AC-5 | Unit | The steps show: drawing starts. Reel: no button for a kind that the phone doesn't show | `AddWidgetViewModelTest`, `ReelViewModelTest` |
| T-8 | AC-5 | Pictures | By hand on iOS: light, dark, 200% | `AddWidgetSheetScreenshotTest` |
| T-9 | AC-5, AC-9 | Unit | Each new rule finds its planted fault | `IosProjectRulesTest`, `SharedCodeRulesTest` |
| T-10 | AC-5 to AC-9 | By hand | Own simulator, see below | |

**T-10,** pull request 1: a clock and a date in three sizes. Close Motif, read the clock each minute for an hour, and let one day change. Restart, install over the old version, delete the design, tap, and look again. The clock with 12 hours, and without entries. Pull request 2: the other four kinds, "Edit Widget", a copy that is gone, dark, tinted and clear icons, VoiceOver, memory with a large month.

## Decisions

Approved: the first option of each. Pictures: `evidence/part-4/plan/`.

1. **Clock without new entries:** "––:––" in the design's own digits. Cost: only VoiceOver says what to do. Or "Open Motif once" in place of the whole design, as month and progress do.
2. **A new widget** shows the design made ready last, and iOS asks for "Design" right after adding. Cost: without an answer the widget follows each newer design. Or iOS's own default: an old design in the trial.
3. **Kept copies:** the newest ten, and all that a widget was set to. Cost: the eleventh has to be made ready again. Or all: nothing is ever deleted, and a month needs up to 15 MB.
4. **Picture in iOS's widget list:** "Your widget from Motif" on Motif's green. Cost: no preview of the design. Or the design made ready last, but iOS keeps the first one it saw.
5. **Locked iPhone:** countdown and quote can be hidden. Or never: everybody near the phone can read them.
6. **Step three** in pull request 2: "Pick a size, tap “Add Widget” and choose “Red Gate”", with the title of the design. Cost: a changed text of `design.md`.
7. **Three small Android problems** from the approval of pull request 455 get their own pull request, because this one must leave Android as it is: a failed read of `home.json` shows "Make a widget in Motif", slow places can hold back others, the result of `put` is ignored.

**New texts:** "Shows a widget that you made in Motif." in iOS's list, "Design", "Pick a widget that you made in Motif.", "Countdown widget" and the like in the list of designs.

## Risks

- **iOS decides when it asks again.** Entries a minute apart are more than Apple recommends, and an iPhone may be stricter than the simulator.
- **After a move to a new iPhone** the shared folder is missing. Because `Design.id` holds both the number and the title, a picked widget says "Make a widget in Motif" unless a new copy gets both the same number and the same title.
- **The title of a picked design** and the text of a picked countdown are in iOS's own settings and logs of the widget, and may be in its backup. Nothing of it reaches Spotlight, Siri or Shortcuts.
- **Stretching:** up to 1.4% on iPhones with a tall screen, 4% on the iPhone SE, 5% on iPads.

**Only a real iPhone can show:** the App Group with a signing team, a whole day of the clock with iOS's limits, StandBy and hidden widgets on a locked iPhone, widgets after a restart before the first unlock, memory and time.

## Checks

Pull request 1:

- [x] Review: nine problems, six fixed, three left on purpose (2 January 2027, d2531419)
- [x] Testing: T-1 to T-10 pass for clock and date, on a simulator (2 January 2027, d2531419). Open: a real iPhone
- [x] Security testing: six points. The caption of a clock stays visible on a locked iPhone, as decided above (2 January 2027, d2531419)

Pull request 2:

- [x] Review: nothing that must be fixed. Two countdowns from one design looked the same in the list, fixed (2 January 2027, d21af7b4)
- [x] Testing: T-1 to T-10 pass on a simulator, after one fix: closing the sheet stopped the drawing (2 January 2027, d21af7b4). Open: a real iPhone, and countdown and quote on a locked one
- [x] Security testing: six notes, two fixed (2 January 2027, a5ead6d8)

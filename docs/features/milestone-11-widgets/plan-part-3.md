# Milestone 11, part 3: widgets on the Android home screen, plan

Status: Approved on 2 January 2027

Issue #444. "Add to home screen" in the reel puts a widget on the Android home screen. iPhones get nothing new before part 4.

## Criteria

AC-4, and on Android AC-6 to AC-9 of `plan.md`.

## Approach

- **A picture, with texts on top.** Android writes clock and date (`TextClock`), Motif the days of a countdown. Month, progress and quote are pictures only.
- **Motif draws without a window of its own:** an invisible display of 64 x 64 pixels holds the Compose code for a moment. So it can also draw while Motif is closed.
- **The night only reads files.** Month and progress are drawn 40 days ahead, as approved, so the right day is there even if a phone stops drawing in the background.
- **Two shared interfaces:** `WidgetPainter` draws, `HomeScreen` knows the widgets there. Android implements both in `:feature:widget:impl`. Files and rules are shared, so part 4 adds only two iOS classes.
- What lost: drawing inside Motif's window. It stops when Motif leaves the screen, so a month would wait for 40 pictures after "Add". Also lost: drawing only at night, without files. A phone that refuses would show yesterday.

**Tried** on 2 January 2027 on the emulator, with a throwaway app:

| Question | Answer |
|---|---|
| Is the area known when the user taps "Add"? | Yes. The picture for it was there 0.1 to 0.4 s later, without a rim |
| Can Motif draw while it is closed? | Yes: 12 pictures for 6 widgets in 0.7 to 1.3 s, also with the screen off. It needs a surface behind the invisible display |
| How long do 40 days take? | 80 pictures: 1.3 to 4 s in a debug build, 5 to 11 MB |
| Does the alarm need to wake the phone? | No. Over midnight the widget was right 1.2 s after a forced deep rest was ended by hand |
| Does written text sit where the drawn one was? | At most 1 pixel off in 32 comparisons on a computer, marker and chip included |
| Does a tap open Motif once? | Yes, also with Motif closed. After another app icon it opened, but "once" is still unproven |
| When does Android ask for an update by itself? | After an update of the app and after a changed app icon |
| Do seven widgets in a row crash the home screen? | No, when Motif goes there after each |

## Signatures

```kotlin
// :domain:widget (new)
value class HomeWidgetId(val value: Long)
value class PlaceId(val value: Int)                       // the phone's number
sealed interface WidgetSetup { None; Countdown(val day: LocalDate) }
data class HomeWidget(val id: HomeWidgetId, val recipe: Recipe, val setup: WidgetSetup)
data class WidgetArea(val width: Int, val height: Int)    // in dp
enum class LiveTextName { TIME, WEEKDAY, MONTH, DAY, DAYS_LEFT }
data class LiveText(name, left, baseline, width, size, isBold, letterSpacing, color, isCentered, isCapitals, plate)
data class TextPlate(color, radius, left, top, height)    // the marker or chip that fits its word
class WidgetPage(val area: WidgetArea, val key: PageKey, val texts: List<LiveText>, val picture: ByteArray)

fun HomeWidget.pageKeyOn(day: LocalDate, language: String): PageKey   // "always", "line 3", a date, or the language for a date widget
fun daysLeft(until: LocalDate, today: LocalDate): Int     // from 0 to 999

interface WidgetPainter {
    suspend fun paint(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage?
    suspend fun paintPreview(widget: HomeWidget, area: WidgetArea, day: LocalDate): WidgetPage?
}
interface HomeScreen {
    val showsWidgets: Boolean                             // false on iOS until part 4
    val language: String                                  // of the phone, such as "vi-VN"
    suspend fun places(): Map<PlaceId, Set<WidgetArea>>
    suspend fun askToAdd(widget: HomeWidget, preview: WidgetPage): Boolean   // false: only by hand
    suspend fun update(place: PlaceId)
}
interface HomeWidgetRepository {
    suspend fun makeReady(recipe: Recipe, setup: WidgetSetup): HomeWidget?   // null: not stored
    suspend fun widgetAt(place: PlaceId): HomeWidget?     // an unknown place takes the ready widget and keeps it. null: none, or not stored
    suspend fun put(id: HomeWidgetId, place: PlaceId): Boolean              // false: not stored, or the widget is gone
    suspend fun keepOnly(places: suspend () -> Set<PlaceId>)      // asks under its lock, deletes the rest, except the ready and the asked widgets
    suspend fun page(id: HomeWidgetId, area: WidgetArea, key: PageKey): WidgetPage?
    suspend fun keysOf(id: HomeWidgetId, area: WidgetArea): Set<PageKey>
    suspend fun areasOf(id: HomeWidgetId, key: PageKey): Set<WidgetArea>    // the areas that have a whole picture for the key
    suspend fun savePage(id: HomeWidgetId, page: WidgetPage): Boolean
    suspend fun deletePage(id: HomeWidgetId, area: WidgetArea, key: PageKey)
    suspend fun keepPages(id: HomeWidgetId, pages: Map<WidgetArea, Set<PageKey>>)   // deletes past days and old areas
}
class AddWidget { suspend operator fun invoke(recipe: Recipe, setup: WidgetSetup = None): AddWidgetResult }
enum class AddWidgetResult { ASKED, BY_HAND, NEEDS_DAY, FAILED }
class KeepWidgetsRight {
    suspend operator fun invoke()                         // shows today, then draws ahead and deletes, one run after the other
    suspend fun showToday()                               // first the places with a picture, then draws the missing ones. Waits for no other run
    suspend fun showToday(place: PlaceId)
}

// :core:render, widget/
class DayNames(val weekdays: List<String>, val months: List<String>)   // of the phone, Monday and January first
@Composable fun HomeWidgetPage(recipe: Recipe, area: WidgetArea, day: LocalDate, liveTexts: LiveTexts?, daysLeft: Int, names: DayNames?)

// :feature:widget:api (new)
@Serializable data class AddWidgetNavKey(val designId: DesignId) : NavKey
```

This replaces `WidgetMoment` and `widgetMoments` of `plan.md`. Days stay right when the time zone changes. Part 5 adds hours.

## Behavior

**Adding**

1. A tap makes a copy of the design, the **ready widget**, and draws it in 4 x 2 with all its texts for the phone's question.
2. Motif asks. Until then a second tap does nothing. Afterwards the phone's question covers Motif.
3. "Add": the place gets this widget, even if another one was made ready meanwhile. The copies of the last three questions wait for their answer. Motif draws today's picture for the reported areas, updates the widget, goes to the home screen and then draws ahead.
4. "Cancel": Motif hears nothing. The copy stays ready until the next one.

- **A widget without a known place** shows the ready widget. So does one added by hand. Without a ready one it says "Make a widget in Motif".
- **"Add it by hand"** appears when the phone can't add widgets, refuses the request, or closes its question within half a second without adding one.
- **Failed** (no space, or not drawn within 8 s): the reel stays and says "Couldn't make the widget. Try again."

**Countdown sheet:** the text comes from the design, at most 30 characters. The day is empty at first, and "Add" waits for both. The calendar offers tomorrow to 999 days ahead, for three digits. A journey to the west can make it 1,000, and the widget then stays at 999. Both survive rotation and app kill.

**The change of the day.** Each of these shows today's pictures and sets the next alarm. All but Android's update and a new size then draw ahead. Android hands over the next message only after the run, so a long one would hold back the answer to "Add" and the next step of a resize.

| What | Why |
|---|---|
| Alarm at midnight, with a window of 10 minutes | Needs no permission. It doesn't wake the phone. A late one runs when the phone wakes. Each midnight has its own alarm |
| Android's own update, every hour | A lost alarm. Some phones delete Motif's alarm each time it leaves the screen, and only this is left |
| Android's update after a restart, an update of Motif or a new app icon | Alarms are gone after a restart |
| A new time zone, clock or language | Day or words change. A date widget is drawn again for a new language, because its size comes from the longest name |
| Opening Motif | A phone that stops background work |

**Drawing**

- **An area picks its size:** 4 x 2 when it is at least 1.5 times as wide as high, else 2 x 2 when its shorter side is below 250 dp, else 4 x 4. The design grows until it touches two sides, and its rows and columns share the rest. Text doesn't follow the phone's font size.
- **Another area** is drawn as soon as the phone reports it, its days ahead with the next run that draws ahead. Until then the nearest picture is shown, centered. Two areas that differ by 1 dp count as one: the emulator reports such a pair for each widget.
- **Limit:** all pictures of one widget together may take 1.5 times the pixels of the screen. Those for the way the phone is held come first, the rest is left out.
- **How a place is reported:** a modifier `liveText` lies on each text that changes, and on its marker or chip. It hides them and reports place, baseline and style. The written text brings its own marker or chip, which fits "May" and "September".
- **Weekday and month** are in the phone's language. Their size comes from its longest name.
- **Threads:** Compose draws on the main thread, one picture per frame. PNG, files and updates run on other threads. One picture ends after 3 s, and a background run ends after 8 s and goes on the next time.
- **Drawing ahead** starts when fewer than 30 days are left, so about every 10 days. A quote needs 7 pictures and never runs out. The first day that can't be drawn ends it for that area.
- **After 40 days** without a picture for today, month and progress say "Open Motif once".

**Files** are in the app's private folder `files/widgets/`, as approved:

```
home.json                       ready widget, the last three asked about, widget of each place
7/widget.json                   version, template, title, slots, tokens, tags, blocks, looks, day
7/406x225 2027-05-14.png, .json one picture, places of its texts
```

- Each file is written under another name, flushed to the storage and then renamed, the `.json` after its `.png`. A new picture first deletes its old `.json`. A picture without its `.json` or without content is drawn again.
- A removed widget's folder goes at once, pictures of past days and of areas that are gone with the next run that has a picture for today in every area. Opening Motif deletes all that are neither ready, nor among the last three asked about, nor on the home screen.
- **Later versions:** a reader skips members it doesn't know, an unknown look becomes the default one, and names never change. A damaged file counts as missing. While reading `home.json` fails, nothing is added or deleted. If its text is damaged, the next "Add" starts a new one, and the widgets that are already there then show the new design. Otherwise nobody could add a widget any more. `HomeWidgetReceiver` never moves or changes its name, because home screens store it.

**App icons:** the tap aims at `MotifActivity`, never at one of the four `activity-alias` entries, with the same intent as the notifications (`OpenAppIntent.android.kt`). Motif comes back where it was, or starts on its first screen.

**Reel:** the button is above the bar, in the design's `primary`. In a low window it is in the bar, with only its icon below 600 dp. Weather, designs that aren't widgets and iOS have none.

**TalkBack** reads "Countdown, 12 days until Japan". A clock reads its time.

## Work packages

One for each pull request, the second after the first.

**Part 2 runs beside this one.** Both may change `WidgetBlocks.kt` and `ReadWidget.kt` in `domain/design/widget`, `core/render/widget/`, `SharedModules.kt`, `docs/project-overview.md` and `CLAUDE.md`. Whoever merges second adapts. This part doesn't touch `domain/generation` or `feature/create`.

## Steps

Check of each step: the tests of the changed modules. Each pull request ends with `spotlessApply`, `:architecture-tests:test`, `koverVerify` and `lint`.

### Pull request 1: `milestone-11/3a-widget-values`, hidden

- [x] 1. `:domain:widget` (new): `model/`, `rule/` (`PageKey.kt`, `PagesToDraw.kt`, `DaysLeft.kt`), `repository/HomeWidgetRepository.kt`, `HomeScreen.kt`, `WidgetPainter.kt`. `WidgetBlocks.kt`: `blocksAt(day, daysLeft = 12)`, and `BlockArrangement.withCaption(text)`
- [x] 2. `core/render/widget/`: `HomeWidgetPage.kt` (new, with `LiveTexts`), `WidgetView.kt` (any area), `WidgetParts.kt`, `ValueWidget.kt`, `DateWidget.kt`. The recorded pictures of Motif stay the same (AC-6)
- [x] 3. `:data:widget` (new): `FileHomeWidgetRepository.kt` with okio, `mapper/`, the folder of each platform, Koin module (AC-9)
- [x] 4. `usecase/AddWidget.kt`, `usecase/KeepWidgetsRight.kt`, and fakes in `core/testing/fake/widget/` (AC-4, AC-8)
- [x] 5. `settings.gradle.kts`, `SharedModules.kt` (only `:data:widget`, because the use cases need the classes of step 6), `docs/project-overview.md`

### Pull request 2: `milestone-11/3b-home-screen`

- [x] 0. From the approval of pull request 1: `KeepWidgetsRight.kt` keeps the pictures of a place that reports no area, `FileHomeWidgetRepository.kt` flushes before it renames and writes `home.json` only when it changed (AC-8, AC-9)
- [x] 6. `:feature:widget:impl`, `androidMain`: `HomeWidgetReceiver`, `homescreen/` (`AndroidHomeScreen`, `WidgetViews` for `RemoteViews`, `NextDayAlarm`), `OffScreenPainter`, manifest (receiver not exported), 12 small layouts for three fonts. The written marker encloses the whole word in all three fonts: in the trial the "y" of "Friday" stuck out in `mono`. Each update removes the old texts first. From the security test of pull request 1: one widget that fails, also with a damaged picture, never stops the others. `places()` never answers "none" after an error, because `keepOnly` would delete all. The language comes from `toLanguageTag()`, because it is part of a file name. `iosMain`: a `HomeScreen` without widgets. The Koin module of `:domain:widget`, with one `KeepWidgetsRight` for the whole app. `InjectionRulesTest` lets the receiver name Koin, `FolderRulesTest` guards its name (AC-6 to AC-9)
- [x] 7. `:feature:widget:api` and `addwidget/` in `commonMain`: contract, ViewModel, screen with form and three steps, preview, entry (AC-4)
- [x] 8. `ReelPage.kt`, `ReelBar.kt`, `ReelContract.kt`, `ReelViewModel.kt`, `strings.xml`, a new icon for the button without text. In a low window the button keeps the padding of the bar at its right edge (AC-4)
- [x] 9. `SheetScenes.kt`, `MotifApp.kt`, `NavKeys.ios.kt`, `MainViewModel.kt` (`KeepWidgetsRight` in `enterApp`, after the first screen)
- [x] 10. Pictures on Android and iOS. `plan.md`: signatures, "Another area" and the Android row of the table. `conventions.md`: the receiver's name. `CLAUDE.md`: a row for the sheet

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-8 | Unit | Page key of each kind on 31 December and 29 February 2028. A new language changes only the one of a date widget. A quote repeats after 7 days | `PageKeyTest` (new) |
| T-2 | AC-8 | Unit | 12, 1, 0 on the day and after it, 999 at most. One moment in two time zones | `DaysLeftTest` (new) |
| T-3 | AC-8 | Unit | Drawn today, 30 days later a picture is there. On day 41 none is. Fewer than 30 left: the missing ones are drawn | `KeepWidgetsRightTest` (new) |
| T-4 | AC-4 | Unit | The ready widget is stored before the phone is asked. Refused gives by hand. Countdown without a day asks for it. Nothing drawn gives failed | `AddWidgetTest` (new) |
| T-5 | AC-9 | Unit | Half-written and damaged files count as missing. Removed places lose their files, others keep them | `FileHomeWidgetRepositoryTest` (new) |
| T-6 | AC-9 | Unit | A file of version 1, kept in the test, with an unknown member and look, is read. The widget stays when its design is deleted | the same |
| T-7 | AC-6 | UI | Written texts in 3 fonts, loudest looks, 5 areas: `RemoteViews` beside the drawn widget, at most 1 pixel off | `WrittenTextTest` (new) |
| T-8 | AC-6 | UI | No text is cut in 5 areas, also with the longest weekday in Vietnamese and German. No letter leaves its marker | `WidgetViewTest` |
| T-9 | AC-6 | Pictures | 6 kinds in 406 x 225, 195 x 225 and 406 x 462 dp | `HomeWidgetScreenshotTest` (new) |
| T-10 | AC-6 | Unit | Pictures above the limit are left out, the ones for the phone's position last | `WidgetViewsTest` (new) |
| T-11 | AC-8 | Unit | The alarm: next midnight, 10 minutes, no waking, also on a day with a clock change. Each row of the table updates and sets it again | `HomeWidgetReceiverTest` (new) |
| T-12 | AC-4 | Unit | An unknown place takes the ready widget. The answer puts the right one there | the same |
| T-13 | AC-4 | Unit | Reel: no button for weather, for a card or without a home screen that shows widgets. Two taps ask once. By hand and countdown open the sheet | `ReelViewModelTest` |
| T-14 | AC-4 | Unit | Sheet: "Add" waits for text and day, the limits of both, saved state, by hand | `AddWidgetViewModelTest` (new) |
| T-15 | AC-4 | Pictures | Reel with button, low and narrow. Form empty and filled, calendar, by hand. Light, dark, 200%. Android and iOS | the screenshot tests |
| T-16 | AC-9 | Unit | The tap aims at `MotifActivity` with each of the four icons | `WidgetViewsTest` |
| T-17 | AC-4, AC-7 to AC-9 | By hand | Emulator, release build. See below | |

**T-17:** add all six kinds in a row, one after "Cancel", in all three sizes. Resize one. Close Motif and read the clock from a screenshot each minute for an hour. Let one midnight pass with the screen off. Restart, update, delete the design, change the icon, and look again.

The hour and the midnight run by script and don't count as device time. A temporary emulator with Android 12 repeats adding and one day change, and is deleted afterwards.

**On a real Android phone,** asked for then: 10 minutes for adding, and one night.

## Decisions

1. **Written weekdays and months follow the phone's language,** because Android writes them. English needs pictures of each day, and then the date depends on the alarm. Month and progress stay English.
2. **The copy of the design lies in the private folder too:** its title, emoji, texts, looks and colors. Drawing again needs it.
3. **No preview in the phone's list of widgets.** It shows Motif's icon.

## Approved

- Texts that `design.md` doesn't have: "Pick a day", "Couldn't make the widget. Try again." and the calendar's "OK" and "Cancel".
- No new permission or library, no database change.

## Risks

- **Drawing without a window** was tried on one emulator with the newest Android. Android 12 and phones of other makers may refuse. Then the files cover 40 days.
- **Some phones accept the request and show nothing.** Motif can't notice. If the real phone does this, everybody needs a way to "Add it by hand".
- **A phone that stops background work** may show an old day until Motif is opened, except clock and date.
- **Resizing** was not tried with the new drawing. T-17 covers it.

## Checks

Pull request 1:

- [x] Review: ten problems, all fixed (2 January 2027, 1aa06da0)
- [x] Testing: T-1 to T-6, T-8 and T-9 pass on both platforms (2 January 2027, a3142eba)
- [x] Security testing: three problems. The plan now names the stored members and what happens with a damaged `home.json`, and part 4 keeps the folder on iOS out of the backup (2 January 2027, 55bbdd95)

Pull request 2:

- [x] Review: nine problems, eight fixed. The alarm may ring once more after the last widget is removed (2 January 2027, 7d66d866)
- [x] Testing on emulators: T-7 and T-10 to T-17 pass, after two fixes (2 January 2027, 8d5e4e58). Open: a real Android phone
- [x] Security testing: nothing that must be fixed (2 January 2027, 7d66d866)

Pull request 3, from the check on a real Android phone:

- [x] Adding by hand, look, clock, resize and tap on a real Android phone. Four problems: three fixed, the wide margins stay (2 January 2027, 220ec9be)
- [x] Review: six rare cases, none changed (2 January 2027, 220ec9be)
- [x] Testing on an emulator: a home screen that shows its question works as before (2 January 2027, 220ec9be)
- [x] One night on a real Android phone: month and countdown showed the new day at 00:04, with Motif closed for ten hours (3 January 2027)

# Milestone 11: home screen widgets (F14), overall plan

Status: Approved on 30 December 2026, and again on 1 January 2027 after the trials, which changed it

The user types "a clock widget in pastel pink", Motif designs it with the model on the phone, and one tap puts it on the home screen, where it keeps the right time. This file holds what all parts share. The parts are in `parts.md`, the screens in `design.md`. Each part gets its own plan with steps and test cases just before it is built.

## The widgets

| Widget | Shows | Changes | Asks when it is added |
|---|---|---|---|
| Clock | The time in digits | Each minute | Nothing |
| Date | Weekday, day and month | Each day | Nothing |
| Month | A small calendar with today marked | Each day | Nothing |
| Weather | Temperature, sky, high and low | Each hour | A city |
| Countdown | Days until something | Each day | Its text and day |
| Progress | How much of the year is over | Each day | Nothing |
| Quote | One of up to 7 short lines that the model wrote | Each day | Nothing |
| Design of the day | A picture of a saved design | Each day | Nothing |

Later, if wanted: a clock with hands, world clock, moon phase, battery, own photo, habit counter, next event. The last one has to read the user's calendar.

## Criteria

Making one:

- **AC-1** Of 20 typed widget requests, Gemma 4 E2B finds the widget and its kind in 18. The 20 requests of Milestone 7 still reach 18.
- **AC-2** The model writes name, emoji and the widget's own texts, never a time, a date, a temperature or how much of the year is over.
- **AC-3** Widgets have their own type in Feed. The reel, Customize, Shuffle, locks, prompt and Library work as for every design.

Putting it on the home screen:

- **AC-4** On Android, "Add to home screen" in the reel opens the launcher's own question. If the launcher can't do that, Motif says how to add it by hand.
- **AC-5** On iOS, "Add to home screen" makes the design ready and says how to add it, because no app may do that itself there. The Motif widget then offers every design made ready.
- **AC-6** It looks like the design in Motif, in three sizes (2 x 2, 4 x 2 and 4 x 4 cells), on both platforms.

Staying right:

- **AC-7** The clock shows the right minute while Motif is closed.
- **AC-8** Date, month, countdown, progress and quote change by themselves, also when Motif wasn't opened for 30 days.
- **AC-9** A widget stays after a restart, an update of Motif and the deletion of its design.
- **AC-10** Without a connection, weather shows the last forecast for up to 7 days, then "–".
- **AC-11** Only weather goes online, and only while a weather widget is on the home screen or a city is searched. It sends the typed city name with the phone's language, or the city's position, and each time the app's name. Motif never asks for the phone's location.
- **AC-12** Library offers the design of the day. It shows another of the newest 7 saved designs each day, and starts over after the last one.

## Approach

**A widget is a design made of blocks, with a new type.** Picture, caption and value are the blocks that exist, so colors, looks, Shuffle, locks and the prompt come for free. New is where they stand in each of the three sizes. That belongs to the kind of the widget, not to the model.

**The home screen shows pictures, and only what changes often is put on top.** Motif draws the widget, on Android also while it is closed. Where a text will change, it leaves the place empty and notes position, size and color.

| Widget | On Android | On iOS |
|---|---|---|
| Clock, date | A picture, and time and day by the system (`TextClock`). Nothing of Motif runs | A picture, and time and day put together from drawn digits and words, one entry for each minute or day |
| Countdown, weather | A picture, and the due value as text, written by Motif | A picture, and the due value from drawn characters |
| Month, progress, quote, design of the day | A picture for each change, drawn 40 days ahead | The same |

iOS gets drawn digits because its own text comes out narrower than in the design and turns white when the user tints the icons.

**The values are worked out ahead.** Shared code writes a list such as "from Monday 0:00: 12". The home screen only shows the entry that is due, so nothing has to run at the right moment.

```mermaid
graph LR
    text[Typed request] --> create[Create, as today]
    create --> design[Saved widget design]
    design --> add[Add to home screen]
    add --> picture[Pictures and places of the texts]
    add --> values[Values for the next days]
    weather[Forecast for the city] --> values
    picture --> home[Android with RemoteViews, iOS with WidgetKit]
    values --> home
```

What lost:

- **Glance.** It has no clock that runs by itself, starts a background job for each change and brings new libraries. Plain `RemoteViews` need none of that.
- **Text that iOS moves by itself** (`currentDate`, `timerInterval`). It stood still on the home screen of the simulator.
- **A picture for each minute or hour.** Too many, and weather has to change while Motif is closed.
- **Drawing each widget natively.** Every look would exist three times, in Compose, Android views and SwiftUI.
- **Remote Compose.** Still alpha on 1 January 2027, needs Android 16, and iOS has nothing like it.
- **Letting the model write the widget's code.** The brief rules that out.

## Signatures

```kotlin
// :core:model
enum class ComponentType { /* as today */ WIDGET }

// :domain:design
enum class WidgetKind { CLOCK, DATE, MONTH, WEATHER, COUNTDOWN, PROGRESS, QUOTE }
enum class WidgetSize { SMALL, WIDE, LARGE }
data class BlockArrangement(/* as today */ val widget: WidgetKind? = null)
data class DesignWishes(/* as today */ val widget: WidgetKind? = null)

// :domain:widget (new)
// The rest is in plan-part-3.md and plan-part-4.md
sealed interface WidgetSetup {
    data object None : WidgetSetup
    data class Countdown(val day: LocalDate) : WidgetSetup
    data class Weather(val city: City) : WidgetSetup
}

// :feature:widget:api (new)
@Serializable data class AddWidgetNavKey(val designId: DesignId) : NavKey
@Serializable data object DesignOfTheDayNavKey : NavKey   // part 6, no kind of its own
```

Files and weather are in `:data:widget`, the drawing in `:core:render`, the widget code of both platforms in `:feature:widget:impl`. On iOS a second target in `iosApp/` holds one small Swift file that shows pictures and texts.

## Behavior

- **A widget is a copy.** Later changes to the design don't reach it. The user adds the new one and removes the old one.
- **A tap opens Motif's first screen.** Today a rule and its test forbid opening a screen from outside.
- **Quotes** are the model's own words, without names, so it can't put false words into a real person's mouth.
- **Weather** is an hourly forecast for 7 days. Motif gets a new one when it opens and, as far as the system allows, in the background, at most every 3 hours.
- **Another area:** on Android the picture is drawn for the area the phone reports, also while Motif is closed; until it is drawn, the nearest picture stands centered on the widget's color. On iOS Motif draws three fixed sizes (160 x 160, 338 x 160, 338 x 354 pt) and scales the nearest one to fill the widget.
- **More than 40 days without Motif:** month and progress say "Open Motif once" in place of a wrong day. A clock on iOS without new entries shows "––:––" in the design's own digits.
- **A new time zone or language:** the clock follows at once, the rest with the next update.
- **The model** runs only in Create, never for a widget that is already on the home screen.
- **After "Add" on Android,** Motif goes to the home screen. The user sees the widget, and the home screen gets time to place it: on the emulator it crashed at the fourth widget added in a row, and lost all four.
- **Tinted and clear icons on iOS:** the widget keeps its colors, because all of it is pictures that fill the widget.
- **Ready-made widgets** exist for each theme, like the other types.
- **Weather has no "Add to home screen"** until part 5 is merged.

## Decisions

1. **Weather goes live through Open-Meteo.** It is free for non-commercial apps, needs no key, and asks for a visible credit with a link.
2. **The user types a city.** So Motif needs no location permission.
3. **The day of a countdown is picked from a calendar,** because a wrong day is worse than one more tap.
4. **No clock with hands at first.** It needs its own code on each platform.
5. **Colors stay as designed** in light and dark mode, like every design in Motif.
6. **The button is in the reel,** not in Customize, where a change isn't saved yet.
7. **The countdown's text can be changed in the sheet,** because the model sometimes says "days until special day".
8. **Motif has one widget in the phone's list,** not one for each kind. Added by hand, it shows the design made ready last.

## Needs approval

Approved on 30 December 2026: weather as the one new use of the network, the credit's link as the first address that Motif opens, kotlinx-datetime, a second iOS target with an App Group, and that picture, texts, city and countdown day of a widget lie outside the encrypted database, in the app's private folder. Glance was approved too and isn't needed any more.

No change of the database.

## Trials

On 1 January 2027, on an Android emulator, an iOS simulator and a computer, with throwaway code:

| Question | Result |
|---|---|
| Does Gemma 4 E2B find the widget, with the prompt of Milestone 9? | 18 of 20, and 18 of 20 of Milestone 7, as without widgets. Without the filter for names, which comes with part 2 |
| Does it write good texts? | 11 of 11 usable. Once "Halfway through" for the year, so code writes that text |
| iOS: is a clock right each minute? | With an entry for each minute: 40 of 40, and after a restart. Text that the system moves (`currentDate`) stood still: 0 of 40 |
| Android: is a clock right while Motif is stopped? | 5 of 5, and after a restart |
| Android: does the day change? | `TextClock` after 2 s. An alarm after 45 s, and up to an hour late when set the day before |
| Does written text sit where the drawn one was? | Android: 0 to 1 pixel off in three fonts. iOS: up to 10% narrower, and white in tinted and clear icons |
| iOS: and digits as pictures? | 0 to 4 pixels off, and they keep their color. 17 MB of memory with 120 entries |
| Does "Add to home screen" work? | Yes, with a preview. After "Cancel" the app hears nothing |
| Do the pictures fit Android's limit? | Three take 7 MB of about 24 MB |

## Risks

- **A phone that stops background work** may refuse "Add to home screen", or change month and countdown late. Not tried, needs a real Android phone. Clock and date don't depend on it.
- **iOS decides when it asks for new entries.** They reach two hours ahead and are asked for after one. If iOS waits longer, the last entry shows "––:––" in the design's own digits instead of a wrong time. Only a real iPhone can prove a whole day, and its memory limit for widgets, about 30 MB by reports of developers.
- **A real iPhone** needs a signing team, which is still open in the brief.
- **Some new Android phones** make widgets from a typed request themselves, since November 2026. Motif's work offline, on every phone and on iOS, and show the prompt.

## How it is proven

| Criteria | Proof |
|---|---|
| AC-1, AC-2 | The requests on the real model, on a computer and on the test screen. Unit tests with `FakeModelEngine` |
| AC-3 to AC-5, AC-12 | ViewModel tests, and by hand on both platforms |
| AC-6 | Screenshot tests in three areas, and a test that compares drawn and written text |
| AC-7 | By hand, an hour on the emulator and on the iOS simulator, and one night on a real Android phone |
| AC-8 to AC-10 | Unit tests with a set clock. One restart and one midnight by hand |
| AC-11 | Architecture test for who may open a connection, and a local server in place of the weather service |

## Checks

- [ ] Review
- [ ] Testing
- [ ] Security testing

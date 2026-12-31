# Milestone 11: home screen widgets (F14), overall plan

Status: Approved by the developer on 30 December 2026

The user types "a clock widget in pastel pink", Motif designs it with the model on the phone, and one tap puts it on the home screen, where it keeps the right time. This plan holds the whole feature. Parts, steps and test cases come later.

## The widgets

| Widget | Shows | Changes | Asks when it is added |
|---|---|---|---|
| Clock | The time in digits | Each minute | Nothing |
| Date | Weekday, day and month | Each day | Nothing |
| Month | A small calendar with today marked | Each day | Nothing |
| Weather | Temperature, sky, high and low. One look has only the temperature | Each hour | A city |
| Countdown | Days until something | Each day | Its name and day |
| Progress | How much of the year is over, as a bar | Each day | Nothing |
| Quote | One of up to 7 short lines that the model wrote | Each day | Nothing |
| Design of the day | A picture of a saved design (what F14 is today) | Each day | Nothing |

Later, if wanted: a clock with hands, world clock, moon phase, battery, own photo, habit counter, next event. The last one has to read the user's calendar.

## Why Milestone 11

F14 "Home screen widget" and the check of Apple's WidgetKit are there already, so F14 grows instead of a new feature. By then Milestone 8 has the nightly job and Milestone 9 the way to add many templates. It needs nothing else from Milestones 10 and 11, so it can move forward to right after Milestone 9.

## Criteria

Making one:

- **AC-1** Of 20 typed widget requests, Gemma 4 E2B finds the widget and its kind in 18. The 20 requests of Milestone 7 still reach 18.
- **AC-2** The model writes name, colors and the widget's own texts, never a time, a date or a temperature.
- **AC-3** Widgets have their own type in Feed. Detail, Shuffle, locks, prompt and Library work as for every design.

Putting it on the home screen:

- **AC-4** On Android, "Add to home screen" in Detail opens the launcher's own question. If the launcher can't do that, Motif says how to add it by hand.
- **AC-5** On iOS, "Add to home screen" makes the design ready and says how to add it, because no app may do that itself there. The Motif widget then offers every design made ready.
- **AC-6** It looks like the design in Motif, in three sizes (2 x 2, 4 x 2 and 4 x 4 cells), on both platforms.

Staying right:

- **AC-7** The clock shows the right minute while Motif is closed.
- **AC-8** Date, month, countdown, progress, quote and design of the day change by themselves, also when Motif wasn't opened for 30 days.
- **AC-9** A widget stays after a restart, an update of Motif and the deletion of its design.
- **AC-10** Without a connection, weather shows the last forecast for up to 7 days, then "–".
- **AC-11** Only weather goes online, and only while a weather widget is on the home screen or a city is searched. It sends the typed city name or the city's position, and Motif never asks for the phone's location.

## Approach

**A widget is a normal design with a new type.** It has a template, tokens and texts like a card, so Create, Feed, Detail, the prompt and Shuffle need little change. The time, the temperature and other changing values are marked as live, and code fills them in.

**The home screen shows a picture with live parts on top.** When the user adds a widget, Motif draws the template without its live parts in three sizes and notes where each one belongs. The home screen shows that picture and puts the system's own text, icon or bar in those places. One template serves the app, Android and iOS.

**The values are worked out ahead.** Shared code writes a list such as "from Monday 0:00: 12 days left" for the next 60 days, or 7 for weather. The home screen only shows the entry that is due, so nothing has to run at the right moment. Only the clock is left to the system.

```mermaid
graph LR
    text[Typed request] --> create[Create, as today]
    create --> design[Saved widget design]
    design --> add[Add to home screen]
    add --> picture[Picture in 3 sizes]
    add --> values[Values for the next days]
    weather[Forecast for the city] --> values
    picture --> home[Android with Glance, iOS with WidgetKit]
    values --> home
```

What lost:

- **Drawing each widget natively.** Every template would exist three times, in Compose, Glance and SwiftUI, and has to look the same.
- **Remote Compose,** which lets a widget draw and move by itself. Its libraries are still alpha, it needs Android 16, and iOS has nothing like it. Look again when the milestone starts.
- **Letting the model write the widget's code.** The brief rules that out, and a wrong widget would sit on the home screen.

## Signatures

```kotlin
// :domain:design
enum class ComponentType { /* as today */ WIDGET }
enum class WidgetKind { CLOCK, DATE, MONTH, WEATHER, COUNTDOWN, PROGRESS, QUOTE, DESIGN_OF_THE_DAY }
data class SlotSpec(val maxLength: Int, val default: String, val isLive: Boolean = false)
data class TemplateManifest(/* as today */ val widget: WidgetKind? = null)
data class DesignWishes(/* as today */ val widget: WidgetKind? = null)

// :domain:widget (new)
sealed interface WidgetSetup {
    data object None : WidgetSetup
    data class Countdown(val name: String, val day: LocalDate) : WidgetSetup
    data class Weather(val city: City) : WidgetSetup
}
data class WidgetMoment(val from: Instant, val values: Map<String, String>)
fun widgetMoments(kind: WidgetKind, setup: WidgetSetup, now: Instant, zone: TimeZone): List<WidgetMoment>
interface HomeWidgetRepository { suspend fun add(widget: HomeWidget): AddWidgetResult }

// :feature:widget:api (new)
@Serializable data class AddWidgetNavKey(val designId: DesignId) : NavKey
```

The files of a widget and the weather are in `:data:widget`. Glance is in `:feature:widget:impl`, the only Android code. On iOS a second target in `iosApp/` holds one small Swift file that shows picture and live parts.

## Behavior

- **In Create,** the tile for the type shows the kind too, such as "Clock widget", and can be changed like today.
- **A widget is a copy.** Later changes to the design don't reach it. The user adds the new one and removes the old one.
- **A tap opens Motif's first screen.** Today a rule and its test forbid opening a screen from outside.
- **Quotes** are the model's own words, without names, so it can't put false words into a real person's mouth.
- **Weather** is an hourly forecast for 7 days. Motif gets a new one when it opens and, as far as the system allows, in the background, at most every 3 hours.
- **Design of the day** has 7 pictures, drawn while Motif is open, and starts over after the last one.
- **A new time zone or language:** the clock follows at once, the rest with the next update.
- **The model** runs only in Create, never for a widget that is already on the home screen.

## Decisions

1. **Weather goes live through Open-Meteo.** It is free for non-commercial apps, needs no key, and asks for a visible credit with a link. Without it, weather would only be a design with made-up numbers.
2. **The user types a city.** So Motif needs no location permission.
3. **The day of a countdown is picked from a calendar,** not read from the request, because a wrong day is worse than one more tap.
4. **No clock with hands at first.** It needs its own code on each platform.
5. **Colors stay as designed** in light and dark mode, like every design in Motif.

## Needs approval

- **The network rule:** "only for model downloads and the backup" becomes "and weather for a widget". The credit's link would also be the first address that Motif opens.
- **What lies outside the encrypted database:** picture, texts, city and countdown day of each widget, in the app's private folder. On iOS that is a folder shared with the widget. Everyone who sees the home screen sees them too.
- **Libraries:** Glance 1.2.0, which the brief already plans, and kotlinx-datetime 0.9.1 for days and months in shared code, also in a domain module.
- **iOS:** a second target with Swift code, and the shared folder (App Group).

No change of the database.

## Risks

- **Understanding the request is what the feature stands on, so it was tried** on 30 December 2026 with the real Gemma 4 E2B on a computer, one run and one wording. The type "widget" was added to today's sorting prompt.

  | Requests | Right | Before |
  |---|---|---|
  | 20 new ones for widgets | 18 | Not possible |
  | The 20 of Milestone 7 | 19 | 19 |

  The two misses: "which day it is" became a clock, and "motivating words for the gym" a list. Asked for 7 lines, the model wrote 6 in three of three tries, so a quote widget must work with fewer.
- **The iOS clock is not proven.** Apple asks for updates at least 5 minutes apart, a clock needs one each minute, and developers report that such widgets sometimes stop for a while. A text that counts up from midnight also works without updates, but shows seconds. If neither is good, iOS starts without the clock.
- **Picture and live parts may not line up** on every font and launcher. This and the iOS clock are the first thing to try, before any other work.
- **A brand's own launcher,** such as the vivo's, may refuse "Add to home screen" or stop updates in the background. The emulator can't show that.
- **A real iPhone** needs a signing team, which is still open in the brief.
- **Android limits the pictures of one widget** to one and a half screens. Three sizes fit by calculation, not by test.
- **Google has a similar feature.** "Create My Widget" came to the Pixel 10 and 11 in November 2026. Motif's works offline, on other phones and on iOS, and shows the prompt.

## How it is proven

| Criteria | Proof |
|---|---|
| AC-1, AC-2 | The requests on the real model, on a computer and on the test screen. Unit tests with `FakeModelEngine` |
| AC-3 to AC-5 | ViewModel tests, and by hand on both platforms |
| AC-6 | Screenshot tests of the templates, and one look at each size on a home screen |
| AC-7 | By hand, a day on the Android emulator and on the iOS simulator |
| AC-8 to AC-10 | Unit tests with a set clock. One restart by hand |
| AC-11 | Architecture test for who may open a connection, and a local server in place of the weather service |

## Checks

- [ ] Review
- [ ] Testing
- [ ] Security testing

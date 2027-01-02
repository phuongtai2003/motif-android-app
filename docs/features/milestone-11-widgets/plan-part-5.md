# Milestone 11, part 5: live weather, plan

Status: Approved on 2 January 2027

Issue #446. The user types a city, and the weather widget shows its forecast from Open-Meteo, on Android and iPhone.

**Built on #447,** with the types of `plan-part-6.md`. It changed the files marked with * too.

## Criteria

AC-10 and AC-11 of `plan.md`.

## Approach

- **The picture is drawn once, the weather is put on top.** Temperature, sky, high and low, and the next four times are live texts.
- **On Android Motif loads the forecast,** in `HomeWidgetReceiver`, which runs each hour. **On iPhone the widget itself loads it.** One rule for both: when it is 3 hours old, or from the future.
- **One class knows Open-Meteo,** with one small connection for each platform below it.
- **Each value says its hour,** so a late value is never a wrong one.

What lost:

- `BGAppRefreshTask` on iPhone: iOS decides if it runs at all.
- Loading only when Motif opens: "–" after a week without Motif.

**Tried** on 2 January 2027 with trial code, an emulator with Android 17 and a simulator with iOS 27.3. Code and results: `evidence/part-5/trial/`.

| Question | Answer |
|---|---|
| Android: one run with two forecasts | 0.2 to 0.9 s. 5.3 s with a server that never answers, of 8 s allowed |
| Android: Motif's process was ended | The alarm came 23 s after the hour and loaded |
| Android: Doze, battery saver, stopped app | One run right after Doze. Normal with battery saver. A stopped app's widget is grey until Motif opens |
| iPhone: Motif closed | It loaded at the set time, and the new hour came by itself |
| iPhone: 169 entries, one for each hour of a week | 0.1 to 0.2 s, 19 MB at most, of about 30 |
| iPhone: who sends? | Only widgets on the home screen. **One just removed sent once more:** iOS lists it for about a minute |
| Server error, forecast 9 days old | The old forecast stays. "–" and "No forecast" |
| Long names, 21 cities, three fonts | 2 x 2: two lines at most, and only "Llanfairpwllgwyngyll" breaks inside the word. 4 x 2: two lines push the rest down, so one line |

**Read** on the same day:

| Fact | Page |
|---|---|
| Free for non-commercial apps, under 10,000 calls a day. Logs may hold the position, for 90 days | open-meteo.com/en/terms |
| CC BY 4.0, with a link next to the data. Names come from GeoNames | open-meteo.com/en/licence |

## Signatures

```kotlin
// :domain:widget, new
data class City(val name: String, val region: String, val country: String, val latitude: Double, val longitude: Double, val timeZone: String)   // two decimals, about 1 km
data class ForecastHour(val start: Instant, val celsius: Double, val code: Int, val isDay: Boolean)
data class Forecast(val loadedAt: Instant, val hours: List<ForecastHour>)
data class WeatherTexts(val temperature: String, val highAndLow: String, val sky: String, val source: String, val hours: List<WeatherHour>, val sentence: String)
enum class Sky(val day: String, val night: String, val words: String)          // nine, and skyOf(code)
sealed interface CitySearch { data class Found(val cities: List<City>); data object NoConnection }
interface WeatherService {
    suspend fun findCities(name: String, language: String): CitySearch
    suspend fun forecastFor(city: City): Forecast?                              // null: no connection or no usable answer
}
fun weatherAt(now: Instant, forecast: Forecast?, city: City, isFahrenheit: Boolean, usesTwelveHours: Boolean): WeatherTexts
class KeepForecastsFresh(homeScreen, repository, weatherService, now) { suspend operator fun invoke() }

// :domain:widget, changed
data class Weather(val city: City) : WidgetSetup                                // of HomeWidget, never of DesignOfTheDay
enum class LiveTextName { /* as today */ TEMPERATURE, HIGH_AND_LOW, SKY, SOURCE, HOUR, HOUR_SKY, HOUR_DEGREES }
data class LiveText(/* as today */ val number: Int = 0)                         // which of the next four times
enum class AddWidgetResult { /* as today */ NEEDS_CITY }
class AddWidget { suspend operator fun invoke(recipe, setup, forecast: Forecast? = null): AddWidgetResult }
interface HomeWidgetRepository { suspend fun saveForecast(id, forecast): Boolean; suspend fun forecastOf(id): Forecast? }
interface HomeScreen {
    val widgetsLoadForecasts: Boolean                                           // true on iPhone, KeepForecastsFresh then does nothing
    fun weatherNow(city: City, forecast: Forecast?): WeatherTexts               // with the phone's unit and clock
}
class WidgetDays(/* as today */ val weather: City? = null)
interface WidgetPainter { suspend fun paintPreview(/* as today */ weather: WeatherTexts? = null): WidgetPage }

// :data:widget, new
internal interface WeatherConnection { suspend fun read(address: String): String? }
internal class OpenMeteoWeatherService(connection, now, searchAddress, forecastAddress) : WeatherService
```

```swift
struct WeatherPlace: Decodable     // the city of days.json, and a table: code to sky, by day, by night and in words
actor Forecasts { func current(for: ReadyWidget, place: WeatherPlace, now: Date) async -> Forecast? }
```

## What goes online

| When | Address | Sent |
|---|---|---|
| 600 ms after the last letter, from two letters on, or "Try again" | `https://geocoding-api.open-meteo.com/v1/search` | `name`, `count=20`, `language` (two letters) |
| A place is tapped. Or a weather widget is on the home screen and its forecast is 3 hours old | `https://api.open-meteo.com/v1/forecast` | `latitude`, `longitude` (two decimals), and always `hourly=temperature_2m,weather_code,is_day`, `timeformat=unixtime`, `timezone=auto`, `forecast_days=8` |

- **Headers:** `User-Agent: Motif`, `Accept-Encoding: identity`, on iPhone also `Accept-Language: en`. No cookies, no cache, no key.
- **Limits:** 5 s in all, no redirects, and reading stops at 64 KB. Anything but a readable answer 200 counts as no connection.
- **On the home screen** means on Android: the phone lists the widget. On iPhone: iOS asks it for its entries, also in the Today view and StandBy. iOS's widget gallery and its previews load nothing.

## Behavior

**The sheet**

| What happens | What it shows |
|---|---|
| Typing | Places and choice go. After the pause a small circle turns |
| Places found | At most five, only towns and cities, with region and country, so that five Springfields differ |
| None found, no connection | The texts of `design.md`. "Try again" also when the forecast failed |
| A place is tapped | Its name in the field, the keyboard closes, then the widget with its real weather. Only now "Add" works |
| "Add" | As for a countdown. The loaded forecast goes along |
| Rotation | All stays. After the system ended Motif, the typed text is searched again |

**The values**

- **Time and day are the city's,** with its summer time. An unknown zone becomes the phone's.
- **High and low** are of the city's day, the next times its next hours that 3 divides.
- **Celsius or Fahrenheit, 12 or 24 hours** follow the phone.
- **After 7 days** "–", up to an hour earlier. The eighth day only completes the last high and low.
- **TalkBack and VoiceOver:** "Weather in Copenhagen, 8°, drizzle, high 23°, low 0°".

**Android:** an alarm at the next start of an hour of the forecast, up to 10 minutes late. Each run first shows the stored hour, then loads. The first failure ends the loading until the next hour. Where the phone deletes alarms, Android's own hourly update comes up to 1 hour 45 minutes late.

**iPhone:** the widget gives iOS one entry for each hour of the forecast and "–" after them. iOS asks again after 3 hours, after a failure in one, and when Motif opens. A failure counts for all sizes of a copy, for a minute.

**Stored** in the folder of the widget copy, and deleted with it: city and position in `widget.json`, the last forecast in `forecast.json`, on iPhone in the App Group, with the city also in `days.json`. The newest copies stay with their city after a widget was removed: ten on iPhone, on Android the last made ready. Nothing in the backup, a log or the database. A saved state holds only the typed text.

**Names:** 13 sp, down to 10 in half steps until they fit in two lines in 2 x 2 and in one in the other sizes. A chip or capitals that don't fit become plain text.

## Points of earlier reports

- **Taken in:** old ways to connect in Swift (step 5), nobody checks if the backup flag was set (step 2), a size limit for `forecast.json` (step 2), hiding on a locked iPhone (decision 6).
- **Stay open,** because weather doesn't touch them: unchecked names of piece files, the ignored result of `put`, removing a copy by hand, `KeepWidgetsRight.kt:91`, `AddWidgetViewModel.kt:125`, `MotifApp.swift:37`.

## Steps

Check of each step: the tests of the changed modules. Each pull request ends as in part 4, and with `verifyRoborazziDebug`.

### Pull request 1: `milestone-11/5a-weather-forecast`

Hidden: `kinds` still leaves weather out.

- [x] 1. `:domain:widget`: `model/Weather.kt`, `repository/WeatherService.kt`, `rule/WeatherNow.kt` (new), `model/HomeWidget.kt`*, `model/LiveText.kt`, `rule/DaysLeft.kt`, `repository/HomeWidgetRepository.kt`*. In `core/testing` `FakeHomeWidgetRepository.kt`* (AC-10)
- [x] 2. `:data:widget`: `weather/` with `OpenMeteoWeatherService.kt`, `WeatherConnection.kt`, `HttpWeatherConnection.android.kt`, `UrlSessionWeatherConnection.ios.kt` (new), `mapper/` `JsonParts.kt`, `WeatherJson.kt`, `OpenMeteoJson.kt` (new), `WidgetJson.kt`*, `repository/FileHomeWidgetRepository.kt`*, both `di/WidgetDataModule`. Without the backup flag the folder counts as missing (AC-10, AC-11)
- [x] 3. `:core:render`: `widget/` `WeatherWidget.kt` with the city's name (the folder is full), `WidgetView.kt`, `WidgetParts.kt`, `HomeWidgetPage.kt`, `pieces/TextPieces.kt` (sky in the emoji font), `blocks/` `BlockText.kt`, `touching/NavigationBlock.kt`, `reading/` `PictureBlock.kt` and `CaptionBlock.kt`. Sizes come from the widest value, "000°", never from today's (AC-10)
- [x] 4. `:feature:widget:impl`: `homescreen/` `WidgetCopyPage.kt`*, `WidgetViews.android.kt`*, `WrittenText.android.kt`, `IosWidgetPainter.ios.kt`*, and three layouts `widget_text_*_normal.xml` (new). The four next times share their small pictures: 73 MB, not 132 (AC-10)
- [x] 5. `NetworkRulesTest`: two more files may connect. New: no file names the phone's location. The Swift rule finds `NSURLConnection`, CFNetwork, streams and sockets. "Network" in `conventions.md`, the line of `:data:widget` in `project-overview.md` (AC-11)

### Pull request 2: `milestone-11/5b-weather-sheet`, on top of 1

- [x] 6. `:domain:widget`: `usecase/KeepForecastsFresh.kt` (new, one run at a time), `KeepWidgetsRight.kt`*, `AddWidget.kt`*, `model/AddWidgetResult.kt`, `model/WidgetDays.kt`, `HomeScreen.kt`*, `di/WidgetDomainModule.kt`*. `FakeHomeScreen.kt`*, `FakeWeatherService.kt` (new). `:data:widget`: the city in `days.json`, `WidgetJson.kt`* (AC-10, AC-11)
- [x] 7. Android: `homescreen/PhoneWeather.android.kt` (new), `AndroidHomeScreen`*, `WidgetViews`*, `WidgetDescription`*, `NextDayAlarm`, and `HomeWidgetReceiver` (AC-10, AC-11)
- [x] 8. iPhone, Kotlin: `IosHomeScreen`*, `PhoneLanguage.ios.kt` with unit and clock (AC-10)
- [x] 9. iPhone, Swift: `MotifShared/WeatherPlace.swift`, `MotifWidget/` `WeatherForecast.swift`, `WeatherNow.swift` (new), `WidgetStorage.swift`, `Design.swift`* (the city tells two weather widgets apart), `WidgetEntries.swift`, `MotifWidget.swift`*. `NetworkRulesTest` allows `WeatherForecast.swift`, and only it, and `ios.md` says so (AC-10, AC-11)
- [x] 10. The sheet: `addwidget/` `WeatherForm.kt`, `WeatherCredit.kt` (new), its contract, ViewModel, screen* and preview, `di/WidgetFeatureModule.kt`*, `strings.xml`*. `:feature:detail:impl`: `ReelContract.kt`, `ReelViewModel.kt`. `DesignOfTheDayViewModel.kt`* names each result. `NetworkRulesTest` allows one file to open one address (AC-11)
- [x] 11. Docs that would be wrong: "Network" in `conventions.md`, "Weather has no..." in `plan.md`, the weather row in `design.md` (decision 2), the sheet, "Widgets on Android" and the gap of decision 8 in `project-overview.md`, ticks

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-10 | Unit, set clock | Each hour of 7 days shows its own value, then "–". Copenhagen on both days of the clock change, Kolkata, unknown zone, Fahrenheit, 12 hours | `WeatherNowTest` (new) |
| T-2 | AC-11 | Unit, both platforms, local server | Exact address and headers, no cookie comes back. Slow, 500, redirect, too large, broken: no connection | `OpenMeteoWeatherServiceTest` (new) |
| T-3 | AC-11 | Unit | Saved answers of Open-Meteo: cities only, five at most, none | the same |
| T-4 | AC-10 | Unit | City and forecast are stored, replaced and deleted with the copy. Old files are read. A damaged or too large forecast is none | `FileHomeWidgetRepositoryTest` |
| T-5 | AC-11 | Unit, set clock | No weather widget: no request. Under 3 hours: none. At 3 hours, from the future: one. After a failure: none until the next hour. Two runs at once: one request | `KeepForecastsFreshTest` (new) |
| T-6 | AC-11 | Unit | One request after the pause, none for one letter, a changed text wins over a late answer. Nothing stored before "Add" | `AddWidgetViewModelTest`, `ReelViewModelTest` |
| T-7 | AC-10 | Unit | Android: texts, sentence and alarm of this hour, the next and none. The stored hour shows before loading. iPhone: city, sky table and pieces | `WidgetViewsTest`, `HomeWidgetReceiverTest`, `IosHomeScreenTest`, `IosWidgetPainterTest` |
| T-8 | AC-10 | Pictures, both platforms | The widget in three sizes, long name, "104°", "–". The sheet: empty, places, chosen light and dark, both problems, 200% | `HomeWidgetScreenshotTest`, `AddWidgetSheetScreenshotTest` |
| T-9 | AC-11 | Unit | Each new rule finds its planted fault | `NetworkRulesTest` |
| T-10 | both | By hand, local server | Three sizes, Motif closed, an hour later, 3 hours old, no connection, 7 days old, removed. Android and iPhone send the address and headers above. The iPhone's widget keeps its forecast after 500, a redirect and a too large answer. Sheet and iPhone widget agree for Copenhagen and Kolkata | |

T-10's local address and network exception are never committed.

## Decisions

Approved: the first option of each. Pictures: `evidence/part-5/plan/`.

1. **The iPhone's widget loads its forecast itself.** Cost: one Swift file goes online, and the small rules for hours, high and low exist twice. Or only Motif does.
2. **"14:00 · Open-Meteo.com" on the widget** (pictures 6, 7). Cost: a smaller temperature, in 2 x 2 48 in place of 54 sp. Or only in the sheet: then a late hour on Android looks like now.
3. **The link opens `https://open-meteo.com/en/licence`.** It names GeoNames too. Cost: a page of legal text. Or the front page. Open-Meteo asks for a link next to its data. The widget shows only the name, because a tap opens Motif.
4. **The search starts while typing.** Cost: unfinished names are sent. Or only with the keyboard's search key: one tap more.
5. **The phone's language goes along with the city's name,** and each request names the app, "Motif", in place of the phone's model. Without the language "Thành phố Hồ Chí Minh" isn't found. Or always English.
6. **Locked iPhone: weather can hide,** like a countdown, because a city may tell where somebody lives. Or always visible.
7. **One last request after removing an iPhone widget** is accepted.
8. **A gap in AC-10:** after Motif was swiped away, some Android phones run nothing until it is opened. The old hour then stays, also after 7 days. Month and countdown have the same gap.

**New texts:** the line of decision 2, the sentence for TalkBack and "Weather in Copenhagen, no forecast", "Weather in Copenhagen" in "Edit Widget", "Loading", "No app on this phone can open the page.", and nine words from clear sky to thunderstorm.

## Risks

- **Open-Meteo may end its free service:** "No forecast".
- **An emulator never freezes Motif or deletes its alarms.** The times above are the good case.

**Only a real phone can show:** late hours and a night in Doze on Android. On iPhone how often iOS asks, the locked screen and StandBy.

## Checks

Pull request 1:

- [x] Review
- [x] Testing
- [x] Security testing

Pull request 2:

- [x] Review
- [x] Testing
- [x] Security testing

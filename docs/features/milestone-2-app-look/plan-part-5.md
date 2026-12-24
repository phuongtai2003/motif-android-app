# Milestone 2, part 5: Appearance plan

Status: Approved

Approved by the developer on 23 December 2026.

Part 5 of `parts.md`, in seven pull requests: 5a, 5b, 5c, 5c2, 5c3, 5d and 5d2, and 5e and 5f, which fix what the test of the part found. It completes AC-4, AC-6, AC-7, AC-9 to AC-22, AC-26 and AC-30.

Written before parts 1 to 4 were built. The builder reads the built code first and follows it where a name differs from this plan.

## Checked against the built code

On 24 December 2026, after part 4 was merged, the plan was compared with the code. The approach holds. These points changed:

- **5c is cut in two.** Its estimate was at the limit of 400 lines. The screen is built and added to the app with no button that leads to it. The button in Feed is its own pull request. When the screen was built it had 511 lines, so it was cut once more: 5c is the key and the ViewModel, 5c2 the screen, 5c3 the button in Feed.
- **5d is cut in two before it is built**, because 5c showed that the estimates of this part are too low. 5d holds the preview tiles, the wide layout and the size pictures. 5d2 holds the touch target tests, the flow and the review.
- **`:core:testing` is a pure Kotlin module**, so the check of step 1 is `:core:testing:assemble`.
- **`ColorCloudsTest` also runs over every `ColorTheme`**, as `ColorSchemesTest` does. Both run over the four own themes only, because "Dynamic" has no fixed colors (step 4).
- **`lightScheme()` and `darkScheme()` are `internal`** in `:core:designsystem`. The swatch of a theme needs that theme's `primaryContainer`, so step 10 adds one public way to get it.
- **`SwatchButton` only draws a check.** "Dynamic" needs the wallpaper icon while it is not picked. When it is picked it shows the check, as every picked swatch does (AC-7).
- **Appearance gets the two usual pictures**, light and dark, in step 10, as `conventions.md` asks for every screen.
- **T-6 is one start, not ten.** The testing budget in `preferences.md` is from 24 December 2026 and allows each check once.
- **`MotifApp.kt` has a KDoc comment.** Step 5 changes the file and removes it, as `preferences.md` asks.

## Approach

- The choices are three small values: the mode, the theme for light mode and the theme for dark mode. A new domain module names them, a new data module stores them in Preferences DataStore, and nothing else knows about DataStore.
- `:app` reads the choices once at the top and gives them to `MotifTheme`. Every screen below only knows the theme it is drawn in. So a change shows at once, with no restart.
- The start waits for the choices. The system's splash screen stays until they are read, so no frame in a wrong theme is drawn.
- `:core:datastore` from the brief is not created yet. It would hold nothing but one function with one user. It comes when a second module stores settings.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`. `S` is `feature/settings/impl/K/feature/settings/impl` and `ST` is `feature/settings/impl/T/feature/settings/impl`.

## Architecture

```mermaid
flowchart TD
    app[":app<br/>CHANGED: MainViewModel, splash, system bars"]
    impl[":feature:settings:impl<br/>NEW: Appearance screen"]
    api[":feature:settings:api<br/>NEW: AppearanceNavKey"]
    feed[":feature:feed:impl<br/>CHANGED: Appearance button"]
    domain[":domain:settings<br/>NEW: Appearance, AppearanceRepository"]
    data[":data:settings<br/>NEW: DataStoreAppearanceRepository"]
    model[":core:model<br/>CHANGED: ThemeMode, DYNAMIC"]
    design[":core:designsystem<br/>CHANGED: wallpaper colors"]
    store[("DataStore file<br/>three names")]

    app --> impl
    app --> data
    app --> domain
    app --> design
    feed --> api
    impl --> api
    impl --> domain
    impl --> design
    data --> domain
    data --> store
    domain --> model
    design --> model
```

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Activity as MainActivity
    participant VM as MainViewModel
    participant Repo as AppearanceRepository
    participant Store as DataStore
    participant Screen as AppearanceScreen

    Activity->>VM: opens
    VM->>Repo: observeAppearance()
    Repo->>Store: read
    Note over Activity: the splash screen stays
    alt a stored theme name is unknown, or nothing is stored
        Store-->>Repo: unknown or empty
        Repo-->>VM: Lime Soda for that list
    else
        Store-->>Repo: names
        Repo-->>VM: Appearance
    end
    VM-->>Activity: first frame in the stored theme
    User->>Screen: picks Blueberry in the dark list
    Screen->>Repo: setDarkTheme(BLUEBERRY)
    Repo->>Store: write
    Store-->>VM: new Appearance
    VM-->>User: the app changes at once, if dark mode is in use
```

## Data and API

```kotlin
// :core:model
enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class ColorTheme { LIME_SODA, BUBBLEGUM, TANGERINE, BLUEBERRY, DYNAMIC }

// :domain:settings
data class Appearance(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val lightTheme: ColorTheme = ColorTheme.LIME_SODA,
    val darkTheme: ColorTheme = ColorTheme.LIME_SODA,
)

interface AppearanceRepository {
    fun observeAppearance(): Flow<Appearance>
    suspend fun setMode(mode: ThemeMode)
    suspend fun setLightTheme(theme: ColorTheme)
    suspend fun setDarkTheme(theme: ColorTheme)
}

// :data:settings
internal class DataStoreAppearanceRepository @Inject constructor(dataStore: DataStore<Preferences>) : AppearanceRepository

// :feature:settings:api
@Serializable
data object AppearanceNavKey : NavKey

// :feature:settings:impl
fun EntryProviderScope<NavKey>.appearanceEntry(navigator: Navigator)
internal data class AppearanceUiState(val appearance: Appearance = Appearance())

// :app
internal data class MainUiState(val appearance: Appearance? = null)
```

The three values are stored under the keys `mode`, `light_theme` and `dark_theme`, each as the name of its enum. The names of the enums are therefore part of the stored data and must not be changed later.

## Behavior

- **First start:** mode System, and Lime Soda in both lists.
- **Unknown or damaged data:** an unknown name counts as the default of its list. A damaged file is replaced by an empty one, and a file that the disk cannot read counts as empty, so the app starts with its defaults in both cases.
- **Start:** until the choices are read, the content is empty and a listener stops the first frame, which keeps the system's splash screen. The splash screen itself still follows the phone's mode and not the app's.
- **System bars:** their icons follow the mode of the app and not of the phone. They are set again when the mode changes.
- **Dynamic:** `dynamicLightColorScheme` and `dynamicDarkColorScheme` of Material 3. They need Android 12, which is the lowest version the app supports. A new wallpaper rebuilds the activity, and the colors follow.
- **Opening a screen:** the navigation library fades for a fixed 700 ms. AC-19 wants the timing of the theme, so `NavDisplay` gets a fade with the effects spec of the motion scheme.
- **Appearance screen:** top bar with Back, two preview tiles, the mode as `ChoiceButtons`, and two rows of `SwatchButton`: the four own themes and then Dynamic, with a wallpaper icon. The name of the picked theme stands next to the heading of its list. From 600 dp the tiles are on the left and the groups on the right.
- **Preview tile:** drawn in its own `MotifTheme`, for light mode or dark mode, whatever the app shows. It holds three stickers, a chip, a button and a slider inside `DisplayOnly`. When a pick changes, the colors the tile uses move with the default effects spec. The app itself changes at once.
- **"Remove animations":** Compose reads the animator scale of the system, so all of the above ends at once. This was read in the source of Compose UI and is seen on the emulator in 5d.

## Steps

### PR 5a: `milestone-2/5a-appearance-storage`

- [x] 1. Add `:domain:settings` with `Appearance` and the repository interface, `ThemeMode`, and `FakeAppearanceRepository` (AC-11)
      Files: `settings.gradle.kts`, `domain/settings/build.gradle.kts` (new), `domain/settings/K/domain/settings/Appearance.kt` (new), `AppearanceRepository.kt` (new), `core/model/K/core/model/ThemeMode.kt` (new), `core/testing/build.gradle.kts`, `core/testing/K/core/testing/FakeAppearanceRepository.kt` (new)
      Check: `./gradlew :domain:settings:assemble :core:testing:assemble`
- [x] 2. Add `:data:settings` with DataStore. Tests first, on a real file in a temporary folder (AC-11, AC-14, AC-16)
      Files: `gradle/libs.versions.toml`, `data/settings/build.gradle.kts` (new), `data/settings/K/data/settings/DataStoreAppearanceRepository.kt` (new), `SettingsDataModule.kt` (new), `data/settings/T/data/settings/DataStoreAppearanceRepositoryTest.kt` (new)
      Check: `./gradlew :data:settings:test`
- [x] 3. Add both modules to the module map
      Files: `docs/project-overview.md`
      Check: `./gradlew check`

### PR 5b: `milestone-2/5b-app-appearance`

- [x] 4. Add `DYNAMIC` to `ColorTheme` and its wallpaper colors to `MotifTheme` (AC-10)
      Files: `core/model/K/core/model/ColorTheme.kt`, `core/designsystem/K/core/designsystem/MotifTheme.kt`, `ColorSchemes.kt`, `ColorSchemesTest.kt`, `ColorCloudsTest.kt`
      Check: `./gradlew :core:designsystem:test`
- [x] 5. Add `MainViewModel`, and give the stored choices to `MotifTheme` (AC-12, AC-13)
      Files: `app/build.gradle.kts`, `app/K/MainViewModel.kt` (new), `MainUiState.kt` (new), `MainActivity.kt`, `MotifApp.kt`, `app/T/MainViewModelTest.kt` (new)
      Check: `./gradlew :app:test`
- [x] 6. Hold the splash screen until the choices are read, and set the icons of the system bars from the app's mode (AC-15, AC-21)
      Files: `app/K/MainActivity.kt`
      Check: on the emulator with the phone in light mode and "Dark" stored, a screen recording of the start shows no light frame of the app
- [x] 7. Take the timing of the screen change from the motion scheme (AC-19)
      Files: `app/K/MotifApp.kt`
      Check: `./gradlew check`

### PR 5c: `milestone-2/5c-appearance-viewmodel`

- [x] 8. Add `:feature:settings:api` with its key and its ABI dump
      Files: `settings.gradle.kts`, `feature/settings/api/build.gradle.kts` (new), `feature/settings/api/K/feature/settings/api/AppearanceNavKey.kt` (new), `feature/settings/api/api/api.api` (new, made by `./gradlew updateKotlinAbi`)
      Check: `./gradlew checkKotlinAbi`
- [x] 9. Add the ViewModel with one function for each choice. Tests first (AC-12, AC-13)
      Files: `feature/settings/impl/build.gradle.kts` (new), `S/AppearanceUiState.kt` (new), `S/AppearanceViewModel.kt` (new), `ST/AppearanceViewModelTest.kt` (new)
      Check: `./gradlew :feature:settings:impl:test`

### PR 5c2: `milestone-2/5c2-appearance-screen`

- [x] 10. Build the screen with the three groups, and add it to the app. No button leads to it yet. The preview tiles come in 5d (AC-7, AC-9, AC-18)
      Files: `S/AppearanceScreen.kt` (new), `S/ThemeList.kt` (new), `S/AppearanceEntry.kt` (new), `feature/settings/impl/src/main/res/values/strings.xml` (new), `ST/AppearanceScreenTest.kt` (new), `ST/AppearanceScreenScreenshotTest.kt` (new, 2 pictures), `core/designsystem/K/core/designsystem/SwatchButton.kt`, `ColorSchemes.kt`, `app/build.gradle.kts`, `app/K/MotifApp.kt`, `docs/project-overview.md`
      Check: `./gradlew check`

### PR 5c3: `milestone-2/5c3-feed-opens-appearance`

- [x] 11. Open it from Feed (AC-17)
      Files: `feature/feed/impl/build.gradle.kts`, `FeedEntry.kt`, `FeedScreen.kt`, `strings.xml` and `FeedScreenTest.kt` of Feed, Feed pictures again
      Check: `./gradlew check`. On the emulator, pick each mode and each theme

### PR 5d: `milestone-2/5d-appearance-preview`

- [x] 12. Add the two preview tiles and the wide layout (AC-30)
      Files: `S/PreviewTile.kt` (new), `S/AppearanceScreen.kt`, `ST/AppearanceScreenTest.kt`
      Check: `./gradlew :feature:settings:impl:test`
- [x] 13. Hold Appearance in pictures at every size of AC-22, in light and in dark mode. Look through the pictures of all three screens for text that is cut (AC-22)
      Files: `ST/AppearanceSizesScreenshotTest.kt` (new), 16 new pictures
      Check: `./gradlew check`
### PR 5d2: `milestone-2/5d2-appearance-proof`

- [x] 14. Add touch target tests for the three screens (AC-20)
      Files: `ST/AppearanceScreenTest.kt`, `FeedScreenTest.kt`, `DetailScreenTest.kt`
      Check: `./gradlew test`
- [x] 15. Add the flow: pick Dark and Blueberry, stop the app, open it again, see both picks, then set the defaults again (AC-14, AC-17, AC-18)
      Files: `.maestro/appearance.yaml` (new), `.claude/rules/conventions.md` (command table)
      Check: the flow passes on the emulator
- [x] 16. Compare every control of the four screens with the component `design.md` names, and the three titles with their styles. Read the permissions of the release build (AC-4, AC-6, AC-26)
      Files: none, or a fix in this pull request
      Check: `./gradlew :app:processReleaseMainManifest` shows no new permission and no `INTERNET`

### PR 5e: `milestone-2/5e-stage-touch-targets`

- [x] 17. Give every control of a design 48 dp to the touch at any scale of the stage. No template and no picture changes (AC-20)
      Files: `core/render/src/main/kotlin/dev/taiphuong/motif/core/render/DesignFrame.kt`, `core/render/src/test/kotlin/dev/taiphuong/motif/core/render/DesignFrameTest.kt`
      Check: `./gradlew :core:render:test`, then `./gradlew verifyRoborazziDebug` with no changed picture, then one tap on the emulator

### PR 5f: `milestone-2/5f-phrase-touch-targets`

- [x] 18. Give every phrase of the prompt 48 x 48 dp to the touch. The look does not change (AC-20)
      Files: `feature/detail/impl/src/main/kotlin/dev/taiphuong/motif/feature/detail/impl/PromptText.kt`, `PromptTextTest.kt` and `DetailScreenTest.kt` of the same module
      Check: `./gradlew :feature:detail:impl:test`, then `./gradlew verifyRoborazziDebug` with no changed picture

## Changes to the plan

- **5a, step 2:** the function that opens the DataStore file is in its own file, `SettingsDataStore.kt`. The Hilt module and the tests both call it, so the test with a damaged file runs the code the app uses.
- **5a, step 2:** a read error of the disk (`IOException`) also gives the defaults, with one more test under T-3. From 5b the app's start waits for this value, so the error would stop every start.
- **5b, step 4:** `lightScheme()` and `darkScheme()` take a `Context`, because the wallpaper colors need one. So `ColorSchemesTest` now runs with Robolectric. The four own themes of both tests are in one new test file, `OwnColorSchemes.kt`.
- **5b, step 5:** the rule "the theme in use is the one of the mode" is in `Appearance` in `:domain:settings`, as `usesDarkMode` and `themeInUse`. Its half of T-4 is in the new `AppearanceTest`.
- **5b, step 6:** `MainActivity` reads the phone's mode in the composition. So a change of the phone's settings that does not rebuild the activity also sets the icons of the system bars again.
- **5b, step 6, known:** in the recording the status bar icons stay dark for about 0.2 to 0.3 s while the system's splash screen leaves, and then turn white. The call in `onCreate` follows the phone, and the call with the app's mode comes with the first composition of the app, before its first frame is drawn. So the order of the code explains why they start dark, but not the whole delay. The rest is probably the system's own handover from the splash screen, which was not checked.
- **5b, step 6:** the listener that stops the first frame is a small composable in `MainActivity.kt`, on screen only while there is no appearance. It leaves in the same frame in which the app's screens arrive, so no empty frame can come between.
- **5b, step 7:** the fade is set for opening a screen and for Back. The back swipe keeps the library's own animation, as `design.md` says ("The system's own").
- **5c, step 9:** `AppearanceUiState` holds `appearance: Appearance? = null`, as `MainUiState` does, and not the defaults. Until the stored picks are read the screen shows only its top bar, so it never opens on the default picks and then moves to the stored ones.
- **5c2, step 10:** the public way to a theme's colors is `ColorTheme.colorScheme(darkTheme)` in `ColorSchemes.kt`. `MotifTheme` had the same choice between the light and the dark scheme in it and now calls this function.
- **5c2, step 10:** `SwatchButton` gets an optional `unselectedIcon`. The theme swatches are 48 dp, as `design.md` says, set from outside with a size modifier. The swatches of the color picker stay at 40 dp.
- **5c3, step 11:** the test with a cutout at the side now measures the Appearance button and not "Model benchmark", because Appearance is the action nearest to the edge.
- **5c3, step 11, known:** when the mode changes on Appearance, the background of the top bar follows about 0.2 s after the rest of the screen. Material's `TopAppBar` animates its own container color. `design.md` says the app does not animate its colors and AC-12 says "at once", so 5d fixes it: it changes `AppearanceScreen.kt` anyway.
- **5d, fix of the top bar:** the bar's own container is transparent, and the bar gets the theme's `background` with a background modifier. Material has no color to animate, and the content still ends at the bar when it scrolls.
- **5d, step 12:** a tile is drawn in a `MaterialTheme` with the scheme of its theme and not in a `MotifTheme`, because the tile needs a scheme whose colors move. It takes the motion, the shapes and the text styles from the `MotifTheme` around it. It moves eight colors: all that its parts use.
- **5d, step 12:** the words "Cards" on the chip and "Copy" on the button come from the drawing in `design.md`. The table of words there names only "Light" and "Dark". At 360 and 600 dp wide and at 200% font size the button stands under the chip, because a tile is too narrow for both.
- **5d, step 12:** "Light" and "Dark" are now on the screen twice, as a tile's label and as a mode. So the test of the picked mode, and the flow of step 15, must ask for the one that can be selected.
- **5d2, step 14:** the test also checks that no two controls share a part of their touch targets. Compose reports at least 48 dp for everything that can be clicked, so the size alone would prove little.
- **5d2, step 14:** the sliders are proven by touch, in `EdgeSafeSliderTest`. A slider is 44 dp high as laid out, and Compose reports that size for it, but it takes a finger up to 24 dp above and below its middle. Every slider of Detail is an `EdgeSafeSlider`.
- **5d2, step 14:** the label and value of the token sliders were already held by "every token of the template has one labeled control and no other token has one" in `DetailScreenTest`. The three color sliders are new, in `ColorPickerTest`. Feed has no slider, and the ones in the preview tiles take no touch and are not read.
- **5d2, step 14:** the check is a small file `TouchTargets.kt` in each of the three modules, because `:core:testing` is pure Kotlin and can't use Compose.
- **5d2, step 15:** in Maestro a mode is marked as checked on its button and not on its label, so the flow asks for the checked element that contains "Dark".
- **5e, added on 24 December 2026:** the test of the part found two things on Detail below 48 dp (P-1 of `test-report-part-5.md`): the Play button of a design on the stage, 34 dp on a phone, and the phrases of the prompt, 24 dp. The developer decided that both are fixed and not accepted as exceptions.
- **5e, step 17, the cause:** Compose gives a small control 48 dp to the touch by itself, but it measures the 48 dp with the density of the control. `DesignFrame` draws a design with a smaller density, so on a phone the 48 dp became 29 dp, less than the button. The fix is in `DesignFrame`: it gives the design a `ViewConfiguration` whose smallest touch target is 48 dp of the screen. No template changes, so AC-3 holds. `requirements.md` puts `:core:render` out of scope; this one file is changed because the developer asked for the fix.
- **5e, step 17, known:** where two controls of a design are closer than their touch targets, the targets overlap in the gap, and Compose gives the tap to the nearer control. The two buttons of `cta_button_01` are 16 dp of the design apart. Their distance belongs to the design and does not change.
- **5e, step 17:** the 48 dp are divided by a scale of at least 0.01. A stage with no height has the scale 0, and dividing by it gave the controls touch bounds that are not a number.
- **5f, added on 24 December 2026:** the developer chose how the phrases reach 48 dp: a larger touch area, with the look as it is. Not chosen were lines of text 48 dp apart, which make the Prompt card about twice as high, and a row of chips under the text.
- **5f, step 18, the rule:** the touch area of a phrase is its box on each line, grown evenly to at least 48 x 48 dp and then moved, not cut, so that it lies inside the text. A tap goes to the phrase whose area holds it. When several areas hold it, the phrase whose box is nearest to the tap gets it, so a tap right on a phrase always selects that phrase.
- **5f, step 18, known:** a tap on plain words right above or below a phrase now selects that phrase. Two phrases on lines above each other share a part of their areas, because the lines are 24 dp apart. A prompt of one line would give a phrase only the height of the text; the shortest prompt of the sample designs has 571 characters, so this does not occur.
- **5f, step 18:** a tap on the box of a phrase is decided as before. The larger touch areas, and the nearest box among them, only count when no box holds the tap. So on the edge that two phrases above each other share, the lower one still gets the tap.

## Review of step 16

On 24 December 2026, by reading the code. Every control is the component `design.md` names. Paths are inside the module of the screen, or in `:core:designsystem` where marked (ds).

| Screen | Control | Component in `design.md` | Component in code | Same |
|---|---|---|---|---|
| Feed | Top bar | `LargeFlexibleTopAppBar` | `LargeFlexibleTopAppBar`, `FeedScreen.kt` | Yes |
| Feed | Title | `headlineMediumEmphasized`, rounded | The same, `FeedScreen.kt`; rounded in `Type.kt` (ds) | Yes |
| Feed | Appearance | `FilledTonalIconButton` in `tertiaryContainer`, sticker shape | The same, `FeedScreen.kt` | Yes |
| Feed | Model benchmark | `IconButton` | `IconButton`, `FeedScreen.kt` | Yes, see note 1 |
| Feed | Design | `Card` with a click, `DesignFrame` | The same, `FeedDesignCard.kt` | Yes |
| Detail | Top bar | `TopAppBar` | `TopAppBar`, `DetailTopBar.kt` | Yes |
| Detail | Title | `titleLargeEmphasized`, rounded | The same, `DetailTopBar.kt`; rounded in `Type.kt` (ds) | Yes |
| Detail | Back | `FilledTonalIconButton` in `secondaryContainer` | The same, its default color, `BackButton.kt` (ds) | Yes |
| Detail | Expand, Collapse | `FilledTonalIconButton` in `tertiaryContainer`, sticker shape | The same, `DetailTopBar.kt` | Yes |
| Detail | Size, Font, Press | Connected `ButtonGroup` of `ToggleButton` | `ToggleButton` in a `Row` with `ButtonGroupDefaults`, `ChoiceButtons.kt` (ds) | Yes, see note 2 |
| Detail | Prompt and control cards | `Card` | `Card`, `Panel.kt` | Yes |
| Detail | Copy | `SplitButtonLayout` | `SplitButtonLayout`, `CopyButton.kt` | Yes |
| Detail | Include screen sizes | A menu with a checkable item, vibrant colors | `DropdownMenu` with `CheckableDropdownMenuItem`, `CopyButton.kt` | Yes |
| Detail | Phrases | One text with span styles and one tap handler | The same, `PromptText.kt` | Yes |
| Detail | Color row | No component named: swatch, value pill and an arrow icon that turns | A clickable `Row` with an `Icon`, `ColorRow.kt` | Yes |
| Detail | Token and color sliders | `Slider`, for a color with its own track | `Slider` with the stock thumb and `SliderDefaults.Track`, `EdgeSafeSlider.kt` | Yes |
| Detail | Hex | `OutlinedTextField` | `OutlinedTextField`, `ColorPicker.kt` | Yes |
| Detail | Swatches | Round button, `Cookie9Sided` and a check when it is the open color | Selectable `Surface`, `SwatchButton.kt` (ds) | Yes |
| Appearance | Top bar | `TopAppBar` | `TopAppBar`, `AppearanceScreen.kt` | Yes |
| Appearance | Title | `titleLargeEmphasized`, rounded | The same, `AppearanceScreen.kt`; rounded in `Type.kt` (ds) | Yes |
| Appearance | Back | Back, as on Detail | `BackButton.kt` (ds) | Yes |
| Appearance | Preview tiles | `Card` with stickers, a chip, a filled button and a slider | `Card`, `Sticker`, `AssistChip`, `Button`, `Slider`, `PreviewTile.kt` | Yes |
| Appearance | Mode | Connected `ButtonGroup` of three `ToggleButton` | As Size on Detail, `ChoiceButtons.kt` (ds) | Yes, see note 2 |
| Appearance | Themes | New swatch, 48 dp | Selectable `Surface` of 48 dp, `ThemeList.kt` and `SwatchButton.kt` (ds) | Yes |
| Test screen | Top bar, Back | `TopAppBar` with Back | `TopAppBar` with `BackButton`, `BenchmarkScreen.kt` | Yes |
| Test screen | Panels | `Card` | `Card`, `BenchmarkScreen.kt` | Yes |
| Test screen | Run, Cancel | `Button`, `OutlinedButton` | The same, `BenchmarkScreen.kt` | Yes |
| Test screen | Progress | Wrapped `LoadingIndicator` | `MotifLoadingIndicator`, `ExperimentalMaterial.kt` (ds) | Yes |
| Test screen | Settings | `Switch` with a check icon in its thumb | The same, `BenchmarkScreen.kt` | Yes |

1. The component is the one named. The color table of `design.md` gives a plain icon button a `surfaceContainerHighest` background, and the stock `IconButton` has none. It was built and tested this way in part 2, and only developers see it. Not changed.
2. The group is a `Row` and not the composable `ButtonGroup`, as `plan-part-3.md` decided under "Decisions to check". The buttons, their shapes and the gap are Material's.

- **Permissions (T-20):** `app/build/intermediates/merged_manifest/release/processReleaseMainManifest/AndroidManifest.xml` asks for one permission, `dev.taiphuong.motif.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. It is the app's own, with protection level `signature`, and comes from `androidx.core`. There is no `INTERNET`.
- **Animations (T-15):** `tween(` and `spring(` are not in the main code of `:app` or of a feature.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-11 | Unit | Given nothing stored, then the mode is System and both lists are on Lime Soda | `DataStoreAppearanceRepositoryTest` |
| T-2 | AC-14 | Unit | Given three stored picks, when the file is opened by a new repository, then it gives the same three | `DataStoreAppearanceRepositoryTest` |
| T-3 | AC-16 | Unit | Given a stored light theme "PAPER" and a stored dark theme "BLUEBERRY", then light is Lime Soda and dark is Blueberry. Given a damaged file, then the defaults. Given a file that cannot be read, then the defaults | `DataStoreAppearanceRepositoryTest` |
| T-4 | AC-12, AC-13 | Unit | Given light on Tangerine and dark on Blueberry, when the mode changes, then the state holds both, and the theme in use is the one of the mode | `MainViewModelTest`, `AppearanceTest` |
| T-5 | AC-15 | Unit | Given a repository that has not answered, then the state has no appearance | `MainViewModelTest` |
| T-6 | AC-15 | Manual, emulator | Given "Dark" stored and the phone in light mode, when the app starts, then the recording has no light frame of the app after the splash screen. One start | Evidence folder |
| T-7 | AC-10 | Manual, emulator | Given Dynamic, when the wallpaper changes, then the app's colors change. An own theme does not | Evidence folder |
| T-8 | AC-9, AC-18 | UI | Given Appearance, then each list shows Lime Soda, Bubblegum, Tangerine, Blueberry and Dynamic in this order, with its own pick selected | `AppearanceScreenTest` |
| T-9 | AC-7 | UI | Given a picked theme and a picked mode, then each has a check icon and is read as selected | `AppearanceScreenTest` |
| T-10 | AC-12, AC-13 | Unit | Given Appearance, when a dark theme is picked, then only the dark theme is stored | `AppearanceViewModelTest` |
| T-11 | AC-17 | UI | Given Feed, when Appearance is tapped, then its click is called | `FeedScreenTest` |
| T-12 | AC-14, AC-17, AC-18 | End to end | Given picks, when the app is stopped and opened again, then they are still selected. Back returns to Feed | `.maestro/appearance.yaml` |
| T-13 | AC-30 | UI | Given a new pick in the list of the mode that is not in use, then the tile of that list reaches the new colors and the other tile does not change | `AppearanceScreenTest` |
| T-14 | AC-19, AC-30 | Manual, emulator | Given "Remove animations", then a color row, a swatch, a tile and a screen change with no steps in between | Evidence folder |
| T-15 | AC-19 | Review | Given a search for `tween(` and `spring(` in the app and the features, then nothing is found | Pull request 5d |
| T-16 | AC-20 | UI | Given Feed, Detail and Appearance, then every node that can be tapped is at least 48 x 48 dp to the touch, and each slider reads its label and value | The three screen tests |
| T-17 | AC-21 | Manual, emulator | Given light and dark mode against a phone in the other mode, then the icons of both bars can be read and no control lies under them, with gestures and with three buttons | Evidence folder |
| T-18 | AC-22 | Screenshot | Given each size and both modes, then the three screens look like their baselines and nothing is cut | `AppearanceSizesScreenshotTest`, `FeedSizesScreenshotTest`, `DetailSizesScreenshotTest` |
| T-19 | AC-4, AC-6 | Review | Given `design.md`, then each control is the component it names, and the three titles use the rounded styles | Pull request 5d |
| T-20 | AC-26 | Build | Given the merged manifest of the release build, then it has no new permission and no `INTERNET` | `./gradlew :app:processReleaseMainManifest` |
| T-21 | AC-20 | UI | Given a design drawn at half its size, then its Play button is at least 48 x 48 dp of the screen to the touch, and a touch 22 dp beside its middle plays | `DesignFrameTest` |
| T-22 | AC-20 | Manual, emulator | Given "Tidal Glass" on Detail, when the user taps 22 dp beside the middle of Play, then it plays | Evidence folder |
| T-23 | AC-20 | Unit | Given a phrase box 24 dp high, then a touch 20 dp above or below its middle finds it and a touch 30 dp away finds nothing. Given two phrases above each other, then a touch on one finds that one. Given a phrase in the first line at the left edge, then its 48 x 48 dp lie inside the text | `PromptTextTest` |
| T-24 | AC-20 | UI | Given a prompt with plain words below a phrase, when the user touches the line below the phrase, 20 dp under its middle, then its token is asked for. A touch far from every phrase still does nothing | `DetailScreenTest` |
| T-25 | AC-20 | Manual, emulator | Given "Tidal Glass" on Detail, when the user taps plain words 20 dp above or below the middle of a phrase, then the phrase is highlighted | Evidence folder, in the test of the part |

## Decisions to check

- **`:core:datastore` is left out for now**, although the brief lists it. One function with one user would be a module with no value.
- **The fade between screens changes** from the library's 700 ms to the timing of the theme. `design.md` said the transition stays unchanged, but AC-19 asks for this. The line in `design.md` is corrected.
- **The splash screen follows the phone's mode.** With the phone in light mode and the app on "Dark", a light splash screen is followed by a dark app. The requirements already accept the splash screen as it is.
- **The preview tile moves only the colors it uses**, about ten of the 48.

## Needs approval

Nothing is open. The developer agreed on 23 December 2026 to the new library `androidx.datastore:datastore-preferences:1.3.0`. No permission is added.

## Risks

- **Holding the splash screen without a library** is done with a listener that stops the first frame. The official page that was read shows only the version with a library. If the platform way does not hold on the emulator, the choice goes back to the developer: the library `core-splashscreen`, or a short wait in `onCreate`.
- **This is the part with the most new modules**, four at once. That is why storage (5a) and the screen (5c and 5c2) are apart: each brings two.
- **"Dynamic" can have weak contrast.** Its colors come from Android and are not checked by a test, as `design.md` says.

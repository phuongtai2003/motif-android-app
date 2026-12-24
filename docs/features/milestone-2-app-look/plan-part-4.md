# Milestone 2, part 4: color picker and slider ends plan

Status: Approved

Approved by the developer on 23 December 2026.

Part 4 of `parts.md`, in five pull requests: 4a, 4b, 4b2, 4c and 4d. It completes AC-29, AC-36, AC-37, AC-38, AC-39 and AC-40.

AC-40 was added on 24 December 2026, by a decision of the developer (decision 17 in `requirements.md`). Step 5a and T-15 build and test it.

Written before parts 1 to 3 were built. The builder reads the built code first and follows it where a name differs from this plan.

## Approach

- One slider composable for all of Detail. It keeps Android's back gesture off the thumb, and it can take a track of its own. So the fix for the slider ends is written once, and the color sliders get it for free.
- The color picker is the color editor of Milestone 1 with the hex field moved to the top, a preview next to it, colored tracks and a swatch row. It still keeps hue, saturation and brightness in its own state while it is open, because gray and black have no hue to read back.
- The colors of the tracks and of the swatches come from plain functions, which unit tests check without a screen.
- The swatches are worked out once, when the design opens. They need no storage.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`. `D` is `feature/detail/impl/K/feature/detail/impl` and `DT` is `feature/detail/impl/T/feature/detail/impl`.

## Architecture

```mermaid
flowchart TD
    controls["ControlPanels.kt<br/>CHANGED: uses EdgeSafeSlider"]
    slider["EdgeSafeSlider.kt<br/>NEW: back gesture off the thumb"]
    picker["ColorPicker.kt<br/>NEW, replaces the editor in ColorEditor.kt"]
    tracks["ColorTracks.kt<br/>NEW: gradient of each slider"]
    math["ColorMath.kt<br/>unchanged"]
    swatch["SwatchButton.kt in :core:designsystem<br/>NEW: round, or a cookie with a check"]
    experimental["ExperimentalMaterial.kt<br/>CHANGED: morph between two shapes"]
    vm["DetailViewModel, DetailUiState<br/>CHANGED: swatches"]
    names[":domain:design colorName<br/>unchanged"]
    screen["DetailScreen.kt<br/>CHANGED: low window with keyboard"]

    controls --> slider
    controls --> picker
    picker --> slider
    picker --> tracks
    picker --> swatch
    picker --> math
    picker --> names
    swatch --> experimental
    screen --> controls
    screen --> vm
```

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Picker as ColorPicker
    participant Screen as DetailScreen
    participant VM as DetailViewModel

    User->>Picker: opens a color row
    Picker-->>User: preview, hex field, three sliders, swatches
    alt drags a slider or taps a swatch
        Picker->>Picker: new hue, saturation, brightness and hex text
        Picker->>Screen: SetToken(name, color)
        Screen->>VM: onAction
        VM-->>Screen: new recipe and prompt
        Screen-->>User: design, prompt and tracks change
    else types a valid hex value
        Picker->>Screen: SetToken(name, color)
    else types a value that is not valid
        Picker-->>User: error text under the field, nothing else changes
    end
```

## Data and API

```kotlin
// :feature:detail:impl, all internal
@Composable
fun EdgeSafeSlider(value: Int, range: IntRange, onValueChange: (Int) -> Unit, modifier: Modifier, trackColors: List<Color>? = null)

fun thumbExclusion(thumb: LayoutCoordinates, touchWidth: Float): Rect

@Composable
fun ColorPicker(hex: String, swatches: List<String>, onHexChange: (String) -> Unit)

fun hueTrack(): List<Color>
fun saturationTrack(color: Hsv): List<Color>
fun brightnessTrack(color: Hsv): List<Color>

data class DetailUiState(/* as today */ val swatches: List<String> = emptyList())

fun Recipe.distinctColors(): List<String>

// :core:designsystem
@Composable
fun SwatchButton(color: Color, isSelected: Boolean, description: String, onClick: () -> Unit, modifier: Modifier = Modifier)
```

## Behavior

- **Slider ends:** the area around the thumb, 48 dp wide and as high as the thumb, is reported with `Modifier.systemGestureExclusion`. The area is cut to the part of the thumb that is on the screen. This matters: the version of the modifier that takes a function does not cut it, and the thumb of a slider that was scrolled away would keep back from working next to the stage.
- **A swipe from the screen edge** that does not start on a thumb goes back, as everywhere.
- **Picker, from the top:** a preview of 56 dp next to the hex field, then Hue, Saturation and Brightness with their value pills, then "From this design" and the swatches.
- **Tracks:** Hue shows every hue. Saturation runs from gray to the full color at the current hue and brightness. Brightness runs from black to the full color at the current hue and saturation. The gradient is one color ramp over the whole width, and the thumb is `onSurface` with the stock gap on both sides.
- **Swatches:** the different colors of the finished recipe when Detail opened, in the order of the color rows, five at most. Two colors that differ only in capital letters are one color. They do not change while the user edits.
- **The swatch equal to the open color** is a cookie with a check icon, in black or white, whichever has more contrast. A swatch is read as "deep teal, #0E3A4A" with whether it is selected.
- **Phone in landscape with the keyboard open** (window under 480 dp high): the top bar and the size group hide, the picker scrolls the hex field to the top of the right half, and the stage keeps the left half. All of it comes back when the keyboard closes.
- **A row that opens** keeps its heading in view. When another row above it closes at the same time, the panels scroll along, so that the heading is whole and visible at the end. A heading that is in view already stays where it is.
- **Stays from Milestone 1:** capital letters in the hex field, "Use #RRGGBB", one open row at a time, and no keyboard until the hex field is tapped.

## Steps

### PR 4a: `milestone-2/4a-slider-ends`

- [x] 1. Write a flow that shows the fault first: drag "Corner radius" to 0, drag back from the thumb, and see that Detail is still open (AC-36)
      Files: `.maestro/slider-ends.yaml` (new)
      Check: on the emulator with gesture navigation the flow **fails** before step 2
- [x] 2. Add `EdgeSafeSlider` and use it for every slider of Detail (AC-36)
      Files: `D/EdgeSafeSlider.kt` (new), `D/ControlPanels.kt`, `DT/EdgeSafeSliderTest.kt` (new)
      Check: `./gradlew :feature:detail:impl:test`, then the new flow passes in portrait and in landscape
- [x] 3. Check the limit of the system: put four sliders at 0, scroll them into view, and read the exclusion areas with `adb shell dumpsys window` (AC-36)
      Files: evidence folder
      Check: each of the four thumbs can be dragged. A swipe from the edge next to the stage goes back. `./gradlew check`

### PR 4b: `milestone-2/4b-color-picker`

- [x] 4. Add the track colors, tests first (AC-37)
      Files: `D/ColorTracks.kt` (new), `DT/ColorTracksTest.kt` (new)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 5. Build the picker: preview and hex field first, then the three sliders with their tracks. The row in `ColorEditor.kt` keeps its behavior, and the file is renamed to `ColorRow.kt` (AC-37, AC-38)
      Files: `D/ColorPicker.kt` (new), `D/ColorEditor.kt` renamed to `D/ColorRow.kt`, `D/EdgeSafeSlider.kt`, `DT/ColorEditorTest.kt` renamed to `DT/ColorPickerTest.kt`
      Check: `./gradlew :feature:detail:impl:test`
- [x] 6. Hold the open picker in pictures at 412 dp, at 915 x 412 and at 200% font size, in light and in dark mode (AC-37)
      Files: `DT/ColorPickerScreenshotTest.kt` (new), 6 new pictures, the pictures of the open editor in `DetailScreenScreenshotTest` again
      Check: `./gradlew check`

### PR 4b2: `milestone-2/4b2-heading-in-view`

- [x] 5a. Keep the heading of a color row in view when the row opens, test first (AC-40)
      Files: `D/ColorRow.kt`, `D/ControlPanels.kt`, `DT/ColorPickerTest.kt`, `.maestro/slider-ends.yaml`
      Check: `./gradlew :feature:detail:impl:test`. On the emulator, in portrait, open "Background" and then "Surface", and see the heading of "Surface"

### PR 4c: `milestone-2/4c-swatches`

- [x] 7. Add the morph between a circle and the cookie to the one experimental file, and `SwatchButton` on top of it (AC-39)
      Files: `core/designsystem/K/core/designsystem/ExperimentalMaterial.kt`, `SwatchButton.kt` (new), `core/designsystem/T/core/designsystem/SwatchButtonTest.kt` (new)
      Check: `./gradlew :core:designsystem:test :architecture-tests:test`
- [x] 8. Work out the swatches when a design opens (AC-39)
      Files: `D/DetailUiState.kt`, `D/DetailViewModel.kt`, `DT/DetailViewModelTest.kt`
      Check: `./gradlew :feature:detail:impl:test`
- [x] 9. Show the swatch row in the picker (AC-38, AC-39)
      Files: `D/ColorPicker.kt`, `strings.xml`, `DT/ColorPickerTest.kt`, the picker pictures again
      Check: `./gradlew check`. On the emulator, tap a swatch and see the design, the prompt, the sliders and the hex field follow

### PR 4d: `milestone-2/4d-landscape-keyboard`

- [x] 10. Hide the top bar and the size group in a low window with the keyboard open, and scroll the hex field to the top of its half (AC-29)
      Files: `D/DetailScreen.kt`, `D/ColorPicker.kt`, `DT/DetailScreenTest.kt` (its `openKeyboard` helper already exists), `DT/DetailSizesScreenshotTest.kt`, 2 new pictures
      Check: `./gradlew check`
- [x] 11. See it with the real keyboard on the emulator at 915 x 412 (AC-29)
      Files: evidence folder, `docs/project-overview.md` (the two known faults of Milestone 1 are gone)
      Check: the hex field with its error text and the design are both whole above the keyboard

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-36 | UI | Given a slider at 0 and at its highest value, then an area of at least 48 dp around its thumb is reported to the system | `EdgeSafeSliderTest` |
| T-2 | AC-36 | UI | Given a slider that is scrolled out of view, then it reports no area. Given one that is half in view, then only the visible half | `EdgeSafeSliderTest` |
| T-3 | AC-36 | End to end | Given gesture navigation and "Corner radius" at 0, when the thumb is dragged to the middle, then the value changes and Detail is open. The same from the highest value, and with Hue | `.maestro/slider-ends.yaml` |
| T-4 | AC-36 | Manual, emulator | Given a slider at 0, when the user swipes in from the edge next to the stage, then Feed opens | Evidence folder |
| T-5 | AC-37 | Unit | Given a color, then the saturation track starts gray and the brightness track starts black, and both end in the full color | `ColorTracksTest` |
| T-6 | AC-37 | UI | Given an open row, then the order from the top is hex field, Hue, Saturation, Brightness, swatches, all inside the Colors card | `ColorPickerTest` |
| T-7 | AC-37 | Screenshot | Given 412 dp, 915 x 412 and 200% font size in both modes, then the picker looks like its baseline | `ColorPickerScreenshotTest` |
| T-8 | AC-38 | UI | Given the picker, when Brightness is moved, then the hex field and the sent color change, and no text field has the focus | `ColorPickerTest` |
| T-9 | AC-38 | UI | Given "#12G", then "Use #RRGGBB" shows and nothing is sent. Given a valid value, then the three sliders follow | `ColorPickerTest` |
| T-10 | AC-38 | UI | Given brightness moved to 0 and back, then the hue is the same as before | `ColorPickerTest` |
| T-11 | AC-39 | Unit | Given a design with a color used twice, then the swatches hold it once, in the order of the rows. After an edit they are the same | `DetailViewModelTest` |
| T-12 | AC-39 | UI | Given the swatch row, when a swatch is tapped, then its color is sent and it is selected. It is read with its color name and hex value | `ColorPickerTest` |
| T-13 | AC-29 | UI | Given 915 x 412 with the keyboard open on the hex field, then the field is whole above the keyboard, the stage is visible, and Back and the size group are gone. When the keyboard closes, then they are back | `DetailScreenTest` |
| T-14 | AC-29 | Manual, emulator | The same with the real keyboard, also with the error text | Evidence folder |
| T-15 | AC-40 | UI | Given one open row, when the row below it opens, then the heading of the new row is whole and visible after the motion. Given a heading that is in view and nothing above it closes, then it does not move | `ColorPickerTest` |

## Decisions to check

- **The planner's choices of decision 15** in `requirements.md`: one panel and no switch, Hue, Saturation and Brightness and not OKLCH, and swatches from the design and not a list of recent colors. They are still open to a no.
- **The thumb keeps the back gesture off 48 dp** in width, also when the slider is not at its end. It makes no difference in the middle of the screen.
- **The flow for the slider ends stays in the repository** and needs an emulator with gesture navigation. Its first line says so.

## Needs approval

Nothing. No library and no permission is added.

## Risks

- **Android limits how much of each edge an app may keep for itself.** From memory it is 200 dp for each edge, and the official pages that were read do not name a number. A thumb takes 44 dp, so four thumbs at the same end fit. A phone shows at most four sliders at once, a large window more. Step 3 measures it. If a fifth thumb fails, the sliders of a tall window get more space to the screen edge.
- **The keyboard of another phone may be higher** than the one of the emulator, where about 170 dp stay free. The hex field with its error needs about 84 dp.
- **The stock thumb may be hard to see on some hues** (open point 8 of `design.md`). The pictures of step 6 show it. The fallback is a wider gap around the thumb.
- **A gradient that is drawn again on every step of a drag costs time.** The slider is measured on the emulator before and after 4b.

## Changes to the plan

- **The slider also takes a finger that lands beside it (4a).** Since part 3 the slider starts 32 dp from the edge of the screen, and the back gesture takes the first 30 dp. With the excluded area alone, a finger just beside the thumb no longer went back, but it did not move the thumb either. `EdgeSafeSlider` now makes its touch area 24 dp wider on both sides. Nothing looks different.
- **`EdgeSafeSlider` has no `trackColors` yet (4a).** 4b adds the parameter together with the tracks.
- **The limit of the system, measured in step 3:** 200 dp for each edge on Android 17, given out from the bottom of the screen to the top. Four thumbs take 176 dp and all work. In a tall window with more than four thumbs at the same edge, the fifth from the bottom keeps only 24 dp of its height and the ones above it keep nothing. The developer accepted this rare case on 24 December 2026 (decision 19 in `requirements.md`), so the fallback is not built.
- **The new flow scrolls slowly (4a).** With the fast swipes of `slider.yaml` the panels fling, and the slider stopped up to 96 px higher or lower. One of the runs with fast swipes failed in landscape on the fixed code: Feed opened. With slow swipes the flow passed 5 times out of 5.
- **`ColorPicker` has no `swatches` yet (4b).** 4c adds the parameter together with the swatch row.
- **The gradient is painted over the stock track (4b).** So the gap, the corners and the right-to-left layout stay Material's own.
- **The new pictures start at the hex field (4b).** The panels are too low to show the whole picker at 915 x 412 and at 200% font size, where Brightness is cut off. `colorEditorLight` and `colorEditorDark` show its lower end.
- **Only the state after the change was measured (4b),** by a decision of the developer: one drag of "Hue" on the emulator, release build, 98.4% of 123 frames within 32 ms. The tracks of Saturation and Brightness were below the edge of the screen. It is an indication, because AC-24 names a phone.
- **`.maestro/slider-ends.yaml` was not run or changed (4b).** Its part with "Hue" drags at 92% of the height, and "Hue" now sits lower because the hex field is above it. That position has to be set again.
- **Step 5a became its own pull request, 4b2.** It was split from 4b to keep 4b under 400 lines.
- **The "Hue" part of `.maestro/slider-ends.yaml` scrolls once after "Primary" opens and drags at 81% of the height (4b2).** The heading of "Primary" is in view already, so nothing scrolls by itself, and "Hue" is below the edge of the screen until the flow scrolls.
- **A swatch is read as a radio button (4c),** as the choices of `ChoiceButtons` are, because one swatch of the row is selected.
- **No code cuts the swatches to five (4c).** A design has five color tokens, so there are never more.
- **The picture `invalidHex` starts at the hex field (4c).** With the swatch row the picker is taller, and the old position no longer showed the error.
- **The proof of step 9 is two screenshots (4c).** On the emulator the panels are too low to show the hex field and the swatch row together.
- **The padding above and below the content is 8 dp and not 16 dp while the keyboard is open in a low window (4d).** On the emulator at 917 x 412 dp, 107 dp are free between the status bar and the keyboard. With 16 dp the panels got 75 dp and the "Hex" label was cut, because the field with its error needs 84 dp. With 8 dp they get 91 dp.
- **The check for a low window with the keyboard open is in its own file, `LowWindow.kt` (4d),** because `DetailScreen.kt` and `ColorPicker.kt` both use it.

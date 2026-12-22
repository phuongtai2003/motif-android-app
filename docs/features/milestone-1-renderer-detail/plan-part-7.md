# Milestone 1, part 7: drag speed, keyboard stage and proof plan

Status: Ready to build. Not reviewed by the developer. It is built under the instruction of 23 December 2026, "recheck the plan, update if necessary and build with opus 5.6". It adds tests, one Maestro flow, one script and docs. It changes no feature code and adds no library.

## Approach

Parts 1 to 6 built the feature. This part proves it, and it is the last one. The first measurement on the phone already failed AC-29, so the part starts with that fix, and with a change the developer asked for after part 5.

- **Drag speed (AC-29):** on the vivo only 51% to 83% of the frames of a slider drag are drawn within 32 ms. The cause is the prompt text, not the blur ("What the phone showed" below). The phrases stop being link annotations and become plain styled text with one tap handler.
- **Stage while the keyboard is open (AC-35):** the developer's answer to the question of part 5. It is step 3 and waits for one more answer.

- **Sizes (AC-19):** one screenshot test class draws Detail in light and in dark at every size the criterion names. A person opens each image, because "nothing is clipped" is a judgement.
- **A slider changes the prompt (AC-25):** one new Maestro flow opens a design, drags "Corner radius" and reads the prompt. The blur flow now takes both pictures of AC-20 from the same design, by dragging "Blur" to 0.
- **No visible delay (AC-29):** one script drags a slider for 2 seconds through `adb` and reads the frame times that Android recorded. It needs no Maestro, so it also runs on the vivo, where Maestro's helper app has not installed so far.
- **Docs:** what is out of date after six parts.

The last step is the `testing` phase for the whole milestone, by a fresh tester: a result for each of the 34 criteria.

## What the phone showed

Measured on the vivo V2352A on 23 December 2026 with the code of part 5 (`602d410`), "Tidal Glass", a drag of 2 seconds, read from `dumpsys gfxinfo`.

| Build | Slider | Frames within 32 ms | 90th percentile |
|---|---|---|---|
| Debug | Blur | 6%, 27% | 61 to 69 ms |
| Debug | Corner radius | 5%, 12% | 53 to 57 ms |
| Not debuggable, no R8 | Blur | 51%, 79%, 83% | 38 to 46 ms |
| Not debuggable, no R8 | Corner radius | 66%, 69% | 38 to 40 ms |

- The GPU needs 4 to 5 ms a frame in every run. The time goes on the main thread.
- The frames fall into two groups: 9 to 20 ms when only the thumb moves, and 32 to 48 ms when the value changes.
- The release build as the project configures it does not start: `IllegalAccessError: Class kotlin.collections.l extended by class zp is inaccessible`. Its R8 setup (`packageScope` on `androidx.**`, `kotlin.**`, `kotlinx.**`) renames Kotlin classes that code outside the scope extends. The numbers above come from a release build with R8 switched off, signed with the debug key. Fixing R8 is not part of this milestone. It goes into the known gaps.

A CPU profile of two "Corner radius" drags (emulator, debug build, 1,687 samples of the main thread):

| Share of the main thread | Where |
|---|---|
| 39% | Recomposition |
| 33% | Draw |
| 18% | Measure and layout |
| 20% | The prompt's link annotations (`TextLinkScope`), in all three phases |
| 18% | The prompt's text layout and the paths cut out of it for the links |
| 12% | Semantics |
| 11% | Layer parameters |
| 8% | The Material slider |
| 8% | The control panels |
| 6.5% | Haze |
| 4% | The ViewModel with the prompt compiler |
| 3% | The design itself |

The rows overlap. Read together: every whole-number step changes the prompt's text. A `Text` with 15 `LinkAnnotation.Clickable` builds one composable for each link, with its own clip shape (a path from the text layout), touch input and semantics, and builds all 15 again at every step. The design and the blur are cheap.

## Architecture

```mermaid
flowchart TB
    subgraph computer["On the computer"]
        sizes["DetailSizesScreenshotTest (new)<br/>16 baselines"]
        script["scripts/slider_frame_times.py (new)"]
        slider["`.maestro/slider.yaml` (new)"]
        blur["`.maestro/blur.yaml` (changed)"]
        smoke["`.maestro/smoke.yaml`"]
    end
    subgraph app["The app, unchanged"]
        screen["DetailScreen"]
        vm["DetailViewModel"]
        compiler["compilePrompt"]
        frame["DesignFrame"]
    end
    subgraph device["Phone or emulator"]
        gfx["dumpsys gfxinfo"]
        ui["uiautomator dump"]
        input["input swipe"]
    end
    sizes -- draws with Robolectric --> screen
    slider -- drags Corner radius, reads the prompt --> screen
    blur -- drags Blur to 0, two screenshots --> screen
    smoke --> screen
    script --> ui
    script --> input
    script --> gfx
    input --> screen
    screen --> vm --> compiler
    screen --> frame
```

## Main flow

The frame-time script, with its most important failure.

```mermaid
sequenceDiagram
    actor Tester
    participant Script as slider_frame_times.py
    participant Adb as adb
    participant App as Motif (Detail)
    Tester->>Script: serial, design title, slider label, output folder
    Script->>Adb: am force-stop, am start MainActivity
    Script->>Adb: uiautomator dump
    Script->>Adb: input tap on the design title
    loop until the slider is on screen, at most 8 times
        Script->>Adb: uiautomator dump
        alt slider found
            Script-->>Script: keep its bounds
        else not found
            Script->>Adb: input swipe up inside the panels
        end
    end
    alt slider never found
        Script-->>Tester: "Slider <label> not found", exit code 2
    else found
        Script->>Adb: dumpsys gfxinfo dev.taiphuong.motif reset
        Script->>Adb: input swipe from the left end to the right end, 2000 ms
        Adb->>App: touch moves
        App-->>App: SetToken, new recipe, new prompt, new frame
        Script->>Adb: dumpsys gfxinfo dev.taiphuong.motif
        Script-->>Tester: frames, share within 32 ms, 90th percentile, raw file. Exit code 0 at 90% or more, else 1
    end
```

## Data and API

No production code changes.

```
python3 scripts/slider_frame_times.py --serial <adb serial> --design "Tidal Glass" --slider "Blur" --out <folder>
```

- Output on the last lines: `frames=<n> within_32ms=<percent> p90=<ms>ms`, then `PASS` or `FAIL`.
- `<folder>/gfxinfo-<slider>.txt` holds the raw `dumpsys gfxinfo` text.
- Exit codes: 0 pass, 1 below 90%, 2 could not run (no device, design or slider not found, fewer than 30 frames).

```kotlin
// :feature:detail:impl, test source set
class DetailSizesScreenshotTest   // 16 tests, one image each
```

## Behavior

- **Sizes.** The widths of AC-19 with a height that a real device has:

  | Name in the test | Qualifiers | Stands for |
  |---|---|---|
  | `width360` | `w360dp-h800dp-xhdpi` | The vivo |
  | `width412` | `w412dp-h915dp-xhdpi` | A large phone |
  | `width600` | `w600dp-h960dp-hdpi` | A small tablet, upright |
  | `width840` | `w840dp-h900dp-hdpi` | An unfolded foldable |
  | `width1280` | `w1280dp-h800dp-mdpi` | A tablet, landscape |
  | `width1600` | `w1600dp-h1000dp-mdpi` | A large window |
  | `landscape` | `w915dp-h412dp-xhdpi` | A phone, landscape |
  | `largeFont` | `w412dp-h915dp-xhdpi`, font scale 2 | 200% font size |

  Each one in light and in dark: 16 test functions of one line, as `sideBySide` in `DetailScreenScreenshotTest` is written today. The low densities keep the wide images small.
- **What they show.** "Tidal Glass" at the Phone size, panels closed as Detail opens. The states of one panel (an open color editor, a selected phrase, Expand) already have their own baselines from parts 4 and 5.
- **Font scale** is set with `RuntimeEnvironment.setFontScale(2f)` before `setContent`, as `TemplateScreenshotTest` does.
- **Reading an image.** Clipped means: a control or a label is cut by the screen edge or by another element, a label breaks inside a word, or the design is not whole inside the stage. Text that leaves a scrolling panel at the bottom is not clipped.
- **How a slider is found.** Part 5 gives each slider the accessibility text "<label>, <value>", for example "Corner radius, 32 dp", and hides the label row above it from accessibility. The flows select it with the pattern `Corner radius, .*`, and the script looks for a node whose description starts with the label and ", ".
- **Scrolling to it.** The stage does not scroll, so a swipe from the middle of the screen does nothing in the stacked layout. The flows and the script swipe inside the lower third of the screen, where the panels are.
- **Where the drag runs.** The script drags between 15% and 85% of the slider's width. A touch within about 30 dp of the left screen edge is Android's back gesture (a known gap of part 5), and a slider at its lowest value has its thumb close to that edge.
- **The slider flow** asserts the phrase before the drag ("very rounded corners (32px)"), drags, and then asserts that this phrase is gone and that another corner phrase is there. It does not pin the new number, because a swipe does not end on an exact value.
- **No cleared state.** No flow uses `clearState`, because that deletes the model file on the phone. `launchApp` stops the app first, and edits are not saved in this milestone, so every run starts from the sample values.
- **The script measures a build that is not debuggable.** A debug build runs Compose several times slower, and on the phone it reached 5% to 27%. `requirements.md` already says that the number is taken again on a release build before the criterion fails. The debug numbers go into the report beside it.
- **The non-debuggable build.** Until the developer decides on a build type for it, it is made by hand: `optimization { enable = false }` for `release` in `app/build.gradle.kts` as a change that is not kept, `./gradlew :app:assembleRelease`, and `apksigner` with the debug keystore on a copy outside the project. `install -r` keeps the app's data, because the signature is the same.
- **Phrases without link annotations.** The prompt is one `AnnotatedString` with span styles only: link color and underline for a phrase, and the filled background for the selected one, as today. One tap handler on the text asks the text layout for the character under the finger and looks up the phrase whose range holds it. The ranges come from the segments, once for each prompt. A tap between phrases does nothing, and the handler does not take scroll gestures away from the panels.
- **Screen readers.** The prompt's text node offers one accessibility action for each phrase, labelled with the phrase. With link annotations a screen reader listed the phrases as links. Now it lists them as actions.
- **What stays as it is.** The design and the prompt change in the same frame as today, unless step 2 has to use its last resort. No debouncing, no throttling, no cached layers, no lazy list and no change to the blur.
- **Which slider.** AC-29 says "a slider". The script takes the label. The tester runs it for "Corner radius", which is cheap, and for "Blur" on "Tidal Glass", which draws the blur again on every frame. Both numbers go into the report, and the criterion passes only when both do.
- **The script leaves the phone as it finds it**, except that Motif is open on Detail. It installs nothing, clears nothing and changes no setting.

## Steps

- [x] 1. Frame-time script (AC-29)
      Files: `scripts/slider_frame_times.py` (new)
      Check: on the emulator it finds the slider, drags it and prints the three numbers, for "Corner radius" and for "Blur". With a wrong label it exits with code 2
- [ ] 2. Drag speed (AC-29, AC-14)
      Files: `feature/detail/impl/.../PromptPanel.kt` (change: span styles, one tap handler, accessibility actions), `ControlPanels.kt` (change: the labels of each panel are grouped once for a manifest, so rows whose value did not change are skipped), `DetailScreenTest.kt` (change: T-11 to T-13)
      Order: first the numbers of the unchanged code on the emulator with the non-debuggable build, three runs for each slider. Then the two changes, and the same runs again. Only if the value-change frames are not at least a third faster: show the prompt one frame after the recipe, in `PromptPanel`, and measure a third time
      Check: `./gradlew test`, `./gradlew verifyRoborazziDebug` (the prompt must look the same, so no baseline changes, or the report says which pixels did), the table of numbers before and after. The phone run is T-6
- [ ] 3. Stage while the keyboard is open (AC-35)
      The developer confirmed the reading on 23 December 2026: the design's own background fills the whole stage and only the component shrinks.
      How: `DesignFrame` gets `fillsBounds: Boolean = false`. The scale stays the one that fits the chosen size into the stage. When `fillsBounds` is true, the design is laid out at `maxWidth / scale` by `maxHeight / scale` instead of the chosen size, so it covers the stage exactly and the component keeps the size it has today. `Stage` gets `fillsStage`, and then drops its 8 dp padding and clips the design to its rounded shape. `DetailScreen` reads `WindowInsets.isImeVisible` once and passes it to the stage in both layouts
      Files: `core/render/.../DesignFrame.kt` (change), its test in `core/render/src/test/` (change or new), `feature/detail/impl/.../Stage.kt` (change), `DetailScreen.kt` (change), `DetailScreenScreenshotTest.kt` (change: 2 new images)
      Check: `./gradlew test`, `./gradlew recordRoborazziDebug`, open the new images, `./gradlew verifyRoborazziDebug` in its own call with no other baseline changed. On the emulator: "Tidal Glass", open "Primary", tap the hex field, take a screenshot, close the keyboard, take another
- [ ] 4. Size screenshots (AC-19)
      Files: `feature/detail/impl/src/test/kotlin/dev/taiphuong/motif/feature/detail/impl/DetailSizesScreenshotTest.kt` (new), 16 images in `feature/detail/impl/src/test/screenshots/` (new)
      Check: `./gradlew recordRoborazziDebug`, open all 16 images, then `./gradlew verifyRoborazziDebug` in its own call. A layout that is clipped is fixed in `DetailScreen.kt` or its panels, with the smallest change, and written under "Changes to the plan"
- [ ] 5. Maestro flows (AC-25, AC-20)
      Files: `.maestro/slider.yaml` (new), `.maestro/blur.yaml` (change: wait for the animation to end before each screenshot, and take both pictures from "Tidal Glass" by dragging "Blur" to 0)
      Check: on the emulator, `maestro --device emulator-5554 test .maestro/slider.yaml`, `.maestro/smoke.yaml` and `.maestro/blur.yaml` with `--test-output-dir`: every step `COMPLETED`. Open the two blur screenshots: soft behind the card, then sharp
- [ ] 6. Docs (AC-24)
      Files: `docs/project-overview.md` (module table, tests, known gaps: the line "The project is not a git repository yet." is wrong, and the release build does not start), `docs/motif.md` (what Milestone 1 changed and is not written there yet; the progress line gets its facts but stays unticked until the test report is in), `.claude/rules/conventions.md` (two rows in the command table: the slider flow and the script), `parts.md`
      Check: `./gradlew check`
- [ ] 7. Test the milestone (all 35 criteria)
      Files: `docs/features/milestone-1-renderer-detail/test-report.md` (new), evidence in `evidence/final/`
      Check: the `testing` phase, by a tester that did not build it. On the vivo: the smoke, blur and slider flows with Maestro when its helper installs, else the same steps through `adb`; the script for both sliders on the non-debuggable build; rotation and 200% font

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-19 | UI (screenshot) | Detail at each of the 8 sizes, light and dark: a baseline exists and matches | `DetailSizesScreenshotTest` |
| T-2 | AC-19 | manual | Each of the 16 images is opened: nothing is clipped, by the rule under "Behavior" | |
| T-3 | AC-25 | e2e | "Tidal Glass" is open and its prompt says "very rounded corners (32px)". When "Corner radius" is dragged to the left, then that phrase is gone and the prompt has another corner phrase | `.maestro/slider.yaml` |
| T-4 | AC-25 | e2e | The smoke flow passes unchanged | `.maestro/smoke.yaml` |
| T-5 | AC-20 | e2e and manual | "Tidal Glass" at blur 24, then "Blur" dragged to 0: two screenshots. What is behind the card is soft in the first and sharp in the second, and the circle is still drawn in the second | `.maestro/blur.yaml` |
| T-6 | AC-29 | manual, phone | On the vivo, the script for "Corner radius" and for "Blur" on "Tidal Glass": each run has 30 frames or more and 90% or more of them within 32 ms | `scripts/slider_frame_times.py` |
| T-7 | AC-29 | manual | The script with a slider label that does not exist: exit code 2 and a message that names the label | `scripts/slider_frame_times.py` |
| T-8 | AC-24 | build | `./gradlew check` passes, with the Konsist rules for `:core:render`, Detail and typography | |
| T-9 | AC-25, AC-20, AC-18 | manual, phone | On the vivo: T-3, T-4 and T-5, with Maestro or through `adb`. Rotation keeps an edited value, the size and the outlined phrase. At 200% font size nothing is clipped | |
| T-10 | all 35 | report | Every criterion has PASS, FAIL, INCONCLUSIVE or NOT RUN with its evidence | `test-report.md` |
| T-11 | AC-14 | UI | A tap on a phrase outlines its token, a second tap removes the outline, and a tap on another phrase moves it. The tap is a touch at the phrase's place in the text, not a call of the callback | `DetailScreenTest` |
| T-12 | AC-14 | UI | A tap on the prompt between two phrases changes nothing | `DetailScreenTest` |
| T-13 | AC-14 | UI | The prompt's text node has one accessibility action for each phrase, labelled with the phrase. Running one selects that phrase | `DetailScreenTest` |
| T-15 | AC-35 | UI | Given a stage of 360 x 200 dp and the Phone size (360 x 740), when the frame fills its bounds, then the design covers 360 x 200 dp and its scale is 200 / 740. When it does not fill, the design is 97 x 200 dp as today | `:core:render` |
| T-16 | AC-35 | UI (screenshot) | A filled stage of 360 x 200 dp with each of the three templates, light and dark app theme: the background reaches all four edges inside the rounded corners, and the component is whole | `DetailScreenScreenshotTest` |
| T-17 | AC-35 | manual, emulator | Keyboard open on the hex field: background across the stage, component whole, hex field in view. Keyboard closed: the frame of the chosen size is back | screenshots |
| T-14 | AC-29 | manual, emulator | The script's numbers for both sliders, before and after step 2, three runs each, on the non-debuggable build | `scripts/slider_frame_times.py` |

## Decisions to check

1. **AC-29 passes only when both sliders pass**, the cheap one and "Blur". The criterion says "a slider", so one would be enough by its words.
2. **The frame times come from a build that is not debuggable and has no R8.** The debug build can't reach the number, and the project's release build does not start. A release build with working R8 would be faster still.
7. **Phrases are no longer link annotations.** A screen reader offers them as actions of the prompt, not as links. Sighted use is the same.
3. **The script is Python**, in a new top-level `scripts/` folder. It reads XML from `uiautomator dump`, which is awkward in a shell script. The project has no script so far.
4. **The size images show one state**, the one Detail opens with. Sixteen images are already a lot to read at each change.
5. **`blur.yaml` no longer opens "Paper Lantern".** One design at two blur values is the fairer pair. `smoke.yaml` still checks that the second design is not on screen.
6. **The progress line in `docs/motif.md` is ticked by the developer's word**, as Milestone 0 was "accepted by the developer". This part only writes down what was built and measured.

## Needs approval

One thing, asked on 23 December 2026 and not blocking: a `benchmark` build type in `app/build.gradle.kts` (not debuggable, no R8, signed with the debug key), so the measured build comes from one Gradle command. Until the developer says yes, the build is made by hand as "Behavior" describes.

The script and the flows only read from the phone and send touches. Maestro on the vivo installs two helper apps, which the phone asks the developer to accept on its screen each time.

## Risks

| Risk | What we do |
|---|---|
| The vivo is not connected or stays locked | Everything runs on the emulator, and the criteria that name the phone (AC-20, AC-25, AC-29) are INCONCLUSIVE in the report until it is |
| Maestro's helper does not install on the vivo (finding D-3 of part 1) | The same steps through `adb`, with screenshots. The script never needs Maestro |
| Maestro does not see a slider that is scrolled out of view, or sees it when it is not on screen | The builder tries the flow on the emulator and picks the form that works: a `repeat` with `while: notVisible` around a swipe in the lower third, or a fixed number of swipes |
| The drag starts in Android's back gesture zone and leaves Detail | The script stays between 15% and 85% of the slider. The flow swipes from the slider's middle |
| A phrase is off screen after the drag, so the flow can't see it | The flow scrolls back to the prompt before it asserts |
| `input swipe` on a slider is taken as a scroll of the panels | The script starts the swipe on the thumb's row and moves only sideways. If Compose still scrolls, it presses for a moment first with a two-step swipe |
| The emulator is about twice as fast as the phone, so its numbers pass too easily | Step 2 compares before and after on the emulator and judges by the change of the value-change frames, not by the 32 ms line. The phone decides |
| The phone still misses 90% after step 2 | One more round with the last resort of step 2 and a new profile. After two rounds the result goes to the developer as it is |
| A filled stage is laid out much wider than the chosen size (360 x 200 dp at Phone size gives 1,332 x 740 dp), so a template that changes its arrangement with the width shows its wide arrangement while the keyboard is open | T-16 draws all three templates in that shape. If one looks wrong, the builder reports it and does not change the template |
| A tap handler on the text swallows the panels' scroll | It only detects taps. T-11 runs inside the scrolling panels, and the smoke flow scrolls over the prompt on the emulator |
| A wide size shows a layout problem | Fix the layout with the smallest change. Two panes and the navigation rail stay in Milestone 2 |
| 16 more images make the repository grow | Low densities for the wide ones. The size is written into the pull request |

## Changes to the plan

- **Step 2 stopped on 23 December 2026.** The builder reports a message from the developer, sent while it was being built and not yet confirmed in the main session, that this does not need to be optimized now, because the app will move to a Material 3 Expressive theme. The two changes (plain phrases, grouped labels) are in the working tree and tested. The step stays unticked until the developer says whether to keep them.
- The last resort (the prompt one frame after the recipe) was tried, measured and taken out again.
- `DetailScreenTest` runs with native graphics, because Robolectric's default text layout puts every character at the same place, so a touch can't find a phrase.

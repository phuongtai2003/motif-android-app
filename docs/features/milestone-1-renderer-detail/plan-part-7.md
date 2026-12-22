# Milestone 1, part 7: proof plan

Status: Ready to build. Not reviewed by the developer. It is built under the instruction of 23 December 2026, "recheck the plan, update if necessary and build with opus 5.6". It adds tests, one Maestro flow, one script and docs. It changes no feature code and adds no library.

## Approach

Parts 1 to 6 built the feature. This part proves it, and it is the last one.

- **Sizes (AC-19):** one screenshot test class draws Detail in light and in dark at every size the criterion names. A person opens each image, because "nothing is clipped" is a judgement.
- **A slider changes the prompt (AC-25):** one new Maestro flow opens a design, drags "Corner radius" and reads the prompt. The blur flow now takes both pictures of AC-20 from the same design, by dragging "Blur" to 0.
- **No visible delay (AC-29):** one script drags a slider for 2 seconds through `adb` and reads the frame times that Android recorded. It needs no Maestro, so it also runs on the vivo, where Maestro's helper app has not installed so far.
- **Docs:** what is out of date after six parts.

The last step is the `testing` phase for the whole milestone, by a fresh tester: a result for each of the 34 criteria.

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
- **The script measures the debug build.** That is the slow one, so a pass counts. A fail is first measured again on a build that is not debuggable, before it counts as a fail (see Risks).
- **Which slider.** AC-29 says "a slider". The script takes the label. The tester runs it for "Corner radius", which is cheap, and for "Blur" on "Tidal Glass", which draws the blur again on every frame. Both numbers go into the report, and the criterion passes only when both do.
- **The script leaves the phone as it finds it**, except that Motif is open on Detail. It installs nothing, clears nothing and changes no setting.

## Steps

- [ ] 1. Size screenshots (AC-19)
      Files: `feature/detail/impl/src/test/kotlin/dev/taiphuong/motif/feature/detail/impl/DetailSizesScreenshotTest.kt` (new), 16 images in `feature/detail/impl/src/test/screenshots/` (new)
      Check: `./gradlew recordRoborazziDebug`, open all 16 images, then `./gradlew verifyRoborazziDebug` in its own call. A layout that is clipped is fixed in `DetailScreen.kt` or its panels, with the smallest change, and written under "Changes to the plan"
- [ ] 2. Maestro flows (AC-25, AC-20)
      Files: `.maestro/slider.yaml` (new), `.maestro/blur.yaml` (change: wait for the animation to end before each screenshot, and take both pictures from "Tidal Glass" by dragging "Blur" to 0)
      Check: on the emulator, `maestro --device emulator-5554 test .maestro/slider.yaml`, `.maestro/smoke.yaml` and `.maestro/blur.yaml` with `--test-output-dir`: every step `COMPLETED`. Open the two blur screenshots: soft behind the card, then sharp
- [ ] 3. Frame-time script (AC-29)
      Files: `scripts/slider_frame_times.py` (new)
      Check: on the emulator it finds the slider, drags it and prints the three numbers, for "Corner radius" and for "Blur". With a wrong label it exits with code 2. The emulator's numbers are not the proof
- [ ] 4. Docs (AC-24)
      Files: `docs/project-overview.md` (module table, tests, known gaps: the line "The project is not a git repository yet." is wrong), `docs/motif.md` (what Milestone 1 changed and is not written there yet; the progress line gets its facts but stays unticked until the test report is in), `.claude/rules/conventions.md` (two rows in the command table: the slider flow and the script), `parts.md`
      Check: `./gradlew check`
- [ ] 5. Test the milestone (all 34 criteria)
      Files: `docs/features/milestone-1-renderer-detail/test-report.md` (new), evidence in `evidence/final/`
      Check: the `testing` phase, by a tester that did not build it. On the vivo: the smoke, blur and slider flows with Maestro when its helper installs, else the same steps through `adb`; the script for both sliders; rotation and 200% font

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
| T-10 | all 34 | report | Every criterion has PASS, FAIL, INCONCLUSIVE or NOT RUN with its evidence | `test-report.md` |

## Decisions to check

1. **AC-29 passes only when both sliders pass**, the cheap one and "Blur". The criterion says "a slider", so one would be enough by its words.
2. **The frame times come from the debug build.** A release build is faster, but nobody has built one with Haze and R8 yet.
3. **The script is Python**, in a new top-level `scripts/` folder. It reads XML from `uiautomator dump`, which is awkward in a shell script. The project has no script so far.
4. **The size images show one state**, the one Detail opens with. Sixteen images are already a lot to read at each change.
5. **`blur.yaml` no longer opens "Paper Lantern".** One design at two blur values is the fairer pair. `smoke.yaml` still checks that the second design is not on screen.
6. **The progress line in `docs/motif.md` is ticked by the developer's word**, as Milestone 0 was "accepted by the developer". This part only writes down what was built and measured.

## Needs approval

Nothing new. The script and the flows only read from the phone and send touches. Maestro on the vivo installs two helper apps, which the phone asks the developer to accept on its screen each time.

## Risks

| Risk | What we do |
|---|---|
| The vivo is not connected or stays locked | Everything runs on the emulator, and the criteria that name the phone (AC-20, AC-25, AC-29) are INCONCLUSIVE in the report until it is |
| Maestro's helper does not install on the vivo (finding D-3 of part 1) | The same steps through `adb`, with screenshots. The script never needs Maestro |
| Maestro does not see a slider that is scrolled out of view, or sees it when it is not on screen | The builder tries the flow on the emulator and picks the form that works: a `repeat` with `while: notVisible` around a swipe in the lower third, or a fixed number of swipes |
| The drag starts in Android's back gesture zone and leaves Detail | The script stays between 15% and 85% of the slider. The flow swipes from the slider's middle |
| A phrase is off screen after the drag, so the flow can't see it | The flow scrolls back to the prompt before it asserts |
| `input swipe` on a slider is taken as a scroll of the panels | The script starts the swipe on the thumb's row and moves only sideways. If Compose still scrolls, it presses for a moment first with a two-step swipe |
| The debug build misses 90% | Measure a build that is not debuggable before calling it a fail, and report both numbers. That build needs a signing choice, so it is asked first |
| A wide size shows a layout problem | Fix the layout with the smallest change. Two panes and the navigation rail stay in Milestone 2 |
| 16 more images make the repository grow | Low densities for the wide ones. The size is written into the pull request |

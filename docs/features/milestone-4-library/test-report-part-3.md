# Milestone 4, part 3: Two panes and the foldable test report

- 26 December 2026. Judged at `86f8490`. The last commit with code is `1888875`. The checks ran on `2f6c1ac`. The commits after `1888875` change only `.md` files and `.maestro/panes.yaml`
- Tester: Claude (Opus), did not build the part
- **How this test worked:**
  - The planner ran the checks, the flows and the device runs. The tester repeated none of them, ran no Gradle and sent no command to a device.
  - The tester counted the tests from the XML files, read the changed code and the tests of T-1 to T-24, searched the output of all 14 flow runs for failed steps, read those of `panes.yaml` and `save.yaml` step by step, and compared `device-runs.md` with its pictures.
  - The tester looked at all 32 new baselines, the 22 screenshots of the emulators and the 2 pictures of the blur flow.
  - After the first version of this report the planner made two more runs for AC-29, both a turn of a phone-size window. The tester read their eight dumps and looked at two pictures of each run.
- Devices, used by the planner: `emulator-5554` (`Pixel_10_Pro_XL`, debug build), `emulator-5556` (`Motif_No_Model`, release build, and the debug build for step 19 and T-25) and `emulator-5558` (`Motif_Foldable`, debug build). No real phone was used
- Evidence is in `evidence/part-3/`, which is git-ignored, so the links only open in a local checkout. The tester's own count is in [counted-results.txt](evidence/part-3/test/counted-results.txt)

## Verdict

**Ready.**

- **Criteria that this part completes:** 5 of 5 pass (AC-24 to AC-28).
- **Criteria that this part changes:** AC-21, AC-22 and AC-23 still pass.
- **Criteria shown by half or early:** 6. Five hold so far. **AC-29 is a FAIL in one sentence, the scroll position of the grid:** in a phone-size window, Feed scrolled by one row comes back one row higher after a turn to landscape and back. **This does not stop part 3:** part 5 completes AC-29, not this part. Milestone 2 already saw the gap, and this part does not change how a phone-size window shows Feed. The turn between two panes and one, which this part built, keeps everything that AC-29 names except the locks, which come in part 5. The developer decides about the fix, see question 1.
- **Test cases:** 31 of 31 pass. T-26 was shown in two halves.
- **Tests:** 1145 passed, 0 failed, 0 skipped. The picture comparison passed for the project's 207 baselines.
- **Flows:** all eleven passed, in 14 runs.

## Criteria

### Completed by this part

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-24 | **PASS** | `PaneScenesTest` (T-3) with the real shell: the left pane is 400, 600 and 800 dp wide beside the rail. `AtLeastColumnsTest`: 2, 3 and 4 columns. On the emulators: 600 dp with 3 columns ([03](evidence/part-3/panes-look/03-two-panes.png)) and 400 dp with 2 columns ([01](evidence/part-3/foldable/01-open-two-panes.png)), measured in the pictures | A window of 1600 dp was not seen on a device |
| AC-25 | **PASS** | `panes.yaml` on the release build: "Tidal Glass" is open by itself, a tap opens "Slow Harbor", its cell is read as checked, and an empty Library shows "Pick a design". The outline is a shape, so it is more than color | "Pick a design" also shows for a moment at a cold start, while the grid is still empty. See question 2 |
| AC-26 | **PASS** | `PaneScenesTest` (T-4) at 839 x 900 and 840 x 479 dp: only Detail, and Back shows the list. On the release build at 800 x 1280 dp: Detail with a Back button and no rail ([03](evidence/part-3/turn-release/03-turned-one-pane.png)). `AtLeastColumnsTest`: never under 2 columns | |
| AC-27 | **PASS** | Six pictures (T-20): the design is on top at 344 and 584 dp, and beside the controls at 704 dp | |
| AC-28 | **PASS** | The foldable emulator, half open ([04](evidence/part-3/foldable/04-half-open.png), [05](evidence/part-3/foldable/05-half-open-scrolled.png)): the size buttons end about 4 dp above the middle, and the first panel starts at it. `DetailScreenTest` (T-21): no control lies on the fold, also after a scroll and with a hinge that hides a strip | An emulator, not a real foldable. "Controls" are the panels. The top bar and the size buttons are above the fold, as `design.md` says |

### Changed by this part

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-21 | **PASS** | `NavigationPlaceTest`, 5 tests. The rail is beside the two panes in the pictures of T-23, and the selected item has a pill behind its icon | |
| AC-22 | **PASS** | `PaneScenesTest` (T-6): Back on Feed with its Detail closes the app, and Back on Library with its Detail shows Feed. `panes.yaml`: Back from Library shows Feed with "Slow Harbor" still open. [08](evidence/part-3/turn-release/08-feed-again.png): the grid of Feed is where it was after Library | With two panes, "Back on Feed closes the app" is shown by the test only |
| AC-23 | **PASS** | `NavigationPlaceTest`: Detail has the rail only with two panes, and Settings, Appearance, AI models, "Choose a model" and the test screen never have one. In the wide window "Choose your AI model" has none ([01](evidence/part-3/panes-look/01-start.png)) | The error screen has no bar by the code: it is drawn outside the shell. This part did not change that |

### By half or early, completed by a later part

| AC | So far | The proof | What is missing |
|---|---|---|---|
| AC-8 | Early, holds | `smoke.yaml`, `save.yaml` and `panes.yaml` pass on the release build | The last repeat, part 6 |
| AC-29, without the locks | **FAIL** in the scroll position on a phone. The rest holds | **Holds:** the selected design, the changed value (33 dp), the selected destination and the grid of Feed stay after a turn from two panes to one and back, on the release build (T-26). The design and a changed value stay after a fold and a turn (T-28). In a phone-size window (448 x 997 dp, release build), Feed scrolled by two rows has the same bounds for every title after the turn back ([turn-phone](evidence/part-3/turn-phone/), 01 to 04) | **Fails:** in the same window, scrolled by one row, "Paper Lantern" is the first title (y = 613 px). In landscape the first row of 4 columns starts with "Tidal Glass". After the turn back "Tidal Glass" is first at y = 613 px and "Paper Lantern" is at y = 1545 px, so the grid is one row (932 px) higher (05 to 08). This is the gap O-8 of Milestone 2, also in `docs/project-overview.md`. Library was not turned with a scrolled grid. Completed in part 5, with the locks |
| AC-31 | Half, holds | The pictures of Feed, "Saved" and Detail as panes, in light and dark (T-16, T-18, T-20), half open (T-22), and the shell (T-23, T-24). No text or control is cut | The collection, part 4. The title that breaks inside a word at 200% (decision 17). Completed in part 5 |
| AC-32 | Early, holds | The selected cell is read as selected, and its outline has a contrast of at least 3 to 1 in every own color scheme. Save and Expand have 48 dp in the pane | New controls of later parts. Completed in part 5 |
| AC-42 | Holds for this part | `PaneRulesTest`, 8 tests, inside a `check` that passes | Rules of later parts |
| AC-43 | Early, holds | Every test and all eleven flows ran from scratch | The repeat at the end, part 6 |

## Test cases

"Tests" is the number in the whole class, counted in the result files.

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | `PaneLayoutTest`, 4 tests, with all eight windows of the plan |
| T-2 | PASS | `NavigationPlaceTest`, 5 tests |
| T-3 | PASS | `PaneScenesTest`, 13 tests with those of T-4 to T-7. Three windows |
| T-4 | PASS | `PaneScenesTest`, two windows |
| T-5 | PASS | `PaneScenesTest`, three tests |
| T-6 | PASS | `PaneScenesTest`, two tests. After Back on Feed the activity is finishing |
| T-7 | PASS | `PaneScenesTest`, two tests. The turn creates the activity again |
| T-8 | PASS | `PaneRulesTest`, 8 tests. A planted file is found by each of the three rules |
| T-9 | PASS | `NavigatorTest`, 18 tests |
| T-10 | PASS | `DesignGridTest`, 12 tests |
| T-11 | PASS | `DesignGridScreenshotTest`, 2 new pictures. The outline is around the whole card |
| T-12 | PASS | `SelectFirstDesignTest`, 3 tests |
| T-13 | PASS | `AtLeastColumnsTest`, 4 tests |
| T-14 | PASS | `ColorSchemesTest`, 3 tests. The colors of "Dynamic" come from the wallpaper and are not checked |
| T-15 | PASS | `FeedScreenTest`, 17 tests |
| T-16 | PASS | `FeedSizesScreenshotTest`, 6 new pictures with 2, 3 and 4 columns |
| T-17 | PASS | `LibraryScreenTest`, 13 tests |
| T-18 | PASS | `LibrarySizesScreenshotTest`, 6 new pictures |
| T-19 | PASS | `DetailScreenTest`, 69 tests with those of T-21. The half with Back is the older test "a tap on Back goes back" |
| T-20 | PASS | `DetailSizesScreenshotTest`, 6 new pictures |
| T-21 | PASS | `DetailScreenTest`, 8 tests: the four parts of the plan, and a narrow window, a pane that starts lower, the keyboard and the size without a fold |
| T-22 | PASS | `DetailSizesScreenshotTest`, 2 new pictures |
| T-23 | PASS | `PaneShellScreenshotTest`, 6 pictures |
| T-24 | PASS | 2 pictures of the bar and 2 of the rail. All labels are whole. "Library" in the rail has about 5 dp left at its side |
| T-25 | PASS | [panes-debug-5556.txt](evidence/part-3/flows/panes-debug-5556.txt). Every step is in the output |
| T-26 | PASS, in two halves | [turn-release](evidence/part-3/turn-release/). The case asks for Library and an open Detail together. With nothing saved Library has no Detail, so the turn was done once with Feed and its Detail and once with Library. Each sentence of the case is shown by one of the two. Library with saved designs was not turned. See "The known points", 1 |
| T-27 | PASS, early | `smoke.yaml`, `save.yaml` and `panes.yaml` on `emulator-5556`, release |
| T-28 | PASS | [foldable](evidence/part-3/foldable/), 8 pictures, debug build. A changed value (63%) stayed after the device was opened and turned |
| T-29 | PASS, early | The ten older flows. See "Flows" |
| T-30 | PASS | `security-report-part-3.md`: 0 to fix, 4 notes. The tester compared its main claims with the saved outputs: the manifest is the same as in part 2, six new library entries and no known flaw, and `MainActivity` is not changed. The saved state has one new entry, the pane width, which is a layout number. The case says "nothing new", and the plan corrects that |
| T-31 | PASS | See "Test runs" |

## Test runs

| Check, by the planner, on `2f6c1ac` | Result |
|---|---|
| `./gradlew check --rerun-tasks` | Passed in 1 min 12 s. 806 of 806 tasks ran, none from the cache |
| Unit, screenshot and architecture tests in it, counted by the tester | 1145 passed, 0 failed, 0 errors, 0 skipped, in 149 files. 207 are screenshot tests. They ran at 19:51 and 19:52, after the commit at 19:51 |
| `./gradlew verifyRoborazziDebug` | Passed. The tests of all nine modules with pictures ran again. 207 baselines: the 193 of part 2, 32 new, 18 removed |
| `./gradlew :app:assembleRelease --rerun-tasks` | Passed. 564 of 564 tasks ran. The APK has 76,966,174 bytes |
| Tests of the Python scripts | 36 passed |

By module: settings 184, detail 179, data-generation 143, domain-generation 113, app 82, render 51, architecture 50, data-design 49, domain-design 48, feed 46, library 42, designsystem 39, benchmark 35, database 31, core-ui 25, navigation 18, data-settings 8, domain-settings 2.

The release APK in the build folder and the one on `emulator-5556` have the same SHA-256 ([s17](evidence/part-3/security/s17-end-state.txt)).

### Flows

No output has a failed step.

| Flow | `emulator-5554`, debug | `emulator-5556`, release |
|---|---|---|
| `panes.yaml`, new, wide window | | Passed. Also passed there with the debug build (T-25) |
| `smoke.yaml` | Passed | Passed |
| `save.yaml` | Passed | Passed |
| `slider.yaml` | Passed | |
| `slider-ends.yaml` | Passed | |
| `blur.yaml` | Passed | |
| `engine-reuse.yaml` | Passed | |
| `model-benchmark.yaml` | Passed | |
| `choose-model.yaml` | | Passed |
| `ai-models.yaml` | | Passed |
| `appearance.yaml` | | Passed |

### Pictures

No baseline was changed. Each new one was looked at once, and each is right in light and in dark:

| Pictures | What they show |
|---|---|
| `selectedCell`, 2 | The outline goes around the whole card of "Tidal Glass", with the title and the save button inside |
| Feed as a pane of 400, 600 and 800 dp, 6 | 2, 3 and 4 columns, with the outline on the first cell. A long title ends with "…", as `design.md` allows |
| "Saved" as a pane, 6 | The same, with the tag chips. At 600 dp the last chip goes past the edge, because the row scrolls sideways |
| Detail as a pane of 344, 584 and 704 dp, 6 | No Back button. The title starts at the left edge. The panels end inside a text or a row, because they scroll |
| Detail half open, 2 | The size buttons end just above the middle and the "Prompt" card starts at it. No control is on the line. The Back button shows, because this is one pane |
| The shell at 840, 1280 and 1600 dp, 6 | The rail, the left pane and "Pick a design" in the middle of the right pane |
| The bar and the rail at 200%, 4 | "Feed" and "Library" are whole |

The two pictures of the blur flow are right: with 0 dp the edge of the circle is sharp behind the card, and with 24 dp it is soft.

The screenshots of the emulators show what `device-runs.md` says, except for the points under "Mistakes in the notes".

## The known points

| # | Point | The tester's view |
|---|---|---|
| 1 | After the turn back in T-26 the panels of Detail start about 265 dp higher | Confirmed in the pictures. It breaks no criterion: AC-29 names the scroll position of the grid, not of the panels. `docs/project-overview.md` has a like gap for a turn of the phone |
| 2 | "Pick a design" shows for about a third of a second at a cold start | It breaks no criterion, because the grid has no design at that moment. It is a small flaw to the eye. Question 2 |
| 3 | A tap on another design swaps the right pane with no fade | No criterion asks for one. Question 3 |
| 4 | The focus does not move to the right pane | The right choice against the flaw of step 19, where the panels scrolled by themselves ([before](evidence/part-3/panes-look/06-turned-back.png), [after](evidence/part-3/panes-look/07-turned-back-after-fix.png)). Its test is in `PaneScenesTest`. Nobody tried it with a keyboard or a screen reader |
| 5 | `databaseErrorLight` gave a blank picture once | It passed in both runs here. The cause is not known, so it can come back. This part does not change that screen |
| 6 | `tabletopFold()` has no unit test | Harmless now. The foldable emulator shows that it finds the fold and lets it go again. A later change to it would not be noticed by a test |
| 7 | With the panels scrolled, a row can be cut at the fold | Harmless. What is left of the row is below the fold, and nothing of it can be touched above |

## Problems found

None that breaks a criterion which this part completes. One breaks AC-29, which part 5 completes, and it is older than this part: Feed comes back one row higher after a turn of a phone.

**To check it by hand:** on a phone-size window, scroll Feed down by exactly one row, so that "Paper Lantern" is the first title, turn to landscape and turn back. Expected: "Paper Lantern" is first again. Actual: "Tidal Glass" is first, one row higher. The offset inside the row stays. The likely cause: the grid remembers the first design of its top row, and with 4 columns that is "Tidal Glass". The dump of the landscape window fits this, but the code of the grid was not looked at. After two rows the place stays, because "Quiet Orchard" starts a row with 2 columns and also with 4.

## Mistakes in the notes

- **`plan-part-3.md`, under the test table:** "AC-29 passes in this part without the locks". The evidence does not show this for every scroll position on a phone.
- **`plan-part-3.md`, step 22, and `device-runs.md`:** "All eleven flows passed once each" and "Each flow ran once". There were 14 runs: `smoke`, `save` and `panes` ran twice, on two builds. The plan counts 13 and leaves out the debug run of `panes.yaml`.
- **`device-runs.md`, T-26:** `05-turned-back-value.png` and `08-feed-again.png` do not show the number 33 dp. Its label is scrolled out of view. The slider stands at 33 of 40, so the claim holds.
- **Not saved, so known only from the text of `device-runs.md`:** the outputs of `uiautomator dump`, the keyboard state, the 24 screenshots of the cold start, and the size of the model folder.
- **Still to tick or change:** step 23 of the plan, although the security report is there, and the status of part 3 in `parts.md`, which says "Not yet tested and security tested".

## Not verified

- **The scroll position of Library when a phone is turned.** It uses the same grid as Feed, so the same gap is likely. Feed was turned once after one row and once after two rows, and at no other place. See AC-29.
- **Library with saved designs in two panes on a device.** Only the empty Library was seen there. The tests and pictures use stand-ins or the screen alone.
- **Decision 20:** that a design stays open when it is no longer saved or the filter hides it. The code does it, because the first design is only selected when the list is on top. No test case asks for it, and no test shows it.
- **Back on Feed with two panes on a device.**
- **A window of 1600 dp, and dark mode with two panes, on a device.**
- **Two panes on a device that is half open with the fold level.** A test shows Detail as a pane there, no device run.
- **The keyboard and Expand while half open, on a device.** Tests show both.
- **Feed, "Saved" and Detail as panes at 200% font size.** No picture exists. AC-31 is completed in part 5.
- **A real foldable, a real tablet and a real phone.**
- **A window that the user resizes by hand,** as in split screen.
- **A screen reader or a hardware keyboard in use with two panes.**

## Questions for the developer

1. **Feed comes back one row higher after a turn of the phone** (AC-29, seen after a scroll of one row): fix it in part 5, or accept it and change the criterion? The tester would fix it in part 5, which completes AC-29, and check Library there too.
2. **"Pick a design" at a cold start:** accept it, or show an empty right pane while the grid loads? The tester would change it in part 4, which works on the same lists.
3. **No fade when the design in the right pane changes:** accept it? The tester would.
4. **The focus stays in the grid:** accept it for now? The tester would, and would try it once with a screen reader in part 5, with AC-32.

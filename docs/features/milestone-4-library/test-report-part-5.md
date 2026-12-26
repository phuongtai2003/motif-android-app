# Milestone 4, part 5: Presets, locks and Shuffle test report

- 27 December 2026. Judged at `c633d8e`. The full checks ran on `4342536`. `git diff --stat 4342536..HEAD` shows two `.md` files and nothing else
- Tester: Claude (Opus), did not build or plan the part
- **How this test worked:**
  - The planner ran the full checks, the flows and the device runs before this test. The tester ran no Gradle command and repeated no flow.
  - The tester counted the tests from the result files with a script, found each test case there, read the code of the tests and the main code of Shuffle, the locks and the grid, read the outputs of the flows, and looked at 16 pictures of the screenshot tests.
  - The tester made one run of its own with the release build on `emulator-5556`, 3 minutes. It shows three things that no saved evidence showed. See "The tester's own run".
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build, used by the planner only) and `emulator-5556` (`Motif_No_Model`, release build). No real phone was used
- Evidence is in `evidence/part-5/`, which is git-ignored, so the links only open in a local checkout

## Verdict

**Ready.**

- **Criteria that this part completes:** 13 of 13 pass (AC-29, AC-31 to AC-39, AC-45, AC-48, AC-49).
- **Criteria shown early:** AC-40, AC-42 and AC-43 hold so far. Part 6 completes them.
- **Test cases:** 38 of 38 pass. Two of them show less than their sentence says: T-27 (pictures of the locks) and T-35 (the flow does not see that a value changed). The tester's run fills both gaps.
- **Tests:** 1411 passed, 0 failed, 0 skipped.
- **Flows:** all thirteen passed, in 16 passing runs. `slider-ends.yaml` failed once first, because its drag heights were old, and passed after they were changed.
- **Problems:** none that breaks a criterion.

## Criteria

### Completed by this part

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-29 | **PASS** | **Grid:** Feed was scrolled by one row, and "Paper Lantern" is first at y = 711 px before the turn and after it (`grid-place/run.txt`). This was the FAIL of part 3. `DesignGridTest` failed before the fix (`fail-first/grid-place.txt`) and passes now. **Locks and values:** "Corner radius, 2 dp" and the closed lock of "Colors" stay after a turn (T-34, [picture](evidence/part-5/device-runs/t34/2026-12-27_013908/t34-lock-and-value-after-turn/takeScreenshot/4-lock-colors-after.png)). The security tester saw a shuffled value and a lock stay too. **Design and destination:** shown in part 3 | "Saved" and a collection use the same grid, but were not turned on a device. The locks were tried with a turn, not with a fold or a new window size. They are in the same ViewModel as the values, which part 3 did try with a fold |
| AC-31 | **PASS** | Pictures of Detail at 360, 412, 600 dp, as a pane of 344, 584 and 704 dp, half open, in landscape and at 200%, in light and dark. Feed, "Saved" and a collection at 200% break no word. `DesignCellTest`: all 10 sample titles are whole at 360 dp and 200%. The tester's run: every kind of row with its lock is whole at 360 dp and 200% | Most pictures of the sizes show only the lock of the Template card, see T-27. A title with too many words ends in "…", as decision 45 says |
| AC-32 | **PASS** | `DetailScreenTest` reads name, role and state of each row lock, panel lock and the template lock. It measures 48 dp for each lock and for Shuffle, with no shared touch target. `DatabaseErrorScreenTest`: "Try again" has 48 dp, open since part 2 | The touch targets are measured at the normal font size |
| AC-33 | **PASS** | `DetailScreenTest`: a lock for each row and for the template. Shuffle shows after a scroll to the end and with an expanded design, and not with the keyboard open. The slider of a locked row still works. The pictures `locksLight` and `locksDark`: a closed lock is a filled icon on a sticker, an open one is an outline with no sticker, so the shape differs and not only the color | |
| AC-34 | **PASS** | `ShuffleOfSamplesTest`: 100 shuffles for each of the 10 sample designs, so 1000, with random locks and the real files. Each of the 3 templates gets at least 300. `ShuffleTest`. `shuffle.yaml`: the locked colors stay | |
| AC-35 | **PASS** | `ShuffleOfSamplesTest`: all 1000 results pass `validateRecipe` with no repair and have at least 4.5 to 1. `ShuffleTest`: a locked white text gets the dark tone, an open text becomes black on `#777777` and white on `#737373`, and a locked gray on gray stays with the best pair | |
| AC-36 | **PASS** | `ShuffleTest` and `ShuffleOfSamplesTest`: values in the range of the picked style or of the shared token, and colors of one palette of the tone | No test checks that every pair of a style and a tone can come. The code mixes all 49 pairs at random and takes the first that can be read. Different pairs were seen on the devices |
| AC-37 | **PASS** | The tester's run, release build, airplane mode, no model: one tap changed the design and the prompt ([before](evidence/part-5/tester/1-before.png), [after](evidence/part-5/tester/2-after-shuffle.png)). `DetailViewModelTest`: the new prompt is the one of the new recipe. `DetailRulesTest`: Detail uses nothing of the generation module | "At once" was not measured. The first look at the screen, a few seconds after the tap, had the new values |
| AC-38 | **PASS** | `DetailViewModelTest`: the template starts locked and nothing else. `ShuffleTest`: any template of the type and never another type, with its default texts. The tester's run: with the lock open the picks were music player card, music player card, sample card, and the sample card has its default texts ([picture](evidence/part-5/tester/3-other-template.png)) | |
| AC-39 | **PASS** | `ShuffleTest`: every row and the template locked, one template of the type, and a spring press. `DetailViewModelTest`: nothing changes and the message comes. `shuffle.yaml` shows "Everything is locked" on both builds | |
| AC-45 | **PASS** | The tester compared `presets.json` with the JSON of section 6.8 by a script: equal, 7 styles and 7 tones. `PresetsTest` refuses a range or option outside the shared token. `PresetsFileTest`: every palette with every style has at least 4.5 to 1 | |
| AC-48 | **PASS** | `ShuffleTest`: style and tone tags are replaced, stay when all colors or all style values are locked, and at most 4 are kept. The tester's run: "Tidal Glass" had the tags glassmorphism, calm, ocean. The saved copy has editorial, mono, calm, ocean, and "Saved" shows it under "editorial" and under "mono" ([picture](evidence/part-5/tester/4-library.png)) | |
| AC-49 | **PASS** | `DetailScreenTest`: each heading has a lock, it is on when each of its rows is locked, and a tap asks for the other state. `DetailViewModelTest`: it locks and opens every token of the panel. `shuffle.yaml` locks all four panels by it | Opening a panel by its lock is shown by tests only |

### Early, completed by part 6

| AC | So far | The proof | What is missing |
|---|---|---|---|
| AC-40 | Holds on the emulator | Drag of "Blur", release build: 95 frames, 96.8% within 32 ms, 90% within 20 ms (`frame-times/run-1.txt`). The limit is 90% within 32 ms | The real phone, and a scroll of Feed |
| AC-42 | Holds | `check` passed, with the new rule that `DetailViewModel` has no `SavedStateHandle` | The end of the milestone |
| AC-43 | Holds | Every test and all thirteen flows ran | The repeat at the end |

None of these criteria says what somebody with `adb` or another app can do. `security-report-part-5.md` says ready: 0 must fix, 0 should fix, 4 notes. It also shows that values and locks are gone after a process end, as planned.

## The tester's own run

Release build on `emulator-5556`, after it answered `Motif_No_Model`. The installed APK has the same SHA-256 as `build/apks/app-release.apk`. The script, its output and the pictures are in [tester](evidence/part-5/tester/).

| What | Why | Result |
|---|---|---|
| Shuffle in airplane mode, with the prompt read before and after | `shuffle.yaml` does not check that anything changed | The prompt went from "dark blue (#0E2A33) … clean sans-serif font" to "pale magenta (#FBEFF5) … monospace font" |
| Shuffle with an open template lock, then Save, then the tags in "Saved" | No device run had opened the template lock | "Sample card" at the third tap. "Saved as a new design". The copy shows under its new tags |
| Detail at 360 dp and 200% font size, scrolled to its end | The pictures that the builder looked at were not kept | Every kind of row is whole with its lock: [Colors](evidence/part-5/tester/6-detail-360dp-200-15.png), [Shape](evidence/part-5/tester/6-detail-360dp-200-18.png), [Motion](evidence/part-5/tester/6-detail-360dp-200-25.png). At the end the last row is clear of Shuffle |

No crash is in the log. The run was made once, and every step worked at the first try.

## Test cases

"Tests" is the number in the whole class, from the result files of `end-of-part/`. All of them passed.

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | `PresetsTest`, 13 tests |
| T-2 | PASS | `PresetsJsonTest`, 6 tests |
| T-3 | PASS | `PresetsFileTest`, 4 tests, and the comparison by the tester's script: equal |
| T-4 | PASS | `ShuffleTest`, 24 tests with those of T-5 to T-9 |
| T-5 | PASS | `ShuffleTest` |
| T-6 | PASS | `ShuffleTest`, four tests |
| T-7 | PASS | `ShuffleTest`, six tests |
| T-8 | PASS | `ShuffleTest`, three tests |
| T-9 | PASS | `ShuffleTest`, four tests, and `ShuffleDesignTest`, 1 test |
| T-10 | PASS | `ShuffleOfSamplesTest`, 8 tests on the same 1000 shuffles |
| T-11 | PASS | `RoomDesignRepositoryTest`, 16 tests with that of T-12. It failed first with `No enum constant … HOLOGRAM` (`fail-first/save-copy-type.txt`) |
| T-12 | PASS | `RoomDesignRepositoryTest` |
| T-13 | PASS | `StickerToggleButtonTest`, 7 tests, and `StickerSheetScreenshotTest`, 2 pictures. The own colors themselves are seen only in the pictures of the locks |
| T-14 | PASS | `DetailViewModelTest`, 40 tests with those of T-15 to T-19 |
| T-15 | PASS | `DetailViewModelTest`, three tests |
| T-16 | PASS | `DetailViewModelTest` |
| T-17 | PASS | `DetailViewModelTest` |
| T-18 | PASS | `DetailViewModelTest` |
| T-19 | PASS | `DetailViewModelTest`. It shuffles until the other template comes, at most 50 times |
| T-20 | PASS | `DetailRulesTest`, 3 tests. It reads the ViewModel only. A lock that a composable saved would not be found. The tester read the code: there is none |
| T-21 | PASS | `DetailScreenTest`, 88 tests with those of T-22 to T-26. Five tests for this case |
| T-22 | PASS | `DetailScreenTest`, three tests |
| T-23 | PASS | `DetailScreenTest`, the test that goes through every message |
| T-24 | PASS | `DetailScreenTest`, three tests |
| T-25 | PASS | `DetailScreenTest`, two tests |
| T-26 | PASS | `DetailScreenTest`, two tests |
| T-27 | PASS, but it shows less than its sentence | `DetailSizesScreenshotTest`, 20 pictures, and `DetailScreenScreenshotTest`, 23. Only the pictures at 600 dp and in the pane of 704 dp show locks of rows. The two pictures `locks…` show all rows, at 412 dp and the normal font size. For 360 dp and 200% see the tester's run |
| T-28 | PASS | `flows/shuffle-5554/run-1.txt`: 45 steps completed, none failed |
| T-29 | PASS | `DesignCellTest`, 4 tests. Its ten titles are the ones of the sample designs |
| T-30 | PASS | The three light or dark pictures that the tester looked at: "Midnight / Aquariu…", no word broken |
| T-31 | PASS | `DesignGridTest`, 20 tests. It failed first: the third design was 591 px lower than before the turn |
| T-32 | PASS | `grid-place/run.txt`. The debug build was the one before decision 44. The code of the grid did not change after it, only the smallest size of a title |
| T-33 | PASS | `DatabaseErrorScreenTest`, 10 tests |
| T-34 | PASS | `device-runs/t34-run-1.txt` and its picture |
| T-35 | PASS, but the flow shows less than AC-37 | `flows/shuffle-5556-airplane/run-1.txt`, with `airplane_mode_on=1` and "Network is unreachable". The flow checks that the locked colors stay. It would also pass if the first tap on Shuffle changed nothing. See "The tester's own run" |
| T-36 | PASS, early | See AC-40 |
| T-37 | PASS, early | See "Flows" |
| T-38 | PASS | See "Test runs" |

## Pictures the tester looked at

| Picture | Seen |
|---|---|
| Detail `locksLight`, `locksDark` (the dark one from the design to the prompt) | Closed and open locks of rows, panels and the template. Shuffle is below the last panel |
| Detail at 360 dp (light), 600 dp (dark), 200% (light), landscape (light), half open (light) | Nothing is cut. Shuffle has its word, and only its icon in landscape. It lies over text that can scroll |
| Detail as a pane of 344 (dark), 584 (dark) and 704 dp (light) | The same |
| Detail expanded, and the color picker at 200% (light) | Expanded, Shuffle is below the size buttons and covers nothing. With the picker it lies over rows that can scroll |
| 200%: Feed (light), "Saved" (dark), a collection (light) | "Midnight" is whole now |
| The sheet of icons (light) | The two locks and Shuffle |

The other pictures of each pair match their baselines (`verifyRoborazziDebug`) and were not opened.

## Test runs

| Check, by the planner, on `4342536` | Result |
|---|---|
| `./gradlew check --rerun-tasks` | Passed in 1 min 21 s. 806 of 806 tasks ran |
| Unit, screenshot and architecture tests in it, counted by the tester | 1411 passed, 0 failed, 0 errors, 0 skipped, in 174 files and 18 modules. 253 are screenshot tests. They ran at 02:05 and 02:06, after the commit at 02:04 |
| `./gradlew verifyRoborazziDebug` | Passed. 253 baselines: 2 new and 49 changed in this part, none removed |
| `./gradlew :app:assembleRelease --rerun-tasks` | Passed. 564 of 564 tasks ran |
| Tests of the Python scripts | 36 passed |

By module: detail 212, settings 184, library 145, data-generation 143, domain-generation 113, domain-design 100, app 94, data-design 79, architecture 54, render 51, feed 47, database 44, designsystem 41, core-ui 38, benchmark 35, navigation 21, data-settings 8, domain-settings 2.

### Flows

Read from the output of each run. Apart from the first run of `slider-ends.yaml` no output has a failed step.

| Flow | `emulator-5554`, debug | `emulator-5556`, release |
|---|---|---|
| `shuffle.yaml`, new | Passed | Passed, in airplane mode |
| `smoke.yaml` | Passed | Passed |
| `save.yaml` | Passed | Passed |
| `slider.yaml` | Passed | |
| `slider-ends.yaml` | Failed, then passed after new drag heights | |
| `blur.yaml` | Passed | |
| `engine-reuse.yaml` | Passed | |
| `model-benchmark.yaml` | Passed | |
| `choose-model.yaml` | | Passed |
| `collections.yaml` | | Passed |
| `ai-models.yaml` | | Passed |
| `appearance.yaml` | | Passed |
| `panes.yaml`, wide window | | Passed |

**The failure of `slider-ends.yaml` was in the flow, not in the app.** It drags at fixed heights, and the rows are higher since they have locks. The change moves heights and takes one swipe away. Every check of the flow is still there. The two pictures of `blur.yaml` were not looked at.

## Problems found

None that breaks a criterion.

**One weak spot of a test:** `shuffle.yaml` does not notice a Shuffle that changes nothing. Unit tests and the tester's run cover it. A check that one open value is different after the first tap would close it.

## Notes about the docs

- **`docs/motif.md`, progress of Milestone 4:** "Its test report and its security report are not written yet" is out of date with this report. The same for "Its reports follow" in `parts.md`. Step 35 is there for it.
- **`docs/motif.md`, the lines about Maestro:** they still tell the runs at the end of part 4. The runs of the thirteen flows at the end of part 5 are not there. It says less than the evidence, not more.
- **`plan-part-5.md`, "Decisions to check", 12:** ten pull requests. There are eleven, as `parts.md` says.
- **Known gaps of `docs/project-overview.md`:** the points about a shuffle, the locks, the grid and the pictures fit the code and the pictures. The two about 8 dp of a corner and about the size switch on a half open foldable were not checked. The tester found nothing that says more than the evidence.

## Not verified

- **"Saved" and a collection turned on a device after a scroll.** They use the same `DesignGrid`.
- **Feed that comes back from Detail in a window with one pane and a rail.** The known gap stays, and the docs say so.
- **A design that is added or removed above the saved place of a grid.** The place is a number, so it can be one design off.
- **Locks through a fold, or from two panes to one.**
- **A slider that is moved, or a second tap, while a shuffle runs** (security note 1). Read in the code only.
- **A shuffle with an open template lock and every row locked** can pick the same template. Then nothing changes and no message shows. The docs name it.
- **Locks at 200% font size in a pane of 344 dp,** and the locks at 360 dp and 200% in dark mode.
- **Feed, "Saved" and Detail as panes at 200%.**
- **A screen reader in use.** Tests read what it would get.
- **A real phone, a real tablet and a real foldable.**

## Device time and state

- The tester used `emulator-5556` for 3 minutes. The planner used about 25 minutes, more than the 15 of the budget, and says so. The security tester used about 8.
- `emulator-5556`: the release build is installed. "Choose your AI model" was answered with "Not now", so the app opens with Feed. Nothing is saved. One copy without a save mark is still in the database, because "Remove from saved" keeps it (security note 2). Window size, font size and airplane mode are back to normal.
- `emulator-5554` and the real phone were not touched by the tester.

## Questions for the developer

None that block the merge.

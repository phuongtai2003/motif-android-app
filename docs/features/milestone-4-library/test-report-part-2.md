# Milestone 4, part 2: The cell, Save and Library test report

- 26 December 2026. Judged at `1eee178`. The checks and the flows ran on `49e6bfd`. The commits after it change only `.md` files, and none of them is `docs/sample-prompts.md`, the one document that a test reads
- Tester: Claude (Opus), did not build the part
- **How this test worked:**
  - The planner ran the checks, the flows and the device tests. The tester repeated none of them and ran no Gradle.
  - The tester counted the tests from the XML files, read the changed code and the tests of T-1 to T-29, read the saved outputs, and looked at all 91 new or changed pictures.
  - The tester made one device run of its own, about one minute, for one sentence of AC-22 that no saved output proved.
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build) and `emulator-5556` (`Motif_No_Model`, release build). The developer's phone was not used
- Evidence is in `evidence/part-2/`, which is git-ignored, so the links only open in a local checkout. The tester's own file is in `evidence/part-2/tester/`

## Verdict

**Ready.**

- **Criteria that this part completes:** 11 of 11 pass. AC-47 passes without its sentence about the long press, which comes in part 4 (decision 16).
- **Criteria shown by half or early:** 8. What exists of each holds. None of them is finished, and each stays open for a later part.
- **Test cases:** 36 of 36 pass.
- **Tests:** 1077 passed, 0 failed, 0 skipped. The picture comparison passed for the project's 193 baselines.
- **Flows:** all ten passed, in 12 runs.
- **One visible flaw:** at 200% font size a long title in a cell breaks inside a word. See question 1.

## Criteria

### Completed by this part

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-5, the changed part ("Try again") | **PASS** | `MainViewModelTest`, 22 tests: a try opens the storage once more, then goes on or stays on the error screen. `DatabaseErrorScreenTest`, 9 tests. Four pictures | "Try again" was not tapped with a damaged database on a device. The rest of AC-5 was tested in part 1 |
| AC-11 | **PASS** | `save.yaml` on both emulators saves and removes a mark. The saved state is a filled bookmark on a sticker, the other an outline, so it is more than color | |
| AC-12 | **PASS** | `DetailViewModelTest`, 28 tests, and `DetailScreenTest`, 60 tests | The second tap in Detail was not seen on a device |
| AC-13 | **PASS** | `RoomDesignRepositoryTest`: the copy has its parent, and the parent's row is as before. On the release build: a changed slider, Save, "Saved as a new design", and Library then holds both ([s15](evidence/part-2/security/s15-release-5556-steps.txt)) | |
| AC-14 | **PASS** | `DesignDaoTest` for the order, `LibraryViewModelTest`, `LibraryScreenTest`, the pictures, and `save.yaml` | |
| AC-21 | **PASS** | `NavigationPlaceTest` with the five windows, `MotifNavigationTest`, six pictures. The selected item has a pill behind its icon. On the emulator: a bar in portrait, a rail in landscape | |
| AC-22 | **PASS** | `NavigatorTest`, 12 tests. `save.yaml`: Feed is still at "Lemon Press" after Library, and Back from Library shows Feed. Back on Feed closes the app: the tester's own run ([ac22-back-on-feed-5556.txt](evidence/part-2/tester/ac22-back-on-feed-5556.txt)) | The criterion is about a change between the two destinations. For the way back from Detail or Settings, see point 4 below |
| AC-23 | **PASS** | `NavigationPlaceTest` with the key of each screen. `save.yaml`: Detail has no "Library". The tester's run: "Choose your AI model" has none | The error screen has no bar by the code: it is drawn outside the part of the app that has one |
| AC-46 | **PASS** | `LibraryViewModelTest` and `LibraryScreenTest`. On the release build, the tag "harbor" left only "Slow Harbor" ([s15](evidence/part-2/security/s15-release-5556-steps.txt)) | |
| AC-47 | **PASS, without its sentence about the long press** | `DesignPreviewTest`, `AtLeastColumnsTest`, `DesignGridTest`, and the pictures of Feed and Library: 2 columns at 360 and 412 dp, then 3, 4, 6 and 8 | The long press comes in part 4 |
| AC-50 | **PASS** | `RoomDesignRepositoryTest`: each of the three writes answers `Failed` on the SQL exception. `DetailViewModelTest`: the mark stays, "Couldn't save" shows. `FeedViewModelTest` and `LibraryViewModelTest`: the cells stay | No full storage was tried on a device. The exception comes from a fake DAO. The security test found that SQLCipher throws children of the same exception ([s28](evidence/part-2/security/s28-sqlcipher-exceptions.txt)) |

### By half or early, completed by a later part

| AC | So far | The proof | What is missing |
|---|---|---|---|
| AC-4 | Half, holds | A saved design is there after the app was closed (`save.yaml`) and after a restart of the emulator (T-33) | Collections, part 4 |
| AC-8 | Early, holds | `smoke.yaml` and `save.yaml` pass on the release build | The last repeat, part 6 |
| AC-30 | Half, holds | Library shows again after Android ended the process (T-34) | An open collection, part 4 |
| AC-31 | Half, holds with one flaw | Feed, "Saved" and Detail at every size, in light and dark. No letter or control is cut, but see question 1 | The panes in part 3, the collection in part 4. Completed in part 5 |
| AC-32 | Early, holds with one gap | The save toggle, the chips and the items of the bar are tested for 48 dp, name, role and state. "Try again" is tested for name and role | A test of the 48 dp of "Try again". It is a stock Material button, which has them by itself. New controls of later parts. Completed in part 5 |
| AC-40 | Early, holds | Feed scroll on the emulator: 102 frames, all within 32 ms | The test phone and the slider, part 6 |
| AC-42 | Holds for this part | `check` passes. New rules in `RenderRulesTest` and `NavigationRulesTest` | Rules of later parts |
| AC-43 | Early, holds | Every test and all ten flows ran from scratch | The repeat at the end, part 6 |

## Test cases

"Tests" is the number in the whole class, counted in the result files.

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | `MainViewModelTest`, 22 tests |
| T-2 | PASS | `DatabaseErrorScreenTest`, 9 tests |
| T-3 | PASS | `DatabaseErrorScreenScreenshotTest`, 4 pictures |
| T-4 | PASS | `DesignDaoTest`, 9 tests |
| T-5 | PASS | `RoomDesignRepositoryTest`, 11 tests |
| T-6 | PASS | `StickerToggleButtonTest`, 5 tests. `StickerSheetScreenshotTest`, 2 pictures |
| T-7 | PASS | `DesignPreviewTest`, 4 tests. The layout is checked by comparing pixels with a frame of 360 dp |
| T-8 | PASS | `AtLeastColumnsTest`, 3 tests |
| T-9 | PASS | `DesignCellTest`, 2 tests |
| T-10 | PASS | `DesignGridTest`, 9 tests. That the type sticker is gone is shown by the pictures and the removed code, not by a test |
| T-11 | PASS | `DesignGridScreenshotTest`, 2 pictures |
| T-12 | PASS | `RenderRulesTest`, 3 tests. The rule for `:core:ui` plants no breaking file, as the one of T-29 does. By reading, it fails on any such import |
| T-13 | PASS | `FeedViewModelTest`, 7 tests |
| T-14 | PASS | 22 pictures match. No letter or control is cut. A long title ends with "…", as `design.md` allows. The break inside a word is question 1 |
| T-15 | PASS | [feed-scroll](evidence/part-2/feed-scroll/), on commit `0f37681`: 100% within 32 ms, 90th percentile 20 ms. See "Not verified" |
| T-16 | PASS | `DetailViewModelTest`, 28 tests |
| T-17 | PASS | `DetailScreenTest`, 60 tests |
| T-18 | PASS | `DetailScreenScreenshotTest` and `DetailSizesScreenshotTest`. The case of 360 dp and 200% together is a test of `DetailScreenTest`, not a picture |
| T-19 | PASS | `LibraryViewModelTest`, 9 tests with those of T-22 |
| T-20 | PASS | `LibraryScreenTest`, 11 tests with those of T-23 |
| T-21 | PASS | `LibraryScreenScreenshotTest`, 4 pictures |
| T-22 | PASS | `LibraryViewModelTest` |
| T-23 | PASS | `LibraryScreenTest` |
| T-24 | PASS | `LibrarySizesScreenshotTest`, 16 pictures. The same note as T-14 |
| T-25 | PASS | `NavigatorTest`, 12 tests. `backStacksInUse` of the plan is now `destinationsInUse` |
| T-26 | PASS | `NavigationPlaceTest`, 3 tests |
| T-27 | PASS | `MotifNavigationTest`, 6 tests |
| T-28 | PASS | `MotifNavigationScreenshotTest`, 6 pictures |
| T-29 | PASS | `NavigationRulesTest`, 3 tests. A planted file is found |
| T-30 | PASS | `save.yaml` on `emulator-5554`, debug. Every step is in the output |
| T-31 | PASS, early | The nine older flows. See "Flows" |
| T-32 | PASS, early | `smoke.yaml` and `save.yaml` on `emulator-5556`, release |
| T-33 | PASS | "Tidal Glass" is in Library before and after, and the emulator really started again. The picture was looked at |
| T-34 | PASS | Second try: the process was gone after `am kill`, a new one came, the activity was the same, and Library showed. The first try showed Feed. The planner says that it started the app with two different intents. The saved file does not prove that reason, but the second try stands by itself |
| T-35 | PASS | `security-report-part-2.md`: 0 to fix, 5 notes. The tester compared its main claims with the saved outputs: they agree |
| T-36 | PASS | See "Test runs" |

## Test runs

| Check, by the planner, on `49e6bfd` | Result |
|---|---|
| `./gradlew check --rerun-tasks` | Passed in 1 min 22 s. 806 of 806 tasks ran, none from the cache |
| Unit, screenshot and architecture tests in it, counted by the tester | 1077 passed, 0 failed, 0 errors, 0 skipped, in 144 files. They ran at 17:05 and 17:06, after the commit at 17:04 |
| `./gradlew verifyRoborazziDebug` | Passed. The tests of all nine modules with pictures ran again. No file changed. 193 baselines |
| `./gradlew assembleRelease` with `--rerun-tasks` | Passed. 555 of 555 tasks ran. The APK has 76,850,819 bytes |
| Tests of the Python scripts | 36 passed |

By module: settings 184, detail 168, data-generation 143, domain-generation 113, app 53, render 51, data-design 49, domain-design 48, feed 44, architecture 42, library 40, designsystem 38, benchmark 35, database 31, core-ui 16, navigation 12, data-settings 8, domain-settings 2.

The release APK in the build folder and the one on `emulator-5556` have the same SHA-256.

### Flows

Each run ended with 0.

| Flow | `emulator-5554`, debug | `emulator-5556`, release |
|---|---|---|
| `smoke.yaml` | 20 s | 18 s |
| `save.yaml`, new | 45 s | 42 s |
| `slider.yaml` | 40 s | |
| `slider-ends.yaml` | 135 s | |
| `blur.yaml`, both pictures looked at | 34 s | |
| `engine-reuse.yaml` | 85 s | |
| `model-benchmark.yaml` | 50 s | |
| `choose-model.yaml` | | 16 s |
| `ai-models.yaml` | | 19 s |
| `appearance.yaml` | | 36 s |

### Pictures

All 91 new or changed baselines were looked at once: 37 of Detail, 20 of Feed, 20 of Library, 6 of the bar and the rail, 4 of the error screen, 2 of the sticker sheet and 2 of the grid. So were the pictures of T-33 and T-34 and those of the bar on the emulator.

### The state of the devices

- `emulator-5554`: the tester did not touch it.
- `emulator-5556`: the release build of this part, with its data cleared after the tester's run. "Choose your AI model" comes first, and nothing is saved.

## The builders' own points

| # | Point | The tester's view |
|---|---|---|
| 1 | At 200% font size a long title breaks inside a word | A real flaw, small. No letter is lost except by the "…". It does not break "no text is cut". Question 1 |
| 2 | Feed has 8 columns at 1600 dp without the rail | Harmless. AC-47 asks for more columns when cells of 180 dp fit |
| 3 | Detail's title gets smaller when it does not fit | Good. Without it the bar cut the title. `design.md` says it now |
| 4 | With a rail, the grid can come back from Detail or Settings up to one row higher | Harmless for this part. AC-22 speaks of a change between Feed and Library, and that keeps the position. Part 3 changes this layout and should look at it again |
| 5 | `save` and `unsave` of a design that is gone answer `Written` | Harmless now, because nothing deletes a single design. It must change when a delete comes |
| 6 | A failed save in a cell says nothing | As decided (decision 15) |
| 7 | The row of chips ends at the margin of the grid | Harmless. The row scrolls sideways, so every chip can be reached |
| 8 | No test draws the bar at 200% font size | A gap in the proof. AC-31 names the screens, not the bar, so no criterion of this part fails. Best closed in part 3, which works on the layout |
| 9 | `smoke.yaml` looks for "Feed", which is now also in the bar | The check is weaker, because "Feed" now also shows on Library. The flow still checks the designs, and `save.yaml` checks that Feed is back by its "Settings" button. Harmless |

The other points of "Changes to the plan" are harmless. The tester found no change in the code that the list leaves out.

## Problems found

None that breaks a criterion. The flaw of point 1 is the only visible one.

**From the security report:** `saveCopy` crashes when the stored component type is unknown. Only the app writes that value, so it can't happen today. See question 2.

## Not verified

- **Scroll speed of the final build.** T-15 was measured before the bar, Library and Save in Detail were there. Library's scroll was not measured. Part 6 measures on the phone.
- **The 48 dp of "Try again".** No test measures them. No test case of the plan asks for it, but AC-32 does, by part 5.
- **A full storage on a device,** and what SQLCipher logs then.
- **"Try again" with a damaged database on a device.**
- **A real phone.** Everything ran on emulators.
- **Feed and Library at 360 dp and 200% font size together,** the bar and the rail at 200%, and the error screen in landscape or at 200%. No picture exists.
- **A turn of the device while Library or its filter is open.**
- **A screen reader in use.** The tests read the names, roles and states only.

## Questions for the developer

1. **The title that breaks inside a word at 200% font size:** accept it, or fix it in part 5, which completes AC-31? The tester would fix it there, for example with a smaller title when a word does not fit, as Detail does.
2. **The crash of `saveCopy` on an unknown component type** (security note 3): fix it now or with part 5? Part 5 is early enough.

# Milestone 4: Library test report

- 27 December 2026, third round. Judged at `eb58810`. The full checks and all thirteen flows ran on `ec03abb`, the phone runs with builds of `ac61bdd`
- Tester: Claude (Opus), did not plan or build the milestone
- **Who ran what:** runner agents (Opus) ran the checks and the flows. The planner ran the phone block with the developer. The tester ran no Gradle command and used no device. The tester judged the saved files, the code and the tests, and called the compiled name rule on the computer in the second and third round
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build), `emulator-5556` (`Motif_No_Model`, new install of the release build), and the vivo V2352A with Android 16
- Evidence is in `evidence/part-6/`, which is git-ignored. File names below are in that folder when no other folder is named

## Verdict

**Ready.** All 51 criteria pass, and all 16 test cases pass.

- The first round failed AC-42 and AC-51, the second one AC-51 again. Both are settled. See "The three rounds".
- **For the developer to see:** after the decision to fix the code, the words of AC-51 changed once more without a question. "A skin tone" became the Unicode kind "modifier symbol", which also holds signs such as `^`. It changes no code, and it follows decision 50: the rule reads the Unicode kind.
- The numbers of the phone are from the build before the last fix. See "Phone" for why they still count.

## Criteria

How a criterion of an earlier part was judged:

- **(a)** its pictures did not change since the report of that part, and they match now
- **(b)** its source files did not change since that commit. Commands and output are in `tester/carry-over.txt`
- **(c)** its files changed, and the row says why the change can't touch it
- **again** it was judged again from a test or flow of the final run

Every named test passed in all three final runs (`tester/all-tests.txt`, `round-2-all-tests.txt`, `round-3-all-tests.txt`). The commits are: part 1 `61d10a5` (the database error screen `1eee178`), part 4 `820f363`, part 5 `c633d8e`.

**Why the other results of the earlier rounds still hold:** since the first round, the only file of the app that changed is `CollectionName.kt`: one constant and one small function. The other changed files outside `docs/`, `.claude/` and `.maestro/` are tests (`tester/round-3-git-and-searches.txt`). Only `CreateCollection` and `RenameCollection` call the rule. So it can touch AC-51, AC-18, AC-16 and AC-20, and nothing else. Their tests and `collections.yaml` ran again. Everything that rests on a flow now rests on the new flows (`fix-round-2/flows/`).

### Completed by part 6

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-8 | **PASS** | `smoke`, `save` and nine more flows pass on a new install of the release build of `ec03abb` with R8 (`fix-round-2/flows/runs.txt`) | Inconclusive in part 1, now complete |
| AC-40 | **PASS** | On the vivo: Feed scroll 136 frames, 100% within 32 ms. "Blur" of "Tidal Glass" 119 frames, 99.2%. Counted again from the histograms in `vivo/frame-times/` | One run of 2 seconds each, with the build of `ac61bdd` |
| AC-41 | **PASS** | Median 232 ms before the database, 258 ms after it (`vivo/start-time-before.txt`, `start-time-after.txt`) | `TotalTime` ends at the first frame of the app. Feed may still be loading in it. One phone, signed with the debug key, with the build of `ac61bdd` |
| AC-42 | **PASS** | The layer rules cover the new modules, and `check` passes. The three rules that had no test have one now. Each failed on a break that was planted in the real code (`fix-round/rule-1-fails.txt` to `rule-3-fails.txt`) | See "AC-42: the other lines of `conventions.md`" |
| AC-43 | **PASS** | 1427 tests and all thirteen flows ran again from scratch on `ec03abb`, and all passed. `save.yaml` finds a saved design after a restart | |
| AC-44 | **PASS** | See T-7 | |
| AC-51 | **PASS** | Every clause is true for every Unicode character (`tester/round-3-name-probe.txt`). The message and "nothing is stored" are in T-2 and T-3 | See "The name rule" |

### Database

| AC | Result | How | Proof |
|---|---|---|---|
| AC-1 | **PASS** | (c) | Later commits only added queries for saving and collections. The tables, the samples and the first fill are the same. `EncryptedDesignStorageTest` passes. The first start on the vivo shows the samples in order |
| AC-2 | **PASS** | (b) | The file on the vivo starts with `843a dd3c be12 5d89`, not with `SQLite format 3`. Rests on `security-report.md`, section 2 |
| AC-3 | **PASS** | (b) | The key on the vivo has security level 1, the trusted environment (T-13). Rests on `security-report.md`, section 2. StrongBox has run on no device |
| AC-4 | **PASS** | (b) | `save` and `collections` also restart the app in the final run. The restart of the device was in an earlier part |
| AC-5 | **PASS** | (b) | Failed first in part 1, then the developer reworded it (decision 12). The gate and the screen did not change since |
| AC-6 | **PASS** | again | `DatabaseRulesTest`, 5 tests |
| AC-7 | **PASS** | again | `zipalign -c -P 16` passes on the final APK. All four `libsqlcipher.so` are aligned to 0x4000 (checked again on `ec03abb`, `tester/round-3-ac7.txt`). The release build opened its database in the flows |
| AC-9 | **PASS** | (b) | The schema file of version 1 did not change |
| AC-10 | **PASS** | again | The final APK has the same permissions, `allowBackup` is false and the backup rules are set (`security/r2-s06`, `r2-s07`). Rests on `security-report.md`, section 3 and the "Backup" check. A real backup was only tried in part 1 |

### Save and Library

| AC | Result | How | Proof |
|---|---|---|---|
| AC-11 | **PASS** | again | `save.yaml`. `DesignGridTest`: the save button is a switch with its state |
| AC-12 | **PASS** | again | `DetailViewModelTest`: "Save keeps a design that is not changed, and a second tap removes it from saved" |
| AC-13 | **PASS** | again | `DetailViewModelTest` and `RoomDesignRepositoryTest`: the copy has the values of the screen, and its parent stays as it was |
| AC-14 | **PASS** | again | `save.yaml`, `LibraryViewModelTest` (last saved first), `LibraryScreenTest` (empty state) |
| AC-15 | **PASS** | again | `DesignGridTest`, `DetailScreenTest` and `RoomDesignRepositoryTest`: the question, "Cancel" and "Remove" |
| AC-16 | **PASS** | again | `collections.yaml`, `AddToCollectionViewModelTest`, `AddToCollectionSheetTest` |
| AC-17 | **PASS** | (b) | Also in `collections.yaml` |
| AC-18 | **PASS** | again | `CollectionNameTest`, `CreateCollectionTest`, `RenameCollectionTest`, `CollectionNameDialogTest` |
| AC-19 | **PASS** | (b) | Also in `collections.yaml` |
| AC-20 | **PASS** | (c) | The screen of a collection did not change. The shared grid got a smaller title and its own scroll place. The name rule only refuses more names. `collections.yaml` passes |
| AC-46 | **PASS** | again | `LibraryViewModelTest`, `LibraryScreenTest` |
| AC-47 | **PASS** | again | `DesignPreviewTest`, `AtLeastColumnsTest`, `DesignGridTest`. The long press is in `collections.yaml` |
| AC-50 | **PASS** | again | Tests of the Detail, Feed and Library view models and of both Room repositories, with a write that fails. Never seen on a device |

### Navigation and window sizes

| AC | Result | How | Proof |
|---|---|---|---|
| AC-21 | **PASS** | (b) | |
| AC-22 | **PASS** | again | `save.yaml` finds Feed where it was left. `PaneScenesTest` and `NavigatorTest` test Back |
| AC-23 | **PASS** | (b) | |
| AC-24 | **PASS** | (b) | Also `PaneScenesTest` |
| AC-25 | **PASS** | again | `panes.yaml`, `SelectFirstDesignTest`, `DesignGridTest` |
| AC-26 | **PASS** | (b) | Also `PaneScenesTest` |
| AC-27 | **PASS** | again | `DetailScreenTest` for a phone, a wide window and landscape. The tester looked at the pictures of the 584 dp and 704 dp panes |
| AC-28 | **PASS** | again | The "half open" tests of `DetailScreenTest`. The tester looked at the half open picture. The run on the foldable emulator was in part 3, before the Shuffle button |
| AC-29 | **PASS** | (b) | Failed in part 3, fixed in part 5 |
| AC-30 | **PASS** | (b) | |
| AC-31 | **PASS** | (a) | No baseline changed since `c633d8e`, and all 253 pictures match |
| AC-32 | **PASS** | (c) | The only change is one more error text in the name dialog. No control is new |

### Shuffle

| AC | Result | How | Proof |
|---|---|---|---|
| AC-33, AC-39, AC-49 | **PASS** (3) | (b) | Detail and `Shuffle.kt` did not change since `c633d8e`. The log lists one stacked merge, `8a8f2af`, which changes nothing in them |
| AC-34, AC-35, AC-36, AC-38, AC-48 | **PASS** (5) | (b) | The code of Shuffle and the presets did not change |
| AC-37 | **PASS** | (b) | T-4 and T-5 now also show that the prompt changes. Airplane mode was tried in part 5 |
| AC-45 | **PASS** | (b) | `presets.json` and its reader did not change |

**How the 51 were judged:** 7 are new, 1 by (a), 23 by (b), 3 by (c) and 17 again.

## The name rule (AC-51)

The tester called the compiled `checkCollectionName` of `ec03abb` (`tester/round-3-name-probe.txt`). The words of AC-51 were written as a second rule, and both answers were compared.

| Tried | Result |
|---|---|
| 🙂‍↔️, 🙂‍↕️, 👩‍💻, 👩🏽‍💻, 🏳️‍🌈 | All accepted |
| The 56 characters of the second round after a joiner | None is refused. In the second round it was U+2194 |
| Every Unicode character before and after a joiner, 13,341,924 names | No answer differs from AC-51 |
| Every Unicode character inside a name without a joiner. 2,284 are of a refused kind | No answer differs from AC-51 |
| The joiner at the start, at the end and twice in a row | Refused |
| Star, joiner, `^` or `+`. `+` or the arrow, joiner, star | Refused, as the words say now |
| "Jazz" with the selector U+FE0F, joiner, star. `^`, joiner, star | Accepted, as the words say now |

- **The bug was tested first:** `fix-round-2/ac51-fails-first.txt` shows the new test failing with "expected Good, but was Refused(problem=INVISIBLE_CHARACTER)" for this emoji, 1 of 105 tests. After the change all 105 pass (`domain-design-test-output.txt`).
- **What stays a known gap:** two names can look the same, for example two stars with and without a joiner. `docs/project-overview.md` says so. The flag of England is refused, because it holds other format characters. AC-51 asks for that.

## No open problem

No criterion and no test case has an open fault.

## AC-42: the other lines of `conventions.md`

The builder listed four more lines without a full test. The tester used one measure: a rule needs a test when it names something in the code and says which files may use it, because a search then decides it. The four lines are not of that kind. The code keeps all of them today (`tester/round-2-other-rules.txt`).

| Line | A rule that code can check? | Today |
|---|---|---|
| Styles and tones come only from `presets.json` | Only in part. A search sees who names the file, not a style that is written in code | Only `AssetTemplateRepository.kt` names the file |
| Shuffle goes through `ShuffleDesign`, which calls `shuffleRecipe` | It describes the way and forbids nothing | Only `ShuffleDesign.kt` calls it |
| A screen never draws a bar of destinations itself | Only in part. A search finds the bar of Material, not one that a screen builds itself. The first half of the line has its test | No file names `NavigationBar` or `NavigationRail` |
| Locks and values never go into the saved state | Only in part. `DetailRulesTest` checks the view model. `DetailScreen.kt` may use `rememberSaveable` for other things, so a search can't decide | It keeps only an open question and the open color there |

A test for `NavigationBar` and `NavigationRail` outside `:app` would be cheap. AC-42 does not need it.

## The three rounds

All on 27 December 2026.

| Round | Judged at | Verdict | What failed | How it was settled |
|---|---|---|---|---|
| 1 | `b592c94` | Not ready, 49 of 51 | **AC-42:** three rules had no architecture test: who names `ModalBottomSheet`, which file of `:app` names the pane libraries, and who calls `checkCollectionName` | Ten new tests in `NavigationRulesTest`, `PaneRulesTest` and `CollectionRulesTest` (`87a9641`) |
| 1 | | | **AC-51:** the words said "between two emoji", and the code also accepted two stars | The developer chose new words: "between two symbols" (decision 50) |
| 2 | `6260ac6` | Not ready, 50 of 51 | **AC-51:** the app refused the real emoji 🙂‍↔️, because its arrow U+2194 is a mathematical symbol. "Between two symbols" was not exact either | The developer chose to fix the code and to run the flows again. `9cac51b` accepts the arrow, and AC-51 names both sides of the joiner (decision 52) |
| 3 | `eb58810` | **Ready, 51 of 51** | Nothing | |

**A mistake of the first report:** it suggested the words "between two symbols", and it had not tried 🙂‍↔️. The emoji was refused then too.

**The first try of the third run failed.** On `73c5be1`, `check` failed twice at `spotlessKotlinCheck`. The security tester had saved a Kotlin file in the evidence folder, and Spotless reads every such file. No fault of the app: all 1427 tests passed in that try (`fix-round-2/end-of-part/`). No flow ran. The file has another ending now, and `conventions.md` says how to save such files. The run that counts is the next one, on `ec03abb`.

## Test cases

| Test | Result | Proof |
|---|---|---|
| T-1 | **PASS** | `CollectionNameTest`. Two of its tests failed before the change (`6a/s2-fail.txt`). The second fix round added 🙂‍↔️ and 🙂‍↕️ as good names, and star, joiner, `+` as a refused one. It failed first for 🙂‍↔️ |
| T-2 | **PASS** | `CreateCollectionTest`, `RenameCollectionTest`. One test of each failed before the change (`6a/s2-fail.txt`) |
| T-3 | **PASS** | `CollectionNameDialogTest`. It failed before the change (`6a/s3-fail.txt`) |
| T-4 | **PASS** | `flows/shuffle-check/run-1.txt`: every step passed, with "Shuffle changed the prompt". The flow passed again in the last round |
| T-5 | **PASS** | `flows/shuffle-check/without-shuffle.txt`: the copy without the tap fails at exactly that step, as it must |
| T-6 | **PASS** | `flows/appearance-defaults/`: Dark, "Bubblegum" and "Tangerine" before, System and "Lime Soda" twice after. The flow passed again in the last round |
| T-7 | **PASS** | See below |
| T-8 | **PASS** | See "Checks", third run on `ec03abb` |
| T-9 | **PASS** | `engine-reuse` and `model-benchmark` on `emulator-5554` |
| T-10 | **PASS** | Eleven flows with the release build of `ec03abb`, each at its first run |
| T-11 | **PASS** | Twelve start times and both medians, see "Phone" |
| T-12 | **PASS** | 100% and 99.2% of the frames within 32 ms |
| T-13 | **PASS** | `vivo/key/`: security level 1. The phone names no StrongBox feature, so the plan asks for no more |
| T-14 | **PASS** | The 44 other criteria have a result above |
| T-15 | **PASS** | `security-report.md`: ready, 0 must fix, 0 should fix, 7 notes, judged again at `433c46d`. The commit after that is the report itself |
| T-16 | **PASS** | `vivo/state-after.txt`: debug build of `ac61bdd`, both model files with their sizes and dates of before. That was the last commit at the end of the block. The phone does not have the fix for 🙂‍↔️ |

**T-7, the review of the docs:**

- The numbers of all three runs of the final test in `docs/motif.md` and `docs/project-overview.md` are the same as in the evidence: tests by module, pictures, flows, start times, frame times, APK sizes, libraries and the security level.
- The four searches ("waits for its review", "is not started", "Part 6 runs it", "Part 6 measures it") find nothing (`tester/round-3-git-and-searches.txt`).
- The three docs describe the database, Save, Library, the panes, collections, the presets, the locks, Shuffle and the name rule as the code has them. All thirteen flows have a row in `conventions.md`.
- `docs/names-check.txt` explains each name in backticks that is not in the code as written. No name of Milestone 4 is missing. The new names of the fix rounds, such as `CollectionRulesTest`, exist.
- `templateRegistry` in section 5 of `docs/motif.md` is right now.
- Section 9 of `docs/motif.md` and the known gap in `docs/project-overview.md` now say exactly what may stand before and after the joiner.
- The passage about the failed first try and the phone numbers in `docs/project-overview.md` is true.
- The tick of Milestone 4 and the status of part 6 are not set yet. That is planned.

## Numbers

### Checks

The first run was on `520bc6f` (`end-of-part/`), the second on `7e26fd5` (`fix-round/end-of-part/`), the third on `ec03abb` (`fix-round-2/end-of-part-2/`). The commits after `ec03abb` change only five `.md` files.

| Check | First run | Second run | Third run | Time of the third |
|---|---|---|---|---|
| `assembleRelease --rerun-tasks` | Passed, 564 tasks | Passed, 555 tasks | Passed, 555 of 555 tasks ran | 58 s |
| `check --rerun-tasks` | Passed, 806 tasks | Passed, 806 tasks | Passed, 806 of 806 tasks ran | 1 min 21 s |
| `verifyRoborazziDebug` | 253 match | 253 match | 253 pictures match, 0 changed | 52 s |
| Tests of the Python scripts | 36 passed | 36 passed | 36 passed | |
| Lint (in `check`) | 0 errors, 5 warnings | The same | 0 errors, the same 5 warnings: three for newer versions of Gradle and Kotlin, one for guava, one for a plural | |

**Tests:** 1427 passed, 0 failed, 0 skipped. The tester counted them from the result files (`tester/round-3-counted-results.txt`). They are the same tests as in the second run. The new names of the last fix are cases inside two tests that were there before. The first run had 1417, and the 10 new ones since then are all in `:architecture-tests`.

| Module | Tests | Screenshot tests |
|---|---|---|
| `:app` | 94 | 20 |
| `:domain:design` | 105 | |
| `:domain:generation` | 113 | |
| `:domain:settings` | 2 | |
| `:data:design` | 79 | |
| `:data:generation` | 143 | |
| `:data:settings` | 8 | |
| `:core:database` | 44 | |
| `:core:designsystem` | 41 | 12 |
| `:core:render` | 51 | 18 |
| `:core:ui` | 38 | 4 |
| `:core:navigation` | 21 | |
| `:feature:feed:impl` | 47 | 22 |
| `:feature:library:impl` | 146 | 64 |
| `:feature:detail:impl` | 212 | 49 |
| `:feature:settings:impl` | 184 | 58 |
| `:feature:benchmark:impl` | 35 | 6 |
| `:architecture-tests` | 64 (first run 54) | |
| **Sum** | **1427** | **253** |

**Architecture rules of this milestone,** all passed:

- `DatabaseRulesTest`: "only the database module names Room, SQLCipher or the Keystore", "only data modules use the database module", "the database module never logs"
- `NavigationRulesTest`: "only the app module names the navigation suite", "no nav key holds a text", and new "only SheetScenes names ModalBottomSheet"
- `PaneRulesTest`: "only PaneScenes names the adaptive opt-in", "only the app module names a pane library", "outside the app module only TabletopFold names the adaptive library", and new "in the app module only PaneScenes names a pane library"
- `CollectionRulesTest`, new: "only CreateCollection and RenameCollection check the name of a collection"
- `RenderRulesTest`: "the shared grid imports nothing from features or data"
- `DetailRulesTest`: "DetailViewModel has no SavedStateHandle"
- The other new tests in the files for the database, navigation, panes and collections show that each rule reads the right files and finds a planted break.

### Flows

All thirteen flows ran again after the last fix, with builds of `ec03abb` (`fix-round-2/flows/runs.txt`). Each passed at its first run. **This closes the gap of the second round** against `preferences.md`, which asks for every test and every flow in the last pull request of a part.

- The installed APK files have the same SHA-256 as the built ones, on both emulators (`5554-install.txt`, `5556-install.txt`). The release build was a new install.
- The debug APK was built without `--rerun-tasks`, right after `check` had run every task. It holds the new code (`tester/round-3-apk-compare.txt`).

| Flow | Emulator and build | First run, `ac61bdd` | Last run, `ec03abb` |
|---|---|---|---|
| `engine-reuse` | `emulator-5554`, debug | Passed, 85 s | Passed, 83 s |
| `model-benchmark` | `emulator-5554`, debug | Passed, 48 s | Passed, 48 s |
| `choose-model` | `emulator-5556`, release | Passed, 16 s | Passed, 16 s |
| `smoke` | `emulator-5556`, release | Passed, 18 s | Passed, 18 s |
| `save` | `emulator-5556`, release | Passed, 42 s | Passed, 43 s |
| `collections` | `emulator-5556`, release | Passed, 61 s | Passed, 60 s |
| `shuffle` | `emulator-5556`, release | Passed, 127 s | Passed, 124 s |
| `slider` | `emulator-5556`, release | Passed, 42 s | Passed, 42 s |
| `slider-ends` | `emulator-5556`, release | Passed, 154 s | Passed, 154 s |
| `blur` | `emulator-5556`, release | Passed, 35 s | Passed, 35 s. The tester looked at both new pictures: a sharp edge at 0 dp, a soft one at 24 dp |
| `appearance` | `emulator-5556`, release | Passed, 41 s | Passed, 48 s |
| `ai-models` | `emulator-5556`, release | Passed, 19 s | Passed, 18 s |
| `panes` | `emulator-5556`, release | **Failed**, 22 s, then passed, 19 s | Passed, 19 s |

**The failed run of `panes` in the first round was a fault of the setup, not of the app.** The commands that make the window wide had failed. In the last run the window was 1280x800 with density 160 before the start (`5556-panes-window.txt`).

### Phone (the vivo V2352A)

The phone block did not run again. Its builds are from `ac61bdd`.

**Why the numbers still count for AC-40 and AC-41:** the name rule runs only when a name is sent from the dialog. Its only callers are `CreateCollection` and `RenameCollection`, which three view models of Library call after the user confirms a name. No start, scroll or drag calls it. The release APK of `ec03abb` differs from the measured one in three files: the code, its start profile and the file that names the commit (`tester/round-3-apk-compare.txt`). The measured APK also has another signature. This is a judgement from the code, not a new measurement.

| Build | Six cold starts | Median | Not counted |
|---|---|---|---|
| Before the database, `3e38494` | 231, 223, 233, 223, 234, 233 ms | **232 ms** | First start after the install: 244 ms |
| With the database, `ac61bdd` | 260, 247, 251, 271, 256, 260 ms | **258 ms** | First start, which made the key and the database: 287 ms |

The start is 26 ms slower.

| Measured | Frames | Within 32 ms | 90th percentile |
|---|---|---|---|
| Scroll of Feed | 136 | 100% | 12 ms |
| "Blur" of "Tidal Glass" | 119 | 99.2% (one frame took longer) | 26 ms |

## Testing budget

- **Each check ran once in each round.** The second and third run were needed because code changed. **Retries:** `panes` in the first round, and `check` in the first try of the third run. That retry failed too. The runner stopped, and a new run started after the cause was gone. T-5, the three planted breaks and the test for 🙂‍↔️ failed on purpose.
- **Device time of part 6:** the flows took 729 s in the first round and 708 s in the last one, about 12 minutes each. That is inside the 15 minutes for pull request 6f. T-4 took about 2 minutes, T-5 about 1 minute and the flow of T-6 about 40 seconds (`tester/maestro-log-times.txt`). The phone block took about 7 minutes. The first round is under the times that the plan asked approval for.
- **Pictures:** `git diff --stat main..HEAD -- '*.png'` is empty. Part 6 has no new or changed picture, so none was left without a look.

## Not verified

No criterion asks for these, and nobody tested them.

**Phone and other devices**

- The build of `ec03abb`, a Maestro flow, saving, collections and Shuffle on a real phone. The phone block covers the start, a scroll, one slider and the key.
- A real tablet, a real foldable, and a phone slower than the vivo.
- StrongBox. No device had it.
- The whole log of the first start on the phone. Only chosen lines were saved.
- The Shuffle button on a half open device. Only tests and pictures show it.

**Storage**

- A full disk or a failed write on a device, and what the log says then.
- "Try again" with a damaged database, and a database that is damaged further inside.

**Screens**

- "Saved" or a collection turned on a device after a scroll.
- Feed after Back from Detail, in one pane with a rail.
- A design that is added or removed above the stored place of the grid.
- Locks through a fold, or from two panes to one.
- A slider that moves, or a second tap, while a shuffle runs. The security tester only read the code.
- A shuffle with an open template and every row locked that picks the same template again.
- Locks at 200% font size in a 344 dp pane, and at 360 dp in dark. Feed, "Saved" and Detail as panes at 200%.
- An opened collection with Detail or an open sheet after Android ended the process, and a sheet that is closed by a swipe.
- A screen reader in use. Tests only read what it would get.
- How names with unusual characters look on a screen. 🙂‍↔️ typed on a device: only the unit test and the call on the computer show it. Every emoji of the official Unicode list as a name, and whether the Unicode tables of a phone give the same answers as those of the computer.

## Questions for the developer

None that blocks. One thing to know: the vivo still has the debug build of `ac61bdd`, which refuses 🙂‍↔️ as a name. It gets the fix with the next install.

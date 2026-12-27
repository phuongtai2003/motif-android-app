# Milestone 4: Library test report

- 27 December 2026. Judged at `b592c94`. The full checks ran on `520bc6f`, the device runs with builds of `ac61bdd`
- Tester: Claude (Opus), did not plan or build the milestone
- **Who ran what:** runner agents (Opus) ran the checks and the flows. The planner ran the phone block with the developer. The tester ran no Gradle command and used no device. The tester judged the saved files, the code and the tests
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build), `emulator-5556` (`Motif_No_Model`, new install of the release build), and the vivo V2352A with Android 16
- Evidence is in `evidence/part-6/`, which is git-ignored. File names below are in that folder when no other folder is named

## Verdict

**Not ready.** 49 of 51 criteria pass and 2 fail. All 16 test cases pass.

Both failures are one clause of a criterion. In both the app does no harm, and the choice between new words and a small change is the developer's.

| AC | Result | Reason |
|---|---|---|
| AC-51 | **FAIL** | The criterion allows the joiner U+200D only "between two emoji". The code also accepts it between symbols that are no emoji, such as two stars |
| AC-42 | **FAIL** | "The rules of this milestone that code can check are architecture tests" is not true for three rules. `conventions.md` itself says "no test checks this" for one of them. The code keeps all three today |

The details are in "Problems found".

## Criteria

How a criterion of an earlier part was judged:

- **(a)** its pictures did not change since the report of that part, and they match now
- **(b)** its source files did not change since that commit. Commands and output are in `tester/carry-over.txt`
- **(c)** its files changed, and the row says why the change can't touch it
- **again** it was judged again from a test or flow of the final run

Every named test passed in the final run (`tester/all-tests.txt`). The commits are: part 1 `61d10a5` (the database error screen `1eee178`), part 4 `820f363`, part 5 `c633d8e`.

### Completed by part 6

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-8 | **PASS** | `smoke`, `save` and nine more flows pass on a new install of the release build with R8 (`flows/final/runs.txt`) | Inconclusive in part 1, now complete |
| AC-40 | **PASS** | On the vivo: Feed scroll 136 frames, 100% within 32 ms. "Blur" of "Tidal Glass" 119 frames, 99.2%. Counted again from the histograms in `vivo/frame-times/` | One run of 2 seconds each |
| AC-41 | **PASS** | Median 232 ms before the database, 258 ms after it (`vivo/start-time-before.txt`, `start-time-after.txt`) | `TotalTime` ends at the first frame of the app. Feed may still be loading in it. One phone, signed with the debug key |
| AC-42 | **FAIL** | The layer rules cover the new modules and pass, and `check` passes. Three rules of the milestone have no test (`tester/ac42-rules-without-a-test.txt`) | See problem 2 |
| AC-43 | **PASS** | 1417 tests ran again from scratch, and all thirteen flows passed. `save.yaml` finds a saved design after a restart | `panes.yaml` passed at its second run. See "Flows" |
| AC-44 | **PASS** | See T-7 | |
| AC-51 | **FAIL** | Every listed kind of character is refused with the message, and nothing is stored (T-1 to T-3). The exception for the joiner is wider than the criterion (`security/s06-name-rule.txt`) | See problem 1 |

### Database

| AC | Result | How | Proof |
|---|---|---|---|
| AC-1 | **PASS** | (c) | Later commits only added queries for saving and collections. The tables, the samples and the first fill are the same. `EncryptedDesignStorageTest` passes. The first start on the vivo shows the samples in order |
| AC-2 | **PASS** | (b) | The file on the vivo starts with `843a dd3c be12 5d89`, not with `SQLite format 3`. Rests on `security-report.md`, section 2 |
| AC-3 | **PASS** | (b) | The key on the vivo has security level 1, the trusted environment (T-13). Rests on `security-report.md`, section 2. StrongBox has run on no device |
| AC-4 | **PASS** | (b) | `save` and `collections` also restart the app in the final run. The restart of the device was in an earlier part |
| AC-5 | **PASS** | (b) | Failed first in part 1, then the developer reworded it (decision 12). The gate and the screen did not change since |
| AC-6 | **PASS** | again | `DatabaseRulesTest`, 5 tests |
| AC-7 | **PASS** | again | `zipalign -c -P 16` passes on the final APK. All four `libsqlcipher.so` are aligned to 0x4000 (`tester/ac7-zipalign.txt`, `ac7-elf.txt`). The release build opened its database in the flows |
| AC-9 | **PASS** | (b) | The schema file of version 1 did not change |
| AC-10 | **PASS** | again | The final APK has the same permissions, `allowBackup` is false and the backup rules are set (`security/s07`, `s08`). Rests on `security-report.md`, section 3 and the "Backup" check. A real backup was only tried in part 1 |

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
| AC-25 | **PASS** | again | `panes.yaml` (second run), `SelectFirstDesignTest`, `DesignGridTest` |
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

## Problems found

### 1. The joiner passes between symbols that are no emoji (AC-51)

- **Steps:** name a collection ★, U+200D, ★.
- **Expected by AC-51:** refused, because U+200D is a format character and a star U+2605 is not an emoji.
- **Actual:** accepted. The same is true between `^` and ★. The saved probe ran the real function (`security/s06-name-rule.txt`). Java 25 says that neither character is an emoji (`tester/ac51-joiner-is-emoji.txt`).
- **Cause:** `hasEmojiJoinerAt` in `CollectionName.kt` reads the Unicode kind "symbol", not the emoji property. The approved plan describes it that way, and `docs/motif.md` and `docs/project-overview.md` say it openly. AC-51 and decision 46 still say "between two emoji".
- **Harm:** very small. Two names can look the same. Only the user types names, and the app finds a collection by its id. It is note 1 of `security-report.md`.
- **Ways out:** change the words of AC-51 and decision 46 to "between two symbols", or make the code check for emoji. New words need no new run. A code change needs the checks and `collections.yaml` again.

### 2. Three rules of the milestone have no architecture test (AC-42)

| Rule in `conventions.md` | A test? | Does the code keep it today? |
|---|---|---|
| Only `SheetScenes.kt` names `ModalBottomSheet` | No. The line itself says so | Yes |
| In `:app`, only `PaneScenes.kt` names the pane libraries | Only for the opt-in and for other modules. The line itself says so | Yes |
| Only `CreateCollection` and `RenameCollection` call `checkCollectionName` | No | Yes |

- **Expected by AC-42:** a rule that code can check is an architecture test. All three can be checked by a search for a name, as the other rules are.
- **Actual:** a later change could break them without a failing test. Nothing is broken now (`tester/ac42-rules-without-a-test.txt`).
- **Earlier reports** wrote "holds for this part" and listed the rules that exist. They did not look for rules without a test.
- **Ways out:** add the three rules to `PaneRulesTest` and to one other rule file, then run `check` again. No flow is needed, because no app code changes. Or accept the gap and change the words of AC-42.

## Test cases

| Test | Result | Proof |
|---|---|---|
| T-1 | **PASS** | `CollectionNameTest`. Two of its tests failed before the change (`6a/s2-fail.txt`) |
| T-2 | **PASS** | `CreateCollectionTest`, `RenameCollectionTest`. One test of each failed before the change (`6a/s2-fail.txt`) |
| T-3 | **PASS** | `CollectionNameDialogTest`. It failed before the change (`6a/s3-fail.txt`) |
| T-4 | **PASS** | `flows/shuffle-check/run-1.txt`: every step passed, with "Shuffle changed the prompt" |
| T-5 | **PASS** | `flows/shuffle-check/without-shuffle.txt`: the copy without the tap fails at exactly that step, as it must |
| T-6 | **PASS** | `flows/appearance-defaults/`: Dark, "Bubblegum" and "Tangerine" before, System and "Lime Soda" twice after |
| T-7 | **PASS** | See below |
| T-8 | **PASS** | See "Checks". The missing rules are a fault of AC-42, not of this test case |
| T-9 | **PASS** | `engine-reuse` and `model-benchmark` on `emulator-5554` |
| T-10 | **PASS** | Eleven flows with the release build. `panes` at its second run |
| T-11 | **PASS** | Twelve start times and both medians, see "Numbers" |
| T-12 | **PASS** | 100% and 99.2% of the frames within 32 ms |
| T-13 | **PASS** | `vivo/key/`: security level 1. The phone names no StrongBox feature, so the plan asks for no more |
| T-14 | **PASS** | The 44 other criteria have a result above |
| T-15 | **PASS** | `security-report.md`: ready, 0 must fix, 0 should fix, 7 notes |
| T-16 | **PASS** | `vivo/state-after.txt`: debug build of `ac61bdd`, both model files with their sizes and dates of before. No code changed after `ac61bdd` |

**T-7, the review of the docs:**

- The numbers of the final test in `docs/motif.md` and `docs/project-overview.md` are the same as in the evidence: tests by module, pictures, flows, start times, frame times, APK sizes, libraries and the security level.
- The four searches ("waits for its review", "is not started", "Part 6 runs it", "Part 6 measures it") find nothing (`tester/git-and-searches.txt`).
- The three docs describe the database, Save, Library, the panes, collections, the presets, the locks, Shuffle and the name rule as the code has them. All thirteen flows have a row in `conventions.md`.
- `docs/names-check.txt` explains each name in backticks that is not in the code as written. No name of Milestone 4 is missing.
- One small slip: section 5 of `docs/motif.md` writes `TemplateRegistry`, and the code has `templateRegistry`.
- The tick of Milestone 4 and the status of part 6 are not set yet. That is planned.

## Numbers

### Checks

All ran on `520bc6f` (`end-of-part/`). The commits after it change only four `.md` files.

| Check | Result | Time |
|---|---|---|
| `:app:assembleRelease --rerun-tasks` | Passed, 564 of 564 tasks ran | 1 min 34 s |
| `check --rerun-tasks` | Passed, 806 of 806 tasks ran | 1 min 20 s |
| `verifyRoborazziDebug` | 253 pictures match, 0 changed | 59 s |
| Tests of the Python scripts | 36 passed | |
| Lint (in `check`) | 0 errors, 5 warnings: three for newer versions of Gradle and Kotlin, one for guava, one for a plural | |

**Tests:** 1417 passed, 0 failed, 0 skipped. The tester counted them from the result files (`tester/counted-results.txt`).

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
| `:architecture-tests` | 54 | |
| **Sum** | **1417** | **253** |

**Architecture rules of this milestone,** all passed:

- `DatabaseRulesTest`: "only the database module names Room, SQLCipher or the Keystore", "only data modules use the database module", "the database module never logs"
- `NavigationRulesTest`: "only the app module names the navigation suite", "no nav key holds a text"
- `PaneRulesTest`: "only PaneScenes names the adaptive opt-in", "only the app module names a pane library", "outside the app module only TabletopFold names the adaptive library"
- `RenderRulesTest`: "the shared grid imports nothing from features or data"
- `DetailRulesTest`: "DetailViewModel has no SavedStateHandle"
- The other new tests in the first three files show that each rule reads the right files and finds a planted break.

### Flows

Both builds are from `ac61bdd` (`flows/final/runs.txt`). Between `ac61bdd` and `520bc6f` no app code changed.

| Flow | Emulator and build | Result | Time |
|---|---|---|---|
| `engine-reuse` | `emulator-5554`, debug | Passed | 85 s |
| `model-benchmark` | `emulator-5554`, debug | Passed | 48 s |
| `choose-model` | `emulator-5556`, release | Passed | 16 s |
| `smoke` | `emulator-5556`, release | Passed | 18 s |
| `save` | `emulator-5556`, release | Passed | 42 s |
| `collections` | `emulator-5556`, release | Passed | 61 s |
| `shuffle` | `emulator-5556`, release | Passed | 127 s |
| `slider` | `emulator-5556`, release | Passed | 42 s |
| `slider-ends` | `emulator-5556`, release | Passed | 154 s |
| `blur` | `emulator-5556`, release | Passed. The tester looked at both pictures: a sharp edge at 0 dp, a soft one at 24 dp | 35 s |
| `appearance` | `emulator-5556`, release | Passed | 41 s |
| `ai-models` | `emulator-5556`, release | Passed | 19 s |
| `panes`, first run | `emulator-5556`, release | **Failed** at "Tidal Glass, card" | 22 s |
| `panes`, second run | `emulator-5556`, release | Passed | 19 s |

**The first run of `panes` is a fault of the setup, not of the app.** The commands that make the window wide had failed, so the window was a phone window with one pane. The second run records 1280x800 and density 160, and every step passes.

### Phone (the vivo V2352A)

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

- **Each check ran once.** The only retry is `panes`, for the reason above. T-5 fails on purpose.
- **Device time of part 6:** the final flows took 729 s, about 12 minutes. T-4 took about 2 minutes, T-5 about 1 minute and the flow of T-6 about 40 seconds (`tester/maestro-log-times.txt`). The phone block took about 7 minutes. All of it is under the times that the plan asked approval for.
- **Pictures:** `git diff --stat main..HEAD -- '*.png'` is empty. Part 6 has no new or changed picture, so none was left without a look.

## Not verified

No criterion asks for these, and nobody tested them.

**Phone and other devices**

- A Maestro flow, saving, collections and Shuffle on a real phone. The phone block covers the start, a scroll, one slider and the key.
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
- How names with unusual characters look on a screen, and whether the Unicode tables of a phone give the same answers as those of the computer.

**Builds**

- The debug APK of `520bc6f` was not compared with the tested one of `ac61bdd`. Only their sources are shown to be the same. The release APKs were compared and differ only in the file that names the commit.

## Questions for the developer

1. **AC-51:** change the words to "between two symbols", or make the code check for emoji?
2. **AC-42:** add the three missing rules as tests, or accept the gap and change the words?

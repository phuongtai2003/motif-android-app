# Milestone 4: Library test report

- 27 December 2026, second round. Judged at `6260ac6`. The full checks ran on `7e26fd5`, the device runs with builds of `ac61bdd`
- Tester: Claude (Opus), did not plan or build the milestone
- **Who ran what:** runner agents (Opus) ran the checks and the flows. The planner ran the phone block with the developer. The tester ran no Gradle command and used no device. The tester judged the saved files, the code and the tests, and called the compiled name rule once on the computer
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, debug build), `emulator-5556` (`Motif_No_Model`, new install of the release build), and the vivo V2352A with Android 16
- Evidence is in `evidence/part-6/`, which is git-ignored. File names below are in that folder when no other folder is named

## Verdict

**Not ready.** 50 of 51 criteria pass and 1 fails. All 16 test cases pass.

| AC | Result | Reason |
|---|---|---|
| AC-51 | **FAIL** | The new words allow the joiner U+200D "between two symbols", so that a glued emoji can be in a name. The code refuses the real emoji 🙂‍↔️ (head shaking side to side) with "This name has an invisible character.", because Unicode counts its arrow as a mathematical symbol |

AC-42 failed in the first round and passes now. The tester missed the fault of AC-51 in the first round. See "Problem found" and "First round".

## Criteria

How a criterion of an earlier part was judged:

- **(a)** its pictures did not change since the report of that part, and they match now
- **(b)** its source files did not change since that commit. Commands and output are in `tester/carry-over.txt`
- **(c)** its files changed, and the row says why the change can't touch it
- **again** it was judged again from a test or flow of the final run

Every named test passed in both final runs (`tester/all-tests.txt`, `tester/round-2-all-tests.txt`). The commits are: part 1 `61d10a5` (the database error screen `1eee178`), part 4 `820f363`, part 5 `c633d8e`.

**Why the results of the first round still hold:** the fix round changed no code of the app. `git diff --name-only abc252e..HEAD` outside `docs/` and `.claude/` lists four files, all in `architecture-tests/src/test/` (`tester/round-2-git-and-searches.txt`). So only AC-42, AC-43, AC-44 and AC-51 were judged again. AC-8, AC-40 and AC-41 rest on the APK comparison under "Flows".

### Completed by part 6

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-8 | **PASS** | `smoke`, `save` and nine more flows pass on a new install of the release build with R8 (`flows/final/runs.txt`) | Inconclusive in part 1, now complete. The flows did not run again after the fix round |
| AC-40 | **PASS** | On the vivo: Feed scroll 136 frames, 100% within 32 ms. "Blur" of "Tidal Glass" 119 frames, 99.2%. Counted again from the histograms in `vivo/frame-times/` | One run of 2 seconds each |
| AC-41 | **PASS** | Median 232 ms before the database, 258 ms after it (`vivo/start-time-before.txt`, `start-time-after.txt`) | `TotalTime` ends at the first frame of the app. Feed may still be loading in it. One phone, signed with the debug key |
| AC-42 | **PASS** | The layer rules cover the new modules, and `check` passes. The three rules that had no test have one now. Each failed on a break that was planted in the real code (`fix-round/rule-1-fails.txt` to `rule-3-fails.txt`) | See "AC-42: the other lines of `conventions.md`" |
| AC-43 | **PASS** | 1427 tests ran again from scratch on `7e26fd5`. All thirteen flows passed on `ac61bdd`, which has the same app code. `save.yaml` finds a saved design after a restart | The flows did not run after the fix round. `panes.yaml` passed at its second run. See "Flows" |
| AC-44 | **PASS** | See T-7 | One sentence about the joiner is not exact. It belongs to the fault of AC-51 |
| AC-51 | **FAIL** | Every listed kind of character is refused with the message, and nothing is stored (T-1 to T-3). The exception for the joiner does not do what the new words say (`tester/round-2-name-probe.txt`) | See "Problem found" |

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

## Problem found

### The joiner rule does not match "between two symbols" (AC-51)

The tester called the compiled `checkCollectionName` with chosen names (`tester/round-2-name-probe.txt`):

| Name | AC-51 says | The app |
|---|---|---|
| 👩‍💻, 👩🏽‍💻, 🙂‍↕️ | Allowed | Accepted |
| Two stars with a joiner | Allowed | Accepted |
| 🙂‍↔️ (U+1F642, U+200D, U+2194, U+FE0F) | Allowed: a glued emoji, between two symbols | **Refused**, "This name has an invisible character." |
| Star, joiner, `^` or `+`. `+` or `$`, joiner, star | Allowed: between two symbols | **Refused** |
| "Jazz" with an emoji selector U+FE0F, joiner, star | Refused: a selector is no symbol. Decision 50 allows it | **Accepted** |

- **Cause:** Unicode has four kinds of symbols. `hasEmojiJoinerAt` in `CollectionName.kt` knows two of them before the joiner and one after it. The arrow ↔ U+2194 is a mathematical symbol.
- **Harm:** small, but a user can meet it. The emoji can't be in the name of a collection, and the message is hard to understand for someone who sees only an emoji. The other rows need unusual typing. Nothing is lost.
- **How far it goes:** the tester tried 56 characters that emoji have after a joiner. Only U+2194 is refused. The list is the tester's own, not the official one of Unicode.
- **The docs:** `docs/motif.md` section 9 also says "between two symbols", and the known gaps of `docs/project-overview.md` do not name this emoji.
- **Ways out:**
  1. Change the code so that it also accepts U+2194 after the joiner, with a unit test for 🙂‍↔️. The checks and the flows then run again, because code of the app changes. The tester recommends this one.
  2. Change only the words: AC-51 lists exactly what the code accepts, and the emoji becomes a known gap. No new run is needed.
- With both, AC-51 must name what may stand before and after the joiner. "Two symbols" is not exact in either case.

## AC-42: the other lines of `conventions.md`

The builder listed four more lines without a full test. The tester used one measure: a rule needs a test when it names something in the code and says which files may use it, because a search then decides it. The four lines are not of that kind. The code keeps all of them today (`tester/round-2-other-rules.txt`).

| Line | A rule that code can check? | Today |
|---|---|---|
| Styles and tones come only from `presets.json` | Only in part. A search sees who names the file, not a style that is written in code | Only `AssetTemplateRepository.kt` names the file |
| Shuffle goes through `ShuffleDesign`, which calls `shuffleRecipe` | It describes the way and forbids nothing | Only `ShuffleDesign.kt` calls it |
| A screen never draws a bar of destinations itself | Only in part. A search finds the bar of Material, not one that a screen builds itself. The first half of the line has its test | No file names `NavigationBar` or `NavigationRail` |
| Locks and values never go into the saved state | Only in part. `DetailRulesTest` checks the view model. `DetailScreen.kt` may use `rememberSaveable` for other things, so a search can't decide | It keeps only an open question and the open color there |

A test for `NavigationBar` and `NavigationRail` outside `:app` would be cheap. AC-42 does not need it.

## First round

On 27 December 2026 the tester judged `b592c94`: "Not ready", 49 of 51 criteria passed and 2 failed.

| AC | What failed | How it was settled |
|---|---|---|
| AC-42 | Three rules had no architecture test: only `SheetScenes.kt` names `ModalBottomSheet`, in `:app` only `PaneScenes.kt` names the pane libraries, and only `CreateCollection` and `RenameCollection` call `checkCollectionName` | Ten new tests in `NavigationRulesTest`, `PaneRulesTest` and `CollectionRulesTest` (`87a9641`). **Settled** |
| AC-51 | The words said "between two emoji". The code also accepted the joiner between symbols that are no emoji, such as two stars | The developer chose new words, "between two symbols" (`7e26fd5`, decision 50). The code did not change. That clause is settled, but the new words show another fault. **Open** |

**A mistake of the first report:** it suggested the words "between two symbols", and it found no fault with real emoji. The tester had not tried 🙂‍↔️. The emoji was refused in the first round too, against the old words as well.

## Test cases

| Test | Result | Proof |
|---|---|---|
| T-1 | **PASS** | `CollectionNameTest`. Two of its tests failed before the change (`6a/s2-fail.txt`). The case names six good names, and 🙂‍↔️ is not one of them |
| T-2 | **PASS** | `CreateCollectionTest`, `RenameCollectionTest`. One test of each failed before the change (`6a/s2-fail.txt`) |
| T-3 | **PASS** | `CollectionNameDialogTest`. It failed before the change (`6a/s3-fail.txt`) |
| T-4 | **PASS** | `flows/shuffle-check/run-1.txt`: every step passed, with "Shuffle changed the prompt" |
| T-5 | **PASS** | `flows/shuffle-check/without-shuffle.txt`: the copy without the tap fails at exactly that step, as it must |
| T-6 | **PASS** | `flows/appearance-defaults/`: Dark, "Bubblegum" and "Tangerine" before, System and "Lime Soda" twice after |
| T-7 | **PASS** | See below |
| T-8 | **PASS** | See "Checks", second run on `7e26fd5` |
| T-9 | **PASS** | `engine-reuse` and `model-benchmark` on `emulator-5554` |
| T-10 | **PASS** | Eleven flows with the release build. `panes` at its second run |
| T-11 | **PASS** | Twelve start times and both medians, see "Numbers" |
| T-12 | **PASS** | 100% and 99.2% of the frames within 32 ms |
| T-13 | **PASS** | `vivo/key/`: security level 1. The phone names no StrongBox feature, so the plan asks for no more |
| T-14 | **PASS** | The 44 other criteria have a result above |
| T-15 | **PASS** | `security-report.md`: ready, 0 must fix, 0 should fix, 7 notes |
| T-16 | **PASS** | `vivo/state-after.txt`: debug build of `ac61bdd`, both model files with their sizes and dates of before. No code of the app changed after `ac61bdd` |

**T-7, the review of the docs:**

- The numbers of both runs of the final test in `docs/motif.md` and `docs/project-overview.md` are the same as in the evidence: tests by module, pictures, flows, start times, frame times, APK sizes, libraries and the security level.
- The four searches ("waits for its review", "is not started", "Part 6 runs it", "Part 6 measures it") find nothing (`tester/round-2-git-and-searches.txt`).
- The three docs describe the database, Save, Library, the panes, collections, the presets, the locks, Shuffle and the name rule as the code has them, apart from the one sentence below. All thirteen flows have a row in `conventions.md`.
- `docs/names-check.txt` explains each name in backticks that is not in the code as written. No name of Milestone 4 is missing. The new names of the fix round, such as `CollectionRulesTest`, exist.
- `templateRegistry` in section 5 of `docs/motif.md` is right now.
- One sentence is not exact: the joiner "between two symbols" in section 9 of `docs/motif.md`. It has the same cause as AC-51 and is counted there.
- The tick of Milestone 4 and the status of part 6 are not set yet. That is planned.

## Numbers

### Checks

The second run was on `7e26fd5` (`fix-round/end-of-part/`), the first on `520bc6f` (`end-of-part/`). The commits after `7e26fd5` change only three `.md` files.

| Check | First run | Second run | Time of the second |
|---|---|---|---|
| `assembleRelease --rerun-tasks` | Passed, 564 tasks | Passed, 555 of 555 tasks ran | 45 s |
| `check --rerun-tasks` | Passed, 806 tasks | Passed, 806 of 806 tasks ran | 1 min 27 s |
| `verifyRoborazziDebug` | 253 pictures match | 253 pictures match, 0 changed | 51 s |
| Tests of the Python scripts | 36 passed | 36 passed | |
| Lint (in `check`) | 0 errors, 5 warnings | 0 errors, the same 5 warnings: three for newer versions of Gradle and Kotlin, one for guava, one for a plural | |

**Tests:** 1427 passed, 0 failed, 0 skipped. The tester counted them from the result files (`tester/round-2-counted-results.txt`). The first run had 1417. The 10 new ones are all in `:architecture-tests`, and none is gone.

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

Both builds are from `ac61bdd` (`flows/final/runs.txt`). The flows and the phone block did not run again after the fix round.

- **What carries them:** no code of the app changed since `ac61bdd`. The tester compared the content of all 180 entries of the release APKs: `7e26fd5` and `ac61bdd` differ only in the file that names the commit (`tester/round-2-apk-compare.txt`). The APK on the vivo also differs in its signature. So AC-8, AC-40, AC-41 and AC-43 hold.
- **What stays open:** the debug APK, which `engine-reuse` and `model-benchmark` use, was not compared. Only its sources are shown to be the same.
- **Against `preferences.md`:** it asks that the last pull request of a part runs every test and every flow again from scratch. The fix round is now the last one. It ran every test again, but no flow. By the letter that is a gap. A new run would test the same app. The developer decides, see "Questions".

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

- **Each check ran once in each round.** The second run was needed because test code changed. The only retry is `panes`, for the reason above. T-5 and the three planted breaks fail on purpose.
- **Device time of part 6:** the final flows took 729 s, about 12 minutes. T-4 took about 2 minutes, T-5 about 1 minute and the flow of T-6 about 40 seconds (`tester/maestro-log-times.txt`). The phone block took about 7 minutes. All of it is under the times that the plan asked approval for. The fix round used no device.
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
- How names with unusual characters look on a screen, every emoji of the official Unicode list as a name, and whether the Unicode tables of a phone give the same answers as those of the computer.

**Builds**

- The debug APK of `7e26fd5` was not compared with the tested one of `ac61bdd`. Only their sources are shown to be the same. The release APKs were compared and differ only in the file that names the commit.

## Questions for the developer

1. **AC-51:** change the code so that 🙂‍↔️ is accepted, or keep the code, list in AC-51 what it accepts, and write the emoji down as a known gap?
2. **The flows:** is the equal APK enough for the last pull request, or shall all thirteen flows run again? If the code changes for question 1, they run again anyway.

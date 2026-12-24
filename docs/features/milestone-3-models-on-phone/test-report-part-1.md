# Milestone 3, part 1: The list and the pick test report

- Round 1: 24 December 2026, 23:23 to 23:30, commit `4ad6b83` on `milestone-3/1f-test-screen-pick`, with pull requests 1a to 1f (#61 to #66)
- Round 2: 24 December 2026, 23:32 to 23:36, commit `fd319a9` on the same branch, which makes the test for T-13 stronger. It tested only what changed, and ran `check` again
- Gradle ran in a clean copy of the commit, a git worktree. In the developer's checkout `./gradlew check` fails because of a git-ignored file of Milestone 2, `docs/features/milestone-2-app-look/evidence/security/part-6-retry-probe-test.kt`, which ktlint and `VisibilityRulesTest` read. It is not part of the repository
- Emulator: `Pixel_10_Pro_XL`, Android 17, debug build. The session that led the build ran the flows. The tester used no device and judged them from their logs, screenshots and the result file. No phone was used
- Tester: Claude (Opus 5.6), did not build the feature
- Evidence: `evidence/part-1/` is git-ignored, so the links only open in a local checkout

## Verdict

**Ready, at commit `fd319a9`.** All 7 criteria that part 1 completes pass: AC-1, AC-2, AC-3, AC-4, AC-5, AC-37 and AC-48. The halves of AC-6, AC-7 and AC-36 that it builds work too. All 538 tests, all 123 screenshot comparisons and all six flows pass. `model-benchmark.yaml` needed three runs.

All 26 test cases pass. In round 1, at `4ad6b83`, T-13 was inconclusive, because its test was too weak to show that the old pick stays (P-1). The new test proves it.

One point is open for the developer: a `models` folder made with `adb shell mkdir`, as the project docs say, was not usable by the app on the emulator (P-2).

## Criteria

These rows were tested at `4ad6b83` and are unchanged. Since then one test file and `plan-part-1.md` changed, and no production code, flow or picture (`git diff 4ad6b83 fd319a9 --stat`).

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-1 | PASS | `models.json` compared by eye with the table in `docs/motif.md` section 11: repository, revision, file, size, SHA-256 and memory are equal for both models. `ModelCatalogTest` pins every value of the real file. E2B is the only recommended one | [counts](evidence/part-1/test/test-counts.txt) |
| AC-2 | PASS | A search of every tracked file outside `docs/`: no Kotlin file under `src/main` and no `strings.xml` holds a model name, a model file or a model size. `MODEL_FILE_NAME` is gone. `ModelRulesTest` passes, and failed when names were planted (see below). It does not look for sizes | [planted](evidence/part-1/test/model-rules-planted.log) |
| AC-3 | PASS | `HuggingFaceModelRepositoryTest`: the only ready model is picked and stored, and stays when an earlier one becomes ready | [counts](evidence/part-1/test/test-counts.txt) |
| AC-4 | PASS | `HuggingFaceModelRepositoryTest`: picking a model that is not ready gives `NotReady`, and the list with its pick is the same as before | [counts](evidence/part-1/test/test-counts.txt) |
| AC-5 | PASS | `ModelChoiceStoreTest` and `HuggingFaceModelRepositoryTest`: a new store and a new repository on the same file have the same pick. The test picks the second model, so the first ready one can't pass by accident | [counts](evidence/part-1/test/test-counts.txt) |
| AC-37 | PASS | `ModelFiles` looks only in `models/` of the external files folder. `/data/local/tmp/motif/` is in no production file, and the rule for it failed when the folder was planted | [planted](evidence/part-1/test/model-rules-planted.log) |
| AC-48 | PASS | `ModelFilesTest`: the exact size is ready, one byte less is not. The engine only gets paths from `pickedFile()`, which only gives ready files. On the emulator a pushed file of 2,481,831,936 bytes was loaded | [result file](evidence/part-1/benchmark-emulator.json) |

**Started in part 1, finished later:**

| AC | The half built here | Result of this half |
|---|---|---|
| AC-6 (part 3) | The pick moves when its file is gone, and no model is picked when none is ready | PASS, `HuggingFaceModelRepositoryTest` |
| AC-7 (part 5) | A new pick is stored, then the engine closes | PASS, `PickModelTest` |
| AC-36 (part 5) | The test screen names the model and picks among the ready ones. The result file names the model that ran | PASS: unit tests, pictures and the flow. The picker was never used on a device |

AC-46 is not completed by part 1. `check` passes at `4ad6b83` and `fd319a9`. Its runs at the commits of 1a to 1e are the builder's claims and were not repeated.

## Test cases

| ID | Result | Proved by |
|---|---|---|
| T-1, T-2, T-26 | PASS | `ModelCatalogTest`, 5 tests. It reads the real file and compares whole `ModelInfo` values |
| T-3 | PASS | `ModelInfoTest`, 5 tests, one for each wrong value, each checking the message |
| T-4, T-5 | PASS | `ModelFilesTest`, 4 tests |
| T-6, T-7 | PASS | `ModelChoiceStoreTest`, 4 tests. A folder with the name of the file stands for a broken file |
| T-8 to T-12 | PASS | `HuggingFaceModelRepositoryTest`, 6 of its 7 tests |
| T-13 | PASS | Round 2. The seventh test: the second model is picked and stored, the next save fails, the result is `NotSaved`, and the second model is still picked with its file. Shown to fail, see P-1 |
| T-14, T-15 | PASS | `RunModelBenchmarkTest`: the path of the second model is loaded when it is picked, the report holds the picked file, and with no ready model nothing is loaded |
| T-16 | PASS | `BenchmarkJsonTest`. The result file of the emulator has the same keys with the real values |
| T-17 | PASS | `ModelRulesTest`, 3 tests, shown to fail (below) |
| T-18 | PASS | `PickModelTest`, 3 tests. The first one reads the pick at the moment the engine closes, so the order is proved |
| T-19 | PASS | `BenchmarkViewModelTest`, 3 of its 13 tests |
| T-20 | PASS | `BenchmarkScreenTest` with the made-up "Small model (2.48 GB)". The real text "Model: Gemma 4 E2B (2.48 GB)" is in the screenshot of flow run 2 |
| T-21 | PASS | `BenchmarkScreenTest`, 2 tests |
| T-22 | PASS | All 6 pictures of the test screen match. The four new or changed ones were looked at |
| T-23 | PASS | `ChoiceButtonsTest`, 1 of its 4 tests |
| T-24 | PASS | Flow run 3. Runs 1 and 2 failed, see "Flows" |
| T-25 | PASS | `check` at `4ad6b83` and `fd319a9`, and only there |

**The model rule can fail.** In a scratch copy, "Gemma" was planted in `Model.kt`, `x.litertlm` in the `strings.xml` of Feed and `/data/local/tmp/motif` in `RunModelBenchmark.kt`. Two of the three tests failed and named exactly these three files. The rule would not see "E4B" alone, a size, or a name in another kind of file. The search for AC-2 found none of these.

## Test runs

### Round 1, `4ad6b83`

| Run | Result |
|---|---|
| `./gradlew check --rerun-tasks` | BUILD SUCCESSFUL in 1 min 12 s, 626 of 626 tasks executed, none from a cache. **538 tests, 0 failures, 0 errors, 0 skipped.** Besides the tests it ran `spotlessCheck`, `lintDebug` for 11 modules, `checkKotlinAbi` for the four `api` modules and `:architecture-tests:test` |
| `./gradlew verifyRoborazziDebug --rerun-tasks` | BUILD SUCCESSFUL in 1 min 29 s, 259 of 259 tasks executed. **123 pictures compared, 123 unchanged**, and the 334 tests of the six modules passed again |

**`check` does not compare the pictures.** It draws them, but no `verifyRoborazziDebug` ran in it, and `finalizeTestRoborazziDebug` was `SKIPPED` in all six modules. That is why the second run was needed.

### Round 2, `fd319a9`

| Run | Result |
|---|---|
| `./gradlew check --rerun-tasks` | BUILD SUCCESSFUL in 58 s, 626 of 626 tasks executed, none from a cache. **538 tests, 0 failures, 0 errors, 0 skipped** ([counts](evidence/part-1/test/round2-test-counts.txt)). The number is the same as in round 1, because one test was changed and none added |

`verifyRoborazziDebug` and the flows were not run again: no production code, picture or flow changed.

### Tests by module, the same in both rounds

| Module | Tests | Pictures |
|---|---|---|
| `:feature:detail:impl` | 152 | 45 |
| `:domain:generation` | 67 | |
| `:core:render` | 47 | 18 |
| `:domain:design` | 47 | |
| `:feature:feed:impl` | 41 | 22 |
| `:feature:benchmark:impl` | 33 | 6 |
| `:core:designsystem` | 31 | 12 |
| `:feature:settings:impl` | 30 | 20 |
| `:data:generation` | 28 | |
| `:data:design` | 23 | |
| `:architecture-tests` | 22 | |
| `:data:settings` | 8 | |
| `:app` | 4 | |
| `:core:navigation` | 3 | |
| `:domain:settings` | 2 | |

Classes of the plan's table: `RunModelBenchmarkTest` 19, `BenchmarkScreenTest` 14, `BenchmarkViewModelTest` 13, `HuggingFaceModelRepositoryTest` 7, `BenchmarkScreenScreenshotTest` 6, `ModelCatalogTest` 5, `ModelInfoTest` 5, `ModelFilesTest` 4, `ModelChoiceStoreTest` 4, `BenchmarkJsonTest` 4, `ChoiceButtonsTest` 4, `ModelRulesTest` 3, `PickModelTest` 3.

## Flows

`model-benchmark.yaml` ran three times, which is one more than the budget of one run and one retry:

| Run | Result | What the files show |
|---|---|---|
| 1, 23:11 | FAILED at "Model: Gemma 4 E2B.*" | The screen says "Model file not found", and Run is off ([screenshot](evidence/part-1/model-benchmark/2026-12-24_231149/model-benchmark/screenshots/step-005-assertCondition-Model_Gemma_4_E2B.png)). See P-2 |
| 2, 23:13 | FAILED at "PASS\|FAIL" after 5 minutes | "Model: Gemma 4 E2B (2.48 GB)", "Loaded in 5.2 s on CPU", valid replies, and Run is on again ([screenshot](evidence/part-1/model-benchmark-retry/2026-12-24_231354/model-benchmark/screenshots/step-007-assertCondition-PASSFAIL.png)). The run was over and the summary was below the screen edge, so the flow was wrong and not the app |
| 3, 23:20, with the changed flow | PASSED | Every step completed, "Saved to" included ([log](evidence/part-1/model-benchmark-fixed-flow.log)) |

The result file of run 2 names the same model file and fits its screenshot: loaded in 5.215 s, 10 of 10 replies valid, slowest 3.921 s, median 3.254 s, `passed: true` ([file](evidence/part-1/benchmark-emulator-run-2.json)).

The result file of run 3: `gemma-4-E2B-it.litertlm`, 2481831936 bytes, backend CPU, loaded in 1.8 s, 10 of 10 replies valid, none retried, 2 repairs, slowest 4.654 s, median 3.242 s, `passed: true`. The GPU failed with "Engine is not initialized.", and the engine used the CPU.

The other five flows passed on their only run. The times are from the first to the last line of Maestro's own log:

| Flow | Result | Time |
|---|---|---|
| `smoke.yaml` | PASSED | 9 s |
| `slider.yaml` | PASSED | 31 s |
| `slider-ends.yaml` | PASSED | 130 s |
| `blur.yaml` | PASSED. Both pictures were looked at: the edge of the circle behind the glass is soft at 24 dp and sharp at 0 dp | 27 s |
| `appearance.yaml` | PASSED | 25 s |

## Screenshot tests

| Pictures | What they show |
|---|---|
| `benchmarkFinishedLight`, `benchmarkFinishedDark` (changed in 1d) | The first card reads "Model: Small model (2.48 GB)" on one line. Nothing is cut except the last row at the screen edge, because the list scrolls |
| `benchmarkPickerLight`, `benchmarkPickerDark` (new in 1f) | Under the model line two joined buttons: "Small model" filled, with a check, and "Large model" neutral. Both can be read |

## Performance

Not measured, and not needed. Nothing in this part draws during a drag or a scroll.

## Problems found

### P-1: The test for T-13 was too weak. Fixed

**Found in round 1, at `4ad6b83`:**

- **The case:** a pick that can't be written gives `NotSaved`, and the old pick stays.
- **The test:** `a pick that cannot be written keeps the old pick` in `HuggingFaceModelRepositoryTest`. Its store could never be written, so its "old pick" was never stored. It was the first ready model, which the app also takes when it has no pick at all.
- **Shown:** in a scratch copy the repository was changed so that a failed save forgets the pick. All 7 tests of the class still passed ([log](evidence/part-1/test/T-13-weak-assertion.log)).
- **The app was right,** from reading the code: `savePick` changes the copy in memory only after a save.

**Fixed since then, and proved in round 2, at `fd319a9`:**

- The test now picks and stores the second model and reads it back from the store. Then a small `FakeFailingDataStore` lets every write fail, and a pick of the first model gives `NotSaved`. The second model is still picked, and `pickedFile()` gives its file.
- **Shown:** the same change of the repository in a scratch copy now fails exactly this test: "Expected Second model, actual First model". The other 6 pass ([log](evidence/part-1/test/round2-T-13-planted.log)).

### P-2: A `models` folder made with `adb shell mkdir` was not usable by the app. Open for the developer

- **To see it:** follow "Model benchmark" in `docs/project-overview.md` on the Android 17 emulator: `adb shell mkdir -p .../files/models`, then `adb push`.
- **Seen in the files:** run 1 says "Model file not found". Run 2, less than two minutes later, finds the model.
- **Read from the emulator after the runs** ([file](evidence/part-1/models-folder-permissions.txt)): `models/` has the owner `shell`, the group `ext_data_rw` and now the mode `drwxrwsr-x`, which is 2775. The app's own folder beside it has the owner `u0_a231` and the mode `drwxrws---`.
- **Still only the word of the session that ran it:** before run 1 the mode of `models/` was `drwxrws---`, the app was not in its group, and `adb shell chmod 2775` was the only change between the runs. The same file holds a copy of that output, written down after the runs. It fits everything else that was seen.
- **What it touches:** the commands in the docs, and part 3, where the download writes into the same folder. Before 1e, `/data/local/tmp/motif/` was a way around it.
- **Two ways out are named in the plan:** add the `chmod` line to the docs, or let the app make `models/` itself. Not decided here.

## The builder's claims

The plan's 16 ticked steps are done: the files and tests that each one names are in the commits. The runs of the "Check" lines at earlier commits were not repeated. The test counts of 1f (67, 31 and 33, and 538 in all) and the changed lines of all six pull requests are right.

Claims that were wrong or not shown in round 1, and where they stand now:

| Claim | Round 2 |
|---|---|
| #61, "No Kotlin file of this pull request names a model" | Was wrong: `ModelCatalogTest.kt` names both, as it must to pin them. The description is corrected |
| #66 and the plan, run 2 "saved a result file" | Shown. The file of run 2 was saved at 23:14:42, and its load time and its first six replies are those of the screenshot |
| #66 and the plan, "49 seconds" for run 3 | Shown. The shell started Maestro at 23:20:22 and it ended at 23:21:11. Maestro's own log lies inside these times |
| #66 and the plan, the owner and mode of the `models` folder | Partly shown: the owner and the mode after `chmod`. The mode before it is still only reported (P-2) |

The notes under "Changes to the plan" agree with the code where the code can show it. The two small differences that were missing there in round 1, the made-up models in the screen tests of T-20 and the empty list that means "not read yet", are there now.

The three new notes of `fd319a9` are right, with one part not shown: that the builder ran `verifyRoborazziDebug` in 1f. The description of #64 says it for 1d, and that of #66 does not say it for 1f. It changes nothing, because the comparison in round 1 covered every picture.

## Not verified

- The picker with two real models on a device, and E4B on any device. The emulator holds E2B only.
- That the engine loads another model after a new pick, on a device. Unit tests cover the path and the close.
- The look of the disabled picker during a run. No picture holds it.
- A run that starts while a pick is still being stored. No test covers it.
- A read error of the stored pick that goes away again. From the code: it counts as no pick, as the plan says, so the first ready model is picked and stored over the user's pick.
- A file that is larger than the list says. The code asks for the exact size, and the test covers only one byte less.
- A model file that is removed between the check and the load.
- The flow does not check the result of a benchmark: it passes with "FAIL" too. The result files of runs 2 and 3 say `passed: true`.
- That the installed build was made from `4ad6b83`. The files do not say it.
- `docs/project-overview.md` still says that the app looks in `/data/local/tmp/motif/`. That is planned for part 6.
- The vivo phone.

## Questions for the developer

1. **P-2:** should the docs get the `chmod` line, or should the app make the `models` folder itself?

The second question of round 1, when to make the test for T-13 stronger, is answered: it was done in `fd319a9`.

# Milestone 3, part 5: The engine's lifetime test report

- 25 December 2026. Commit `4ec86c5`, the top of pull request 5f (`milestone-3/5f-engine-rule`). It holds the five pull requests of the plan, 5a to 5e, and 5f
- **Round 1** judged `ab5a7e2` (5e). **Round 2,** this text, adds 5f, which makes the rule of T-27 stricter and adds a second rule next to it
- 5f changed no production code. Outside `docs/`, only two files of `:architecture-tests` differ from `ab5a7e2`: `ModelRulesTest.kt` and `build.gradle.kts`. No module depends on `:architecture-tests`. So the results of round 1 were kept where 5f does not touch them
- Tester: Claude (Opus 5.6), did not build the feature
- **How this test worked:**
  - The tester ran on devices: seven flows, each once, and the install of the debug APK.
  - The tester did not run Gradle. The unit, screenshot and architecture tests rest on the saved result files of the builder. The tester counted them, and read the test of every test case.
  - After the tester's work, the coordinator compared the pictures again and ran the tests of the Python scripts. The release build was made by the builder. The tester read the saved output of all three.
  - In round 2 the tester ran nothing. The tester counted the result files of the new full run, read the new rules and compared them with the saved probes of the builder.
  - The two device runs of the engine (T-33, T-34) also rest on saved logs. The tester computed the times again.
- Devices: `emulator-5554` (`Pixel_10_Pro_XL`, Android 17, with the E2B file) and `emulator-5556` (`Motif_No_Model`, no model file). The vivo was not used
- Evidence is in `evidence/part-5/`, which is git-ignored, so the links only open in a local checkout

## Verdict

**Ready, at `4ec86c5`. All eight criteria pass, and so do all 36 test cases.**

- **Tests at `4ec86c5`:** 853 passed, 0 failed, 0 skipped. All 157 pictures matched their baselines at `ab5a7e2`.
- **The engine on the emulator:** two runs loaded the model once. It closed 60.08 s after the second run, and in another run 0.17 s after the Home key.
- **Flows:** the seven other flows passed, each on its first run.

Three things to know before the merge:

- **A close during a reply was not seen on a device.** On the emulator the model was idle when the Home key was pressed. Unit tests show that the close waits for the reply.
- **A change from one model to another was not seen on a device.** AC-7 rests on unit tests. The emulator holds one model only.
- **The engine only ran on the CPU of the emulator,** in the debug build. The GPU, the vivo and the release build are not covered in this part.

## Criteria

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-7 | **PASS** | `PickModelTest`: a pick during a reply is stored at once, the reply ends, and then the engine closes. The next request loads the new model. The fake engine counted 0 loads while an engine was open, and 0 closes during a reply. `ModelSessionTest` shows the order close, load. `AiModelsViewModelTest`: Use closes the engine | Tests only, with a fake engine |
| AC-32 | **PASS** | `ModelSessionTest`: the first request loads the picked model and answers, and a second one does not load. Emulator: one "Model loaded" line for two runs ([motif-log.txt](evidence/part-5/engine-reuse/motif-log.txt)). The second run said "Model was already loaded" | The second run started right after the first, not close to the 60 s |
| AC-33 | **PASS** | `ModelSessionTest`, with virtual time: still loaded after 59 s, closed after 60 s. A new request starts the time again, and a reply of 90 s keeps its engine. Emulator: closed 60.08 s after the end of the second run | |
| AC-34 | **PASS** | `MainViewModelTest`: the engine closes, and with a reply in progress it closes after the reply. Emulator: closed 0.17 s after the Home key ([motif-log.txt](evidence/part-5/background/motif-log.txt)) | No reply was in progress on the emulator. No test calls `onStop` of `MainActivity`. The emulator run is what shows it |
| AC-35 | **PASS** | `ModelSessionTest`, `GenerateRecipeTest` and `RunModelBenchmarkTest`: "model missing", no retry, and the engine is never called. `BenchmarkScreenTest`: the screen points to "AI models" | Tests only |
| AC-36 | **PASS** | `BenchmarkScreenTest`: the name of the picked model, and the picker with two ready models. `RunModelBenchmarkTest`: the run loads through the session, and its report holds the model file of the load. The three result files of the emulator name `gemma-4-E2B-it.litertlm` | The picker with two models: tests only |
| AC-46 | **PASS** | `./gradlew check --rerun-tasks` on `4ec86c5`: all 640 tasks ran, `BUILD SUCCESSFUL` ([check-rerun-tasks.txt](evidence/part-5/5f/check-rerun-tasks.txt)). The same on the content of `ab5a7e2` ([check-rerun-tasks.txt](evidence/part-5/end-of-part/check-rerun-tasks.txt)). `git diff main..HEAD` changes no `api.api` file and no `settings.gradle.kts`. The only changed `build.gradle.kts` is the one of `:architecture-tests`: the input list of its test task, and no dependency | For 5a to 5d the proof is the text of pull requests 110 to 113. Each says that `check` passed. The tester did not run those commits |
| AC-57 | **PASS** | `choose-model.yaml` on the emulator without a model, after `pm clear`. `smoke`, `slider`, `slider-ends`, `blur`, `appearance` and `ai-models` on the emulator with a model | In this part these six flows ran with a model only, as the plan asks. Without a model they last passed in part 4, on 4k8. None of these flow files changed since then |

## Test cases

All tests below are in the saved result files, and each passed.

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | `ModelSessionTest`: the first request loads the picked model with its settings and returns the reply of the engine |
| T-2 | PASS | `ModelSessionTest`: a second request with the same settings uses the loaded engine again |
| T-3 | PASS | `ModelSessionTest`: a request after another pick closes the engine and loads the new model |
| T-4 | PASS | `ModelSessionTest`: a request with other settings closes the engine and loads again |
| T-5 | PASS | `ModelSessionTest`, 2 tests: no ready model, and a loaded engine whose model is gone |
| T-6 | PASS | `ModelSessionTest`: a failed load fails the request with its reason, and the next request loads again |
| T-7 | PASS | `ModelSessionTest`, 2 tests: what `load` tells, and that a second `load` says "already loaded" |
| T-8 | PASS | `ModelSessionTest`, 2 tests: `close` waits for the reply, and does nothing when nothing is loaded |
| T-9 | PASS | `ModelSessionTest`, 2 tests: a load goes on when its caller is cancelled, and two requests reply one at a time |
| T-10 | PASS | `ModelSessionTest`: the engine closes 60 seconds after the end of a reply, and not before |
| T-11 | PASS | `ModelSessionTest`, 2 tests: a new request starts the 60 seconds again, and a reply of 90 seconds |
| T-12 | PASS | `ModelSessionTest`, 3 tests: no ready model, a failed load, a cancelled reply |
| T-13 | PASS | `ModelSessionTest`: `closeAfterCurrentReply` returns at once and closes after the reply in progress |
| T-14 | PASS | `ModelSessionTest`, 2 tests: the close comes before the action, and a request during the action starts after it |
| T-15 | PASS | `ModelSessionTest`: `withModelClosed` leaves another loaded model open |
| T-16 | PASS | `PickModelTest`, 2 tests: a pick during a reply, and the next request after it |
| T-17 | PASS | `PickModelTest`, 2 tests: a model that is not ready, and a pick that could not be saved |
| T-18 | PASS | `DeleteModelTest`: the loaded model is deleted after the reply in progress ended and the engine closed |
| T-19 | PASS | `DeleteModelTest`: a model that is not loaded is deleted and the engine stays open |
| T-20 | PASS | `GenerateRecipeTest` (10 tests) and `GenerateRecipeBatchTest` (4 tests): the settings of the caller reach the engine and decide the format |
| T-21 | PASS | `GenerateRecipeTest`: no ready model is a failure without a retry |
| T-22 | PASS | `RunModelBenchmarkTest`: two runs in a row load once, with no close between them |
| T-23 | PASS | `RunModelBenchmarkTest`: a second run with other settings loads again |
| T-24 | PASS | `RunModelBenchmarkTest`: no ready model fails without loading |
| T-25 | PASS | `RunModelBenchmarkTest`: a run cancelled after 3 rows saves nothing and leaves the engine loaded for 60 seconds |
| T-26 | PASS | `RunModelBenchmarkTest`: the report holds the file of the picked model |
| T-27 | PASS | `ModelRulesTest`: only the session and the engine itself name the engine, and only LiteRtModelEngine names the library that runs the models. The tester searched the code too: the same four files name the engine, and only `LiteRtModelEngine.kt` names the library. See "The engine rule (T-27, round 2)" |
| T-28 | PASS | `RunModelBenchmarkTest`: only the second of two runs says that the model was already loaded. `BenchmarkJsonTest`: the key comes right after the load time |
| T-29 | PASS | `BenchmarkScreenTest`: a run that found the model loaded says so in place of the load time |
| T-30 | PASS | `BenchmarkScreenTest`: no ready model points to AI models, says nothing about adb, and Run is disabled |
| T-31 | PASS | `BenchmarkScreenTest`: a run that failed without a model points to AI models |
| T-32 | PASS | `MainViewModelTest`, 2 tests: with and without a reply in progress |
| T-33 | PASS | `evidence/part-5/engine-reuse/`. See "The engine on the emulator" |
| T-34 | PASS | `evidence/part-5/background/`. See "The engine on the emulator" |
| T-35 | PASS | See AC-46 |
| T-36 | PASS | `evidence/part-5/end-of-part/flows/`. See "Flows". `model-benchmark` and `engine-reuse` were not run again: both had run once in 5e |

## Test runs

### On the computer

| Check | Result |
|---|---|
| **Round 2:** `./gradlew check --rerun-tasks` on `4ec86c5`, by the builder | Passed in about 1 minute. All 640 tasks ran ([check-rerun-tasks.txt](evidence/part-5/5f/check-rerun-tasks.txt)) |
| **Round 2:** unit, screenshot and architecture tests on `4ec86c5` | 853 passed, 0 failed, 0 errors, 0 skipped, in 118 files of 15 modules. They ran from 22:17:08 to 22:18:00, after the commit at 22:17:00. Next to round 1 there is one new test, "only LiteRtModelEngine names the library that runs the models". One test has a new name: "the rules read code files and string resources" |
| **Round 2:** `./gradlew :architecture-tests:test --rerun` on `4ec86c5`, by the coordinator at 22:18 | 27 passed, 0 failed |
| Round 1: `./gradlew check --rerun-tasks`, by the builder | Passed in 63 s. All 640 tasks ran |
| Round 1: unit, screenshot and architecture tests | 852 passed, 0 failed, 0 errors, 0 skipped, in 118 files of 15 modules. Part 4 ended with 816 |
| `./gradlew verifyRoborazziDebug`, by the coordinator at 21:58 | Passed. 157 pictures compared, 157 unchanged, 6 of them of the test screen ([verify-roborazzi.txt](evidence/part-5/end-of-part/verify-roborazzi.txt)). No baseline changed in this part |
| `./gradlew assembleRelease`, by the builder at 21:44 | Passed in 38 s ([assemble-release.txt](evidence/part-5/end-of-part/assemble-release.txt)). The release build was not started on a device |
| Tests of the Python scripts, by the coordinator at 21:59 | 36 passed ([python-tests.txt](evidence/part-5/end-of-part/python-tests.txt)). No script changed in this part |

By module, in round 2: settings 175, detail 152, data-generation 138, domain-generation 109, render 47, domain-design 47, feed 41, benchmark 35, designsystem 33, architecture 27 (26 in round 1), data-design 23, app 11, data-settings 8, navigation 5, domain-settings 2. The other modules have the same numbers in both rounds.

**Do the files of round 1 belong to `ab5a7e2`?** Yes, by content:

- The tests ran from 21:43:01 to 21:43:56, and the commit was made at 21:44:45, after them. But the last edit of a source file was at 21:42:51, before the tests, and the working tree equals the commit.
- `check` does not compare pictures. The coordinator compared them on `ab5a7e2` itself, after the commit. The six result files were written from 21:58:36 to 21:58:58. A comparison by the builder, from 21:28:51 to 21:29:59, gave the same 157 unchanged ([summaries.txt](evidence/part-5/end-of-part/roborazzi/summaries.txt)).
- The release build ended at 21:44:36, 9 seconds before the commit, on the same content. The full log of the builder shows that the changed module was compiled again and that R8 ran again. The APK file kept its time of 21:39:22, because the log marks its packaging as up to date.

### The engine rule (T-27, round 2)

**In round 1 the rule was weaker than the words of T-27.** T-27 says that no production file outside the four named ones names `ModelEngine`. That was true for the code, but the rule would not have seen every such file. The first round of this report did not say so. The security test found seven gaps (note 1 of `security-report-part-5.md`), and 5f closes them.

The builder ran the real `ModelRulesTest` on a small project folder, with one planted file at a time:

| State | Files that must be caught | Files that are allowed |
|---|---|---|
| Before 5f ([rule-before.txt](evidence/part-5/5f/rule-before.txt)) | 3 of 14 caught | 7 of 7 passed |
| `141fada` ([rule-after.txt](evidence/part-5/5f/rule-after.txt)) | 14 of 14 caught | 7 of 7 passed |
| `4ec86c5` ([rule-library.txt](evidence/part-5/5f/rule-library.txt)) | 21 of 21 caught: 11 by the engine rule, 9 by the library rule, 1 by the rule about model names | 2 of 2 passed |

- **What the engine rule reads:** Kotlin and Java files in every source folder except the tests, also in a package named `docs` or `build`. It allows the four files by their whole path, not by their name. It also looks for `LiteRtModelEngine` and `FakeModelEngine`.
- **The library rule** came with `4ec86c5`, after round 2 of the security test. Only `LiteRtModelEngine.kt` may name the package of the library, `com.google.ai.edge.litertlm`. So the rule also catches other parts of the library, such as `EmbeddingEngine`, and names in backticks or with a space. The engine rule of `79c28e5` only looked for the library's `Engine` and for a wildcard import. T-27 does not ask for this second rule.
- **Gradle runs the rule again** when such a file is added ([incremental-run-after.txt](evidence/part-5/5f/incremental-run-after.txt)). At `141fada` it did not for two kinds of file: a Java file in a folder that existed before, and a Kotlin file in a package named `build` ([incremental-run.txt](evidence/part-5/5f/incremental-run.txt)). `79c28e5` fixed that.
- **What the rules still do not cover:** a module whose own folder is named `docs` or `build`, the folder `src/testFixtures`, a product flavor with a name such as `testStore`, and a source folder outside `src`. The security tester planted a file in each at `79c28e5`, and none was caught. `4ec86c5` did not change which folders are read. The project has none of these today. `:core:testing` may name the engine, but not the library.

### What did not run again on `4ec86c5`

| Not run again | Last run | Is that fine? |
|---|---|---|
| The flows (T-36) and the engine on the emulator (T-33, T-34) | `ab5a7e2`, and one commit before it for the engine | Yes. The code of the app and the flow files are the same |
| The comparison of the pictures | `ab5a7e2` | Yes. No screen, no screenshot test and no baseline changed. The screenshot tests ran again in `check`, which does not compare them |
| `./gradlew assembleRelease` | The content of `ab5a7e2` | Yes. No file that goes into the APK changed |
| Tests of the Python scripts | `ab5a7e2` | Yes. No script changed |

### The engine on the emulator (T-33, T-34)

The builder ran this with the debug build of one commit earlier. `ab5a7e2` only renames one local variable in `LiteRtModelEngine.kt`, so the result still counts.

| What | Time | Result |
|---|---|---|
| Model loaded | 21:33:11.298 | |
| Result file of run 1 | 21:33:43.024 | Loaded in 1,119 ms, `modelAlreadyLoaded` false |
| Result file of run 2 | 21:34:13.852 | 0 ms, `modelAlreadyLoaded` true |
| Model closed | 21:35:13.932 | **60.08 s** after run 2. Allowed: 58 to 62 s |
| Model loaded, in the third run | 21:35:44.608 | Loaded in 931 ms, `modelAlreadyLoaded` false |
| Home key | 21:36:19.703 | |
| Model closed | 21:36:19.869 | **0.17 s** after the key. Allowed: 2 s |

- For the two runs there is exactly one "Model loaded" line and one "Model closed" line. The log of the whole app ([app-log.txt](evidence/part-5/full-log/app-log.txt)) has the same four lines with the tag `Motif` and no other.
- All three runs had 10 valid replies of 10 and no retry, on the CPU. The slowest reply took 4,557 ms.
- **`evidence/part-5/engine-reuse-old-build/` is no result of this part.** The notes of the builder say that a mistake in a shell script skipped the install, so the flow met the build from before. The files fit that: the second run said "Loaded in 1.5 s on CPU", and the log has no `Motif` line. The flow failed there, as it should without the session.

### Flows

All with the debug APK of `ab5a7e2`. On `emulator-5554` the SHA-256 of the installed app is the one of the APK file. Each flow passed on its first run.

| Flow | Device | Result | Time |
|---|---|---|---|
| `smoke.yaml` | `emulator-5554` | Passed | 18 s |
| `slider.yaml` | `emulator-5554` | Passed | 40 s |
| `slider-ends.yaml` | `emulator-5554` | Passed | 133 s |
| `blur.yaml` | `emulator-5554` | Passed. Both pictures looked at: a soft edge at 24 dp, a sharp one at 0 dp | 34 s |
| `ai-models.yaml` | `emulator-5554` | Passed, with the model file on the device | 19 s |
| `appearance.yaml` | `emulator-5554` | Passed, with the default picks set by taps before | 36 s |
| `choose-model.yaml` | `emulator-5556` | Passed, after `pm clear` | 18 s |
| `engine-reuse.yaml` | `emulator-5554` | Passed in 5e, by the builder | 75 s |
| `model-benchmark.yaml` | `emulator-5554` | Passed in 5e, by the builder | Less than 45 s |

- **Device time of the tester:** about 8 minutes, from 21:48 to 21:56.
- **The picks of the developer** were Dark, Bubblegum for light mode and Tangerine for dark mode. They are back, and a screenshot from before and after shows the same.
- **The model file** had 2,481,831,936 bytes before and after.
- **`Motif_No_Model`** was not running. The tester started it and stopped it again. Nothing was uninstalled.

## Problems found

None in the app or in the flows.

## Not verified

No test or run shows these. None is a criterion of its own.

**The engine**
- The Home key during a reply on a device. The test screen cancels its run at that moment, so the reply ends as cancelled, and then the engine should close.
- A turn of the screen with a loaded model. `MainActivity` leaves the engine open then, and no test covers this line.
- A change of the model, or Delete of the loaded model, with the real engine.
- The GPU, the vivo and the engine in the release build. Part 6 has them.
- The screen that stands still while E4B loads. The developer moved this to part 6.
- A cancel while the engine closes. The plan names this gap.
- The 60 seconds after a `load` with no reply after it. It is the same code as after a reply.
- That a failed load writes no log line. By reading the code, it writes none.

**The end of the part**
- What the log of the engine holds. That is for the security test. The tester read only the lines with the tag `Motif`.

## Questions for the developer

None.

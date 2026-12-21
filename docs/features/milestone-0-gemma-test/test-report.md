# Milestone 0: Gemma speed and quality test report

- Date: 22 December 2026, 00:25 to 00:53 (phone time)
- Commit: `c0e96dd` plus the uncommitted Milestone 0 working tree (nothing committed yet)
- Device: vivo V2352A, Snapdragon 8s Gen 3, 12 GB, Android 16 (SDK 36), build `PD2352B_A_16.2.18.0.W10`, on AC power the whole time
- Model: `gemma-4-E2B-it.litertlm`, 2,481,831,936 bytes, in the app's external files folder
- APK: debug, built by `./gradlew check assembleDebug verifyRoborazziDebug --rerun-tasks` at 00:27, installed with `adb install -r`
- Tester: Claude (Opus 5.5), did not build the feature
- Evidence: the files under `evidence/` are git-ignored and stay on the developer's machine, so the evidence links below only open in a local checkout. The numbers that matter are copied into this report.

## Verdict

**Not ready**, but the gate passes.

The brief's gate passes in all five measured runs. Every run had 10 of 10 valid, no retries, and every recipe under 15 s. The slowest single recipe took 12.9 s.

It is "Not ready" for three reasons:

- AC-3, AC-11 and AC-15 are INCONCLUSIVE. The CPU fallback and the "both backends fail" path can't be forced on this phone, and a release build can't be installed without uninstalling the debug app.
- The fix in "Changes to the plan" item 9 did not work. In plain mode the model still leaves out the top-level `title` in 9 of 10 replies, so those recipes are all called "music player card" (Defect D-1).
- The time margin is small. With the phone warmer, rows took up to 13.2 s. One retry would add about 10 s and break the 15 s limit, so the gate holds only while no request needs a retry.

The developer decides whether to accept this.

## Criteria

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-1 | PASS | On the phone: renamed the model file for a moment and opened the screen. It showed "Model file not found", the expected path and the `adb push` command, and Run was disabled (`enabled=false` in the UI dump). Renamed the file back. After Home and reopen, the screen found the file again without a restart. Unit and UI tests T-1 and T-2 pass. | [tester-18-AC-1-model-missing.png](evidence/tester-18-AC-1-model-missing.png), [tester-19-model-found-again-after-resume.png](evidence/tester-19-model-found-again-after-resume.png) |
| AC-2 | PASS | On the phone: during "Loading model" the spinner was in a different position in frames taken 0.4 s apart. No ANR in logcat or dropbox. Every run then showed "Loaded in 4.5–6.6 s on GPU". | [crop a](evidence/tester-20-AC-2-loading-indicator-crop-a.png), [crop b](evidence/tester-20-AC-2-loading-indicator-crop-b.png), [tester-12-loading-before-cancel.png](evidence/tester-12-loading-before-cancel.png), [tester-logcat-crash-check.txt](evidence/tester-logcat-crash-check.txt) |
| AC-3 | INCONCLUSIVE | A GPU failure can't be forced on this phone. The GPU started in every run (`gpuError: null`). Only unit tests cover the fallback (`BackendFallbackTest`, 4 tests) and the CPU state on screen (`BenchmarkViewModelTest`, `BenchmarkScreenTest`). Whether a real GPU failure throws, and is not a native crash, is still unknown. | [tester-test-cases.txt](evidence/tester-test-cases.txt) |
| AC-4 | PASS | Every saved file has 10 rows, all for `music_card_03`. The UI timeline shows "Request n of 10" moving up one at a time, with a row added about every 10 s, so each row appears when its request finishes. One conversation per request is read from the code (`reply` uses `createConversation(...).use`) and checked by T-8. | [tester-run-timelines.txt](evidence/tester-run-timelines.txt), the five `tester-run*-benchmark-*.json` files |
| AC-5 | PASS | On the phone, rows show the number, seconds, valid and the repair count, for example `#9 · 10.8 s · valid · 0 repairs`. The retry mark and the error text never appeared on the phone because no row was invalid or retried. They are covered by the UI test `rows show their number, time, validity, retry, repairs and error`. | [tester-04-run1-plain-finished-bottom.png](evidence/tester-04-run1-plain-finished-bottom.png) |
| AC-6 | PASS (unit tests only) | `GenerateRecipeTest` (7 tests) covers the retry with its error and that there is never a third call. `RunModelBenchmarkTest` covers a row's time including the retry. The retry never happened on the phone (0 of 60 requests). | [tester-test-cases.txt](evidence/tester-test-cases.txt) |
| AC-7 | PASS | On the phone, all 40 replies without "JSON format" came wrapped in ```` ```json ```` fences and all were parsed. The phone runs also showed repairs: missing title (37 times in the five measured runs) and unreadable text color (run 4 #10, contrast 2.0 to 1; run 5 #3, 1.9 to 1). Clamping and fallbacks are covered by `RecipeParserTest` (9), `RecipeValidatorTest` (11) and `ContrastTest` (5). | [tester-recipe-analysis.txt](evidence/tester-recipe-analysis.txt) |
| AC-8 | PASS | On the phone the summary showed PASS, "Valid: 10 of 10, retried: 0", the slowest and the median. I recomputed all five files from their rows and they match, including the median as the mean of the 5th and 6th. Boundary cases (7 valid, exactly 15,000 ms) pass in `BenchmarkSummaryTest`. | `tester-0[3-9]/10-*-finished-bottom.png`, [tester-recipe-analysis.txt](evidence/tester-recipe-analysis.txt) |
| AC-9 | PASS | Each finished run saved `benchmarks/benchmark-YYYYMMDD-HHMMSS.json`. Its name matches the "Saved to" path on screen, and `adb pull` got it. Each file holds `savedAt`, device model, Android version and SDK, model name and size, backend, `gpuError`, settings with both switches, `loadMillis`, 10 rows and the summary. The numbers match the screen in all five runs (table below). | the five `tester-run*-benchmark-*.json` files |
| AC-10 | PASS | **Cancel** after 1–2 rows: CPU use fell from 85 % to 0 % and memory from 874 MB to 431 MB within 0.84 s, the rows stayed, the screen said "Cancelled. Nothing was saved." and no file appeared. **Home** during the load and during request 3: when the app came back, the screen said cancelled, the rows stayed, no file was saved, and memory 15 s later was 235 MB. **Back** during request 2: Feed opened, no crash (same process, nothing in the crash buffer), memory went from 835 MB to 279 MB in 10 s, and no file was saved. The rows are not marked one by one: one status line says the run was cancelled (see note N-2). | [tester-AC-10-cancel-timing.txt](evidence/tester-AC-10-cancel-timing.txt), [tester-11-cancel-after-rows.png](evidence/tester-11-cancel-after-rows.png), [tester-15b-home-during-load-cancelled.png](evidence/tester-15b-home-during-load-cancelled.png), [tester-16-home-mid-run-reopened-cancelled.png](evidence/tester-16-home-mid-run-reopened-cancelled.png), [tester-17-back-mid-run-feed.png](evidence/tester-17-back-mid-run-feed.png), the `tester-AC-10-meminfo-*.txt` files |
| AC-11 | INCONCLUSIVE | Can't be forced on the phone. Only unit and UI tests cover it: `BackendFallbackTest` (both throw, out of memory on both), `a failed load shows the reason and Run is allowed again` (ViewModel and screen), and `RunModelBenchmarkTest` (a failed load saves nothing). | [tester-test-cases.txt](evidence/tester-test-cases.txt) |
| AC-12 | PASS | Run 4 with "Multi-token prediction" on finished 10 of 10, and its file has `"multiTokenPrediction": true`. The engine did change: loading took 6.6 s instead of about 4.6 s, and with the same seeds the replies differ from the plain runs. There was no speed-up (21.7 tokens a second, against 22.2 in the plain runs). | [tester-run4-mtp-benchmark-20261222-003916.json](evidence/tester-run4-mtp-benchmark-20261222-003916.json), [tester-07-mtp-switch-on.png](evidence/tester-07-mtp-switch-on.png) |
| AC-13 | PASS | Cancel during "Loading model", then Run tapped 0.3 s later: the second run loaded in 4.5 s and finished 10 of 10, valid, saved (`benchmark-20261222-004531.json`). This is the defect that was fixed before testing. Six full runs in a row each loaded a new engine. Memory during a run was always about 0.9 GB and fell back after each run, so two engines never existed at once. | [tester-13-run-again-after-cancel-during-load.png](evidence/tester-13-run-again-after-cancel-during-load.png), [tester-14-run-after-cancel-finished-bottom.png](evidence/tester-14-run-after-cancel-finished-bottom.png), [tester-run-after-cancel-benchmark-20261222-004531.json](evidence/tester-run-after-cancel-benchmark-20261222-004531.json) |
| AC-14 | PASS | `aapt2 dump permissions` on the fresh debug APK lists no `INTERNET`. The merged release manifest has no `INTERNET` either. | [tester-AC-14-debug-apk-permissions.txt](evidence/tester-AC-14-debug-apk-permissions.txt), [tester-AC-15-release-manifest.txt](evidence/tester-AC-15-release-manifest.txt) |
| AC-15 | INCONCLUSIVE | The merged release manifest has no `android:debuggable`. `MainActivity` passes `FLAG_DEBUGGABLE` down. `FeedScreenTest` shows the entry is hidden when no handler is given. A release build was not installed and looked at: it would need uninstalling the debug app, which was not allowed. | [tester-AC-15-release-manifest.txt](evidence/tester-AC-15-release-manifest.txt) |
| AC-16 | PASS | All 60 rows of the six files from the phone have `outputTokens`, `tokensPerSecond` and `firstTokenMillis`, with no nulls. The fallback to nulls is covered by `RunModelBenchmarkTest` and `BenchmarkJsonTest`. | [tester-recipe-analysis.txt](evidence/tester-recipe-analysis.txt) |
| AC-17 | PASS | The switch is off when the screen opens. Run 5 with it on had no crash, 10 of 10 valid, and `"jsonFormat": true` in the file. The replies changed in the way a schema would cause: bare JSON with no fences, the top-level `title` in 10 of 10, and 127 tokens on average instead of 214. | [tester-run5-json-benchmark-20261222-004131.json](evidence/tester-run5-json-benchmark-20261222-004131.json), [tester-09-json-switch-on.png](evidence/tester-09-json-switch-on.png), [tester-02-benchmark-idle-switches-off.png](evidence/tester-02-benchmark-idle-switches-off.png) |

## The gate: five measured runs

All runs were on the phone, 10 requests each, all on GPU, no GPU error. "Temp" is the battery temperature from `dumpsys battery` just before the run. Tokens a second and time to first token are means over the 10 rows, from the library's numbers.

| Run | File | Switches | Backend | Load | Valid | Retries | Slowest | Median | Tokens/s (min–max) | TTFT | Output tokens | Temp | Gate |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | `benchmark-20261222-003041.json` | both off | GPU | 4.77 s | 10/10 | 0 | 11.28 s | 10.39 s | 22.2 (21.3–22.9) | 791 ms | 214 | 33.5 °C | PASS |
| 2 | `benchmark-20261222-003427.json` | both off | GPU | 4.46 s | 10/10 | 0 | 10.77 s | 10.35 s | 22.2 (21.4–22.6) | 741 ms | 214 | 34.7 °C | PASS |
| 3 | `benchmark-20261222-003700.json` | both off | GPU | 4.61 s | 10/10 | 0 | 12.91 s | 11.58 s | 20.1 (18.0–22.4) | 801 ms | 214 | 35.6 °C | PASS |
| 4 | `benchmark-20261222-003916.json` | Multi-token prediction on | GPU | 6.64 s | 10/10 | 0 | 12.21 s | 10.75 s | 21.7 (19.4–23.9) | 898 ms | 213 | 36.6 °C | PASS |
| 5 | `benchmark-20261222-004131.json` | JSON format on | GPU | 4.60 s | 10/10 | 0 | 11.71 s | 10.62 s | 20.6 (17.8–21.4) | 793 ms | 127 | 36.2 °C | PASS |
| extra | `benchmark-20261222-004531.json` | both off, right after a cancel during load | GPU | 4.48 s | 10/10 | 0 | 13.23 s | 11.82 s | – | – | – | ~35.7 °C | PASS |

The screen and the file agreed on every run: valid count, retries, slowest and median to 0.1 s, PASS, and the path.

**Memory** (`dumpsys meminfo dev.taiphuong.motif`, total PSS / total RSS):

| When | PSS | RSS | Graphics |
|---|---|---|---|
| Run 1, during request 4 | 888 MB | 1,024 MB | 162 MB |
| Run 1, about 90 s after it finished | 282 MB | 420 MB | 44 MB |
| Run 2, during request 4 | 902 MB | 1,039 MB | 163 MB |
| Run 2, 10 s after it finished | 352 MB | 488 MB | 45 MB |
| Back during request 2, 10 s later (before Back: 835 MB) | 279 MB | 402 MB | 45 MB |
| Home during request 3, 15 s later | 242 MB | 236 MB | 1 MB |

The drop of about 550 to 650 MB after every run, cancel, Back or Home shows that the engine is released.

**Timing notes**

- In plain mode, a row's time is almost all decoding: 214 tokens at 22 tokens a second is 9.6 s, plus 0.75 s to the first token, which is about 10.4 s, the measured median.
- With "JSON format" on, replies are 40 % shorter, but rows take just as long. 127 tokens at 20.6 tokens a second is 6.2 s, plus 0.8 s, which is about 7 s, against 10.6 s measured. About 3.5 s per request goes outside decoding, probably into setting up the constrained decoding for each new conversation. This is my reading, not measured inside the library.
- "Multi-token prediction" gave no speed-up on this model and phone. It added 2 s to the load and 0.1 s to the first token.
- Decoding speed dropped as the phone warmed. Rows 6 to 10 of run 3 and of the extra run ran at 18 to 19 tokens a second and took 12 to 13 s.
- With these speeds a retry roughly doubles a row, to 20 s or more. The gate allows one retry, but on this phone any retried row would fail the 15 s limit.

## Recipe quality

Read from the raw replies of all five files. The script used is [tester-recipe-analysis-script.py](evidence/tester-recipe-analysis-script.py) and its output is [tester-recipe-analysis.txt](evidence/tester-recipe-analysis.txt).

- **Top-level `title`:** missing in 9 of 10 replies in each plain run (runs 1 to 3), and in 10 of 10 in run 4. Only request 9 of the plain runs wrote one ("Aurora Stream", different from its slot title "Northern Echo"). With "JSON format" on, the title was present in 10 of 10, and it always differed from the slot title. The builder's smoke run before the prompt fix also had 1 of 10. The fix (example title "Tidal Glass") made no measurable difference. The APK I tested does contain "Tidal Glass", and the replies differ from the smoke run, so the new prompt was in use. See D-1.
- **Repairs:** plain runs had 9 repairs, all for the missing title. Run 4 had 11: 10 missing titles and 1 text color fix. Run 5 had 1 text color fix (text `#4A4A4A` on bg `#4A6B4C`). No number was out of range, no color or option was bad, there were no unknown tokens or slots, no slot text was too long, and tags were always 2 to 4. Every reply had all 12 tokens and both slots.
- **Format:** every plain reply was wrapped in ```` ```json ```` fences, and all parsed. "JSON format" replies were bare JSON.
- **Variety:** the three plain runs gave byte-identical replies, because each request uses a fixed seed. They differ only in timing, so three runs say nothing about how much the model varies. Within one run the 10 recipes do follow their themes: a yellow `#FFD700` background for the rooftop party, `#F9F4F0` for cherry blossom, browns for forest and vinyl. Slot titles are all different. But the choices cluster:
  - In run 1, the font is `mono` in 5 of 10, `pressEase` is `smooth` in 7, the radius is 16 to 24 in 9, and `bg` `#0A0A1A` appears 3 times.
  - 8 of 10 backgrounds are dark.
  - Tags are lowercase but sometimes two words ("cherry blossom", "warm tones").
- **Titles to avoid:** because the missing titles fall back to "music player card", `recentTitles` (and so the "Do not reuse these titles" line) fills up with the same fallback name, not real titles. I read this from the code (`RunModelBenchmark` adds `result.recipe.title`). The prompts themselves are not saved.

## Test runs

| Command | Passed | Failed | Not run |
|---|---|---|---|
| `./gradlew check assembleDebug verifyRoborazziDebug --rerun-tasks --continue` (479 tasks executed, BUILD SUCCESSFUL, every test XML written at 00:26–00:27) | 111 tests | 0 | 0 |
| – `:architecture-tests:test` | 11 | 0 | 0 |
| – `:core:designsystem` | 1 | 0 | 0 |
| – `:domain:design` | 18 | 0 | 0 |
| – `:domain:generation` | 45 | 0 | 0 |
| – `:data:generation` | 8 | 0 | 0 |
| – `:feature:benchmark:impl` (including 2 screenshots, verified against baselines) | 20 | 0 | 0 |
| – `:feature:detail:impl` | 2 | 0 | 0 |
| – `:feature:feed:impl` (including 2 screenshots, verified, baselines unchanged in git) | 6 | 0 | 0 |
| `checkKotlinAbi` for `feed`, `detail` and `benchmark` api modules (in `check`) | 3 | 0 | 0 |
| Lint (in `check`) | passed | 0 | 0 |
| `aapt2 dump permissions app-debug.apk` | no `INTERNET` | | |
| `./gradlew :app:processReleaseMainManifest --rerun-tasks` | no `debuggable`, no `INTERNET` | | |
| `maestro test .maestro` (T-30) | | | not run: Maestro not installed |
| Comment check: `grep` for `//`, `/*`, `*`, `<!--` and `#` comments over the 50 files added in this milestone, and over the added lines of the changed files | no comments found | | |

Full log: [tester-gradle-check.log](evidence/tester-gradle-check.log). Every test by name: [tester-test-cases.txt](evidence/tester-test-cases.txt).

### Plan test cases and the tests behind them

| ID | Test that exists and passed |
|---|---|
| T-1 | `BenchmarkScreenTest`: a missing model file shows the expected path and the adb push command, and Run is disabled |
| T-2 | `BenchmarkViewModelTest`: a missing model file shows the expected path and Run is not allowed, then a found file allows it |
| T-3 | `RunModelBenchmarkTest`: loading emits LoadingModel, then ModelLoaded with the load time and the backend |
| T-4 | `BenchmarkScreenTest`: the loading state shows a progress indicator text and Cancel; a loaded state shows the load time, the backend and the GPU error |
| T-5 | device: done by me (AC-2) |
| T-6 | `BackendFallbackTest`: 4 tests |
| T-7 | `BenchmarkViewModelTest`: a CPU load with a GPU error is shown; `BenchmarkScreenTest`: a loaded state shows ... the GPU error |
| T-8 | `RunModelBenchmarkTest`: 10 first prompts for music_card_03 are sent one at a time, each row before the next prompt |
| T-9 | `BenchmarkCasesTest`: 4 tests |
| T-10 | `BenchmarkScreenTest`: rows show their number, time, validity, retry, repairs and error |
| T-11 | `GenerateRecipeTest`: can't be parsed → retried with its error; two bad replies → invalid output, no third call; another template id → retried with that error |
| T-12 | `RunModelBenchmarkTest`: a row's time covers the retry |
| T-13 | `RecipeParserTest`: 9 tests |
| T-14 | `RecipeValidatorTest`: 11 tests |
| T-15 | `ContrastTest` (5) and `RecipeValidatorTest` (contrast tests) |
| T-16 | `RecipePromptTest`: the prompt names the goal, the template, its slots and its token ranges; lists the titles to avoid; the example is a valid recipe |
| T-17 | `BenchmarkSummaryTest`: 5 tests |
| T-18 | `BenchmarkScreenTest`: the finished state shows the summary, the gate result and the saved path |
| T-19 | `BenchmarkJsonTest`: 4 tests |
| T-20 | `RunModelBenchmarkTest`: after the 10th row the report is saved once; `BenchmarkViewModelTest`: a finished run shows 10 rows, the summary and the saved path |
| T-21 | device: done by me (AC-9) |
| T-22 | `RunModelBenchmarkTest` and `BenchmarkViewModelTest`: cancelled after 3 rows |
| T-23 | device: Cancel and Home done by me. **Rotation not run** (I was not allowed to change phone settings) |
| T-24 | `BenchmarkViewModelTest` and `BenchmarkScreenTest`: a failed load shows the reason and Run is allowed again; `RunModelBenchmarkTest`: a failed load ... nothing is saved |
| T-25 | `BenchmarkViewModelTest`: both switches reach the engine settings and the report; `RunModelBenchmarkTest`: the settings reach the engine and the report; `BenchmarkJsonTest`: settings with both switches |
| T-26 | device: run 4 |
| T-27 | `RunModelBenchmarkTest`: two runs in a row load and close twice; `BenchmarkViewModelTest`: run during a run starts nothing ... |
| T-28 | step 9 command: done |
| T-29 | `FeedScreenTest` (2) and the release manifest: done |
| T-30 | **no run**: Maestro is not installed. `.maestro/model-benchmark.yaml` exists but was not run |
| T-31 | `BenchmarkScreenScreenshotTest`: benchmarkFinishedLight, benchmarkFinishedDark |
| T-32 | Konsist (11), ABI (3), `verifyRoborazziDebug`, Feed baselines unchanged |
| T-33 | device: runs 1 to 3 pass |
| T-34 | `RunModelBenchmarkTest`: reply stats are kept in the row, and a reply without stats is still valid; `BenchmarkJsonTest`: missing stats are null |
| T-35 | device: all rows hold the three numbers |
| T-36 | `RecipePromptTest`: the schema names ...; `GenerateRecipeTest`: JSON format on and off; `RunModelBenchmarkTest`: with JSON format off no request carries a schema; `BenchmarkViewModelTest`: both switches; `BenchmarkJsonTest`: both switches |
| T-37 | device: run 5 |

Every unit, UI and screenshot test case of the plan has a matching test that passed. One small gap: for T-36 there is no `RunModelBenchmarkTest` for the "on" case. Only the "off" case is in that class, and the "on" case is covered by `GenerateRecipeTest` and `BenchmarkViewModelTest`.

## Problems found

### D-1: The prompt fix for the top-level title did not work (quality, not an AC failure)

- Steps: install the current debug APK, open Model benchmark, leave both switches off, tap Run, pull the file.
- Expected, from "Changes to the plan" item 9: with "Tidal Glass" as the example's own title, the replies include a top-level `title`.
- Actual: 9 of 10 replies in each of runs 1, 2 and 3 have no top-level `title` (10 of 10 in run 4 with multi-token prediction). The same request 9 is the only one with a title. This matches the smoke run before the fix (1 of 10). The validator repairs it to "music player card", so 9 of 10 recipes share that title, and it is fed back as a "title to avoid". With "JSON format" on, the title is present in 10 of 10.
- Likely cause: the example puts `title` right after `template`, but the model copies the shape `template, slots, tokens, tags` and treats `slots.title` as the title. Two ways forward: put more weight on the top-level title in the rules (for example a rule line that names it), or use "JSON format", whose schema makes `title` required. The builder and the developer decide.
- Evidence: [tester-recipe-analysis.txt](evidence/tester-recipe-analysis.txt), the five `tester-run*-benchmark-*.json` files.

### N-1: The time margin is small, and any retry fails the 15 s limit (risk, not a defect)

The median is 10.4 to 11.8 s and the slowest is up to 13.2 s as the phone warms. A retry adds about 10 s. Brief section 11 allows one retry, but on this phone a retried recipe can't stay under 15 s. The gate passed only because no request needed a retry. The "JSON format" switch does not shorten rows, even though replies are 40 % shorter.

### N-2: Cancelled rows are not marked one by one (minor)

AC-10 says "finished rows stay on screen marked as cancelled". The screen keeps the rows and shows one line, "Cancelled. Nothing was saved.", above them. The rows themselves look the same as in a finished run. I counted this as meeting the criterion. If each row should carry a mark, that is a small UI change.

## Not covered

- **AC-3 and AC-11 on a phone:** a GPU failure or a failure on both backends can't be forced on this phone, so only unit tests cover them. To check by hand, run on a device without OpenCL or GPU support (an x86_64 emulator may do), or temporarily point the app at a broken `.litertlm` file to see the "could not start" message (AC-11).
- **AC-15 on a release build:** install a release build on a device without the debug app and check that Feed shows no "Model benchmark". It needs signing, and the debug app must be uninstalled first, which deletes the model file in its folder.
- **T-23 rotation:** rotate the phone during a run and check that the run goes on. I was not allowed to change rotation settings, so a person has to do it.
- **T-30:** Maestro is not installed. Run `maestro test .maestro/model-benchmark.yaml` once it is.
- **The retry and an invalid row on a phone:** none happened in 60 requests, so the retry mark, the error text and the retry time were seen only in tests.
- **The on-screen Back button:** I used the system Back key. The on-screen "Back" calls the same `cancel()` and then `goBack()`, but I did not tap it.
- **Note on reopening:** `adb shell am start -n dev.taiphuong.motif/.MainActivity` opened a second `MainActivity` on top (showing Feed), because the intent has no launcher category. Reopening with the launcher intent (`monkey -c android.intent.category.LAUNCHER`) returned to the benchmark screen. This is how Android treats that intent, not a defect. Screenshot: [tester-15a-...png](evidence/tester-15a-home-during-load-reopen-with-am-start-opened-second-instance.png).
- **Files on the phone not made by me:** the `benchmarks/` folder also holds the builder's `benchmark-20261222-001702.json` (the smoke run, also in evidence) and `benchmark-20261222-002309.json`, which is not in evidence and which I did not count.

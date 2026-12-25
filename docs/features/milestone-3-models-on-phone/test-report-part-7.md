# Milestone 3, part 7: Smaller models test report

- 25 and 26 December 2026. Commit `4ae3b16`, the top of pull request 7e. It holds 7a to 7d (#118 to #121), the reports and 7e
- **Round 1,** 25 December, judged `a489148` (7d). **Round 2,** 26 December, adds 7e, which fixes the architecture rule about model names (note 1 of `security-report-part-7.md`)
- 7e changed one file of code, the test `ModelRulesTest.kt`, and the plan. It changed nothing in the app
- Tester: Claude (Opus 5.6), did not build the feature
- **How this test worked in round 1:**
  - The tester ran all nine flows, each once, with the debug APK of `a489148`. Its SHA-256 is the one of the app installed on both emulators.
  - The tester did not run Gradle. The unit, screenshot and architecture tests rest on the saved result files of the builder. The tester counted them and read the test of every test case.
  - The tester did not measure the models again (decision 9 of the plan). The tester computed every number again from the saved result files, ran `check_runs.py` on them, and read every reply.
  - The tester ran the compiled architecture rule by itself, on a copy of the code with planted model names.
- **In round 2** the tester used no device and did not run Gradle. The tester counted the result files of the new full run, read the changed rule, and ran the compiled rule by itself again.
- Devices of round 1: `emulator-5554` (`Pixel_10_Pro_XL`, Android 17, 4 GB, with the E2B file) and `emulator-5556` (`Motif_No_Model`, Android 17, 4 GB). The tester did not use the vivo
- Evidence is in `evidence/part-7/`, which is git-ignored, so the links only open in a local checkout. The tester's own files are in `evidence/part-7/tester/`

## Verdict

**Ready, at `4ae3b16`. AC-61 to AC-67, the first half of AC-68 and AC-46 pass, and so do all 22 test cases.** Three results rest on a decision of the developer and not on the written rule alone. See "Where a decision goes beyond the rule".

- **Tests at `4ae3b16`:** 869 passed, 0 failed, 0 skipped. All 161 pictures matched their baselines.
- **Measurement:** every number in the tables of `measurement.md` matches its file.
- **Flows:** all nine passed on their first run, at `a489148`. They still count: see "What did not run again on `4ae3b16`".
- **Real download:** the file on the emulator has the size and the SHA-256 of the list, and the app shows it as "In use".

Two things to know before the merge:

- **Odd words were also found in Qwen3 1.7B.** On the vivo it wrote "Sunrise Melod", a cut-off word. The developer knows the words and decided on 26 December 2026: "Keep both models".
- **The download stood still three times,** for 66 to 87 seconds each, and went on by itself. The cause is not known.

## Criteria

| AC | Result | The proof | Limits |
|---|---|---|---|
| AC-61 | **PASS** | All four candidates were in `models.json` in 7b (`31327b5`), with every value of the table "The candidates". `ModelCatalogTest` pins the values of the five models that are left. [files.txt](evidence/part-7/files.txt) has the right size and SHA-256 for all four files. The tester computed the SHA-256 of the three files that are left again: the same ([T-14-shasum.txt](evidence/part-7/tester/T-14-shasum.txt)) | SmolLM2 360M left the list in 7c, and its file is deleted. For it only the saved output is left |
| AC-62 | **PASS**, with one run left out by the developer | 11 saved runs: four with 4 GB, four with 6 GB, three on the vivo. See "The measurement" | SmolLM2 360M has no run on the vivo (answer 7). The memory of Gemma 4 E2B was not saved in part 5 |
| AC-63 | **PASS**, with two decisions of the developer | The list equals the result table of `measurement.md`. No kill, 10 of 10 valid in every run, no thinking text. No recipe on the vivo reached 15 seconds, so none is "Slow on this phone" | Read by the letter, SmolLM2 360M would have stayed. The words of Qwen3 0.6B are "not garbled" by decision |
| AC-64 | **PASS** | `RecommendedModelTest` for 12, 8, 6, 4 and 3 GB, `HuggingFaceModelRepositoryTest` and `ModelCardTest`. Both emulators with 4 GB show one mark, on Qwen2.5 1.5B. The rule on the real list, computed by the tester: E2B from 8 GB on, Qwen2.5 1.5B with 4 to 7 GB, none with 3 GB | On a device seen with 4 GB only. No unit test puts the real list and the rule together |
| AC-65 | **PASS** | `ModelCatalogTest` pins the order and each line. `AiModelsViewModelTest`: the recommended model first, the others in the order of the list. Seen on both screens with 4 GB ([ai-models-5554.png](evidence/part-7/tester/ai-models-5554.png), [1-choose-a-model.png](evidence/part-7/download/small/1-choose-a-model.png)) | The order on a phone with 8 GB or more: tests only |
| AC-66 | **PASS** | See "The real download" | The download itself was the builder's run. The tester checked the file and the app after it |
| AC-67 | **PASS** | `AiModelsScreenTest`, `ChooseModelScreenTest`, four new pictures looked at, and both flows. For AC-29 and AC-56: all older pictures of the sizes are unchanged | Five cards are pictured at 412 dp and normal font size only. The other sizes are pictured with two cards. The texts have no line limit in the code, so they wrap |
| AC-68, first half | **PASS** | `ModelRulesTest` passes on the code. The tester planted six names, and each failed the rule ([T-10-planted.txt](evidence/part-7/tester/T-10-planted.txt)). Since 7e the rule also reads a key with white space before its colon (T-22). A search finds the new names in production code only in `models.json` | The second half, `docs/motif.md`, is part 6 |
| AC-46 | **PASS** | `./gradlew check --rerun-tasks` on `4ae3b16`: 640 of 640 tasks ran, `BUILD SUCCESSFUL` ([check-rerun-tasks.txt](evidence/part-7/end-of-part-7e/check-rerun-tasks.txt)). The same on `a489148` ([check-rerun-tasks.txt](evidence/part-7/end-of-part/check-rerun-tasks.txt)). `git diff main..HEAD` changes no `api.api`, `settings.gradle.kts`, manifest or library version | For 7a to 7c the proof is the text of their pull requests, which says that `check` passed |

### Where a decision goes beyond the rule

The developer decided these on 25 December 2026 (answers 7 to 11 of the plan).

| Model | What the written rule says | What the developer decided |
|---|---|---|
| SmolLM2 360M | It met every row: no kill, 10 of 10 valid, no garbled word, no thinking text. By the letter it stays with 4 GB | "Remove it". All 10 replies are the example of the prompt, copied. The tester saw the same in the files |
| Qwen3 0.6B | A model with a garbled word leaves the list. The rule does not say what garbled means | "Keep it, not garbled", about "MoorlightRadio", "AfterHugeMusic", "NorwegianLamp" and "Sumo Party" |
| Qwen2.5 1.5B before Qwen3 1.7B | The order is by file size, so the rule is met | "Keep Qwen2.5 1.5B first", also after the vivo showed Qwen3 1.7B faster: middle recipe 3.9 s against 5.2 s |

## Test cases

T-1 to T-13 and T-22 are in the saved result files, and each passed.

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | `RecommendedModelTest`: a phone with 12 or 8 GB gets the model for 8 GB |
| T-2 | PASS | `RecommendedModelTest`: a phone with 6 or 4 GB gets the model for its memory |
| T-3 | PASS | `RecommendedModelTest`: a phone with 3 GB gets no recommended model |
| T-4 | PASS | `HuggingFaceModelRepositoryTest`, 2 tests: with 8 GB exactly one item has the mark, with 7 GB none |
| T-5 | PASS | `ModelCardTest`, 2 tests: the mark of a recommended item, and no mark on a model that only may be recommended |
| T-6 | PASS | `AiModelsViewModelTest`: the third model is recommended and shows first, the others keep their order |
| T-7 | PASS | `AiModelsViewModelTest`: without a recommended model the order of the list stays |
| T-8 | PASS | `ModelCatalogTest`: the whole list, compared value by value |
| T-9 | PASS | `ModelCatalogTest`, 2 tests: every model but E4B may be recommended, and every smaller model asks for 4 or 6 GB |
| T-10 | PASS | `ModelRulesTest` passes on the code. The half with a planted file is no saved test, so the tester ran it: see "The rule about model names" |
| T-11 | PASS | `AiModelsScreenTest`: the last of five cards is out of view, is reached by scrolling, and its button sends the download |
| T-12 | PASS | `ChooseModelScreenTest`: "Not now" shows after a scroll to each of the five cards |
| T-13 | PASS | Four new pictures, each looked at: five cards, the mark on the first, nothing cut. No older picture changed in git, and all 161 match |
| T-14 | PASS | [files.txt](evidence/part-7/files.txt), and three of the four files computed again |
| T-15 | PASS | `evidence/part-7/emulator-4gb/`: four runs, `MemTotal` 4,061,984 kB |
| T-16 | PASS | `evidence/part-7/emulator-6gb/`: four runs, `MemTotal` 6,143,776 kB |
| T-17 | PASS | `evidence/part-7/vivo/`: three runs. SmolLM2 360M left out by decision |
| T-18 | PASS | `measurement.md` names a row for each candidate, and `models.json` says the same. For SmolLM2 360M the decision counts, not the row |
| T-19 | PASS | `evidence/part-7/download/`. See "The real download" |
| T-20 | PASS | Both flows, run by the tester with the final list |
| T-21 | PASS | See AC-46. The only changed `build.gradle.kts` is the one of `:architecture-tests`: one more input of its test task, and no dependency |
| T-22 | PASS | `ModelRulesTest`: a value of the list is read with any white space around its colon. The half where a name is not read has no test of its own. The tester ran it: see "The rule and white space (T-22, round 2)" |

## The measurement

Every number below was computed again from the result file and the memory samples of its run ([numbers.txt](evidence/part-7/tester/numbers.txt), [check-runs-all.txt](evidence/part-7/tester/check-runs-all.txt)). **No number in the tables of `measurement.md` was wrong.** Every run had 10 of 10 valid recipes, and Android killed the app in none.

| Model | Device | Backend | Load | Retries | Repairs | Slowest | Middle | Peak memory of the app | Text rule of the script |
|---|---|---|---|---|---|---|---|---|---|
| Qwen2.5 1.5B | 4 GB | CPU | 10.4 s | 1 | 4 | 8.5 s | 4.6 s | 2,104,460 kB | FAIL, repairs |
| Qwen2.5 1.5B | 6 GB | CPU | 1.6 s | 1 | 4 | 9.2 s | 5.0 s | 2,095,480 kB | FAIL, repairs |
| Qwen2.5 1.5B | vivo | GPU | 10.8 s | 1 | 2 | 10.3 s | 5.2 s | 711,031 kB | PASS |
| Qwen3 1.7B | 4 GB | CPU | 8.6 s | 1 | 6 | 15.4 s | 6.7 s | 2,324,859 kB | FAIL, repairs |
| Qwen3 1.7B | 6 GB | CPU | 3.1 s | 1 | 6 | 14.8 s | 6.8 s | 2,365,540 kB | FAIL, repairs |
| Qwen3 1.7B | vivo | GPU | 9.9 s | 0 | 6 | 4.6 s | 3.9 s | 1,003,189 kB | FAIL, repairs |
| SmolLM2 360M | 4 GB | CPU | 2.6 s | 7 | 0 | 12.2 s | 11.1 s | 1,384,686 kB | PASS |
| SmolLM2 360M | 6 GB | CPU | 0.8 s | 7 | 0 | 12.1 s | 11.1 s | 1,357,628 kB | PASS |
| Qwen3 0.6B | 4 GB | CPU | 4.8 s | 0 | 6 | 3.3 s | 2.5 s | 1,603,931 kB | FAIL, repairs |
| Qwen3 0.6B | 6 GB | CPU | 2.2 s | 0 | 6 | 3.2 s | 2.4 s | 1,584,481 kB | FAIL, repairs |
| Qwen3 0.6B | vivo | GPU | 5.3 s | 0 | 9 | 2.6 s | 1.8 s | 835,037 kB | FAIL, repairs |
| Gemma 4 E2B, part 5, 3 runs | 4 GB, `emulator-5554` | CPU | 0 to 1.1 s | 0 | 2 | 3.3 to 4.6 s | 2.9 to 3.0 s | Not saved | PASS |

- **"FAIL, repairs"** means more than 2 repairs. AC-63 does not count repairs, so this takes no model off the list.
- **Speed rule of the script:** passed for the three runs on the vivo. It fails for every run on the emulator, because the backend is the CPU, and it has no verdict there.
- **The replies with 4 GB and with 6 GB are the same, letter for letter,** for all four models. So the gate for text rests on one set of 10 replies for each model, plus 10 on the vivo.
- **SmolLM2 360M:** the first samples of its runs show the model before it, as `measurement.md` says. The highest value after the start of the app is the one in the table.
- **The memory samples are 2 to 3 seconds apart,** and the short runs on the vivo have only 10 to 25 of them. A short peak between two samples would not show.

### The replies, read by the tester

No reply holds thinking text or a broken character. Every color is `#RRGGBB`.

| Model | Emulator | vivo |
|---|---|---|
| Qwen2.5 1.5B | Fits the requests. "NorthernLuminos" is made up | Fits. "Dawn Serenity" is the name for two requests |
| Qwen3 1.7B | Real words. "Sunrise Lp" is odd. Rain became "Rainbow Grove" | **"Sunrise Melod" is a cut-off word.** "Coffin Play" for a rainy cafe is odd |
| Qwen3 0.6B | The four odd words that the developer judged | **New odd words:** "DuskLarva" for a dusk by the ocean, and "Earthful Records". "CherryBlossomMorn" is shortened |
| SmolLM2 360M | The example of the prompt, 10 times | Not run |

AC-63 looks for garbled words in the run on the emulator with 6 GB. There the tester found none in Qwen2.5 1.5B and Qwen3 1.7B. So the words from the vivo break no written rule. The developer saw them and decided on 26 December 2026: "Keep both models".

### The real download (AC-66, T-19)

| What | Shown by |
|---|---|
| New install state, 4 GB, Qwen2.5 1.5B first with "Recommended" | [1-choose-a-model.png](evidence/part-7/download/small/1-choose-a-model.png) |
| Ready 486 s after the start of the flow that taps Download | [timing.txt](evidence/part-7/download/timing.txt), [progress.txt](evidence/part-7/download/progress.txt) |
| **Checked by the tester on the device:** 1,597,922,856 bytes, and the SHA-256 of the list | [state-before.txt](evidence/part-7/tester/state-before.txt) |
| **Checked by the tester on the device:** "AI models" shows it as "In use" | [AC-66-ai-models-5556.png](evidence/part-7/tester/AC-66-ai-models-5556.png) |
| The run after it names "Qwen2.5 1.5B (1.60 GB)", with no pick by hand. 10 of 10 valid | [end-of-run.png](evidence/part-7/download/small/end-of-run.png), and the result file |

- The transfer stood still at 124 MB, 847 MB and 1,113 MB, for about 66, 76 and 87 seconds. Each time the job ended with "retry" and went on from the saved bytes.
- The APK of that download is not the same file as the one of `a489148`: one of its code files differs. It was built before the last commits of 7d. Those change no production code of the app, only test fixtures, tests, flows and docs.

## Test runs

### On the computer

| Check | Result |
|---|---|
| **Round 2:** `./gradlew check --rerun-tasks` on `4ae3b16`, by the builder | Passed in 55 s. All 640 tasks ran |
| **Round 2:** unit, screenshot and architecture tests in it | 869 passed, 0 failed, 0 errors, 0 skipped, in 119 files of 15 modules. They ran from 00:03:23 to 00:04:10, after the commit at 00:03:15. Next to round 1 there is one new test, the one of T-22, and none is gone |
| **Round 2:** `./gradlew verifyRoborazziDebug`, by the builder at 00:04 | Passed. 161 pictures compared, 161 unchanged. The numbers come from the six summary files, copied to `evidence/part-7/tester/roborazzi-7e/` |
| **Round 2:** `./gradlew assembleRelease`, by the builder | Passed ([assemble-release.txt](evidence/part-7/end-of-part-7e/assemble-release.txt)). 480 of 482 tasks were up to date, because nothing in the app changed |
| **Round 2:** tests of the Python scripts, by the builder | 36 passed ([python-tests.txt](evidence/part-7/end-of-part-7e/python-tests.txt)) |
| Round 1: `./gradlew check --rerun-tasks` on `a489148`, by the builder | Passed in 57 s. All 640 tasks ran |
| Round 1: unit, screenshot and architecture tests in it | 868 passed, 0 failed, 0 errors, 0 skipped, in 119 files. They ran from 23:38:09 to 23:38:55, after the commit at 23:37:59. Part 5 ended with 853 |
| Round 1: `./gradlew verifyRoborazziDebug`, by the builder at 23:41 | Passed. 161 pictures compared, 161 unchanged. The numbers come from the six summary files, copied to `evidence/part-7/tester/roborazzi/` |
| Round 1: `./gradlew assembleRelease`, by the builder | Passed in 50 s ([assemble-release.txt](evidence/part-7/end-of-part/assemble-release.txt)). The release build was not started on a device |
| Round 1: tests of the Python scripts, by the builder | 36 passed ([python-tests.txt](evidence/part-7/end-of-part/python-tests.txt)) |
| Round 1: `python3 scripts/check_runs.py` on the 12 saved runs of this part, by the tester | The same results as the saved outputs |

By module, in round 2: settings 184, detail 152, data-generation 141, domain-generation 112, render 47, domain-design 47, feed 41, benchmark 35, designsystem 33, architecture 28 (27 in round 1), data-design 23, app 11, data-settings 8, navigation 5, domain-settings 2. The other modules have the same numbers in both rounds.

### The rule about model names (T-10, round 1)

The plan asked the builder for one planted file. The pull request says that it failed the rule, but no output was saved. So the tester ran the compiled `ModelRulesTest` of `a489148` without Gradle, on a copy of the code:

| Planted | Result |
|---|---|
| Nothing, before and after | Passes |
| A Kotlin file with "Qwen2.5 1.5B", "Qwen3 0.6B", "qwen", "Gemma 4 E2B" or the file name of Qwen3 1.7B | Fails the rule, each of the five |
| "Qwen3 1.7B" in a `strings.xml` | Fails the rule |
| "SmolLM2 360M" | Passes. This is right: it is no longer in the list, and the rule reads the list |

### The rule and white space (T-22, round 2)

**In round 1 the rule had a gap that this report did not see.** With a space between a key and its colon, which is valid JSON, the rule lost that model and did not say so. The list never had such a key. The security test found the gap, and 7e closes it:

- The pattern now allows white space on both sides of the colon.
- The test that checks what the rules read now also asks for as many names as file names.

The saved test covers three ways to write a key. The tester also ran the compiled `ModelRulesTest` of 7e without Gradle, on a copy of the code with a changed list ([T-22-spaced-keys.txt](evidence/part-7/tester/T-22-spaced-keys.txt)):

| The list | Planted | Result |
|---|---|---|
| As it is, before and after | Nothing | Passes, 7 tests |
| A space before the colon in all 10 keys `name` and `modelFile` | Nothing | Passes |
| The same | A Kotlin file with "Qwen3 0.6B" | Fails the rule, as it should |
| One key `name` written so that the pattern can't read it | Nothing | Fails: "Not every name and file of models.json was read" |

- **Fails first:** the plan says that T-22 fails with the old pattern. No saved file shows that run, so it is the builder's claim. The tester ran the old pattern in Python on the text of the test: it reads one of the three names, so the test could not pass with it.
- **What the count does not see:** an entry where both the name and the file name can't be read. Then the two numbers are still the same. This follows from the code and was not run.

### What did not run again on `4ae3b16`

| Not run again | Last run | Is that fine? |
|---|---|---|
| The nine flows, and the checks of the tester on both emulators | `a489148` | Yes. `git diff --stat` of 7e names two files, `ModelRulesTest.kt` and `plan-part-7.md`, and no flow. The debug APK on `4ae3b16` has the same SHA-256 as the one that the flows ran with ([debug-apk-sha256.txt](evidence/part-7/end-of-part-7e/debug-apk-sha256.txt)). The tester computed both again. The file is from 23:44, because Gradle had nothing to build again |
| The measurement and the real download | Before `a489148` | Yes, for the same reason |

### Flows

Each flow ran once and passed on its first run ([flows.txt](evidence/part-7/tester/flows.txt)).

| Flow | Device | Result | Time |
|---|---|---|---|
| `choose-model.yaml` | `emulator-5556`, after `pm clear` | Passed | 25 s |
| `appearance.yaml` | `emulator-5554`, with the default picks set by taps before | Passed | 38 s |
| `smoke.yaml` | `emulator-5554` | Passed | 20 s |
| `slider.yaml` | `emulator-5554` | Passed | 42 s |
| `slider-ends.yaml` | `emulator-5554` | Passed | 133 s |
| `blur.yaml` | `emulator-5554` | Passed. Both pictures looked at: a soft edge at 24 dp, a sharp one at 0 dp | 32 s |
| `ai-models.yaml` | `emulator-5554` | Passed, with E2B on the device and Qwen2.5 1.5B first | 20 s |
| `model-benchmark.yaml` | `emulator-5554` | Passed | 50 s |
| `engine-reuse.yaml` | `emulator-5554` | Passed. The second run said "Model was already loaded" | 82 s |

Device time of the tester: about 12 minutes, from 23:45 to 23:57.

### The state of the devices

| Device | Before | After |
|---|---|---|
| `emulator-5554`, model file | 2,481,831,936 bytes | 2,481,831,936 bytes, still "In use" |
| `emulator-5554`, picks | Dark, Bubblegum for light mode, Tangerine for dark mode | The same three, read again after the last flow ([before](evidence/part-7/tester/picks-before-top.png), [after](evidence/part-7/tester/picks-end.png)) |
| `emulator-5554`, app | Older debug build | Debug build of `a489148`, installed over it. Three new benchmark result files. Nothing was uninstalled or cleared |
| `emulator-5556` | Build of 7d, Qwen2.5 1.5B ready | Debug build of `a489148`, app data cleared, no model file, "Not now" answered |

Both emulators are still running.

## Problems found

None in the app or in the flows. The gap in the architecture rule is fixed in 7e (T-22). Two small points in the documents:

- **AC-61 says that the four candidates are in `models.json`.** After the decision about SmolLM2 360M there are three. Decision 24 of `requirements.md` says so since round 1, but the text of AC-61 is still the old one.
- **The planted file of step 6 has no saved output.** The tester's run fills that gap.

## Not verified

**The models**
- Speed and memory on a weak real phone. The emulators use the computer's CPU, and the vivo is a strong phone. A real phone with 4 GB can be slower, and Android can still kill the app there.
- The same request with other seeds. The seeds are fixed, so each model wrote only one set of replies on each kind of device.
- SmolLM2 360M on the vivo, by decision.

**The screens**
- The order of the cards and the mark on a device with 8 GB or more. The flows ran with 4 GB only.
- Five cards at 360 dp, in landscape and at 200% font size. The longest new line is "Very small model, for phones with 4 GB of memory". To check it by hand: set the largest font size, open "AI models" and scroll to the end.
- A change from one ready model to another on "AI models", with two real files on the device.

**The download**
- The hosts of the real download. Neither the log nor the saved system output names them.
- Why the transfer stopped three times. The server, the network and the emulator are all possible. Part 6 downloads on the vivo and can show if it happens there.
- A download of Qwen3 1.7B or Qwen3 0.6B through the app. Only Qwen2.5 1.5B was downloaded that way.
- The three stored model files on the vivo after the measurement. The tester did not look at the phone. The saved list shows all five files there.

**The build**
- The release build with a small model.

## Answers of the developer

All from 26 December 2026, after round 1.

| Question | Answer |
|---|---|
| Do the odd words from the vivo change the answer about garbled words? "Sunrise Melod" and "Coffin Play" from Qwen3 1.7B, "DuskLarva" and "Earthful Records" from Qwen3 0.6B | "Keep both models". The list stays as it is |
| Note 1 of the security report: the rule about model names can lose a model of the list | "Fix now in 7e". Done, see T-22 |
| Note 2 of the security report: 4 GB for the three models, without a try on a real phone with 4 GB | "Keep 4 GB" |

## Questions for the developer

None.

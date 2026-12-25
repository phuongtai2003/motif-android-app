# Milestone 3: the models on the phone, final test report

- 26 December 2026. **This report judges `89a1cd9`,** the last commit with code, the top of 6g (#131). It holds parts 1 to 5, part 7 and the fixes and docs of part 6
- **Two commits were tested:**
  - `a581aec`, the last commit of 6f: every run on the phone and on the emulators, and the first run of all tests from scratch.
  - `89a1cd9`: all tests from scratch again, the three APKs built again, and AC-73. "Why the device results hold" says why no device was used again.
- Tester: Claude (Opus 5.6), did not build the feature
- **Who ran what:**
  - The coordinating session ran Gradle and the Python tests on both commits, and built the three APKs on both. The tester counted the saved result files again.
  - The security tester planted files to try the architecture rules (AC-70 and AC-73). The tester read the results.
  - Another session ran the flows on the emulators. The tester checked the claims of its summary against the output files.
  - The tester did every step on the phone.
  - The tester used no Gradle. For this report no device was used any more.
- Devices: the vivo V2352A (Android 16, 12 GB), `emulator-5554` (`Pixel_10_Pro_XL`, Android 17, 4 GB, with the Gemma 4 E2B file) and `emulator-5556` (`Motif_No_Model`, Android 17, 4 GB, no model file)
- Evidence is in `evidence/part-6/`, which is git-ignored, so the links only open in a local checkout. The tester's own files for this report are in `evidence/part-6/tester/`

## Verdict

**Ready, at `89a1cd9`. All 73 criteria pass.** No criterion is FAIL, INCONCLUSIVE or NOT RUN. T-1 to T-20 and T-22 to T-26 pass. T-21 is the security test, which has its own report.

### Why the device results hold

The devices ran the app of `a581aec`. **The three APKs of `89a1cd9` have the same SHA-256 as the files that ran on the devices:** the debug build, the release build and its test copy. The tester compared them ([same-app-89a1cd9.txt](evidence/part-6/tester/same-app-89a1cd9.txt)).

- Between the two commits only three test files of `:architecture-tests` and three documents changed. No file of the app, no Gradle file, no picture and no flow did.
- So it is the same app, and no flow and no step on the phone was run again.
- **Limit:** for the debug build Gradle found nothing to do and kept the file it had. So its same SHA-256 shows that nothing it is built from changed, and is not a second build. For the release builds Gradle ran a few tasks and took others from its cache.

### Results that rest on a decision

Six criteria pass with a decision of the developer, and not by their text alone:

| AC | What is different from the text | The decision |
|---|---|---|
| AC-39 | Gemma 4 E4B wrote a color in another notation in 2 of 10 recipes | Decision 14: this is not "wrong text". "Keep E4B, no mark" |
| AC-41 | Stop and Continue ran on the download of Qwen3 0.6B, not on the one of Gemma 4 E2B | "On Qwen3 0.6B" |
| AC-45 | The release build has no way to the test screen. A copy of it with one changed line ran the benchmark | Decision 29: "Test copy" |
| AC-49 | Android stopped downloads with the screen off, and they went on | "Met, keep as built" (part 4) |
| AC-62 | SmolLM2 360M has no run on the vivo | "Remove it" (part 7) |
| AC-63 | SmolLM2 360M left the list, and Qwen3 0.6B stayed with odd words | "Remove it" and "Keep it, not garbled" (part 7) |

Three things to know:

- **Known gap: a load that Android freezes.** When the app was left one second into the load of Gemma 4 E4B, the vivo froze the app. The model was loaded and closed only when the app was opened again. The developer decided: "Known gap, note it". See "Problems found".
- **The docs of step 17 are written.** The tester read them before they were committed, and they agree with this report. They are committed together with this report, in pull request 6h. See "The docs of step 17".
- **14 criteria rest partly or fully on an earlier report.** Each says which one, and why it still holds.

## Differences from the plan

| What the plan said | What happened | The developer |
|---|---|---|
| Stop and Continue at half of Gemma 4 E2B | The phone locked itself, and the file was complete before the unlock. The check ran on Qwen3 0.6B, stopped at 41% | "On Qwen3 0.6B" (answer 11) |
| The screen is turned off for the downloads | It was off for Gemma 4 E2B only, from 17 seconds after the tap until the file was complete, apart from a few seconds when the tester woke the phone. After that the screen stayed on. **The phone was on USB power, so it was not in deep idle** | "Unlocked, keep screen on" (answer 10) |
| The tester answers what Android asks | The notification question of block A was answered by the developer | "Yes, I tapped Allow" (answer 12) |
| The benchmark in airplane mode | This phone keeps Wi-Fi on in airplane mode. The first run had a network that the app did not use. The run was repeated with Wi-Fi off too, so with no network | "Repeat, tester switches Wi-Fi" (answer 13) |
| "Model closed" follows when the app is left during a load | It followed only after the app was opened again | "Known gap, note it" (answer 14) |
| The start command after the process ended, on the emulator | `monkey` stopped before it started the app. One retry with `--pct-syskeys 0` worked | Not asked. Only the command changed |

The developer started the two blocks on the phone with "Ready, start now" (answer 9) and "Ready, start it" (answer 15). All answers are in [plan-part-6.md](plan-part-6.md).

## The numbers of the phone

All on the vivo V2352A, on USB power.

### Benchmark

| Run | Build | Backend | Load | Valid | Retries | Repairs | Slowest | Middle | Tokens a second |
|---|---|---|---|---|---|---|---|---|---|
| Qwen3 0.6B, run 1 | Debug | GPU | 4.9 s | 10 of 10 | 0 | 9 | 2.5 s | 1.8 s | 51.0 |
| Qwen3 0.6B, run 2 | Debug | GPU | 2.7 s | 10 of 10 | 0 | 9 | 2.5 s | 1.8 s | 51.1 |
| Gemma 4 E2B, airplane mode, Wi-Fi still on | Debug | GPU | 12.4 s | 10 of 10 | 0 | 2 | 5.3 s | 4.0 s | 20.7 |
| **Gemma 4 E2B, airplane mode, no network** | Debug | GPU | 4.1 s | 10 of 10 | 0 | 2 | 4.1 s | 3.3 s | 25.8 |
| **Gemma 4 E2B, with R8** | Test copy of the release build | GPU | 11.1 s | 10 of 10 | 0 | 2 | 5.0 s | 4.0 s | 20.7 |

- `check_runs.py` passes the three runs of Gemma 4 E2B, for speed and for text ([with Wi-Fi](evidence/part-6/vivo/block-a/check-runs.txt), [no network](evidence/part-6/vivo/block-a/offline/check-runs.txt), [with R8](evidence/part-6/vivo/block-b/check-runs.txt)).
- For Qwen3 0.6B it passes speed and fails text, because 9 repairs are more than 2 ([check-runs-qwen.txt](evidence/part-6/tester/check-runs-qwen.txt)). Part 7 had the same 9 repairs. No criterion asks for this rule with Qwen3 0.6B.
- The app received and sent 0 bytes in each of the three runs of Gemma 4 E2B.
- Why the run without a network was faster is not known.

### Downloads over Wi-Fi

| Download | Build | Tap to complete | Size in bytes | SHA-256 | Screen |
|---|---|---|---|---|---|
| Gemma 4 E2B | Debug | About 3 min 30 s | 2,481,831,936 | Same as the list | Off from 17 s after the tap |
| Qwen3 0.6B, with Stop and Continue | Debug | 50 s, with 20 s between Stop and Continue | 343,490,560 | Same as the list | On |
| Qwen3 0.6B | Release | At most 47 s, with the notification question of Android in it | 343,490,560 | Same as the list | On |

The app received 2,574,929,466 bytes for Gemma 4 E2B and 356,390,010 bytes for Qwen3 0.6B in the release build. This is 3.8% more than the size of each file.

### Engine and memory

| Run of Gemma 4 E2B | Result saved | `Model closed` | Time between | Memory of the app (PSS) |
|---|---|---|---|---|
| Airplane mode, Wi-Fi still on | 01:00:18.789 | 01:01:19.170 | 60.4 s | 1,035,176 kB before, 415,583 kB after |
| No network | 01:07:37.322 | 01:08:37.669 | 60.3 s | Not measured |
| With R8 | 01:16:50.715 | 01:17:51.030 | 60.3 s | Not measured |

## Criteria

The column "How" says where the proof comes from:

- **New:** checked for the first time, or again on a device, in this test.
- **Ran again:** the tests behind it ran again on `a581aec` and once more on `89a1cd9`, and all passed. [test-names-89a1cd9.txt](evidence/part-6/tester/test-names-89a1cd9.txt) lists all 877 tests.
- **Carried over:** at least one part of the proof is a run of an earlier report. The letter is the rule of the plan: **(a)** pictures did not change, **(b)** the source files did not change since that report, **(c)** they changed, and the row says why this can't touch the criterion. The proof for (b) and (c) is [carry-over.txt](evidence/part-6/tester/carry-over.txt), up to `a581aec`. After it no file of the app changed.

### The list and the pick

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-1 | **PASS** | Ran again | `ModelCatalogTest` pins every value of the list. The tester also compared the values with section 11 of `docs/motif.md` ([docs-check.txt](evidence/part-6/tester/docs-check.txt)) | Which model has the mark is now AC-64 |
| AC-2 | **PASS** | Ran again | `ModelRulesTest`. A new search finds no model name, file, size or `MODEL_FILE_NAME` in production code outside `models.json` ([names-search.txt](evidence/part-6/tester/names-search.txt)) | The rule does not look for sizes. The search does |
| AC-3 | **PASS** | Ran again | `HuggingFaceModelRepositoryTest`: the only ready model is picked. On the vivo, Gemma 4 E2B was "In use" after its download | |
| AC-4 | **PASS** | Ran again | `HuggingFaceModelRepositoryTest`: a model that is not ready cannot be picked | |
| AC-5 | **PASS** | Ran again | `ModelChoiceStoreTest` and `HuggingFaceModelRepositoryTest`. On the vivo, see AC-42 | |
| AC-6 | **PASS** | Ran again | `HuggingFaceModelRepositoryDownloadTest` and `HuggingFaceModelRepositoryTest`. On the vivo, Gemma 4 E2B was picked after Qwen3 0.6B was deleted | No model left: tests only |
| AC-7 | **PASS** | Ran again | `PickModelTest`: a pick during a reply closes the engine after the reply, and the next request loads the new model. `ModelSessionTest`: close, then load | Fake engine only. On the vivo no pick was changed while a model was loaded |
| AC-48 | **PASS** | Ran again | `ModelFilesTest`: the exact size is ready, one byte less is not. On the vivo, the pushed files of Gemma 4 E2B and E4B showed as ready, and both were loaded | |

### The download

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-8 | **PASS** | Ran again, new on the vivo | `NetworkRulesTest`: only `ModelTransfer` names a network library. Its address is `https://huggingface.co`. On the vivo the connections of the app went to addresses of `huggingface.co` and `us.aws.cdn.hf.co` ([hosts.txt](evidence/part-6/vivo/block-a/hosts.txt)), and three runs moved 0 bytes | No test pins the address. The connections were read at single moments. What the rule does not see is under AC-73 |
| AC-9 | **PASS** | New | The release APK has the four permissions, and four more that come from the libraries: `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED` and the app's own receiver permission ([apk-permissions.txt](evidence/part-6/tester/apk-permissions.txt)). `security-report-part-3.md` lists the same eight | |
| AC-10 | **PASS** | Ran again | `HuggingFaceModelRepositoryDownloadTest`, `DownloadSpaceTest`, `ModelCardStatesTest` | Tests only |
| AC-11 | **PASS** | Ran again | `AiModelsViewModelTest` and `ModelQuestionsTest`: the question, its Cancel and its confirmation. Part 4 saw it on the emulator | |
| AC-12 | **PASS** | Ran again, new on the vivo | `DownloadJobsTest`: a second start keeps the one job. On the vivo the card showed the bytes and a bar | |
| AC-13 | **PASS** | **Carried over** from part 4 (b) | Part 4 cut Wi-Fi with mobile data on: "Waiting for Wi-Fi", no new byte, then the download went on. No file of the download changed since `4c70dc1`. `DownloadJobsTest` ran again | |
| AC-14 | **PASS** | Ran again, new on the vivo | `DownloadNotificationTest`: the saved part and a Stop button. On the vivo Gemma 4 E2B went on with the screen off until it was complete | The notification was not looked at on the vivo in this test |
| AC-15 | **PASS** | Ran again, new on the vivo | `NotificationQuestionTest`: it asks, and a download goes on when the answer is no. On the vivo Android asked in both builds | "Allow" was tapped both times. "Don't allow" was last seen on a device in part 4 |
| AC-16 | **PASS** | Ran again | `ModelDownloadWorkerTest`: a refused notification does not stop the download | Tests only, as planned |
| AC-17 | **PASS** | Ran again | `ModelTransferTest`: the missing bytes are asked for and added, and a server that ignores the range replaces the file | |
| AC-18 | **PASS** | Ran again | `ModelTransferTest` and `ModelDownloadWorkerTest`: a cut keeps the bytes and tries again, and the tenth run without progress ends the job | |
| AC-19 | **PASS** | Ran again, new on the vivo | `ModelFileCheckTest`, `ModelDownloadWorkerTest`. Three real downloads ended with the size and the SHA-256 of the list | |
| AC-20 | **PASS** | Ran again | `ModelDownloadWorkerTest`: a file with another SHA-256 is deleted. `ModelCardStatesTest`: the text and Retry | Tests only |
| AC-21 | **PASS** | Ran again | `ModelTransferTest` for 401 and 403, `ModelDownloadWorkerTest`, `ModelCardStatesTest` | Tests only |
| AC-22 | **PASS** | Ran again | `AiModelsViewModelTest`, `AiModelsScreenTest` | |
| AC-23 | **PASS** | Ran again, new on the vivo | `HuggingFaceModelRepositoryDownloadTest`. On the vivo the file stood still at 141,932,663 bytes after Stop, and the card offered Continue and Delete | |
| AC-24 | **PASS** | Ran again, new on the vivo | `DeleteModelTest`, `AiModelsViewModelTest`. On the vivo a loaded Qwen3 0.6B was deleted: `Model closed` at 00:52:30.926, the file gone at 00:52:31.007. **This is the first time with a real engine** | |
| AC-25 | **PASS** | **Carried over** from part 4 (b, c) | Part 4 opened the app after a force stop during a download, and the card showed the true state. The download files did not change. (c) `HuggingFaceModelRepository.kt` got three lines that only set the mark "Recommended". Its tests ran again | |
| AC-50 | **PASS** | **Carried over** from part 4 (b, c) | 304,141,716 bytes just before the force stop, and never fewer after it. The same files and the same reason as AC-25 | |
| AC-49 | **PASS**, by a decision | **Carried over** from part 4 (b) | The three downloads of part 4. The developer: "Met, keep as built". No file of the download changed. The new download with the screen off was not stopped by Android | The new one was on USB power |
| AC-58 | **PASS** | Ran again | `ModelDownloadWorkerTest` and `RunHistoryStoreTest`: the limit of 3 times the size, stopped runs, a new job at 0 | Tests only |
| AC-59 | **PASS** | Ran again | `ModelTransferTest` and `ModelTransferOnAndroidTest`: `Transfer-Encoding`, a stop, and the limit for the start of a reply | Tests only |

### Choose a model

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-51 | **PASS** | Ran again, new on the vivo | `MainViewModelTest`, and `choose-model.yaml` in both builds. On the vivo it was the first screen of two new installs | That Feed never shows for a moment is from the test, not from a video |
| AC-52 | **PASS** | Ran again, new on the vivo | `ChooseModelScreenTest`: a card for every model, none in use. On the vivo there was no `models/` folder before the tap | |
| AC-53 | **PASS** | Ran again | `choose-model.yaml` in both builds: "Not now" opens Feed, and Feed is first after a restart | Back from Feed: `NavigatorTest` only |
| AC-54 | **PASS** | **Carried over** from part 4 (b, c) | Part 4 tapped "Open Motif" and the file kept growing behind Feed. The screen and the download did not change. (c) The two changed files of the settings module only set the order of the cards and the mark. `ChooseModelViewModelTest` and `DownloadModelTest` ran again. On the vivo the button read "Open Motif" after the tap | |
| AC-55 | **PASS** | Ran again, new on the vivo | `MainViewModelTest`, `IsModelChoicePendingTest`. The vivo opened on Feed with two ready models | |
| AC-56 | **PASS** | Ran again | The pictures of `ChooseModelSizesScreenshotTest` and `ChooseModelScreenScreenshotTest` match. `ChooseModelScreenTest`: touch size, heading, and the button | Five cards are pictured at 412 dp only |
| AC-57 | **PASS** | New. One half **carried over** from part 4 (b) | All nine flows passed with the debug build, and seven passed with the release build and no model. In the 12 runs that can answer "Choose a model", it did not show, so that step was skipped. Part 4 saw `smoke` answer it. `smoke.yaml` and the shared step did not change | |

### The screens

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-26 | **PASS** | Ran again | `appearance.yaml` and `ai-models.yaml` in both builds, `SettingsScreenTest` | |
| AC-27 | **PASS** | Ran again, new on the vivo | `ModelCardTest`, `ModelTextsTest`. On the vivo the picked card says "In use" | No model has "Slow on this phone", so it was only seen with test data |
| AC-28 | **PASS** | Ran again | `ModelCardStatesScreenshotTest`: the 6 pictures match | |
| AC-29 | **PASS** | Ran again | `AiModelsSizesScreenshotTest` (16) and `SettingsScreenScreenshotTest` (4): every picture matches | |
| AC-30 | **PASS** | Ran again | `AiModelsAccessibilityTest`, `ModelQuestionsTest`, `ModelCardStatesTest`, `SettingsScreenTest` | TalkBack was not used |
| AC-31 | **PASS** | **Carried over** from part 4 (b, c) | Part 4 compared the code with `design.md`, which did not change. (c) `ModelCard.kt` changed in one place: the mark is read from another class, with the same text resource and the same theme color | |

### The engine

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-32 | **PASS** | Ran again, new on the emulator | `ModelSessionTest`, and `engine-reuse.yaml`: the second run finds the model loaded | |
| AC-33 | **PASS** | Ran again | `ModelSessionTest` with virtual time: closed 60 seconds after a reply, and not before. For the vivo see AC-44 | |
| AC-34 | **PASS** | **Carried over** from part 5 (b, c) | Part 5 closed a loaded engine 0.17 s after the Home key. `MainActivity`, `MainViewModel` and `ModelSession` did not change. (c) `LiteRtModelEngine` now forgets the engine first and catches an exception. It still closes the engine at the same call. `MainViewModelTest` ran again, also with a reply in progress | Home during a reply was not tried with a real engine. When Android freezes the app, the close can wait: see "Problems found" |
| AC-35 | **PASS** | Ran again | `ModelSessionTest`, `GenerateRecipeTest`, `RunModelBenchmarkTest` | Tests only |
| AC-36 | **PASS** | Ran again, new on the vivo | `BenchmarkScreenTest`, `RunModelBenchmarkTest`. On the vivo the test screen and the result file named Qwen3 0.6B, then Gemma 4 E2B | |
| AC-37 | **PASS** | Ran again | `ModelRulesTest`: no file names the old folder. The new search finds nothing | |

### Gemma 4 E4B

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-38 | **PASS** | **Carried over** from part 2 (c) | The six measurements are in `test-report-part-2.md`. (c) The prompt, the 10 requests and the entry of E4B did not change. The criterion asks for the numbers, and later code can't change a number that was measured | |
| AC-39 | **PASS**, by a decision | **Carried over** from part 2 (c) | Decision 14. (c) Later parts added three models below E4B, and its own entry is the same. `ModelCatalogTest` ran again: every model but E4B may be recommended | |

### Smaller models (part 7)

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-61 | **PASS** | **Carried over** from part 7 (b) | Part 7 checked the four files on the computer. `models.json` did not change since. `ModelCatalogTest` ran again | |
| AC-62 | **PASS**, by a decision | **Carried over** from part 7 (c) | The 11 saved runs of part 7. (c) Since then the app changed only in how it closes an engine, how it deletes a model, and one keep rule. None of them touches a reply | SmolLM2 360M was not run on the vivo |
| AC-63 | **PASS**, by a decision | **Carried over** from part 7 (b, c) | The list did not change, and the same reason as AC-62 | |
| AC-64 | **PASS** | Ran again, new on the vivo | `RecommendedModelTest` and `HuggingFaceModelRepositoryTest`. **On the vivo with 12 GB, only Gemma 4 E2B has the mark, on both screens.** Part 7 had not seen this | A phone with 8 GB: tests only |
| AC-65 | **PASS** | Ran again, new on the vivo | `ModelCatalogTest`, `AiModelsViewModelTest`. The vivo shows the order of the list. The emulator with 4 GB shows Qwen2.5 1.5B first ([restore-after-small.png](evidence/part-6/emulators/restore-after-small.png)) | |
| AC-66 | **PASS** | **Carried over** from part 7 (b, c) | The real download of Qwen2.5 1.5B on the emulator with 4 GB. The download and the list did not change, and the same reason as AC-62 | |
| AC-67 | **PASS** | Ran again | `ai-models.yaml` and `choose-model.yaml` in both builds, `AiModelsScreenTest`, `ChooseModelScreenTest`, and all pictures | |
| AC-68 | **PASS** | New | `ModelRulesTest` and the search of AC-2. In `docs/motif.md`, section 1 says "a list of five: two Gemma 4 models and three smaller Qwen models", 7.3 has the table of the five, and section 11 has the measured values. The tester compared the values of the three Qwen models with `test-report-part-7.md`: the same | Sections 1 and 7.3 point to section 11 for the speed |

### Fixes before the final test (part 6)

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-69 | **PASS** | New | `mapping.txt` maps all seven nav keys to their own names ([mapping-release.txt](evidence/part-6/end-of-part/mapping-release.txt)). [Before the fix](evidence/part-6/6a/mapping-nav-keys-before.txt) R8 renamed all seven. In the release build on the emulator, Android ended the process (11342), the app was opened again (11634), and "AI models" showed again | Tried with one screen, on the emulator |
| AC-70 | **PASS** | New | `NetworkRulesTest`, two new tests: the pattern finds both imports, and no file of today has one. For a planted file the proof is a run of the security tester on `a581aec`: the rule failed and named the file ([probe-6b-table.txt](evidence/part-6/security/probe-6b-table.txt)) | Unusual ways to write the import pass the rule, see the same file. Since 6g it reads more files: see AC-73 |
| AC-71 | **PASS** | New | `EngineCloseTest`, three tests, and the review of T-5. On the emulator, where the GPU can't start, the test screen now shows the error of the library and not "Engine is not initialized" | No device made the real library throw in a close. `LiteRtModelEngine` has no saved test of its own |
| AC-72 | **PASS** | New | `DeleteModelTest`: a delete that waits goes on when its caller is cancelled. [It failed before the fix](evidence/part-6/6d/fail-first.txt): the events ended after the reply, with no close and no delete | Not tried on a device |
| AC-73 | **PASS** | New, at `89a1cd9` | `NetworkRulesTest`: Java files, `src/debug` and `src/release` count as production code, and test folders do not (T-22). A folder named `docs` is skipped only at the top of the project (T-25). No file of today breaks a rule. **For planted files the proof is a run of the security tester, not of this tester:** the four files of T-23 and the two files of a planted module `:domain:docs` (T-26) failed the rules and were named ([round-3/result-A.txt](evidence/part-6/security/round-3/result-A.txt), [round-4/result-A.txt](evidence/part-6/security/round-4/result-A.txt)) | Left out on purpose: a module `docs` at the top of the project, build outputs and folders of tools. Also not seen: a service asked for by a string, reflection, an address built without the text `java.net`, and classes that the rule does not name |

### The milestone on the phone

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-40 | **PASS** | New | New install with no `models/` folder, "Choose your AI model" first, Download on Gemma 4 E2B, screen off after 17 s. The file has the size and the [SHA-256](evidence/part-6/vivo/block-a/e2b-sha256.txt) of the list, and the card says "In use" | On USB power |
| AC-41 | **PASS**, by a decision | New | Qwen3 0.6B: Stop at 141,932,663 bytes (41%), Continue, complete with the right [SHA-256](evidence/part-6/vivo/block-a/qwen-sha256.txt). The file was never smaller than at the stop ([sizes-qwen.txt](evidence/part-6/vivo/block-a/sizes-qwen.txt)) | Not on the download of AC-40 |
| AC-42 | **PASS** | New | With two ready models Qwen3 0.6B was picked. The next run names it ([qwen-run-1.json](evidence/part-6/vivo/block-a/results/qwen-run-1.json)). It was still "In use" after a force stop and a start | |
| AC-43 | **PASS** | New | Airplane mode on, Wi-Fi off, no network before and after the run ([network.txt](evidence/part-6/vivo/block-a/offline/network.txt)): 10 of 10 valid, slowest 4.1 s | |
| AC-44 | **PASS** | New | `Model closed: Gemma 4 E2B` 60.4 s after the run ([log](evidence/part-6/vivo/block-a/log-gemma-run-debug.txt)). The memory went from 1,035,176 to 415,583 kB ([loaded](evidence/part-6/vivo/block-a/meminfo-loaded.txt), [closed](evidence/part-6/vivo/block-a/meminfo-closed.txt)) | |
| AC-45 | **PASS**, by a decision | New | Release build on the vivo: "Choose a model", a real download of Qwen3 0.6B, "AI models" with "In use". Test copy: the benchmark on the GPU, 10 of 10 valid, slowest 5.0 s. The copy differs from the release build in one line ([test-copy.diff](evidence/part-6/apk/test-copy.diff)) | The release build itself never ran the engine |

### The project

| AC | Result | How | The proof | Limits |
|---|---|---|---|---|
| AC-46 | **PASS** | New | `./gradlew check` passed at the end of 6a to 6g, and from scratch on `a581aec`, `cf3b3c8` and `89a1cd9`. Over the whole milestone `settings.gradle.kts` did not change, and only the dump of `:feature:settings:api` did, by the new nav keys. Part 6 changes no dump, library version or manifest | For the earlier parts the proof is their reports |
| AC-47 | **PASS** | New | See T-8, and "The docs of step 17" | The tester read the changes of step 17 before they were committed. They are committed together with this report |
| AC-60 | **PASS** | Ran again | `MainActivityTest`: an object in the start intent is never read | Not sent on a device |

**Count:** 73 PASS. 14 were due to be tested new in this part: AC-40 to AC-47 and AC-68 to AC-73. Of the other 59, 45 rest on tests that ran again or on new device runs, and 14 are carried over: AC-38 and AC-39 from part 2, AC-13, AC-25, AC-31, AC-49, AC-50, AC-54 and AC-57 from part 4, AC-34 from part 5, and AC-61, AC-62, AC-63 and AC-66 from part 7.

## Test cases

| ID | Result | Shown by |
|---|---|---|
| T-1 | PASS | AC-69. The tester read the seven lines in the mapping of the release build and in the one of the test copy |
| T-2 | PASS | `NetworkRulesTest`: "a wildcard import of these packages is found, and an import of one class is not" |
| T-3 | PASS | `NetworkRulesTest`: "no file imports a whole package that holds another way to download" |
| T-4 | PASS | `EngineCloseTest`: "a close that works returns null", "a close that throws returns its exception", "a cancelled close is thrown on" |
| T-5 | PASS | Read in the code. See "The review of the engine" |
| T-6 | PASS | `DeleteModelTest`: "a delete that waits for a reply goes on when its caller is cancelled". Failed before the fix, 1 of 113 tests |
| T-7 | PASS | `6a/check.txt` to `6f/check.txt`: six times `BUILD SUCCESSFUL` |
| T-8 | PASS | See "The review of the docs" |
| T-9 | PASS | See "Test runs" |
| T-10 | PASS | Nine flows with the debug build. See "Flows" |
| T-11 | PASS | Seven flows with the release build, and the screen that came back |
| T-12 | PASS | AC-40 |
| T-13 | PASS, on Qwen3 0.6B | AC-41 |
| T-14 | PASS | AC-42 |
| T-15 | PASS | AC-43. The first run, with Wi-Fi still on, passed too |
| T-16 | PASS | AC-44 |
| T-17 | PASS | AC-45. The mark is on Gemma 4 E2B only, and Feed has no "Model benchmark" ([feed-button.txt](evidence/part-6/vivo/block-b/feed-button.txt)) |
| T-18 | PASS | AC-45. The log has `Model loaded` and `Model closed` |
| T-19 | PASS, with a known gap | See "The points of the security reports" |
| T-20 | PASS | The table above: 73 rows |
| T-21 | No result here | The security test, by another tester: `security-report.md` |
| T-22 | PASS | `NetworkRulesTest`: "Kotlin and Java files of every source folder that is not a test folder are read". The three rules pass on the project, and `ModelTransfer.kt` is still the only file that names a network library |
| T-23 | PASS, run by the security tester | At `cf3b3c8`: two Java files, one Kotlin file in `src/debug` and one in `src/release`. Each failed a rule and was named |
| T-24 | PASS, twice | On `cf3b3c8` and on `89a1cd9`. See "Test runs" and "Why the device results hold" |
| T-25 | PASS | `NetworkRulesTest`: "a folder named docs is skipped only at the top of the project". [It failed before the fix](evidence/part-6/6g/fail-first.txt), 1 of 6 tests |
| T-26 | PASS, run by the security tester | At `89a1cd9`: the network rule named both files of the planted module, and the model rule named the one with a model name. At `cf3b3c8` all rules had passed with such a module |

### The review of the engine (T-5)

Read in `LiteRtModelEngine.kt` and `EngineClose.kt`:

- `closeEngine` sets the engine to null first and closes it after that. So a failed close is not tried twice, and the next request loads again.
- Both closes go through `closeAndCatch`: the one in `closeEngine` and the one after a failed start.
- The log line of a failed close has the name of the model and the class of the exception. It has no message.
- `startEngine` throws the first error again, not the error of the close.
- A `CancellationException` and an `Error`, such as an `OutOfMemoryError`, still pass through, as the plan says.

### The review of the docs (T-8)

Read at `a581aec`. These files are the same at `89a1cd9`:

- `docs/project-overview.md` describes the list, the files, the download, the engine's lifetime and the two screens. It names all 21 modules.
- `docs/motif.md` section 4.1 says that onboarding ends with "Choose a model". 7.1 has the same functions as `ModelEngine.kt` and `ModelSession.kt`. 7.2 has the two keep rules. Section 11 has the right repository, revision, file, size and SHA-256 for all five models.
- `.claude/rules/conventions.md` has the command of each of the nine flows and four rules about models and the network. The engine's lifetime itself is in the other two files.
- **Names:** every class and file name of the overview and of the conventions is in the code, apart from placeholders, names of later milestones and one exception class of Maestro.
- **Searches:** `/data/local/tmp` is only in row 3g, which says that it is no longer read. "always E2B", "Turn on AI designs", `isRecommended` and "both models" are gone from the brief.

### The points of the security reports (T-19)

| Point | What the vivo showed |
|---|---|
| Text in the log | No hit for the 10 requests or for parts of the replies, in the logs of the debug build ([block A](evidence/part-6/vivo/block-a/search-in-logs.txt), [no network](evidence/part-6/vivo/block-a/offline/search-in-logs.txt)) and of the test copy ([block B](evidence/part-6/vivo/block-b/search-in-logs.txt)) |
| Delete of a loaded model | `Model closed` first, the file gone 0.08 s later. Two cache files before, none after |
| A tap during the load of Gemma 4 E4B | The screen stood still for 4.5 s. Android did not show "not responding" |
| The app is left during that load | Android froze the app. See "Problems found" |

## Test runs

| Check | `a581aec` | `89a1cd9` |
|---|---|---|
| `./gradlew check --rerun-tasks` | Passed in 53 s. All 640 tasks ran ([output](evidence/part-6/end-of-part/check-rerun-tasks.txt)) | Passed in 61 s. All 640 tasks ran ([output](evidence/part-6/end-of-part-3/check-rerun-tasks.txt)) |
| Unit, screenshot and architecture tests in it | 875 passed, 0 failed, 0 errors, 0 skipped | **877 passed**, 0 failed, 0 errors, 0 skipped, in 120 files of 15 modules, from 01:41:46 to 01:42:38 |
| `./gradlew verifyRoborazziDebug` | Passed. 161 pictures, 161 unchanged | Passed. **161 pictures**, 161 unchanged: settings 58, detail 45, feed 22, render 18, designsystem 12, benchmark 6 |
| `./gradlew assembleRelease` and `assembleDebug` | Passed ([SHA-256](evidence/part-6/apk/sha256.txt)) | Passed, with the same three SHA-256 ([apk-sha256.txt](evidence/part-6/end-of-part-3/apk-sha256.txt)) |
| Tests of the Python scripts | 36 passed | **36 passed** |

- **Between them,** the same checks passed on `cf3b3c8`, the first commit of the fix, with 876 tests.
- The tester counted all three runs again from their result files ([recount-89a1cd9.txt](evidence/part-6/tester/recount-89a1cd9.txt), [roborazzi-89a1cd9.txt](evidence/part-6/tester/roborazzi-89a1cd9.txt)).
- **The working folder was not clean** in the run on `89a1cd9`. It held the docs of step 17 (`parts.md`, `docs/motif.md`, `docs/project-overview.md`) as uncommitted changes, and the two reports as new files. No code was changed.

| Module | Part 7 (`4ae3b16`) | `a581aec` | `89a1cd9` | New |
|---|---|---|---|---|
| `:feature:settings:impl` | 184 | 184 | 184 | |
| `:feature:detail:impl` | 152 | 152 | 152 | |
| `:data:generation` | 141 | 144 | 144 | 3 in `EngineCloseTest` |
| `:domain:generation` | 112 | 113 | 113 | 1 in `DeleteModelTest` |
| `:domain:design` | 47 | 47 | 47 | |
| `:core:render` | 47 | 47 | 47 | |
| `:feature:feed:impl` | 41 | 41 | 41 | |
| `:feature:benchmark:impl` | 35 | 35 | 35 | |
| `:core:designsystem` | 33 | 33 | 33 | |
| `:architecture-tests` | 28 | 30 | 32 | 4 in `NetworkRulesTest` |
| `:data:design` | 23 | 23 | 23 | |
| `:app` | 11 | 11 | 11 | |
| `:data:settings` | 8 | 8 | 8 | |
| `:core:navigation` | 5 | 5 | 5 | |
| `:domain:settings` | 2 | 2 | 2 | |
| **Together** | **869** | **875** | **877** | **8** |

The number of pictures (161), of Python tests (36) and of flows (9) is the same as in part 7. No picture and no flow changed.

## Flows

Each flow ran once, with the app of `a581aec`, and passed on the first run, from 00:40 to 00:56.

| Flow | Debug build | Release build, `emulator-5556` |
|---|---|---|
| `choose-model.yaml` | Passed on `emulator-5556` | Passed |
| `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `appearance.yaml`, `ai-models.yaml` | Passed on `emulator-5554` | Passed |
| `blur.yaml` | Passed on `emulator-5554` | Passed. The tester looked at the pictures of both builds: the circle has a soft edge behind the panel with 24 dp, and a sharp one with 0 dp |
| `engine-reuse.yaml` | Passed. The second run: PASS, 10 of 10 valid, slowest 3.5 s, on the CPU | Not run, it needs the test screen |
| `model-benchmark.yaml` | Passed. See the note below | Not run, it needs the test screen |

- **`model-benchmark.yaml` accepts "PASS" and "FAIL" on the screen.** So its result only says that a run ended and was saved. The verdict of that run was not saved. The benchmark itself is proven by the run of `engine-reuse.yaml` and by the vivo.
- The model file on `emulator-5554` has the same size before and after, and the developer's picks are back.

## Problems found

None of these fails a criterion.

1. **Android freezes a load when the app is left (known gap).** On the vivo, Run was tapped for Gemma 4 E4B at 00:56:27, and Home about 2 seconds later, one second into the load. Android froze the process. For about 100 seconds the app kept about 392 MB, with no `Model loaded` and no `Model closed`. The app was opened at 00:58:10.6, the model was loaded at 00:58:13.0 and closed 0.7 s later. The order is right, but it waits until the app runs again. The developer: "Known gap, note it" ([e4b-leave-during-load.txt](evidence/part-6/vivo/block-a/e4b-leave-during-load.txt)).
2. **The screen stands still for 4.5 s while Gemma 4 E4B loads.** Part 2 measured the same.
3. **An open "AI models" screen does not show a file that is pushed with `adb`.** It shows after the screen is opened again. This is for development only.
4. **Small faults in the evidence:** the summary of the emulator session says that the log after the process ended has no error line. It has one, a harmless line of Android's graphics code about a color format. And `check` of 6f counts 631 tasks, where the others count 640. The reason is not known. The run from scratch on the same commit ran all 640.
5. **A fault of the first version of 6g, fixed.** The shared walk skipped every folder named `docs`, so a module in such a folder was not read. Round 3 of the security test found it. `89a1cd9` closes it inside decision 30 ("Fix the network rule now"). The developer was told, not asked. The project never had such a module.

### The docs of step 17

The first version of this report listed sentences that this test had made old. The tester read the uncommitted changes of `docs/project-overview.md`, `docs/motif.md` and `parts.md`:

| Listed | State |
|---|---|
| The 497 tests and the table of Milestone 2 | Corrected: 877 tests, 161 pictures. All 15 rows are those of this report |
| "Not shown on a device yet" | Corrected, point by point |
| "The GPU was not tried with R8." | Corrected. It says that a test copy ran it, and that the release build itself never ran the engine |
| The frozen load under "Known gaps" | Added |

**No sentence in these changes disagrees with this report.** Problem 3, the pushed file that shows only after "AI models" is opened again, is not in the docs. It is for development only.

## Not verified

- **Download:**
  - Deep idle, or on battery. The phone was on USB power.
  - The progress notification and its Stop button on the vivo. No picture of them was taken in this test.
  - Stop and Continue on Gemma 4 E2B on the vivo.
  - Why some downloads of parts 4 and 7 stood still for about a minute. In this test none did.
- **Engine:**
  - How long Android keeps a frozen load, and whether it ends the app when it needs the memory.
  - Home during a reply, and a turn of the screen during a load, with a real engine.
  - A new pick while a real model is loaded.
  - A real close that fails.
  - What happens when the engine never answers. A reply has no time limit, by decision.
- **Release build:**
  - Its cache folder. The build is not debuggable, so the folder can't be read.
  - The engine in the release build itself. Only the test copy ran it.
  - The memory of the app during the run with R8.
  - The way back after the process ended, on the vivo and for other screens than "AI models".
- **Phones:**
  - A real phone with 4 GB, and any phone with 8 GB. Speed was measured on one phone only.
  - The flows on the vivo.
- **Screens:** five model cards at other sizes than 412 dp and normal font size, and TalkBack.
- **The phone at the end:** the SHA-256 of the pushed files of Gemma 4 E2B and E4B. Only their size was checked. The app takes them by name and size.

## The phone after the test

The vivo has the debug build, with Gemma 4 E2B "In use" and Gemma 4 E4B "Ready". It opens on Feed. Airplane mode is off and Wi-Fi is on ([state-after.txt](evidence/part-6/vivo/block-b/state-after.txt)). The five model files that were on the phone before were deleted by the first uninstall, as approved.

## Questions for the developer

None. Two were answered after the device runs, on 26 December 2026:

- The three new notes of the security report: "Fix the network rule now" (decision 30). The other two stay notes.
- The old commits on GitHub that held the serial number of the phone: "Leave it" (decision 31).

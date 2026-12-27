# Milestone 5, part 3: the models on iOS, test report

- 28 December 2026, judged at `3506a2e` on `milestone-5/3k-part-3-reports`. The last commit of app code and tests is `0f6edcb`, and the last one that changes the build is `88c28eb`
- Tester: Claude (Opus), did not plan or build the part
- **Who ran what:** the tester ran everything below, apart from four things that were taken from saved outputs. See "What was run, and what was read"
- Devices: the simulator "Motif Part 3" with iOS 27.3, the emulator `Pixel_10_Pro_XL` with the debug build and the real model file, and the emulator `Motif_No_Model` with the release build. No phone
- Evidence is in `evidence/part-3/`, which is git-ignored. File names below are in its folder `final/`, unless they name another one

## Verdict

**Ready. AC-29, AC-30 and AC-32 pass, and Android is whole.**

- **AC-29, the download:** the six cases of the criterion pass on the computer and on the iOS simulator, with the same tests.
- **AC-30, the benchmark:** 10 of 10 recipes are valid with Gemma 4 E2B on the simulator, and no retry was needed. The times are in a saved file.
- **AC-32, "Recommended":** phones with 12, 8, 6, 4 and 3 GB get the same mark on iOS as on Android. One line that connects the parts is not held by a test (Problem 1).
- **Tests:** 1501 passed on the computer and 365 on the iOS simulator, 0 failed, 0 skipped. **Pictures:** 253 of 253 unchanged. **Flows:** 13 of 13 passed.
- **A real download** of 343 MB ran in the Android release build. The app checked and picked the model, and deleted it again. No recipe was made with it.
- **Test cases:** 27 of 27 pass.
- **Problems:** three, all low. **Documents:** three places to change. None of them changes the verdict.

## Criteria

### Completed by this part

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-29 | **PASS** | The tests read by the tester, and run on both platforms (`1-check/test-results/`): a new download, a resume, a server that ignores the range, a connection that ends early, a wrong SHA-256, and too little space. Each uses the real connection class of its platform against a real server on the Mac. The content of the file is compared, not only its size. A planted fault in the iOS connection was found, on iOS only (`8-faults/fault-a.txt`) | The server speaks plain HTTP/1.1. After a cut, iOS may drop bytes that had arrived. So the shared test only asks that the saved bytes are a right start of the file. Android also has the strict test |
| AC-30 | **PASS** | `EngineBenchmarkTest` with the real file: 10 of 10 valid, 0 retries, 2 of them repaired by code, which counts as valid on Android too. Slowest 3.3 s, median 2.9 s, load 3.0 s (`4-benchmark/output.txt`). The saved file has 10 rows (`4-benchmark/*.json`) | One run by the tester, and earlier ones by the builder. The simulator uses the processor of the Mac. **`./gradlew check` does not show this criterion:** without the model file the test only prints that it is skipped |
| AC-32 | **PASS** | The test with the real list gives Gemma 4 E2B, Gemma 4 E2B, Qwen2.5 1.5B, Qwen2.5 1.5B and no model, on both platforms. That is the table of `docs/motif.md` 7.3. With a planted fault in the rounding 4 tests fail on each platform (`8-faults/fault-b.txt`). The iOS app on the simulator recommends Gemma 4 E2B (`5-ios-app/app.png`) | The memory is given to the test as a number. That the iOS app asks the device for it is shown only by the picture (Problem 1) |

### Shown early, completed by a later part

| AC | So far | Proof | What is missing |
|---|---|---|---|
| AC-1 | **PASS for part 3** | `check --rerun-tasks`: 1150 of 1150 tasks ran, 1501 tests on the computer, no failure. 253 of 253 pictures unchanged in a run of `verifyRoborazziDebug`. The baselines are the files of the end of Milestone 4 | Part 8. See also the first row of "Documents" |
| AC-2 | **PASS for part 3** | 13 of 13 flows: eleven with the release build, two with the debug build | Part 8 |
| AC-6 | **PASS for part 3** | The release APK has 77,309,732 bytes, 48,260 more than after part 2. The limit is 85 MB | Part 8 |
| AC-9 | **Shown in part** | `:data:generation` compiles for Android, for the iPhone and for the simulator. The gap of the rule from part 2 is closed: a class in a file for one platform of the domain is found | Screens and ViewModels. Part 7 |
| AC-10 | **PASS for the domain and the model code** | The 220 domain tests have the same names on both platforms. So have 108 tests of `:data:generation` | The tests of the ViewModels. Part 7 |
| AC-11 | **PASS for the engine and the connection** | The rules read the iOS folders, Swift, the Xcode project and the build files, and pass. Each new rule has a test with a planted text. The builder also planted real files, and all were found (`3j/planted-faults.txt`) | The other rules, such as those for the Keychain. Rare ways to connect stay open (note 3 of the security report) |
| AC-27 | **PASS for the model files and DataStore** | `IosDeviceTest` reads the flag of the folders, also after a folder was deleted and made again. On the simulator the folders of the real app have it too (`5-ios-app/folders-after-start.txt`) | The database. Part 4 |
| AC-28 | **Shown in tests only** | `CoroutineDownloadJobsTest`: after the end of the app the download goes on from the saved byte, and a file with a wrong SHA-256 is never ready | The screen, and a download from the real server on iOS. Part 7. See Problem 2 for its words |

The security report says "Ready", with 8 notes, of which 1, 2, 5, 6 and 8 are fixed. It was read before this judgement.

## "Done when" of `parts.md`

| What | Result | Proof |
|---|---|---|
| The benchmark run in the simulator gives at least 8 valid recipes of 10 | **PASS** | 10 of 10. See AC-30 |
| The download tests pass on both platforms | **PASS** | See AC-29 |

## Android stays whole

- **Files:** since part 2 no file changed in `:app`, the feature `impl` modules, `:data:design`, `:data:settings`, `:core:database` and the modules that draw. No ABI dump and no baseline changed.
- **The tests of the Android download stay:** the 21 cases of `ModelDownloadWorkerTest` and the tests beside it have the same checks. Only the lines that build the objects changed, and one test was added.
- **The debug build** went over the old one on `Pixel_10_Pro_XL`. The model file has the same size and date as before, and the two DataStore files are the same byte for byte. The benchmark flow gave 10 of 10 valid recipes in each of its three saved results.
- **No crash** in the logs of the thirteen flows and of the download (`6-flows/crashes-5556.txt`, `7-download/log.txt`).

### One real download, in the release build

The developer had approved it. One tap on Download for Qwen3 0.6B on `Motif_No_Model`, over the Wi-Fi of the emulator.

| Step | What was seen |
|---|---|
| While it runs | The card counts from 0 MB to 0.3 GB and has a Stop button. The other cards can't be tapped. The notification says "Downloading Qwen3 0.6B" |
| The end | After 31 seconds the one job ended with success. The card is green and says **"In use"**, not "Ready" (Problem 2) |
| The size | The free space went down by 335,560 KB. The file of the list has 335,440 KB. A release build does not let the file be read, so its SHA-256 was not compared by hand. The app compares it before a model is ready |
| Delete | The app asks first, then the card says "Not installed". All space but 120 KB is free again |

Files: `7-download/card-while-downloading.txt`, `progress-1.png`, `in-use.png`, `delete-question.png`, `after-delete.png`.

## Test cases

All 27 cases of the plan pass. "Own" means that the tester ran it.

| ID | Result | Proof |
|---|---|---|
| T-1 to T-4 | PASS | Own: `ModelTransferTest`, 20 tests with the same names on both platforms |
| T-5, T-6 | PASS | Own: `DownloadRunTest`, 6 tests on both platforms |
| T-7 | PASS | Own: `HuggingFaceModelRepositoryDownloadTest` (no job starts) and `DownloadRunTest` (no request), on both |
| T-8, T-8b | PASS | Own: `CoroutineDownloadJobsTest`, 14 tests on the simulator. The builder showed with 13 planted faults that they notice (`3g/planted-faults.txt`) |
| T-9 | PASS | Own: `HuggingFaceModelRepositoryTest` and `PhoneMemoryTest`, on both |
| T-10 | PASS | Own: `IosDeviceTest`, 8 tests |
| T-11 | PASS | Own: see AC-30 |
| T-12 | PASS | Own, in the same run. The whole reply takes 16.2 s. After a cancel at 0.2, 0.5, 0.8 and 1 ms and at 4.1 s it ended within 1, 1, 282, 281 and 25 ms, and the next reply was right |
| T-13 | PASS | Own: `LiteRtModelEngineTest` |
| T-14 | PASS | Own: `GenerationDataModuleTest` on the simulator, 3 tests. For what it does not notice see Problem 1 |
| T-15 | PASS | Own: `scripts/run_ios.sh`, exit 0 in 21 s. The picture shows both sentences: "Its list has 5 AI models, and it recommends Gemma 4 E2B for this device." The app holds one copy of the engine library, and its SHA-256 is the pinned one (`5-ios-app/bundle.txt`) |
| T-16, T-17 | PASS | Own: `NetworkRulesTest`, 16 tests. Real planted files: `3j/planted-faults.txt` |
| T-18 | PASS | Own: `ModelRulesTest`, 17 tests. Planted files: the same |
| T-19 | PASS | Own: `IosProjectRulesTest`, 2 tests. Planted files: the same |
| T-20, T-21 | PASS | Own: `SharedCodeRulesTest`, 9 tests. Planted files: the same. Problem 1 of part 2 is closed |
| T-22 | PASS | Read, not run again. `3k/step-42-library-task.txt`: a wrong sum stops the build, and with the folder in place it needs no network. `security/s16-links-again.txt` shows the check again with the final code of the task |
| T-23 | PASS | Own: `check`, `verifyRoborazziDebug` and `checkKotlinAbi`. See "Android stays whole" |
| T-24 | PASS | Own: `ModelTransferOnIosTest`, 9 tests, with `DownloadRunTest` and `CoroutineDownloadJobsTest` |
| T-25, T-26 | PASS | Own: `DownloadRunTest` on both |

## Problems found

### Problem 1 (low): no test notices when the iOS app gets the wrong memory

- **Tried:** in `GenerationDataModule.ios.kt` the memory of the device was replaced by 0. Then no model is recommended on any iPhone. All 161 tests on the computer and 145 on the simulator still passed (`8-faults/fault-c.txt`).
- **Cause:** `GenerationDataModuleTest` compares only the names and values of the list, not the mark. The rule and the reading of the memory each have a test, but not the line that connects them.
- **Today it is right:** the iOS app shows "recommends Gemma 4 E2B".
- **What to do:** one more check in that test, that a model is recommended on the simulator. Part 7 is early enough, because the list is not on a screen before.

### Problem 2 (low): AC-28 asks for "Ready", and the app says "In use"

- **Seen on Android:** the first downloaded model is picked at once. A picked model shows "In use", and only another ready model shows "Ready" (`ModelTexts.kt`). The app works as it was built.
- **What to do:** write in AC-28 "says 'In use', or 'Ready' when another model is picked", before part 7 is judged by it.

### Problem 3 (low): a wrong file content gives a failure without a reason

- **Seen with the first planted fault:** the test failed, as it should. But its message was longer than 1 MB, because it holds the bytes of both files. Gradle threw it away and wrote "too long teamcity service message" instead.
- **What to do:** let the tests compare the bytes with a yes-or-no check, when somebody works on them.

## What was run, and what was read

| Run by the tester | Result | Files |
|---|---|---|
| `./gradlew check --rerun-tasks` | `BUILD SUCCESSFUL in 1m 50s`, 1150 of 1150 tasks. Computer: 188 files, 1501 tests. Simulator: 50 files, 365 tests | `1-check/` |
| `./gradlew verifyRoborazziDebug --rerun` | 253 unchanged, 0 changed, 0 added, 0 recorded | `2-pictures/` |
| `./gradlew :app:assembleDebug :app:assembleRelease` | Pass. Not from scratch: 880 of 955 tasks were up to date | `3-builds/` |
| The benchmark of the engine | Pass, exit 0 in 58 s. The cache of 788 MB was deleted | `4-benchmark/` |
| `scripts/run_ios.sh` | Pass | `5-ios-app/` |
| The 13 flows | Pass, with the numbers of steps of part 2. Table below | `6-flows/` |
| One real download | Pass | `7-download/` |
| Three planted faults, then the same tests without a fault | Two found, one not (Problem 1). `git diff` was empty after each. Without a fault all pass | `8-faults/` |

| Planted fault | Found? |
|---|---|
| a: the iOS connection always adds to the saved bytes, also when the server sends the whole file again | **Yes,** 2 of 145 tests on the simulator. The SHA-256 check caught the bad file too |
| b: the memory of a phone is rounded down | **Yes,** 4 tests on each platform |
| c: the iOS module says that the phone has no memory | **No.** Problem 1 |

| Flow | Build | Steps | Flow | Build | Steps |
|---|---|---|---|---|---|
| `engine-reuse` | debug | 12 | `slider` | release | 15 |
| `model-benchmark` | debug | 9 | `slider-ends` | release | 44 |
| `choose-model` | release | 22 | `blur` | release | 17 |
| `smoke` | release | 13 | `appearance` | release | 30 |
| `save` | release | 40 | `ai-models` | release | 14 |
| `collections` | release | 48 | `panes` | release | 17 |
| `shuffle` | release | 51 | | | |

- The two pictures of `blur` were looked at: soft at 24 dp, sharp at 0 dp.
- **A mistake of the tester:** six flows were started while `shuffle` still ran on the same emulator. All six ended after 2 seconds without a step, because two runs of Maestro on one device stop each other (`6-flows/collision-of-the-tester/`). Started one after the other, each passed. `shuffle` had passed in spite of it, and passed again alone. This says nothing about the app.

**Only read, not run again:** T-22, the 36 tests of the Python scripts (`3k/last-commit-python.txt`, on `3a1d0af`, all passed), the real planted files of the rules, and the security test. After `3a1d0af` only two documents changed.

## Documents

Three places to change. They were not changed here.

| Place | It says | Why it is not right | Better |
|---|---|---|---|
| `conventions.md`, the row of `./gradlew test`, and AC-1 in `requirements.md` | "Unit, screenshot and architecture tests", and that `check` shows that each picture matches its baseline | `test` and `check` draw the pictures but do not compare them. In the output of `check` each `finalizeTestRoborazziDebug` is `SKIPPED`. Only `verifyRoborazziDebug` compares | In the row: "It draws the pictures and does not compare them, see `verifyRoborazziDebug`". In AC-1: "when `./gradlew check` and `./gradlew verifyRoborazziDebug` run" |
| `conventions.md`, the row of `./gradlew check` | "All of the above plus the ABI check" | Above it are the debug APK, the release build and, since this part, the benchmark of the engine. `check` builds no APK, and the benchmark skips itself without a model file | "All tests, lint and the format above, plus the ABI check. It builds no APK and skips the benchmark of the engine" |
| `requirements.md`, AC-28 | "the card says 'Ready'" | Problem 2 | See Problem 2 |

- **Still to come, on purpose:** the numbers of this test in `project-overview.md`, and the status of part 3 in `parts.md`.
- **Compared with these runs and right:** the numbers of iOS in `motif.md` 7.2 (load, slowest, median, cancel, cache, size of the app), the list and the table of "Recommended" in 7.3, 1501 and 365 tests in the overview, the eleven shared modules, and the seventeen pull requests in `parts.md`.
- **Smaller:** the security report says where the real address leads (`us.aws.cdn.hf.co`). No saved output of part 3 holds it.

## Not verified

- **A real iPhone,** a signed app, the GPU there, and another version of iOS than 27.3.
- **A download on iOS from the real server,** over `https` and HTTP/2.
- **What iOS does with only mobile data or a hotspot.** A simulator has none. The tests check the settings and make up the error.
- **Memory of a real iPhone.** iOS may report less than the number on the box. The rounding is tested with made-up numbers.
- **The fault of Problem 1 on Android.** It was planted for iOS only.
- **The first fetch of the engine library** on a computer without it. The library was in place in all runs.
- **The size of a release build of the iOS app.**
- **The start time and frame times.** The plan does not ask for them, and no screen changed.

## For later parts

- **Part 4:** AC-27 for the database, and the rule for the Keychain.
- **Part 7:** AC-28 on the screen, with Problem 2 settled before, Problem 1, and the question whether the free-space check counts the cache of the engine (788 MB, more than the 500 MB spare).
- **Part 8:** AC-1, AC-2 and AC-6 at the end of the milestone.

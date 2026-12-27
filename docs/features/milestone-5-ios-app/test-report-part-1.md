# Milestone 5, part 1: Koin in place of Hilt, test report

- 27 December 2026. Judged at `78a558a`. The full checks ran on `1001ed7`, and only the security report changed after it. The device builds are from `6fb9a42`. After that commit no production code changed, and the release APK of `1001ed7` has the same SHA-256 (`645297d0…`)
- Tester: Claude (Opus), did not plan or build the part
- **Who ran what:** the planner ran the full checks, the thirteen flows, the download and the phone. The tester opened the result files, read the tests and the Koin modules, ran four modules and all pictures again, planted two faults, and ran two flows. See "The tester's own runs"
- Devices: `emulator-5556` (`Motif_No_Model`, release build) and `emulator-5554` (`Pixel_10_Pro_XL`, debug build, only read by the tester). The tester did not touch the vivo V2352A. Its numbers are the planner's
- Evidence is in `evidence/part-1/`, which is git-ignored. File names below are in that folder

## Verdict

**Ready for what part 1 completes: AC-7 passes.** Two criteria that the part only shows early do not hold yet, and the developer should see them:

- **AC-8, Android: a gap.** A missing definition of a repository, a use case or another part fails a test. **A missing definition of a ViewModel of a feature does not.** The tester took the definition of `CollectionViewModel` away, and `./gradlew test` still passed. Only a flow that opens the screen would find it. See "Problem 1".
- **AC-5: the limit was not met.** The two medians of part 1 on the vivo are 352 ms and 337 ms, and the limit is 300 ms. The build of Milestone 4 gave 349 ms in the same session, so nothing points to part 1 as the cause. But no measurement shows part 1 under 300 ms.

The rest:

- **Test cases:** 20 of 20 pass as they are written (T-1 to T-21, there is no T-8). T-1 and T-17 show less than the criterion they belong to.
- **Tests:** 1442 passed, 0 failed, 0 skipped. **Pictures:** 253 of 253 unchanged. **Flows:** 13 of 13 passed.
- **No break was found in the app as it is.** All definitions are there today.

## Criteria

### Completed by this part

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-7 | **PASS** | `InjectionRulesTest`, 4 tests, run again by the tester. It reads the Kotlin, Java and Gradle files, the version catalog, the keep rules and the manifests. It failed when Hilt was put into the catalog (`1d-rule-finds-hilt-in-the-catalog.txt`). The tester's own search outside `docs/` finds only that test, which has to name the words | Documents may still name Hilt (decision 15) |

### Shown early, completed by a later part

| AC | So far | Proof | What is missing |
|---|---|---|---|
| AC-1 | **PASS for part 1** | `check --rerun-tasks`: 746 of 746 tasks ran, 1442 tests, no failure. 253 of 253 pictures unchanged, and compared again by the tester. No baseline file changed since `4a5858c` | The end of the milestone |
| AC-2 | **PASS for part 1** | 13 of 13 flows, each at its first run: eleven on the release build with R8, two on the debug build, because only that has the test screen | The end of the milestone |
| AC-3 | **Not in this part.** Shown in part | The debug build of 1c went over the build of Milestone 4 on `emulator-5554`: the model file has the same size, and `smoke.yaml` passes. On the vivo the model files, the database and the DataStore files are there after the installs, and the app starts | Nobody looked for a saved design, a collection or an own pick after the update |
| AC-4 | **Not in this part** | No frame times were measured, as the plan says | All of it |
| AC-5 | **FAIL so far** | Medians of 352 ms and 337 ms, limit 300 ms (`start-times.md`). See "AC-5" | A session in which the median is at most 300 ms |
| AC-6 | **PASS for part 1** | 77,261,472 bytes, 22,681 more than the 77,238,791 of `main`. The limit is 85 MB. The tester read both sizes from the files | The end of the milestone |
| AC-8 | **FAIL in part, for Android** | Holds for repositories, stores, use cases, the session, the worker and their parts: the tester's fault B failed six tests. Does not hold for the ViewModels of the features: fault A failed none | A test that notices a missing ViewModel, and the graph of iOS |

### Not in this part

AC-9 to AC-37. Nothing for iOS, no shared source set and no final docs exist yet. The ABI check and the architecture rules of today pass for Android.

The security report says "Ready": 0 must fix, 0 should fix. It was read before this judgement. No criterion that is judged here depends on what another app or `adb` can do.

## Problem 1: a missing ViewModel definition fails no test

- **Steps:** delete the line `viewModelOf(::CollectionViewModel)` in `LibraryFeatureModule.kt`, then run `./gradlew test --continue`.
- **Expected (AC-8):** a test fails.
- **Actual:** `BUILD SUCCESSFUL`. The tests of `:app`, `:feature:library:impl` and `:architecture-tests` really ran on the change (`tester/3-fault-viewmodel.txt`).
- **Cause:** `MotifGraphTest` starts from the definitions that are there and reads what each one needs. No other part needs a ViewModel, so nobody asks for a missing one. `MotifApplicationTest` asks for no ViewModel of a feature. The screenshot tests draw the screens without one.
- **Who is touched:** the ten ViewModels of the features. The tester tried one. The other nine are the same by reading the code. `MainViewModel` is held, because `MainActivityTest` asks for it.
- **What would happen:** the screen crashes when it opens. The thirteen flows open every screen, so they would find it, but `./gradlew check` does not run them.
- **What the documents say:** `docs/project-overview.md` (known gaps) names this for a whole feature module that is missing from `motifModules`, not for one ViewModel. The diagram of the plan says that the tests fail before the exception comes. For a ViewModel that is not true. Decision 4 says that no test builds the ten ViewModels.
- **How bad:** the app works today. It is a hole in the safety net that replaces the compile-time check of Hilt.

## AC-5: what was shown and what was not

| Build | Time | Six cold starts in ms | Median |
|---|---|---|---|
| Milestone 4 (`ac61bdd`) | 11:51 | 260, 247, 251, 271, 256, 260 | 258 |
| Part 1 (`6fb9a42`) | 16:00 | 310, 302, 409, 345, 360, 359 | 352 |
| Part 1, again | 16:01 | 343, 301, 362, 328, 331, 369 | 337 |
| Milestone 4, the same file as at 11:51 | 16:03 | 349, 349, 341, 370, 359, 342 | 349 |

The tester read the numbers from the raw files in `vivo/` and counted the medians again. They are right.

- **Shown:** in one session, part 1 and Milestone 4 start about equally fast. Part 1 was 3 ms slower and then 12 ms faster.
- **Not shown:** that part 1 starts within 300 ms. All 12 of its starts took more than 300 ms.
- **Not shown:** that Koin costs nothing. The starts of part 1 differ by up to 107 ms, and the two builds were measured one after the other, not in turns. A small cost would not be seen.
- **Not known:** why the phone was about 90 ms slower than in the morning.

## Test cases

"Again" means that the tester ran it too.

| ID | Result | Proof |
|---|---|---|
| T-1 | PASS, but it shows less than AC-8 | `MotifGraphTest`, again. It failed on fault B. See "Problem 1" for what it can't see. The three lists of extra types hold what the plan says and nothing more |
| T-2 | PASS | `MotifGraphTest`, again. It expects `MissingKoinDefinitionException` for a class with a missing part |
| T-3 | PASS | `MotifApplicationTest`, 3 tests with T-6, again. It builds 8 repositories, stores and the session, and 10 use cases. 7 parts are one instance. Two of its tests failed on fault B |
| T-4 | PASS | `GenerationDataModuleTest`, 2 tests with T-5, again. It failed on fault B, so the worker really gets its parts from Koin |
| T-5 | PASS | The same class. All five parts of the plan are asked for twice. No run shows that this test fails with `factory` |
| T-6 | PASS | `MotifApplicationTest`, again |
| T-7 | PASS | `MainActivityTest`, 2 tests, again. The second one failed without the line that empties the extras (`1c-guard-line-test-fails-without-the-line.txt`). The first one passes without that line too, so the second one holds it |
| T-9 | PASS | See AC-7 |
| T-10 | PASS | `InjectionRulesTest`, again. A second test gives the rule a ViewModel that names Koin, and it is found |
| T-11 | PASS | `VisibilityRulesTest`, 1 test, again. Classes, properties and functions are read. No run shows it failing on the new kind of declaration. It covers `impl` and data modules, as the plan says, and not `:core:database` |
| T-12 | PASS | `end-of-part/`: the tester counted the result files. 1442 tests, 0 failures, 0 errors, 0 skipped. 9 summaries of Roborazzi: 253 in total, 253 unchanged |
| T-13 | PASS | `flows/emulator-5554-smoke-1c.txt`: 13 steps completed, none failed. The build is the one of 1c (`a1292f1`), over the build of 13:08 |
| T-14 | PASS | `flows/emulator-5556-smoke-T14.txt`: 13 steps. Again by the tester on the same APK: 13 steps |
| T-15 | PASS | The picture `download/download-progress-2.png` shows "Downloading · 90 MB of 0.3 GB" with its line. The log names `ModelDownloadWorker` and `onStartJob`, and the service is in the foreground. The download was not finished |
| T-16 | PASS | `flows/runs.txt` and the output of each flow: 13 times exit 0, no failed step. The two pictures of the blur flow were looked at: the edge of the circle behind the glass is sharp at 0 dp and soft at 24 dp. The flows ran at `6fb9a42`, not at the last commit. The APK is the same |
| T-17 | PASS, because it only asks to write the median down | See "AC-5". The number is over the limit |
| T-18 | PASS | The tester read both APKs: the sizes are right, and the permissions, components and exported flags are the same |
| T-19 | PASS | `apks/mapping-6fb9a42.txt`, line 326860: the name of `ModelDownloadWorker` stays |
| T-20 | PASS | The tester's own search: only `InjectionRulesTest.kt` |
| T-21 | PASS | `DatabaseModuleTest`, 3 tests, again. With `factory` each fails: the passphrase and the database in `fix-round-1/T-21-fails-with-factory.txt`, the gate in `security/r2-s04-gate-mutation-result.txt` |

The tester also compared the Koin modules with the Hilt modules and annotations of `4a5858c`. Each part that was `@Singleton` is a `single`, and no other part became one.

## The tester's own runs

| Run | Result | File in `tester/` |
|---|---|---|
| The tests of `:app`, `:core:database`, `:data:generation` and `:architecture-tests` with `--rerun` | `BUILD SUCCESSFUL in 11s`. 100, 47, 145 and 68 tests, no failure. The same counts as in `end-of-part/` | `1-tests.txt` |
| `./gradlew verifyRoborazziDebug` | Passed, but only `:app` was compared. The other eight modules were `UP-TO-DATE`, so this run proves little | `2-verify-roborazzi.txt` |
| The same nine modules with `--rerun` | `BUILD SUCCESSFUL in 57s`. 253 in total, 253 unchanged, 0 changed, 0 added | `5-verify-roborazzi-forced.txt` |
| Fault A: no definition of `CollectionViewModel` | **No test failed.** `BUILD SUCCESSFUL in 25s` | `3-fault-viewmodel.txt` |
| Fault B: no definition of `DownloadSpace` | Six tests failed, as they must: 4 of 100 in `:app`, 2 of 145 in `:data:generation`. `MissingKoinDefinitionException` names the missing part | `4-fault-part.txt` |
| `collections.yaml` on `emulator-5556`, release build | Exit 0, 62 s, 48 steps. It opens the two screens with a nav key that `smoke` does not reach | `6-flow-collections.txt` |
| `smoke.yaml` on `emulator-5556`, release build | Exit 0, 18 s, 13 steps. No crash and no error of Koin in the log after both flows | `6-flow-smoke.txt`, `6-crashes.txt` |

- Both faults were reverted at once, and `git diff` was empty after each.
- The first try of the forced picture run stopped after a second, because the tester's script wrote the task names wrong. No test ran in it.
- Device time: about 1.5 minutes. Nothing was installed, cleared or downloaded. The installed APK on `emulator-5556` is `645297d0…`.
- No untracked `.png` file appeared.

## Not verified

- **A cold start within 300 ms** with part 1. See "AC-5".
- **A saved design, a collection and own picks after an update** from Milestone 4. The files are there, but nobody looked at what is in them.
- **A finished download with Koin,** and a download that waits from the old build and is picked up by the new one. T-19 only shows that the name of the worker is the same.
- **The single `DataStore` of Settings.** No test holds it. Today only one part uses it, and that part is one instance.
- **A second definition of one type in the same module file.** Koin does not notice it (security report, note 1).
- **The test screen in a release build.** It is not reachable there, so its ViewModel ran in the debug build only.
- **Frame times.** The part draws nothing in another way.
- **`assembleRelease` from scratch.** In the final run 580 of 585 tasks were up to date. The APK is the one that was tested.

## For later parts

- **The developer decides now, or part 7 does it at the latest:** a test that fails when a ViewModel has no definition. AC-8 can't pass without it, on Android or on iOS.
- **Part 5:** the Koin start moves to `:shared`. The same gap moves with it.
- **Part 8:** measure AC-5 again, with the build of Milestone 4 in the same session and the two builds in turns. Then AC-3 with a saved design, a collection and own picks, and AC-4.
- **Each part:** run the pictures with `--rerun`. Without it `verifyRoborazziDebug` can pass and compare nothing.

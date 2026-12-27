# Milestone 5, part 1: Koin in place of Hilt, test report

- 27 December 2026, third round. Judged at `bc4f5cb`, with fix round 2, pull request 1f, the repair of a test and the test of the lazy wiring. The full checks ran on that commit. The device builds are from `adf7951`, and no production code changed after that
- Tester: Claude (Opus), did not plan or build the part
- **Who ran what:** the planner ran the full checks, the thirteen flows, the download, the force stop, the start times and the phone. The tester opened the result files, read the code and the tests, ran the tests of the changed modules again, planted faults, opened the app and ran two flows. See "The tester's own runs"
- Devices: `emulator-5556` (`Motif_No_Model`, release build) and `emulator-5554` (`Pixel_10_Pro_XL`, debug build, only read by the tester). The tester did not touch the vivo V2352A. Its numbers are the planner's
- Evidence is in `evidence/part-1/`, which is git-ignored. File names below are in that folder

## Verdict

**Ready for what part 1 completes: AC-7 passes.**

- **AC-8, Android: passes now.** The gap of the first round is closed. A ViewModel without a definition fails a test.
- **AC-5: still not met.** The medians of part 1 on the vivo are 352 ms and 337 ms, and the limit is 300 ms. They are from before 1f. The phone was measured again after this report, see "Added by the planner" at the end.
- **Pull request 1f does what the developer asked, with one exception that is on purpose:** WorkManager still starts at every opening, only later and on a background thread. No gain in start time was shown.
- **No gap in the tests that this report named as a problem is open.** Problem 1 and Problem 2 are closed.
- **Test cases:** 29 of 29 pass as they are written (T-1 to T-30, there is no T-8).
- **Tests:** 1456 passed, 0 failed, 0 skipped. **Pictures:** 253 of 253 unchanged. **Flows:** 13 of 13 passed on the build of 1f.

## What the earlier rounds found, and what closed it

The first round judged `78a558a`, the second one `bc6a769`.

| Finding | Closed by |
|---|---|
| **Problem 1:** the tester deleted `viewModelOf(::CollectionViewModel)`, and `./gradlew test` still passed. `MotifGraphTest` reads only what the definitions need, and nothing needs a ViewModel. AC-8 failed in part | **Closed** by fix round 2 (`de91af8`): `DefinitionRulesTest` (T-22, T-23). The tester planted the same fault again, and `:architecture-tests` fails and names the class |
| **Problem 2:** the tester wrote `lazyOf(get())` in place of `inject()` in two Koin module files, so that the opening built `ModelSession` and WorkManager again, and no test failed | **Closed** by `ca29d24` (T-30). The same fault fails a test now |
| **AC-5:** over the limit | **Open.** Nothing changed on the phone |

## Criteria

### Completed by this part

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-7 | **PASS** | `InjectionRulesTest`, 4 tests, run again. It reads the Kotlin, Java and Gradle files, the version catalog, the keep rules and the manifests. It failed when Hilt was put into the catalog (`1d-rule-finds-hilt-in-the-catalog.txt`). The tester's own search outside `docs/`, made again on the last commit, finds only that test, which has to name the words | Documents may still name Hilt (decision 15) |

### Shown early, completed by a later part

| AC | So far | Proof | What is missing |
|---|---|---|---|
| AC-1 | **PASS for part 1** | 1456 tests from scratch, no failure. 253 of 253 pictures unchanged. No baseline file changed since `4a5858c` | The end of the milestone |
| AC-2 | **PASS for part 1** | 13 of 13 flows on the builds of 1f: eleven on the release build with R8, two on the debug build, because only that has the test screen | The end of the milestone |
| AC-3 | **Not in this part.** Shown in part | The debug build of 1c went over the build of Milestone 4 on `emulator-5554`: the model file has the same size, and `smoke.yaml` passes. On the vivo the model files, the database and the DataStore files are there after the installs, and the app starts | Nobody looked for a saved design, a collection or an own pick after the update |
| AC-4 | **Not in this part** | No frame times were measured, as the plan says | All of it |
| AC-5 | **FAIL so far** | Medians of 352 ms and 337 ms on the vivo, limit 300 ms (`start-times.md`). The emulator numbers of T-29 do not count for it. See "AC-5" | A session on the vivo in which the median is at most 300 ms, with the build of 1f |
| AC-6 | **PASS for part 1** | 77,261,472 bytes, also after 1f. That is 22,681 more than the 77,238,791 of `main`. The limit is 85 MB | The end of the milestone |
| AC-8 | **PASS for Android** | A missing repository, store, use case or other part: `MotifGraphTest`, `MotifApplicationTest` and `GenerationDataModuleTest` (fault B of round 1 failed six tests). A missing ViewModel or Koin module: `DefinitionRulesTest` (fault A of round 2) | The graph of iOS. The limits of T-22 and T-23. An entry that forgets to pass its nav key is found only when the screen opens, as `docs/project-overview.md` says |

### Not in this part

AC-9 to AC-37. Nothing for iOS, no shared source set and no final docs exist yet. The ABI check and the architecture rules of today pass for Android.

The security report says "Ready", also after 1f: 0 must fix, 0 should fix. It was read before this judgement. No criterion that is judged here depends on what another app or `adb` can do.

## Pull request 1f: what the opening builds now

The developer asked: "make all of the DI lazily loaded, so that the app won't load every dependency upon opening."

**Done, for the parts that the opening does not need.** Koin builds nothing when it starts, before 1f and after it.

| Part | At the opening |
|---|---|
| `ModelSession` and the engine class behind it | **No longer built.** They are built when a screen needs them, or when the app goes to the background for the first time. No model is loaded by that |
| WorkManager | **Still started at every opening,** after the first screen is known and on a background thread. Before 1f it started on the main thread, while `MainViewModel` was built. It has to start, so that it plans a cut-off download again |
| `AppearanceRepository` with its DataStore | Still built. The theme needs it |
| `DesignStorage` with the gate, the passphrase, the file check, the database and its DAOs, and `TemplateRepository` | Still built. The first screen needs them |
| `ModelRepository` with the model list, the files, the stored choice and `DownloadJobs` | Still built. "Choose a model" or Feed depends on it |
| `FeedViewModel` and `DesignRepository` | Still built when Feed is the first screen |
| The other ViewModels and use cases | Not built, as before 1f |

- This table is from reading the code. The logs show only the part about WorkManager: thread 11279 is the main thread before 1f (`opening-before.txt`), and 15769 of process 15750 is not (`opening-after.txt`). The tester's own opening shows the same: thread 22067 of process 22047, about 0.1 s before the first screen.
- **Two cases differ.** After a force stop with a waiting download, on Android 17, a receiver of WorkManager starts it on the main thread, before our code. And while "Choose a model" is not answered, it starts a little earlier, because the first screen then reads the jobs. The second case is from the code only.
- **Start time:** 18 cold starts of each build on the emulator, in turns, had medians of 194 ms before and 189.5 ms after. In each order the build that was measured first was faster. **So no gain was shown,** and no loss either.

### Problem 2: closed by T-30

- **The test:** `MotifApplicationTest` starts the app with its real Koin modules, replaces three parts, and builds `MainViewModel`. The storage never answers, and asking for `ModelSession` or WorkManager throws.
- **The tester's trial:** the same fault as in round 2, in both files at once. 1 of 106 tests of `:app` failed, the new one. The message was "The opening starts WorkManager before the first screen is known", because WorkManager is asked for first.
- **Each part on its own:** the planner tried both, and each failed with its own message (`lazy-parts/wiring-test-fails-when-eager.txt`, read, not run again).
- **What T-30 does not catch:**
  - What happens after the first screen is known, such as WorkManager on the main thread. T-26 and the device log show that part.
  - Another part that the opening builds too early. The test knows only these two.
  - The engine class or WorkManager, when code asks for them past these two definitions, for example with `WorkManager.getInstance` in a class.

### T-28: the changed wording

- **What changed:** T-28 first asked that the download "goes on from the saved bytes". After the run it asks only that the job is there again.
- **Is that honest?** Yes. The plan says that it was changed after the run and why, and `lazy-parts.md` lists what was not shown. The run had Wi-Fi off, so no byte could be loaded. The wording is weaker now, and a PASS means less than the first wording would have.
- **Does it still show what 1f needs?** For Android 17, yes: 1f could have lost the cut-off download, and it did not. The build before 1f gives the same four numbers.
- **What it does not show:** that `resumeDownloads()` is needed or enough. On Android 17 the receiver alone brings the job back. For Android 12 to 16 the proof is in pieces: the call is made (T-24), it starts WorkManager (T-26), and WorkManager then logs "Application was force-stopped, rescheduling" at a normal opening. No older version was tried.

### The repair of `MainActivityTest`

**The repair is right and hides nothing that the test noticed before.**

- The test is about the start intent. It never got as far as a first screen: with the real storage the opening always ended in an exception on a background thread, and nobody checked it. With a storage that never answers, the ViewModel, the activity and the intent are still the real ones. Both checks of the test are the same.
- That Koin can build the real `DesignStorage` is held by `MotifApplicationTest`. Its behavior is held by the tests of `:data:design` and `:core:database`.
- The failure is older than 1f: the same trial fails on the code before it, at the third try. The README says why the first two tries passed.
- **The cause:** `Cipher.getInstance` can't start under Robolectric (`ExceptionInInitializerError`). The code turns the usual Keystore errors into the database error screen, but this is an `Error` and passes through. It was seen in the unit test only. The README names this cause now.
- **Still open:** no test opens the app through the real `MainActivity` up to a screen. Only the flows do.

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
- **Not measured:** the build of 1f on the vivo. All numbers of part 1 in this table are from before 1f.

## Test cases

"Again" means that the tester ran it too. T-21 was run again in round 1 only.

| ID | Result | Proof |
|---|---|---|
| T-1 | PASS, but alone it shows less than AC-8 | `MotifGraphTest`, again. It failed on fault B of round 1. It can't see a missing ViewModel, which T-22 does. The three lists of extra types hold what the plan says and nothing more |
| T-2 | PASS | `MotifGraphTest`, again. It expects `MissingKoinDefinitionException` for a class with a missing part |
| T-3 | PASS | `MotifApplicationTest`, 4 tests with T-6 and T-30, again. It builds 8 repositories, stores and the session, and 10 use cases. 7 parts are one instance. Two of its tests failed on fault B of round 1 |
| T-4 | PASS | `GenerationDataModuleTest`, 2 tests with T-5, again. It failed on fault B of round 1, so the worker really gets its parts from Koin |
| T-5 | PASS | The same class. All five parts of the plan are asked for twice. No run shows that this test fails with `factory` |
| T-6 | PASS | `MotifApplicationTest`, again |
| T-7 | PASS | `MainActivityTest`, 2 tests, again, also after its repair. The second one failed without the line that empties the extras (`1c-guard-line-test-fails-without-the-line.txt`). The first one passes without that line too, so the second one holds it |
| T-9 | PASS | See AC-7 |
| T-10 | PASS | `InjectionRulesTest`, again. A second test gives the rule a ViewModel that names Koin, and it is found |
| T-11 | PASS | `VisibilityRulesTest`, 1 test, again. Classes, properties and functions are read. No run shows it failing on the new kind of declaration. It covers `impl` and data modules, as the plan says, and not `:core:database` |
| T-12 | PASS | `end-of-part/` on `bc4f5cb`: 1284 of 1284 tasks ran. The tester counted the result files: 1456 tests, 0 failures, 0 errors, 0 skipped, and 253 of 253 pictures unchanged. An earlier run, on `adf7951`, had 1 failed test of 1455. See "The repair of `MainActivityTest`" |
| T-13 | PASS | `flows/emulator-5554-smoke-1c.txt`: 13 steps completed, none failed. The build is the one of 1c (`a1292f1`), over the build of 13:08 |
| T-14 | PASS | `flows/emulator-5556-smoke-T14.txt`: 13 steps. Again by the tester, in round 1 on the same APK and in round 2 on the build of 1f: 13 steps each |
| T-15 | PASS | The picture `download/download-progress-2.png` shows "Downloading · 90 MB of 0.3 GB" with its line. The log names `ModelDownloadWorker` and `onStartJob`, and the service is in the foreground. The download was not finished |
| T-16 | PASS | `lazy-parts/flows/`: all thirteen ran again on the builds of `adf7951`, each with exit 0 and no failed step. The 180 files inside that release APK are equal to those of the build on `bc4f5cb` (compared by the tester). The two pictures of the blur flow were looked at in round 1 only: sharp at 0 dp, soft at 24 dp |
| T-17 | PASS, because it only asks to write the median down | See "AC-5". The number is over the limit |
| T-18 | PASS | Round 1: the tester read both APKs, and the permissions, components and exported flags are the same. After 1f the size is still 77,261,472 bytes, and the manifest dump is equal to the one of `6fb9a42` |
| T-19 | PASS | The name of `ModelDownloadWorker` stays, in the mapping of `6fb9a42` and in the one of the last release build |
| T-20 | PASS | The tester's own search: only `InjectionRulesTest.kt` |
| T-21 | PASS | `DatabaseModuleTest`, 3 tests, again. With `factory` each fails: the passphrase and the database in `fix-round-1/T-21-fails-with-factory.txt`, the gate in `security/r2-s04-gate-mutation-result.txt` |
| T-22 | PASS | `DefinitionRulesTest`, 6 tests with T-23 and T-27, again. The tester's fault A fails it now, and the message names `CollectionViewModel`. Limit: it compares words. A ViewModel whose name does not end in `ViewModel` is not seen, and a name in a comment of the module file would count as a definition. All eleven ViewModels of today end that way |
| T-23 | PASS | The same class. It failed when `libraryFeatureModule` was taken out of the list (`fix-round-2/T-23-fails-without-the-module.txt`, read, not run again). Limit: a name anywhere in `MotifModules.kt`, outside its declaration and the imports, counts as listed |
| T-24 | PASS, but it shows less than "the app does not build it" | `MainViewModelTest`, 27 tests, again. It failed when the ViewModel asked for the session at once (`lazy-parts/tests-fail-when-eager.txt`). It gives the ViewModel a `Lazy` of its own, so it does not hold what the module file passes. T-30 does |
| T-25 | PASS, with the same limit | `HuggingFaceModelRepositoryTest`, again. It failed when `DownloadJobs` asked for WorkManager at once. Its `Lazy` comes from the test too. T-30 holds the module file |
| T-26 | PASS | `HuggingFaceModelRepositoryDownloadTest`, again. WorkManager is asked for on another thread than the caller's. That a waiting job is then planned again is work of WorkManager and is not in this test |
| T-27 | PASS | `DefinitionRulesTest`, again. A made-up module with `createdAtStart` is found. Limit: it looks for the two words `createdAtStart` and `createEagerInstances`. A part that the opening asks for by `get()` is not seen |
| T-28 | PASS as it is worded now, on Android 17 only | `lazy-parts/device/force-stop-after.txt`: 1 job, 0 after the force stop, 1 after the next opening, 0 after Stop, the same as before 1f. See "T-28" |
| T-29 | PASS, because it only asks to write the medians down | `in-turns-5556*.txt`, medians counted again. No difference in start time was shown. The vivo was not measured |
| T-30 | PASS | `MotifApplicationTest`, again. It fails with the eager wiring. For its limits see "Problem 2" |

The tester also compared the Koin modules with the Hilt modules and annotations of `4a5858c` in round 1. Each part that was `@Singleton` is a `single`, and no other part became one. 1f changed no kind.

## The tester's own runs

### Round 3, on `bc4f5cb`

| Run | Result | File in `tester/round-3/` |
|---|---|---|
| Fault B of round 2 again, then `:app:testDebugUnitTest --rerun` | **Caught.** 106 tests, 1 failed: "the opening builds neither the model session nor WorkManager before the first screen is known" | `fault-eager-wiring.txt` |

The fault was reverted at once, and `git diff` was empty. No other Gradle run and no device in this round. That all tests pass without the fault is from the planner's run from scratch.

### Round 2, on `bc6a769`

| Run | Result | File in `tester/round-2/` |
|---|---|---|
| The tests of `:app`, `:data:generation` and `:architecture-tests` with `--rerun` | `BUILD SUCCESSFUL in 13s`. 105, 147 and 74 tests, no failure. The same counts as in the full run on `a5188b5` | `1-tests.txt` |
| Fault A again: no definition of `CollectionViewModel` | **Caught.** 1 of 74 failed in `:architecture-tests`: "every ViewModel has a definition in a Koin module file of its own module" | `2-fault-viewmodel.txt` |
| Fault B: `lazyOf(get())` in place of `inject()` in two module files | **Not caught.** `BUILD SUCCESSFUL in 11s`. T-30 closed that | `3-fault-eager-wiring.txt` |
| One opening of the release build, then Home | WorkManager on a background thread, no crash, the process stays | `4-opening.txt` |
| `collections.yaml` and `smoke.yaml`, release build of 1f | Exit 0, 61 s and 48 steps, 18 s and 13 steps. No crash and no error of Koin in the log | `5-flow-*.txt` |

- Both faults were reverted at once, and `git diff` was empty after each.
- The pictures were not compared again in this round. The planner's run from scratch did it, and the tester read its nine summaries.
- Device time: about 1.5 minutes. Nothing was installed, cleared or downloaded. The installed APK on `emulator-5556` is `b1f3a97e…`.

### Round 1, on `78a558a`

| Run | Result | File in `tester/` |
|---|---|---|
| The tests of `:app`, `:core:database`, `:data:generation` and `:architecture-tests` with `--rerun` | `BUILD SUCCESSFUL in 11s`. 100, 47, 145 and 68 tests, no failure. The same counts as in `end-of-part/third-run-on-1001ed7/` | `1-tests.txt` |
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

- **A cold start within 300 ms** with part 1. The build of 1f was never on the vivo.
- **A cut-off download on Android 12 to 16,** and that it goes on from the saved bytes after 1f.
- **A saved design, a collection and own picks after an update** from Milestone 4. The files are there, but nobody looked at what is in them.
- **A finished download with Koin,** and a download that waits from the build of Milestone 4 and is picked up by the new one. The download of T-15 ran in the build before 1f. With 1f only waiting jobs were seen.
- **The single `DataStore` of Settings.** No test holds it. Today only one part uses it, and that part is one instance.
- **A second definition of one type in the same module file.** Koin does not notice it (security report, note 1).
- **The test screen in a release build.** It is not reachable there, so its ViewModel ran in the debug build only.
- **Frame times.** The part draws nothing in another way.

## Documents

The sentences that round 2 named as old or wrong, in the plan and in `fix-leaking-test/README.md`, are corrected. The tester found no sentence in the changes since then that says more than was shown.

## For later parts

- **The developer decides:** whether AC-5 stays open until a session on the vivo that measures the build of Milestone 4 and the new build in turns.
- **Part 5:** the Koin start moves to `:shared`. The rules of `DefinitionRulesTest` have to read the new place, and T-23 looks for the file name `MotifModules.kt`.
- **Part 7:** AC-8 for the graph of iOS.
- **Part 8:** measure AC-5 again on the vivo, with the build of Milestone 4 and the new build in turns. Then AC-3 with a saved design, a collection and own picks, and AC-4.
- **Each part:** compare the pictures with `--rerun`. Without it `verifyRoborazziDebug` can pass and compare nothing.

## Added by the planner: AC-5 on the vivo with 1f

27 December 2026, 17:21 to 17:24, after the last round of the tester. The tester did not check these numbers. Raw files: `vivo-1f/`.

The release build of Milestone 4 and the one of 1f, both signed with the debug key, installed the same way, both compiled (`speed-profile`), in the order Milestone 4, 1f, 1f, Milestone 4, six cold starts in each block:

| Build | Medians of the two blocks | All 12 starts |
|---|---|---|
| Milestone 4 | 331 ms, 358 ms | median 344 ms, average 342 ms, 311 to 371 ms |
| 1f | 304.5 ms, 379.5 ms | median 353 ms, average 343 ms, 298 to 388 ms |

- **AC-5 is still not met.** The limit is 300 ms, and both builds are over it.
- **No difference between the two builds was shown.** The blocks of one build differ more than the builds do.
- The phone was warm: 37.2 °C at the start, 38.0 °C at the end, thermal status 1. Whether that is the reason for the slower starts was not shown.
- A first session at 17:13 is not valid for 1f. The build got an incremental install by mistake and started with a median of 519 ms (`vivo-1f/README.md`). Milestone 4 had 300.5 ms in that session.
- This answers the question whether the two builds can be measured in turns. What is open is a session with the phone at rest.

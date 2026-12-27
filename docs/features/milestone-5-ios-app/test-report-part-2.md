# Milestone 5, part 2: two platforms, and the pure modules on iOS, test report

- 27 December 2026, judged at `6ef50ea` on `milestone-5/2e-part-2-reports`. The last commit of production code is `4d7bbba`, and the last one that changes a test is `e51e42d`
- Tester: Claude (Opus), did not plan or build the part
- **Who ran what:** the builders ran the full checks, the release build and the iOS app. A device agent ran the thirteen flows. The tester opened the result files and counted again, ran the tests of the domain modules, the architecture tests and the ABI check again, planted five faults and started the iOS app once. See "The tester's own runs"
- Devices: the iPhone 18 Pro simulator with iOS 27.3, less than a minute. The tester touched no Android emulator and no phone
- Evidence is in `evidence/part-2/`, which is git-ignored. File names below are in that folder. The tester's files are in `tester/`

## Verdict

**Ready for what part 2 completes: AC-12 passes.**

- **AC-12:** a changed nav key makes `./gradlew check` fail, for the Android dump and for the iOS dump. The tester showed it in a second module and with the whole `check`.
- **AC-10, early:** passes for the 220 domain tests. They run on the computer and on the simulator, and a test that fails only on iOS makes `check` fail.
- **AC-9, early:** the ten modules compile for all three targets. **Its rule has a gap** (Problem 1): a use case for Android only is not found when its file ends in `.android.kt`. No such file exists today. Part 7 completes AC-9.
- **Android stays whole:** yes. No file of an Android module changed.
- **Test cases:** 15 of 15 pass as they are written.
- **Tests:** 1462 passed on the computer and 220 on the iOS simulator, 0 failed, 0 skipped. **Pictures:** 253 of 253 unchanged. **Flows:** 13 of 13 passed.
- **Documents:** six places need a change: five sentences that are not right, and one gap that is not written down. See "Documents". None of them changes the verdict.

## Criteria

### Completed by this part

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-12 | **PASS** | The tester gave `DetailNavKey` a second parameter and ran the whole `./gradlew check`. It failed at `:feature:detail:api:checkKotlinAbi`, and at nothing else. The message shows the changed lines of `api/api.klib.api` (iOS) and of `api/android/api.api` (Android) (`tester/3-fault-nav-key.txt`). The builder showed the same with `CollectionNavKey` of `:feature:library:api` and the `check` of that module (`abi-check-fails.txt`). Without a fault `checkKotlinAbi` passes in all five `api` modules, also when the tester ran it again | One iOS dump covers `iosArm64` and `iosSimulatorArm64` together. Three of the five modules were not tried with a fault. They use the same plugin |

### Shown early, completed by a later part

| AC | So far | Proof | What is missing |
|---|---|---|---|
| AC-1 | **PASS for part 2** | `check --rerun-tasks` on `e51e42d`: 1037 of 1037 tasks ran, 1462 tests on the computer, no failure. 253 of 253 pictures unchanged. No baseline file changed since Milestone 4 (`4a5858c`) | Part 8, the end of the milestone |
| AC-2 | **PASS for part 2** | 13 of 13 flows: eleven on the release build with R8, two on the debug build. Not run again by the tester | Part 8 |
| AC-6 | **PASS for part 2** | 77,261,472 bytes, the same as after part 1. The limit is 85 MB | Part 8 |
| AC-9 | **Shown in part** | Compiling: PASS. `check` compiled each of the ten modules for Android, for `iosArm64` and for `iosSimulatorArm64` (`tester/11-compile-tasks.txt`). The rule: a use case in `src/androidMain` is found, but not when its file ends in `.android.kt` | The other modules, screens and ViewModels, and Problem 1. Part 7 |
| AC-10 | **PASS for the domain tests** | The same 220 test names on both platforms, no failure. A planted test that fails on iOS only makes `:domain:settings:check` fail | The tests of the ViewModels. Part 7 |

### Not in this part

AC-3 to AC-5, AC-7, AC-8, AC-11 and AC-13 to AC-37. AC-7 was completed by part 1, and its rule is among the 80 architecture tests that pass here. For AC-11 the security report shows how far the rules read the new folders.

The security report says "Ready", with 6 notes. It was read before this judgement.

## "Done when" of `parts.md`

| What | Result | Proof |
|---|---|---|
| `./gradlew check` runs the domain tests on the simulator and passes | **PASS** | `end-of-part-2/check.txt`: `iosSimulatorArm64Test` ran in the three domain modules, 220 tests, `BUILD SUCCESSFUL` |
| The empty iOS app starts on the iPhone 18 Pro simulator with one command | **PASS** | The tester ran `scripts/run_ios.sh`: exit 0 in 25.5 s, with the simulator off before. The picture shows the sentence of `sharedCodeProof()` (`tester/7-run-ios.txt`, `tester/7-ios-app.png`) |

## Android stays whole

- **No file changed** in `:app`, the feature `impl` modules, the data modules, `:core:database` and `gradle/` (`git diff main...HEAD`).
- **The moves:** all 111 files of commit `109d778` are renames of 100% (`tester/10-moves-and-commits.txt`). The five Android ABI dumps moved with no changed line.
- **The release build:** the tester compared both APKs again (`tester/8-apk-and-libraries.txt`). They have the same size and 180 entries each. Only `classes.dex`, the two files of the baseline profile and three short names in `META-INF/services` differ. The content is 2,581 bytes bigger.
- **The libraries:** 245 before and after, in the same versions.
- **The name check of a collection** is the one piece of logic that was written again. The security tester compared it with the old one: 14,316,736 cases, no other answer (`security/s01-android-before-now.txt`, read, not run again).

## Test cases

"Again" means that the tester ran it too.

| ID | Result | Proof |
|---|---|---|
| T-1 | PASS | `abi-check-fails.txt`. Again, in another module: see AC-12 |
| T-2 | PASS | `end-of-part-2/check.txt`: `checkKotlinAbi` ran in the five `api` modules. Again |
| T-3 | PASS | `end-of-part-2/test-results/`, counted by the tester: 105, 113 and 2 tests on each platform, the same names on both, no failure. Again, with the same counts |
| T-4 | PASS, but it shows less than AC-9 | `SharedCodeRulesTest`, 5 tests, again. It failed when the tester put a use case into `src/androidMain` (`tester/4a-fault-use-case.txt`). For what it does not find see Problem 1 |
| T-5 | PASS | `end-of-part-2/check.txt`: `linkDebugFrameworkIosArm64` and `linkDebugFrameworkIosSimulatorArm64` ran in `:shared` |
| T-6 | PASS | `end-of-part/ios-app.png`, looked at once. Again: see "Done when" |
| T-7 | PASS | `NetworkRulesTest`, again. It failed before the rule knew the new folders (`rules-t7-t8-fail-first.txt`) |
| T-8 | PASS | The four rule files, again. In the same file 7 more tests of 5 rule files failed before they got the new paths, `the rule finds the use cases` among them |
| T-9 | PASS | `CollectionNameTest`, 7 tests, again on both platforms. With a fault that calls every character above U+FFFF a symbol, one of its tests fails on both (`tester/6-fault-pairs-are-symbols.txt`). The security tester showed that all 7 passed on the simulator with this fault before the four new lines. Limit: two visible characters get another answer on iOS, as the overview says. The test does not hold them |
| T-10 | PASS | `end-of-part-2/`, on `e51e42d`: 182 result files with 1462 tests on the computer, 29 files with 220 tests on the simulator, 0 failures, 0 errors, 0 skipped. Nine picture summaries: 253 in total, 253 unchanged, 0 changed, 0 added, 0 recorded |
| T-11 | PASS | `release-classpath-*.txt`, counted by the tester: 245 libraries, no difference. `graphics-shapes` is 1.0.1 |
| T-12 | PASS | `release-build.md`: 77,261,472 bytes for both. The tester measured both files |
| T-13 | PASS | The builder's search ended at `953920e`. The tester searched the whole diff `main...HEAD` outside `docs/`: no `parametersOf`, no Koin definition and no Koin import in an added line (`tester/9-search-T13.txt`) |
| T-14 | PASS | `flows/`: each of the 13 outputs has the number of steps of the table in `flows/README.md`, no failed step, exit 0 and no second try. The numbers of steps are those of part 1. The installed APKs have the checksums of the saved ones. The two pictures of the blur flow, looked at once: soft at 24 dp, sharp at 0 dp |
| T-15 | PASS | `end-of-part/test-dry-run.txt`: `testAndroidHostTest` of the three domain modules is among the tasks, and no task for iOS. It is a dry run, so it shows the tasks and runs nothing |

## Problems found

### Problem 1: the rule of AC-9 does not find a use case in a file with the name of a platform

- **AC-9 asks:** "An architecture rule fails when a screen, a ViewModel, a use case or a domain model is outside the shared source set."
- **Tried:** the class `PlantedUseCase` in `domain/design/src/androidMain/.../usecase/`, in two files, one after the other.

| File | Result |
|---|---|
| `PlantedUseCase.kt` | Found. 1 of 80 tests failed, and the message names the file |
| `PlantedUseCase.android.kt` | **Not found.** `BUILD SUCCESSFUL`, 80 tests, 0 failed (`tester/4b-fault-use-case-with-platform-name.txt`) |

- **Cause:** `SharedCodeRulesTest` looks only at the folder and at the end of the file name. It does not look at what the file declares. The plan wants it that way (step 17), because a function for one platform needs such a file.
- **How bad:** not bad today. The domain has one file for each platform, `CharacterCategory`, and each holds functions only. It does not block this part, because part 7 completes AC-9.
- **What to do:** in part 7 at the latest, let the rule also fail when a file for one platform declares a class, an interface or an object in a domain module or in `:core:model`. Part 3 changes these rules anyway.

## The tester's own runs

All on `6ef50ea`. Each fault stood only for its run, and `git status` was clean after each.

| Run | Result | File in `tester/` |
|---|---|---|
| The tests of the three domain modules on both platforms, `:architecture-tests:test` and `checkKotlinAbi` in the five `api` modules, each task with `--rerun` | `BUILD SUCCESSFUL in 5s`. 220 tests on the computer, 220 on the simulator, 80 architecture tests, no failure | `2-own-tests.txt`, `2-own-counts.txt`, `2-own-results/` |
| Fault: `DetailNavKey` with a second parameter, then `./gradlew check --continue` | **Caught.** `BUILD FAILED in 45s`, only at `:feature:detail:api:checkKotlinAbi`. Both dumps are named | `3-fault-nav-key.txt` |
| Fault: a use case in `src/androidMain` | **Caught.** 1 of 80 failed | `4a-fault-use-case.txt` |
| Fault: the same use case in a file that ends in `.android.kt` | **Not caught.** 80 passed. Problem 1 | `4b-fault-use-case-with-platform-name.txt` |
| Fault: a test in `:domain:settings` that passes on the computer and fails on iOS, then `:domain:settings:check --continue` | **Caught.** 3 of 3 passed on the computer, 1 of 3 failed on the simulator, `BUILD FAILED`. The test asks for the kind of U+0890. The JDK says "format" and iOS says "not assigned", as the overview writes | `5-fault-ios-only-test.txt` |
| Fault: both functions of `CharacterCategory` call each character above U+FFFF a symbol | **Caught on both platforms.** 1 of 105 failed on each | `6-fault-pairs-are-symbols.txt` |
| `scripts/run_ios.sh`, then one picture | Exit 0 in 25.5 s. The sentence is on the screen | `7-run-ios.txt`, `7-ios-app.png` |
| The tests of `:domain:design`, `:domain:settings` and `:architecture-tests` once more, without any fault | `BUILD SUCCESSFUL`. 105 and 2 tests on each platform, 80 architecture tests | `12-after-the-faults.txt` |

- **The commit of each result is right.** The result files of `end-of-part-2/` were written from 19:07:46 to 19:08:56. `e51e42d` is from 19:07:35, and after it only three documents changed. The flows, the release build, the Python tests (36, OK) and the builder's run of the iOS app are from `953920e`. Since then only one test file and documents changed.
- No run failed without a planted fault, so nothing was tried twice.
- The iPhone 18 Pro simulator is shut down. The app is still installed on it, as before.

## Documents

Six places to change. The first was known before this test.

| Place | It says | Why it is not right | Better |
|---|---|---|---|
| `docs/project-overview.md`, line 542 | "Part 3 has to close them before the first connection of iOS." | `parts.md` and the security report put the Keychain into part 4 | "Part 3 has to close three of them before the first connection of iOS: the connection, the Swift files and the team in the project file. The rule for the Keychain comes in part 4, with the first code that uses it." |
| `docs/project-overview.md`, after line 542 | Nothing about Problem 1 | A known gap of a rule belongs there | "`SharedCodeRulesTest` accepts a file for one platform by its folder and the end of its name. So it does not find a use case or a domain model in a file such as `Planted.android.kt`, although AC-9 asks for it. No such file exists today. Part 7 completes AC-9." Part 7 in `parts.md` needs a line for it too |
| `docs/project-overview.md`, line 286 | Code for one platform is "in a file that ends in `.android.kt` or `.ios.kt`" | `MainDispatcherRule.kt` in `src/androidMain` of `:core:testing` does not end that way, and no rule reads that module | Add: "`MainDispatcherRule.kt` of `:core:testing` is the one exception." |
| `docs/motif.md`, line 81 | "Gate G1 of Milestone 5 passed with both versions on 27 December 2026: the shared modules build with AGP 9.5.3 and Xcode 27.3" | The gate built copies in a throwaway project, with one of the five `api` modules. The real shared modules were never built for iOS with Kotlin 2.5.0 | "Gate G1 of Milestone 5 passed with both versions on 27 December 2026: copies of the shared modules, with one of the five `api` modules, built in a throwaway project with AGP 9.5.3 and Xcode 27.3, and their 220 tests passed on the computer and on the iOS simulator. The real modules do the same with 2.4.21." |
| `docs/motif.md`, line 485 | "The iOS framework Shared, made from the shared modules" | It holds two of the ten: `:core:model` and `:domain:design` | "The iOS framework Shared, made from `:core:model` and `:domain:design` so far" |
| `plan-part-2.md`, line 327 | "The last pull request runs from scratch: ... the release build" | The release build took 135 of its 747 tasks from the cache, and 162 were up to date (`end-of-part/assemble-release.txt`). `check` did run from scratch | One line in "Changes to the plan": "The release build of step 28 was not from scratch: 135 of its 747 tasks came from the cache." |

- Smaller, in the evidence only: `flows/README.md` calls `953920e` "the last commit of code". That is `4d7bbba`. `953920e` changes one line of the plan, so the builds are the same.
- Right, but only read and not tried: "A new Swift file needs no line in the project file" (`conventions.md`). The project file uses the folder form of Xcode, and no second Swift file was built.
- The numbers in line 371 of the overview were compared with the evidence, one by one. They are right.

## Not verified

- **A real iPhone,** a signed app, and another version of iOS than 27.3. The app allows 18.0.
- **The AC-12 fault in `:feature:feed:api`, `:feature:settings:api` and `:feature:benchmark:api`.**
- **The flows,** which the tester did not run again. Their outputs, pictures and checksums were read.
- **The build files with the rules of AC-9:** the made-up case with `motif.jvm.library` passes in the test. The tester did not put it into a real module.
- **`./gradlew test` on a computer without Xcode.**
- **A mistake in the Swift file or in the Xcode project.** `check` does not build the app, as the overview says.
- **Android's own table of characters** on a phone, and the two characters that iOS accepts, in a screen. The iOS app has no field for a name yet.
- **Frame times and the start time.** No code of an Android module changed, and the plan does not ask for them.

## For later parts

- **Part 3:** the four places for the rules of iOS, which are in `parts.md`. Its rule changes are a good moment for Problem 1.
- **Part 4:** the rule for the Keychain. The security report also asks that the database rules learn the log calls of iOS, `NSLog` and `os_log`. `parts.md` does not name that yet.
- **Part 7:** AC-9 and AC-10 for the other modules, with Problem 1 closed.
- **Part 8:** AC-1, AC-2 and AC-6 at the end of the milestone.

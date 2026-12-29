# Folders of domain, data and core, test report

- 29 December 2026. Code: `ae97b09d` on `project/layer-folders-6-shared`, compared with `main` at `6c3625b9`. Step 14 of the plan
- Tester: Claude, did not plan or build the change
- Devices: the emulators `Motif_No_Model` (port 5556) and `Pixel_10_Pro_XL` (port 5554), and simulators made for this run on iOS 27.3 (iPhone 18 Pro, iPad Pro 13-inch (M5), and the one of `scripts/ios_error_screen.sh`). No phone: one was connected, and every command named another device
- Evidence: `evidence/final/` (git-ignored). File names below are in that folder

## Verdict

**Ready. AC-1 to AC-6 pass.** No test, picture comparison or flow failed, and no check was run a second time because of a failure.

## Criteria

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-1 | **PASS** | A script of this run read "Files" from the plan (137 names) and compared it with the 163 production files and 141 test files of the seven modules: 0 errors. It checked folder, platform, package, that no file is lost or added against `main`, that `usecase/` is as before, and that a test is in the folder of the code with its name. The 43 test files without such a name are listed, and their folders were read | `layout_check.py`, `layout.txt` |
| AC-2 | **PASS** | 1,598 tests on the computer and 896 on the iOS simulator, 0 failed, 0 skipped. 36 tests of the Python scripts. In the sources, no `@Test` of `main` is missing (module, source set, class and name), and 5 are new, all in `FolderRulesTest` | `check.txt`, `check-results/`, `test-counts.txt`, `test-diff-main.txt`, `python-tests.txt` |
| AC-3 | **PASS** | 253 Android and 253 iOS pictures match their baselines. The diff holds 64 `.png`, 32 for each platform, all renames at R100. `git status --short` was empty after both comparisons | `verify-android.txt`, `verify-ios.txt`, `picture-counts-*.txt`, `png-diff.txt` |
| AC-4 | **PASS** | `git diff` shows no change below `feature/*/api`, `core/model` and `core/database/schemas`. `ModelDownloadWorker.android.kt` and `MotifDatabase.kt` have the same paths as on `main`. `checkKotlinAbi` ran in `check` | `api-diff.txt` (empty), `check.txt` |
| AC-5 | **PASS** | Release build with R8, signed with the fake key: `smoke.yaml` passes on Android. `smoke.yaml` passes on the iOS simulator (debug build) | `android-release/smoke-1.txt`, `ios-iphone/smoke-1.txt` |
| AC-6 | **PASS** | The 5 tests of `FolderRulesTest` pass, the planted faults among them. A 13th file planted in `core/testing`, which holds 12, failed "no folder holds more than 12 production files in one source set", which named that folder. The file was removed | `check-results/architecture-tests/`, `planted-fault.txt`, `planted-fault-FolderRulesTest.xml` |

## Test cases

| ID | Result |
|---|---|
| T-1 | **PASS**, 5 tests |
| T-2 | **PASS**, 1,598, 896 and 36 |
| T-3 | **PASS**, 253 and 253 unchanged, 64 renames without changed bytes |
| T-4 | **PASS** |
| T-5 | **PASS**, all flows below |

## Test runs

| Command | Result | Time |
|---|---|---|
| `./gradlew clean`, then `./gradlew check --rerun-tasks --continue`, no simulator booted | BUILD SUCCESSFUL, 1555 of 1555 tasks run | 124 s |
| `./gradlew verifyRoborazziDebug --rerun-tasks --no-build-cache` | 253 compared, 253 unchanged, 525 of 525 tasks run | 67 s |
| `./gradlew verifyRoborazziIosSimulatorArm64 --no-build-cache` | 253 compared, 253 unchanged, the nine iOS test tasks ran. Compile outputs of `check` were reused (76 of 390 tasks run) | 347 s |
| `python3 -m unittest discover -s scripts -p "test_*.py"` | 36 passed | |
| `./gradlew assembleRelease assembleDebug --rerun-tasks --no-build-cache` | release 77,308,106 bytes, debug 125,227,931 bytes, 772 of 772 tasks run | 67 s |

No old picture came back.

## Tests per module

| Module | Computer | iOS simulator |
|---|---|---|
| `:app` | 10 | 0 |
| `:architecture-tests` | 181 | 0 |
| `:core:database` | 47 | 33 |
| `:core:datastore` | 0 | 1 |
| `:core:designsystem` | 43 | 14 |
| `:core:navigation` | 21 | 0 |
| `:core:render` | 51 | 18 |
| `:core:ui` | 47 | 4 |
| `:data:design` | 81 | 80 |
| `:data:generation` | 163 | 149 |
| `:data:settings` | 8 | 8 |
| `:domain:design` | 105 | 105 |
| `:domain:generation` | 113 | 113 |
| `:domain:settings` | 2 | 2 |
| `:feature:benchmark:impl` | 35 | 19 |
| `:feature:detail:impl` | 214 | 89 |
| `:feature:feed:impl` | 47 | 29 |
| `:feature:library:impl` | 149 | 93 |
| `:feature:settings:impl` | 185 | 89 |
| `:shared` | 96 | 50 |
| **Total** | **1598** | **896** |

Against the report of the feature folders, the only change is `:architecture-tests`, from 176 to 181.

## Flows

The number is the count of completed lines in the output of Maestro. Each passed at its first run, with the same numbers as in the report of the feature folders.

| Device and build | Flows |
|---|---|
| `Motif_No_Model`, release build with R8 (`android-release/`) | choose-model 22, smoke 13, slider 15, slider-ends 49, blur 17, shuffle 61, save 46, collections 65, appearance 37, ai-models 14, panes 24 (window 1280x800, density 160, reset after) |
| `Pixel_10_Pro_XL`, debug build, model file (`android-model/`) | engine-reuse 12, model-benchmark 9 |
| New iPhone 18 Pro, debug build from no `iosApp/build` (`ios-iphone/`) | choose-model 22, smoke 13, slider 13, blur 19, shuffle 64, ai-models 14, appearance 38, save 48, collections 68, slider-ends 55, turn-ios 40, model-benchmark 9, engine-reuse 12 |
| New iPad Pro 13-inch (M5), debug build (`ios-ipad/`) | panes 26, turn-ios 40 |
| "Motif Error Screen", made and deleted by the script (`ios-error-screen.txt`, `ios-error-screen-files/`) | smoke, database-error-ios, start-fresh-ios. 16 files compared, none changed on the error screen |

- The Android crash logs of both emulators are empty.
- The four pictures of `blur.yaml` were looked at, Android and iOS: the edge behind the glass is soft at 24 dp and sharp at 0 dp.
- On the iOS simulator each of the three benchmark runs had 10 of 10 valid replies (`ios-iphone/check_runs.txt`). `check_runs.py` says "speed: FAIL" only because the simulator ran on the CPU. No criterion uses these times. The result files of the Android emulator were not read.

## Problems found

None in the app. One command of the tester was wrong: `check_runs.py` was first started with `python3 -I`, which can't import the module beside the script. It was started again without `-I`.

## Devices

| Device | Left as |
|---|---|
| `Motif_No_Model` | Shut down. The app was cleared before `choose-model.yaml`. It holds this run's release build (SHA-256 `f0a5980d...`). Before the run it held the release build of the last one (`67e50a08...`). The window size and density are reset |
| `Pixel_10_Pro_XL` | Shut down. `install -r -t` of the debug APK (SHA-256 `c7fd05e6...`), nothing cleared or uninstalled. `files/models` holds the model file with 2,481,831,936 bytes before and after. The two model flows added benchmark results |
| The simulators of this run | Deleted. The list of simulators is the same as before |

- Both emulators were started with `-no-snapshot`, so no snapshot was loaded or saved.
- The model file for the iPhone simulator was copied from `Pixel_10_Pro_XL` into a temporary folder, not from the main checkout. Its SHA-256 is one of `models.json` (`model-source.txt`). The copy was deleted.

## Not covered

- No physical phone and no real iPhone or iPad.
- No frame times and no start time: the change draws nothing new.
- An update over an installed older build with saved designs or a waiting download. `ModelDownloadWorker` and `MotifDatabase` keep their names (AC-4), and this run did not try an update.
- The planted faults for a moved worker or database ran only inside the test, not in the real code.
- The comparison of test names reads the sources. The names in the result files of the last run were not compared.

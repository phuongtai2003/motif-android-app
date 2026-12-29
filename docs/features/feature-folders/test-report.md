# Feature folders, test report

- 29 December 2026. Code: `e5122219` on `project/feature-folders-4-settings`, compared with `origin/main` at `ee5dee49`. Step 15 of the plan
- Tester: Claude, did not plan or build the change
- Devices: the emulators `Motif_No_Model` (port 5556) and `Pixel_10_Pro_XL` (port 5554), and simulators made for this run on iOS 27.3 (iPhone 18 Pro, iPad Pro 13-inch (M5), and the one of `scripts/ios_error_screen.sh`). No phone
- Evidence: `evidence/final/` (git-ignored). File names below are in that folder

## Verdict

**Ready. AC-1 to AC-6 pass.** No test, picture comparison or flow failed, and nothing was run a second time because of a failure.

## Criteria

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-1 | **PASS** | Every Kotlin file of the five `impl` modules compared with the list of "Files": feed 5, benchmark 8, detail 35, library 24, settings 33, none missing and none extra, each package is its folder. The 15 moved tests are in their places. The four moved declarations are in the named files | `layout.txt`, `declarations.txt` |
| AC-2 | **PASS** | 1,593 tests on the computer and 896 on the iOS simulator, 0 failed, 0 skipped. No test name is missing against the run of Milestone 5 (between `a9837208` and `ee5dee49` only documents changed), and 9 are new | `check.txt`, `check-results/`, `test-counts.txt`, `test-diff-main.txt` |
| AC-3 | **PASS** | Pictures of the features: 199 Android and 199 iOS match their baselines (253 and 253 with the other modules). The diff holds 28 `.png`, all renames at R100 | `verify-android.txt`, `verify-ios.txt`, `picture-counts-*.txt`, `png-diff.txt` |
| AC-4 | **PASS** | `git diff` shows no change below `feature/*/api`. `checkKotlinAbi` of the five modules ran in `check` | `api-diff.txt` (empty), `check.txt` |
| AC-5 | **PASS** | Release build with R8, signed with the fake key: `smoke.yaml` passes on Android. `smoke.yaml` passes on the iOS simulator (debug build) | `android-release/smoke-1.txt`, `ios-iphone/smoke-1.txt` |
| AC-6 | **PASS** | The 9 tests of `FeatureFolderRulesTest` pass, the planted faults among them. The builder's faults in the real code were not repeated | `check-results/architecture-tests/` |

## Test cases

| ID | Result |
|---|---|
| T-1 | **PASS**, 9 tests |
| T-2 | **PASS**, 1,593 and 896 |
| T-3 | **PASS**, 253 and 253 unchanged, 28 renames without changed bytes |
| T-4 | **PASS** |
| T-5 | **PASS**, all flows below |

## Test runs

| Command | Result | Time |
|---|---|---|
| `./gradlew clean`, then `./gradlew check --rerun-tasks --continue`, no simulator booted | BUILD SUCCESSFUL, 1555 of 1555 tasks run | 131 s |
| `./gradlew verifyRoborazziDebug --rerun-tasks --no-build-cache` | 253 compared, 253 unchanged, 525 of 525 tasks run | 60 s |
| `./gradlew verifyRoborazziIosSimulatorArm64 --no-build-cache` | 253 compared, 253 unchanged, the nine iOS test tasks ran. Compile outputs of `check` were reused (76 of 390 tasks run) | 343 s |
| `python3 -m unittest discover -s scripts -p "test_*.py"` | 36 passed | |
| `./gradlew assembleRelease assembleDebug --rerun-tasks --no-build-cache` | release 77,308,106 bytes, debug 125,145,952 bytes, 772 of 772 tasks run | 103 s |

`git status --short` after the Roborazzi runs was empty: no old picture came back out of the cache.

## Tests per module

| Module | Computer | iOS simulator |
|---|---|---|
| `:app` | 10 | 0 |
| `:architecture-tests` | 176 | 0 |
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
| **Total** | **1593** | **896** |

The only change against Milestone 5 is `:architecture-tests`, from 167 to 176.

## Flows

The number is the count of completed lines in the output of Maestro. Each passed at its first run.

| Device and build | Flows |
|---|---|
| `Motif_No_Model`, release build with R8 (`android-release/`) | choose-model 22, smoke 13, slider 15, slider-ends 49, blur 17, shuffle 61, save 46, collections 65, appearance 37, ai-models 14, panes 24 (window 1280x800, density 160, reset after) |
| `Pixel_10_Pro_XL`, debug build, model file (`android-model/`) | engine-reuse 12, model-benchmark 9 |
| New iPhone 18 Pro, debug build from an empty `iosApp/build` (`ios-iphone/`) | choose-model 22, smoke 13, slider 13, blur 19, shuffle 64, ai-models 14, appearance 38, save 48, collections 68, slider-ends 55, turn-ios 40, model-benchmark 9, engine-reuse 12 |
| New iPad Pro 13-inch (M5), debug build (`ios-ipad/`) | panes 26, turn-ios 40 |
| "Motif Error Screen", made and deleted by the script (`ios-error-screen.txt`, `ios-error-screen-files/`) | smoke, database-error-ios, start-fresh-ios. 16 files compared, none changed on the error screen |

- The Android crash logs of both emulators are empty.
- The four pictures of `blur.yaml` were looked at, Android and iOS: the edge behind the glass is soft at 24 dp and sharp at 0 dp.
- On the iOS simulator each of the three benchmark runs had 10 of 10 valid replies (`ios-iphone/check_runs.txt`). `check_runs.py` says "speed: FAIL" only because the simulator ran on the CPU. No criterion uses these times. The result files of the Android emulator were not read.

## Problems found

None.

## Devices

| Device | Left as |
|---|---|
| `Motif_No_Model` | Shut down. It holds the release build (SHA-256 `67e50a08...`, the same before and after its block). The debug build that was on it before the run was uninstalled |
| `Pixel_10_Pro_XL` | Shut down. `install -r -t` of the debug APK (SHA-256 `693dfd33...`, the same before and after its block), nothing cleared. `files/models` holds the model file with 2,481,831,936 bytes before and after. The two model flows added benchmark results |
| The simulators of this run | Deleted. The list of simulators is the same as before |

The model file in `models/` of the main checkout was only cloned with `cp -c`.

## Not covered

- No physical phone and no real iPhone or iPad.
- No frame times and no start time: the change draws nothing new.
- An update over an installed older build. No class of an `impl` module is stored by its name (plan, "Risks"), and this run did not try an update.
- The planted faults in the real code, which the builder ran.

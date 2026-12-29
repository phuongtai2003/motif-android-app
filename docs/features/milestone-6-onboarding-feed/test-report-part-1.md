# Milestone 6, part 1: palettes, texts and words, test report

- 29 December 2026. Code: `acccf5e2` on `milestone-6/1d-part-1-reports`, the last commit of pull requests 1a to 1c, compared with `main` at `e6b45cd4`. Step 12 of the plan, without the security report
- Tester: Claude, did not plan or build the change
- Devices: the emulators `Pixel_10_Pro_XL` (port 5554) and `Motif_No_Model` (port 5556), Android 17 (API 37), without a window, and simulators made for this run on iOS 27.3 (iPhone 18 Pro, iPad Pro 13-inch (M5), and the one of `scripts/ios_error_screen.sh`). No phone: one was connected, and every command that reaches a device named another one
- Evidence: `docs/features/milestone-6-onboarding-feed/evidence/part-1/` of the main checkout (git-ignored). File names below are in that folder

## Verdict

**Ready. AC-39, AC-40 and AC-43 pass, and so do T-1 to T-6.** No test and no picture comparison failed. Two flows, `save` and `collections`, stopped at their first check on `Pixel_10_Pro_XL`, because that emulator already held two saved designs. Both passed on `Motif_No_Model`, where nothing was saved.

## Criteria

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-39 | **PASS** | `ThemeTextsFileTest` (4 tests, computer and iOS simulator): the 12 themes with 6 sets for each of their templates, the slots of each template with no repair by the validator of the app, no set twice, the words. `ThemeTextsDocumentTest` (1 test, computer): `docs/theme-texts.md` is equal to what the file makes, with a numbered row for every set | `check.txt`, `check-results/data_design/` |
| AC-40 | **PASS** | `PresetsFileTest` (5 tests, computer and iOS simulator): each tone has 3 palettes, no two are the same, and the text of every palette can be read with every style | `check-results/data_design/` |
| AC-43 | **PASS** | The command of the plan drew 13 files. All 13 are byte-identical to those in `evidence/theme-texts/` of the main checkout, which the developer read. All 13 were opened: each theme has rows 1 to 6 with the sample card and the buttons, the sheet "music player card" has its 6 sets, each in a sans and a mono column, and each row has its name. No sheet is tracked by git or among the picture baselines. The developer's OK is noted in the plan | `theme-texts/`, `sheets.txt`, `sheets-result.xml`, `sheets-compare.txt` |

## Test cases

| ID | Result |
|---|---|
| T-1 | **PASS**, on the computer and the iOS simulator |
| T-2 | **PASS**, both |
| T-3 | **PASS**, both |
| T-4 | **PASS**, both |
| T-5 | **PASS**. With the variable: 13 sheets. Without it, in `check`: the test is skipped, and `verifyRoborazziDebug` passes |
| T-6 | **PASS**, on the computer |

## Test runs

| Command | Result | Time |
|---|---|---|
| `./gradlew check --rerun-tasks --continue`, no simulator booted | BUILD SUCCESSFUL, 1555 of 1555 tasks run | 2 min 4 s |
| `./gradlew verifyRoborazziDebug` | 253 compared, 253 unchanged. 46 of 525 tasks run, the test tasks of the pictures among them | 51 s |
| `./gradlew verifyRoborazziIosSimulatorArm64` | 253 compared, 253 unchanged, the nine iOS test tasks of the pictures ran. 76 of 390 tasks run | 5 min 45 s |
| `python3 -m unittest discover -s scripts -p "test_*.py"` | 36 passed | |
| The command of the sheets, with a folder of the evidence | BUILD SUCCESSFUL, 1 test, not skipped | 8 s |
| `./gradlew :app:assembleDebug`, for the Android flows | BUILD SUCCESSFUL | 3 s |

## Tests per module

| Module | Computer | iOS simulator |
|---|---|---|
| `:app` | 10 | 0 |
| `:architecture-tests` | 181 | 0 |
| `:core:database` | 47 | 33 |
| `:core:datastore` | 0 | 1 |
| `:core:designsystem` | 43 | 14 |
| `:core:navigation` | 21 | 0 |
| `:core:render` | 52, 1 skipped | 18 |
| `:core:ui` | 47 | 4 |
| `:data:design` | 87 | 85 |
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
| **Total** | **1605** | **901** |

0 failed. The one skipped test is `ThemeTextSheetsTest`, as the plan says, so 1604 passed on the computer. Against the report of the layer folders, `:core:render` went from 51 to 52, and `:data:design` from 81 to 87 and from 80 to 85.

## Flows

The number is the count of completed lines in the output of Maestro. All are debug builds.

| Flow | Android | iOS |
|---|---|---|
| `smoke` | Pixel, 13 | iPhone, 13 |
| `slider` | Pixel, 15 | iPhone, 13 |
| `slider-ends` | Pixel, 49 | iPhone, 55 |
| `blur` | Pixel, 17 | iPhone, 19 |
| `shuffle` | Pixel, 61 | iPhone, 64 |
| `save` | No_Model, 46, second run | iPhone, 48 |
| `collections` | No_Model, 65, second run | iPhone, 68 |
| `appearance` | No_Model, 37 | iPhone, 38 |
| `ai-models` | No_Model, 14 | iPhone, 14 |
| `choose-model` | No_Model, 22 | iPhone, 22 |
| `panes` | No_Model, 24 (window 1280x800, density 160, reset after) | iPad, 26 |
| `engine-reuse` | Pixel, 12 | iPhone with the model file, 12 |
| `model-benchmark` | Pixel, 9 | iPhone with the model file, 9 |
| `turn-ios` | | iPhone, 40, and iPad, 40 |
| `database-error-ios`, `start-fresh-ios` | | Passed in `scripts/ios_error_screen.sh`, which also runs `smoke`. 16 files compared, none changed on the error screen |

- Outputs: `android/`, `ios-iphone/`, `ios-ipad/`, `ios-error-screen.txt`, `ios-error-screen-files/`.
- The crash logs of both emulators are empty.
- The four pictures of `blur.yaml` were looked at: on both platforms the edge behind the glass is soft at 24 dp and sharp at 0 dp.
- The result files of the benchmark were not read. No criterion of this part uses them.

## Run twice

`save` and `collections`. On `Pixel_10_Pro_XL` their check "Nothing saved yet" failed. The emulator held two saved designs from before this run, "Tidal Glass" and "Lemon Press" (`android/pixel-library-has-saves.png`, `android/save-first-run-debug/`, `android/collections-first-run-debug/`). `flows.md` asks for a device with nothing saved, and the data of the app there must not be cleared. The second run of each was on `Motif_No_Model` and passed. So neither flow ran to its end on `Pixel_10_Pro_XL`, the emulator that `flows.md` names for them.

## Problems found

None in the app.

## Devices

| Device | Left as |
|---|---|
| `Pixel_10_Pro_XL` | Shut down. The debug build was installed over the old one with `install -r -t`, nothing cleared or uninstalled. The model file has 2,481,831,936 bytes before and after. The two saved designs were not touched. The two engine flows added benchmark results |
| `Motif_No_Model` | Shut down. It held a release build with another signing key, so the app was uninstalled, the debug build installed and its data cleared before `choose-model`. It holds no model file. The window size and density are reset |
| The simulators of this run | Shut down and deleted. None is booted |

Both emulators were started with `-no-snapshot`. The model file for the iPhone simulator was copied with `cp -c` from `models/` of the main checkout, and went with the simulator.

## Not covered

- No physical phone and no real iPhone or iPad.
- The flows ran on debug builds. No release build with R8 was made: the plan does not ask for one.
- The line breaks of the texts on iOS, whose fonts differ. The sheets are drawn on Android only, and `design.md` leaves this out.
- No screen shows the new texts and words yet, so no flow reaches them. No flow checks that Shuffle picks one of the 14 new palettes.
- No frame times and no start time: the part changes no screen.

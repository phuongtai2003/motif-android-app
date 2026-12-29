# Milestone 6, part 2: a Feed that grows, test report

- 29 December 2026. Code: `2546e7d9` on `milestone-6/2o-reports`, compared with `33636846`. Step 28 of the plan
- Tester: Claude, did not plan or build the change
- Devices: the emulators `Motif_No_Model` (port 5556) and `Pixel_10_Pro_XL` (port 5554), Android 17 (API 37), without a window, and simulators made for this run on iOS 27.3 (iPhone 18 Pro, iPad Pro 13-inch (M5), and the one of `scripts/ios_error_screen.sh`). No phone was connected
- Evidence: `docs/features/milestone-6-onboarding-feed/evidence/part-2/` of the main checkout (git-ignored). File names below are in that folder

## Verdict

**Ready. All 16 criteria pass, and so do T-1 to T-21.** No test, no picture comparison and no flow failed, and nothing ran twice. One small problem was found that no criterion covers: a screen reader says "20 designs added" again after each turn.

## Criteria

"Both" means on the computer and on the iOS simulator. The number of tests is the one of the whole class.

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-16 | **PASS** | `ComboPickerTest` (4 tests, both): 1,000 picks with a heavy style, tone and theme, even templates, never the same twice in a row | `check-results/domain_taste/` |
| AC-17 | **PASS** | `NewTokensTest` (6 tests, both): radius, space and the press. `NewDesignsTest` (3 tests, both): the validator repairs nothing | `check-results/domain_taste/`, `check-results/data_design/` |
| AC-18 | **PASS** | `PagePlanTest` (9 tests, both), `NewDesignsTest`, and `RoomDesignRepositoryTest` (25 tests, both) for the source `SHUFFLE` | the same two folders |
| AC-19 | **PASS** | `ComboPickerTest`: the first repeat after 9, 6 and 3 designs. `NewDesignsTest`: no repeat in a page while there is another choice. On the emulator one quick mix made a Feed of 10 into one of 30 | `check-results/`, `T-21/7-new-names-after-mix.txt` |
| AC-20 | **PASS** | `FeedScreenTest` (28 tests, computer), and seen on both platforms: "All", "Cards" and "Buttons", the selected one with a check | `check-results/feature_feed_impl/`, `T-21/5-new-build-first-screen.png`, `ios-iphone/quick-mix-end.png` |
| AC-21 | **PASS** | `quick-mix` on both platforms: "Buttons" shows no card, also after a quick mix. By hand on the emulator: "Buttons" is still selected after a turn | `android/quick-mix-1.txt`, `ios-iphone/quick-mix-1.txt`, `android/manual/AC-21-*.png` |
| AC-22 | **PASS** | `RoomDesignRepositoryTest` and `DesignDaoTest` (15 tests, both): 40 designs first, then 20 with each step, and all 200 in order at the end | `check-results/data_design/`, `check-results/core_database/` |
| AC-23 | **PASS** | `quick-mix` on both platforms: six taps, and the last design stays on the screen each time. `FeedViewModelTest` (28 tests, both): a second tap while it works adds nothing. `PagedDesignGridTest` (13 tests, computer): the footer is over all columns | `android/quick-mix-1.txt`, `ios-iphone/quick-mix-1.txt`, `T-21/6-*.png`, `T-21/7-*.png` |
| AC-24 | **PASS** | `FeedViewModelTest`, and by hand on the emulator: after a scroll to the end the older install still had its 10 designs | `T-21/5-new-names-before-mix.txt` |
| AC-25 | **PASS** | `quick-mix` on a cleared app in airplane mode: Feed has designs. `FeedViewModelTest`: an empty Feed or type makes one page, and only one | `android/quick-mix-1.txt`, `android/airplane.txt` |
| AC-28 | **PASS** | `quick-mix` on both platforms, after five mixes: the picture of Feed is the same after a turn and after Detail. `PagedDesignGridTest`: 200 designs, another number of columns, a screen that is made again | `android/quick-mix-1.txt`, `ios-iphone/quick-mix-1.txt`, `check-results/core_ui/` |
| AC-29 | **PASS** | `panes` on the emulator and the iPad. By hand on the emulator: "Buttons" hides the selected card, Detail keeps it, no cell has the outline, and with "All" the outline is back | `android/panes-1.txt`, `ios-ipad/panes-1.txt`, `android/manual/AC-29-*.png` |
| AC-41 | **PASS** | `PagePlanTest`: two words from the right lists, none longer than 8 letters | `check-results/domain_taste/` |
| AC-26, a quick mix and a Feed that fills itself | **PASS** | Only with tests and pictures: `RoomDesignRepositoryTest` (full disk, no row), `FeedViewModelTest` ("Retry" adds the page), `FeedScreenTest` (the line and "Retry") and the pictures `mixFailed*`. Not tried with a full disk on a device | `check-results/` |
| AC-32, a new install and "Start fresh" | **PASS** | `EncryptedDesignStorageTest` (5 tests, both): the storage writes no row. `start-fresh-ios` leads to a Feed with designs. T-21: an existing install keeps its samples, first in Feed | `check-results/data_design/`, `ios-error-screen.txt`, `T-21/` |
| AC-35, Feed | **PASS** | The 58 pictures of Feed on each platform match. All 64 pictures of the footer and the failure were looked at: no text and no control is cut. At 1280 dp Feed is a pane of 600 dp, which has its own pictures, and it was seen in a 1280 x 800 window on the emulator | `AC-35/`, `picture-counts-*.txt`, `android/manual/AC-29-1-first-selected.png` |

## Test cases

| ID | Result |
|---|---|
| T-1, T-2 | **PASS**, both |
| T-3, T-5 | **PASS**, on the computer |
| T-4 | **PASS**. `SelectFirstDesignTest` (3 tests) on the computer, `FeedViewModelTest` on both |
| T-6 to T-14, T-16, T-17 | **PASS**, both |
| T-15 | **PASS**. `FeedScreenTest` on the computer, the pictures on both |
| T-18 | **PASS**, on Android and on iOS |
| T-19 | **PASS**, 32 pictures on each platform |
| T-20 | **PASS**, in the same run as T-18 on Android. Airplane mode was on before and after the flow, and the network could not be reached |
| T-21 | **PASS**, see below |

**T-21, step by step** (`T-21/`), on `Motif_No_Model`:

1. The debug build of part 1 (`6e91ae0c`) on a clean app shows its ten samples. "Slow Harbor" was saved.
2. The new build was installed over it with `install -r`. The ten samples are first and in the same order, and the save is there, in Feed and in Library.
3. "Quick mix" adds 20 designs after them, at places 11 to 30.
4. After a second quick mix and a scroll to the end, "Buttons" and then "All" show real designs, and no empty cards. Before that only the background shows, for about 0.2 seconds with "Buttons" and 0.3 with "All". This was read from a video, on an emulator with a simulator running beside it. It says nothing about a phone.
5. After a save in Detail, the way back to Feed shows the real cards from the first frame on, and the design has its save mark.

## Test runs

| Command | Result | Time |
|---|---|---|
| `./gradlew check --rerun-tasks --continue`, no simulator booted | BUILD SUCCESSFUL, 1601 of 1601 tasks run | 3 min 36 s |
| `./gradlew verifyRoborazziDebug` | 289 compared, 289 unchanged | 59 s |
| `./gradlew verifyRoborazziIosSimulatorArm64`, no simulator booted, Android flows beside it | 289 compared, 289 unchanged | 7 min 30 s |
| `python3 -m unittest discover -s scripts -p "test_*.py"` | 36 passed | |
| `./gradlew :app:assembleDebug` | BUILD SUCCESSFUL | 2 s |
| `scripts/run_ios.sh`, for the iPhone and for the iPad | Built, installed and started | 57 s and 45 s |
| `scripts/ios_error_screen.sh` | Passed. 16 files compared, none changed on the error screen | 2 min 4 s |

## Tests per module

| Module | Computer | iOS simulator |
|---|---|---|
| `:app` | 10 | 0 |
| `:architecture-tests` | 181 | 0 |
| `:core:database` | 53 | 39 |
| `:core:datastore` | 0 | 1 |
| `:core:designsystem` | 43 | 14 |
| `:core:navigation` | 21 | 0 |
| `:core:render` | 52, 1 skipped | 18 |
| `:core:ui` | 60 | 4 |
| `:data:design` | 94 | 92 |
| `:data:generation` | 163 | 149 |
| `:data:settings` | 8 | 8 |
| `:domain:design` | 105 | 105 |
| `:domain:generation` | 113 | 113 |
| `:domain:settings` | 2 | 2 |
| `:domain:taste` | 25 | 25 |
| `:feature:benchmark:impl` | 35 | 19 |
| `:feature:detail:impl` | 214 | 89 |
| `:feature:feed:impl` | 120 | 86 |
| `:feature:library:impl` | 149 | 93 |
| `:feature:settings:impl` | 185 | 89 |
| `:shared` | 96 | 50 |
| **Total** | **1729** | **996** |

0 failed. The one skipped test is `ThemeTextSheetsTest`, which only draws when a folder is named, so 1728 passed on the computer. The report of part 1 had 1605 and 901.

## Flows

Completed lines in the output of Maestro, and the time. All are debug builds, and each flow passed on its first run.

| Flow | Android | iOS |
|---|---|---|
| `choose-model` | No_Model, 22, 36 s | iPhone, 22, 47 s |
| `smoke` | No_Model, 18, 22 s | iPhone, 18, 21 s |
| `slider` | No_Model, 37, 53 s | iPhone, 37, 72 s |
| `slider-ends` | No_Model, 66, 98 s | iPhone, 66, 134 s |
| `blur` | No_Model, 40, 40 s | iPhone, 41, 58 s |
| `shuffle` | No_Model, 96, 64 s | iPhone, 104, 99 s |
| `save` | No_Model, 55, 52 s | iPhone, 57, 58 s |
| `collections` | No_Model, 72, 88 s | iPhone, 75, 63 s |
| `appearance` | No_Model, 39, 73 s | iPhone, 40, 37 s |
| `ai-models` | No_Model, 16, 27 s | iPhone, 16, 27 s |
| `panes` | No_Model, 31, 22 s (window 1280x800, density 160, reset after) | iPad, 33, 37 s |
| `turn-ios` | | iPhone, 47, 47 s, and iPad, 47, 47 s |
| `quick-mix` | No_Model, 83, 151 s (cleared app, airplane mode) | iPhone, 81, 261 s |
| `engine-reuse` | Pixel, 12, 126 s | iPhone with the model file, 12, 85 s |
| `model-benchmark` | Pixel, 9, 62 s | iPhone with the model file, 9, 62 s |
| `smoke`, `database-error-ios`, `start-fresh-ios` | | In `scripts/ios_error_screen.sh`, 2 min 4 s for all |

- **From the first flow to the last: 32 min 44 s,** 19:33:22 to 20:06:06. The iOS flows could start only at 19:41:54, after the iOS pictures.
- Outputs: `android/`, `ios-iphone/`, `ios-ipad/`, each with a `flows.txt`, and `ios-error-screen.txt`.
- The crash logs of both emulators are empty.
- The four pictures of `blur` were looked at: the edge behind the glass is soft at 30 dp and sharp at 0 dp.

## Problems found

**"20 designs added" is said again after each turn.** Small, and only with a screen reader. The review suspected it, and `project-overview.md` names it as not tried.

- Steps: turn TalkBack on, tap "Quick mix" at the end of Feed, wait, turn the device, and turn it back.
- Expected: it is said once, after the quick mix.
- Actual: once after the quick mix, which is right. Then twice more after the turn to landscape, and twice more after the turn back.
- Likely cause: a turn makes the screen again while the state of the mix is still `ADDED`, so `DesignsAddedForScreenReader` (`FeedScreen.kt:89`) comes in as new. The state goes back only with another type or another mix.
- Evidence: `screen-reader/3-quick-mix-and-turn.mp4`, with the speech of TalkBack at the lower edge, and `screen-reader/3-captions.txt`, read from the video.

## Devices

| Device | Left as |
|---|---|
| `Motif_No_Model` | Shut down. It holds the new debug build over the one of part 1, with the ten samples, three quick mixes and two saved designs. So a release build needs an uninstall first. Airplane mode is off, window size and density are reset. TalkBack is off, and its settings were cleared |
| `Pixel_10_Pro_XL` | Shut down. The new debug build was installed with `install -r -t`, nothing was cleared or uninstalled. The model file has 2,481,831,936 bytes before and after. The two engine flows added benchmark results |
| The simulators of this run | Shut down and deleted. None is booted |

Both emulators were started with `-no-snapshot`, and the SHA-256 of the installed app was compared with the one of the build. The two emulators never ran at the same time.

## Not covered

- No physical phone and no real iPhone or iPad.
- The scroll speed of Feed on a phone, and how long the background shows there after a tap on a type.
- No release build with R8. Step 29 starts one.
- A full disk on a device, for AC-26.
- A real fold. Another number of columns is tested on the computer only.
- "20 designs added" with VoiceOver on iOS, and after a return from Detail on Android.
- The result files of the benchmark were not read. No criterion of this part uses them.

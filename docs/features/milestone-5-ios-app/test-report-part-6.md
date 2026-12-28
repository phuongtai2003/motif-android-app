# Milestone 5, part 6: Library, collections, panes and sheets on iOS, test report

- 28 December 2026, branch `milestone-5/6k-part-6-reports` at `4e98cac6`. The last code commit is `83f9724a`; after it only four documents changed. The state before the part is `e97b9f34`
- Tester: Claude, did not plan or build the part
- Devices: an iPhone 18 Pro and an iPad Pro 13-inch (M5) simulator made for this test, the one of `scripts/ios_error_screen.sh` (all iOS 27.3), and the emulator `Motif_No_Model` on port 5556 (window 1344x2992, density 480). No phone
- Evidence is in `evidence/part-6/end-of-part/`, which is git-ignored. File names below are in that folder
- **"Ran"** means the tester ran it now. **"Read"** means the tester read an output of somebody else

## Verdict

**Ready. All criteria of this part pass. No check of the project failed or was repeated.**

- **Tests (ran, from scratch):** 1555 passed on the computer and 781 on the iOS simulator, 0 failed, 0 skipped.
- **Pictures (ran):** 253 Android and 189 iOS pictures match their baselines.
- **Flows (ran):** iPhone 8 of 8, iPad 2 of 2, Android 11 of 11, and the error screen script, each at the first run.
- **The release app (ran):** starts, shows Library and opens a design, with an empty crash log.
- **Not run:** `engine-reuse` and `model-benchmark` (they need the model file on the developer's emulator).

## The full runs

| Run | Result | Time | File |
|---|---|---|---|
| `./gradlew check --rerun-tasks` | BUILD SUCCESSFUL, 1495 of 1495 tasks run | 2 min 54 s (20:02:13 to 20:05:07) | `check.txt`, `check-results/`, `test-counts.txt` |
| `./gradlew verifyRoborazziDebug` | 253 compared, 253 unchanged | 59 s (20:05:35 to 20:06:34) | `verify-android.txt`, `picture-counts-android.txt` |
| `./gradlew verifyRoborazziIosSimulatorArm64` | 189 compared, 189 unchanged | 5 min 52 s (20:06:47 to 20:12:39; Gradle says 5 min 51 s) | `verify-ios.txt`, `picture-counts-ios.txt` |
| `python3 -m unittest discover -s scripts` | 36 passed | under 1 s | `python-tests.txt` |

- The iOS picture run came right after `check`, so most compile outputs were there (328 tasks, 64 run). From an empty `build/` it takes longer. That was not measured.
- **Old result folders:** `feature/library/impl/build/` still holds `test-results/testDebugUnitTest` (146 tests) and `test-results/roborazzi/debug` (64 pictures) from before library became a shared module. `--rerun-tasks` does not remove them. They are left out of the numbers above.

## Criteria

| AC | Result | Proof | Limits |
|---|---|---|---|
| AC-18 | **PASS** | `save.yaml` on iPhone and Android. A walk on the iPhone: two designs saved, both there after a restart, the chip "harbor" leaves "Slow Harbor", the chip "ocean" leaves "Tidal Glass" (`looked/saved-after-restart.png`, `chip-harbor.png`, `chip-ocean.png`). `LibraryViewModelTest` 9 on both platforms | A tap on "All" to end a filter was not run on a device: the chip was outside the row after the swipe. A restart showed all again. No chip was tapped on Android |
| AC-19 | **PASS** | `collections.yaml` on iPhone and Android. A walk on the iPhone: the sheet, a swipe down closes it, the collection after a restart, "Remove from saved?", "Delete", and the design is still in "Saved" (`looked/sheet.png`, `sheet-closed.png`, `collection-after-restart.png`, `ask-before-leaving.png`, `delete-dialog.png`, `saved-after-delete.png`) | |
| AC-22 | **PASS** | `panes.yaml` on the iPad. A walk on the iPad: rail, "Saved" beside Detail with the first design selected by itself, portrait and landscape (`looked/feed-panes.png`, `saved-panes-portrait.png`, `saved-panes-landscape.png`) | One window size in each orientation. The limit of 840 dp was not tried on a simulator |
| AC-23 | **PASS** | `turn-ios.yaml` on iPhone and iPad. A walk on both with a picture before, during and after each turn: the scrolled Feed, then the open design with Template unlocked and new values (`looked/1-…` to `6-…`, `ipad-1-…` to `ipad-6-…`) | The values were changed by Shuffle, not by a dragged slider. On the iPad, Feed scrolls only a little |

Shown for this part, completed later:

| AC | Result for this part | What is shown | What is left |
|---|---|---|---|
| AC-10 | **PASS** | On both platforms: domain tests design 105, generation 113, settings 2. ViewModels of Feed 7, Detail 40, start 27, Library 29 | The ViewModels of Settings and of the benchmark run on the computer only |
| AC-33 | **PASS** | 80 new iOS pictures, 189 in all, each with an Android picture of the same name (ran). The iOS comparison passed. `reasonsWithoutIosPicture` is empty | 64 of the 253 come later. That each new picture was looked at once is the builders' statement; the tester looked at three pairs |
| AC-34 | **PASS** | 8 of the 13 flows pass on iOS: smoke, slider, slider-ends, blur, shuffle, save, collections, panes | The other 5 are for Android only until part 7 |

No picture of this part shows something that iOS does not have.

The three pairs looked at are `PaneShellScreenshotTest.width840Light`, `AddToCollectionSheetScreenshotTest.collectionsDark` and `LibraryScreenScreenshotTest.emptyDark`. Each pair looks the same, apart from small differences of font drawing and of height.

## Test cases

| ID | Result | How |
|---|---|---|
| T-1 | **PASS** | Ran: library 146, `:shared` 96 and `:app` 10 (106), architecture 148 (139 before the part) |
| T-2 | **PASS** | Ran: `verifyRoborazziDebug`. From `e97b9f34` the Android pictures are 80 renames at 100%, none changed (`pictures-git.txt`) |
| T-3 | **PASS** | Ran: the four ViewModel tests of library, 9, 4, 10 and 6 (29), on both platforms (`test-classes.txt`) |
| T-4 | **PASS** | Ran: iOS comparison, library 64 and `:shared` 20 unchanged. The look at each new picture is the builders' |
| T-5 | **PASS** | Ran: `PictureRulesTest` 3, no reason left |
| T-6 | **PASS** | Ran: `save.yaml` on iPhone and Android |
| T-7 | **PASS** | Ran: `collections.yaml` on iPhone and Android, with 40 typed characters stopping at 30 |
| T-8 | **PASS** | Ran: `panes.yaml` on the iPad, and on Android |
| T-9 | **PASS** | Ran: `DesignGridTest` 28 |
| T-10 | **PASS** | Ran: `turn-ios.yaml` on iPhone and iPad |
| T-11 | **PASS** | Ran: 100 characters on the clipboard of the simulator, "Paste" after "Jazz": still "Jazz", "4/30" (`looked/paste-menu.png`, `after-paste-100.png`) |
| T-12 | **PASS** | Ran: `EncryptedDesignStorageTest` 10 on both platforms |
| T-13 | **PASS** | Ran: `NavKeysTest` 1 on iOS |
| T-14 | **PASS** | Ran: the architecture tests, which hold the planted faults of the rules. Read: the security report planted its own, and found gaps beyond the plan (its notes 2 and 3) |

## Flows

The number is the count of completed lines in the output of Maestro. All ran once.

| Device | Flow and steps |
|---|---|
| iPhone 18 Pro (`ios-iphone/`) | smoke 13, slider 13, slider-ends 55, blur 19, shuffle 64, save 48, collections 68, turn-ios 40 |
| iPad Pro 13-inch (`ios-ipad/`) | panes 24, turn-ios 40 |
| `Motif_No_Model`, debug build (`android/`) | choose-model 22 (after `pm clear`), smoke 13, slider 15, slider-ends 49, blur 17, shuffle 61, save 46, collections 65, appearance 30, ai-models 14, panes 24 (window 1280x800, density 160, reset after) |
| The simulator of the script (`ios-error-screen.txt`) | smoke, database-error-ios, start-fresh-ios. No file changed on the error screen apart from the shader cache, 15 files compared |

The crash log of the Android runs is empty (`android/crash-log-debug.txt`). The flows of the three devices ran side by side, and none timed out.

## The release app

- `app-release.apk` as the security tester built it (77,327,107 bytes, SHA-256 `dc9097bf…2d532`), a copy signed with the debug key of the Mac, installed with `install -r` over the debug build (`release/setup.txt`).
- Feed, the empty Library, a saved design in Library and its Detail, each with a screenshot (`looked/release-1-feed.png` to `release-4-detail.png`). The save mark was taken away again.
- The crash log has 0 bytes, and the whole log has no "FATAL EXCEPTION", "Fatal signal" or ANR of the app (`release/`).
- The debug build was installed again after it.
- This closes "Not proven" 1 of the review.

## What failed or was retried

No test, picture comparison or flow of the project failed.

The tester's own walks on the iPhone (temporary flows, copied to `walk-flows/`) failed four times before they passed. All four were faults of those flows, not of the app. They ran on the same simulator with the same build.

| Run | What happened | Cause |
|---|---|---|
| `walk-saved` | "ocean" not found | The chip was outside the row. The tester's flow did not swipe the row |
| `walk-collection` | "Nothing saved yet" not visible | The run before stopped early and left two designs saved |
| `walk-saved-rest` | "All" not found | The swipe back did not bring the first chip into the row |
| `walk-collection` | As the first time | The two designs were still saved |

Then `walk-saved-clean` removed the marks and `walk-collection` passed. The outputs are in `walk-iphone/`.

## Devices

| Device | What was done | Left as |
|---|---|---|
| The two simulators of the tester | Made, used | Deleted. The list of simulators is the same as before (`simulators-before.txt`, `simulators-after.txt`) |
| `Motif_No_Model` | Data cleared once, debug build of this code, release copy and debug build again, window changed for `panes` | Debug build, size 1344x2992, density 480, rotation 0. Default picks of `appearance`. Stopped |
| `emulator-5554` | Nothing | Not touched |

Time on devices was about 20 minutes. The budget of 15 is for one pull request; this is the run at the end of a part.

## Not verified

- **`engine-reuse` and `model-benchmark`** in this run.
- **A real iPhone or iPad,** and a release build of the iOS app.
- **VoiceOver** (decision 8 of the plan).
- **Dark mode in the running apps.** It is in the pictures only.
- **Two windows on the iPad.** Read: the security report tried it.
- **The problem of the review on the iPad** (a turn after a design left the list). Covered by `DesignGridTest` here, and read: the builders' run in `evidence/part-6/6j/`.
- **A scroll that ends in one step** ("Not proven" 2 of the review).
- **77 of the 80 new iOS pictures** were not looked at by the tester.

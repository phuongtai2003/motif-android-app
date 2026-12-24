# Milestone 2: final test report

- Date: 24 December 2026, 21:03 to 21:13 for the runs
- Commit: `90a6da6` on `milestone-2/6d-docs`, with pull requests 6a, 6b, 6c and 6d on top of `main` at `c9a8d98`
- Emulator: `Pixel_10_Pro_XL`, Android 17, 1344 x 2992, debug build. The installed file has the same checksum as the debug build of this commit. Device time: about 7 minutes (21:05:57 to 21:12:46)
- Phone: vivo V2352A, Android 16, release build. Only the coordinating session used it, for the frame times. The developer said yes to it on 24 December 2026
- Tester: Claude (Opus 5.6), did not build the feature
- Evidence: `evidence/part-6/` is git-ignored, so the links only open in a local checkout

## Verdict

**Ready.** All 48 criteria are PASS. No criterion is FAIL, INCONCLUSIVE or waiting.

- All 497 tests ran again from scratch and passed. All 121 pictures match their baselines. All five flows passed on the first run.
- The three faults fixed in part 6 are fixed: AC-46, AC-47 and AC-48.
- On the phone 99.2% ("Blur"), 100% ("Corner radius") and 98.6% (Feed) of the frames are within 32 ms. The limit is 90%.
- One small thing was seen that breaks no criterion: see "Problems found".

## Two assumptions

The coordinating session told the developer both, and there was no objection so far.

1. The new rule in `preferences.md` says to run all tests again at the last pull request of a part. "All tests" is read as the automatic tests. Checks by hand are carried over by the rule below.
2. `model-benchmark.yaml` is left out of "every flow". It belongs to Milestone 0, needs the model file and runs long.

## How a result was reached

| Word in the table | Meaning |
|---|---|
| Ran again | An automatic test, a picture or a flow that ran in this session |
| New | Tested on the emulator or read in the code in this session |
| Carried (a) | Judged on pictures in a part report. Their baseline files did not change since that commit, and they match now |
| Carried (b) | The source files it rests on did not change since that commit |
| Carried (c) | They changed, and the row says why the change cannot touch the criterion |

**The commits:** part 2 `1be360e` (still in the repository, but not in the history of this branch), part 3 `b58b397`, part 4 `43c17a5`, part 5 `e86bebc` and `a0e7ec8`.

**The commands:** `git log --oneline <commit>..HEAD -- <files>` for (b) and (c), and `git diff --name-status <commit>..HEAD -- '*/src/test/screenshots/*'` for (a). Commands and output: [carry-over](evidence/part-6/test/carry-over.txt). What they show:

| Since | Result |
|---|---|
| `a0e7ec8` and `e86bebc` | No old baseline changed. Two new ones came in 6a |
| `a0e7ec8` | 0 commits on the code of Feed, Detail, the test screen, `:core:designsystem` and `:core:render`, and on `ThemeList.kt`, `PreviewTile.kt`, `Appearance.kt` and `MainViewModel.kt` |
| `43c17a5` | 0 commits on `ColorPicker.kt`, `ColorRow.kt`, `ColorTracks.kt`, `ControlPanels.kt`, `DetailScreen.kt`, `DetailViewModel.kt`, `DetailUiState.kt`, `LowWindow.kt` and `EdgeSafeSlider.kt`. No picture of Detail changed |
| `b58b397` | 0 commits on `ColorClouds.kt`, `FeedDesignCard.kt`, `DetailTopBar.kt`, `Stage.kt`, `Panel.kt`, `PromptPanel.kt`, the test screen, the templates and the architecture tests. 1 commit on `FeedScreen.kt`: the Appearance button |
| `1be360e` | `FeedDesignCard.kt`: one line differs, the color of the card |

What part 6 itself changed in the app: how a pick is stored and read, a snackbar on Appearance, and the call that tells Android the mode, with `configChanges="uiMode"`. The criteria that rest on this got a fresh look.

## Criteria

### Look

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-1 | PASS | Ran again: `GlassRulesTest`. New: the blur functions and `Modifier.blur` are named only in `:core:designsystem` and `:core:render`, and Appearance uses `Card` and `Scaffold`. Carried from part 3 (b) for the measured panel colors of Feed, Detail and the test screen | [run](evidence/part-6/test/check-test-counts.txt), [Appearance](evidence/part-6/test/AC-12-21-screens.png) |
| AC-2 | PASS | Ran again: `GlassRulesTest`. Part 3 showed that it can fail, and the test did not change since (b) | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-3 | PASS | Ran again: the 18 template pictures match. `git log e97dc00..HEAD` on their baselines is empty. `e97dc00` is the last commit before Milestone 2 | [run](evidence/part-6/test/verify-test-counts.txt), [git](evidence/part-6/test/carry-over.txt) |
| AC-4 | PASS | Carried from part 5 (b) for Feed, Detail and the test screen. New for Appearance: the only control-like part that 6a added is the stock `Snackbar`, as `design.md` says | Code |
| AC-5 | PASS | Carried from part 3 (b): `FeedDesignCard.kt` and `Stage.kt` did not change. The pictures match | [run](evidence/part-6/test/verify-test-counts.txt) |
| AC-6 | PASS | Ran again: `MotifTypographyTest`. Carried from part 5 (b). There is still one font file, and it did not change | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-7 | PASS | Ran again: `AppearanceScreenTest`, `ChoiceButtonsTest` and `SwatchButtonTest`. New: seen on the emulator, with check mark and shape | [screens](evidence/part-6/test/AC-12-21-screens.png) |
| AC-28 | PASS | Carried from part 3 (c): Feed only got the Appearance button, which has a sticker shape too. New: seen on Feed. The pictures of Feed and Detail match | [Feed](evidence/part-6/test/AC-48-screens.png) |
| AC-29 | PASS | Carried from part 4 (a), pictures `landscapeKeyboardLight` and `landscapeKeyboardDark`, and (b) for the code of Detail. Ran again: `DetailScreenTest` | [run](evidence/part-6/test/verify-test-counts.txt) |
| AC-30 | PASS | Carried from part 5 (b): `PreviewTile.kt` did not change. Ran again: `AppearanceScreenTest`. New: a pick changed its tile on the emulator | [screens](evidence/part-6/test/AC-10-41-screens.png) |
| AC-31 | PASS | Ran again: `ExperimentalRulesTest`. New: a search finds the opt-in in `ExperimentalMaterial.kt` only | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-32 | PASS | Carried from part 2 (c): the card only got another color, Feed only the clouds and a button. Ran again: `FeedScreenTest` and the pictures. New: Feed on the emulator shows each design above its title, from edge to edge of the preview | [Feed](evidence/part-6/test/AC-10-41-screens.png) |
| AC-34 | PASS | Carried from part 3 (c): since then the menu got other colors, and the top bar hides with the keyboard open on a low window. Neither changes what the buttons do. Ran again: the tests of Copy, its menu, Expand, Collapse and Back in `DetailScreenTest` | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-35 | PASS | Ran again: `FeedScreenTest` checks the number of columns by width | [run](evidence/part-6/test/check-test-counts.txt) |

### Background of Feed

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-41 | PASS | Ran again: `ColorCloudsTest` in all eight schemes. Carried from part 3 (b) for the clouds. New: "Dynamic" on Feed in light and in dark mode, which no part had seen | [Feed with "Dynamic"](evidence/part-6/test/AC-10-41-screens.png) |
| AC-42 | PASS | Ran again: `ColorCloudsTest`, at least 4.5 to 1 on every spot in all eight schemes. It checks the color that the flask has. The icon of the Appearance button stands on the button's own color | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-43 | PASS | Carried from part 3 (c): the only change of `FeedScreen.kt` is one more button in the bar. The scrolled pictures match. New: Feed scrolled on the emulator, the cards end below the bar | [scrolled](evidence/part-6/test/AC-43-feed-scrolled.png) |
| AC-44 | PASS | Carried from part 3 (b) for clouds and cards. The pictures of Feed changed with the new button in part 5. All 22 were looked at there and match now | [run](evidence/part-6/test/verify-test-counts.txt) |
| AC-45 | PASS | New: 0 frames in 5 seconds at the top and 0 when scrolled. One swipe gave 42 frames, so the counter works | [counts](evidence/part-6/test/AC-45-frames-at-rest.txt) |

### Color picker and sliders in Detail

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-36 | PASS, for up to four sliders at one edge (decision 19) | Ran again: `slider-ends.yaml` and `EdgeSafeSliderTest`. Carried from part 4 (b) for the swipe from the edge that still goes back | [flow](evidence/part-6/test/flow-slider-ends.txt) |
| AC-37 | PASS | Ran again: `ColorPickerTest` and `ColorTracksTest`. Carried from part 4 (a), pictures of the open picker | [run](evidence/part-6/test/verify-test-counts.txt) |
| AC-38 | PASS | Ran again: `ColorPickerTest` and `DetailViewModelTest`. Carried from part 4 (b) for the picker, and (c) for `SwatchButton.kt`: it only got an icon for a swatch that is not picked, and Detail does not use it | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-39 | PASS | Ran again: the same tests. Carried from part 4 (a), pictures `colorEditorLight` and `colorEditorDark`, and (c) as in AC-38 | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-40 | PASS | Ran again: the two heading tests in `ColorPickerTest`. Carried from part 4 (b) | [run](evidence/part-6/test/check-test-counts.txt) |

### Themes

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-8 | PASS | Ran again: `ColorSchemesTest`, all eight schemes | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-9 | PASS | Ran again: `AppearanceScreenTest`. New: both lists read on the emulator, in the right order | [tree](evidence/part-6/test/AC-18-tree.txt) |
| AC-10 | PASS | Carried from part 5 (c): there the wallpaper itself was changed. The code that makes the colors did not change, and `MotifApp.kt` only got another name for a value. New: with "Dynamic" and Appearance open, a new color of Android's wallpaper palette changed the main color of the app from `#8C4F3D` to `#8A5033`, in the same activity. See the note below. Not a default: `DataStoreAppearanceRepositoryTest` | [screens](evidence/part-6/test/AC-10-41-screens.png), [activity](evidence/part-6/test/AC-10.txt) |
| AC-11 | PASS | Ran again: `DataStoreAppearanceRepositoryTest` with nothing stored | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-12 | PASS | New (T-7): Dark, Light and System picked with a recording. The whole app changes from one frame to the next. With System it followed the phone to dark and back. The process and the activity record were the same in all six readings | [activity](evidence/part-6/test/AC-12-activity.txt), [frames](evidence/part-6/test/AC-12-frames.png), [video](evidence/part-6/test/AC-12-picks.mp4) |
| AC-13 | PASS | Ran again: `AppearanceTest`, `MainViewModelTest` and `AppearanceViewModelTest`. New: Light shows Lime Soda and Dark shows Blueberry | [screens](evidence/part-6/test/AC-12-21-screens.png) |
| AC-14 | PASS | Ran again (T-6): `appearance.yaml` stops the app and finds Dark and Blueberry again. The unit test does it for all three picks | [flow](evidence/part-6/test/flow-appearance.txt) |
| AC-15 | PASS | New (T-5): one cold start with Dark and Blueberry stored and the phone in light mode. All 51 frames were read with a script, which takes the colors of the app and of the icons, and the 21 frames around the first app frame were looked at too. None shows the app in a light theme | [frames](evidence/part-6/test/AC-48-screens.png), [values](evidence/part-6/test/AC-48-frames.txt), [video](evidence/part-6/test/AC-48-cold-start.mp4) |
| AC-16 | PASS | Ran again: `DataStoreAppearanceRepositoryTest`. "PAPER" gives Lime Soda, and the other list keeps its pick | [run](evidence/part-6/test/check-test-counts.txt) |

**Note on AC-10.** The palette was changed with Android's own theme setting and not with a new wallpaper image. The emulator's palette was already orange-brown, so the step is small. The large step, from blue-gray to orange, is in the report of part 5.

### Appearance screen

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-17 | PASS | Ran again: `appearance.yaml` opens Appearance from Feed. The flow goes back with the button, and the Back key was used by hand | [flow](evidence/part-6/test/flow-appearance.txt) |
| AC-18 | PASS | New: three groups, each with its pick marked. Ran again: `AppearanceScreenTest` | [tree](evidence/part-6/test/AC-18-tree.txt), [screens](evidence/part-6/test/AC-12-21-screens.png) |

### Motion, access and sizes

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-19 | PASS | New: every animation in the code takes its spec from `motionScheme`, and there is no `tween`, `spring`, `snap` or `keyframes`. Carried from part 5 (c) for "Remove animations": part 6 added no animation of its own, only the stock snackbar | [specs](evidence/part-6/test/AC-19-specs.txt) |
| AC-20 | PASS | Ran again: the touch target tests of Feed, Detail and Appearance, and the slider texts. Carried from part 5, round 2 (b). The snackbar has nothing to tap | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-21 | PASS | New: dark on a light phone and light on a dark phone, the icons can be read. Ran again: the tests for the bars and the cutout. Carried from part 5 (c) for three buttons, landscape and the ends of the screens: part 6 did not change what lies under a bar | [screens](evidence/part-6/test/AC-12-21-screens.png) |
| AC-22 | PASS | Ran again: the size pictures of the three screens match. Carried from parts 3 to 5 (a). The pictures of Feed were all looked at in part 5 | [run](evidence/part-6/test/verify-test-counts.txt) |
| AC-23 | PASS | Ran again: `ColorThemeScreenshotTest`, eight pictures, one for each own theme in each mode | [run](evidence/part-6/test/verify-test-counts.txt) |

### Kept from Milestone 1

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-24 | PASS | New (T-8), measured by the coordinating session on the vivo, frames counted by me: "Blur" 99.2% and "Corner radius" 100% within 32 ms | [counted](evidence/part-6/test/AC-24-33-frames-counted.txt) |
| AC-33 | PASS | New (T-9), the same way: 98.6% within 32 ms | [counted](evidence/part-6/test/AC-24-33-frames-counted.txt) |
| AC-25 | PASS | Ran again (T-10, T-11): all unit and architecture tests, and all five flows | [flows](evidence/part-6/test/flows.txt), [tests](evidence/part-6/test/check-test-counts.txt) |
| AC-26 | PASS | New: the merged release manifest of this commit asks only for the app's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. It has no `INTERNET`, so no network call is possible | `app/build/intermediates/merged_manifest/release/` |

### Docs

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-27 | PASS | New (T-13), see below | [names](evidence/part-6/test/AC-27-doc-names.txt), [users](evidence/part-6/test/AC-27-designsystem-users.txt) |

- **The new look:** `conventions.md` has the Theme rule with opaque surfaces and a rule for the shared components. `project-overview.md` describes the modules, Appearance and the fixes of part 6. `motif.md` describes the look in F15 and says that the app's own screens have no glass panels.
- **Names:** a script looked for every name in backticks in the repository. What it did not find is a placeholder (`XxxScreen`), a Gradle task, an outside name, or something planned that the text marks as planned.
- **The module diagram** agrees with the Gradle files. What it leaves out is what its text says it leaves out.
- **`:core:designsystem`:** `GlassSurface`, `MotifBackground` and `MotifColorThemes` are only in old plans and requirements. Every public function, icon, string and sticker shape is in use.
- **Not counted as a fault:** the old test counts and frame times in `project-overview.md`, and Milestone 2 without its tick in `motif.md`. Step 16 of the plan sets them after this report.

### Faults fixed in part 6

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-46 | PASS | Ran again: T-1, T-2 and T-3. The two new pictures were looked at: the message is whole and above the navigation bar, and the stored picks are still marked | `saveFailureLight.png` and `saveFailureDark.png` in `feature/settings/impl/src/test/screenshots/` |
| AC-47 | PASS | Ran again: T-4 | [run](evidence/part-6/test/check-test-counts.txt) |
| AC-48 | PASS | New (T-5): the same cold start as AC-15. The icons are white in every frame that shows the splash screen or the app | [icons, frame by frame](evidence/part-6/test/AC-48-status-bar-frames.png) |

**Do the tests prove AC-46 and AC-47?** Yes, for these reasons:

- **AC-46.** T-1 uses a real DataStore with a folder in the place of the file. Storing the pick ends in an `IOException`, and the repository gives `Failed`. DataStore may already fail when it opens the file and not when it writes, but both go through the same `catch`. All three picks go through the same function. T-2 shows that the state keeps the stored picks and shows the failure. T-3 shows the message. No exception leaves the repository, so nothing closes the app.
- **AC-47.** T-4 uses a real file too. One and the same flow first gives the defaults and then Dark, after the folder was removed. The app has one single repository (`@Singleton`), so the flow of the app itself and that of Appearance both see the pick.

**The cold start in numbers (AC-15, AC-48).** The splash screen starts to grow over the home screen at 1.57 s of the recording and is dark (`#303030`). The first frame with the app in it is at 2.33 s. The splash screen has faded out at 2.48 s. During this the lightest part of the icons is always 254 or 255 of 255, on a dark background. In part 5 the icons were dark on dark for about 0.24 s.

## Test runs

| Run | Result |
|---|---|
| `./gradlew check --rerun-tasks` | BUILD SUCCESSFUL in 1 min 9 s. 626 of 626 tasks executed. With lint, format and ABI check |
| `./gradlew verifyRoborazziDebug` | BUILD SUCCESSFUL in 45 s. It ran the 326 tests of the six modules with screenshots again |
| `./gradlew assembleDebug :app:processReleaseMainManifest` | BUILD SUCCESSFUL |

**497 tests, 0 failed, 0 skipped. All 497 ran in this session:** every result file is from 21:03:50 to 21:04:42, after the start at 21:03:33. No run was repeated.

| Module | Tests | Of these, screenshots |
|---|---|---|
| `:app` | 4 | |
| `:domain:design` | 47 | |
| `:domain:generation` | 57 | |
| `:domain:settings` | 2 | |
| `:data:design` | 23 | |
| `:data:generation` | 8 | |
| `:data:settings` | 8 | |
| `:core:designsystem` | 30 | 12 |
| `:core:render` | 47 | 18 |
| `:core:navigation` | 3 | |
| `:feature:feed:impl` | 41 | 22 |
| `:feature:detail:impl` | 152 | 45 |
| `:feature:benchmark:impl` | 26 | 4 |
| `:feature:settings:impl` | 30 | 20 |
| `:architecture-tests` | 19 | |
| **All** | **497** | **121** |

These are 9 more than in part 5: 2 in `:app`, 3 in `:data:settings` and 4 in `:feature:settings:impl`.

- **Screenshots:** all 121 pictures are "unchanged" against the 121 baselines. The two new ones were looked at once.
- **Lint:** 0 errors, 4 warnings: 3 in `:app` and 1 in `:feature:benchmark:impl`.

| Flow | Result | Time |
|---|---|---|
| `smoke.yaml` | 11 of 11 steps | 14 s |
| `slider.yaml` | 13 of 13 steps | 35 s |
| `blur.yaml` | 15 of 15 steps | 27 s |
| `slider-ends.yaml` | 43 of 43 steps | 127 s |
| `appearance.yaml` | 20 of 20 steps | 27 s |

The crash log of the emulator was empty at the end.

## Frame times on the phone

One run each, no retry. Counted by me from the raw histograms in `evidence/part-6/phone/`. My numbers are the same as those of the script.

| Measured for 2 seconds | Frames | Within 32 ms | 90% of the frames within | Slowest frame |
|---|---|---|---|---|
| "Blur" of "Tidal Glass" (AC-24) | 119 | 118, **99.2%** | 26 ms | 36 ms |
| "Corner radius" of "Tidal Glass" (AC-24) | 120 | 120, **100%** | 23 ms | 28 ms |
| Scroll of Feed (AC-33) | 140 | 138, **98.6%** | 22 ms | 46 ms, two frames |

- **The phone:** 120 Hz, screen set to 1080 x 2400. Feed scrolled by 46% of the screen height.
- **The build:** `./gradlew assembleRelease` with R8. The file is from 21:02:09, after the commit at 21:00:07. The state file of the phone has no `DEBUGGABLE` flag.
- **Different from the plan:** the file was not signed again with the debug key. The README of the measurement says that the phone already had a release build with the fake release key, so the new one went over it and the data stayed. I checked that the file on this computer has that key (`259e97fb…`). I did not read the phone itself.
- **The release build of `90a6da6` stays on the phone.** No debug build was installed there.

## Problems found

### P-1: For one frame after a mode pick, some status bar icons have the old color (low)

- **To see it:** open Appearance, record the screen, pick Light and then Dark.
- **Expected:** the icons change together with the app.
- **Actual:** in the first frame of the new mode the Wi-Fi, battery and shield icons still have the old color. In the next frame, about 17 ms later, they are right. Seen in three of three changes that were looked at ([frames](evidence/part-6/test/AC-12-frames.png), middle picture of row 1, left picture of row 2, middle picture of row 3).
- **Why it is no failure:** AC-48 is about the start of the app. For AC-21 one frame is too short to matter to a reader.
- **Likely cause:** Android draws these icons in its own process, one frame later. Not checked.

### Note on the emulator, not on the app

Android's wallpaper palette on this emulator was orange-brown (`#D84315`) before this test, although the wallpaper is the default one. Its time stamp is 19:51:29, the moment when part 5 tried an orange wallpaper. So "Dynamic" shows orange-brown there and not blue-gray. I left it as I found it. A new wallpaper should set it right.

## Not verified

- **AC-48 the other way around:** Light stored on a phone in dark mode. The plan checks one way only.
- **The start and the mode change on the phone, and on a release build.** Both were recorded with the debug build on the emulator.
- **The first start after an update from a build before 6c.** It still has the old splash screen. This is a known gap.
- **The message of a failed save on a device,** and with a really full disk. The unit tests use a folder in the place of the file, and the pictures are drawn on the computer. Two failed picks in a row were not tried.
- **A read error of the settings file on a device.**
- **That T-4 failed before the fix.** I did not run it on the old code.
- **"Dynamic" with a new wallpaper image** on this commit, and the contrast of its colors.
- **"Remove animations"** on this commit. It is carried over from part 5.
- **TalkBack by ear.** Only the texts and states that it reads were checked.
- **`model-benchmark.yaml`,** see the assumptions.
- What the reports of parts 2 to 5 list as not covered, unless a row above says that it was tested now.

## State of the emulator

Read back at the end: portrait with auto-rotate on, light mode, gesture navigation, animations on, font scale 1.0, the default wallpaper, and System, Lime Soda, Lime Soda stored in the app. Everything is as before the test, except the installed build: it is now the debug build of `90a6da6` that this session made. `slider-ends.yaml` had turned auto-rotate off, and it was turned on again. The theme setting that was changed for AC-10 has its old value. No app data was cleared, and the app was not uninstalled.

[before](evidence/part-6/test/state-before.txt), [after](evidence/part-6/test/state-after.txt)

## Questions for the developer

None that block the verdict. The two assumptions at the top are open to a "no".

# Milestone 2, part 2: Feed and test screen test report

- Date: 23 December 2026, 22:58 to 23:26
- Commit: `1be360e` on `milestone-2/2c-test-screen`, four commits on top of `main`. After the test the branch moved onto the `main` that checks the format with Spotless. Only the format of the code changed. `./gradlew check`, `verifyRoborazziDebug` and the three flows passed again, so that commit now has another number. The only uncommitted change is the text of `plan-part-2.md`
- Emulator: `Pixel_10_Pro_XL`, Android 17 (SDK 37), 1344 x 2992, 448 dp wide, with a visible window. The installed file has the same checksum as the debug build of this commit
- Phone: vivo V2352A, used only for T-12 and only by the coordinating session. The tester did not touch it
- Tester: Claude (Opus 5.6), did not build the feature
- Evidence: `evidence/part-2/` is git-ignored, so the links only open in a local checkout

## Verdict

**Ready.** Part 2 completes AC-32 and AC-35, and both are PASS. What it touches of ten other criteria works too. Later parts complete those.

Three small problems were found. None breaks a criterion:

- **P-1 (low, older than this part):** a double tap on a card opens Detail twice.
- **P-2 (low):** at 360 dp wide and 200% font size, two titles break in the middle of a word. Going by its screenshot, the vivo is 360 dp wide.
- **P-3 (low):** with a keyboard, the focused card can sit half behind the top bar.

Not proven on any device: a run on the test screen, because the emulator has no model file.

## Criteria

### Completed by this part

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-32 | PASS | T-1 to T-3 and T-5 to T-8. On the emulator all ten designs are drawn above their titles, whole, and their background reaches every edge of the preview, in both modes. A tap on 9 places of the "Tidal Glass" card and on 4 places of three other cards opened the right design each time, and Detail showed "Play", so nothing had started to play | [light](evidence/part-2/test/feed-light.png), [scrolled](evidence/part-2/test/scrolled-light.png), [dark](evidence/part-2/test/feed-dark-scrolled.png), [taps](evidence/part-2/test/taps.txt) |
| AC-35 | PASS | T-4 checks 599, 600, 839 and 840 dp. On the emulator: 2 columns at 320, 360, 448 and 599 dp, 3 at 601 and 837 dp, 4 at 840, 1280 and 1600 dp | [widths](evidence/part-2/test/widths.txt), [599](evidence/part-2/test/width-599.png), [601](evidence/part-2/test/width-601.png), [837](evidence/part-2/test/width-837.png), [840](evidence/part-2/test/width-840.png) |

### Part of a criterion that a later part completes

| AC | Result for part 2 | How it was checked | Still open |
|---|---|---|---|
| AC-1 | PASS, part of | Feed and the test screen name no glass function. In the screenshots the screen, the cards and the bar have exactly the values of `background`, `surfaceContainer` and `surface` | Detail still has glass panels: part 3. Appearance: part 5 |
| AC-4 | PASS, part of | Code and screenshots against `design.md`. Feed: `LargeFlexibleTopAppBar`, `IconButton`, `Card`, `DesignFrame`, stickers. Test screen: `TopAppBar`, `FilledTonalIconButton` for Back, `Card`, `Button`, `OutlinedButton`, `Switch` with a check icon, the wrapped `LoadingIndicator` | Appearance button: PR 5c. Detail: part 3 |
| AC-5 | PASS, part of | The color around a preview is `#F0EEE2` in light and `#1F2018` in dark mode, which is `surfaceContainer` | Detail's stage: part 3 |
| AC-6 | PASS, part of | The title uses `headlineMediumEmphasized`. `MotifTypographyTest` holds the rounded letters. No font file was added | Detail: part 3. Appearance: part 5 |
| AC-20 | PASS, part of | Read from the accessibility tree: the flask button on Feed 48 x 48 dp, Back 48 x 48 dp, switches 52 x 48 dp, Run 48 dp high, a card 202 x 216 dp | Detail and Appearance |
| AC-21 | PASS, part of | Portrait and both landscape directions, light and dark. No control under the cutout, the last card ends above the navigation bar, and the icons of the status bar are readable. Two tests on each screen hold it | Detail and Appearance |
| AC-22 | PASS, part of | T-8: 16 pictures of Feed, one for each size and mode. On the emulator also 360, 1280 and 1600 dp, landscape, and 200% font size at 393, 412 and 448 dp. Nothing is cut and nothing overlaps. 360 dp together with 200% is not a size the criterion names, see P-2 | Detail and Appearance |
| AC-25 | PASS, part of | Smoke 11, slider 13 and blur 15 steps pass on the emulator, and 375 tests pass | Again in part 6 |
| AC-28 | PASS, part of | Badge in `primaryContainer`, clover in `secondaryContainer`, burst in `tertiaryContainer`, with the exact theme values in both modes. On the emulator the first screen of Feed shows no tertiary, because the first button design is in the eighth place. One short scroll shows it | Detail: part 3. The Appearance button in PR 5c brings tertiary to the first screen |
| AC-33 | PASS, early and not measured by the tester | See T-12 | Final measurement: part 6 |

`:core:render`, `:data:*` and `:domain:*` have no changed line against `main`, so no template picture changed (AC-3, completed in part 3).

## Test runs

| Command | Passed | Failed | Not run |
|---|---|---|---|
| `./gradlew cleanTest cleanTestDebugUnitTest test --no-build-cache --continue` | 375 tests | 0 | 0 |
| `./gradlew :feature:feed:impl:testDebugUnitTest --rerun :feature:benchmark:impl:testDebugUnitTest --rerun -Proborazzi.test.verify=true`, 3 runs | 64 tests and 26 pictures, all unchanged, each time | 0 | 0 |
| `./gradlew check` | passed | 0 | 0 |
| `./gradlew check --rerun-tasks --no-build-cache` (489 of 489 tasks executed) | 375 tests, lint, ABI | 0 | 0 |
| `./gradlew assembleDebug` and `adb install -r` | passed | 0 | 0 |
| `maestro --device emulator-5554 test .maestro/smoke.yaml` | 11 of 11 steps, [video](evidence/part-2/test/T-11-smoke-flow.mp4), [frames](evidence/part-2/test/T-11-smoke-flow-frames.png) | 0 | 0 |
| the same with `slider.yaml` | 13 of 13 steps | 0 | 0 |
| the same with `blur.yaml` | 15 of 15 steps | 0 | 0 |
| the same with `model-benchmark.yaml` | | | all: no model file on the emulator |
| `scripts/frame_times.py` on the emulator: `feed`, `slider`, an unknown design, an unknown device | exit codes 1, 0, 2 and 2, as `--help` says | 0 | 0 |

- **Tests by module:** architecture 18, `core:designsystem` 23, `core:render` 45, `data:design` 23, `data:generation` 8, `domain:design` 47, `domain:generation` 57, `feature:benchmark:impl` 26, `feature:detail:impl` 90, `feature:feed:impl` 38.
- **Lint:** 0 errors, 4 warnings: 3 in `:app` about newer versions and 1 in `:feature:benchmark:impl` about a plural.
- **The script on the emulator:** 89.2% of 93 Feed frames within 32 ms, and 95.1% of 61 frames for "Blur". This is a debuggable build on an emulator, so it only shows that the script works. It is no result for AC-33.

### Plan test cases

| ID | Result | Note |
|---|---|---|
| T-1, T-2, T-3 | PASS | Assert what the row says |
| T-4 | PASS | The same limits were seen on the emulator |
| T-5 | PASS | The unit test taps a button design and counts the clicks of the card. It has no Play button and does not check that nothing plays. The emulator showed that part, with a tap on the Play button of "Tidal Glass" |
| T-6 | PASS | The tree of Feed on the emulator holds no "Play" and no text of a design. It was read and not heard with TalkBack |
| T-7 | PASS | `DisplayOnlyTest` also holds the focus and the screen reader |
| T-8 | PASS | 3 of 3 runs without a blank picture. I looked at 10 of the 22 Feed baselines, and the comparison holds the rest |
| T-9, T-10 | PASS | Assert what the row says |
| T-11 | PASS | See the table above |
| T-12 | PASS, measured by the coordinating session | I read the nine raw files and counted the frames again. All numbers in the plan are right, see below |
| T-13 | PASS | The test that asserts the texts of a finished run is the one from before. A real run was not seen on a device |

### T-12: frame times on the vivo

Counted again from the histograms in `evidence/part-2/phone/run-1` to `run-3`:

| Measured | Frames | Within 32 ms | 90% of the frames within | Slowest frame |
|---|---|---|---|---|
| Feed scroll | 134, 133, 136 | 100%, 100%, 100% | 14, 9, 10 ms | 31, 14, 18 ms |
| "Blur" | 120, 120, 120 | 100%, 100%, 100% | 22, 27, 23 ms | 27, 29, 26 ms |
| "Corner radius" | 120, 120, 120 | 100%, 100%, 100% | 19, 21, 22 ms | 32, 27, 27 ms |

- **The build fits.** The release file was made at 22:54:25, after the last commit at 22:53:38, and the first run is from 22:55. The phone's screenshot has no button for the test screen. That button shows only in a debuggable build, so the phone ran one that is not debuggable.
- **What the files don't show:** how far Feed scrolled. The script prints that and stops below 25% of the screen height, but the raw files do not keep it.

## Problems found

### P-1: A double tap on a card opens Detail twice (low, older than this part)

- Steps: on Feed, tap "Tidal Glass" twice quickly. Press Back.
- Expected: Feed.
- Actual: Detail again. A second Back leads to Feed. It happened in 5 of 5 tries, on the artwork, the Play button and the title. The button for the test screen does the same.
- Cause: `Navigator.navigate` adds the key again, although it is already on top. Feed still takes taps while Detail fades in.
- Not caused by part 2: a build of `main` does the same, and `:core:navigation` did not change. Two cards tapped at once open only one design.
- Evidence: [double taps](evidence/part-2/test/double-taps.txt), [on main](evidence/part-2/test/double-tap-on-main.txt)

### P-2: At 360 dp and 200% font size, titles break inside a word (low)

- Steps: `wm size 720x1600`, `wm density 320`, font size 200%. Open Feed and scroll down.
- Expected: titles break between words.
- Actual: "Quiet Orchar-d" and "Concre-te Hour", without a hyphen. At 320 dp also "Slow Harbo-r" and "Paper Lante-rn". No letter is missing. At 393, 412 and 448 dp every word is whole.
- Likely cause: a title has about 102 dp next to the sticker at 360 dp, and "Concrete" needs about 117 dp.
- The picture for 200% is taken at 412 dp and ends above "Concrete Hour", so no test would notice it.
- Evidence: [360 dp](evidence/part-2/test/width-360-font200.png), [320 dp](evidence/part-2/test/width-320-font200.png), [412 dp](evidence/part-2/test/width-412-font200.png)

### P-3: With a keyboard, the focused card can be half behind the top bar (low)

- Steps: on Feed, press Tab until the focus has passed the last card and is on the first card again (13 times).
- Expected: the whole card is visible below the bar.
- Actual: the card starts at the top edge of the screen, so the bar covers about half of it. The title stays visible. In the same way a card at the bottom ends behind the navigation bar.
- Likely cause: the grid scrolls a focused card to the edge of the screen and does not count the space that the bars take.
- Evidence: [picture](evidence/part-2/test/keyboard-focus-behind-bar.png), [log](evidence/part-2/test/keyboard.txt)

### Notes

- **The switches of the test screen have no name for a screen reader.** The label is a text of its own next to the switch. It was the same on `main`, and AC-20 does not name the test screen.
- **In light mode the preview of "Quiet Orchard" is hard to tell from its card,** because its own background is almost the card's color. The design asks for a neutral card and no outline, so this is only an observation.

## What else was tried and works

- **Touch:** a long press opens the design. A scroll can start on the Play button of a preview, and it opens nothing. A sideways swipe does nothing. A tap during a fling opens one design. A tap on the collapsed bar does not reach the card behind it. 20 fast swipes leave Feed as it was.
- **Position:** Feed keeps its scroll position after Back with the button and with the system key, after Home, after turning to landscape and back, after a change between light and dark, and after Android removed the app from memory. Detail and the test screen also come back after that.
- **Keyboard:** Tab goes from the test screen button to each card in order and never into a preview. The arrow keys move between the cards. Enter opened the test screen and Space opened a card.
- **"Remove animations":** Feed, Detail and the test screen open and close as usual.
- **Test screen:** both ways back, a double tap on Back, landscape and 200% font size. A switch that is on has its check icon.
- **Log:** no crash, no "not responding" and no error line of the app. The saved log starts at 23:02:29, after the smoke flow. The crash log of the emulator is empty.

## Not covered

- **A run on the test screen,** with the loading indicator and the result cards on a device. Install this build over the app on the vivo, which has the model file, open the test screen and tap Run. The debug build shows its button.
- **TalkBack by ear.** Turn it on, swipe through Feed and listen: each card should be read once, as "Tidal Glass, card".
- **The other themes.** Nothing in the app picks one before part 5.
- **The Back swipe from the screen edge.** Only the Back key and the button were used.

The emulator is back in light mode, with font size 1.0, its own size, density and rotation, and its animations as before. The debug build of this branch is installed. No app data was cleared.

# Milestone 2, part 3: Detail and the background of Feed test report

- Date: 24 December 2026, 02:23 to 02:56
- Commit: `b58b397` on `milestone-2/3e-feed-gradient`, with pull requests 3a to 3e. The working tree was clean
- Emulator: `Pixel_10_Pro_XL`, Android 17 (SDK 37), 1344 x 2992, 448 dp wide. The installed debug file has the same checksum as the debug build of this commit
- Phone: not used
- Tester: Claude (Opus 5.6), did not build the feature
- Evidence: `evidence/part-3/test/` is git-ignored, so the links only open in a local checkout. The builders' pictures were not used as proof

## Verdict

**Ready.** All 11 criteria pass for what exists today. No failure was found.

Two criteria name things that part 5 builds, and those are still open:

- **AC-1:** Appearance does not exist yet.
- **AC-41:** "Dynamic" does not exist yet. The other three own themes can't be picked in the app before part 5. They were drawn on the computer, not seen on the emulator.

Nine observations are listed below. None breaks a criterion. O-1 (the Copy menu in dark mode) and O-2 (a color row that hides its own heading, planned as AC-40 in part 4) are the two that a user notices most.

## Criteria

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-1 | PASS for Feed, Detail and the test screen. Appearance: part 5 | On the emulator every panel has exactly the opaque theme color, in both modes: Feed cards `#FFFFFF` and `#0E0F08` (`surfaceContainerLowest`), cards of Detail and of the test screen `#F0EEE2` and `#1F2018` (`surfaceContainer`). No source file of a feature or of `:app` uses a blur or a translucent panel color | [colors](evidence/part-3/test/AC-1-panel-colors.txt), [Detail light](evidence/part-3/test/AC-34-detail-light.png), [Detail dark](evidence/part-3/test/detail-dark.png), [test screen light](evidence/part-3/test/benchmark-light.png), [dark](evidence/part-3/test/benchmark-dark.png) |
| AC-2 | PASS | `GlassRulesTest` passes. In a copy of the repository it failed for each of four violations: `glassBlur` in Feed, `GlassBackdrop` in `:app`, `glassSource` in Detail and a Haze import in Detail. It ran again by itself after each change, without `--rerun`. The repository itself was never changed | [violations](evidence/part-3/test/AC-2-violations.txt) |
| AC-3 | PASS | The 18 template baselines are the same files as in `e97dc00`, and the 18 pictures drawn now match them. See "The state before Milestone 2" below | [test run](evidence/part-3/test/gradle-all-tests.txt), [pictures](evidence/part-3/test/pictures.txt) |
| AC-5 | PASS | On the emulator the area from 1 to 11 dp beside all four sides of the six whole previews of Feed has one single color, the neutral card, in both modes. No cloud color touches a preview. Beside and above Detail's stage it is `background`, one single color too, and also in the 4 dp below it. The same holds for Detail in all eight schemes, drawn on the computer | [measured](evidence/part-3/test/AC-5-rings.txt), [Detail in eight schemes](evidence/part-3/test/AC-5-28-detail-themes.txt) |
| AC-28 | PASS. The Appearance button with its sticker shape: part 5 | Feed: badge, clover on cards, burst on buttons, ghost when empty. Detail: cookie for Prompt and Colors, clover for Shape, burst for Type and Motion, cookie shape for Expand, ghost for "not found". All come from `MaterialShapes` in `ExperimentalMaterial.kt`, and there is no image file. All three container colors are on the first screen of Feed and of Detail | [Feed light](evidence/part-3/test/feed-light.png), [Feed dark](evidence/part-3/test/feed-dark.png), [Type and Motion](evidence/part-3/test/detail-light-motion.png), [eight schemes](evidence/part-3/test/AC-28-detail-eight-schemes-drawn.png) |
| AC-34 | PASS | See "AC-34 step by step" below | [checked](evidence/part-3/test/AC-34-menu-checked-light.png), [not checked](evidence/part-3/test/AC-34-menu-unchecked-light.png), [expanded](evidence/part-3/test/AC-34-expanded-light.png), [steps](evidence/part-3/test/AC-34-expand.txt) |
| AC-41 | PASS for the four own themes. "Dynamic": part 5 | Lime Soda in both modes on the emulator, all eight schemes with `ColorCloudsTest` and with my own drawings: while Feed loads, without designs and with designs. The clouds take the new colors when the mode changes while Feed is open. The background of Detail and of the test screen is one plain color | [eight schemes](evidence/part-3/test/AC-41-feed-eight-schemes-drawn.png), [without designs](evidence/part-3/test/AC-41-feed-empty-eight-schemes-drawn.png), [mode change](evidence/part-3/test/AC-41-switch-1-dark.png) |
| AC-42 | PASS | The unit test covers every spot of the clouds for `onSurface` and `onSurfaceVariant`, in all eight schemes. My calculation on whole Feed pictures in nine window sizes gives at least 5.43 to 1, for text and for the flask. See "What the test for AC-42 proves" below | [calculation](evidence/part-3/test/AC-41-44-feed-calculation-summary.txt), [the test can fail](evidence/part-3/test/AC-42-test-can-fail.txt) |
| AC-43 | PASS | Slow drag with the finger held down, at five distances and in both modes on the emulator. Also 28 steps of 6 dp in nine window sizes and both modes, calculated: no card is ever above the lower edge of the bar, and between the title and the flask the clouds above it are the same to the last pixel as without cards | [90 px](evidence/part-3/test/AC-43-held-light-90.png), [270 px](evidence/part-3/test/AC-43-held-dark-270.png), [1200 px](evidence/part-3/test/AC-43-held-light-1200.png), [calculation](evidence/part-3/test/AC-43-feed-scroll-summary.txt) |
| AC-44 | PASS | All 16 baselines looked at: 360, 412, 600, 840, 1280 and 1600 dp, landscape and 200% font size. In all eight schemes no pixel is left with the plain background. Every card edge can be seen. The weakest has 1.12 to 1 in light mode and 1.22 to 1 in dark mode. On the emulator also both landscape directions, where the clouds go on under the cutout | [all sizes](evidence/part-3/test/AC-44-feed-baselines-all-sizes.png), [wide, eight schemes](evidence/part-3/test/AC-44-feed-wide-eight-schemes-drawn.png), [landscape](evidence/part-3/test/feed-landscape-rot1-dark.png) |
| AC-45 | PASS | Release build, not debuggable. 0 frames in 5 seconds at the top and when scrolled, in both modes, and 0 frames in 20 seconds. The counting works: 41 and 39 frames for one swipe, 283 and 279 for ten. Two pictures 4 seconds apart are the same to the last pixel | [counts](evidence/part-3/test/AC-45-frames-at-rest.txt) |

### The state before Milestone 2 (AC-3)

- **"Before" is `e97dc00`,** the merge of pull request 17 on 23 December 2026, 20:53. It is the last commit before the first plan and the first code of Milestone 2 (`0260fe8`, 21:17, and `b014a45`, 21:22). The plan names the same commit. I checked it with `git log --reverse`.
- The file list with checksums (`git ls-tree`) of `core/render/src/test/screenshots` is the same in `e97dc00` and now. The last commit that changed a file there is `0f153ba`, from Milestone 1.
- **The baselines show three templates and not each design.** For all other designs: the only changes in the templates are line breaks, the blur code and the Compose and Haze versions did not change, and `DesignThemeTest` shows that the app theme does not reach a design.

### AC-34 step by step

| Step | What happened |
|---|---|
| Copy, with screen sizes | The clipboard was pasted into the hex field and read back. It has 596 characters and is the same as the prompt on the screen |
| The arrow of Copy | A menu with "Include screen sizes" and a check mark |
| A tap on the item | The check mark goes, the menu stays open, and the prompt loses only its last sentence, "Keep the card at most 320px wide and centered on larger screens." |
| Copy, without screen sizes | 531 characters, the same as the prompt on the screen |
| Close the menu | Back closes it, and so does a tap outside. Detail stays open |
| Expand | The cards go, the stage grows, and the button is read as "Collapse" |
| Back to the cards | With Collapse, the Back key and the back gesture from the left and from the right edge. Each time Detail stays open. The next back gesture leads to Feed |
| What is kept | The scroll position, the playing state of the design, the size "Tablet" and an edited corner radius. The choice in the menu is kept when the phone turns |
| The Back button of the bar while expanded | Leaves Detail at once. It did the same in Milestone 1 |

Milestone 1 (`e97dc00`, and its AC-13, AC-15 and AC-28) did the same with the switch row and the text button. The ViewModel, the actions and the state differ from it only in format.

### What the test for AC-42 proves

- It proves the numbers: the color pairs, on every spot, in eight schemes. With brighter clouds in a copy of the repository, both tests in `ColorCloudsTest` failed.
- It does not look at Feed. That "No designs yet" and the flask really have the color `onSurfaceVariant` was checked by me in the drawn Feed, and no test holds it. The flask gets its color from Material's default.
- The word "Feed" stands on its badge and not on the clouds, so it is not part of this criterion.
- The ghost sticker is not counted as an icon here, because it only decorates. See O-5.

## Test runs

| Command | Passed | Failed | Not run |
|---|---|---|---|
| `./gradlew cleanTest cleanTestDebugUnitTest test --no-build-cache -Proborazzi.test.verify=true --continue` | 410 tests, 89 pictures unchanged | 0 | 0 |
| The six modules of this part with `--rerun`, then `check assembleDebug assembleRelease`, in one call | 272 tests, lint, format, ABI, both builds | 0 | 0 |
| `maestro --device emulator-5554 test .maestro/smoke.yaml` | 11 of 11 steps | 0 | 0 |
| the same with `slider.yaml` | 13 of 13 steps | 0 | 0 |
| the same with `blur.yaml` | 15 of 15 steps | 0 | 0 |

- **Tests by module:** architecture 19, `core:designsystem` 28, `core:navigation` 3, `core:render` 45, `data:design` 23, `data:generation` 8, `domain:design` 47, `domain:generation` 57, `feature:benchmark:impl` 26, `feature:detail:impl` 115, `feature:feed:impl` 39.
- **Pictures by module:** `core:render` 18, `core:designsystem` 12, Feed 22, Detail 33, test screen 4.
- **Lint:** 0 errors, 4 warnings: 3 in `:app` and 1 in `:feature:benchmark:impl`.
- **Log:** no crash and no error from the app itself.

### Scroll of Feed on the emulator

Release build signed again with the debug key, dark mode, `scripts/frame_times.py feed`. This is no proof for AC-33, which is measured on the phone in part 6.

| Run | Frames | Within 32 ms | 90% of the frames within |
|---|---|---|---|
| First run after the install | 24 | stopped with exit code 2 | |
| 1 | 110 | 99.1% | 20 ms |
| 2 | 125 | 100% | 20 ms |
| 3 | 125 | 100% | 20 ms |
| 4 | 126 | 100% | 20 ms |

It matches the builder's numbers. The first run stopped because "Only 24 frames were drawn, at least 30 are needed", while Feed had scrolled by 36%. The plan names another reason, so the script has at least two ways to stop after an install.

## Observations

| ID | What | How much it matters |
|---|---|---|
| O-1 | **The open Copy menu barely stands out in dark mode.** Confirmed. The menu is `#1B1C15` on a card of `#1F2018`, 1.05 to 1, and its shadow can't be seen. With the check mark the item is pink and clear. Without it, the words seem to float on the prompt text, which is cut off around them ([picture](evidence/part-3/test/AC-34-menu-unchecked-dark.png)). Light mode has the same 1.05 to 1, but there the shadow shows the edge. **Fixed after this test,** see "After the test" below | Medium for the look, low for the use |
| O-2 | **A color row that opens can hide its own heading.** Open "Background", scroll to "Primary" and tap it: only the hex field of "Primary" is in view, without its name and its sliders ([picture](evidence/part-3/test/rows-3-primary-open.png)). This is AC-40, planned for part 4 | Medium until part 4 |
| O-3 | **In landscape the Copy menu sits 21 dp left of the button's edge.** Confirmed, but only when the cutout is on the left. With the cutout on the right the edges meet. The menu ends exactly one cutout width (53 dp) before the edge of the screen, so its place is probably worked out without the cutout ([left](evidence/part-3/test/AC-34-menu-landscape-dark-rot1.png), [right](evidence/part-3/test/AC-34-menu-landscape-dark-rot3.png)) | Low |
| O-4 | **A long title is not cut.** This corrects the known point. The bar grows with the title. At 360 dp and 200% font size "Midnight Aquarium Lounge Sessions" takes four lines and is whole, and it moves the stage down ([picture](evidence/part-3/test/long-titles-drawn.png)). Drawn on the computer, because no sample design has a long title | None |
| O-5 | **The ghost sticker on the empty Feed is hard to see in light mode.** It has 1.06 to 1.13 to 1 against the clouds next to it, and 1.27 to 1.62 to 1 in dark mode. Blueberry light is the weakest to the eye. It only decorates, and the words below it are clear. If the developer counts it as an icon, AC-42 does not hold for it ([values](evidence/part-3/test/AC-42-ghost-sticker.txt), [picture](evidence/part-3/test/AC-41-feed-empty-eight-schemes-drawn.png)) | Low |
| O-6 | **The selected size button, in `primary`, is 4 dp below the stage.** The surface around the stage is neutral, so AC-5 holds. It is the nearest strong color to a design | Low |
| O-7 | **The glass rule does not notice Compose's own `Modifier.blur`.** Tried in the copy, and the test passed. AC-2 does not ask for it. By its code, the rule also leaves out `:core:designsystem`, so a new glass panel there would not be noticed either | Low |
| O-8 | **Feed goes back to its top after two turns of the phone.** Scroll down by one row, turn to landscape and back: the cards are at the top, and the bar is still collapsed ([before](evidence/part-3/test/AC-41-switch-0-light.png), [after](evidence/part-3/test/AC-41-switch-3-light-again.png)). The likely cause is the change from 2 to 4 columns. An older build was not tried | Low |
| O-9 | **Titles still break inside a word at 360 dp and 200% font size,** such as "Midnig-ht". This is P-2 of part 2 | Low |

While the bar of Feed collapses, the large and the small title are both faint for a moment, after about 30 dp of a slow drag ([picture](evidence/part-3/test/AC-43-held-light-90.png)). That is Material's own bar.

## After the test

The developer asked for a fix of O-1. The builder checked it, not the tester.

- The Copy menu now has Material's vibrant colors: `tertiaryContainer`, and `tertiary` for the checked item. On the prompt card that is 1.76 to 1 in the four dark schemes and 1.11 to 1 in the four light ones, worked out from the color values, and the hue differs from the card in all of them.
- The words on it keep at least 4.5 to 1 in all eight schemes. `ColorSchemesTest` holds both pairs of colors.
- Seen on the emulator in Lime Soda, light and dark, with the item checked and not checked. A tap still flips the check mark and keeps the menu open.
- Four new pictures in `DetailScreenScreenshotTest` show the open menu. No picture showed it before, so a test could not notice O-1. With the old colors all four fail.
- `./gradlew check assembleDebug` passes with 414 tests and 93 pictures, 0 failed and 0 skipped. The numbers below are from the test before the fix.

## What else was tried and works

- **200% font size** on the emulator, light and dark: Feed, the Copy menu, and Detail down to the color rows. Nothing is cut or overlaps. The cards below the color rows were not looked at there. Tests hold their labels.
- **Landscape** in both directions: no control lies under the cutout.
- **From Feed to Detail and back,** with a video in dark mode: a fade, with no flash. The back gesture held halfway shows Feed with its clouds behind Detail, in both modes.
- **Phrases:** a tap fills each phrase of the same token and outlines its part in the design. A second tap ends both.
- **Release build:** Detail looks the same as in the debug build to the last pixel. Feed differs only by the test screen button, which a release build does not show. Menu, Expand and the back gesture work there too.

## Not covered

- **"Dynamic" and Appearance.** Part 5 builds them. Then check AC-1 and AC-41 again, and the contrast on the clouds with a few wallpapers, because no test covers it.
- **The other three themes on a real screen.** They were only drawn on the computer. In part 5, pick each one and look at Feed.
- **A real phone.** Steps in the dark clouds, and the frame times of AC-24 and AC-33. Install the release build on the vivo, open Feed in dark mode and look at the area between the title and the first card.
- **TalkBack by ear.** The roles were read from the accessibility tree and from tests. Turn it on and listen to Expand and to the item in the Copy menu.
- **A run on the test screen.** The emulator has no model file.

The emulator is back in light mode, with font size 1.0 and automatic rotation. The size, the density and the animations were not changed. The debug build of this commit is installed. No app data was cleared, and the app was not uninstalled. The clipboard of the emulator holds a prompt.

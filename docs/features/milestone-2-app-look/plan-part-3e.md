# Milestone 2, part 3e: gradient behind Feed plan

Status: Approved

Asked for and approved by the developer on 24 December 2026, with clouds of all three accent colors over the whole screen, clouds that stand still, and cards in `surfaceContainerLowest` (decision 18 in `requirements.md`).

One pull request, `milestone-2/3e-feed-gradient`, on top of 3d. It completes AC-41 to AC-45.

Written before 3d was finished. The builder reads the built code first and follows it where a name differs from this plan.

## Approach

- One new composable, `ColorClouds`, draws the background color and six soft circles in the container colors of the theme. It lies behind Feed's `Scaffold`, which gets no color of its own.
- It is in `:core:designsystem` and not in Feed, because the contrast test needs all eight schemes, and the schemes are there.
- The clouds have a layer of their own that Android keeps as a finished picture. A scroll moves the cards over it and does not draw the clouds again.
- The top bar gets no color. The cards end at its lower edge, so the clouds go on behind the title with no edge.
- No blur, no library, no permission, no opt-in. `:core:render`, the templates, `FeedViewModel` and `FeedUiState` do not change.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`. `F` is `feature/feed/impl/K/feature/feed/impl`, `C` is `core/designsystem/K/core/designsystem` and `CT` is `core/designsystem/T/core/designsystem`.

There is no diagram: one new composable is used by one screen, and no data flow changes.

## Data and API

```kotlin
// :core:designsystem
@Composable
fun ColorClouds(modifier: Modifier = Modifier)

// ColorClouds.kt, private
private class Cloud(val color: Color, val center: Offset, val radius: Float)

// :feature:feed:impl, FeedScreen.kt, private
private fun Modifier.endBelow(barPadding: PaddingValues): Modifier
```

## Behavior

- **Place and size:** the values in `design.md`, on a grid of 9 x 20 units that is stretched to the window. One picture for every size, with no branch for wide windows.
- **Color:** `background`, then the clouds in the three container colors. The same values in light and in dark mode, so the composable does not ask which mode is on. It reads `MaterialTheme.colorScheme`, so a new theme and "Dynamic" (part 5) need no change here.
- **Fade:** `Brush.radialGradient` over the same color in five even steps: 100%, 87%, 47%, 12% and 0%.
- **When it is drawn:** once when Feed opens, and again when the window's size or the theme changes. `graphicsLayer` with `CompositingStrategy.Offscreen` keeps the picture in between. It takes 4 bytes for each pixel of the window, about 16 MB at 1344 x 2992.
- **Scaffold:** a transparent container needs its content color named, `onBackground`. Material can't work it out from a transparent color.
- **Top bar:** transparent at rest and when scrolled.
- **Cards under the bar:** the grid keeps its place and its padding. Only its drawing ends at the lower edge of the bar, read while drawing, so the collapsing bar does not lay the grid out again because of it. The bar still takes the touches in its area.
- **Cards:** opaque, in `surfaceContainerLowest`. That is a neutral color, so AC-5 holds.
- **Movement:** none. So there is nothing for "Remove animations" to stop.

## Steps

### PR 3e: `milestone-2/3e-feed-gradient`

- [x] 1. Measure the scroll of Feed on the emulator as it is after 3d: release build signed again with the debug key, three runs, dark mode (part of AC-33)
      Files: evidence folder only
      Check: `python3 scripts/frame_times.py feed --serial <emulator> --out <folder>` prints three results
- [x] 2. Add `ColorClouds`, with a test for the contrast of text on every spot of it. Test first (AC-41, AC-42)
      Files: `C/ColorClouds.kt` (new), `CT/ColorCloudsTest.kt` (new), `CT/Contrast.kt` (new, `contrastRatio` moved out of `ColorSchemesTest`), `CT/ColorSchemesTest.kt`
      Check: `./gradlew :core:designsystem:test`. With `onSurfaceVariant` swapped for `outlineVariant` for a moment, the test fails
- [x] 3. Put the clouds behind Feed, take the color off the top bar, end the cards below it and give them their new color (AC-41, AC-43, AC-44)
      Files: `F/FeedScreen.kt`, `F/FeedDesignCard.kt`, all 22 pictures of Feed again
      Check: `./gradlew :feature:feed:impl:recordRoborazziDebug`, look at every picture, then `./gradlew verifyRoborazziDebug`. No picture outside `feature/feed/impl` changes
- [x] 4. Measure the scroll again, the same way as in step 1. Then leave Feed alone for 5 seconds and count the frames (part of AC-33, AC-45)
      Files: evidence folder only
      Check: at least 90% of the frames within 32 ms in each run, and no clear change to step 1. `adb shell dumpsys gfxinfo dev.taiphuong.motif reset`, 5 seconds, then `dumpsys gfxinfo` shows 0 frames
- [x] 5. Look at Feed on the emulator in light and in dark mode: steps in the clouds, the bar while it collapses, the status bar, the way to Detail and back. Run the smoke flow
      Files: none
      Check: `maestro test .maestro/smoke.yaml`
- [x] 6. Name `ColorClouds` in the module map, correct the test counts, and set the state in `parts.md`
      Files: `docs/project-overview.md`, `docs/features/milestone-2-app-look/parts.md`
      Check: `./gradlew check`

About 170 changed lines, without pictures and docs.

**Pictures that change:** the 22 of `:feature:feed:impl`, 6 of `FeedScreenScreenshotTest` and 16 of `FeedSizesScreenshotTest`. None is added. Those of `:core:render`, `:core:designsystem`, Detail and the test screen do not change.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-42 | Unit | Given each of the four themes in light and in dark mode, when the clouds are drawn, then `onSurfaceVariant` and `onSurface` have at least 4.5 to 1 on every pixel. The flask has the color `onSurfaceVariant`, so its 3 to 1 is covered too | `ColorCloudsTest` |
| T-2 | AC-41 | Unit | Given each scheme, then the clouds show more than the background color, and all three container colors can be found in them | `ColorCloudsTest` |
| T-3 | AC-41, AC-43, AC-5 | Screenshot | Given Feed with designs, without designs and scrolled, in both modes, then the clouds lie behind all of it, no card shows in the area of the bar, and each card is opaque and neutral | `FeedScreenScreenshotTest` |
| T-4 | AC-41 | UI | Given Feed while it loads, then the title shows and "No designs yet" does not, as today | `FeedScreenTest`, exists |
| T-5 | AC-44, AC-22 | Screenshot | Given each size of AC-22 in both modes, then no part of the window is without clouds, and the edge of every card can be seen | `FeedSizesScreenshotTest` |
| T-6 | AC-33, part | Manual, emulator | Given the release build, when Feed is scrolled for 2 seconds before and after the change, then at least 90% of the frames are drawn within 32 ms both times | `scripts/frame_times.py feed` |
| T-7 | AC-45 | Manual, emulator | Given Feed at rest for 5 seconds, then `dumpsys gfxinfo` counts 0 frames | Evidence folder |
| T-8 | AC-2 | Architecture | Given the new code, then it uses no blur function and no opt-in | `GlassRulesTest` and the rule of AC-31, both exist |
| T-9 | AC-25, part | End to end | Given the emulator, then the smoke flow passes | `.maestro/smoke.yaml` |

"Dynamic" does not exist before part 5. The contrast of its colors is not checked by a test, as `design.md` says.

## Decisions to check

- **The collapsed top bar loses its color.** On 23 December 2026 the developer chose `surface` for it, so that a card under it does not look attached to it. The bar now has no edge at all, and the cards still end below it, on a straight line as today.
- **The clouds are at full strength in both modes.** They can't be stronger in dark mode, because text on them would fall under 4.5 to 1.
- **The clouds stretch with the window.** In a wide window they become wide ovals. The other way, round clouds with a fixed size, left the middle of a window of 1600 dp empty in the prototype.
- **Only Feed has clouds.** The fade from Feed to Detail goes from clouds to the plain background.

## Needs approval

- Nothing more. The developer approved this plan, with the top bar that loses its color.
- **The phone** is not needed here. The scroll of Feed is measured on it in part 6 (AC-33).

## Risks

- **The clouds may cost frames on a weak graphics chip.** They cover the whole window behind four designs that already blur. The layer is there for that. If step 4 is clearly slower than step 1, the first way out is fewer clouds, then a glow at the top only. The developer decides it.
- **Steps in the dark clouds.** The pictures from the computer show none. A real screen may differ, so step 5 looks for them, and the developer looks on the phone.
- **The Appearance button of part 5** is `tertiaryContainer` and lands at the top right. The cloud there is secondary for that reason. PR 5c records Feed's pictures again anyway.
- **Every Feed picture changes at once.** A fault in another part of Feed could hide among them. So step 3 changes nothing else, and each picture is looked at.

## Changes to the plan

- **Step 2: the lowest contrast in the test is written once.** `MINIMUM_TEXT_CONTRAST` moved to `Contrast.kt` together with `contrastRatio`, because both tests of the colors use it.
- **Step 2: the test reads a picture of 90 x 200 pixels,** 10 for each unit of the grid. The lowest contrast in it is 5.46 to 1, in Lime Soda dark. In a picture of 1344 x 2991 pixels it is 5.43 to 1, as in the prototype. In all eight schemes the two pictures differ by at most 0.04 for `onSurfaceVariant`.
- **Step 2: "found" means within 5% in each of red, green and blue.** The center of the primary cloud lies outside the window, so its full color is never on the screen. The nearest spot is at most 2.7% away, and `background` is at least 10.6% away from every container color.
- **Step 3: `FeedContent` is new.** It picks between the grid and the empty state, so that this choice does not sit inside `Box` and `Scaffold`.
- **Step 3: one more test than the table.** A tap on the title does not open the card hidden behind it. The bar no longer has a color, and it must still take the touch.
- **Step 3: the edge of a card is a little easier to see than before.** At the weakest spot of the clouds a card has 1.12 to 1 in light mode and 1.22 to 1 in dark mode, the lowest of the four themes. Before, a card had 1.10 to 1 and 1.13 to 1 on the plain background.
- **Step 4: the scroll did not get slower on the emulator.** Release build signed with the debug key, dark mode, three runs each. The first run after each install does not count, before and after the change: the script stopped with exit code 2. The one time its message was read, Feed had scrolled by 22% of the screen height and not by the 25% it asks for. It is no proof for AC-33, which is measured on the phone in part 6.

  | Measured | Frames | Within 32 ms | 90% of the frames within |
  |---|---|---|---|
  | Before | 107, 115, 125 | 99.1%, 100%, 100% | 20, 21, 20 ms |
  | After | 125, 125, 109 | 100%, 100%, 99.1% | 20, 20, 20 ms |
- **Step 4: Feed at rest for 5 seconds draws 0 frames,** before and after the change.
- **Step 4: the layer is kept.** With a temporary log the clouds were drawn once when Feed opened, and not again in the 87 frames of five scrolls. They were drawn once more when the mode changed. The app holds 15.4 MB more graphics memory for it, one picture of 1344 x 2992.
- **Step 5: no steps in the dark clouds on the emulator.** Between the title and the flask two neighboring pixels differ by at most 3 of 255. The phone is still open.
- **Step 5: while the bar collapses, the large title and the small one fade into each other,** and for a moment the lower edge of the large one shows as a faint strip. That is Material's own bar. It looks the same in the build before 3e.
- **Step 6: part 3 stays "In progress"** in `parts.md` until it is tested. Only the size of 3e changed there, to 220 lines: 197 added and 24 removed.

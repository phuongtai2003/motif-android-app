# Milestone 2, part 5: Appearance test report

- Round 1: 24 December 2026, 19:40 to 19:55, commit `e86bebc` on `milestone-2/5d2-appearance-proof`, with pull requests 5a, 5b, 5c, 5c2, 5c3, 5d and 5d2
- Round 2: 24 December 2026, 20:14 to 20:21, commit `a0e7ec8` on `milestone-2/5f-phrase-touch-targets`, which adds pull requests 5e and 5f. It tested only what they changed
- Emulator: `Pixel_10_Pro_XL`, Android 17, debug build. No phone was used. Device time: about 12 minutes in round 1 and 5 in round 2
- Tester: Claude (Opus 5.6) in both rounds, did not build the feature
- Evidence: `evidence/part-5/test/` is git-ignored, so the links only open in a local checkout

## Verdict

**Ready, at commit `a0e7ec8`.** All 19 criteria pass. This is the second round. In the first, at `e86bebc`, 18 passed and AC-20 failed, because two things on Detail were smaller than 48 dp to the touch (P-1). The developer decided to fix both (decision 20 in `requirements.md`). Both are fixed, and nothing else that was run broke.

P-2, a minor problem, is still open for the developer.

## Criteria

AC-20 was tested again at `a0e7ec8`. The other 18 rows were tested at `e86bebc` and are unchanged. Since then only two files of the app changed, `DesignFrame.kt` and `PromptText.kt`, and both changes only decide which tap counts. So the code that the 18 results rest on did not change (`git diff e86bebc..a0e7ec8`).

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-4 | PASS | Read the code of the four screens against `design.md`: every control is the stock component it names. The two notes under "Review of step 16" in the plan are correct | Code |
| AC-6 | PASS | Feed uses `headlineMediumEmphasized`, Detail and Appearance `titleLargeEmphasized`, both with the rounded font in `Type.kt`. One font file in the project, not changed by this part | Code, pictures |
| AC-7 | PASS | `AppearanceScreenTest`: check icon and "selected" for the picked theme and mode. Seen on the emulator: the picked swatch is also a cookie shape, "Dynamic" included | [screenshot](evidence/part-5/test/AC-18-default.png) |
| AC-9 | PASS | `AppearanceScreenTest`: five themes in the right order in both lists, each with its own pick. The emulator shows the same | [screenshot](evidence/part-5/test/AC-12-13-dark-blueberry.png) |
| AC-10 | PASS | Emulator: with "Dynamic" the app is blue-gray on the default wallpaper and turned orange-brown when the wallpaper was set to orange, with Appearance open. The same in dark mode. Lime Soda and Blueberry stayed the same through a wallpaper change. "Dynamic" is not a default (T-1) | [before](evidence/part-5/test/AC-10-1-light-dynamic-default-wallpaper.png), [after](evidence/part-5/test/AC-10-2-light-dynamic-orange-wallpaper.png), [dark](evidence/part-5/test/AC-10-3-dark-dynamic-orange-wallpaper.png) |
| AC-11 | PASS | `DataStoreAppearanceRepositoryTest` on an empty file: System, Lime Soda, Lime Soda | [run](evidence/part-5/test/gradle-logic-rerun.txt) |
| AC-12 | PASS | Emulator recording: Dark, Light and System each change the app within one frame, in the same process and activity. With System the app followed the phone from dark to light | [video](evidence/part-5/test/AC-12-mode-changes.mp4), [frames](evidence/part-5/test/AC-12-frames.txt) |
| AC-13 | PASS | `AppearanceTest`, `MainViewModelTest`, `AppearanceViewModelTest`. Emulator: Light shows Lime Soda, Dark shows Blueberry | [screenshot](evidence/part-5/test/AC-12-13-dark-blueberry.png) |
| AC-14 | PASS | `appearance.yaml` stops the app and opens it again: Dark and Blueberry are still picked. The unit test does the same for all three picks | [flow](evidence/part-5/test/flow-appearance.txt) |
| AC-15 | PASS | One cold start with Dark and Blueberry stored and the phone in light mode. All frames were read: the light splash screen fades straight into the dark Blueberry app. No light frame of the app. See P-2 for the status bar | [frames](evidence/part-5/test/AC-15-frames.png), [video](evidence/part-5/test/AC-15-dark-stored-light-phone.mp4) |
| AC-16 | PASS | `DataStoreAppearanceRepositoryTest`: "PAPER" gives Lime Soda and the other list keeps Blueberry. A damaged and an unreadable file give the defaults | [run](evidence/part-5/test/gradle-logic-rerun.txt) |
| AC-17 | PASS | `appearance.yaml`: the button opens Appearance and Back returns to Feed | [flow](evidence/part-5/test/flow-appearance.txt) |
| AC-18 | PASS | Emulator: three groups, each with its pick marked | [screenshot](evidence/part-5/test/AC-18-default.png) |
| AC-19 | PASS | Code: every animation of the app takes its spec from `motionScheme`, and there is no `tween(` or `spring(`. Emulator, animator scale 0: a color row, two screen changes, a swatch and a tile went from old to new with no step in between. With animations on, the same row took about 25 frames and the tile about 8. See the note on the fade below | [on](evidence/part-5/test/AC-19-animations-on-frames.txt), [off](evidence/part-5/test/AC-19-animations-off-frames.txt) |
| AC-20 | PASS | Round 2. Play on the stage is 144 x 144 px, **48 x 48 dp**, to the touch, and a tap 22 dp beside its middle played. A tap 20 dp below and one 20 dp above the middle of a phrase selected that phrase. The touch target tests of the three screens pass, and every slider reads its label and value. For touch areas that overlap, decision 20 counts. See P-1 | [bounds](evidence/part-5/test/round2-AC-20-detail-bounds.txt), [taps](evidence/part-5/test/round2-T-22-T-25-taps.txt), [Play](evidence/part-5/test/round2-T-22-2-play-tapped.png), [below](evidence/part-5/test/round2-T-25-2-below-phrase.png), [above](evidence/part-5/test/round2-T-25-3-above-phrase.png) |
| AC-21 | PASS | Emulator: Feed and Detail scrolled to the end, and Appearance, in dark on a light phone and in light on a dark phone, with gestures and with three buttons, plus Feed in landscape with three buttons. All icons can be read and no control lies under a bar. See P-2 for the first moment after a start | `evidence/part-5/test/AC-21-*.png` |
| AC-22 | PASS | All size pictures of the three screens match their baselines. The new and changed ones were looked at: nothing is cut or overlaps | [run](evidence/part-5/test/gradle-verify-roborazzi.txt) |
| AC-26 | PASS | Merged release manifest: the only `uses-permission` is the app's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. There is no `INTERNET`, so no network call is possible | [permissions](evidence/part-5/test/AC-26-permissions.txt) |
| AC-30 | PASS | Two tiles with stickers, a chip, a button and a slider. A pick in the list that is not in use changes only its own tile (`AppearanceScreenTest`). The colors move with animations on and jump with animations off | [on](evidence/part-5/test/AC-19-animations-on.mp4), [off](evidence/part-5/test/AC-19-animations-off.mp4) |

**Note on AC-19, the fade between screens.** With animations on, Detail to Feed showed no step of the fade in the recording, and Feed to Appearance showed one. The code sets the fade correctly. The likely reason is that this debug build takes longer to draw the new screen than the short fade lasts, so its time is over at the first frame. This was not checked on a release build.

## Test runs

### Round 1, `e86bebc`

| Run | Result |
|---|---|
| `./gradlew check` | BUILD SUCCESSFUL. Of the tests only the 19 architecture tests ran. The others were `UP-TO-DATE` from the builder's runs |
| `./gradlew verifyRoborazziDebug` | BUILD SUCCESSFUL. It really ran the 315 tests of the six modules with screenshots: `:feature:detail:impl` 147, `:core:render` 45, `:feature:feed:impl` 41, `:core:designsystem` 30, `:feature:settings:impl` 26, `:feature:benchmark:impl` 26 |
| Tests of `:app`, `:data:settings` and `:domain:settings` with `--rerun` | BUILD SUCCESSFUL, 9 tests. Run in addition, because `check` had skipped them and AC-11 to AC-16 rest on them |
| Result files of all modules | **481 tests, 0 failed, 0 skipped.** 343 ran in this session. 138, in `:domain:design`, `:domain:generation`, `:data:design`, `:data:generation` and `:core:navigation`, are results of earlier runs |
| `./gradlew :app:processReleaseMainManifest` | BUILD SUCCESSFUL, `UP-TO-DATE` |
| Flows | All five passed on the first run: `appearance.yaml` 39 s, `smoke.yaml` 16 s, `slider.yaml` 35 s, `blur.yaml` 27 s, `slider-ends.yaml` 130 s |

### Round 2, `a0e7ec8`

| Run | Result |
|---|---|
| `./gradlew check` | BUILD SUCCESSFUL. No test ran in it: all were `UP-TO-DATE` from the builder's runs |
| `./gradlew verifyRoborazziDebug` | BUILD SUCCESSFUL. Every picture matches its baseline. It really ran the 322 tests of the six modules with screenshots: `:feature:detail:impl` 152, `:core:render` 47, `:feature:feed:impl` 41, `:core:designsystem` 30, `:feature:settings:impl` 26, `:feature:benchmark:impl` 26 |
| `./gradlew :core:render:test :feature:detail:impl:test --rerun` | BUILD SUCCESSFUL, but it proves nothing: the tests came `FROM-CACHE`, because `--rerun` counts only for the task `test` and not for `testDebugUnitTest` behind it |
| The same with `testDebugUnitTest --rerun` for each module | BUILD SUCCESSFUL, both really ran: `:core:render` 47 and `:feature:detail:impl` 152, 0 failed, 0 skipped |
| Result files of all modules | **488 tests, 0 failed, 0 skipped**, 7 more than in round 1: 2 in `:core:render` and 5 in `:feature:detail:impl`. 322 ran in this round, 166 are results of earlier runs |
| Flows | All four passed on the first run: `smoke.yaml` 15 s, `slider.yaml` 35 s, `blur.yaml` 28 s, `slider-ends.yaml` 128 s. `appearance.yaml` was not run, because Appearance did not change |

## Screenshot tests

All pictures match their baselines. The 40 new and changed pictures were looked at once:

| Pictures | What they show |
|---|---|
| Appearance, 18: the two usual ones, and 360, 412, 600, 840, 1280 and 1600 dp, landscape and 200% font size, light and dark | Tiles, mode and both lists are whole. From 600 dp the tiles are on the left. At 360 dp, at 600 dp and at 200% font size the button of a tile stands under the chip |
| Feed, 22: empty, filled, scrolled, and the same sizes | The Appearance button is new at the top right and whole at every size. Nothing else changed |

Detail's pictures did not change in this part. They match their baselines and were not looked at again. Pull requests 5e and 5f have no new or changed picture.

## Performance

Not measured, and not needed. This part draws nothing new during a drag or a scroll: the code of Detail is unchanged, Feed gets one still button, and the tiles only move their colors after a pick. Pull requests 5e and 5f change how a tap is decided and draw nothing.

## Problems found

### P-1: Two things to tap on Detail were below 48 dp (AC-20). Fixed

**Found in round 1, at `e86bebc`:**

- **Phrases of the prompt.** Open "Tidal Glass". Each colored phrase can be tapped, and its touch area is its line of text: 72 px, which is **24 dp** high. Phrases also stand directly above each other.
- **Play in the design on the stage.** On the emulator it is 102 x 102 px, which is **34 dp**. A tap 22 dp from its middle did nothing, a tap on the middle played.
- **Expected:** at least 48 dp for any control on Detail.
- **Why the tests pass:** the phrases have no click action of their own, because `PromptText.kt` finds them with `detectTapGestures`. The test for Detail uses a window of 412 x 4400 dp, where the stage is larger than on a phone.

**Fixed since then, and proved in round 2, at `a0e7ec8`:**

- **Play (5e, `DesignFrame.kt`).** A design now gets 48 dp of the screen as its smallest touch target, at any scale. Play is still drawn at 102 x 102 px (34 dp), but takes touches on 144 x 144 px, which is 48 dp. The tap that did nothing in round 1, 66 px (22 dp) beside the middle, turned Play into Pause.
- **Phrases (5f, `PromptText.kt`).** A tap beside the phrases now goes to the nearest phrase whose box, grown to 48 x 48 dp inside the text, holds it. The look is the same. The taps on "Tidal Glass":

| Tap | Result |
|---|---|
| On plain words, 60 px (20 dp) below the middle of "soft orange (#F2C38B)" in line 8 of the text | Selected it: filled with the primary color, and the album art is outlined |
| On plain words, 60 px (20 dp) above the middle of "white (#FFFFFF)" in line 10 of the text | Selected it, and the title and subtitle are outlined |
| On "comfortable padding (20px)", 23 px above its middle, with "very rounded corners (32px)" in the line above | Selected the padding and not its neighbor, and the card is outlined |
| On plain words in the first line, more than 24 dp from every phrase | Selected nothing ([screenshot](evidence/part-5/test/round2-T-25-1-far-from-phrases.png)) |

The positions come from the bounds of the text and its lines of 72 px, checked against the screenshot. They are exact to about 3 px (1 dp).

**Known and decided, not failures:**

- Two phrases on lines above each other share a part of their 48 dp areas. A tap on one selects that one ([screenshot](evidence/part-5/test/round2-T-25-4-on-phrase-with-neighbor.png)).
- A tap on plain words right above or below a phrase selects that phrase, as the first two taps show.
- Two controls of a design that are closer than their touch targets share the gap, and the nearer one takes the tap. This is from the plan and was not tried.

### P-2: The status bar icons are dark on dark for a moment after a start (AC-15, AC-21)

- **To see it:** store "Dark", set the phone to light mode, and start the app cold.
- **Seen:** the dark app is fully visible at 2.61 s of the recording and the icons begin to turn white at 2.84 s. For about **0.24 s** the black icons can hardly be read.
- **Rated as minor and not as a failure:** no frame of the app is in another theme, and the icons are right from then on. The cause was not found. `drawBehindSystemBars` in `MainActivity.kt` runs with the first composition.

## Not verified

- The picks after a read error of the settings file. From the code: the flow in `DataStoreAppearanceRepository` ends after it gives the defaults, so a later pick would not show until the app starts again.
- A pick that cannot be written, for example with a full disk. From the code: `AppearanceViewModel` does not catch the `IOException`, so the app would probably crash.
- The contrast of "Dynamic". Its colors come from Android.
- The fade between screens on a release build, and the whole part on a real phone.
- "Dynamic" in Feed and Detail. It was seen on Appearance only.
- TalkBack itself. Only the texts and states that it reads were checked.
- After 5e and 5f, on the emulator: any design other than "Tidal Glass", the sizes Foldable and Tablet, the expanded stage, and taps on phrases in landscape or with a larger font. The unit tests cover a design at half its size and the rule for phrases.
- Two controls of a design that are close together, such as the two buttons of `cta_button_01`. No tap in their gap was tried.
- The width of a phrase narrower than 48 dp. Only taps above and below phrases were tried on the emulator. A unit test covers a narrow phrase in the corner of the text.

## State of the emulator

Put back as it was: portrait with auto-rotate, light mode, gesture navigation, animations on, font scale 1.0, the default wallpaper, and System, Lime Soda, Lime Soda stored in the app. The wallpaper was changed with Android's own `WallpaperManager` from a small helper, which is deleted from the emulator.

After round 2 the same state was read back: portrait with auto-rotate, light mode, gesture navigation, animations on, font scale 1.0, and System, Lime Soda, Lime Soda stored in the app. Auto-rotate was off after the flows and was turned on again, most likely because `slider-ends.yaml` sets the orientation. The debug build of `a0e7ec8` is installed, with the app's data kept.

## Questions for the developer

1. **P-2:** is the 0.24 s of dark status bar icons after a start accepted, or should a builder look for the cause?

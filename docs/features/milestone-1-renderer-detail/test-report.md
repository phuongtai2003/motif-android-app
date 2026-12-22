# Milestone 1: final test report

- Date: 23 December 2026, 02:53 to 03:25
- Commit: `0aca195` on `milestone-1/7-proof`, clean working tree. The last change to app code is `56e3433`
- Device: emulator `Pixel_10_Pro_XL`, Android 17 (API 37), 1344 x 2992 at 480 dpi, gesture navigation
- Phone: not used in this test. Where a criterion names the vivo V2352A, older phone evidence was opened and its commit is named
- Tester: Claude (Opus 5.6), did not build the milestone
- New evidence: `evidence/final/`. The `evidence/` folder is git-ignored, so the links only open in a local checkout

## Verdict

**Not ready**, by the rule that every criterion must be PASS. 33 of 35 criteria are PASS, 1 is FAIL and 1 is INCONCLUSIVE.

- **AC-25 is FAIL.** No Maestro flow has passed on the phone. All three ran there and failed. The same flows pass on the emulator.
- **AC-29 is INCONCLUSIVE.** On the phone 13 of 14 drags met the goal and one did not (74.0%). All 14 were taken before the last change to the stage.

The test also found one problem that no criterion covers: a drag that starts at the end of a slider can leave Detail and lose the edits (P-1). The developer decides whether to accept these.

## Criteria

"Unit", "UI", "screenshot" and "Konsist" tests all ran on the final code in this session. "Emulator" means by hand or with Maestro on the final code.

| AC | Result | Where it was checked | Evidence |
|---|---|---|---|
| AC-1 | PASS | Unit | `TemplateFilesTest`: three manifests, each with every field. I also read the three files |
| AC-2 | PASS | Unit, emulator | `TemplateRulesTest`: `Sampler01.kt` reads every property. On "Quiet Orchard" I changed all 13 tokens. Each of the 5 colors, opacity, blur, spacing, border and font changed 0.76% to 96.37% of the stage's pixels, and radius 0.09% (only the corners). Press at 533 ms and 85 ms: the second picture after the touch differs from rest by 0.02% and 0.39%, so the short one is faster. [Steps a](evidence/final/emulator/AC-2-sampler-token-steps-a.png), [steps b](evidence/final/emulator/AC-2-sampler-token-steps-b.png) |
| AC-3 | PASS | Unit | `TemplateManifestTest`, `TemplateRulesTest`, `TemplateRegistryTest`. In a scratch copy I planted a wrong `.part` name, an unknown placeholder and a missing registry entry. Each one made a test fail. [Log](evidence/final/gradle/planted-mistakes.txt) |
| AC-4 | PASS | Screenshot | `TemplateScreenshotTest`, 12 of its 18 baselines (280, 600, 1200 dp and 200% font). All opened: nothing clipped or overlapping |
| AC-5 | PASS | Unit | `RecipeResolvedTest`, `RecipeTokensTest`, `DetailViewModelTest` |
| AC-6 | PASS | UI, emulator | `DetailScreenTest`. `smoke.yaml` and a tap by hand: Play turns into Pause |
| AC-7 | PASS | UI, emulator | `DetailScreenTest`: one labeled row per token for each template, with the right ranges. On the emulator "Sunday Market" has no Blur and has Border width, and "Tidal Glass" has no Border width. [Controls](evidence/final/emulator/AC-7-sunday-market-end.png) |
| AC-8 | PASS | UI, emulator | `DetailScreenTest`. With the finger still down on Corner radius, the value went 30, 23, 17, 11, 4 dp. The prompt followed each time, from "very rounded corners (30px)" to "sharp corners", and the card followed too. The screen density was lowered for this, so that slider and prompt were visible together. [First](evidence/final/emulator/AC-8-finger-down-1.png), [last](evidence/final/emulator/AC-8-finger-down-5.png). See P-1 for drags that start at an end |
| AC-9 | PASS | Unit, UI, emulator | `ColorMathTest`, `ColorEditorTest`. By hand: Hue to 276° gave #782FA8. Typing `#00ff00` moved Saturation and Brightness to 100% and turned the design green. `#12` showed "Use #RRGGBB" and changed nothing. After black and then gray, the color came back violet (#6F2D9C), and the prompt said "deep violet (#6F2D9C)". [Invalid](evidence/final/emulator/AC-9-invalid.png), [gray](evidence/final/emulator/AC-9-gray.png) |
| AC-10 | PASS | Unit, UI, emulator | `DetailViewModelTest`, `DetailScreenTest`. By hand: no Press duration row with Spring. With Smooth and Linear the row is there, and the Linear prompt says "(80ms)" |
| AC-11 | PASS | Konsist | `DetailRulesTest`. The Gradle file has no `:domain:generation` |
| AC-12 | PASS | Unit | `PromptCompilerTest`, `ColorNamesTest` |
| AC-13 | PASS | Unit, UI, emulator | `PromptCompilerTest`, `DetailViewModelTest`, `DetailScreenTest`. By hand: off removes "Keep the card at most 320px wide and centered on larger screens.", and on brings back the same text. [Off](evidence/final/emulator/AC-13-off.png) |
| AC-14 | PASS | Unit, UI, emulator | `TemplateRulesTest`, `DetailScreenTest`. By hand: a tap outlines the card and fills the phrase's background. A second tap brings back the first picture (0.0% of pixels differ). Another phrase moves the outline. For "teal" both the album art and the button are outlined. [Card](evidence/final/emulator/AC-14-radius-outline.png), [two parts](evidence/final/emulator/AC-14-primary-outline-moved.png) |
| AC-15 | PASS | UI, emulator | `DetailScreenTest`. By hand: Copy, then paste into the hex field. The 596 pasted characters equal the shown prompt. [Copy](evidence/final/emulator/AC-15-copy.png) |
| AC-16 | PASS | Unit, UI, screenshot, emulator | `DesignFrameTest`, the `stageSizes` baselines. By hand Phone is the default and the play button gets smaller: 102, 90 and 55 pixels wide |
| AC-17 | PASS | UI, screenshot, emulator | `DetailScreenTest`. Portrait: stage on top. Landscape: side by side. [Landscape](evidence/final/emulator/AC-18-landscape.png) |
| AC-18 | PASS | Unit, emulator | `DetailViewModelTest`. By hand: radius 11 dp, Tablet and the "teal" outline were all kept in landscape and back in portrait. [Landscape](evidence/final/emulator/AC-18-landscape.png), [portrait](evidence/final/emulator/AC-18-portrait-again.png) |
| AC-19 | PASS | Screenshot, emulator | `DetailSizesScreenshotTest`, 16 baselines, all opened: nothing clipped. They show only the top of the panels, so I scrolled through all panels of "Tidal Glass" at 200% font on the emulator, with a color editor open: nothing clipped. Images `evidence/final/emulator/AC-19-font200-*.png` |
| AC-20 | PASS | Phone evidence, **older code**: part 5 code `602d410` with the font of part 6, before `56e3433`. Emulator on the final code | Phone: soft circle edge at [24 dp](evidence/phone-part-5/phone-tidal-blur-24.png), sharp at [0 dp](evidence/phone-part-5/phone-tidal-blur-0.png). The blur code and the template have not changed since, but the stage around them has. The final code shows the same on the emulator with `blur.yaml` |
| AC-21 | PASS | Phone evidence, **older code**: part 1, later committed as `9ca086b`. Emulator on the final code | Phone Feed in [light](evidence/part-1/AC-21-feed-light.png) and [dark](evidence/part-1/AC-21-feed-dark.png): circles soft behind the cells, sharp between them. The glass code has not changed since. Emulator, final code: [light](evidence/final/emulator/AC-21-feed-light.png), [dark](evidence/final/emulator/AC-21-feed-dark.png), [Detail dark](evidence/final/emulator/AC-21-detail-dark.png) |
| AC-22 | PASS | Konsist, search | `GlassRulesTest`. In app code Haze is named only in `GlassBlur.kt`. The catalog has Compose BOM 2026.12.00, which is UI 1.13.1 |
| AC-23 | PASS | Unit, emulator | `InMemoryDesignRepositoryTest`. I opened all 10 designs from Feed: 4 music cards, 3 samplers, 3 buttons, each with its own texts. Images `evidence/final/emulator/AC-23-*.png` |
| AC-24 | PASS | Build | `./gradlew check` passes, also with every task forced to run (489 of 489) |
| AC-25 | **FAIL** | Phone evidence of the final app code (02:40). Emulator | Phone: 0 of 3 flows passed. [Folder](evidence/final/maestro-vivo/). Emulator: 3 of 3 pass |
| AC-26 | PASS | Unit | `TemplateRulesTest`. An extra call on a `.part` line and a `MaterialTheme` import, planted in a scratch copy, made it fail |
| AC-27 | PASS | Unit | `PromptCoverageTest` |
| AC-28 | PASS | UI, emulator | `DetailScreenTest`. By hand: Expand hides the panels and the play button grows from 90 to 104 pixels. Back and Collapse both bring the panels back at the same scroll position, with radius 11 dp and Foldable. The next Back goes to Feed. [Expanded](evidence/final/emulator/AC-28-expanded.png) |
| AC-29 | **INCONCLUSIVE** | Phone evidence, **older code**: `d5695dd`, before `56e3433` | 14 drags, recomputed by me from the raw files. 13 are at 98.3% to 100%, one is at 74.0%. `evidence/phone-part-7/after-d5695dd/` |
| AC-30 | PASS | Screenshot | `TemplateScreenshotTest`, the 6 smallest and largest baselines. All opened: nothing clipped |
| AC-31 | PASS | Unit | `SamplePromptsTest` compares `docs/sample-prompts.md`. An edited copy of the file made it fail |
| AC-32 | PASS | Unit, screenshot, emulator, APK | `MotifTypographyTest`, the type specimen with four different weights. Feed, Detail and Model benchmark show the font in light and dark mode. The APK holds the font file (3,910,784 bytes) and asks for no `INTERNET` permission. No Gradle file names Google Play services. [Benchmark light](evidence/final/emulator/AC-32-benchmark-light.png), [dark](evidence/final/emulator/AC-32-benchmark-dark.png) |
| AC-33 | PASS | UI, Konsist | `DesignThemeTest` compares pixel by pixel. `RenderRulesTest` |
| AC-34 | PASS | Search | The license is `core/designsystem/licenses/GoogleSansFlex-OFL.txt`. It is in the font's module, not in the same folder as the font. The overview names font, version, source and checksum. The checksum is right |
| AC-35 | PASS | Unit, screenshot, emulator | `DesignFrameTest`, the `stageTemplates` and `stageSizes` baselines. In portrait the background fills the stage and the component is whole, with the keyboard [open](evidence/final/emulator/AC-35-keyboard-open.png) and [closed](evidence/final/emulator/AC-35-keyboard-closed.png). In landscape with the keyboard open [no stage is visible](evidence/final/emulator/AC-35-landscape-keyboard.png). The criterion itself names that as an accepted gap |

## Criteria that are not a plain PASS

- **AC-25, FAIL.** The criterion says "Given the phone". `smoke.yaml` started the app and then failed at `Assert "Feed" is visible`. `blur.yaml` and `slider.yaml` failed in `launchApp`. Maestro's own log says "Device server died during 'viewHierarchy'" and "UNAVAILABLE: Keepalive failed". I found no app crash in the saved logs. So the likely cause is Maestro's helper on this phone, not the app. The runs do not prove that the flows would pass.
- **AC-29, INCONCLUSIVE.** The first "Blur" drag after an install reached 74.0% (90th percentile 38 ms). The goal is 90%. The cause is not known. The other 13 runs passed, so the result is flaky. No phone number exists for the final code. The measurement used a build that is not debuggable, as decision 10 allows.
- **AC-20 and AC-21, PASS with older phone evidence.** The phone pictures come from earlier commits. The final code was seen on the emulator only.
- **AC-35, PASS with an accepted gap.** See decision 11 in `requirements.md`.

## Test runs

| Command | Passed | Failed | Not run |
|---|---|---|---|
| `./gradlew cleanTest cleanTestDebugUnitTest test --no-build-cache --continue` | 320 tests | 0 | 0 |
| `./gradlew verifyRoborazziDebug` (own call) | passed | 0 | 0 |
| `./gradlew check` | passed | 0 | 0 |
| `./gradlew check --rerun-tasks --no-build-cache --continue` | 489 of 489 tasks, 320 tests | 0 | 0 |
| `maestro --device emulator-5554 test .maestro/smoke.yaml` | 11 steps | 0 | 0 |
| `maestro --device emulator-5554 test .maestro/blur.yaml` | 15 steps | 0 | 0 |
| `maestro --device emulator-5554 test .maestro/slider.yaml` | 13 steps | 0 | 0 |
| Maestro on the vivo, run before this test, only read here | 0 flows | 3 | 0 |

- Tests per module: architecture 17, designsystem 6, render 45, data:design 23, data:generation 8, domain:design 47, domain:generation 57, benchmark 21, detail 90, feed 6.
- Lint reports 0 errors and 4 warnings: 3 in `:app` and 1 in `:feature:benchmark:impl`.
- The installed APK has the same SHA-256 as the build output.
- Extra, does not decide AC-29: the frame-time script on the emulator with the debug build gave 77.8% for "Blur" (63 frames) and 66.1% for "Corner radius" (62 frames).
- The emulator's crash log has no entry for the app.

### Test cases of the plans

"Ran" means on the final code in this session and passed.

| Plan | Ran | Not run, or only in part |
|---|---|---|
| Part 1 | T-1 to T-13, T-17 | T-14: phone run read, failed (AC-25). It passes on the emulator. T-15 and T-16: phone pictures of older commits opened, repeated on the emulator |
| Part 2 | T-1 to T-16, T-18 | T-17: done on the emulator, not on the phone. All 10 designs opened. A press was tried on a music card and a sampler, not on a button design |
| Part 3 | T-1 to T-13, T-15 | T-14: I did not judge the grammar of all 10 prompts |
| Part 4 | T-1 to T-18, T-20 | T-19: done on the emulator, not on the phone |
| Part 5 | T-1 to T-19, T-21 | T-20: phone pictures of older code opened for radius, blur and color. Rotation done on the emulator only |
| Part 6 | T-1 to T-4, T-6 to T-8 | T-5: the phone pictures show the new font in dark mode only. Light mode was seen on the emulator. T-9: `check` passes, but I did not measure the APK's size change |
| Part 7 | T-1 to T-5, T-7, T-8, T-10 to T-13, T-15 to T-17 | T-6: not run, older phone files recomputed (AC-29). T-9: Maestro failed on the phone. Rotation and 200% font were done on the emulator only. T-14: not run, it needs a non-debuggable build |

T-7 of part 7 was run with the label "No such slider": exit code 2 and "Slider No such slider not found".

## Problems found

**P-1. A drag that starts at the end of a slider can leave Detail and lose the edits.**

1. Use a phone in portrait with gesture navigation. Open "Tidal Glass".
2. Drag Corner radius to 40 dp, its highest value.
3. Put the finger on the thumb and drag it back to the left.

- Expected: the radius gets smaller.
- Actual: Feed opens and the edits are gone. It also happens at 0 dp when the thumb is dragged to the right. It happened every time: 2 of 2 tries at the right end ("Sunday Market" at Surface opacity 100%, "Tidal Glass" at 40 dp), and 1 of 1 at the left end.
- Likely cause: the thumb is about 22 dp from the edge of the screen, inside Android's back gesture zone.
- `design.md` names this for the lowest value and the left edge only. It also happens at the highest value and the right edge. "Known gaps" in `docs/project-overview.md` does not list it.
- I kept AC-8 as PASS, because drags that start inside the slider work and the criterion is about changes during the drag. Someone could judge that differently.

**P-2. `parts.md` is out of date.** Its table says that the final test "was left out by the developer". Part 7 there is "done when all Maestro flows pass on the vivo", which has not happened. The milestone was ticked in the brief (`55b7b9e`) before this test.

## Known gaps in `docs/project-overview.md`

| Gap | What I saw |
|---|---|
| Sample data only, edits are lost on leaving Detail | Confirmed |
| Kotlin 2.4.21 because of Hilt | Version confirmed. The failure with 2.5.0 was not tried |
| AGP brings an older Kotlin plugin | Not checked |
| ABI check does not work in Android libraries | Not tried. `checkKotlinAbi` runs and passes for the three `api` modules |
| Feed uses two fixed columns | Confirmed by sight |
| Hilt's KSP deadlock | Not seen in my builds |
| Token ranges exist twice | Confirmed. The test that compares them passes |
| Blank first frame in screenshot tests | Not checked |
| Scroll position can be lost on rotation | Not checked near the end of the panels |
| A template's own state resets on rotation | Confirmed: Pause was Play again |
| The release build does not start | Not checked |
| Frame times on the vivo | The numbers after the fix are confirmed from the raw files. They are from `d5695dd` |
| Landscape with the keyboard open | Confirmed: no design is visible and the hex field is cut |
| Phone and Foldable look nearly the same in a low stage | Confirmed in the `stageSizes` baselines |
| TalkBack and reaching a phrase with a hardware keyboard | Not checked. The accessibility actions have a passing test |
| No Maestro flow has passed on the vivo | Confirmed from the logs. `DeviceServerDiedException` is not in the evidence folder. Maestro's own log for that run has "Device server died" |
| The filled stage was seen on the emulator only | Confirmed. No phone picture I opened shows the filled stage |

## Not covered

- **The final code on the phone.** To check by hand: open "Tidal Glass", move Blur from 24 to 0, look at Feed in both modes, and run `scripts/slider_frame_times.py` on a non-debuggable build, including the first drag after an install.
- **P-1 on the phone.** Try it with the phone's own navigation setting.
- **TalkBack**, a hardware keyboard, and a real foldable or tablet.
- **The release build.**
- **The system stopping the app in the background.** Going Home and coming back kept the edited value.
- **The "not found" screen on a device.** No path in the app leads to it. A UI test covers it.
- **Pasting the 10 prompts into another AI tool.** That is the developer's manual check.

The emulator's settings were put back and compared with the values before the test. The emulator was then shut down.

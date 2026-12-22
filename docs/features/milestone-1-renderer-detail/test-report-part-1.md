# Milestone 1, part 1: renderer and blur test report

- Date: 23 December 2026, 00:02 to 00:18
- Commit: `6b72565` plus the uncommitted part 1 working tree
- Phone: vivo V2352A, Android 16, build `PD2352B_A_16.2.18.0.W10`, 1080 x 2400
- Emulator: `Pixel_10_Pro_XL`, Android 37 image, 1344 x 2992, used only for the unmodified Maestro flows
- Tester: Claude (Opus 5.6), did not build the feature
- Evidence: `evidence/part-1/` is git-ignored, so the links only open in a local checkout

Note added on 23 December 2026 by the planning session: after this test the parts were renumbered and AC-26 to AC-31 were added (`parts.md`). "Part 2" to "Part 5" in the tables below are the old numbers. D-2 and D-4 were fixed before the pull request of part 1.

## Verdict

**Not ready.** The app does what part 1 promised in portrait, and the blur works on the phone. Two things are open:

- **Maestro did not pass on the phone.** Both flows pass on the emulator. On the vivo, Maestro's helper stopped answering twice, and the third install was declined on the phone. The same steps passed on the phone when driven by `adb`. Step 7 of the plan stays unticked.
- **AC-20 is INCONCLUSIVE** because its slider clause needs part 4. The blur itself is proven.

Also decide about D-1 (Detail is cut off in landscape) and D-2 (the flows delete the Gemma model file on a real phone).

## Criteria

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-5 | PASS | Unit tests T-1 to T-5 and T-9. On the phone, "Tidal Glass" gives only 5 of 12 tokens, and the card is drawn with the template's white text, white 14% surface, sans font and 20 dp space | [test-cases.txt](evidence/part-1/test-cases.txt), [phone](evidence/part-1/AC-20-tidal-glass-blur-24.png) |
| AC-6 | PASS | On the phone in portrait, all 6 designs open with their own colors, texts, corners and font. Play turned into Pause on the 5 where it was tapped (all but "Paper Lantern"). In landscape the button can't be reached, see D-1 | [video](evidence/part-1/AC-6-smoke-flow-adb.mp4), [frames](evidence/part-1/AC-6-smoke-flow-frames.png), [steps](evidence/part-1/phone-smoke-adb-steps.txt), `design-*.png` |
| AC-20 | INCONCLUSIVE | Proven on the phone: with `blur` 24 the circle's edge is a wide soft fade behind the card and sharp beside it. With `blur` 0 it is one sharp line through the card. **Not testable yet:** "moving the `blur` slider to 0", because the slider is part 4. Two recipes stand in for it | [side by side](evidence/part-1/AC-20-side-by-side-crops.png), [blur 24](evidence/part-1/AC-20-tidal-glass-blur-24.png), [blur 0](evidence/part-1/AC-20-paper-lantern-blur-0.png) |
| AC-21 | PASS | Feed on the phone: the background circles have a sharp edge between the cells and a soft one behind them, in both modes | [light](evidence/part-1/AC-21-feed-light.png), [dark](evidence/part-1/AC-21-feed-dark.png) |
| AC-22 | PASS | Search: `dev.chrisbanes.haze` is imported only in `core/designsystem/.../GlassBlur.kt`. Only `core/designsystem/build.gradle.kts` depends on it. `androidx.compose.ui:ui` resolves to 1.13.1 from BOM 2026.12.00 | [search and dependencies](evidence/part-1/AC-22-haze-and-compose.txt) |
| AC-1, 2, 3, 4, 23 | Not in this part | Part 2 | |
| AC-12, 13, 14, 15 | Not in this part | Part 3 | |
| AC-7, 8, 9, 10, 11 | Not in this part | Part 4 | |
| AC-16, 17, 18, 19, 24, 25 | Not in this part | Part 5 | |

## Test runs

| Command | Passed | Failed | Not run |
|---|---|---|---|
| `./gradlew cleanTest cleanTestDebugUnitTest test --no-build-cache` | 142 tests | 0 | 0 |
| `./gradlew verifyRoborazziDebug` (own call) | passed | 0 | 0 |
| `./gradlew check` | passed | 0 | 0 |
| `./gradlew check --rerun-tasks --no-build-cache` (471 of 471 tasks executed) | 142 tests, lint, ABI | 0 | 0 |
| `./gradlew installDebug` on the phone | passed | 0 | 0 |
| Emulator: `maestro test .maestro/smoke.yaml`, unmodified | 11 of 11 steps | 0 | 0 |
| Emulator: `maestro test .maestro/blur.yaml`, unmodified, run twice | 10 of 10 steps each | 0 | 0 |
| Phone: smoke flow in Maestro, without `clearState`, 2 runs | 1 step | "Feed is visible": helper timed out after 120 s | the rest |
| Phone: smoke flow in Maestro, without `launchApp`, 1 run | | helper install declined | all steps |
| Phone: blur flow in Maestro | | | not run |
| Phone: the steps of both flows through `adb` | all | 0 | 0 |

Tests by module: architecture 14, `core:designsystem` 1, `core:render` 7, `data:design` 3, `data:generation` 8, `domain:design` 19, `domain:generation` 55, `feature:benchmark:impl` 21, `feature:detail:impl` 8, `feature:feed:impl` 6. Lint: 0 errors, 4 warnings (3 in `:app`, about newer versions, and 1 in `:feature:benchmark:impl`). Screenshot baselines did not change.

### Plan test cases

| ID | Result | Note |
|---|---|---|
| T-1, T-2, T-4 | PASS | Assert what the row says |
| T-3 | PASS | Checks 5 of the 13 fallback values. The fallback colors, `radius` and `space` are not asserted |
| T-5, T-6, T-7, T-8, T-9 | PASS | Assert what the row says |
| T-10 | PASS, weaker than its row | Checks a list written in the test, `listOf(musicCard03)`, not what the repository returns. A manifest added only to the repository would be missed. The plan's "Changes" section says so |
| T-11 | PASS | Confirmed by search too |
| T-12 | PASS | Matches the import `androidx.compose.material3.MaterialTheme` by name, so a wildcard import would not be caught |
| T-13 | PASS | 55 tests. The test diff is imports only, and the manifest's values are the same |
| T-14, T-15 | PASS on the emulator with Maestro, and on the phone with `adb`. **Maestro on the phone: failed (T-14), not run (T-15)** | See D-3 |
| T-16 | PASS | Scrolling smoothness was not measured. Six cells don't fill the screen in portrait |
| T-17 | PASS | |

## Problems found

### D-1: In landscape, Detail cuts off the design (medium)

- Steps: open "Tidal Glass", turn the phone to landscape.
- Expected: the whole card can be seen or reached.
- Actual: only the middle of the artwork is visible. The title, the subtitle and the Play button are cut off, and nothing scrolls. Android reports the Play button's bounds as `[0,0][0,0]`.
- Likely cause: the card is taller than the stage, and the stage clips it. Part 5 plans the scaled stage and side-by-side layout (AC-16, AC-17), so this may be accepted until then.
- Evidence: [rotation-detail-landscape.png](evidence/part-1/rotation-detail-landscape.png)

### D-2: The Maestro flows delete the model file on a real phone (high for the developer's data)

- `smoke.yaml` and `blur.yaml` start with `clearState: true`, which clears the app's data. On this phone that includes `files/models/gemma-4-E2B-it.litertlm` (2.5 GB) and 20 saved benchmark results.
- I saw this before running, so nothing was deleted. On the phone I used temporary copies without `clearState`. The project's flow files are unchanged.
- `smoke.yaml` already had this line before part 1. `blur.yaml` is new.
- Suggestion: remove `clearState` from both. The app stores nothing these flows depend on.

### D-3: Maestro does not work on the vivo yet (medium)

- Twice, `launchApp` was reported as done and then reading the screen timed out: `DeviceServerDiedException: Device server died during 'viewHierarchy' ... 120009ms since last byte`.
- Motif was open with no crash, and Android's own `uiautomator dump` read the same screen in 2.5 s, so the app is probably not the cause.
- Likely cause, not proven: the phone's system pauses Maestro's helper app once another app is in front. The helper's last log line comes before Motif appeared.
- Each run also needs the helper installs approved on the phone. The third run ended with `INSTALL_FAILED_ABORTED: User rejected permissions`, so I stopped there.

### D-4: `blur.yaml` does not save its screenshots where it says (low)

- Maestro 2.14 accepts the path but puts it under its own folder: `~/.maestro/tests/<time>/blur/takeScreenshot/docs/features/.../tidal-glass-blur-24.png`. Nothing appears in `evidence/`.
- Suggestion: use short names in the flow and pass `--test-output-dir`.

### Notes

- Rotation resets Pause to Play. The plan says it will.
- `domain:generation` and the other changed modules pass. No crash, ANR or Haze message in the phone's log during the `adb` runs: [logcat-extract.txt](evidence/part-1/logcat-extract.txt).
- The system Back key returns to Feed. Detail comes back after Home, and after the process was killed in the background.

## Not covered

- **Maestro on the vivo.** Remove `clearState` first (D-2). Then accept both helper installs on the phone and run `maestro test .maestro/smoke.yaml`. If it hangs again, allow background activity for the "Maestro" app in the phone's battery settings, or keep Maestro on the emulator.
- **The slider clause of AC-20.** Part 4 builds the slider, and the plan repeats this check in part 5.
- **The Back swipe gesture.** Only the Back key event and the on-screen Back button were used.
- **200% font size and other widths.** Parts 2 and 5.

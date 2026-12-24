# Milestone 2, part 4: color picker and slider ends test report

- Date: 24 December 2026, 18:28 to 18:38
- Commit: `43c17a5` on `milestone-2/4d-landscape-keyboard`, with pull requests 4a, 4b, 4b2, 4c and 4d
- Emulator: `Pixel_10_Pro_XL`, Android 17, gesture navigation, debug build. No phone was used. Device time: about 9 minutes
- Tester: Claude (Opus 5.6), did not build the feature
- Evidence: `evidence/part-4/test/` is git-ignored, so the links only open in a local checkout

## Verdict

**Ready.** All six criteria pass. No failure was found.

## Criteria

| AC | Result | How it was checked | Evidence |
|---|---|---|---|
| AC-29 | PASS | Emulator at 917 x 412 dp in landscape with the real keyboard: the hex field ends at 471 px and the keyboard starts at 519 px. The whole design is visible in the stage. The hex field is the first control. `DetailScreenTest` and two pictures show the same | [screenshot](evidence/part-4/test/AC-29-landscape-keyboard.png) |
| AC-36 | PASS, for up to four sliders at one edge (decision 19) | `slider-ends.yaml`: "Corner radius" and "Hue" dragged away from both ends in portrait, "Corner radius" from the highest value in landscape, Detail stayed open. With "Corner radius" at 0 dp, a swipe from the left edge next to the stage opened Feed. All sliders share `EdgeSafeSlider` (6 tests) | [flow](evidence/part-4/test/AC-36-slider-ends-flow.txt), [back](evidence/part-4/test/AC-36-back-from-edge.txt) |
| AC-37 | PASS | Pictures at 412 dp, 915 x 412 and 200% font size, light and dark. `ColorPickerTest` checks the order inside the Colors card, and `ColorTracksTest` the colors of the tracks | [pictures](evidence/part-4/test/gradle-verify-roborazzi.txt) |
| AC-38 | PASS | Emulator: Saturation dragged to 67% changed the preview, the hex field (`#FF5454`) and the design. A tap on the teal swatch moved the sliders and changed the design. No keyboard opened. Typed values, the error and the prompt: `ColorPickerTest`, `DetailViewModelTest` and the picture `invalidHex` | [drag](evidence/part-4/test/AC-38-slider-drag.png), [values](evidence/part-4/test/AC-38-39-picker.txt) |
| AC-39 | PASS | Emulator: four swatches for five color rows, because white is used twice, in the order of the rows. The tapped swatch has the check and is read as "teal, #2FA8A0", checked. `DetailViewModelTest`: the swatches stay the same after an edit | [swatch](evidence/part-4/test/AC-39-swatch-tap.png) |
| AC-40 | PASS | Emulator: "Background" open, then "Surface" opened. Its swatch, name and hex value are whole and visible. `ColorPickerTest`: a heading that is in view does not move | [heading](evidence/part-4/test/AC-40-surface-heading.png) |

## Test runs

| Run | Result |
|---|---|
| `./gradlew check` | BUILD SUCCESSFUL. Only the architecture tests (19) ran. Gradle took the other test results from its cache |
| `./gradlew verifyRoborazziDebug` | BUILD SUCCESSFUL. It really ran the tests of the five modules with screenshots, 283 in all, `:feature:detail:impl` (143) and `:core:designsystem` (30) included. 0 failed |
| Result files of all modules | 440 tests, 0 failed, 0 skipped. 138 of them, in five modules without screenshots, come from the cache |
| `smoke.yaml`, `slider.yaml`, `blur.yaml`, `slider-ends.yaml` | All four passed on the first run (16, 36, 28 and 135 s) |

## Screenshot tests

All pictures match their baselines. The 11 pictures of part 4 were looked at once:

| Pictures | What they show |
|---|---|
| `ColorPickerScreenshotTest`, 412 dp, light and dark | AC-37: preview, hex field and the three colored tracks. Of the swatches only the label, cut at the edge |
| The same, 915 x 412, light and dark | AC-37: the same, with the lower edge of Brightness cut |
| The same, 200% font size, light and dark | AC-37: preview, hex field, Hue and Saturation. Brightness is cut |
| `colorEditorLight`, `colorEditorDark` | AC-37 and AC-39: the three sliders and the whole swatch row, with the check on the open color |
| `invalidHex` | AC-38: "Use #RRGGBB", with the preview and the sliders unchanged |
| `landscapeKeyboardLight`, `landscapeKeyboardDark` | AC-29: the design and the whole hex field in the upper part, with no top bar and no size group |

## Performance

Not measured again. The builder of 4b measured one 2-second drag of "Hue" on the emulator with a release build: **98.4% of 123 frames within 32 ms**, 90th percentile 18 ms. The limit of AC-24 is 90%. This is an indication only, because AC-24 names the vivo V2352A.

## Not verified

- The frame times on the phone, and after 4c and 4d. The measurement is from 4b, before the swatch row.
- The swatch row at 915 x 412 and at 200% font size. No picture shows it, because it is below the edge.
- The error text in landscape with the real keyboard. Only a tap on the field was tried.
- Dragging the thumbs of "Saturation" and "Brightness" away from the edge on a device. They use the same slider as "Hue".
- A keyboard that is higher than the one of the emulator.
- TalkBack itself. Only the texts and states that it reads were checked.

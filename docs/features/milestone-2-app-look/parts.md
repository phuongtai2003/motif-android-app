# Milestone 2 parts

Status: Approved by the developer on 23 December 2026, together with the six plans. Part 1 is built first.

Changed on 23 December 2026: the color picker and the slider ends are a new part 4, so Appearance is part 5 and the proof part 6. Later the same day each part was cut into small pull requests, because the developer asked to split a part when it is large. The six parts and their order did not change.

Changed on 24 December 2026: part 3 gets one more pull request, 3e, the gradient behind Feed that the developer asked for on that day. Its plan is `plan-part-3e.md`, approved on the same day.

Changed on 24 December 2026, before part 6 was built: part 6 gets three pull requests in front of its docs, 6a to 6c, for the three faults that the reports of part 5 left open and that the developer decided to fix (decision 21 in `requirements.md`). The docs are now 6d and the final test 6e. `plan-part-6.md` was written again for it.

## Overview

| Part | Goal | Depends on | Size | Pull requests | Plan | Status |
|---|---|---|---|---|---|---|
| 1. Theme base | The expressive theme, the four themes in light and dark, rounded titles, stickers and icons exist in `:core:designsystem` | Nothing | M | 3 | `plan-part-1.md` | Built and merged |
| 2. Feed and test screen | Feed and the test screen of Milestone 0 are built from Material components, and each Feed card draws its design | 1 | M | 5 | `plan-part-2.md` | Built and merged |
| 3. Detail | Detail is built from Material components, and glass leaves the app. Feed gets a gradient behind its cards | 2 | L | 8 | `plan-part-3.md`, `plan-part-3e.md` | Built and tested, see `test-report-part-3.md` |
| 4. Color picker and slider ends | A color can be picked or typed with the design in view, also on a phone in landscape, and a drag from the end of a slider no longer leaves Detail | 3 | M | 5 | `plan-part-4.md` | Built and tested, see `test-report-part-4.md` |
| 5. Appearance | The user picks the mode and a theme for each mode, and the app remembers it | 4 | L | 9 | `plan-part-5.md` | Built and tested, see `test-report-part-5.md` and `security-report-part-5.md` |
| 6. Fixes, proof and docs | Three faults of part 5 are fixed. Frame times, flows, docs and the final test of the milestone | 5 | M | 5 | `plan-part-6.md` | Built and tested, see `test-report.md` and `security-report-part-6.md` |

The parts are built one after the other. Part 4 changes the files that part 3 rebuilds. Parts 3 and 5 both change `MotifApp.kt` and the design system. So no two parts run at the same time.

## Pull requests

"Lines" is an estimate of changed code and test lines. Pictures and docs are not counted.

| PR | Branch | What it does | Lines |
|---|---|---|---|
| 1a | `milestone-2/1a-color-schemes` | The eight color schemes as values, with the contrast test. Nothing on screen changes | 500, of which 400 are color values |
| 1b | `milestone-2/1b-expressive-theme` | `MotifTheme` uses the expressive theme, Lime Soda and rounded titles. The old themes are deleted | 250 |
| 1c | `milestone-2/1c-stickers-icons` | Stickers, the loading indicator and the icons, with the rule for the experimental opt-in | 250 |
| 2a | `milestone-2/2a-feed-cards` | Feed's top bar, cards with a title and a type sticker, 2, 3 or 4 columns, the empty state | 350 |
| 2a2 | `milestone-2/2a2-feed-size-pictures` | Feed held in pictures at every width, in landscape and at 200% font size. Split from 2a, which grew past 400 lines | 120 |
| 2b | `milestone-2/2b-feed-previews` | Each card draws its design. The frame-time script learns to scroll Feed | 300 |
| 2c | `milestone-2/2c-test-screen` | The test screen of Milestone 0 in Material components | 200 |
| 2d | `milestone-2/2d-expand-animation` | The panels of Detail slide out and in on Expand and Collapse. Added on 23 December 2026, when the developer asked for it | 70 |
| 3a | `milestone-2/3a-detail-bar-groups` | Detail's top bar with Back and Expand, and the stage with larger corners | 250 |
| 3a2 | `milestone-2/3a2-button-groups` | Button groups for the size and the options. Split from 3a, which grew past 400 lines | 320 |
| 3b | `milestone-2/3b-prompt-card` | The prompt card and the Copy split button with its menu | 370 |
| 3b2 | `milestone-2/3b2-phrase-colors` | The phrase colors. Split from 3b, which grew past 400 lines | 280 |
| 3c | `milestone-2/3c-control-cards` | The control cards with stickers, value pills and stock sliders. Expand is read as a plain button | 340 |
| 3c2 | `milestone-2/3c2-color-row` | The color row with a larger swatch and an arrow that turns, opened with the motion of the theme. Split from 3c, which grew past 400 lines | 100 |
| 3d | `milestone-2/3d-remove-glass` | "Not found" becomes a card. `GlassSurface` and `MotifBackground` are deleted, with the rule that keeps blur in `:core:render` | 180 |
| 3e | `milestone-2/3e-feed-gradient` | Soft clouds in the colors of the theme behind Feed. Added on 24 December 2026, when the developer asked for it | 220 |
| 4a | `milestone-2/4a-slider-ends` | Android's back gesture stays off the thumb of every slider | 200 |
| 4b | `milestone-2/4b-color-picker` | The preview next to the hex field, and the three sliders with colored tracks | 350 |
| 4b2 | `milestone-2/4b2-heading-in-view` | A color row that opens keeps its heading in view. Split from 4b, to keep it under 400 lines | 80 |
| 4c | `milestone-2/4c-swatches` | The swatch row with the design's own colors | 250 |
| 4d | `milestone-2/4d-landscape-keyboard` | The layout for a phone in landscape with the keyboard open | 150 |
| 5a | `milestone-2/5a-appearance-storage` | `:domain:settings` and `:data:settings` with DataStore. Nothing on screen changes | 300 |
| 5b | `milestone-2/5b-app-appearance` | The app takes the stored choices from its first frame, and "Dynamic" exists | 300 |
| 5c | `milestone-2/5c-appearance-viewmodel` | `:feature:settings` with its key and the ViewModel of Appearance. Nothing on screen changes | 115 |
| 5c2 | `milestone-2/5c2-appearance-screen` | The Appearance screen with the mode and the two theme lists. No button leads to it yet. Split from 5c, which grew past 400 lines | 395 |
| 5c3 | `milestone-2/5c3-feed-opens-appearance` | The Appearance button in Feed. Split from 5c on 24 December 2026, before it was built, because its estimate was at the limit | 100 |
| 5d | `milestone-2/5d-appearance-preview` | The two preview tiles, the wide layout and the size pictures | 300 |
| 5d2 | `milestone-2/5d2-appearance-proof` | Touch target tests for the three screens, the Appearance flow and the review of the components. Split from 5d on 24 December 2026, before it was built | 150 |
| 5e | `milestone-2/5e-stage-touch-targets` | Every control of a design on the stage has 48 dp to the touch. Added on 24 December 2026, after the test of part 5 | 60 |
| 5f | `milestone-2/5f-phrase-touch-targets` | Every phrase of the prompt has 48 x 48 dp to the touch, with the look as it is. Added on 24 December 2026, after the test of part 5 | 90 |
| 6a | `milestone-2/6a-save-failure` | A pick that cannot be saved shows a message and no longer closes the app. Added on 24 December 2026, before part 6 was built | 200 |
| 6b | `milestone-2/6b-read-error` | After a read error of the settings file, the next stored pick shows at once. Added on the same day | 60 |
| 6c | `milestone-2/6c-start-status-bar` | The icons of the status bar can be read from the first frame after a start. Added on the same day | 60 |
| 6d | `milestone-2/6d-docs` | The project docs describe the new look | docs |
| 6e | `milestone-2/6e-final-test` | The final test report and the security report of part 6 | docs |

Decided by the developer on 23 December 2026, for all parts:

- 20 small pull requests, and not about 12 medium ones. They are 35 since 2a, 3a, 3b, 3c, 4b and 5d were split in two, 5c in three, and 2d, 3e, 5e, 5f, 6a, 6b and 6c were added.
- The eight icons are downloaded from Google's public Material Symbols repository in PR 1c.
- `androidx.datastore:datastore-preferences:1.3.0` is added in PR 5a.
- The scroll of Feed is measured on the phone right after PR 2b. The builder asks again before each use of the phone.

Rules for every pull request:

- **Size:** at most about 400 changed lines, without pictures, docs and color values. When a pull request grows past that while it is built, split it again before opening it.
- **Order:** each branch starts from the one before it, so the pull requests are stacked. They are merged from top to bottom.
- **Whole:** `./gradlew check` passes, the app works, and no control is shown that does nothing yet.
- **Code:** `.claude/rules/clean-code.md`, `conventions.md` and `preferences.md`. The builder rereads the diff once against them before the pull request is opened: names that need no comment, functions that do one thing, at most 2 levels of nesting, no dead code.
- **Pictures:** a pull request that changes a screen records its baselines again and says which ones changed.
- **Stop:** after each part the developer reviews before the next part starts.

## Part 1: Theme base

Goal: the new theme exists, and the app already opens in Lime Soda.
Build: `MotifTheme` on `MaterialExpressiveTheme` with the expressive motion scheme. The four themes as full color schemes for light and dark, as fixed values from `colors.md`. The type scale with rounded emphasized styles. One file with the stickers and the wrapped loading indicator, the only place with the experimental opt-in, and the architecture test for it. The icons. A unit test for contrast, and one screenshot for each scheme.
Leave out: any change to a screen's layout. The screens keep their glass panels and only take the new colors and type. The picker, "Dynamic" and storage.
Touches: `:core:model`, `:core:designsystem`, `:architecture-tests`, the screenshot baselines of the app screens.
Completes: AC-8, AC-23, AC-31
Hidden by: nothing to hide. The old lists (Paper, Ink and the others) are removed, and nothing let the user pick them.
Done when: the screenshot sheet shows eight schemes, the contrast test passes, and the app opens in Lime Soda in light and in dark mode.

## Part 2: Feed and test screen

Goal: Feed shows its designs in the new look.
Build: Feed's large top bar with the title badge, cards with a live preview, the type stickers, 2, 3 or 4 columns, the empty state. The test screen with cards and the loading indicator. The frame-time script learns to scroll Feed, so the speed of the previews is known now and not only in part 6.
Leave out: the Appearance button, which comes with part 5. Detail.
Touches: `:feature:feed:impl` (now also uses `:core:render`), `:feature:benchmark:impl`, `:core:designsystem`, `.maestro/`, `scripts/`.
Completes: AC-32, AC-35
Hidden by: nothing to hide.
Done when: Feed shows ten previews on the emulator, the smoke flow passes, and the new baselines of Feed exist at every width of AC-22.

## Part 3: Detail

Goal: Detail is in the new look, no screen has a glass panel, and Feed looks more lively.
Build: the top bar with Back and Expand, button groups in place of segmented buttons, cards for the prompt and the controls, the Copy split button with its menu, phrase backgrounds, value pills, the color row with the color editor of Milestone 1 inside it. `GlassSurface` and `MotifBackground` are deleted, and an architecture test keeps the blur functions inside `:core:render`. Last, in 3e, soft clouds in the colors of the theme lie behind the cards of Feed.
Leave out: clouds on any other screen than Feed, the color picker, the layout for a phone in landscape with the keyboard open and the back gesture at the ends of a slider, which are part 4. Any change to `:core:render`, the templates or the prompt.
Touches: `:feature:detail:impl`, `:core:designsystem`, `:app`, `:architecture-tests`, `.claude/rules/conventions.md` (the Theme rule). 3e: `:feature:feed:impl`, `:core:designsystem`, `docs/project-overview.md`.
Completes: AC-1, AC-2, AC-3, AC-5, AC-28, AC-34, and with 3e AC-41 to AC-45
Hidden by: nothing to hide.
Done when: the three flows pass on the emulator, no template baseline changed, and Feed scrolls on the emulator as smoothly with the clouds as without them.

## Part 4: Color picker and slider ends

Goal: a color can be picked or typed with the design in view, and a slider at its end no longer leaves Detail.
Build: the system's back gesture kept off the thumb of every slider, with a flow that drags a slider back from its end. The color picker inside the color row: the preview next to the hex field, the three sliders with colored tracks, and the swatch row with the design's own colors. The layout for a phone in landscape with the keyboard open. Screenshots of the open picker.
Leave out: other color models, opacity, a stored list of recent colors, and a tool that takes a color from the screen.
Touches: `:feature:detail:impl`, `:core:designsystem` (the swatch, which part 5 uses too), `.maestro/`.
Completes: AC-29, AC-36, AC-37, AC-38, AC-39, AC-40
Hidden by: nothing to hide.
Done when: on the emulator with gesture navigation, a drag from the thumb of a slider at its lowest and at its highest value changes the value and Detail stays open. A color changes by slider, by swatch and by hex value. In landscape with the keyboard open, the hex field and the design are both visible.

## Part 5: Appearance

Goal: the user picks the mode and the themes, and the choice survives a restart.
Build: `:domain:settings`, `:data:settings` with DataStore, the settings feature with its `api` and `impl`, the Appearance screen with its two preview tiles, the Appearance button in Feed, "Dynamic", the app taking the stored choices, and the start waiting for them behind the splash screen.
Leave out: the rest of Settings.
Touches: four new modules, `:app`, `:core:model`, `:feature:feed:impl`, `:core:designsystem`, `:core:testing`, `gradle/libs.versions.toml`, `settings.gradle.kts`, `docs/project-overview.md`, `.maestro/`.
Completes: AC-4, AC-6, AC-7, AC-9 to AC-22, AC-26, AC-30
Hidden by: until 5c3 no button leads to Appearance, and the app shows its defaults.
Done when: a picked mode and two picked themes are still there after the app is removed from memory, and a new flow for Appearance passes on the emulator.

## Part 6: Fixes, proof and docs

Goal: the three faults that part 5 left open are fixed, and the numbers and the docs match the new look.
Build: a pick that cannot be saved shows a message and no longer closes the app. After a read error of the settings file, the next stored pick shows at once. The icons of the status bar can be read from the first frame after a start. Then `.claude/rules/conventions.md`, `docs/project-overview.md` and `docs/motif.md` describe the new look. Last the final test of the milestone: every automatic check again, the five flows, the frame times of a slider drag and of a Feed scroll on the phone, and the results that parts 2 to 5 proved by hand, carried over by the rule in the plan.
Leave out: new features, and any other fault. What the reports name and nobody decided to fix goes into the known gaps of `docs/project-overview.md`.
Touches: `:domain:settings`, `:data:settings`, `:feature:settings:impl`, `:core:testing`, `:app`, `docs/`, `.claude/rules/`.
Completes: AC-24, AC-25, AC-27, AC-33, AC-46, AC-47, AC-48
Hidden by: nothing to hide.
Done when: the test report has a result for all 48 criteria. The frame times need the phone, so they need the developer's word at that time.

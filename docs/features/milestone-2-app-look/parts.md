# Milestone 2 parts

Status: Proposed, waiting for the developer's yes.

## Overview

| Part | Goal | Depends on | Size | Status |
|---|---|---|---|---|
| 1. Theme base | The expressive theme, the four themes in light and dark, rounded titles, stickers and icons exist in `:core:designsystem` | Nothing | M | To do |
| 2. Feed and test screen | Feed and the test screen of Milestone 0 are built from Material components, and each Feed card draws its design | 1 | M | To do |
| 3. Detail | Detail is built from Material components, the landscape keyboard gap is closed, and glass leaves the app | 2 | L | To do |
| 4. Appearance | The user picks the mode and a theme for each mode, and the app remembers it | 3 | L | To do |
| 5. Proof and docs | Frame times, flows, docs and the final test of the milestone | 4 | S | To do |

The parts are built one after the other. Parts 3 and 4 both change `MotifApp.kt` and the design system, so they do not run at the same time. As in Milestone 1, each part is one branch and one pull request on top of the part before.

## Part 1: Theme base

Goal: the new theme exists, and the app already opens in Lime Soda.
Build: `MotifTheme` on `MaterialExpressiveTheme` with the expressive motion scheme. The four themes as full color schemes for light and dark, as fixed values. The type scale with rounded emphasized styles. The shape tokens. One file with the stickers and the wrapped loading indicator, the only place with the experimental opt-in, and the architecture test for it. The icons. A unit test for contrast, and one screenshot for each scheme.
Leave out: any change to a screen's layout. The screens keep their glass panels and only take the new colors and type. The picker, "Dynamic" and storage.
Touches: `:core:designsystem`, `:architecture-tests`, the screenshot baselines of the app screens.
Completes: AC-8, AC-23, AC-31
Hidden by: nothing to hide. The old lists (Paper, Ink and the others) are removed, and nothing let the user pick them.
Done when: the screenshot sheet shows eight schemes, the contrast test passes, and the app opens in Lime Soda in light and in dark mode.

## Part 2: Feed and test screen

Goal: Feed shows its designs in the new look.
Build: Feed's large top bar with the title badge, cards with a live preview, the type stickers, 2, 3 or 4 columns, the empty state. The test screen with cards and the loading indicator.
Leave out: the Appearance button, which comes with part 4. Detail.
Touches: `:feature:feed:impl` (now also uses `:core:render`), `:feature:benchmark:impl`.
Completes: AC-32, AC-35
Hidden by: nothing to hide.
Done when: Feed shows ten previews on the emulator, the smoke flow passes, and the new baselines of Feed exist at every width of AC-22.

## Part 3: Detail

Goal: Detail is in the new look, and no screen has a glass panel.
Build: the top bar with Back and the Expand toggle, button groups in place of segmented buttons, cards for the prompt and the controls, the Copy split button with its menu, phrase backgrounds, value pills, the color row. The layout for a phone in landscape with the keyboard open. `GlassSurface` and `MotifBackground` are deleted, and an architecture test keeps the blur functions inside `:core:render`.
Leave out: any change to `:core:render`, the templates or the prompt.
Touches: `:feature:detail:impl`, `:core:designsystem`, `:app`, `:architecture-tests`, `.maestro/`.
Completes: AC-1, AC-2, AC-3, AC-5, AC-28, AC-29, AC-34
Hidden by: nothing to hide.
Done when: the three flows pass on the emulator, no template baseline changed, and the hex field and the design are both visible in landscape with the keyboard open.

## Part 4: Appearance

Goal: the user picks the mode and the themes, and the choice survives a restart.
Build: `:domain:settings`, `:data:settings` with DataStore, the settings feature with its `api` and `impl`, the Appearance screen with its two preview tiles, the Appearance button in Feed, "Dynamic", the app taking the stored choices, and the start waiting for them behind the splash screen.
Leave out: the rest of Settings.
Touches: three new modules, `:app`, `:feature:feed:impl`, `:core:designsystem`, `:core:testing`, `docs/project-overview.md`.
Completes: AC-4, AC-6, AC-7, AC-9 to AC-22, AC-26, AC-30
Hidden by: nothing to hide.
Done when: a picked mode and two picked themes are still there after the app is removed from memory, and a new flow for Appearance passes on the emulator.

## Part 5: Proof and docs

Goal: the numbers and the docs match the new look.
Build: the frame times of a slider drag and of a Feed scroll on the phone. The script learns to scroll Feed. The three old flows and the new one. `.claude/rules/conventions.md`, `docs/project-overview.md` and `docs/motif.md` describe the new look. Then the final test of the milestone.
Leave out: new features.
Touches: `scripts/`, `docs/`, `.claude/rules/`.
Completes: AC-24, AC-25, AC-27, AC-33
Hidden by: nothing to hide.
Done when: the test report has a result for all 35 criteria. The frame times need the phone, so they need the developer's word at that time.

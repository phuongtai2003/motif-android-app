# Milestone 1 parts

A split is needed: the milestone adds a module, a library, three templates, asset files, a compiler and a full screen. Each part below is one pull request on its own branch, stacked on the part before it. Each one leaves `./gradlew check` green and the app working.

Changed on 23 December 2026, after the developer asked for a recheck. In the first order the prompt panel arrived while the design was still drawn unscaled, so the panel would have cut the design off. Now the prompt compiler is its own part with no screen change, and the next part brings the scaled stage, the layout and the first panel together, so Expand and the side-by-side layout have something to work with. The proof work (size screenshots, Maestro flow, docs) became its own last part. The parts are built back to back, and the Maestro test runs once at the end.

Also on 23 December 2026 the developer asked for a plan to add Google Sans fonts. It is part 6, before the proof, so the size screenshots are recorded once with the final font. The developer approved its plan the same day.

## Overview

| Part | Goal | Depends on | Size | Status |
|---|---|---|---|---|
| 1. Renderer and blur | Detail draws one live template with real background blur | nothing | L | Done |
| 2. Template files and two more templates | Manifests and `tokens.json` are files, and all three templates open from Feed | 1 | L | Done, checked on the emulator. The phone check is part of the final test |
| 3. Prompt compiler | A recipe compiles to its prompt in domain code, and a file holds the prompts of all sample designs | 2 | M | Done |
| 4. Detail layout and prompt panel | The design is scaled into a stage with the size switch and Expand, and Detail shows the prompt with phrase outline and copy | 3 | L | Done, checked on the emulator. The phone check is part of the final test |
| 5. Controls | Sliders, color editors and options change the design and the prompt live | 4 | L | Done, checked on the emulator. The phone check is still open: the phone refused the install |
| 6. App font | The app's own text is drawn in Google Sans Flex | 5 | S | Done, checked on the emulator. The phone check is part of the final test |
| 7. Proof | Drag speed, the filled stage, size screenshots, the Maestro flows, the frame-time number and the docs | 6 | M | Built. The final test ran on the emulator only on 23 December 2026, by the developer's word: 33 criteria PASS, AC-25 is FAIL (no Maestro flow has passed on the vivo, all three pass on the emulator) and AC-29 is INCONCLUSIVE (the phone frame times are from before the stage change, and one of 14 drags reached 74%). See `test-report.md` |

Branches: `milestone-1/1-renderer-blur`, `milestone-1/2-template-files`, `milestone-1/3-prompt-compiler`, `milestone-1/4-layout-prompt`, `milestone-1/5-controls`, `milestone-1/6-app-font`, `milestone-1/7-proof`.

## Part 1: Renderer and blur

Goal: opening a design shows the `music_card_03` template, drawn from its recipe, interactive and with real blur.

Build:
- The new module `:core:render`: `DesignTokens`, `Slots`, the conversion from a recipe, `part()`, `DesignView`, `TemplateRegistry` and the `music_card_03` template with its preview.
- Haze 2.3.0 in `:core:designsystem`: `GlassBackdrop`, `glassSource`, `glassBlur`, and blur in `GlassSurface`.
- `Design` carries a `Recipe`. The six sample designs get `music_card_03` recipes with different values.
- Detail shows the design in a stage instead of the title panel.
- Konsist rules for `:core:render` and for Haze. Module map and tech stack in `docs/project-overview.md`, and the blur decision in `docs/motif.md` ("Still open", sections 6.5, 6.6 and 8).
- The smoke Maestro flow taps the play button.

Leave out: manifest and token files (the manifest stays in code), the other two templates, the prompt, all controls, the size switch.

Touches: `:core:render` (new), `:core:designsystem`, `:domain:design`, `:domain:generation` (only where the manifest moves), `:data:design`, `:core:testing`, `:feature:detail:impl`, `:feature:feed:impl` (tests), `:architecture-tests`, `gradle/libs.versions.toml`, `settings.gradle.kts`.

Completes: AC-5, AC-6, AC-20, AC-21, AC-22

Hidden by: nothing to hide. Detail is already reachable and now shows more.

Done when: on the vivo, tapping "Tidal Glass" shows the music card, the play button toggles, and the card blurs the circle behind it. A screenshot pair with `blur` 24 and `blur` 0 recipes shows the difference. `./gradlew check` passes.

## Part 2: Template files and two more templates

Goal: templates are described by files, and Feed opens all three.

Build:
- `TemplateManifest` gets `type`, `prompt`, `responsivePrompt` and `vaguePrompt`.
- `tokens.json` and the three manifest files as assets of `:data:design`, their parsers, and `AssetTemplateRepository` in place of the in-memory one.
- One source for a manifest: the JSON file. The `musicCard03` constant leaves production code, the benchmark asks the repository, and a test pins `music_card_03.json` to the values Milestone 0 measured.
- `sharedTokens` stays the rule for names and ranges. A test checks that `tokens.json` agrees with it and has wording for every token.
- The templates `sampler_01` and `cta_button_01` with previews and registry entries.
- The template checks of AC-3 and AC-26, screenshots of every template at 280, 600 and 1200 dp and at 200% font size, and at the smallest and largest token values.
- 10 sample designs: 4 for `music_card_03`, 3 for `sampler_01`, 3 for `cta_button_01`.

Leave out: the prompt compiler (the wording is parsed and checked, not used yet), scaling, controls.

Touches: `:domain:design`, `:domain:generation`, `:data:design`, `:core:render`, `:core:testing`, `:feature:benchmark:impl` (tests), `:feature:detail:impl` (tests).

Completes: AC-1, AC-2, AC-3, AC-4, AC-23, AC-26, AC-30

Hidden by: nothing to hide.

Done when: every sample design in Feed opens its own template in Detail, and the template tests and screenshots pass.

## Part 3: Prompt compiler

Goal: a recipe compiles to the prompt that describes it, with no screen involved.

Build:
- The prompt compiler in `:domain:design`: phrases by value, px units, option phrases, `{otherToken}`, no duration with `spring`, and the screen sizes sentence. Its result is a list of plain texts and phrases, and each phrase knows its token.
- Color names from hue, saturation and lightness.
- The file with the compiled prompts of the 10 sample designs, and the test that keeps it in step.

Leave out: anything in Detail. The prompt is not shown yet.

Touches: `:domain:design`, `:data:design` (test and the prompts file).

Completes: AC-12, AC-27, AC-31. Until part 4 lands, only tests and the prompts file show them.

Hidden by: nothing to hide. No screen changes.

Done when: the prompts file reads well for all 10 sample designs, and the compiler tests pass.

## Part 4: Detail layout and prompt panel

Goal: Detail gets its real layout, and shows the prompt that matches the design.

Build:
- `DesignFrame` in `:core:render`: lays a design out at a given size and scales it to fit, by changing the density. Milestone 3's grid preview will reuse it.
- Detail's layout: compact (stage pinned on top, panels scroll below) and side by side, chosen from Detail's own size.
- The size switch (Phone, Foldable, Tablet) and the Expand button with its Back handling.
- The prompt panel: tappable phrases that outline the matching parts, Copy, and the "Include screen sizes" switch.
- Detail's ViewModel moves to MVI with one `onAction`.

Leave out: editing values. The prompt only changes with the switch until part 5.

Touches: `:core:render`, `:feature:detail:impl`.

Completes: AC-13, AC-14, AC-15, AC-16, AC-17, AC-18, AC-28, AC-33

Hidden by: nothing to hide.

Done when: on the vivo, each size draws the whole design inside the stage, Expand makes it larger, the prompt of each sample design is shown, a tapped phrase outlines its part, Copy puts the shown text on the clipboard, and rotation keeps the choices.

## Part 5: Controls

Goal: the user edits tokens and sees the design and the prompt follow.

Build:
- The Colors, Shape, Type and Motion panels from `design.md`: slider rows, color rows with the hue, saturation and brightness editor and the hex field, and option rows.
- Edited values in `DetailUiState`, and the rule that hides `pressDuration` with `spring`.
- A check that `:feature:detail:impl` does not depend on `:domain:generation`.

Leave out: the full set of size screenshots and the Maestro flow for the slider.

Touches: `:feature:detail:impl`, `:architecture-tests`.

Completes: AC-7, AC-8, AC-9, AC-10, AC-11

Hidden by: nothing to hide.

Done when: on the phone, dragging "Corner radius" changes the card and the prompt phrase during the drag.

## Part 6: App font

Goal: every app screen is set in Google Sans Flex.

Build:
- The font file and its license in `:core:designsystem`.
- `MotifTypography`, passed to `MaterialTheme` by `MotifTheme`.
- A test that the font and its weights are really drawn, and new screenshot baselines for every screen.
- A Konsist rule: only the design system and the renderer name a font family.

Leave out: Google Sans inside designs, Google Sans Code, a licenses screen.

Touches: `:core:designsystem`, `:architecture-tests`, screenshot baselines of every feature, `docs/`.

Completes: AC-32, AC-34

Hidden by: nothing to hide.

Done when: Feed and Detail on the vivo show the new font in light and dark mode, and `./gradlew check` passes.

## Part 7: Proof

Goal: the milestone is proven at every size and on the phone, with the two fixes the first phone run asked for.

Build:
- Drag speed: the prompt's phrases without link annotations, so a slider drag reaches the frame times of AC-29.
- The filled stage (AC-35, AC-16): the design's background fills the stage with the keyboard open or closed, and only the component shrinks.
- Detail screenshots in light and dark at the widths of AC-19.
- The Maestro flow for "open a design and move a slider" (`.maestro/slider.yaml`), both pictures of the blur flow from "Tidal Glass", and a script that records the frame times of a slider drag (`scripts/slider_frame_times.py`).
- `docs/motif.md`: the progress line and anything still out of date. `docs/project-overview.md`: module table, tests, known gaps. `.claude/rules/conventions.md`: the commands for the slider flow and the script.

Leave out: two panes, navigation rail and the table-top layout (Milestone 3).

Touches: `:core:render` (`DesignFrame`), `:feature:detail:impl`, `.maestro/`, `scripts/` (new), `docs/`, `.claude/rules/conventions.md`.

Completes: AC-19, AC-24, AC-25, AC-29, AC-35

Hidden by: nothing to hide.

Done when: all Maestro flows pass on the vivo, `./gradlew check` passes, and the test report has a result for all 35 criteria.

Still open: step 7, the test of the milestone. The Maestro flows have not passed on the vivo yet, and there is no final test report.

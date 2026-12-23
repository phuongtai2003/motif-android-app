# Milestone 1: tokens, templates, renderer and Detail

Status: Clarified

## Summary

The first milestone where a design is drawn. A recipe becomes a live, interactive component, and the Detail screen lets the developer change its values and see the matching prompt change with it. No AI is involved: the recipe is the single source of truth, and both the drawing and the prompt are made from it in code (brief sections 2, 6 and 8, feature F3).

It builds the shared tokens with their prompt wording, three handwritten templates (one of them `sampler_01`), the renderer, the prompt compiler and the real Detail screen with a size switch. It also settles one open point from the brief: the app's background blur uses the Haze library, and the phone check proves it works.

The brief's gate: sliders update the design and prompt with no AI involved, and background blur works on the phone.

Added by the developer on 23 December 2026: the app's own text is drawn in Google Sans Flex. This is not in the brief.

## Flow

Main path:

1. The user opens Feed and taps a design. Detail opens.
2. Detail draws the design from its recipe. The user can press and toggle the component itself, for example the play button.
3. Below or beside the design there are controls for the tokens this template uses: a slider for each number, a color control for each color, and a choice for each option.
4. Under the controls is the prompt, compiled from the recipe.
5. The user moves a slider. The design and the prompt change while the finger is still down.
6. The user taps a phrase in the prompt, such as "very rounded corners (28px)". The part of the design that this token affects gets a dashed outline. Tapping the phrase again removes it.
7. The user taps Copy. The prompt is on the clipboard.
8. The user picks Phone, Foldable or Tablet in the size switch. The design is drawn at the scale that fits that size into the stage, and its background covers the whole stage.
9. The user taps Expand. The panels hide and the design fills the screen, close to its real size on a phone. Collapse brings the panels back.
10. Back returns to Feed.

Other paths:

- **Design not found:** Detail shows the existing "not found" text and Back. No controls.
- **`pressEase` is `spring`:** the `pressDuration` slider is hidden and the prompt doesn't mention a duration.
- **"Include screen sizes" is off:** the prompt leaves out the template's sentence about screen sizes.
- **Wide or low window:** the design and the controls sit side by side. Otherwise the design is on top.
- **Rotation or resize:** the edited values, the chosen size and the outlined phrase are kept.
- **Leaving Detail:** edits are dropped. Nothing is saved before Milestone 3.

## Acceptance criteria

Renderer and templates

- **AC-1** Given the app, then it has three templates: `music_card_03`, `sampler_01` and a button template. Each has a manifest file with an id, type, component, styles, slots, default tokens, `prompt`, `responsivePrompt` and `vaguePrompt`.
- **AC-2** Given `sampler_01`, when any shared token of brief 6.2 changes, then the drawn design changes. It reads every shared token.
- **AC-3** Given any template and its manifest, then every token in the manifest is a shared token, every `{placeholder}` in its prompt is one of its tokens, every `.part(...)` name is one of its tokens, and the template id has a renderer entry. A test fails when one of these is broken.
- **AC-4** Given any template at 280, 600 and 1200 dp wide, and at 200% font size, then nothing is clipped or overlapping. Screenshot baselines exist for these.
- **AC-5** Given a recipe with a missing token or slot, then the template's default is drawn.
- **AC-26** Given any template's source file, then it follows the rules of brief 6.5 that the later Compose export needs: tokens are read only as `t.name` and text only as `s["name"]`, every `.part(...)` is on its own line, and it imports only Compose Foundation, Animation, Material 3 and the project's render and glass functions. A test fails when one of these is broken.
- **AC-30** Given any template with every number token at its smallest value, and again at its largest, then it is drawn without an error and nothing is clipped. Screenshot baselines exist for both.

Detail

- **AC-6** Given a design is opened, then Detail draws it with its recipe's values, and the component reacts to presses (for example, the play button of `music_card_03` toggles between Play and Pause).
- **AC-7** Given Detail, then it shows one control for each token in the template's manifest and none for tokens the template doesn't use: a slider with its range from brief 6.2 for a number, a color control for a color, and one choice per option. Every control has a text label with the token's name and current value.
- **AC-8** Given a slider is dragged, then the design and the prompt change during the drag, not only on release.
- **AC-9** Given a color control, then it has hue, saturation and brightness sliders and a hex field. When any of them changes, the others follow, the design shows the color at once, and the prompt shows its new color name and hex value. A hex text that is not `#RRGGBB` changes nothing and is marked as invalid. The hue and saturation sliders keep their position when the color becomes gray or black.
- **AC-10** Given `pressEase` is `spring`, then no `pressDuration` slider is shown and the prompt has no duration. Given `smooth` or `linear`, then both are there.
- **AC-11** Given any edit in Detail, then no model is loaded or called. `:feature:detail:impl` has no dependency on `:domain:generation`.
- **AC-29** Given a slider dragged for 2 seconds on the vivo V2352A, then at least 90% of the frames are drawn within 32 ms, as `dumpsys gfxinfo` reports them. This is the number behind the brief's "no visible delay".

Prompt

- **AC-12** Given a recipe, then the prompt is the manifest's `prompt` with each placeholder replaced by the phrase from `tokens.json`: for a number, the first phrase whose `max` is at or above the value, with sizes written in px; for a color, its nearest color name and hex value; for an option, that option's phrase.
- **AC-13** Given "Include screen sizes" is on, which is the default, then the prompt ends with the manifest's `responsivePrompt`. Given it is off, then it doesn't.
- **AC-14** Given a phrase in the prompt is tapped, then every part of the design marked with that token gets a dashed outline, and the phrase is shown as selected by more than color. Tapping it again, or tapping another phrase, removes or moves the outline.
- **AC-15** Given Copy is tapped, then the clipboard holds the prompt exactly as shown.
- **AC-27** Given any template, then every token in its manifest shows in its compiled prompt, so every control changes the prompt. The one exception is `pressDuration` while `pressEase` is `spring`.
- **AC-31** Given the sample designs, then a text file in the repository holds the compiled prompt of each one, for the manual check after this milestone. A test fails when a compiled prompt and the file differ.

Sizes

- **AC-16** Given the size switch, when Phone (360 x 740), Foldable (670 x 840) or Tablet (1280 x 800) is chosen, then the design is drawn at the scale that fits that size into the stage, never above 1, and is laid out to cover the whole stage at that scale. Where the stage has the shape of the chosen size, the layout is exactly that size. Phone is the default.
- **AC-17** Given the Detail pane is at least 600 dp wide or under 480 dp high, then the design and the controls are side by side. Otherwise the design is on top and the controls can be scrolled below it.
- **AC-18** Given edited values, a chosen size and an outlined phrase, when the phone is rotated, then all three are kept.
- **AC-28** Given Detail, when Expand is tapped, then the panels are hidden and the stage uses the freed space, so the design is drawn larger. When Collapse or the system Back is used, then the panels return with the edited values, the chosen size and the scroll position kept. A second Back leaves Detail.
- **AC-35** Given Detail, then the design's own background always reaches every edge of the stage, with the keyboard open or closed, and the component is whole. Given the keyboard is open, then the stage and the panels share the height above the keyboard, and only the component is drawn smaller. Known gap, decision 11: on a phone in landscape the keyboard leaves no height for the stage.
- **AC-19** Given Detail in light and in dark mode at 360, 412, 600, 840, 1280 and 1600 dp wide, at 915 x 412 landscape and at 200% font size, then screenshot baselines exist and nothing is clipped.

Blur

- **AC-20** Given a design with `blur` above 0 on the vivo V2352A, then what is behind the glass surface is visibly blurred, and moving the `blur` slider to 0 makes it sharp. A screenshot pair from the phone proves it.
- **AC-21** Given the app's own glass panels (`GlassSurface`), then they blur what is behind them on the phone, in light and in dark mode.
- **AC-22** Given the blur code, then Haze is named only in `:core:designsystem`. Templates and app screens use the project's own `glassBlur` and its background marker. The project stays on stable Compose UI 1.13.1.

Whole milestone

- **AC-23** Given Feed, then it lists 10 sample designs, each one opens a Detail with a real recipe, and the three templates are all reachable from Feed.
- **AC-24** Given the project, then `./gradlew check` passes, including the new Konsist rules for `:core:render`.
- **AC-25** Given the phone, then a Maestro flow opens a design, moves a slider and sees the prompt text change, and the existing smoke flow still passes.

App font

- **AC-32** Given any app screen (Feed, Detail, Model benchmark), then its text is drawn in Google Sans Flex in the regular, medium, semi-bold and bold weights, from a font file inside the app. The app still asks for no `INTERNET` permission and uses no Google Play services.
- **AC-33** Given a design drawn by a template, then it takes no text style from the app theme: the same recipe gives the same picture inside and outside `MotifTheme`.
- **AC-34** Given the repository, then the font's license (SIL Open Font License 1.1) is stored beside the font file, and `docs/project-overview.md` names the font, its version, its source and its checksum.

## Constraints

- No AI call, no network, no new permission.
- Rendering is Compose only. Templates read `DesignTokens` and `Slots`, never the app theme.
- Templates follow the rules of brief 6.5, because the Compose export of Milestone 8 depends on them: `t.name` and `s["name"]` only, each `.part(...)` on its own line, only Foundation, Animation, Material 3 and `glassBlur`.
- Token names come only from brief 6.2. A template may use a subset.
- Milestone 0's numbers must stay comparable. The `music_card_03` values the benchmark uses can't change.
- User-facing text goes in `strings.xml`. The compiled prompt is content, built from `tokens.json` and the manifest.
- The architecture rules in `.claude/rules/` apply. `:core:render` is a presentation module that may depend on `:domain:*`.

## Feasibility

**Feasible.** Haze fits the project's current Compose and SDK versions. Its blur still has to be seen on the phone (AC-20, AC-21).

Checked on 22 December 2026. "Release page" is developer.android.com/jetpack/androidx/releases/compose-ui.

| Need | What we found | Result |
|---|---|---|
| Recipe, manifest, token specs, validation, contrast | `Recipe`, `TokenValue`, `TemplateManifest`, `SlotSpec`, `sharedTokens`, `validateRecipe` and `Contrast.kt` exist in `:domain:design`. `TemplateManifest` has no `type`, `prompt`, `responsivePrompt` or `vaguePrompt` yet | OK, needs new fields |
| A design that carries a recipe | `Design` has only `id` and `title`. `InMemoryDesignRepository` holds 6 titles | OK, needs a recipe on `Design` |
| Manifests and `tokens.json` as asset files | `:data:design` is an Android library with Hilt, so it can read assets. kotlinx-serialization-json is in the catalog. The shared token ranges are also in code (`sharedTokens`), and `music_card_03` is also in code (`BenchmarkCases.kt`) | Risk: two copies of the same values. The plan must pick one source or test that they agree |
| Detail screen | `DetailScreen`, `DetailViewModel` (assisted, takes the nav key) and `DetailUiState` exist as a stub that shows the title | OK |
| Background blur, not chosen | Release page, 1.14.0-alpha03, 16 December 2026: "Added `Modifier.backdropBlur` and `BackdropBlurScope` to blur the content drawn behind a composable. Supported on Android 12 and above for uniform blurs". Google Maven lists `ui:1.14.0-alpha03`. The project is on stable UI 1.13.1 through BOM 2026.12.00. The full signature is not on the page | Not used. The developer chose Haze, so the app stays on stable Compose |
| Background blur, chosen | Haze 2.3.0 (16 December 2026) is on Maven Central. Its changelog says it needs API 24, compile SDK 37.1 and Compose 1.13.0, which is what the project has. Blur is on by default from Android 12. It needs the background marked with `hazeSource` and the panel with `hazeBlur`, from the artifacts `haze` and `haze-blur` | OK. Each glass template marks its background. The brief's template example (6.5), the blur text (section 8) and export step 5 (6.6) must be updated to match |
| minSdk for blur | Project minSdk is 31. Haze blurs from API 31 by default | OK |
| The phone | vivo V2352A attached over USB, Android 16 (API 36), 1080 x 2400 at 480 dpi, so 360 dp wide | OK |
| Blur in screenshot tests | Roborazzi draws with Robolectric on the computer. Whether Haze's blur is drawn there is not checked | Not checked. AC-20 and AC-21 are checked on the phone |
| Maestro | Installed on 23 December 2026: version 2.14.0 from mobile.dev's Homebrew tap, after the developer agreed to trust that one formula. Homebrew's plain `maestro` cask is a different product. Whether the vivo lets Maestro install its helper apps over USB without a prompt is checked in the first run | OK |
| Moving a slider from Maestro | Maestro can swipe between two points and match text by regex. A Compose slider reacts to a swipe | OK, not run yet |
| Emulator | An AVD `Pixel_10_Pro_XL` exists, as a second device for Maestro | OK |
| App font: the file and its license | Read on 23 December 2026 in `github.com/google/fonts`, folder `ofl/googlesansflex`: one variable file, `GoogleSansFlex[ROND,opsz,slnt,wdth,wght].ttf`, 3,910,784 bytes, version 5.000. Its `OFL.txt` is the SIL Open Font License 1.1 with no Reserved Font Name. Condition 2 asks that the copyright notice and the license travel with every copy. Its `TRADEMARKS.md` limits the use of the names "Google" and "Google Sans", not the use of the font inside an app. Its metadata lists the subsets Latin, Latin Extended and Vietnamese, and the axes weight 1 to 1000, width, slant, optical size and roundness. The Google Fonts FAQ page did not load, so its entry on Google Sans was not read | OK |
| App font: a variable font from `res/font` | Android reads variable fonts since API 26 and the project's minSdk is 31. This is from memory of the Android docs and was not read again. Whether Robolectric applies the weight axis in screenshot tests is not known | Not checked. The first step of the plan proves both with a test |
| Existing code and data | No stored data yet. `DetailNavKey` doesn't change, so no ABI dump changes. The benchmark screen keeps working | OK |

## Tech choices

| Decision | Options | Recommended | Why |
|---|---|---|---|
| Background blur | A: `Modifier.backdropBlur` from Compose UI 1.14.0-alpha03. B: Haze 2.3.0 | B, chosen by the developer. **New library** | Stable, and the whole app stays on stable Compose. The cost is one marker on the background of every glass template |
| Where the render code lives | New `:core:render`, or inside `:feature:detail:impl` | New `:core:render` | Named in brief section 5. Feed, Library and onboarding draw designs later |
| Prompt compiler | Domain code in `:domain:design`, or in Detail | `:domain:design` | It is a rule about recipes, has no Android in it, and the generator needs the same wording later |
| Reading manifests and `tokens.json` | kotlinx-serialization-json in `:data:design` | The same | Already used for recipes |
| Color control | A: a hex field with a row of swatches. B: hue, saturation and brightness sliders with a hex field. C: a color picker library | B, chosen by the developer | No new library, any color can be reached, and it reuses the slider |
| Detail's ViewModel style | MVVM, or MVI with one `onAction` | MVI | More than 5 user actions: token change, size, expand, phrase tap, screen sizes switch, color editing |
| Source of the token ranges | A: `tokens.json` only. B: `sharedTokens` in code stays the rule, `tokens.json` adds the prompt wording, and a test checks that both agree | B | The validator and Milestone 0's prompt read `sharedTokens` without loading a file. No Milestone 0 code changes |
| Source of a template's manifest | A: a constant in code next to the JSON file. B: the JSON file only | B | One source. The benchmark asks the repository for `music_card_03`, and a test pins the file to the values Milestone 0 measured |
| Color names in the prompt | A: nearest entry of a fixed color list. B: a hue name with a tone word, picked from hue, saturation and lightness | B | Every color gets a sensible name, such as "soft violet" or "deep teal", from one small table |
| Screenshot widths | Roborazzi with Robolectric device qualifiers | The same | Already set up in Feed's screenshot test |
| App font family | A: Google Sans Flex, one file of 3.9 MB with every weight. B: Google Sans, two files of 5 MB each, upright and italic | A | One file, and it is the family current Android uses. **New asset, needs the developer's approval** |
| How the font reaches the app | A: a file in `res/font`. B: downloadable fonts through Google Play services | A | The app has no `INTERNET` permission and must work offline |
| Where the font is used | A: the app's own text only. B: also for the `sans` option inside designs | A, confirmed by the developer | A design's prompt says "a clean sans-serif font", and the Compose export of Milestone 8 writes `FontFamily.SansSerif`. A bundled font in designs would have to travel with every export |
| End-to-end flow | Maestro | Maestro | Named in the brief. Installed from mobile.dev's Homebrew tap before testing |

## Out of scope

- Room, saving edits, bookmarks, lock and shuffle (Milestone 3).
- `DesignGrid`, thumbnails saved as images, and designs drawn inside Feed cells (Milestone 3). Feed keeps its title cells.
- Two-pane layout, navigation bar or rail, and the foldable table-top layout (Milestone 3). Detail only follows its own size rule.
- `presets.json`, onboarding and the combo picker (Milestone 4).
- Any call to Gemma, remix and export. Detail gets no Save, Shuffle, Remix or Export button yet.
- Compose export (Milestone 8). The templates only follow its rules.
- Editing slot text in Detail. F3 names sliders and color pickers only.
- Slot text inside the compiled prompt. The brief's example prompt has none.
- Pasting 10 prompts into another AI tool. That is the developer's manual check after this milestone.
- Google Sans as a font inside designs, Google Sans Code for numbers or the prompt, and a licenses screen in the app.

## Assumptions

- The feature folder is `milestone-1-renderer-detail`.
- There are 10 sample designs, so the manual check after this milestone has its 10 prompts ready: the 6 existing titles and 4 new ones, 4 for `music_card_03`, 3 for `sampler_01` and 3 for the button template.
- Edits in Detail are free. The contrast fix of brief 7.6 runs on generated recipes, not while the user drags a color.
- "Include screen sizes" is a switch beside the prompt in Detail. It is not stored, because DataStore arrives later.
- A reset button is not part of this milestone.
- The copy confirmation is the system's own on Android 13 and up. The test phone runs Android 16.
- Maestro runs against the vivo. The emulator is the fallback if the vivo blocks Maestro's helper apps.
- The button template is `cta_button_01`.
- The frame-time number of AC-29 is taken on the debug build, which is slower than a release build. If the debug build misses it, the report says so and the number is taken again on a release build before the criterion fails.
- Edits are lost when the system kills the app in the background, because nothing is saved before Milestone 3.

## Open questions

None.

## Decisions

Decisions 1 to 4 were made by the developer on 22 December 2026, and 5 to 8 on 23 December 2026.

1. **Maestro install:** Claude installs Maestro from mobile.dev's Homebrew tap (`brew tap mobile-dev-inc/tap`, then `brew install mobile-dev-inc/tap/maestro`) before testing.
2. **Blur:** Haze 2.3.0 from the start. `Modifier.backdropBlur` and Compose UI 1.14 alpha are not used. This overrules the brief's "check the alpha first" (section 1 "Still open" and section 8), which must be updated.
3. **Third template:** a button.
4. **Color control:** hue, saturation and brightness sliders with a hex field.
5. **Recheck and build:** the developer asked to recheck the plan, improve it and build. The recheck added AC-26 to AC-31, changed AC-9 and AC-23, and reordered the parts: the prompt compiler is its own part, and the scaled stage arrives together with the first panel. The parts are built back to back, with one Maestro test at the end.
6. **Expand:** Detail gets an Expand button that hides the panels (AC-28). It is not in the brief, and the developer agreed to add it.
7. **Git:** one branch per part, stacked, each pushed with a pull request against the previous part, as in Milestone 0. No Claude attribution in commits or pull requests.
8. **App font:** the developer asked for a plan to add Google Sans fonts to the project. It is part 6 (`plan-part-6.md`, AC-32 and AC-34). The developer approved that plan as written: Google Sans Flex, for the app's own text only, as one file of 3.9 MB inside the app. The recheck that followed found that a template's text takes its line height from the app theme today, which AC-33 now forbids. AC-33 is fixed in part 4, whatever is decided about the font.
9. **The stage is always filled:** asked after part 5, whether the stage may go under 240 dp while the keyboard is open. The developer: "I think the background should fill, only the actual element shrink down when keyboard is on", and then confirmed the reading that the design's own background fills the whole stage and only the component shrinks. It is AC-35, built in part 7. Later the same day: "When keyboard is closed, make the background full as well". So the stage never shows a frame of the chosen size with bars beside it. The chosen size sets the scale (AC-16). What it costs: in a low stage Phone and Foldable look nearly the same, because both are limited by the height.
10. **Frame times:** on 23 December 2026 the phone drew 5% to 27% of a drag's frames within 32 ms on the debug build and 51% to 83% on a build that is not debuggable. AC-29 is judged on the build that is not debuggable, as the assumption about the debug build already said. The drag speed fix is in part 7. After the fix of part 7 (the prompt's phrases without link annotations) the phone drew 98% to 100% of the frames within 32 ms in 13 of 14 runs, and 74% in the first drag after an install. The developer first chose to keep the speed work in this milestone, apart from any later change of the app's look, and after these numbers to stop there.
11. **Phone in landscape with the keyboard open:** found while part 7 was built. The keyboard leaves no height for the stage, so no design is visible and the hex field is cut. The side-by-side layout has had this since part 5. The developer on 23 December 2026: known gap for this milestone.

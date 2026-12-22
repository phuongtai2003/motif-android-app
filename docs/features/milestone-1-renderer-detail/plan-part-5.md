# Milestone 1, part 5: controls plan

Status: Approved

Approved through the developer's instruction of 23 December 2026: "recheck the plan, update if necessary and build with opus 5.6". The decisions below were not reviewed one by one. They are listed again in the pull request.

Part 5 of `parts.md`. It completes AC-7, AC-8, AC-9, AC-10 and AC-11. It also makes the slider half of AC-20 testable: moving the blur slider to 0 on the phone.

Written before part 4 was built. The builder reads the built Detail code first and follows it where it differs from the names used here.

## Approach

- One action carries every edit: `SetToken(name, value)`. The ViewModel accepts it only when the template has that token and the shared token rule accepts the value. Then it copies the recipe and compiles the prompt again. Nothing else happens, so no model, no disk and no network is involved.
- The controls are built from the manifest: one row per token the template uses, grouped as in `design.md`. The range of a slider and the choices of an option come from `sharedTokens`.
- A color editor keeps hue, saturation and brightness in its own state while it is open, and sends only the hex value up. If the three sliders were worked out from the hex value, hue and saturation would jump whenever the color turned gray or black.
- The screen sends an action only when the whole-number value really changes, so a drag does not flood the ViewModel.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    screen["DetailScreen<br/>changed: shows the control panels<br/>under the prompt panel"]
    panels["ControlPanels.kt<br/>NEW: Colors, Shape, Type, Motion,<br/>slider row, option row"]
    color["ColorEditor.kt<br/>NEW: color row, hue, saturation,<br/>brightness and hex field"]
    math["ColorMath.kt<br/>NEW: hex to and from HSV"]
    labels["TokenLabels.kt<br/>NEW: token name to label, unit and panel"]
    vm["DetailViewModel<br/>CHANGED: SetToken"]
    action["DetailAction<br/>CHANGED: SetToken"]
    shared[":domain:design sharedTokens,<br/>TokenSpec.accepts, compilePrompt"]
    arch[":architecture-tests<br/>NEW: Detail does not use :domain:generation"]

    screen --> panels
    panels --> color
    color --> math
    panels --> labels
    panels --> action
    vm --> action
    vm --> shared
    panels --> shared
    arch -. "checks" .-> vm
```

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Row as Slider row "Corner radius"
    participant VM as DetailViewModel
    participant Spec as sharedTokens["radius"]
    participant Compile as compilePrompt
    participant Stage as DesignFrame
    participant Prompt as PromptPanel

    User->>Row: drags the slider
    loop every move of the finger
        Row->>Row: round to a whole number
        alt same number as before
            Row->>Row: nothing is sent
        else new number
            Row->>VM: onAction(SetToken("radius", Number(31)))
            VM->>Spec: accepts(Number(31))?
            alt not a token of this template, or out of range
                Spec-->>VM: no
                VM->>VM: state stays as it is
            else accepted
                Spec-->>VM: yes
                VM->>Compile: compilePrompt(recipe with radius 31, ...)
                Compile-->>VM: segments
                VM-->>Stage: recipe with radius 31
                VM-->>Prompt: "very rounded corners (31px)"
            end
        end
    end
    Stage-->>User: the corners change during the drag
    Prompt-->>User: the phrase changes during the drag

    User->>Row: types "#12" in a hex field
    Row->>Row: not #RRGGBB: error state, "Use #RRGGBB"
    Note over Row,VM: Nothing is sent. The design keeps the last valid color.
```

## Data and API

`:feature:detail:impl`

```kotlin
internal sealed interface DetailAction {
    // the four actions of part 4, and:
    data class SetToken(val name: String, val value: TokenValue) : DetailAction
}

internal data class Hsv(val hue: Float, val saturation: Float, val brightness: Float)
internal fun hexToHsv(hex: String): Hsv
internal fun hsvToHex(hsv: Hsv): String

internal enum class TokenPanel { COLORS, SHAPE, TYPE, MOTION }
internal data class TokenLabel(val panel: TokenPanel, @StringRes val label: Int, @StringRes val unit: Int?)
internal val tokenLabels: Map<String, TokenLabel>   // the 13 shared tokens, in the order they are shown

@Composable
internal fun ControlPanels(recipe: Recipe, manifest: TemplateManifest, onAction: (DetailAction) -> Unit, modifier: Modifier = Modifier)
```

`DetailUiState` does not change: `recipe` is the edited recipe, and `manifest` says which tokens the template has.

## Behavior

**Which controls**

- A row is shown for a token when the manifest has it. `music_card_03` has no Border width row, and `cta_button_01` has no Blur row.
- Panels and order: Colors (Background, Surface, Primary, Accent, Text), Shape (Surface opacity, Corner radius, Blur, Spacing, Border width), Type (Font), Motion (Press, Press duration). A panel with no row is not shown.
- The Press duration row is hidden while Press is Spring (AC-10). It fades in and out in 150 ms.
- The panels sit under the prompt panel, in the same scrolling column.

**Slider rows**

- Label on the left, value with its unit on the right ("28 dp", "14%", "220 ms"), the slider below.
- The slider is continuous and its value is rounded to a whole number. Material's stepped slider is not used, because it draws a dot for every step, and Press duration has 520 of them.
- An action is sent on every new whole number during the drag, not on release (AC-8).
- A screen reader hears "Corner radius, 28 dp" and can change the value with its own slider gestures.

**Color rows**

- A row shows a swatch, the label and the hex value. A tap opens its editor under the row and closes any other open editor. The open row is remembered across rotation.
- The editor has three sliders, Hue (0 to 360°), Saturation (0 to 100%) and Brightness (0 to 100%), and a hex field.
- When the editor opens, the three values are worked out from the hex value once. After that the sliders hold their own values. Moving one sends the new hex value and rewrites the hex field. The other two sliders do not move, also when the color becomes gray or black (AC-9).
- Typing a valid `#RRGGBB` in the hex field sends it, written in capitals, and sets the three sliders from it. Anything else sends nothing and shows the error state with "Use #RRGGBB". Lower case letters are accepted.
- The swatch gets a hairline outline in the theme's outline color, so a white swatch shows on a light panel.

**Option rows**

- Font: Sans, Serif, Mono. Press: Spring, Smooth, Linear. One segmented button row each, the current one selected.

**ViewModel**

- `SetToken` is ignored when the manifest does not have the token, when `sharedTokens` does not know it, or when its rule does not accept the value. Otherwise the recipe is copied with the new value and the prompt is compiled again.
- A selected phrase stays selected while its token is edited, so the outline follows the change.
- Nothing is saved. Leaving Detail drops the edits (Milestone 2 adds saving).

## Steps

- [x] 1. Color math (AC-9)
      Files: `feature/detail/impl/K/feature/detail/impl/ColorMath.kt` (new), `feature/detail/impl/T/feature/detail/impl/ColorMathTest.kt` (new)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 2. The edit action in the ViewModel (AC-8, AC-10)
      Files: `DetailAction.kt` (change), `DetailViewModel.kt` (change), `DetailViewModelTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 3. Slider and option rows, and the Shape, Type and Motion panels (AC-7, AC-8, AC-10)
      Files: `feature/detail/impl/K/feature/detail/impl/TokenLabels.kt` (new), `ControlPanels.kt` (new), `DetailScreen.kt` (change), `strings.xml` (change), `DetailScreenTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 4. Color rows and the color editor (AC-7, AC-9)
      Files: `feature/detail/impl/K/feature/detail/impl/ColorEditor.kt` (new), `ControlPanels.kt` (change), `strings.xml` (change), `feature/detail/impl/T/feature/detail/impl/ColorEditorTest.kt` (new)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 5. No model in Detail (AC-11)
      Files: `architecture-tests/T/architecture/DetailRulesTest.kt` (new)
      Check: `./gradlew :architecture-tests:test`
- [ ] 6. Screenshots, the phone and the docs
      Files: `DetailScreenScreenshotTest.kt` (change), baselines (change and new), `docs/project-overview.md` (change)
      Check: `./gradlew recordRoborazziDebug`, open every image, `./gradlew verifyRoborazziDebug`, `./gradlew check`. On the vivo through `adb`: the checks of T-20. On the emulator: `maestro test .maestro/smoke.yaml`
      Not ticked: everything passed except the checks on the vivo, which refused the install. T-20 ran on the emulator instead

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-9 | unit | `hexToHsv` for #FF0000, #00FF00, #0000FF, #FFFFFF, #000000, #808080 and #6C5CE7 gives the known values. Gray, white and black have saturation 0 | `feature/detail/impl/T/.../ColorMathTest.kt` |
| T-2 | AC-9 | unit | For 4096 colors spread over the color space, `hsvToHex(hexToHsv(hex))` is the same hex value | same |
| T-3 | AC-8 | unit | `SetToken("radius", Number(31))` changes the recipe's radius and the radius phrase of the prompt, and nothing else in the state | `feature/detail/impl/T/.../DetailViewModelTest.kt` |
| T-4 | AC-7 | unit | `SetToken` is ignored for a token the template doesn't have (`borderWidth` on `music_card_03`), for an unknown name, for a number out of range and for a value of the wrong kind | same |
| T-5 | AC-9 | unit | `SetToken("primary", Color("#00FF00"))` changes the color in the recipe, and the prompt holds its new name and hex value | same |
| T-6 | AC-10 | unit | After `SetToken("pressEase", Option("spring"))` the prompt holds no "ms". After `smooth` it holds the duration | same |
| T-7 | AC-18 | unit | Given an edited value, when the repository emits the same design again, then the edit is kept | same |
| T-8 | AC-7 | UI | For each of the three templates, Detail shows one labeled row per token of its manifest and no other. `music_card_03` has no "Border width", and `cta_button_01` has no "Blur" | `feature/detail/impl/T/.../DetailScreenTest.kt` |
| T-9 | AC-7 | UI | Every slider row shows its value with the unit, and its slider's range equals the token's range in `sharedTokens` | same |
| T-10 | AC-8 | UI | Given a finger down on "Corner radius" and moved, before it is lifted, then `SetToken("radius", ...)` was already called. No action is sent twice for the same number | same |
| T-11 | AC-10 | UI | Given Press is Spring, then no "Press duration" row exists. Given Smooth, then it exists. A tap on Linear calls `SetToken("pressEase", Option("linear"))` | same |
| T-12 | AC-7 | UI | A tap on Serif calls `SetToken("font", Option("serif"))`, and the state's option is the selected button | same |
| T-13 | AC-9 | UI | A tap on a color row opens its editor. A tap on another row opens that one and closes the first | `feature/detail/impl/T/.../ColorEditorTest.kt` |
| T-14 | AC-9 | UI | Moving Hue calls `SetToken` with the new hex value, and the hex field shows it | same |
| T-15 | AC-9 | UI | Given Saturation moved to 0, then the Hue slider is where it was. Given Brightness moved to 0, then Hue and Saturation are where they were | same |
| T-16 | AC-9 | UI | Typing "#00ff00" calls `SetToken` with "#00FF00" and moves the three sliders. Typing "#12" calls nothing and shows "Use #RRGGBB" | same |
| T-17 | AC-11 | architecture | No file of `feature.detail.impl` imports from `domain.generation`, and its Gradle file does not name `:domain:generation` | `architecture-tests/T/architecture/DetailRulesTest.kt` |
| T-18 | AC-7 | screenshot | Detail with the panels scrolled into view, and with a color editor open, in light and dark. The builder opens each: every row has its label and value, nothing is cut | `feature/detail/impl/T/.../DetailScreenScreenshotTest.kt` |
| T-19 | existing | e2e | `.maestro/smoke.yaml` passes on the emulator | `.maestro/smoke.yaml` |
| T-20 | AC-8, AC-9, AC-20 | manual, phone | On the vivo: dragging "Corner radius" changes the card and the phrase. On "Tidal Glass", Blur at 24 and then at 0: a screenshot of each, soft and then sharp behind the card. A color edit changes the design and the color name. Rotation keeps the edits | `adb` screenshots |
| T-21 | all | build | `./gradlew check` passes | |

## Decisions to check

1. **One action for every edit.** `SetToken(name, value)` instead of one action per kind. The ViewModel checks the value against the shared token rule, so the screen can't put a bad value in the recipe.
2. **Hue, saturation and brightness live in the editor, not in the ViewModel.** The recipe only knows the hex value. The three sliders are a way of editing, and they are forgotten when the editor closes.
3. **Continuous sliders with rounding**, because Material's stepped slider draws every step.
4. **Units in the controls are dp, in the prompt px.** `design.md` says so: the control speaks the app's language, the prompt speaks the web's.
5. **No reset button** and no undo. `requirements.md` lists reset as not part of this milestone.
6. **Contrast is not corrected while editing.** The user may pick a text color that is hard to read on the surface. `requirements.md` says the contrast fix runs on generated recipes only.
7. **The error text shows while a hex value is half typed.** It goes away as soon as the value is valid. Hiding it until the field loses focus would need more state.

## Needs approval

Nothing.

## Risks

| Risk | What we do |
|---|---|
| A drag recomposes the design and the prompt on every move, and the debug build is slow | An action is sent only for a new whole number. The frame-time number of AC-29 is taken in the proof part. If the builder sees stutter on the phone, the report says so |
| Rounding makes a hex value come back as different slider positions, so a slider creeps while another one moves | The sliders hold their own values and are never read back from the hex value while the editor is open. T-15 covers it |
| A test can't drag a Material slider reliably | Use the slider's semantics action to set a value for T-9 and T-14, and raw touch input only for T-10 |
| The keyboard covers the hex field on a small phone | The panels scroll, and Detail uses the window insets it already has. T-20 looks at it on the vivo |
| Part 4's built code differs from the names in this plan | The builder reads it first and follows it |
| Moving Blur to 0 leaves a design with a glass source and nothing that reads it. In part 2's screenshot tests that drew a blank first frame | T-20 drags Blur to 0 and back on the phone and looks at both screenshots: the background and the circle must still be drawn. If they are not, the fix belongs in `glassSource()` in `:core:designsystem`, not in a template |

## Changes to the plan

- **Slider API.** `Slider(value, onValueChange, ...)` is deprecated in Material 3 1.5.0. The rows use the overload with a `SliderState`.
- **The thumb keeps its exact position**, and only the value is rounded. A screen reader moves a slider by 1/20 of its range, which is 0.2 dp for Border width. A thumb that jumps back to the whole number would never move.
- **The keyboard and the stage.** With the keyboard open, the stage kept its 45% and left the panels a strip about 25 dp high, so the hex field could not be seen. While the keyboard is open, the stage and the panels now share the height equally, so the stage can be lower than the 240 dp of `design.md`. The hex field also scrolls into view when its text becomes wrong, and the line for the error text is always reserved.
- **The open color is kept in `DetailScreen`**, beside the scroll position, and passed to `ControlPanels`. Inside `ControlPanels` it would be lost on Expand.
- **Option buttons** are one shared composable, `OptionButtons.kt`, used by the size switch, Font and Press.
- **The chevron of a color row is drawn**, because the font's own signs sit too low and too high.
- **Color rows send every slider step**, also when the hex value stays the same (a gray color with a new hue). The ViewModel's state does not change then.
- **T-8 uses manifests made from the `musicCard03` fixture** with the token names of `sampler_01` and `cta_button_01`, because Detail can't read the asset files of `:data:design`.
- **T-20 ran on the emulator.** The phone refused the one install attempt: `INSTALL_FAILED_ABORTED: User rejected permissions`.
- **Rotation closes nothing, but resets the editor's own state.** The three sliders and the hex text are worked out again from the recipe's color, so a gray color loses its hue and a half typed text is dropped.

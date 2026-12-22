# Milestone 1, part 4: Detail layout and prompt panel plan

Status: Approved

Approved through the developer's instruction of 23 December 2026: "recheck the plan, update if necessary and build with opus 5.6". The decisions below were not reviewed one by one. They are listed again in the pull request.

Part 4 of `parts.md`. It completes AC-13, AC-14, AC-15, AC-16, AC-17, AC-18, AC-28 and AC-33. It also fixes finding D-1 of the part 1 test: Detail cut the card off in landscape.

## Approach

- `DesignFrame` in `:core:render` lays a design out at a given size and scales it to fit by changing the density, not with a graphics layer. Touches, blur and text all follow the scale without extra code, and Milestone 2's grid can reuse it.
- Detail picks its layout from its own size, not from the window: side by side when it is at least 600 dp wide or under 480 dp high, otherwise the stage on top and the panels scrolling below.
- The prompt is compiled in the ViewModel with `compilePrompt` of part 3 and kept in the state as segments. The screen turns each phrase into a text link.
- Detail's ViewModel moves to MVI now. This part has four actions and part 5 adds the edits, which is more than the five the conventions allow for MVVM.
- `DesignView` stops passing the app's text style to templates. Today a template's text takes its line height from the app theme, so the same design looks different in Detail and in a template screenshot.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    entry["DetailEntry<br/>changed: passes onAction"]
    screen["DetailScreen<br/>CHANGED: compact or side by side,<br/>Expand, system Back while expanded"]
    stage["Stage.kt<br/>NEW: stage, size switch, Expand"]
    prompt["PromptPanel.kt<br/>NEW: phrases as links, Copy, switch"]
    vm["DetailViewModel<br/>CHANGED: onAction, compiles the prompt"]
    state["DetailUiState, DetailAction, DesignSize<br/>CHANGED and NEW"]
    frame[":core:render DesignFrame<br/>NEW: scales by density"]
    view[":core:render DesignView, part()<br/>CHANGED: resets the text style,<br/>outline keeps its width when scaled"]
    compiler[":domain:design compilePrompt<br/>from part 3"]
    repo[":domain:design TemplateRepository,<br/>DesignRepository"]

    entry --> vm
    entry --> screen
    screen --> stage
    screen --> prompt
    stage --> frame
    frame --> view
    vm --> state
    vm --> compiler
    vm --> repo
    screen --> state
```

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Screen as DetailScreen
    participant VM as DetailViewModel
    participant Repo as repositories
    participant Compile as compilePrompt
    participant Frame as DesignFrame
    participant Clip as Clipboard

    VM->>Repo: observeDesign(id), template(id), tokenWording()
    alt no design, or no template for it
        Repo-->>VM: null
        VM-->>Screen: state without a recipe
        Screen-->>User: "This design no longer exists"
    else found
        Repo-->>VM: design, manifest, wording
        VM->>Compile: compilePrompt(recipe, manifest, wording, includeScreenSizes = true)
        Compile-->>VM: segments
        VM-->>Screen: state with recipe, prompt, size PHONE
        Screen->>Frame: DesignFrame(recipe, 360 x 740, highlightedToken = null)
        Frame-->>User: the whole design, scaled to the stage
    end

    User->>Screen: taps the phrase "very rounded corners (28px)"
    Screen->>VM: onAction(TogglePhrase("radius"))
    VM-->>Screen: highlightedToken = "radius"
    Screen-->>User: phrase gets a background, the card gets a dashed outline

    User->>Screen: taps Tablet
    Screen->>VM: onAction(SelectSize(TABLET))
    VM-->>Screen: size = TABLET
    Frame-->>User: design laid out at 1280 x 800, scaled to fit

    User->>Screen: flips "Include screen sizes" off
    Screen->>VM: onAction(SetIncludeScreenSizes(false))
    VM->>Compile: compilePrompt(..., includeScreenSizes = false)
    VM-->>Screen: prompt without the last sentence

    User->>Screen: taps Copy
    Screen->>Clip: the prompt's text, as shown

    User->>Screen: taps Expand
    Screen->>VM: onAction(SetExpanded(true))
    Screen-->>User: panels hidden, stage larger
    User->>Screen: system Back
    Screen->>VM: onAction(SetExpanded(false))
    Screen-->>User: panels back at the same scroll position
```

## Data and API

`:core:render`

```kotlin
@Composable
fun DesignFrame(
    recipe: Recipe,
    width: Dp,
    height: Dp,
    highlightedToken: String?,
    modifier: Modifier = Modifier,
)

internal fun fitScale(availableWidth: Float, availableHeight: Float, designWidth: Float, designHeight: Float): Float
```

`:feature:detail:impl`

```kotlin
internal enum class DesignSize(val width: Int, val height: Int) {
    PHONE(360, 740), FOLDABLE(670, 840), TABLET(1280, 800)
}

internal sealed interface DetailAction {
    data class SelectSize(val size: DesignSize) : DetailAction
    data class SetExpanded(val expanded: Boolean) : DetailAction
    data class TogglePhrase(val token: String) : DetailAction
    data class SetIncludeScreenSizes(val include: Boolean) : DetailAction
}

internal data class DetailUiState(
    val design: Design? = null,
    val recipe: Recipe? = null,
    val manifest: TemplateManifest? = null,
    val prompt: CompiledPrompt? = null,
    val size: DesignSize = DesignSize.PHONE,
    val isExpanded: Boolean = false,
    val highlightedToken: String? = null,
    val includeScreenSizes: Boolean = true,
    val isLoading: Boolean = true,
)

internal class DetailViewModel { fun onAction(action: DetailAction) }

@Composable
internal fun DetailScreen(state: DetailUiState, onAction: (DetailAction) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier)
```

## Behavior

**Scaling**

- The scale is the smaller of available width / design width and available height / design height, and never above 1. A Phone design on a tablet is drawn at its real size, not blown up.
- `DesignFrame` provides a density of `density * scale` and keeps the system's font scale, then gives the design a box of exactly `width` x `height` in that density. The design is centered and clipped to its box.
- The dashed outline of `part()` keeps a width of 2 dp on the screen at every scale. `DesignFrame` passes the scale down and `part()` divides by it.
- `DesignView` gives templates the default text style and content color instead of the app theme's. The baselines of `:core:render` must not change, and Detail's baselines may change slightly. Found while part 2 was built: `MusicCard03` takes its line height and letter spacing from the app theme today, and the two new templates take their letter spacing from it.

**Layout**

- Side by side when Detail is at least 600 dp wide, or under 480 dp high. Otherwise compact. The size is Detail's own, read with `BoxWithConstraints`.
- Compact: top row, stage, size row, then the panels in a scrolling column. The stage is 45% of Detail's height and never under 240 dp. Only the panels scroll.
- Side by side: top row over two columns. Left: the stage takes the height that is left, with the size row under it. Right: the panels, at most 480 dp wide, scrolling.
- Expanded: the panels are not shown and the stage takes their space, in both layouts. The button reads Collapse. System Back while expanded collapses and does not leave Detail. A second Back leaves.
- The scroll position of the panels is held above the place where they are hidden, so it is the same after Collapse and after a rotation.
- The size row wraps to a second line when it does not fit, for example at 200% font size.
- Not found and loading stay as they are: no stage, no panels.

**Prompt panel**

- Heading "Prompt" and a Copy button, the prompt text, then the "Include screen sizes" row with a switch. The whole row toggles, not only the switch.
- A phrase is primary colored and underlined. The selected phrase also has a filled background (primary at 16%). Its weight does not change, because bold text would wrap the lines again and move the phrase under the finger.
- A token can be in the prompt twice (`{primary}` in `music_card_03`). Both phrases are selected together.
- Tapping a phrase selects it. Tapping it again clears it. Tapping another moves the selection.
- Copy puts `state.prompt.text` on the clipboard, with the screen sizes sentence when the switch is on. Android shows its own confirmation.

**State**

- The first design the repository gives is the one Detail works on. A later emission of the same design is ignored, so part 5's edits can't be overwritten. A `null` emission shows Not found.
- Size, expanded, the selected phrase and the switch live in the ViewModel, so they survive rotation. They are lost when the system kills the app, like every edit before Milestone 2.
- The ViewModel's KDoc comment goes away. `conventions.md` already explains why the nav key is passed whole.

## Steps

- [x] 1. `DesignFrame`, and designs that ignore the app theme (AC-16, AC-33)
      Files: `core/render/K/core/render/DesignFrame.kt` (new), `DesignView.kt` (change), `Part.kt` (change), `core/render/T/core/render/DesignFrameTest.kt` (new), `DesignThemeTest.kt` (new), `TemplateRulesTest.kt` (change: every token with a phrase has a `.part`), templates (change only if that test finds a token without a part)
      Check: `./gradlew :core:render:test`, then `./gradlew verifyRoborazziDebug` to see that no template baseline changed
- [x] 2. State, actions and the ViewModel (AC-13, AC-18)
      Files: `feature/detail/impl/K/feature/detail/impl/DesignSize.kt` (new), `DetailAction.kt` (new), `DetailUiState.kt` (change), `DetailViewModel.kt` (change), `DetailEntry.kt` (change), `DetailScreen.kt` (change: signature only), `feature/detail/impl/T/feature/detail/impl/DetailViewModelTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 3. Stage, size switch and the two layouts (AC-16, AC-17)
      Files: `feature/detail/impl/K/feature/detail/impl/Stage.kt` (new), `DetailScreen.kt` (change), `feature/detail/impl/src/main/res/values/strings.xml` (change), `feature/detail/impl/T/feature/detail/impl/DetailScreenTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 4. Expand, Collapse and Back (AC-28)
      Files: `DetailScreen.kt` (change), `Stage.kt` (change), `strings.xml` (change), `feature/detail/impl/build.gradle.kts` (change, if `activity-compose` is not there yet), `DetailScreenTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 5. Prompt panel (AC-13, AC-14, AC-15)
      Files: `feature/detail/impl/K/feature/detail/impl/PromptPanel.kt` (new), `DetailScreen.kt` (change), `strings.xml` (change), `DetailScreenTest.kt` (change)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 6. Screenshots, the phone and the flows
      Files: `feature/detail/impl/T/feature/detail/impl/DetailScreenScreenshotTest.kt` (change), baselines (change and new), `docs/project-overview.md` (change), `docs/features/milestone-1-renderer-detail/design.md` (change, if the build differs from it)
      Check: `./gradlew recordRoborazziDebug`, open every image, `./gradlew verifyRoborazziDebug`, `./gradlew check`. On the vivo through `adb`: the checks of T-19. On the emulator: `maestro test .maestro/smoke.yaml`

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-16 | unit | `fitScale`: a 360 x 740 design in 328 x 350 gives 350 / 740. In 1000 x 1000 it gives 1. A 1280 x 800 design in 328 x 350 gives 328 / 1280 | `core/render/T/core/render/DesignFrameTest.kt` |
| T-2 | AC-16, AC-6 | UI | Given `DesignFrame` at 360 x 740 inside a 180 x 370 dp box, then the Play button lies inside the box and is smaller than unscaled, and a click on it shows Pause | same |
| T-3 | AC-33 | UI | Given the same recipe drawn by `DesignView` inside `MotifTheme` and with no theme, then the two pictures are equal, pixel by pixel | `core/render/T/core/render/DesignThemeTest.kt` |
| T-4 | AC-14 | unit | In every manifest, every token that has a phrase in the prompt has a `.part(...)` in the template source | `core/render/T/core/render/TemplateRulesTest.kt` |
| T-5 | AC-13 | unit | Given a design, then the state's prompt equals `compilePrompt` for its recipe with the screen sizes sentence. After `SetIncludeScreenSizes(false)` the sentence is gone, and after `true` it is back | `feature/detail/impl/T/.../DetailViewModelTest.kt` |
| T-6 | AC-14 | unit | `TogglePhrase("radius")` sets the highlighted token. The same action again clears it. `TogglePhrase("blur")` moves it | same |
| T-7 | AC-16, AC-28 | unit | `SelectSize` and `SetExpanded` change the state and nothing else. Phone is the default size | same |
| T-8 | AC-18 | unit | Given a chosen size and a selected phrase, when the repository emits the same design again, then the state keeps them. When it emits `null`, then the state has no recipe | same |
| T-9 | AC-17 | UI | Given Detail at 412 x 915 dp, then the stage is above the prompt panel. Given 840 x 600 and 800 x 360, then the stage is left of it | `feature/detail/impl/T/.../DetailScreenTest.kt` |
| T-10 | AC-16 | UI | A tap on Tablet calls `onAction(SelectSize(TABLET))`. Given state size TABLET, then Tablet is the selected option | same |
| T-11 | AC-28 | UI | A tap on Expand calls `SetExpanded(true)`. Given an expanded state, then no Prompt heading is shown, the button reads Collapse, and the stage is taller than before | same |
| T-12 | AC-28 | UI | Given an expanded state, when system Back is pressed, then `SetExpanded(false)` is called and `onBack` is not. Given a collapsed state, then Back is not taken by Detail | same |
| T-13 | AC-28 | UI | Given the panels scrolled down, when the state goes expanded and back, then the scroll position is the same | same |
| T-14 | AC-14 | UI | A tap on the phrase of `radius` calls `TogglePhrase("radius")`. Given highlighted token `radius`, then that phrase has the selected style | same |
| T-15 | AC-15 | UI | A tap on Copy puts `state.prompt.text` on the clipboard, with and without the screen sizes sentence | same |
| T-16 | AC-13 | UI | A tap anywhere on the "Include screen sizes" row calls `SetIncludeScreenSizes` with the opposite value | same |
| T-17 | AC-17, AC-28 | screenshot | Detail compact in light and dark, side by side at 840 x 600, expanded, a selected phrase with its outline, and the Tablet size. The builder opens each: the whole design is inside the stage and no text is cut | `feature/detail/impl/T/.../DetailScreenScreenshotTest.kt` |
| T-18 | existing | e2e | `.maestro/smoke.yaml` passes on the emulator | `.maestro/smoke.yaml` |
| T-19 | AC-16, AC-17, AC-18, AC-28 | manual, phone | On the vivo: each size shows the whole design. Expand makes it larger and Back collapses. A tapped phrase outlines its part. After a rotation the layout is side by side, the whole design is visible, and the size and the selected phrase are kept. Play still turns into Pause | `adb` screenshots |
| T-20 | all | build | `./gradlew check` passes | |

## Decisions to check

1. **Scaling by density, not by a graphics layer.** A graphics layer would need its own layout maths and touch mapping. The cost: a hairline stays one pixel, so it looks thinner in a scaled design.
2. **A design is never scaled above 1.** On a large stage the Phone size is shown at its real size with space around it.
3. **The selected phrase is marked by a filled background, not by bold text.** `design.md` said semi-bold with a 4 dp corner. Bold text wraps the lines again, and a span background has no corner radius. `design.md` is updated.
4. **A phrase is as high as a text line, not 48 dp.** Phrases are links inside a paragraph. `design.md` promised 48 dp, which a line height of 24 sp can't give. `design.md` is updated.
5. **Back while expanded collapses.** It is handled in the screen with `BackHandler`, because it is not navigation.
6. **The size list lives in Detail.** Milestone 2's grid gives `DesignFrame` its own size.
7. **Edits and choices are not saved across a process kill.** AC-18 asks for rotation only.
8. **A later emission of the same design is ignored.** Nothing can change a sample design yet. Milestone 2 decides what a real change from the database should do to an open Detail.

## Needs approval

Nothing. `activity-compose` is already in the catalog, if Detail needs it for `BackHandler`.

## Risks

| Risk | What we do |
|---|---|
| Haze blur inside a changed density draws wrong, or at the wrong radius | Screenshot T-17 shows it on the computer and T-19 on the phone. If it is wrong, the builder stops and reports, because the fallback (a graphics layer) changes decision 1 |
| `BackHandler` loses against Navigation 3's own back handling | T-12 covers the screen alone. T-19 presses the real Back key on the phone inside the app's navigation |
| Text links may not be reachable by a test, or by a screen reader | The builder checks which test call clicks a link, and reads the prompt panel's semantics tree once. A phrase that a screen reader can't activate is reported, not hidden |
| The size row is too wide at 360 dp | It wraps. The 360 dp and 200% screenshots of the proof part show it |
| Detail's baselines change because of the text style reset | Expected. The builder opens the old and the new image and says what moved |
| Part 3's compiler API differs from what this plan assumes | The builder reads the built code first and follows it |
| A design with `blur` 0 was blank in its first frame in part 2's screenshot tests, when a glass source had been used before it | Not seen on a device so far. T-19 opens "Paper Lantern" (`blur` 0) on the phone and looks at the first screenshot after the tap. If the stage is empty there, the builder reports it and does not work around it in a template |

## Changes to the plan

- **Default text style.** `DesignView` gives templates Material's default `bodyLarge` (`Typography().bodyLarge`), not an empty `TextStyle.Default`. The plan asked for "the default text style" and for unchanged template baselines. With `TextStyle.Default` the template baselines changed. With Material's default none changed, and the app theme, with or without its own font, no longer reaches a design.
- **T-4 needed no new test.** `TemplateRulesTest` already checks that the `.part(...)` names of a template are exactly the tokens of its manifest, and `TemplateFilesTest` in `:data:design` checks that the prompt's placeholders are those tokens (without `pressDuration`).
- **System font scale.** The scaled density keeps Android's own font scaling curve, not only the scale number. Large text in a design then grows as it does in an app.
- **The stage has 8 dp of space inside its border.** Without it, the stage's rounded corners could cut the corners of a design that fills it.
- **Size row.** The selected size uses `primary` and `onPrimary`, because the app theme doesn't set Material's default color for it, which is purple. The buttons have no check icon and no padding of their own, so the row fits on one line at 360 dp. At 200% font size Expand goes to a second line, and a size label shrinks to stay on one line instead of breaking inside a word.
- **Fixture.** `:core:testing` got `sampleTokenWording`, which `FakeTemplateRepository` now returns by default. The ViewModel can't compile a prompt without wording.
- **Not found resets the choices.** When the design disappears, size, Expand and the selected phrase go back to their defaults. Otherwise the first Back would only collapse a stage that is not there.
- **Open: scroll position after a rotation.** It is kept after Collapse, but not always after a rotation. The position is saved and restored, but the first layout after a rotation runs before the system bar insets are known. The panels are taller for that moment, and the position is cut to the smaller range. Measured on the emulator: 265 px became 120 px, and 348 px became 34 px. It only loses the last part of the scroll range, which today is most of it because the prompt is the only panel. AC-18 and AC-28 don't ask for it.
- **T-19 ran on the emulator**, because the phone was not connected any more (`adb: device not found`).

# Milestone 2, part 3: Detail plan

Status: Approved

Approved by the developer on 23 December 2026.

Part 3 of `parts.md`, in four pull requests: 3a, 3b, 3c and 3d. It completes AC-1, AC-2, AC-3, AC-5, AC-28 and AC-34. The gradient behind Feed, pull request 3e, has its own plan: `plan-part-3e.md`.

Written before parts 1 and 2 were built. The builder reads the built code first and follows it where a name differs from this plan.

## Approach

- Detail is rebuilt from top to bottom, one area in each pull request. After each one the screen is whole and works, even if a glass panel still sits next to a new card.
- `DetailViewModel`, `DetailAction` and `DetailUiState` do not change. Every control sends the same action as today, so the tests of the ViewModel prove that nothing was lost.
- The button group is shared with Appearance in part 5, so it goes into `:core:designsystem`. Everything else stays in `:feature:detail:impl`.
- Glass is deleted last, in its own pull request, together with the rule that keeps it from coming back.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`. `D` is `feature/detail/impl/K/feature/detail/impl` and `DT` is `feature/detail/impl/T/feature/detail/impl`.

## Architecture

```mermaid
flowchart TD
    screen["DetailScreen.kt<br/>CHANGED: Scaffold and top bar"]
    bar["DetailTopBar.kt<br/>NEW: Back, title, Expand"]
    stage["Stage.kt<br/>CHANGED: corners, no Expand button"]
    choice["ChoiceButtons.kt in :core:designsystem<br/>NEW: connected button group"]
    prompt["PromptPanel.kt<br/>CHANGED: card and copy button"]
    text["PromptText.kt<br/>NEW: moved out of PromptPanel, phrase backgrounds"]
    copy["CopyButton.kt<br/>NEW: split button with menu"]
    controls["ControlPanels.kt<br/>CHANGED: cards, stickers, value pills"]
    color["ColorEditor.kt<br/>CHANGED: icon arrow, larger swatch"]
    vm["DetailViewModel<br/>unchanged"]
    app["MotifApp.kt<br/>CHANGED: Surface"]
    gone["GlassSurface.kt, MotifBackground.kt<br/>DELETED"]
    rules["GlassRulesTest<br/>CHANGED"]

    screen --> bar
    screen --> stage
    screen --> prompt
    screen --> controls
    stage --> choice
    controls --> choice
    controls --> color
    prompt --> text
    prompt --> copy
    screen -- "DetailAction" --> vm
    rules -. "checks" .-> gone
    app -. "used" .-> gone
```

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Copy as CopyButton
    participant Screen as DetailScreen
    participant VM as DetailViewModel
    participant Clipboard

    User->>Copy: taps the arrow
    Copy-->>User: menu with "Include screen sizes", checked
    User->>Copy: taps the item
    Copy->>Screen: SetIncludeScreenSizes(false)
    Screen->>VM: onAction
    VM-->>Screen: prompt without the screen sizes
    User->>Copy: taps Copy
    Copy->>Clipboard: the prompt as plain text
    opt the design no longer exists
        VM-->>Screen: recipe = null
        Screen-->>User: card with a ghost sticker and "This design no longer exists"
    end
```

## Data and API

```kotlin
// :core:designsystem
@Composable
fun ChoiceButtons(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
)

// :feature:detail:impl, all internal
@Composable
fun DetailTopBar(title: String, isExpanded: Boolean, onBack: () -> Unit, onExpandedChange: (Boolean) -> Unit)

@Composable
fun CopyButton(prompt: String, includesScreenSizes: Boolean, onIncludeScreenSizesChange: (Boolean) -> Unit)

@Composable
fun ValuePill(text: String)

fun TextLayoutResult.phraseBoxes(range: TextRange): List<Rect>
```

`TokenPanel` gets its sticker shape and its color role next to its heading, so the color of a group is written in one place and used by the sticker, the pill and the phrases.

## Behavior

- **Top bar:** `TopAppBar` with `BackButton`, the title in `titleLargeEmphasized`, and `FilledTonalIconToggleButton` in `tertiaryContainer` with a sticker shape. It reads "Expand" or "Collapse". Android's back still collapses first. The slide of the cards from PR 2d stays.
- **Button group:** a row of stock `ToggleButton` with the connected shapes of `ButtonGroupDefaults`, each with the role of a radio button. The selected one is round, filled with `primary` and has a check icon. Labels shrink at 200% font size, as today. It replaces the segmented buttons for size, font and press.
- **Stage:** 28 dp corners, outline in `outlineVariant`, on the neutral screen background.
- **Prompt card:** a sticker, "Prompt" and the split button. Copy copies. The arrow opens a menu with "Include screen sizes" as a `CheckableDropdownMenuItem`. The menu stays open after a tap, so the check mark is seen to change.
- **Phrases:** still one text with one tap handler and the same accessibility actions. Each phrase has the container color of its group: Colors is primary, Shape is secondary, Type and Motion are tertiary. The selected phrase is filled with `primary`. The background is drawn behind the text with corners of 8 dp, one box for each line the phrase covers.
- **Control cards:** one card for each group with its sticker. Numbers sit in a `ValuePill` in `secondaryContainer`, with figures of equal width. Sliders take the stock expressive look.
- **Color row:** a swatch of 32 dp and an arrow icon that turns. The editor inside stays as in Milestone 1 until part 4.
- **Motion:** a row that opens takes the fast spatial and the fast effects spec of the theme, in place of the fixed 150 ms.
- **Not found:** a card with a ghost sticker and the same words as today.

## Steps

### PR 3a: `milestone-2/3a-detail-bar-groups`

- [x] 1. Add `ChoiceButtons` with a test for its roles, its selection and the check icon
      Files: `core/designsystem/K/core/designsystem/ChoiceButtons.kt` (new), `core/designsystem/T/core/designsystem/ChoiceButtonsTest.kt` (new)
      Check: `./gradlew :core:designsystem:test`
- [x] 2. Use it for size, font and press, and delete `OptionButtons.kt`
      Files: `D/Stage.kt`, `D/ControlPanels.kt`, `D/OptionButtons.kt` (deleted), `DT/DetailScreenTest.kt`
      Check: `./gradlew :feature:detail:impl:test`
- [x] 3. Add the top bar with Back and Expand, and take "Expand" out of the size row (AC-34)
      Files: `D/DetailTopBar.kt` (new), `D/DetailScreen.kt`, `D/Stage.kt`, `feature/detail/impl/src/main/res/values/strings.xml`, `DT/DetailScreenTest.kt`, `.maestro/*.yaml` if a selector changes, all Detail pictures again
      Check: `./gradlew check`, the three flows on the emulator

### PR 3b: `milestone-2/3b-prompt-card`

- [x] 4. Move the prompt text into its own file, without a change to its behavior
      Files: `D/PromptPanel.kt`, `D/PromptText.kt` (new)
      Check: `./gradlew :feature:detail:impl:test verifyRoborazziDebug`. No picture changes
- [x] 5. Turn the panel into a card with a sticker, and add the split button with its menu. Remove the switch row (AC-34, AC-28)
      Files: `D/CopyButton.kt` (new), `D/PromptPanel.kt`, `strings.xml`, `DT/DetailScreenTest.kt`
      Check: `./gradlew :feature:detail:impl:test`
- [x] 6. Draw the phrase backgrounds from the text layout, and give each group its color (AC-28)
      Files: `D/PromptText.kt`, `D/TokenLabels.kt`, `DT/PromptTextTest.kt` (new), `DT/DetailScreenTest.kt`, Detail pictures again
      Check: `./gradlew check`

### PR 3c: `milestone-2/3c-control-cards`

- [x] 7. Cards, stickers and value pills for the four groups (AC-1, AC-28)
      Files: `D/ControlPanels.kt`, `D/ValuePill.kt` (new)
      Check: `./gradlew :feature:detail:impl:test`
- [x] 8. The color row with the larger swatch and the arrow icon. The row opens with the motion of the theme (part of AC-19)
      Files: `D/ColorEditor.kt`, `D/ControlPanels.kt`, `DT/ColorEditorTest.kt`, Detail pictures again
      Check: `./gradlew check`

### PR 3d: `milestone-2/3d-remove-glass`

- [x] 9. Move "not found" to a card and `MotifApp` to a `Surface` in the background color. Delete `GlassSurface` and `MotifBackground` (AC-1)
      Files: `D/DetailScreen.kt`, `app/K/MotifApp.kt`, `core/designsystem/K/core/designsystem/GlassSurface.kt` (deleted), `MotifBackground.kt` (deleted), the screenshot tests that wrap a screen in `MotifBackground`
      Check: `./gradlew assembleDebug`
- [x] 10. Extend the glass rule: only `:core:render` uses `GlassBackdrop`, `glassSource` and `glassBlur`. Then correct the Theme rule (AC-2)
      Files: `architecture-tests/T/architecture/GlassRulesTest.kt`, `.claude/rules/conventions.md`
      Check: `./gradlew check`. A `glassBlur` added to Feed for a moment makes the test fail
- [x] 11. Confirm that no picture under `core/render` changed since `main` before part 1 (AC-3). Look through the pictures of Feed and Detail for a colored surface next to a design (AC-5). Run the three flows
      Files: none
      Check: `git diff --stat e97dc00 -- core/render` is empty

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-7, part | UI | Given three choices, then the selected one is read as selected and shows a check icon. When another is tapped, then its index is sent | `ChoiceButtonsTest` |
| T-2 | AC-34 | UI | Given Detail, when "Expand" in the top bar is tapped, then the cards go and the button reads "Collapse". Back brings the cards again | `DetailScreenTest` |
| T-3 | AC-34 | UI | Given the menu of Copy, then "Include screen sizes" is checked. When it is tapped, then `SetIncludeScreenSizes(false)` is sent | `DetailScreenTest` |
| T-4 | AC-34 | UI | Given Copy is tapped, then the clipboard holds the prompt, as in Milestone 1 | `DetailScreenTest` |
| T-5 | AC-28 | Unit | Given a phrase that covers two lines, then it has two boxes and neither reaches past its words | `PromptTextTest` |
| T-6 | AC-28 | UI | Given a tapped phrase, then it is read as selected, and a second tap ends that | `DetailScreenTest` |
| T-7 | AC-28 | Unit | Given the four groups, then their colors cover primary, secondary and tertiary | `PromptTextTest` |
| T-8 | AC-1, AC-5 | Screenshot | Given Detail in both modes, then no panel is translucent, and the surface around the stage is neutral | `DetailScreenScreenshotTest`, `DetailSizesScreenshotTest` |
| T-9 | AC-1, AC-5 | Review | Given the pictures of Feed, Detail and the test screen, then the same holds for each. Appearance follows in part 5 | Pull request 3d |
| T-10 | AC-2 | Architecture | Given all Kotlin files, then the blur functions are used only in `:core:render` | `GlassRulesTest` |
| T-11 | AC-3 | Screenshot | Given every template baseline, then it is the same file as before this milestone | `TemplateScreenshotTest`, `git diff` |
| T-12 | AC-25, part | End to end | Given the emulator, then the smoke, slider and blur flows pass | `.maestro/` |

`DetailViewModelTest` stays as it is and must pass without a change.

## Decisions to check

- **The menu of Copy stays open after a tap on its item.** A tap outside closes it.
- **The button group is a row of toggle buttons** and not the composable named `ButtonGroup`. Google's own sample for a connected group is built the same way.
- **Phrase backgrounds are drawn by hand behind the text.** Compose has no rounded background for a part of a text.
- **The Theme rule in `conventions.md` changes in 3d** and not in part 6, because it would tell the next builder to use a deleted component.

## Needs approval

Nothing. No library and no permission is added.

## Risks

- **Phrase backgrounds may cost frames**, because they are worked out again when the prompt changes during a slider drag. The slider is measured on the emulator before and after 3b. If it gets clearly slower, the background becomes the square one of a text span.
- **Three size buttons in 360 dp** leave about 109 dp for each, with a check icon in one of them. The pictures at 360 dp and at 200% font size show if a word is cut. If one is, the padding inside the buttons gets smaller before the text does.
- **Many tests name "Expand", "Include screen sizes" or the switch row.** They are changed in the pull request that moves the control, and the change must keep what each test proves.

## Changes to the plan

- **3a is two pull requests.** With all three steps it had 562 changed lines, over the limit of 400. Step 3 comes first, as `milestone-2/3a-detail-bar-groups`. Steps 1 and 2 are now `milestone-2/3a2-button-groups`, on top of it. In between, the segmented buttons stand alone in the row where Expand was.
- **3a, step 3: Expand shows only when there is a design.** While Detail loads and for a design that no longer exists, the bar has Back alone, as in Milestone 1. An Expand button there would do nothing, and Back would then have to be pressed twice. So `DetailTopBar` has one more parameter, `canExpand`.
- **3a, step 3: Expand has the `Cookie9Sided` shape.** `design.md` asks for a sticker shape and names none. The icon has the most room in this one.
- **3a, step 3: the remaining glass panels still blur the old background,** which the screen now covers. So they show a soft green tint that is nowhere else on the screen, until 3b and 3c turn them into cards.
- **3a, step 3: `Scaffold` takes the insets of the keyboard too** (`WindowInsets.safeDrawing`). Its own default leaves the keyboard out, and the hex field would lie under it. The test for the hex field did not notice that, so it now also checks that the field ends above the keyboard.
- **3a, step 3: the test for the slide in a wide window follows the Play button,** because Expand no longer moves with the edge of the stage.
- **3a, step 3: four more tests than the table.** The bar has Back, the title and Expand above the design. A tap on Back goes back. Without a design there is nothing to expand. The bar, the sizes and the prompt stay clear of a cutout at the side (AC-21).
- **3a, step 3: no flow had to change.** Maestro finds "Back" by its content description.
- **3a2, step 1: `ToggleButton` calls itself a checkbox.** A role and a `selected` set from outside win over its own, so each choice is read as a radio button and as selected or not. `ChoiceButtonsTest` holds this.
- **3a2, step 1: the selected button is 1.3 times as wide as the others,** and the widths change with the fast spatial spec. With equal widths "Smooth" was cut at 360 dp and 200% font size, because the check icon takes 28 dp of the button. It is also what `design.md` says: the neighbors give way.
- **3a2, step 1: labels shrink to 8 sp and not to 10 sp,** with 4 dp of padding at their sides. At 200% font size that is still larger than the normal label. It is needed in the narrowest side panel, at 600 dp.
- **3a2, step 2: a group fills the width it gets,** as the 109 dp for each button in Risks says. So "Font" and "Press" now stand above their group and not beside it, as the label of a slider does. In a wide window the size group is as wide as the stage.
- **3a2, step 2: two more tests than the table.** No choice is cut at 200% font size, at 360 dp and in the side panel at 600 dp, also while it is selected.
- **3a2, step 2: the pictures of all controls are 120 dp taller,** so that the last slider still fits.
- **3b is two pull requests.** With all three steps it had more than 400 changed lines, about 100 of them only moved to another file. Steps 4 and 5 are `milestone-2/3b-prompt-card`. Step 6 is now `milestone-2/3b2-phrase-colors`, on top of it. In between, the phrases of the prompt keep their underline.
- **3b, step 5: the sticker of the prompt card is a cookie,** 24 dp, as on a Feed card. `design.md` gives its color, `primaryContainer`, and no shape. Feed uses the cookie for that color.
- **3b, step 5: the split button moves to its own line when it does not fit beside the heading.** In the side panel at 600 dp and 200% font size "Prompt" broke in the middle. Everywhere else, also at 360 dp and 200%, both stay on one line. Two tests hold it.
- **3b, step 5: the arrow is the plain trailing button of Material and not the one that can be checked.** A screen reader would call that one "not checked", which says nothing about a menu.
- **3b, step 5: the menu has the corners and the color that Material gives a group of such items,** 16 dp and `surfaceContainerLow`. The older defaults of `DropdownMenu` have corners of 4 dp and the color of the card, and the item showed as a paler box in them when it was not checked. The color was changed after the test, see the next line.
- **After the test of part 3: the menu has Material's vibrant colors** (`groupVibrantContainerColor` and `selectableItemVibrantColors`), as the developer asked for O-1 of the test report. `surfaceContainerLow` has only 1.05 to 1 on the prompt card, and in dark mode the shadow does not show either. `tertiaryContainer` has 1.76 to 1 in all four dark schemes, and another hue. In the light schemes it has 1.11 to 1, another hue and the shadow. The menu of Copy is the only menu of the app, so it does not compete with another one.
- **3b, step 5: a screen reader hears the item as a checkbox.** Material gives it that role, and a selected state that Android reports as checked. Seen in the accessibility tree of the emulator, not heard with TalkBack.
- **3b, step 5: a tap outside closes the menu,** and so does Android's back, while Detail stays open. Both were checked on the emulator and not in a test.
- **3b, step 5: the parameter is `includeScreenSizes`** and not `includesScreenSizes`, as in `DetailUiState` and `PromptPanel`.
- **3b, step 5: the two tests of the scroll position scroll to the row "Background",** because the switch row is gone.
- **3b2, step 6: the boxes are worked out when the text is laid out,** from the phrases of that same text. So a box can't come from an older text, and drawing only reads the boxes. A tap looks for the box under the finger, so what the user sees is what can be tapped, and `characterAt` is gone.
- **3b2, step 6: 2 dp stay free between two lines when the boxes are drawn.** Without them two phrases below each other, such as "(14% opacity)" and "background blur (24px)", looked like one.
- **3b2, step 6: a screen reader hears "Selected: very rounded corners (32px)" as the state of the prompt** after a phrase is tapped or its action is run. A phrase that stands in the prompt twice is read once. The labels of the actions stay the words of the phrases. Checked in tests, not heard with TalkBack.
- **3b2, step 6: `TokenPanel` holds the two colors of a group and not yet its sticker shape.** Only the control cards of 3c use the shape, so 3c adds it there.
- **3b2, step 6: one more test than the table.** A phrase is found at its new place after the prompt became shorter.
- **3b2, step 6: the slider did not get slower on the emulator,** so the backgrounds stay rounded. "Tidal Glass", release build signed with the debug key, three runs each. It is no proof for AC-24, which is measured on the phone in part 6.

  | Measured | Frames | Within 32 ms | 90% of the frames within |
  |---|---|---|---|
  | "Blur", before | 63, 119, 119 | 98.4%, 100%, 100% | 18, 18, 18 ms |
  | "Blur", after | 119, 96, 119 | 100%, 100%, 100% | 18, 19, 18 ms |
  | "Corner radius", before | 119, 119, 118 | 100%, 100%, 100% | 18, 18, 18 ms |
  | "Corner radius", after | 120, 118, 82 | 100%, 100%, 98.8% | 19, 18, 19 ms |
- **3c is two pull requests.** With both steps it had more than 400 changed lines. Step 7 is `milestone-2/3c-control-cards`. Step 8 is now `milestone-2/3c2-color-row`, on top of it. In between, the color row has its new pill, and still the small swatch, the hand-drawn arrow and the fixed 150 ms.
- **3c: Expand is a plain `FilledTonalIconButton`** and not a toggle button. The developer decided it on 24 December 2026 (decision 16 in `requirements.md`): a screen reader read "Collapse, checked". Its look is the same, and no picture changed with it. A test holds the role and that there is no checked state.
- **3c, step 7: the card and its heading are in `Panel.kt`,** used by the prompt card and by the four groups. The plan names no file for them.
- **3c, step 7: a color always comes with the same sticker,** as on Feed: primary with the cookie, secondary with the clover, tertiary with the burst. So Type and Motion have the same sticker. `TokenPanel` holds the shape next to the colors.
- **3c, step 7: the pill is in `LabeledValue.kt`** and not in `ValuePill.kt`, together with the label it stands beside. A slider and a color row both use the pair, so the hex value has the same pill as a number.
- **3c, step 7: the pill moves under its label when the longest word of the label does not fit beside it.** Before, "Background" broke in the middle at 200% font size, at 360 dp and in the side panel at 600 dp. Two tests hold every label and every value there, those of the open color editor too.
- **3c, step 7: 8 dp stand above each slider and each option row.** Without them a label was as close to the slider above it as to its own.
- **3c, step 7: the track of a slider keeps Material's own colors.** The rest of the track is `secondaryContainer`, light blue on the cream card and deep blue on the dark one. Both are easy to see in the pictures.
- **3c, step 7: six more tests than the table,** counting the one for Expand: each group is an opaque card with its sticker, a number and a hex value stand in a pill, the pairing of color and sticker, and the two for 200% font size.
- **3c, step 7: the pictures of all controls are 200 dp taller,** so that the last slider still fits.
- **3c2, step 8: the parts of a color row stand 8 dp apart** and not 12 dp. At 600 dp the larger swatch and the pill left 2 dp too little for "Background", and its pill alone moved to a second line. The row also has 4 dp above and below, so that two rows do not touch at 200% font size.
- **3c2, step 8: a row that opens goes a little too far and comes back.** That is the fast spatial spec of the expressive theme. The color editor goes about 30 dp too far. "Press duration" opens in the same way, because it uses the same `ExpandingRow`.
- **3c2, step 8: two more tests than the table.** A color row opens with the spring of the theme. The arrow points down, and turns until it points up.
- **3c2, step 8: "Remove animations" was checked on the emulator** and not in a test. With all three animator scales at 0, the first screenshot after the tap shows the row fully open, and the same for closing.
- **3c2, step 8: the slider did not get slower on the emulator.** "Tidal Glass", release build signed with the debug key: 98.9% to 100% of the frames within 32 ms, and 90% of them within 18 or 19 ms, for "Blur" and for "Corner radius". Five runs count. In the first one after the install the script did not find "Blur", and that did not happen again.
- **3d, step 9: "not found" uses `PanelCard`,** the card of `Panel` without its heading. `Panel` itself is built on it, so the shape and the color of a card are still written once.
- **3d, step 9: the ghost has the size and the color it has in Feed,** 96 dp and `primaryContainer`, and stands above the centered words. `design.md` names only its shape.
- **3d, step 9: one more test and two more pictures than the table.** The words stand on an opaque card under a sticker, and "not found" is held in light and in dark mode. No picture showed it before.
- **3d, step 9: four more pictures changed,** `stageSizes` and `stageTemplates` in both modes. They draw the stage without the screen, so the old green background showed around it. The stage in them is the same, and no picture of a whole screen changed.
- **3d, step 9: `MotifApp` has no test,** because it needs Hilt and `:app` has no tests. The color behind the screens was checked on the emulator, in both modes: while Detail opens, while it closes with Back, and while the back gesture is held.
- **3d, step 10: the rule searches the text of each file for the three names,** and not its imports. So an import with a star or with another name is found too. All three ways were tried in Feed and in `:app`, and the test named each file.
- **3d, step 11: the check covers `core/render/src/test/screenshots`** and not all of `core/render`, because four Kotlin files there were formatted since `e97dc00`. All 18 pictures are the same files.
- **3d, step 11: what is around a design (AC-5).** In Feed it is the card, `surfaceContainer`, 12 dp or more on every side. In Detail it is the screen, `background`. The nearest color is the selected size button, in `primary`, 4 dp below the stage. The test screen shows no design, and its cards are `surfaceContainer`.
- **3d: `docs/motif.md` still names the old glass in three places,** and `preferences.md` in one. Part 6 corrects them.

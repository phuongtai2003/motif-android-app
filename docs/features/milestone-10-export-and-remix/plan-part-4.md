# Milestone 10, part 4: Compose export, plan

Status: Approved

Issue #423. The Prompt panel gets a third button, "Code". It shows the design as Compose code, and "Copy" copies a whole Kotlin file that compiles as it is.

## Criteria

AC-1 to AC-4 of `requirements.md`.

## Approach

- **Each look has its own short piece of code, written as a text.** A piece uses fixed names for everything that depends on the design, such as `TextColor`, `Corners` or `Primary`. The exporter puts the pieces of a design together and defines only the names that they use.
- **The page is laid out by Compose, not by numbers.** One column with a greatest width of 360 dp. `Spacer(Modifier.weight(1f))` shares the free room between top, middle and bottom as in the app, and a page that is too long scrolls.
- **Sizes that grow with the page are literals,** such as the height of a picture or a chart and the gaps of the middle. They come from `placeBlocks` at 360 x 740 dp with `guessLinesInWidestFont`, so the exporter is a plain function. The size of a number comes from `guessNumberLines`, which knows the widths of the font.
- What lost: real Kotlin files packed as resources. An editor would check them, but reading them is asynchronous, and the build needs its own step. The test files below give the same safety.

**Tried** with a throwaway exporter for 19 looks and three designs, which compile and look like the app (`2-app-and-code.png`):

| Question | Answer |
|---|---|
| Two blocks in a row | A `Row` with two halves, or 76 dp for a small picture or ring. Same as the app |
| Blur behind a panel | Works with `haze-blur` alone. The layer with the circles must be 24 dp wider and 12 dp higher than the panel on each side, or the blur gets hard edges |
| Guessed or measured lines | Same sizes in 274 of 288 ready-made designs. In the others a picture or chart is 5 to 44 dp higher or lower |
| The longest design | 8 kinds are 320 lines and 13 KB. 12 kinds are about 20 KB (calculated), and the clipboard takes far more |
| Time | 6 ms on a computer, mostly for one search per name. So the exporter goes through the words once |

## Signatures

```kotlin
// :core:render, new folder code/
data class ComposeCode(val library: String?, val imports: List<String>, val body: String) {
    val shown: String
    val file: String
}
fun composeCodeOf(recipe: Recipe): ComposeCode

internal class BlockCode(val calls: List<String>, val functions: List<String>)
internal fun codeOf(placed: PlacedBlock, isAloneInRow: Boolean, countNumberLines: CountLines): BlockCode   // `when` over all looks, without `else`

// :domain:design, blocks/PlaceBlocks.kt, used by the app's page and the exporter
class PageParts(val intro: List<List<BlockRow>>, val middle: ..., val closing: ..., val isMiddleCentered: Boolean)
fun BlockArrangement.pageParts(): PageParts
fun gapBetweenBlocks(space: Int): Float
fun gapOnPanel(space: Int): Float
fun PlacedBlock.extraHeight(countLines: CountLines): Float

// :feature:detail:impl
enum class PromptView { FULL, VAGUE, CODE }
PromptUiState(..., recipe: Recipe? = null)
PromptPanel(..., recipe: Recipe, ...)
```

## The code

**The file:** the line for the library if needed, imports, values, the design's function, one function for each look, and a `@Preview`. Without classes, so that two designs fit into one package.

**Values**

- Colors as `Color(0xFF…)`, from `pageColors()`. Corners as `RoundedCornerShape(…)`, with the limits of `BlockShapes.kt`. A name for corners that equal `Corners` isn't written.
- On a panel, a color that differs gets a name with `OnPanel`. So does a function whose look stands on the page and on a panel with different colors.
- A border is left out when the design has none. Looks with an outline then have 1.5 dp, as in the app.
- `PressMotion` is the press animation of the design, used by one small `Modifier.smallerWhilePressed`.

**The design's function** has the name of the design in PascalCase, letters and digits only. Without a letter at the start it is `MotifDesign`. Its font comes from one `LocalTextStyle`.

**Calls,** the same for all looks of a kind:

| Block | Call | Block | Call |
|---|---|---|---|
| HEADING | `Title(text)` | RING | `Ring(percent, caption, size)` |
| TEXT | `Paragraph(text)` | PROGRESS | `Progress(percent, start, end)` |
| CAPTION | `Caption(text)` | PLAYER | `Player(percent, now, length)` |
| BIG_VALUE | `BigValue(value, caption, size, isCentered)` | STARS | `Stars(start)` |
| TWO_SIDES | `TwoSides(firstName, first, secondName, second, size)` | BUTTON | `MainButton(text, onClick = {})` |
| LINES | `CenteredLines(…)` | SECOND_BUTTON | `SecondButton(text, onClick = {})` |
| PICTURE | `Picture(emoji, size)`, a wide scene `Scene(emoji, height)` | FIELD | `Field(hint)` |
| LIST | `Item(emoji, title, detail, value)` for each line | SWITCH | `Setting(name, startsOn)` |
| CHECKLIST | `CheckItem(text, startsDone)` for each line | SLIDER | `ValueSlider(name, start)` |
| TABLE | `HeaderRow(…)`, `TableRow(…)`, with `Line()` between rows | STEPPER | `Stepper(name, start)` |
| TAGS | `Tags(…)` | KEYS | `KeyRow(…, height)` for each line |
| CHAT | `Message(text, isMine)` for each line | CHOICE | `Choice(…)` |
| BARS | `Bars(…, height)` | CALENDAR | `Calendar(month, firstColumn, days, picked, rowHeight)` |
| CURVE | `Curve(…, height)` | NAVIGATION | `NavigationRow(…)` |
| | | LOADER | `Loader(text)` |

Parts that can be pressed keep their state and move as in the app. Texts for the screen reader are the app's.

**A single component** is 280 or 360 dp wide and only as high as its content, so that it can go into a screen.

**Templates:** one text for each of the three, with the values and slots put in.

**Blur:** only with see-through panels and a blur above 0. Then the first line is `// Blur: dev.chrisbanes.haze:haze-blur:2.3.0`. See-through panels without blur need no library.

**Texts:** `\`, `"`, `$`, line breaks and tabs are escaped.

## Behavior

- **The panel:** heading "Compose code" with a plain "Copy", the three buttons, "Copy adds the {n} imports.", the code in a monospace font of 12 sp, and "Show all {n} lines". Same in the sheet and in Customize.
- **First 20 lines,** then "Show all" opens the rest in place and becomes "Show less". It closes again when the view changes. Long lines scroll sideways.
- **Customize:** the code follows each change, also unsaved ones. Marked words belong to "Full" only.
- **"Copy"** copies the whole file, whatever is shown.
- **Screen reader:** the code is one text, with "Copy" before it. At 200% font size the buttons stay in one row, because their texts shrink as they do today.

## Steps

Check of each step: the tests of the changed modules.

**1. `milestone-10/4a-export-pages`, hidden**

- [x] 1. `pageParts()` in `domain/design/.../blocks/PlaceBlocks.kt`, used by `PagePlanner`. Nothing changes in the app
- [x] 2. `core/render/.../code/`: `ComposeCode.kt`, `ComposeCodeOf.kt`, `CodeTexts.kt` (escaping, names), `CodeValues.kt`, `CodeImports.kt`, `PageCode.kt` (also two blocks in a row), `PanelCode.kt`, `PressCode.kt`, `BlockCode.kt`, `GuessNumberLines.kt`
- [x] 3. `code/reading/`: one file for each kind, 12 as in `blocks/reading/`
- [x] 4. The exported files and their tests, see below: the four designs with every look, for now with the blocks for reading, and the one with special characters. `core/render/build.gradle.kts` (`haze-blur` for tests), the Spotless plugin (leaves the exported files alone), `GlassRulesTest` and `PictureRulesTest` (one exception each)

**2. `milestone-10/4b-export-all-blocks`, hidden**

- [x] 5. `code/numbers/`, `code/touching/`, `code/templates/`, and the rest of the 13 exported designs. From here on `codeOf` has no `else`, and `composeCodeOf` covers every design
- [x] 6. F7, 6.5 and 6.6 in `docs/motif.md`, which describe an older idea of the export

**3. `milestone-10/4c-code-view`,** after issue 422 is merged

- [x] 7. `PromptContract.kt`, `PromptViewModel.kt`, `PromptPanel.kt`, `ComposeCodePanel.kt` (new), `CopyButton.kt`, `PromptScreen.kt`, `DetailScreen.kt`, `strings.xml`, `PromptPreview.kt`, `design.md`
- [x] 8. Android pictures and iOS twins

## How the code is proven

The exported files live in `core/render/src/androidHostTest/kotlin/exported/`, one package for each design. A test exports the designs again and compares. When a file differs, it writes the new one to `build/exported/` and names the `cp` command. So each build compiles what the app would copy.

They stay in `:core:render`: compiling three of them took a few seconds, and a module of its own would need the internal samples. 13 designs: four that together have every look (playful, glass with all on panels, brutalist, retro), five samples, the three templates, and one with special characters in the name and the texts.

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-2 | Unit | Texts with quotes, `$`, `\`, line breaks and emoji. Names such as "What now?", "7 Days", "" and "Text" | `CodeTextsTest` |
| T-2 | AC-4 | Unit | Border 0 and 1, same and other corners, colors on a panel: only used names, each once | `CodeValuesTest` |
| T-3 | AC-4 | Unit | Imports only from runtime, ui, animation, foundation, material3 and `kotlin`. Glass with and without blur: first line and Haze only with blur, with the version of `libs.versions.toml` | `ComposeCodeOfTest` |
| T-4 | AC-2 | Build | The 13 files compile and equal the export | `ExportedCodeTest` |
| T-5 | AC-2 | Unit | The four designs with every look have all entries of `BlockLook` | as T-4 |
| T-6 | AC-3 | Pictures | Each of the 13 beside the app's drawing, and both have the same texts in the same order. Android only, looked at once | `ExportedCodeScreenshotTest` |
| T-7 | AC-2 | Unit | All ready-made designs export without an error | `ExportOfDesignsTest` in `:core:render` |
| T-8 | AC-1 | ViewModel | The sheet has the recipe for "Code". In Customize a changed color is in the code before saving | `PromptViewModelTest`, `DetailViewModelTest` |
| T-9 | AC-1 | UI | "Code" sends its intent. "Copy" copies the whole file, also while 20 lines are shown. "Show all" and "Show less" | `PromptScreenTest` |
| T-10 | AC-1 | Pictures | Sheet with "Code": light, dark, 200% font size. Customize with "Code": phone, wide. Android and iOS | `PromptScreenshotTest`, `DetailScreenScreenshotTest` |
| T-11 | AC-2 | By hand | Copy on the emulator, paste into a new project from Android Studio's template, build | |

Measured once on the emulator: frame times while a corner slider moves with "Code" open.

## Decisions

1. **20 lines, then "Show all".** In `design.md` the code is always open. In Customize that puts about 160 lines between the design and its controls. The first lines are the values that the controls change.
2. **The heading becomes "Compose code",** so that it says what "Copy" copies.
3. **The file ends with a `@Preview`,** as in the approved picture. It needs `ui-tooling-preview`, which Foundation and Material 3 don't bring, but which every Compose project from Android Studio has. AC-4 gets these words.
4. **`MainButton` and `SecondButton`** instead of names that Material 3 uses for its own buttons.
5. **Pictures of the exported code only on Android.** The exporter is the same on iOS, and its unit tests run there.

## Needs approval

The decisions, above all 1 and 3, and one line in `conventions.md`: who changes a look changes its piece. No new library in the app, no stored data, no network.

## Risks

- **A look that changes later needs its piece changed too.** T-6 shows the difference only when somebody looks, so `conventions.md` gets a line for it.
- **About 3,500 lines of exported code in the tests.** They are output, so a reviewer reads the pieces and looks at the pictures.
- **Other versions of Compose:** the code compiles from the Compose BOM 2025.04.01 on. Before that, `FlowRow` was experimental.
- **Issue 422 changes Customize too,** so part 3 waits for it and records its pictures again.

## Checks

One review after the second pull request, which tries to get code that doesn't compile. Security testing is left out: no stored data, no network, and the clipboard is filled only by "Copy".

- [x] Review, 2027-01-01: 591 odd designs exported and compiled. One fault in the code and two in the layout, all fixed with a test
- [x] Testing, 2027-01-01: ready on both platforms. All 13 exported files compile in a plain new project (T-11), and "Code" and "Copy" were tried by hand on the emulator and the iPhone simulator

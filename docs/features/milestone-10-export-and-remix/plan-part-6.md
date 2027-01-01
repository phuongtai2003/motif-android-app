# Milestone 10, part 6: SwiftUI export, plan

Status: Approved

Issue #437. The Prompt panel gets a fourth button, "SwiftUI". It shows the design as SwiftUI code, and "Copy" copies a whole Swift file that compiles as it is. "Code" is called "Compose" from then on.

## Criteria

AC-23 to AC-26 of `requirements.md`.

## Approach

- **Same idea as the Compose export:** each look has its own short piece of SwiftUI as a text with fixed value names. The exporter puts the pieces of a design together and defines only the names that they use.
- **What both languages share is taken out of the Compose files once:** which blocks stand where with which gaps, the table of values with its limits for corners, and the rule for looks that differ on a panel. So a new limit or a new block position can't be right in one language and wrong in the other.
- **What lost:** describing each look once and printing it in both languages. All 74 looks would need a new description, and curves, rings, presses and loaders have no common form. The result would read like made by a machine.

**Tried** with four files written by hand, compiled with Xcode 27 and drawn by the iPhone simulator beside Motif's own iPhone pictures:

| Question | Answer |
|---|---|
| Lowest iOS | 17 and 18 compile, with Swift 5 and 6 and without warnings. 16 fails in two places |
| Height of a line | SwiftUI sets it only from iOS 26 on. Before that, one helper adds the rest to the font's own height, which is 1.193 x the size in all three fonts |
| Blur | Needs no library: the circles are drawn a second time, blurred, and cut to the panel. 14 in SwiftUI is as strong as 24 in Motif, so the exporter writes 0.58 x the value. Measured, the colors differ from Motif by at most 2 of 255 |
| A page that is longer than the phone | Texts were cut to one line. `.fixedSize(horizontal: false, vertical: true)` in the same helper ends that, also at a very large text size |
| Same look as Motif on an iPhone | Karaoke Night: no block is 1 point off. High Water: up to 1.5. Night Train: up to 4.5, because its panel is that much shorter. The Compose export has the same numbers there |
| Still different | Titles are up to 8% narrower and can break at another word. Large numbers can have another size, 40 instead of 36.5 in Night Train. The underline of a link stops at letters like g |
| Length | 261 to 344 lines, about as many as in Compose |

## Signatures

```kotlin
// :core:render, code/swiftui/
fun swiftUiCodeOf(recipe: Recipe): String
internal fun swiftUiPieceOf(placed: PlacedBlock, isAloneInRow: Boolean, countNumberLines: CountLines): BlockCode   // `when` over all looks, without `else`

// :core:render, code/, shared by both languages
internal interface CodeLanguage {
    val borderOfDesign: Regex
    val declaredName: Regex
    fun name(value: String): String                       // TextColor → textColor, Background → pageColor
    fun definition(name: String, value: String): String
    fun length(length: Dp): String
    fun factor(factor: Float): String
    fun blurRadius(blur: Dp): String
    fun color(color: Color): String
    fun fadedColor(name: String, alpha: Float): String
    fun corners(radius: Dp): String
    fun corners(topStart: Dp, topEnd: Dp, bottomEnd: Dp, bottomStart: Dp): String
    fun pressMotion(motion: FiniteAnimationSpec<Float>): String
}
internal class PlacedPage(val page: BlockPage, val intro: List<PlacedGroup>, val middle: ..., val closing: ..., val isMiddleCentered: Boolean, val gap: Int)
internal class BlocksCode(...)                            // moved out of ComposeCodeOf.kt, gets the language

// :feature:detail:impl
enum class PromptView { FULL, VAGUE, COMPOSE, SWIFT_UI }
CodePanel(code: String, importsToAdd: Int?)               // was ComposeCodePanel
```

## The code

**The file:** `import SwiftUI`, values, the design's view, one private view for each look, the helpers it uses, `#Preview`. Everything but the design's view is private, so that several designs fit into one app.

- **The view's name** is the design's name in PascalCase with `View` at the end, such as `HighWaterView`. Without a letter at the start it is `MotifDesignView`. A name that SwiftUI or UIKit has, such as `ProgressView` or `ScrollView`, becomes `ProgressDesignView`.
- **Values** start with a small letter. `Background` is `pageColor`, because every SwiftUI view already has a `background`.
- **Colors** as `Color(hex: 0xEAF2F8)` with a small private helper. Corners as `RoundedRectangle(cornerRadius:, style: .circular)`, because Apple's default is a different curve than the app's.
- **The page:** a `ScrollView` whose column is at least as high as the phone, so that `Spacer(minLength: 0)` shares the free room as in the app. Greatest width 360. Gaps and heights are the same numbers as in Compose.
- **Fonts:** the system fonts of the iPhone, `default`, `.serif` and `.monospaced`. Motif on an iPhone draws the same families.
- **Texts** always reach `Text` as a `String`, never as a literal. A literal would read `*` and `%@` as formatting. In the file, `\`, `"`, line breaks and tabs are escaped.
- **Numbers** have the size that the Compose export picks, and `minimumScaleFactor(0.5)`, so a wide one shrinks.
- **Text inside a large ring** doesn't grow with the text size, because the ring doesn't.
- **Pressing** is one `ButtonStyle`. Parts that can be pressed keep their state as in the app, with Apple's words for the screen reader (`isSelected`, `isToggle`).
- **No comma after the last argument,** which Swift allows only since 6.1.

**Names of the views** are those of the Compose export, except where SwiftUI or Foundation has the same: `Scene` is `WideScene`, `Progress` is `ProgressRow`, `Calendar` is `MonthDays`, `TableRow` is `CellRow`, `Stepper` is `Counter`. Arguments keep their names: `Item(emoji:title:detail:value:)`.

## Behavior

- **Four buttons,** "Full", "Vague", "Compose", "SwiftUI", in the sheet and in Customize. The panel still opens with "Full", and nothing new is stored.
- **"SwiftUI"** has the heading "SwiftUI code", a plain "Copy", the first 20 lines and "Show all {n} lines". There is no line about imports, because the code starts with its only one.
- **"Show all"** closes again when another button is tapped, as today.
- At 200% font size the four buttons stay in one row. For that, the smallest text of `ChoiceButtons` is 8 dp instead of 8 sp, so it can shrink further only when the phone's text is enlarged. A size counts only when the whole label fits on its line.

## Steps

Check of each step: the tests of `:core:render`, and of `:feature:detail:impl` in step 7.

**1. `milestone-10/6a-swiftui-pages`, hidden**

- [x] 1. Move what only Compose needs from `code/` to `code/compose/`, with its four folders, because `code/` may hold 12 files at most. Take the shared half out of `ComposeCodeOf.kt`, `CodeValues.kt` and `PageCode.kt` into `CodeLanguage.kt`, `BlocksCode.kt`, `PlacedPage.kt`, `PanelCircles.kt` and `BlockSizes.kt` (new, in `code/`). The 13 exported Kotlin files must not change
- [x] 2. `code/swiftui/`: `SwiftUiCodeOf.kt`, `SwiftUiLanguage.kt`, `SwiftUiNames.kt`, `SwiftUiPage.kt`, `SwiftUiPanel.kt`, `SwiftUiHelpers.kt`, `SwiftUiPieces.kt`
- [x] 3. `code/swiftui/reading/`: one file for each kind, 12 as in Compose
- [x] 4. The exported files and the check on the Mac, see below

**2. `milestone-10/6b-swiftui-all-blocks`, hidden**

- [x] 5. `code/swiftui/numbers/`, `touching/` and `templates/`, and the rest of the 13 exported designs. From here on `swiftUiPieceOf` has no `else`
- [x] 6. F7 and 6.6 in `docs/motif.md`, the "Code" row in `CLAUDE.md`, and the line "Looks of blocks" in `conventions.md`

**3. `milestone-10/6c-swiftui-button`**

- [x] 7. `PromptContract.kt`, `PromptPanel.kt`, `CodePanel.kt` (was `ComposeCodePanel.kt`), `ChoiceButtons.kt`, `strings.xml`, `PromptPreview.kt`, `design.md`
- [x] 8. Android pictures and iOS twins

## How the code is proven

- **Same 13 designs as in Compose.** Their Swift files live in `core/render/src/androidHostTest/swift/`. On every computer, `ExportedCodeTest` exports them again and compares, and names the `cp` command when one differs.
- **They compile on the Mac.** A Gradle task `compileExportedSwift` in `:core:render` calls Xcode's `swiftc -typecheck` for iOS 17, in Swift 5 and 6 mode, and in Swift 6 mode with the main actor as the default, as in a new Xcode project that is switched to Swift 6. It belongs to `check`, which needs Xcode already. Four files took 1.3 s. On Linux the task is left out, as the iOS tests are.
- **They look like the app.** `scripts/swiftui_pictures/` holds the trial's tiny picture app and its script. It draws the 13 files on the simulator beside the app's own iOS pictures. Started by hand, looked at once, not part of `check`.

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-24 | Unit | Texts with quotes, `\`, `\(x)`, line breaks and emoji. Names such as "What now?", "7 Days", "", "Progress", "Scroll", "Tab" and "Content" | `SwiftUiNamesTest` |
| T-2 | AC-26 | Unit | Every line that starts with `import` is `import SwiftUI`, with and without blur. Only used names and helpers, each once. No `Text("`, also in templates | `SwiftUiCodeOfTest` |
| T-3 | AC-24 | Unit | The 13 Swift files equal the export, and four of them have all entries of `BlockLook` | `ExportedCodeTest` |
| T-4 | AC-24 | Build, Mac | The 13 files pass the type check for iOS 17, Swift 5 and 6, also with the main actor as the default | `compileExportedSwift` |
| T-5 | AC-24 | Unit | All ready-made designs export without an error, no line above 120 characters | `ExportOfDesignsTest` |
| T-6 | AC-25 | Pictures, by hand | Each of the 13 beside Motif on the iPhone simulator, and two at the largest text size (AC-26) | `scripts/swiftui_pictures` |
| T-7 | AC-23 | ViewModel | In Customize a changed color is in the SwiftUI code before saving | `DetailViewModelTest` |
| T-8 | AC-23 | UI | "SwiftUI" sends its intent. "Copy" copies the whole file, also while 20 lines are shown | `PromptScreenTest` |
| T-9 | AC-23 | Pictures | Sheet with "SwiftUI": light, dark, 200% font size. Customize with "SwiftUI". The pictures with "Code" are recorded again. Android and iOS | `PromptScreenshotTest`, `DetailScreenScreenshotTest` |
| T-10 | AC-24 | By hand | Copy on the iPhone simulator, paste into a new Xcode project, build | |

Measured once on the emulator: frame times while a corner slider moves with "SwiftUI" open. With "Compose", 93% of the frames were in time, and the limit is 90%.

## Decisions

1. **Four buttons** instead of a second row under "Code" or a menu beside "Copy" (`2-choices.png`). Every view is one tap away, and the app stores no choice.
2. **iOS 17 as the lowest version.** Motif itself needs 18. iOS 16 would need longer code for stars and switches.
3. **The file ends with `#Preview`,** as the Kotlin file ends with `@Preview`.
4. **Pictures of the Swift files are made by hand,** not in each `check`. Roborazzi can't draw SwiftUI, and the type check already finds what no longer compiles.

## Needs approval

Decisions 1 and 2, the Gradle task that calls Xcode's compiler, and the script in `scripts/`. No new library, no stored data, no network.

## Risks

- **Every look now exists three times:** in the app, in Compose and in SwiftUI. Who changes a look changes all three. `swiftUiPieceOf` without `else` finds a missing look, and only T-6 finds one that looks different.
- **The type check runs only on a Mac,** so a fault in a Swift piece that was written on Linux shows up there first.
- **Lines are guessed as in Compose,** so a picture, a chart or a panel can stand a little higher or lower than in the app.
- **At 200% font size on a phone 360 dp wide** the labels fit, but "Compose" is small.
- **Step 1 changes working Compose code.** Its 13 exported files show any difference.

## Checks

One review after the second pull request: about 600 odd designs exported and type-checked in bulk, as for Compose, where that found three faults. Security testing is left out, for the reasons of part 4.

- [x] Review, 2027-01-01: 818 odd designs exported and compiled in Swift 5 and 6 mode. Three faults, all fixed with a test
- [x] Testing, 2027-01-01: ready on both platforms. A file copied on the iPhone simulator and all 13 exported files build in a new Xcode project (T-10), also with Swift 6 after one fix

# Adaptive gaps, plan

Status: Approved by the developer on 29 December 2026. Built

Three gaps against the `adaptive` skill of the Android CLI. Each is one pull request, and no file is in two of them.

## Criteria

- **AC-1** Half-typed hex text and the hue of a gray stay in the open color picker after a turn, a fold, a resize, and Expand and Collapse.
- **AC-2** When the color of the recipe changes from outside (Shuffle, or a restart that lost the edits), the open picker shows the new color.
- **AC-3** Collections has as many columns as cards of 300 dp fit, at least one. The switch spans the full row.
- **AC-4** After a turn to more columns and back, the same collection is at the top.
- **AC-5** Enter, or Done on the keyboard, confirms the name dialog when the name is not blank, and does nothing when it is.

## 1. Color picker (`:feature:detail:impl`)

`rememberSaveable` inside the picker is not enough: its key depends on the position, and a turn moves the panels from `Stacked` to `SideBySide`. So the state goes to where `openColor` is today, above both.

```kotlin
internal data class OpenColor(val token: String, val hsv: Hsv, val hexText: String) {
    constructor(token: String, hex: String) : this(token, hexToHsv(hex), hex)
}

internal val OpenColorSaver: Saver<OpenColor?, Any>
```

- New file `component/color/OpenColor.kt`. The saver is a `listSaver`, as in `DesignGridPlace.kt`.
- `DesignAndPanels` owns `OpenColor?` in `rememberSaveable(stateSaver = OpenColorSaver)`, in place of the `String?`. It goes down through `Panels`, `ControlPanels`, `TokenRow` and `ColorRow`. A row gets it only when the token is its own, else `null`.
- `ColorPicker` holds no `hsv` and no `hexText`. It gets the `OpenColor` and reports each change.
- `LaunchedEffect(hex)` in the picker: when `hsvToHex(hsv)` is not `hex`, it reports `OpenColor(token, hex)`. Only a change of `hex` starts it, never a change of the picker, so a drag is not disturbed.
- A row that closes draws `OpenColor(token, hex)` until it is gone, and reports nothing, so it can't open again.
- `onOpenColorChange` takes a change of the current value, `((OpenColor?) -> OpenColor?) -> Unit`, never a finished copy. `DesignAndPanels` applies it to its state. Two inputs in one frame then build on each other. `ColorRow` applies the changes of its picker only while the current value has its own token, which replaces the check of `isOpen`.

- [x] 1. The tests T-1 to T-4, seen failing
- [x] 2. `OpenColor` and the picker without its own state (AC-1, AC-2)
- [x] 7. Fix: two changes of the hex text in one frame keep the last text (T-9)

## 2. Collections (`:core:ui`, `:feature:library:impl`)

- `CollectionCards` becomes a `LazyVerticalGrid` with `AtLeastColumns(minCellSize = 300.dp, minColumns = 1)` and 12 dp between the cards. The switch has the span `maxLineSpan`.
- `CollectionCard` loses its 600 dp limit. The switch keeps it.
- `rememberGridStateAtLastScroll` becomes public. Its keys are the switch and then the collections, in the order of the grid.

- [x] 3. The tests T-5 and T-6, seen failing
- [x] 4. The grid (AC-3, AC-4)
- [x] 5. Record the pictures of `CollectionListSizesScreenshotTest` that change: 840, 1280, 1600 dp and landscape, light and dark, on both platforms, 16 in all. Look at each once. No other picture changes

## 3. Name dialog (`:feature:library:impl`)

- `KeyboardActions(onDone = ...)` on the field of `CollectionNameDialog`, with the same condition as the button. The three ViewModels already ignore a second confirm while one runs.

- [x] 6. The tests T-7 and T-8, seen failing, then the change (AC-5)
- [x] 8. Fix: Done reads the name when it is pressed, not the name of the last frame (T-10)

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-1 | `#0E` typed / the screen is restored in a wide window / the field still has `#0E` | `DetailScreenTest` |
| T-2 | AC-1 | `#0E` typed / Expand and Collapse / the field still has `#0E` | `DetailScreenTest` |
| T-3 | AC-1 | A gray with a hue that was moved / restored / the hue slider has its value | `DetailScreenTest` |
| T-4 | AC-2 | An open picker / the recipe gets another color / field and sliders show it | `ColorPickerTest` |
| T-5 | AC-3 | 360, 712, 1152 and 1472 dp for the cards / the columns are counted / 1, 2, 3 and 4 | `AtLeastColumnsTest` |
| T-6 | AC-4 | Scrolled in one column / a turn to two and back / the same card at the same place | `CollectionListScreenTest` |
| T-7 | AC-5 | A name / the action of the keyboard / confirmed once | `CollectionNameDialogTest` |
| T-8 | AC-5 | A blank name / the same / nothing confirmed | `CollectionNameDialogTest` |
| T-9 | AC-1 | An open picker / `#123456` and `#12345` in one frame / the field has `#12345` | `ColorPickerTest` |
| T-10 | AC-5 | "Teh" typed / "The" and Done in one frame / "The" is confirmed | `CollectionNameDialogTest` |

By hand on the foldable emulator: T-1 with a real turn, a fast drag of Saturation to 0 and back that keeps the hue, and Enter on a hardware keyboard.

## Left out

- Tooltips, keyboard shortcuts and cursors: the app is for phones first.
- The pane split at the hinge of a half-open book: the list would be about 315 dp wide.
- Settings in two panes: decided in part 5 of Milestone 6.

## Risks

- The state of the ViewModel arrives after the change of the picker. If the effect ran on an old `hex`, a gray would lose its hue during a drag.
- Two cards in a row differ in height when one name takes two lines.

## Checks

- [x] Review: 2 problems, both fixed (steps 7 and 8) and covered by T-9 and T-10, 29 December 2026, uncommitted on 71aac5da
- [x] Testing: AC-1 to AC-5 pass on Android, on iOS only the tests and pictures ran, 29 December 2026, uncommitted on 71aac5da

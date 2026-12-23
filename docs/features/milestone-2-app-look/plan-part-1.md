# Milestone 2, part 1: theme base plan

Status: Approved

Approved by the developer on 23 December 2026.

Part 1 of `parts.md`, in three pull requests: 1a, 1b and 1c. It completes AC-8, AC-23 and AC-31.

## Approach

- The eight color schemes are plain values in code, copied from `colors.md`. No library and no color math goes into the app.
- `MotifTheme` moves from `MaterialTheme` to `MaterialExpressiveTheme`. Every screen takes its colors and text styles from the theme already, so the screens change their look without a change to their code.
- Stickers and the loading indicator need an experimental opt-in. They sit in one file, and a Konsist rule keeps the opt-in there.
- The parts that no screen uses yet (1a and 1c) are covered by tests and by a screenshot sheet, so they can be reviewed before a screen depends on them.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    model[":core:model<br/>NEW: ColorTheme"]
    schemes["LimeSodaColors.kt, BubblegumColors.kt,<br/>TangerineColors.kt, BlueberryColors.kt<br/>NEW: 48 roles, light and dark"]
    lookup["ColorSchemes.kt<br/>NEW: lightScheme, darkScheme"]
    theme["MotifTheme.kt<br/>CHANGED: MaterialExpressiveTheme"]
    type["Type.kt<br/>CHANGED: rounded emphasized titles"]
    experimental["ExperimentalMaterial.kt<br/>NEW: Sticker, MotifLoadingIndicator"]
    icons["MotifIcons.kt and res/drawable<br/>NEW: eight icons"]
    screens["Feed, Detail, test screen<br/>only new colors and type"]
    rules[":architecture-tests<br/>NEW: ExperimentalRulesTest"]

    lookup --> model
    lookup --> schemes
    theme --> lookup
    theme --> type
    screens --> theme
    rules -. "checks" .-> experimental
```

Everything except the first and the last two boxes is in `:core:designsystem`, which gets a dependency on `:core:model`.

## Main flow

```mermaid
sequenceDiagram
    participant App as MotifApp
    participant Theme as MotifTheme
    participant Schemes as ColorSchemes.kt
    participant Material as MaterialExpressiveTheme

    App->>Theme: MotifTheme()
    Theme->>Theme: darkTheme = isSystemInDarkTheme()
    alt dark
        Theme->>Schemes: LIME_SODA.darkScheme()
    else light
        Theme->>Schemes: LIME_SODA.lightScheme()
    end
    Schemes-->>Theme: ColorScheme with all 48 roles
    Theme->>Material: colors, expressive motion, MotifTypography
```

Nothing here can fail while the app runs. The constructor of `ColorScheme` has no default values, so a missing role does not compile.

## Data and API

```kotlin
// :core:model
enum class ColorTheme { LIME_SODA, BUBBLEGUM, TANGERINE, BLUEBERRY }

// :core:designsystem
internal fun ColorTheme.lightScheme(): ColorScheme
internal fun ColorTheme.darkScheme(): ColorScheme

@Composable
fun MotifTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorTheme: ColorTheme = ColorTheme.LIME_SODA,
    content: @Composable () -> Unit,
)

enum class StickerShape { COOKIE, CLOVER, BURST, GHOST }

@Composable
fun stickerShape(shape: StickerShape): Shape

@Composable
fun Sticker(shape: StickerShape, color: Color, modifier: Modifier = Modifier)

@Composable
fun MotifLoadingIndicator(modifier: Modifier = Modifier)

object MotifIcons {
    val Back: Int
    // Palette, Flask, Expand, Collapse, Check, ArrowDown, Wallpaper
}
```

`ColorTheme` sits in `:core:model`, because the design system, the settings domain, the app and the settings feature all need it in part 5. A second enum with a mapping between the two would add nothing.

## Behavior

- The app opens in Lime Soda in both modes, and the mode follows the phone, as today.
- `headlineMediumEmphasized`, `titleLargeEmphasized` and `titleSmallEmphasized` use the shipped font with its `ROND` axis at 100. Every other style stays as it is. No font file is added.
- A sticker is the Material shape turned 12 degrees to the left (`toShape(startAngle = -12)`). It has no content description.
- The glass panels stay until parts 2 and 3. They only take the new colors.

## Steps

### PR 1a: `milestone-2/1a-color-schemes`

- [x] 1. Add `ColorTheme` (AC-8)
      Files: `core/model/K/core/model/ColorTheme.kt` (new), `core/designsystem/build.gradle.kts`
      Check: `./gradlew :core:designsystem:assembleDebug`
- [x] 2. Write the contrast test first. It walks through every theme, both modes and each pair of a text role and its background, and names the pair that fails (AC-8)
      Files: `core/designsystem/T/core/designsystem/ColorSchemesTest.kt` (new)
      Check: it does not compile yet
- [x] 3. Add the eight schemes from `colors.md` and the two lookup functions (AC-8)
      Files: `LimeSodaColors.kt`, `BubblegumColors.kt`, `TangerineColors.kt`, `BlueberryColors.kt`, `ColorSchemes.kt` in `core/designsystem/K/core/designsystem/` (new)
      Check: `./gradlew :core:designsystem:test`, then `./gradlew check`. No baseline changes

### PR 1b: `milestone-2/1b-expressive-theme`

- [x] 4. Move `MotifTheme` to `MaterialExpressiveTheme` with `MotionScheme.expressive()` and `ColorTheme`. Delete the old themes and their test (AC-8)
      Files: `core/designsystem/K/core/designsystem/MotifTheme.kt`, `MotifColorTheme.kt` (deleted), `core/designsystem/T/core/designsystem/MotifColorThemesTest.kt` (deleted)
      Check: `./gradlew :core:designsystem:test`
- [x] 5. Add the rounded family and the three emphasized styles. Extend the type test (part of AC-6)
      Files: `core/designsystem/K/core/designsystem/Type.kt`, `core/designsystem/T/core/designsystem/MotifTypographyTest.kt`, `TypeSpecimenScreenshotTest.kt`
      Check: `./gradlew :core:designsystem:test`. The picture of the type specimen shows the round letters
- [x] 6. Add the theme sheet: one small screen with a title, a card, buttons, a slider and a switch, drawn once for each scheme (AC-23)
      Files: `core/designsystem/T/core/designsystem/ColorThemeScreenshotTest.kt` (new), 8 new pictures
      Check: `./gradlew recordRoborazziDebug`, look at the 8 pictures, then `./gradlew verifyRoborazziDebug`
- [x] 7. Record the baselines of Feed, Detail and the test screen again. Confirm that no picture in `core/render/src/test/screenshots` changed (AC-3 is completed in part 3)
      Files: pictures only
      Check: `git status` lists no file under `core/render`. `./gradlew check`. Open the app on the emulator in light and in dark mode

### PR 1c: `milestone-2/1c-stickers-icons`

- [x] 8. Write the architecture test: `ExperimentalMaterial3ExpressiveApi` appears in one file, `ExperimentalMaterial.kt` (AC-31)
      Files: `architecture-tests/T/architecture/ExperimentalRulesTest.kt` (new)
      Check: `./gradlew :architecture-tests:test`
- [x] 9. Add the stickers and the loading indicator (AC-31)
      Files: `core/designsystem/K/core/designsystem/ExperimentalMaterial.kt` (new)
      Check: `./gradlew :architecture-tests:test`. An opt-in added to another file for a moment makes the test fail
- [x] 10. Download the eight icons and add `MotifIcons`. Then draw a sheet with every sticker and every icon
      Files: `core/designsystem/src/main/res/drawable/ic_*.xml` (8 new), `core/designsystem/K/core/designsystem/MotifIcons.kt` (new), `core/designsystem/T/core/designsystem/StickerSheetScreenshotTest.kt` (new), 2 new pictures
      Check: `./gradlew check`

The icons are the "rounded" Material Symbols in the Android vector format from the public repository `google/material-design-icons`: `arrow_back`, `palette`, `science`, `open_in_full`, `close_fullscreen`, `check`, `keyboard_arrow_down` and `wallpaper`. Each file is read before it is added.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-8 | Unit | Given each of the four themes in each mode, then every text role on its own background, and `onSurface` and `onSurfaceVariant` on every surface role, has a contrast of at least 4.5 to 1 | `ColorSchemesTest` |
| T-2 | AC-8 | Compile | Given a scheme that leaves out a role, then the code does not compile | `ColorScheme` constructor |
| T-3 | AC-23 | Screenshot | Given each of the eight schemes, then the theme sheet looks like its baseline | `ColorThemeScreenshotTest` |
| T-4 | AC-6, part | Unit | Given the three emphasized title styles, then they use the rounded family and Material's sizes. Given any other style, then it uses the plain family | `MotifTypographyTest` |
| T-5 | AC-31 | Architecture | Given all Kotlin files, then only `ExperimentalMaterial.kt` names the experimental opt-in | `ExperimentalRulesTest` |
| T-6 | AC-31 | Screenshot | Given light and dark mode, then the sheet of stickers and icons looks like its baseline | `StickerSheetScreenshotTest` |
| T-7 | AC-8 | Manual, emulator | Given the app in light and in dark mode, then it opens in Lime Soda and all three screens can be read | Evidence folder |

## Decisions to check

- **The color values in `colors.md`.** They follow Material's tones and stay close to the drawings, but they are not the exact values of the drawings. The 8 pictures of step 6 are the place to judge them.
- **Only three styles are rounded.** Those are the ones `design.md` uses. Another screen adds its own when it needs one.
- **`MotifIcons` holds resource ids.** Features then never import the `R` class of another module.
- **1a is about 500 lines.** Nearly 400 of them are color values, one per line. Cutting it further would only split a table.

## Needs approval

Nothing is open. The developer agreed on 23 December 2026 to the download of the eight icon files, about 1 KB each, Apache 2.0.

## Risks

- **Rounded letters were never seen on a device** (open point 3 of `design.md`). Step 5 shows them in a screenshot and step 7 on the emulator. If a size looks bad, that style goes back to the plain family.
- **Expressive components may change their size** under the new theme, for example a taller slider. The pictures of step 7 show it. A cut text on a screen that part 2 or 3 rebuilds is noted in the pull request and not fixed twice.

## Changes to the plan

- **1a, T-1 checks a few more pairs than the table says.** It also checks `primary` on `background` and `surfaceContainer`, and `error` on `surfaceContainer`, as `colors.md` does. The text roles on the "fixed" colors are checked on both the normal and the dim one.
- **1a, T-2 has one gap.** A scheme that leaves out one role does not compile. A scheme that leaves out exactly the 12 "fixed" roles does compile, with a deprecation warning, because Material 1.5.0 still has its older constructors. A script compared the 384 values in the code with `colors.md`, and all of them are there and equal.
- **1b, step 5: the type test compares with `Typography(fontFamily = FontFamily.Default)`.** Before, it compared with `Typography()`. In Material 1.5.0 that call uses an older constructor, whose emphasized styles have the weight of the normal ones. The test now also checks the weight of every style.
- **1c, step 9: a sticker does not use `toShape(startAngle = -12)`.** Material turns a shape until its first point sits at `startAngle`, counted from 3 o'clock. With -12 the ghost lay on its side. The start angle is now the angle of the shape's own first point minus 12, so every sticker stands upright and leans 12 degrees to the left.
- **1c, step 10: `android:tint="?attr/colorControlNormal"` is removed from the eight icon files.** The app has no such theme attribute. `Icon` sets the color.

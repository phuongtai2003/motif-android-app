# Milestone 2 design: the app's look

Source: conversation and drawings in the chat on 23 December 2026. There is no Figma file. The developer picked the direction "Sticker pop" from three drawings, and the four themes from a sheet of candidates. Color values read from the drawings are marked `~`.

## Feel

| Mood | The rule it leads to |
|---|---|
| Colorful | Every screen shows all three accent roles: primary, secondary and tertiary. One component uses one container color, never two |
| Energetic | Motion comes from the theme's expressive motion scheme, which uses springs. A thing that becomes selected changes its shape, not only its color |
| A little cartoon-like | Shape stickers from the Material shape library, turned 12 degrees to the left. Rounded letters on titles. Corners of 20 to 28 dp. No outlines around cards, no illustrations, no mascot |
| Native | Stock Material components, used the way Material describes them. System back, edge to edge, 48 dp touch targets. No hand-made copy of a component |
| The design stays the hero | A design preview sits on a neutral surface. The stage keeps the design's own background from edge to edge. Accent color never touches a preview |

## Styles

Colors. Every value comes from `MaterialTheme.colorScheme`.

| Use | Theme token |
|---|---|
| Screen background | `background` |
| Card around a preview, prompt card, control cards, preview tiles | `surfaceContainer` |
| Unselected toggle button, plain icon button | `surfaceContainerHighest` with `onSurfaceVariant` |
| Main action (Copy, Run), selected toggle button, slider | `primary` with `onPrimary` |
| Title badge on Feed, sticker of the Prompt and Colors cards, phrases of color tokens | `primaryContainer` with `onPrimaryContainer` |
| Back button, sticker of the Shape card, card type sticker, phrases of shape tokens, value pill of a number | `secondaryContainer` with `onSecondaryContainer` |
| Appearance and Expand buttons, sticker of the Type and Motion cards, button type sticker, phrases of type and motion tokens | `tertiaryContainer` with `onTertiaryContainer` |
| Body text, muted text | `onSurface`, `onSurfaceVariant` |
| Outline of the stage | `outlineVariant` |
| Error under the hex field | `error` |

Themes. Each theme has three key colors. The full scheme of each theme, for light and for dark mode, is made from them once and stored as fixed values. The values below are what the drawings used.

| Theme | Primary, light and dark | Primary container | Secondary container | Tertiary container | Background |
|---|---|---|---|---|---|
| Lime Soda (lime, sky, pink) | ~`#4A6700`, ~`#AED350` | ~`#C9F06A`, ~`#364E00` | ~`#BFE9FF`, ~`#004D67` | ~`#FFD9E4`, ~`#7C2A4B` | ~`#FCFAEE`, ~`#13140D` |
| Bubblegum (pink, lilac, mint) | ~`#9B3E6E`, ~`#FFB0D0` | ~`#FFD8E7`, ~`#7D2655` | ~`#E4DFFF`, ~`#46427A` | ~`#BFF0DC`, ~`#1F4F40` | ~`#FFF8F9`, ~`#1A1114` |
| Tangerine (orange, yellow, teal) | ~`#9A4600`, ~`#FFB783` | ~`#FFDCC5`, ~`#763300` | ~`#FFE08A`, ~`#574500` | ~`#B5ECE4`, ~`#1E4E49` | ~`#FFF8F5`, ~`#19120C` |
| Blueberry (blue, violet, peach) | ~`#3F5AA9`, ~`#B4C5FF` | ~`#DBE1FF`, ~`#254290` | ~`#EADDFF`, ~`#4F378B` | ~`#FFDCC2`, ~`#6E3A0F` | ~`#FAF8FF`, ~`#121318` |
| Dynamic | from the wallpaper | | | | |

Shapes, type and motion.

| Use | Theme token | Value |
|---|---|---|
| Card, stage, preview tile | `shapes.extraLarge` | 28 dp |
| Preview inside a Feed card, hex field | `shapes.large` | 16 dp |
| Value pill, phrase background | `shapes.small` | 8 dp |
| Sticker shapes | new: one file in `:core:designsystem` | `Cookie9Sided`, `Clover4Leaf`, `SoftBurst` and `Ghostish` of `MaterialShapes`, turned 12 degrees to the left |
| Screen title | `headlineMediumEmphasized`, rounded | new: the emphasized styles use the font's `ROND` axis at 100 |
| Title of Detail and Appearance | `titleLargeEmphasized`, rounded | |
| Card heading, design title on a Feed card | `titleSmallEmphasized`, rounded | |
| Prompt text | `bodyLarge` | not rounded |
| Labels of rows | `bodyMedium` | not rounded |
| Buttons, value pills | `labelLarge`, with `tnum` on values | not rounded |
| Motion | `MotionScheme.expressive()` | spatial specs for size, place and shape, effect specs for color and opacity |

## Screens

### Feed

```
+------------------------------------------+
| [ Feed ]                    (bench) (app) |   large top bar: title on a tilted badge
|                                           |
| +------------------+ +------------------+ |
| | +--------------+ | | +--------------+ | |   card, neutral
| | |   design     | | | |   design     | | |   preview: the design's own background
| | +--------------+ | | +--------------+ | |
| | Tidal Glass  (*) | | Slow Harbor  (*) | |   title and type sticker
| +------------------+ +------------------+ |
| +------------------+ +------------------+ |
| | ...              | | ...              | |
+------------------------------------------+
```

- **Components:** `LargeFlexibleTopAppBar` whose title is the word on a `primaryContainer` badge, turned 3 degrees. It collapses when the grid scrolls. `FilledTonalIconButton` for Appearance, in `tertiaryContainer` with a sticker shape. `IconButton` for the test screen, only when developer tools are on. `Card` with a click for each design. `DesignFrame` of `:core:render` for the preview. Sticker: new.
- **Preview:** the design is drawn at 360 x 300 dp and scaled to the card's width. It takes no touch and is hidden from screen readers, so a tap anywhere on the card opens the design. The card is read as "Tidal Glass, card".
- **Type sticker:** card is `Clover4Leaf` in `secondaryContainer`, button is `SoftBurst` in `tertiaryContainer`. A type without its own sticker gets `Cookie9Sided` in `primaryContainer`.
- **Columns:** 2 below 600 dp, 3 from 600 dp, 4 from 840 dp. The real grid of Milestone 3 replaces this.
- **States:** loading shows the bar and no cards. Empty shows a `Ghostish` sticker and "No designs yet". Content as drawn.
- **Covers:** AC-1, AC-4, AC-5, AC-6, AC-17, AC-28, AC-32, AC-33.

### Detail

Stacked, below 600 dp wide:

```
+------------------------------------------+
| (<)  Tidal Glass                     (ex) |   small top bar
| +--------------------------------------+ |
| |            stage, filled             | |   the design's own background
| +--------------------------------------+ |
| [ Phone ][ Foldable ][ Tablet ]          |   connected button group
| +--------------------------------------+ |
| | (*) Prompt                 [Copy|v]  | |   split button
| | A |frosted glass| music card with    | |   phrases on container colors
| | |very rounded corners (32px)| ...    | |
| +--------------------------------------+ |
| +--------------------------------------+ |
| | (*) Colors                           | |
| | (o) Background          #0E3A4A   v  | |   opens the color editor
| +--------------------------------------+ |
| | (*) Shape                            | |
| | Corner radius                [32 dp] | |   value pill
| | ======|-------                       | |   slider
+------------------------------------------+
```

Side by side, from 600 dp wide or below 480 dp high: the stage and the size group on the left, the cards on the right in a column of at most 480 dp, as today.

Phone in landscape with the keyboard open:

```
+---------------------------+---------------------------+
|                           | Brightness ====|--  [29%] |
|       stage, filled       | Hex [ #0E3A4A ]       (o) |
+---------------------------+---------------------------+
|                        keyboard                        |
+--------------------------------------------------------+
```

- **Components:** `TopAppBar`. `FilledTonalIconButton` for Back, in `secondaryContainer`. `FilledTonalIconToggleButton` for Expand and Collapse, in `tertiaryContainer` with a sticker shape. It replaces the text button next to the size switch. Connected `ButtonGroup` of `ToggleButton` for the size switch and for every option row (font, press), in place of the segmented buttons. `Card` for the prompt and for each control group. `SplitButtonLayout` for Copy: the leading button copies, the trailing button opens a menu with one checkable item, "Include screen sizes", which replaces the switch row. `Slider` with its stock expressive look. `OutlinedTextField` for the hex value.
- **Phrases of the prompt:** still one text with span styles and one tap handler, as Milestone 1 built it for speed. Each phrase gets the container color of its control group as background: Colors is primary, Shape is secondary, Type and Motion are tertiary. The selected phrase is filled with `primary`. The rounded corners of the background are drawn behind the text from the text layout. If that costs frames, the background stays square.
- **Stage:** not changed, except its corners (28 dp) and its outline color.
- **Color row:** the swatch grows to 32 dp. The hand-drawn arrow becomes an icon that turns when the row opens.
- **Keyboard open on a window below 480 dp high:** the top bar and the size group hide, so the stage keeps the left half and the focused field stays in view on the right. They come back when the keyboard closes.
- **States:** loading shows the bar only. Not found shows a card with a `Ghostish` sticker and "This design no longer exists". Expanded hides the cards. Content as drawn.
- **Covers:** AC-1, AC-4, AC-5, AC-6, AC-7, AC-20, AC-24, AC-28, AC-29.

### Appearance

```
+------------------------------------------+
| (<)  Appearance                          |
| +-----------------+ +-----------------+  |
| | Light           | | Dark            |  |   two preview tiles, each in its own theme
| | (*) (*) (*)     | | (*) (*) (*)     |  |
| | [Cards] [Copy]  | | [Cards] [Copy]  |  |
| | ====|---        | | ====|---        |  |
| +-----------------+ +-----------------+  |
| Mode                                     |
| [v System ][ Light ][ Dark ]             |
| Light theme                    Lime Soda |
| ((v)) ( ) ( ) ( ) (w)                    |   the picked swatch is a sticker with a check
| Dark theme                     Blueberry |
| ( ) ( ) ( ) ((v)) (w)                    |
+------------------------------------------+
```

- **Components:** `TopAppBar` with Back. Two preview tiles, each a `Card` drawn in the picked scheme of its list, with three stickers, a chip, a filled button and a slider that takes no touch. Connected `ButtonGroup` of three `ToggleButton` for the mode, the picked one with a check icon. Swatch: new, a round button of 48 dp in the theme's `primaryContainer`. The picked swatch has the `Cookie9Sided` shape and a check icon. "Dynamic" shows a wallpaper icon on `surfaceContainerHighest`.
- **Why two tiles:** the drawing had one. With one, a pick in the list of the mode that is not in use would change nothing the user can see.
- **Wide screens, from 600 dp:** the tiles on the left, the three groups on the right.
- **States:** there is no loading state, because the app waits for the stored choices before its first frame. There is no error state.
- **Covers:** AC-4, AC-6, AC-7, AC-9 to AC-14, AC-17, AC-18, AC-30.

### Test screen of Milestone 0

- **Components:** `TopAppBar` with Back. Each glass panel becomes a `Card`. `Button` and `OutlinedButton` stay. The progress circle becomes the wrapped `LoadingIndicator`. `Switch` stays, with a check icon in its thumb.
- **States:** as today. No new layout.
- **Covers:** AC-1, AC-4.

## Interactions

| User action | What happens | Animation |
|---|---|---|
| Taps a Feed card | Detail opens | The navigation's own transition, unchanged |
| Scrolls Feed | The large top bar collapses to a small one | The bar's own scroll behavior |
| Taps a button of a group | It becomes selected and round, and its neighbors give way | The group's own shape change, spatial spring |
| Taps a theme swatch | The swatch turns from a circle into the sticker with a check. The preview tile of that list takes the new colors. If the list belongs to the mode in use, the app takes the new theme at once | Shape: fast spatial spec. Tile colors: default effects spec. The app itself does not animate its colors |
| Taps a mode | The app changes at once | None |
| Opens or closes a color row | The editor grows or shrinks, and the arrow turns | Fast spatial spec for the size, fast effects spec for the opacity, in place of the fixed 200 ms |
| Taps a phrase | The phrase and its token in the design are highlighted | None, as today |
| Taps Copy | The prompt is copied | The system's own clipboard notice |
| Taps the arrow of Copy | A menu opens with "Include screen sizes" and its check mark | The menu's own animation |
| Opens the keyboard on a low window | The top bar and the size group hide | None. A layout change at that moment must not cost frames |
| "Remove animations" is on | Every animation above ends at once | |

## Text

| Where | Words |
|---|---|
| Feed title | Feed |
| Feed actions, read by a screen reader | Appearance, Model benchmark |
| Feed card, read by a screen reader | "%1$s, card", "%1$s, button" |
| Detail actions, read by a screen reader | Back, Expand, Collapse, More copy options |
| Copy menu | Include screen sizes |
| Appearance title | Appearance |
| Appearance groups | Mode, Light theme, Dark theme |
| Modes | System, Light, Dark |
| Themes | Lime Soda, Bubblegum, Tangerine, Blueberry, Dynamic |
| Preview tiles | Light, Dark |

All other text stays as it is.

## Accessibility

- Every button, swatch and toggle has a touch target of at least 48 dp.
- An icon button has a content description. A sticker that only decorates has none.
- The mode group and each theme list are selectable groups. Each item is read with its name and whether it is selected.
- A selected item differs by its shape and a check icon, never by color alone.
- A slider still reads its label and value, as Milestone 1 built it. The phrases keep their accessibility actions.
- Each text role has a contrast of at least 4.5 to 1 on its own background, checked by a unit test for all eight schemes. "Dynamic" comes from the system and is not checked.
- At 200% font size the labels of a button group shrink as today, and the theme name next to a group heading moves to its own line.
- A Feed preview is hidden from screen readers, so its Play button is not read twice.

## Open points

1. **Icons.** The project has no icon library. The look needs about eight icons: back, palette, flask, expand, collapse, check, arrow down and wallpaper. The plan proposes where they come from. Vector drawables of Material Symbols in `:core:designsystem` need no library.
2. **Final color values.** The plan names the tool that makes the eight schemes from the key colors. The values above are hand-picked.
3. **Rounded letters.** How the `ROND` axis looks at each size was not seen on a device.
4. **"Remove animations".** Compose animations should follow the system's animator scale. This was not checked.
5. **Keyboard height in landscape.** Not measured on the emulator. AC-29 needs the stage to stay visible.
6. **Rounded phrase backgrounds** are kept only if the frame times of AC-24 hold.

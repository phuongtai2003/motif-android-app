# Milestone 2 design: the app's look

Source: conversation and drawings in the chat on 23 December 2026. There is no Figma file. The developer picked the direction "Sticker pop" from three drawings, and the four themes from a sheet of candidates. Color values read from the drawings are marked `~`. The color picker of Detail follows a picture of the macOS color picker that the developer sent on the same day. The background of Feed follows a picture of another app that the developer sent on 24 December 2026, for its mood only.

## Feel

| Mood | The rule it leads to |
|---|---|
| Colorful | Every screen shows all three accent roles: primary, secondary and tertiary. One component uses one container color, never two |
| Energetic | Motion comes from the theme's expressive motion scheme, which uses springs. A thing that becomes selected changes its shape, not only its color |
| A little cartoon-like | Shape stickers from the Material shape library, turned 12 degrees to the left. Rounded letters on titles. Corners of 20 to 28 dp. No outlines around cards, no illustrations, no mascot |
| Native | Stock Material components, used the way Material describes them. System back, edge to edge, 48 dp touch targets. No hand-made copy of a component |
| The design stays the hero | A design preview sits on a neutral surface. The stage keeps the design's own background from edge to edge. Accent color never touches a preview: in Feed the clouds end at the edge of an opaque, neutral card, and Detail has no clouds |
| Lively | Soft clouds in the three container colors lie behind Feed and stand still. The secondary cloud always lies between the other two, because primary and tertiary mix to brown or gray |

## Styles

Colors. Every value comes from `MaterialTheme.colorScheme`.

| Use | Theme token |
|---|---|
| Screen background of Detail, Appearance and the test screen | `background` |
| Screen background of Feed | `background`, with clouds in `primaryContainer`, `secondaryContainer` and `tertiaryContainer` (new: `ColorClouds`) |
| Top bar of Feed | no color of its own, the clouds go on behind it |
| Card around a preview in Feed | `surfaceContainerLowest`, white in light mode and near black in dark mode |
| Prompt card, control cards, preview tiles | `surfaceContainer` |
| Unselected toggle button, plain icon button | `surfaceContainerHighest` with `onSurfaceVariant` |
| Main action (Copy, Run), selected toggle button, slider | `primary` with `onPrimary` |
| Title badge on Feed, sticker of the Prompt and Colors cards, phrases of color tokens | `primaryContainer` with `onPrimaryContainer` |
| Back button, sticker of the Shape card, card type sticker, phrases of shape tokens, value pill of a number or a hex value | `secondaryContainer` with `onSecondaryContainer` |
| Appearance and Expand buttons, sticker of the Type and Motion cards, button type sticker, phrases of type and motion tokens | `tertiaryContainer` with `onTertiaryContainer` |
| Body text, muted text | `onSurface`, `onSurfaceVariant` |
| Outline of the stage | `outlineVariant` |
| Error under the hex field | `error` |
| Preview and swatches of the color picker | Not from the theme: the color itself, with an outline in `outlineVariant` |
| Track of a color slider | Not from the theme: a gradient of the colors the slider leads to |
| Thumb of a color slider | `onSurface` |
| Check mark on a swatch | Black or white, whichever has more contrast on the swatch |

Themes. Each theme has three key colors. The full scheme of each theme, for light and for dark mode, is made from them once and stored as fixed values. The values below are what the drawings used. The final values of all 48 roles are in `colors.md`.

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
| Preview of the color picker | `shapes.large` | 16 dp, on a square of 56 dp |
| Swatch of the color picker | circle, and `Cookie9Sided` for the open color | 40 dp, in a touch target of 48 dp |
| Sticker shapes | new: one file in `:core:designsystem` | `Cookie9Sided`, `Clover4Leaf`, `SoftBurst` and `Ghostish` of `MaterialShapes`, turned 12 degrees to the left. On a card of Feed or Detail a color always comes with the same shape: primary with the cookie, secondary with the clover, tertiary with the burst |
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

- **Components:** `LargeFlexibleTopAppBar` whose title is the word on a `primaryContainer` badge, turned 3 degrees. It collapses when the grid scrolls and has no color of its own. `FilledTonalIconButton` for Appearance, in `tertiaryContainer` with a sticker shape. `IconButton` for the test screen, only when developer tools are on. `Card` with a click for each design. `DesignFrame` of `:core:render` for the preview. Sticker: new. `ColorClouds`: new, in `:core:designsystem`.
- **Background:** soft clouds behind the bar and the grid (decision 18 in `requirements.md`). They stand still while the cards move over them.
- **Scrolled:** the cards end at the lower edge of the bar, on a straight line, as today. Nothing shows behind the title, the actions or the status bar, and the clouds go on up to the top edge of the screen.
- **Preview:** the design is drawn at 528 x 440 dp and scaled to the card's width. It takes no touch and is hidden from screen readers, so a tap anywhere on the card opens the design. The card is read as "Tidal Glass, card".
- **Type sticker:** card is `Clover4Leaf` in `secondaryContainer`, button is `SoftBurst` in `tertiaryContainer`. A type without its own sticker gets `Cookie9Sided` in `primaryContainer`.
- **Columns:** 2 below 600 dp, 3 from 600 dp, 4 from 840 dp. The real grid of Milestone 3 replaces this.
- **States:** loading shows the bar and the clouds, and no cards. Empty shows a `Ghostish` sticker and "No designs yet" on the clouds. Content as drawn. The clouds are the same in every state, so nothing jumps when the designs arrive.
- **Covers:** AC-1, AC-4, AC-5, AC-6, AC-17, AC-28, AC-32, AC-33, AC-41 to AC-45.

The clouds, from a prototype in the real theme on 24 December 2026. They are placed on a grid of 9 x 20 units, the shape of a phone, and this grid is stretched to the window. So a phone, a phone in landscape and a window of 1600 dp all show the same picture, and no part of a window stays empty.

| Cloud | Center (x, y) | Radius |
|---|---|---|
| tertiary, behind the title | 0, 2.5 | 8.5 |
| tertiary, bottom left | 1, 20 | 8.5 |
| primary, right | 9.5, 9 | 7 |
| secondary, top right | 9, 1 | 8.5 |
| secondary, left | 0, 11 | 8.5 |
| secondary, bottom right | 9, 18 | 8.5 |

- **Order:** drawn from the top of the table to the bottom, over `background`.
- **Strength:** the same in light and in dark mode. The center has the full container color. From there to the edge it fades in five even steps: 100%, 87%, 47%, 12% and 0%. No separate values are needed, because Material's container colors are already light in light mode and dark in dark mode.
- **Not stronger:** the dark containers are the brightest that still leave 4.5 to 1 for text. With them the lowest measured contrast is 5.43 to 1.
- **What stands on a cloud keeps its own color:** no primary cloud behind the title badge or the ghost sticker, and no tertiary cloud behind the Appearance button, which comes at the top right in part 5.
- **Not offered:** a glow at the bottom of the screen, as in the reference picture. The cards cover it almost completely.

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
| | (o) Background          #0E3A4A   v  | |   opens the color picker
| +--------------------------------------+ |
| | (*) Shape                            | |
| | Corner radius                [32 dp] | |   value pill
| | ======|-------                       | |   slider
+------------------------------------------+
```

Side by side, from 600 dp wide or below 480 dp high: the stage and the size group on the left, the cards on the right in a column of at most 480 dp, as today.

The color picker, open inside the Colors card:

```
| (*) Colors                             |
| (o) Background          [#0E3A4A]   ^  |   the open row
| +----+  Hex                            |
| |    |  [ #0E3A4A                   ]  |   preview and hex field
| +----+                                 |
| Hue                             [196°] |
| ===================|================== |   track: every hue
| Saturation                      [ 85%] |
| ==============================|======= |   track: gray to the full color
| Brightness                      [ 29%] |
| ==========|=========================== |   track: black to the full color
| From this design                       |
| ((v))  (o)  (o)  (o)  (o)              |   swatches, the open color with a check
| (o) Surface             [#FFFFFF]   v  |   the next row
```

Phone in landscape with the keyboard open:

```
+---------------------------+---------------------------+
|                           | +----+  Hex               |
|       stage, filled       | +----+  [ #0E3A4A      ]  |
+---------------------------+---------------------------+
|                        keyboard                        |
+--------------------------------------------------------+
```

- **Components:** `TopAppBar`. `FilledTonalIconButton` for Back, in `secondaryContainer`. `FilledTonalIconButton` for Expand and Collapse, in `tertiaryContainer` with a sticker shape. Its icon and its name change, and it has no checked state. It replaces the text button next to the size switch. Connected `ButtonGroup` of `ToggleButton` for the size switch and for every option row (font, press), in place of the segmented buttons. The size switch is as wide as the stage, and "Font" and "Press" stand above their group. `Card` for the prompt and for each control group. `SplitButtonLayout` for Copy: the leading button copies, the trailing button opens a menu with one checkable item, "Include screen sizes", which replaces the switch row. The menu has Material's vibrant colors, `tertiaryContainer` with a checked item in `tertiary`, because a menu in a surface color can't be told from the prompt card in dark mode. `Slider` with its stock expressive look. `OutlinedTextField` for the hex value.
- **Phrases of the prompt:** still one text with span styles and one tap handler, as Milestone 1 built it for speed. Each phrase gets the container color of its control group as background: Colors is primary, Shape is secondary, Type and Motion are tertiary. The selected phrase is filled with `primary`. The rounded corners of the background are drawn behind the text from the text layout. If that costs frames, the background stays square. A phrase takes a tap within at least 48 x 48 dp around it, inside the text, and a tap that reaches two phrases goes to the nearer one.
- **Stage:** not changed, except its corners (28 dp) and its outline color.
- **Color row:** the swatch grows to 32 dp. The hand-drawn arrow becomes an icon that turns when the row opens. Only one row is open at a time, as today. The heading of the row that opens stays in view, also when an open row above it closes (AC-40, built in part 4).
- **Color picker:** it opens inside its card, never as a dialog or a sheet, so the design stays in view. From the top: a preview of the color next to the hex field, then Hue, Saturation and Brightness, then the swatch row. Both ways to set a color are always there: type the hex value, or pick with the sliders and the swatches. It follows the reference picture in its parts: preview, hex value, colored sliders and swatches.
- **Color sliders:** the stock `Slider` with its own track. The track is one gradient over the whole width: every hue for Hue, gray to the full color for Saturation, black to the full color for Brightness. The tracks of Saturation and Brightness follow the other two values. The thumb keeps its stock shape and the stock gap in the track on both sides, so it shows on any color. Each slider has its value pill, like the other sliders.
- **Swatches:** the different colors the design had when Detail opened, in the order of the color rows, five at most. A tap sets the open color. A swatch has an outline, so that one in the card's own color still shows. The swatch equal to the open color takes the `Cookie9Sided` shape and a check icon, as a picked theme does in Appearance.
- **Hex field:** as today: capital letters, "Use #RRGGBB" under it for a value that is not valid, and the last valid color stays in the design. It is the first control of the picker, so it sits right under the row's heading when the keyboard opens.
- **Slider ends:** every slider keeps Android's back gesture off its thumb. A drag that starts on the thumb of a slider at its lowest or highest value moves the thumb. A swipe from the screen edge anywhere else still goes back.
- **Keyboard open on a window below 480 dp high:** the top bar and the size group hide, and the right column scrolls the hex field to its top. The stage keeps the left half. The preview next to the field shows the color even when the row above it has scrolled away. Everything comes back when the keyboard closes. In this layout a color can also be changed with no keyboard at all, by slider or by swatch.
- **States:** loading shows the bar only. Not found shows a card with a `Ghostish` sticker and "This design no longer exists". Expanded hides the cards. Content as drawn.
- **Covers:** AC-1, AC-4, AC-5, AC-6, AC-7, AC-20, AC-24, AC-28, AC-29, AC-34, AC-36, AC-37, AC-38, AC-39, AC-40.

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
- **States:** there is no loading state, because the app waits for the stored choices before its first frame. A pick that cannot be saved shows a `Snackbar` with "Couldn't save your choice. Try again." and no action. The pick on screen stays the stored one.
- **Covers:** AC-4, AC-6, AC-7, AC-9 to AC-14, AC-17, AC-18, AC-30.

### Test screen of Milestone 0

- **Components:** `TopAppBar` with Back. Each glass panel becomes a `Card`. `Button` and `OutlinedButton` stay. The progress circle becomes the wrapped `LoadingIndicator`. `Switch` stays, with a check icon in its thumb.
- **States:** as today. No new layout.
- **Covers:** AC-1, AC-4.

## Interactions

| User action | What happens | Animation |
|---|---|---|
| Taps a Feed card | Detail opens | A fade with the default effects spec of the theme. The navigation library's own fade has a fixed time of 700 ms, which AC-19 does not allow |
| Scrolls Feed | The large top bar collapses to a small one. The cards move over the clouds, which stand still, and end below the bar | The bar's own scroll behavior |
| Taps a button of a group | It becomes selected and round, and its neighbors give way | The group's own shape change, spatial spring |
| Taps Expand or Collapse, or goes back while expanded | On Expand the cards slide out of view, downward on a phone and to the side in a wide window, and the stage grows into their place. Collapse is the same in reverse | Default spatial spec |
| Taps a theme swatch | The swatch turns from a circle into the sticker with a check. The preview tile of that list takes the new colors. If the list belongs to the mode in use, the app takes the new theme at once | Shape: fast spatial spec. Tile colors: default effects spec. The app itself does not animate its colors |
| Taps a mode | The app changes at once | None |
| Opens or closes a color row | The color picker grows or shrinks, and the arrow turns | Fast spatial spec for the size, fast effects spec for the opacity, in place of the fixed 200 ms |
| Drags a color slider | The preview, the hex field, the design and the prompt change during the drag. The tracks of the other two sliders take their new colors | None. It follows the finger |
| Taps a swatch | The open color becomes the swatch's color. The sliders, the preview and the hex field follow, and the check moves to that swatch | The swatch's shape: fast spatial spec. The thumbs jump, as when a hex value is typed |
| Types a hex value | With a valid value the preview, the sliders, the design and the prompt follow. With one that is not valid, "Use #RRGGBB" shows and nothing changes | None |
| Drags the thumb of a slider that sits at its lowest or highest value | The thumb moves and Detail stays open | None |
| Swipes in from the screen edge, not on a thumb | Detail closes, as with Android's back gesture everywhere | The system's own |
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
| Swatch row of the color picker | From this design |
| Swatch, read by a screen reader | "%1$s, %2$s": the color's name, as the prompt names it, and its hex value |
| Appearance title | Appearance |
| Appearance groups | Mode, Light theme, Dark theme |
| Modes | System, Light, Dark |
| Themes | Lime Soda, Bubblegum, Tangerine, Blueberry, Dynamic |
| Preview tiles | Light, Dark |
| Appearance, when a pick cannot be saved | Couldn't save your choice. Try again. |

All other text stays as it is.

## Accessibility

- Every button, swatch and toggle has a touch target of at least 48 dp.
- A control of a design on the stage has 48 dp of the screen to the touch at any scale. A phrase of the prompt has 48 x 48 dp to the touch around it. Where two of these areas overlap, the nearer one takes the tap: the distances inside a design and between the lines of the prompt do not change.
- Expand and Collapse are read as a plain button and not as a checkbox (decision 16 in `requirements.md`).
- An icon button has a content description. A sticker that only decorates has none.
- The mode group and each theme list are selectable groups. Each item is read with its name and whether it is selected.
- A selected item differs by its shape and a check icon, never by color alone.
- A slider still reads its label and value, as Milestone 1 built it. The phrases keep their accessibility actions.
- Each text role has a contrast of at least 4.5 to 1 on its own background, checked by a unit test for all eight schemes. "Dynamic" comes from the system and is not checked.
- Text and icons on the clouds of Feed: at least 4.5 to 1 on every spot, checked by a unit test for all eight schemes (AC-42). The lowest value in the prototype was 5.43 to 1, in Lime Soda dark. A screen reader does not find the clouds.
- At 200% font size the labels of a button group shrink as today, and the theme name next to a group heading moves to its own line.
- A Feed preview is hidden from screen readers, so its Play button is not read twice.
- A swatch of the color picker is a button with a touch target of 48 dp. It is read with the color's name and hex value, and with whether it is the open color. The swatch row is a selectable group.
- The preview of the color picker only decorates and is not read. The hex field is read with its label and its error.
- The three color sliders read their label and value, as the other sliders do. The color of a track carries no information that the value does not also give.

## Open points

1. **Icons.** The project has no icon library. The look needs about eight icons: back, palette, flask, expand, collapse, check, arrow down and wallpaper. **Closed on 23 December 2026:** the developer agreed to vector drawables of the rounded Material Symbols, downloaded from Google's public repository into `:core:designsystem`. No library is needed (PR 1c).
2. **Final color values. Closed on 23 December 2026:** a small script made them from Material's published color math. They are in `colors.md`, with a contrast of at least 4.99 to 1.
3. **Rounded letters.** How the `ROND` axis looks at each size was not seen on a device.
4. **"Remove animations".** Compose follows the system's animator scale, as its source shows. It is seen on the emulator in PR 5d.
5. **Keyboard height in landscape.** In a screenshot of the final test of Milestone 1 on the emulator, the keyboard's top edge is at about 170 dp of the 412 dp. The hex field with its error text needs ~84 dp. Whether the field and the stage both fit is seen when the part is built (AC-29).
6. **Rounded phrase backgrounds** are kept only if the frame times of AC-24 hold.
7. **The limit of the gesture exclusion.** Android lets an app keep the back gesture off only a part of each screen edge. From memory it is 200 dp for each edge, enough for four thumbs. The official pages that were read name no number, so PR 4a measures it on the emulator.
8. **The thumb on a colored track.** Whether the stock thumb with its gap reads well on every color was not seen.
9. **The planner's choices for the color picker** are open to the developer's review: one panel and no switch, Hue, Saturation and Brightness and not OKLCH, and swatches from the design and not a list of recent colors (decision 15 in `requirements.md`).
10. **Dark mode on a real screen.** The clouds were only seen in pictures drawn on the computer. There they show no steps. Tangerine is the weakest theme in dark mode: its yellow becomes olive and its orange brown, as on its stickers.

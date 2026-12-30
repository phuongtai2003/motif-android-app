# Milestone 7 design: Create

Picked by the developer on 30 December 2026 out of four looks: "four picture tiles". Colors and text styles come from `MaterialTheme`. `~` marks a first guess.

## Feel

- One screen from the first word to the finished design. Nothing opens above it.
- Four tiles fill with pictures of what Motif understood. They are the "chips" of the plan.
- What Motif didn't find stays open, and the tastes fill it.

## Styles

| Use | Token |
|---|---|
| Ground | `ColorClouds`, with the title in a `TitleBadge` |
| Text box and panel | `surfaceContainerLowest`, 28 dp corners |
| Tile and chooser | 24 dp corners, 10 dp between tiles |
| Type | `tertiaryContainer` |
| Theme | `surfaceContainerHighest` |
| Style | `secondaryContainer` |
| Colors | `primaryContainer` |
| Open or empty tile | Dashed outline of 2 dp in `outlineVariant`, gray sticker of 64 dp |
| Type that Motif can't make yet | `errorContainer`, sticker with `dashboard` |
| Tiles that can't be used | 45% opacity |
| Label, value | `labelMedium`, `titleMediumEmphasized` in whole words like `CellTitle` |
| "Make it", "Make it again", "Retry", "Open AI models" | `Button` |
| "Cancel", "Make a card", "Make a button" | `FilledTonalButton` |

## Screen

```
+------------------------------+
| Create                       |   scrolls
| +--------------------------+ |
| | A simple weather card    | |
| | for a rainy morning      | |
| | 41/300         [Make it] | |
| +--------------------------+ |
| What Motif found in your words
| +-----------+ +-----------+  |
| | Type    v | | Theme   v |  |
| |  picture  | |  picture  |  |
| | Card      | | Weather   |  |
| +-----------+ +-----------+  |
| | Style   v | | Colors  v |  |
| |  picture  | |  picture  |  |
| | Minimal   | | Any colors|  |
| +-----------+ +-----------+  |
| +--------------------------+ |
| | finished design       x  | |   scrolls
| +--------------------------+ |
| +--------------------------+ |
| | panel                    | |   stays
| +--------------------------+ |
+------------------------------+
|   Feed    (Create)  Library  |
+------------------------------+
```

- **Bar and rail:** Create is in the middle, with the icon `draw`.
- **Text box:** typing stops at 300 characters, and a longer paste is cut. "Make it" is off without text.
- **Pictures:** Type is a small drawn card or button. Theme is its icon sticker. Style is `sampler_01` in that style, with the first palette of the picked tone. Colors are the three palettes of the tone. Several styles: the first is drawn, all are named.

- **Panel:** fixed at the bottom, only for steps, failures and no model, because those must be in sight.
- **Banner of a finished design:** the last thing that scrolls, so it never covers a tile. Small design (80 dp wide), name, "Saved in Library", "Make it again", and a close button. The developer picked this on 30 December 2026.
- **One button to make a design at a time.** It is in the text box, except while a failure or a finished design offers its own. "Make it again" moves from the banner into the text box when the banner is dismissed, a chooser is open, a tile was changed or the keyboard is open.

| State | Text box | Tiles | Panel or banner |
|---|---|---|---|
| Start | Empty | Empty | None. "Try one" with three examples scrolls below the tiles, only while the text box is empty. A tap only fills it |
| Typing, keyboard open | "Make it" | One row of four small ones | None |
| Reading | Can't be changed, no counter | `MotifLoadingIndicator` in each | Step, busy bar, "Cancel" |
| Making | The same | Found ones filled, can't be tapped | Step, busy bar, "Cancel" |
| Done | Can be changed | Can be tapped | Banner. Dismissed: none, and "Make it again" in the text box |
| Text changed after reading | "Make it" | 45%, can't be tapped | None. The same text again brings both back |
| Canceled while reading | "Make it" | Empty | None |
| Canceled while making | "Make it" | Can be tapped | None |
| Failure | Can be changed | As far as they were found | Title, text, button |
| No model | "Make it" off | Empty, 45% | "Create needs a model" |

- **Done:** Detail opens by itself, and this state shows after Back. A tap on the small design opens it again. "Saved in Library" goes when it is no longer saved, and the banner goes when the design is gone.
- **"Make it again"** makes another design from the same text and tiles.
- **"Retry"** repeats the step that failed.

## Changing a tile

A tap opens a chooser in place of the four tiles and their label, in the color of its tile, with a title and a close button. Only tiles that can be tapped have an arrow, so never the four small ones beside the keyboard. Back closes it too. There is no panel then, and the text box has the button.

| Tile | Choices | Columns | Picks |
|---|---|---|---|
| Type | Types that have a template, today card and button | 2 | 1 |
| Theme | 12 icon stickers | 3 | 1 |
| Style | 7 small samplers | 3 | 1 to 3, "Pick up to 3" |
| Colors | 7 tones with three palettes each | 2 | 1 |

- Each choice is a `PickCard` as in the design of Milestone 6, on `surfaceContainerLowest`. The last one is "From my tastes" with a gray bookmark sticker, which sets the tile back to open.
- One pick closes the chooser. Style stays until it is closed, and at three the others are off.
- A change starts nothing by itself. The next design follows the tiles, also where the words say something else.
- A quick second tap on a tile picks nothing in its chooser.

## Other sizes

- **From 720 dp of its own width, or from 480 dp if it is under 480 dp high:** two halves, 24 dp between them, at most 1000 dp together. Title, text box, panel and examples on the left, label and tiles or chooser on the right. Panel and banner follow the text box, and in a low window the panel stays at the bottom.
- **Below that:** one column, at most 600 dp wide.
- **Two panes:** Create is the left pane, and Detail opens on the right. Until then the right pane says "Your design appears here".
- **Tiles** share the free height, 148 to 188 dp each, and grow with large text.
- **Keyboard open:** never a panel or a banner. A tap beside the text box closes the keyboard. Under 480 dp high also no tiles, only the text box with its button.
- **200% font size:** choosers with 3 columns have 2. The panel stays in sight.

## Text

| Where | Text |
|---|---|
| Placeholder | Describe a card or a button |
| Above the tiles, before and after reading | What Motif finds in your words / What Motif found in your words |
| Tiles | Type, Theme, Style, Colors |
| Open tiles, after reading | Any type, Any theme, Any style, Any colors |
| Examples | Try one: "A music player for late nights", "A bold button for a game", "A soft card about my plants" |
| Reading | Reading your request. The first one takes longer. |
| Making | Making your design |

The panel:

| When | Title | Text | Button |
|---|---|---|---|
| No model, `MODEL_MISSING` | Create needs a model | Download one over Wi-Fi. After that, Create works offline. | Open AI models |
| `NoTemplate` | Motif can't make a chart yet | Cards and buttons work today. | Make a card, Make a button |
| `TIMED_OUT` | That took too long | The model stopped after a minute. Your text is still here. | Retry |
| `OUT_OF_MEMORY` | Not enough free memory | Close other apps and try again. | Retry |
| `NO_SPACE` | Not enough space | Free up some space and try again. | Retry |
| `ENGINE_HUNG` | The model doesn't stop | Close Motif and open it again. | None |
| `INVALID_OUTPUT` | That didn't work out | Motif couldn't use the model's answer. Try again, or say it in other words. | Retry |
| `UNKNOWN` | Something went wrong | Your text is still here. | Retry |
| `NotStored` | Couldn't save the design | Check the free space and try again. | Retry |

- `NoTemplate` has a whole title for each type: an input, a toggle, a navigation bar, a list, a chart, a loader, a date picker, an empty state.
- "Make a card" and "Make a button" change the tile and start at once.

## Motion

Specs come from `MotionScheme.expressive()`. With system animations off everything changes at once.

- After reading, the tiles pop in one after the other, ~80 ms apart.
- A chooser grows out of the corner of its tile and shrinks back into it, by scale and fade. The tiles keep their size meanwhile, and the scroll comes back to where it was.
- A dismissed banner fades and shrinks away.
- The tiles change to one row at once when the keyboard opens. Sliding jumped on iOS.

## Accessibility

- A tile is a button, read as "Colors, Earthy, change". Empty and loading tiles are read as one.
- A chooser is a group of radio buttons, for Style of checkboxes. Its title is a heading and gets the focus. After closing, the focus is back on the tile.
- Steps and failures are announced politely.

## New parts

- **Part 5:** the choosers, the arrows on the tiles, and "Make a card" and "Make a button". Everything else is part 4.
- **From Milestone 6,** which comes first: `PickCard`, `PaletteBlock`, `IconSticker`, `interests` and the 12 theme icons.
- **New icons:** `draw`, `dashboard`, `style`.

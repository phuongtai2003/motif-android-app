# Milestone 6 design

The look is "Sticker pop" of Milestone 2. All colors and text styles come from `MaterialTheme`. `~` marks a first guess. Type bar, footer, palettes and names are built, so the code holds them.

## Feel

- One question on each screen, one line of help, one button. No typing.
- Every option is a picture with its name below. A pick pops in a cookie sticker with a check.
- The sample card stays in its place while the options change.
- Welcome and "Here's your taste" have the clouds. The steps between them are plain.

## Styles

| Use | Token |
|---|---|
| Bottom bar | `surfaceContainerHigh` |
| Option card | `surfaceContainer`, 16 dp corners |
| Picked | Outline of 3 dp in `primary`, check sticker of 24 dp at the top end |
| Off at the maximum | 38% opacity |
| Theme stickers, 48 dp, in turn | Cookie `primaryContainer`, clover `secondaryContainer`, burst `tertiaryContainer` |
| Sample card | 28 dp corners, hairline in `outlineVariant` |
| Dots | Current: cookie of 16 dp. Done: filled circle of 8 dp. To come: outlined circle |
| Main buttons | `Button`. "Skip" on Welcome is a `TextButton`, in "This or that" a `FilledTonalButton` |
| Taste line | Feel `tertiaryContainer`, style `secondaryContainer`, tone `primaryContainer`, themes `surfaceContainerHighest` |
| Titles | `headlineMediumEmphasized` on Welcome and the last step, `titleLargeEmphasized` on the steps |

## Frame of steps 2 to 6

```
+------------------------------+
| (<)       o  @  o  o  o      |   stays
| +--------------------------+ |
| |      the sample card     | |   stays, in Style, Color tone and Feel
| +--------------------------+ |
| Which of these do you like?  |   scrolls from here
| 1 of 3 picked                |
| [ pic ]  [ pic ]  [ pic ]    |
+------------------------------+
| [          Continue        ] |   stays
+------------------------------+
```

- **Sample card:** `DesignFrame` with 360 x 380 dp, 28% of the window high (160 to 240 dp). Default colors before a tone is picked, then the last pick.
- **Counter:** "Pick 1 to 3", "1 of 3 picked", "3 of 3 picked. Tap one to swap it out."
- **From 600 dp wide:** two halves with 24 dp between them, at most 1000 dp together, button at most 600 dp.
- **Under 480 dp high:** no bottom bar. The button is at the end of the upper row.
- **200% font size:** the grid goes from 3 to 2 columns.
- **A pick that can't be stored:** a snackbar, and the mark goes back.

## Screens

1. **Welcome:** title badge, the live music player card in a white card, "Press play. It works.", the texts, "Start" and "Skip". Beside each other from 600 dp wide or under 480 dp high.
2. **Themes:** 12 cards of ~104 x 92 dp with an icon sticker. No sample card. 3 columns, up to 6.
3. **Style:** 7 cards with a small `sampler_01` in the text of the first theme and the same colors. Smallest cell 96 dp.
4. **Color tone:** cards with 3 blocks, one for each palette: ground in `bg`, dot in `accent`, bar in `primary`. 2 columns, smallest card 150 dp. One tap picks the whole tone.
5. **Feel:** the sample card is live, "Press the button in the card." Three `EdgeSafeSlider` with their words above. A burst of 32 dp hops once when the energy slider is let go.
6. **This or that:** two designs side by side, at most 320 dp each, with what differs below: the style, the tone, "Softer corners" and "Sharper corners", "More space" and "Less space". A tap marks one for 300 ms, then the next pair comes. Order: style, tone, feel, style, tone. Corners are asked only when the style's range is at least 8 dp.
7. **Here's your taste:** four pills that can be tapped, then 5 designs that can't. "Looks good" stores the page. Even when that fails, onboarding ends and Feed shows the error.
   - Feel: "Calm" or "energetic", "soft" or "sharp", "airy" or "compact", for sliders below 0.35 or above 0.65, otherwise "Balanced".
   - Then styles, tones, and "for" with the themes.
   - A step opened from here has "Done" in place of "Continue".

## Settings > Tastes

The first row of Settings: "Tastes", "Themes, styles, colors and feel".

```
| Tastes                       |
| After a change, Feed starts  |
| again with new designs.      |
| Designs you didn't save      |
| leave it.                    |
| Themes        Music, Travel  |
| Styles        Glassmorphism  |
| Color tones   Earthy, Warm   |
| Feel          Calm and soft  |
| [     Fill Feed again      ] |   tonal, "New designs, same tastes"
| (       Start over         ) |   outlined
|  Reset everything I've       |   red text
|  taught Motif                |
```

- Without picks the rows say "Nothing picked yet", and Feel says "Balanced".
- The four screens are the steps under a `SettingsTopBar`, without dots and bottom bar. A tap on the last pick changes nothing, and the counter says "Keep at least one."

| Dialog | Text | Buttons |
|---|---|---|
| Fill Feed again? | You get 20 new designs. Designs you didn't save leave Feed, and you can't get them back. Your tastes stay as they are. | Cancel, Fill again |
| Start over? | You pick your themes, styles, colors and feel again. What Motif learned from your saves stays. Then Feed starts again, and designs you didn't save leave it. | Cancel, Start over |
| Reset everything I've taught Motif? | This removes your picks and what Motif learned from your saves and from "Not for me". Saved designs and collections stay. Feed starts again, and designs you didn't save leave it. | Cancel, Reset (red) |

- After "Fill again" the app shows Feed at once. The old designs stay until the new page is stored.
- "Start over" has four dots and ends on "Tastes". "Reset" stays on "Tastes".

## "Not for me"

The third entry in the menu of an unsaved design in Feed. Snackbar "Hidden from Feed" with "Undo" for 10 seconds, in the left pane when there are two.

## Failures

| When | Text |
|---|---|
| A pick | Couldn't save your choice. Try again. |
| Reset | Couldn't reset. Try again. |
| The wish for a fresh Feed | Couldn't fill Feed again. Try again. |
| The new page, shown in Feed | Couldn't fill Feed again. Your designs are still here. |
| "Not for me" | Couldn't hide this design |

## Motion

Specs come from `MotionScheme.expressive()`. With system animations off everything changes at once.

- A step changes with a fade and a slide of 48 dp.
- A check grows fast, and an outline fades in fast.
- The energy sticker shrinks to 80% and back with the press of the card.
- "Not for me" fades the cell out, and the others close the gap.

## Accessibility

- An option is a checkbox with its name, at least 96 x 48 dp. A card of a pair is a button.
- The dots are read as "Step 2 of 5". The title of a step is a heading and gets the focus.
- A slider reads five values, from "Calm" to "Energetic".
- A taste pill is 36 dp high with 48 dp to the touch.

## New parts

- `:core:designsystem`: `PickCard`, moved `EdgeSafeSlider`, `IconSticker` and the sizing of `CellTitle`. Icons: `music_note`, `travel`, `restaurant`, `fitness_center`, `savings`, `partly_cloudy_day`, `eco`, `sports_esports`, `menu_book`, `rocket_launch`, `checkroom`, `event_note`, `interests` (Tastes), `tune` (Feel).
- Onboarding: `StepDots`, `PaletteBlock`, `TasteLine`.

## To see when it is built

- Whether Compose follows "Reduce Motion" on iOS.
- How "Style" scrolls on the vivo, with seven small designs and the sample card.

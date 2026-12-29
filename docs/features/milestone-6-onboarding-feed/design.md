# Milestone 6 design: onboarding, tastes and the paged Feed

Source: the criteria and decisions of `requirements.md`, sections 4.1 to 4.3 and 6.8 of `docs/motif.md`, and the screens and baseline pictures of today. There is no Figma file and no mockup. The look is the one of Milestone 2 (`docs/features/milestone-2-app-look/design.md`, direction "Sticker pop"). Sizes that are a first guess are marked `~`. The developer looked at the drawn palettes on 29 December 2026 and decided the look of the themes, the type bar and the dark palettes, and added "Fill Feed again" and the pictures of the theme texts (decisions 14 to 18 of `requirements.md`). The planner of this design made the other choices.

## Feel

The rules of Milestones 2 and 4 hold. What they mean here:

| Mood | The rule it leads to |
|---|---|
| Quick | One question on each screen, one line of help, one button at the bottom. No typing. The smallest way through is exactly 10 taps |
| Visual | Every option is a picture: an icon sticker, a small design or real colors. The name is always below it |
| Colorful | The stickers of the themes take turns with the three accent roles. Welcome and "Here's your taste" have the clouds, the steps between them are plain, so the designs stand out |
| A little cartoon-like | A pick gets a cookie sticker with a check that pops in. The dot of the current step is a small cookie. No mascot and no confetti |
| Native | Stock buttons, sliders, chips, dialogs and snackbars. System Back goes one step back |
| The design stays the hero | The sample card stays in its place while the options change. No accent color lies on it |
| Honest | A line in Settings says that a change starts Feed again. The footer says what went wrong and offers "Retry" |

## Styles

Every color comes from `MaterialTheme.colorScheme`, every text style from `MaterialTheme.typography`. Only a drawn design and the color blocks of the step "Color tone" use the colors of a palette.

| Use | Theme token |
|---|---|
| Background of Welcome and "Here's your taste" | `background` with `ColorClouds`, as Feed |
| Background of steps 2 to 6 and of the screens in Settings | `background` |
| Bottom bar of the steps | `surfaceContainerHigh`, as "Choose a model" |
| Option card | `surfaceContainer`, `shapes.large` (16 dp) |
| Option card, picked | The same color, with an outline of 3 dp in `primary` and a check sticker: cookie, `primary` with `onPrimary`, 24 dp, at the top end |
| Option card that can't be picked at the maximum | The same card, its content at 38% opacity, as a disabled part of Material |
| Stickers of the themes | In turn: cookie in `primaryContainer`, clover in `secondaryContainer`, burst in `tertiaryContainer`, 48 dp |
| Sample card | On its own background, corners `shapes.extraLarge` (28 dp), hairline in `outlineVariant`, as the stage of Detail |
| Dot of the current step | Cookie, `primary`, 16 dp |
| Dot of a step that is done, of one that comes | Circle of 8 dp: filled with `primary`, or only an outline in `outline` |
| "Continue", "Start", "Looks good", "Done", "Quick mix", "Retry" | `Button`: `primary` with `onPrimary` |
| "Skip" on Welcome | `TextButton`: `primary` |
| "Skip" in "This or that" | `FilledTonalButton`, as "Not now" |
| Parts of the taste line | Feel `tertiaryContainer`, style `secondaryContainer`, color tone `primaryContainer`, themes `surfaceContainerHighest`, each with its on-color, `shapes.small` (8 dp) |
| Type chips | The stock colors of `FilterChip`, as the tag chips of Library |
| "Fill Feed again", "Start over", "Reset everything I've taught Motif" | `FilledTonalButton`, `OutlinedButton`, `TextButton` in `error` |

| Use | Text style |
|---|---|
| Title of Welcome and of "Here's your taste" | `headlineMediumEmphasized`, rounded |
| Title of steps 2 to 6 | `titleLargeEmphasized`, rounded. It fits on one line at 360 dp |
| Name of an option | `labelLarge`. It gets smaller before a word breaks, as `CellTitle` |
| Line of help, counter, text of the footer | `bodyMedium`, in `onSurfaceVariant` |
| Part of the taste line | `titleMediumEmphasized`, rounded |

## The frame of the steps

Phone, portrait. This is the frame of steps 2 to 6. Drawn is "Style", at 360 x 740 dp.

```
+------------------------------+
| (<)       o  @  o  o  o      |   Back, 5 dots, 64 dp
| +--------------------------+ |
| |      the sample card     | |   stays in its place
| |      full width, ~207 dp | |
| +--------------------------+ |
| Which of these do you like?  |   from here on it scrolls
| 1 of 3 picked                |
| +-------+ +-------+ +------+ |
| |[ pic ]| |[ pic ]| |[pic ]| |
| |Glass..| |Minimal| |Brut..| |
| +-------+ +-------+ +------+ |
| +-------+ +-------+ +------+ |
+------------------------------+
| [          Continue        ] |   72 dp
+------------------------------+
```

- **Order:** Back and dots, the sample card, then the title, the counter and the options. The upper row, the sample card and the bottom bar stay. The rest scrolls. So a large font never pushes the sample card or "Continue" away.
- **The sample card** is there in Style, Color tone and Feel, and does not move between them. It is `DesignFrame` with a space of 360 x 380 dp and the normal font size, so the design's background fills the whole width. Its height is 28% of the window, at least 160 and at most 240 dp.
- **Before a tone is picked** the sample card and the style cards have the default colors of `sampler_01`, which belong to no tone. Before a style is picked they have its default values. After that they show the style and the tone that were picked last, with the first palette of the tone and the values of the sliders.
- **Dots:** five, for steps 2 to 6. A step that is done, the current one and one that comes differ in shape, not only in color. A screen reader reads them as one element: "Step 2 of 5". They take no tap.
- **Back:** `BackButton`, and Back of the phone does the same. It keeps the picks. On "Themes" it shows Welcome.
- **"Continue"** is off below 1 pick, as a stock disabled button. In "Feel" it is always on.
- **The counter** below the title: "Pick 1 to 3", then "1 of 3 picked", at the maximum "3 of 3 picked. Tap one to swap it out." It is read aloud when it changes.
- **Maximum:** the options that are not picked are off and pale. The picked ones stay as they are.
- **A pick that can't be stored:** a snackbar above the bar says "Couldn't save your choice. Try again.", and the mark goes back.
- **Loading:** none. The app waits for the stored step before its first frame, as it does for the theme.
- **Dark mode:** the same tokens. The sample card keeps its own colors, so a light design stays light.
- **200% font size:** the title takes two lines, the option grid goes from 3 to 2 columns, the bar grows.
- **Covers:** AC-2 to AC-5, AC-10, AC-11, AC-35.

From 600 dp wide:

```
+----------------------------------------------------------+
| (<)                 o  @  o  o  o                        |
| +-------------------------+  Which of these do you like? |
| |                         |  1 of 3 picked               |
| |     the sample card     |  +-------+ +-------+ +-----+ |
| |                         |  |[ pic ]| |[ pic ]| |[pic]| |
| |                         |  +-------+ +-------+ +-----+ |
| +-------------------------+  (scrolls)                   |
+----------------------------------------------------------+
|                 [        Continue        ]               |
+----------------------------------------------------------+
```

- Two halves with 24 dp between them, together at most 1000 dp wide and in the middle. The sample card is as high as the space, at most 480 dp. The button is at most 600 dp wide, as on "Choose a model".

Phone in landscape, and every window under 480 dp high:

```
+----------------------------------------------------------+
| (<)            o  @  o  o  o               [ Continue ]  |
| +-------------------------+  Which of these do you like? |
| |     the sample card     |  1 of 3 picked               |
| |                         |  +-------+ +-------+ +-----+ |
| +-------------------------+  |[ pic ]| |[ pic ]| |[pic]| |
+----------------------------------------------------------+
```

- There is no bottom bar. The button sits at the end of the upper row, because a bar would leave ~230 dp for the content at 412 dp. The same holds for "Skip", "Looks good" and "Done".

## Screens

### 1. Welcome

```
+------------------------------+
| [ Motif ]                    |   title badge, tilted, on the clouds
| +--------------------------+ |
| | +----------------------+ | |
| | |                      | | |   the music player card, live:
| | |    music player      | | |   its play button can be pressed
| | |                (>)   | | |
| | +----------------------+ | |
| | Press play. It works.    | |
| +--------------------------+ |
| Designs that match your taste|
| Your choices stay on this    |
| phone. No account needed.    |
| [           Start          ] |
|             Skip             |
+------------------------------+
```

- **Components:** `ColorClouds`, `TitleBadge`, a `Card` in `surfaceContainerLowest` as a cell of Feed, `DesignFrame` with `music_card_03` in its default values, `Button`, `TextButton`.
- **Sizes:** the preview is 4:5 and takes the height that is left, at least 200 dp. The texts and the buttons are always visible at normal font size. At 200% everything above the two buttons scrolls.
- **From 600 dp wide or under 480 dp high:** the card on the left, texts and buttons on the right.
- **An existing install** sees the same screen, with no word about the update.
- **Back** leaves the app.
- **Covers:** AC-1.

### 2. Themes

```
| What are you into?           |
| 2 of 5 picked                |
| +========+ +-------+ +------+ |
| |  (#)  v| |  (#)  | | (#)  | |   sticker with icon, name below
| | Music  | | Travel| | Food | |
| +========+ +-------+ +------+ |
| | Fitness| | Money | |Weath.| |
| | Nature | | Games | |Books | |
| | Space  | |Fashion| | Plan.| |
```

- **Components:** `PickCard`: new. `IconSticker`, moved from Settings. 12 new icons.
- **Cards with an icon,** not plain chips (decision 14 of `requirements.md`).
- **No sample card,** as in the brief. All 12 cards are ~104 x 92 dp and fit without scrolling from 360 x 640 dp on.
- **Columns:** 3 on a phone, 2 at 200% font size, up to 6 in a wide window. The content is at most 1000 dp wide.
- **Order:** as in the brief: Music, Travel, Food, Fitness, Money, Weather, Nature, Games, Books, Space, Fashion, Planning.
- **Covers:** AC-2, AC-11.

### 3. Style

- **Components:** `PickCard` with a `DesignPreview` of `sampler_01` and the name. The frame above shows it.
- **Seven cards, one design:** all have the text of the first picked theme and the same colors, so only the style differs. Each style is drawn in the middle of its ranges.
- **On a small phone:** three columns of ~104 dp, in three rows. At 360 x 740 dp a bit less than two rows show, and the cut row tells that there is more. The sample card shows the pick large, so the cards only need to give an impression.
- **Columns:** `AtLeastColumns` with a smallest cell of 96 dp times the font scale. This gives 3, and 2 at 200%.
- **Covers:** AC-2, AC-4, AC-11.

### 4. Color tone

```
| Pick your colors             |
| 1 of 3 picked                |
| +============+ +------------+ |
| |[##][##][##]v| [##][##][##]| |   3 blocks, one for each palette
| | Warm       | | Cool       | |
| +============+ +------------+ |
| | Earthy     | | Pastel     | |
| | Neon       | | Mono       | |
| | Midnight   |                |
```

One block, ~42 x 56 dp:

```
+--------+
|   ()   |   dot in "accent"
|        |   ground in "bg"
| [====] |   bar in "primary"
+--------+
```

- **Components:** `PickCard` with three `PaletteBlock`: new. A block shows a palette the way a design uses it: a lot of ground, one bar, one dot. It has corners of 8 dp and a hairline in `outlineVariant`, so that a block in the color of the card still shows.
- **One tap picks the whole tone** with its three palettes. A single palette can't be picked.
- **Columns:** 2 on a phone and at 200%, 3 or 4 in a wide window. The smallest card is 150 dp.
- **A screen reader** reads the name of the tone only.
- **Covers:** AC-2, AC-4, AC-11, AC-40.

### 5. Feel

```
| +--------------------------+ |
| |   the sample card, live  | |
| +--------------------------+ |
| How should it feel?          |
| Press the button in the card.|
| Calm      (#)      Energetic |   sticker that hops
| =========|------------------ |
| Soft                  Sharp  |
| =========|------------------ |
| Airy                Compact  |
| =========|------------------ |
```

- **Components:** `EdgeSafeSlider`, moved from Detail, so that a drag from the end of a slider does not go back. The two words stand above the ends of the track. At 200% they shrink before they touch.
- **The sample card is live here.** In "Style" and "Color tone" it takes no touch and is hidden from screen readers.
- **Calm to Energetic can't be seen in a card that stands still:** it only changes the press. So a small burst in `tertiaryContainer`, 32 dp, sits between the two words. When the finger leaves the slider, it hops once with the press of the card: slow and smooth, short and smooth, or springy. The next press in the card has the same motion.
- **Start:** all three in the middle. A slider moves without steps.
- **Covers:** AC-4, AC-7, AC-11.

### 6. This or that

```
+------------------------------+
| (<)       *  *  *  *  @      |
| Which one do you prefer?     |
| 2 of 5                       |
| +------------+ +------------+|
| |            | |            ||
| |  design A  | |  design B  ||   4:5, side by side
| |            | |            ||
| +------------+ +------------+|
| | Minimal    | | Retro      ||   what is different
| +------------+ +------------+|
|                              |
+------------------------------+
| [           Skip           ] |
+------------------------------+
```

- **Components:** two `PickCard` with a `DesignPreview`. The pair is always side by side, in the middle of the free height, each card at most 320 dp wide. In landscape the height decides.
- **The name below each design says what differs:** the style, the tone, "Softer corners" and "Sharper corners", or "More space" and "Less space".
- **A tap** marks the design with outline and check for 300 ms. Then the next pair comes. A second tap in this time does nothing. After the fifth pair the last step follows by itself.
- **Order of the pairs:** style, tone, feel, style, tone. The first style pair holds a style that was not picked. The templates take turns.
- **The feel pair** is about corners or space, never about energy, because two standing designs would look the same. It shows both ends of the range of the style. Corners are only asked when that range is at least 8 dp wide, so not for "brutalist" and "editorial". Otherwise the pair is about space.
- **"Skip"** goes to the last step. The answers so far count.
- **Covers:** AC-6, AC-7, AC-11.

### 7. Here's your taste

```
+------------------------------+
| (<)                          |   on the clouds, no dots
| Here's your taste            |
| [Calm] [glassy and minimal]  |   each part can be tapped
| [earthy] [for music and      |
|  travel]                     |
| Tap a part to change it.     |
| +------------+ +------------+|
| |   design   | |   design   ||
| | Mossy Tempo| | Clay Voyage||
| +------------+ +------------+|
| |   design   | |   design   ||
| +------------+ +------------+|
| |   design   |               |
+------------------------------+
| [        Looks good        ] |
+------------------------------+
```

- **Components:** `TasteLine`: new, clickable pills in a `FlowRow`. The designs are cards as in Feed with `AtLeastColumns`, with their name, without a save button. They are not stored yet, so a tap does nothing and they have no menu.
- **The line:** four parts, in this order:
  1. Feel. "Calm" or "energetic", "soft" or "sharp", "airy" or "compact", for each slider that is below 0.35 or above 0.65. With all three between them: "Balanced".
  2. Style: glassy, minimal, brutalist, playful, editorial, retro, futuristic.
  3. Color tone: warm, cool, earthy, pastel, neon, mono, midnight.
  4. "for" and the themes.

  Two or more words are joined as "warm, cool and neon". The first part starts with a capital letter.
- **Longest case:** "Energetic, sharp and compact", "glassy, brutalist and futuristic", "earthy, pastel and midnight", "for fitness, weather, fashion, planning and travel". Each part wraps inside its pill. The whole page scrolls.
- **A tap on a part** opens its step with the picks. That step has "Done" in place of "Continue", and both "Done" and Back come back here with 5 new designs.
- **"Looks good"** stores 20 designs. The button is off at once. When it takes longer than 300 ms, `MotifLoadingIndicator` takes the place of the words. When it can't be written, onboarding still ends, and Feed shows the error with "Retry" (AC-26).
- **Back** shows "This or that" with a new round.
- **Covers:** AC-8, AC-9.

### Settings: the row and "Tastes"

```
+------------------------------+
| (<)  Settings                |
| | (#) Tastes               | |   new, the first row
| |     Themes, styles, colors| |
| |     and feel             | |
| | (#) Appearance           | |
| | (#) AI models            | |
+------------------------------+

+------------------------------+
| (<)  Tastes                  |
| After a change, Feed starts  |
| again with new designs.      |
| Designs you didn't save      |
| leave it.                    |
| | (#) Themes               | |
| |     Music, Travel        | |   the picks of now
| | (#) Styles               | |
| |     Glassmorphism        | |
| | (#) Color tones          | |
| |     Earthy, Warm         | |
| | (#) Feel                 | |
| |     Calm and soft        | |
|                              |
| [      Fill Feed again     ] |   mild: tonal
| New designs, same tastes     |
|                              |
| (       Start over         ) |   outlined
|  Reset everything I've       |   strong: red text
|  taught Motif                |
+------------------------------+
```

- **Components:** `SettingsTopBar`, the rows of Settings, at most 600 dp wide. Stickers: Tastes cookie in primary with the new icon `Tastes`. In the overview: Themes cookie in primary, Styles clover in secondary, Color tones burst in tertiary, Feel cookie in primary. Icons `Tastes`, `Feed`, `Palette` and `Feel`.
- **After "Skip" or a reset:** each of the first three rows says "Nothing picked yet", Feel says "Balanced".
- **Three actions, from mild to strong:** "Fill Feed again" is a `FilledTonalButton` right below the rows, with one line that says what it keeps. After a gap of 24 dp follow "Start over" and, last, "Reset everything I've taught Motif" in `error`. Only the strongest one is red. Each asks before it does something.
- **At 200% font size and in landscape** the page scrolls, and the actions are its end.
- **Covers:** AC-12, AC-13, AC-14, AC-42.

### Settings: the four screens

- The content of the steps "Themes", "Style", "Color tone" and "Feel" under a `SettingsTopBar` with the name of the row. No dots and no bottom bar. The sample card, the counter, the columns and the layout for each window are the same composables.
- **Stored at once.** A failure shows "Couldn't save your choice. Try again.", as in Appearance.
- **The last pick:** a tap on it changes nothing. The counter then says "Keep at least one.", and a screen reader reads it.
- **Nothing picked yet:** the counter says "Pick 1 to 3". Leaving without a pick is fine.
- **Covers:** AC-12.

### Settings: "Fill Feed again", "Start over" and "Reset"

| Dialog | Title | Text | Buttons |
|---|---|---|---|
| Fill Feed again | Fill Feed again? | You get 20 new designs. Designs you didn't save leave Feed, and you can't get them back. Your tastes stay as they are. | Cancel, Fill again |
| Start over | Start over? | You pick your themes, styles, colors and feel again. What Motif learned from your saves stays. Then Feed starts again, and designs you didn't save leave it. | Cancel, Start over |
| Reset | Reset everything I've taught Motif? | This removes your picks and what Motif learned from your saves and from "Not for me". Saved designs and collections stay. Feed starts again, and designs you didn't save leave it. | Cancel, Reset |

- **Components:** `AlertDialog` with two `TextButton`, as the dialogs of Library. "Reset" is in `error`, the other two are in `primary`.
- **After "Fill again"** the app shows Feed at once, on "All" and at its top. The old designs stay visible until the new page is stored, and then all of them change at once. There is no message, because the new designs are the answer. "Tastes" and "Settings" are closed, so Back on Feed does what it always does.
- **When the new page can't be written:** Feed shows the old designs, and a snackbar says "Couldn't fill Feed again. Your designs are still here." The footer has the error and "Retry", which tries the whole fresh start again. The snackbar is there because the footer is far below the top.
- **When the wish itself can't be stored:** the app stays on "Tastes", and a snackbar says "Couldn't fill Feed again. Try again."
- **"Start over"** runs steps 2 to 5 in the frame of onboarding, with four dots. The last button is "Done" and shows "Tastes" again. Back on the first step also shows "Tastes", with the old picks.
- **After "Reset"** the dialog closes and the rows show "Nothing picked yet" and "Balanced".
- **A failure:** a snackbar says "Couldn't save your choice. Try again." or "Couldn't reset. Try again."
- **Covers:** AC-13, AC-14, AC-42.

### Feed: type bar and footer

```
+------------------------------+
| [ Feed ]                 (g) |
| (v All) ( Cards ) ( Buttons )|   stays while the grid scrolls
| +------------+ +------------+|
| |   design   | |   design   ||
| | Amber Q.(s)| | Inky T. (s)||
| +------------+ +------------+|
|            ...               |
|      [ (x) Quick mix ]       |   footer over all columns
|      Adds 20 new designs     |
+------------------------------+
|   *Feed*         Library     |
+------------------------------+
```

- **Type bar:** `ChoiceChips`: new, the tag chips of Library moved to `:core:designsystem`, now used by both. One row that scrolls sideways, 48 dp high. The chosen chip has a check. It belongs to the top bar and stays while the grid scrolls (decision 15 of `requirements.md`): it stays below the bar when the title collapses, has no color of its own, and the cells end at its lower edge.
- **Two panes:** it is as wide as the left pane.
- **Another type:** the grid starts at its top. The title bar stays as it is.
- **Loading:** the bar, the chips and the clouds. After 300 ms `MotifLoadingIndicator` in the middle, for example while the first page of a type is made.
- **Longest name of a cell:** two words of 8 letters, such as "Electric Passport". At 360 dp they take two lines, at 200% the title gets smaller, as today.

The footer. It keeps one height, ~112 dp, in all its states, so nothing jumps:

| State | Button | Line below |
|---|---|---|
| Ready | "Quick mix" with the shuffle icon | Adds 20 new designs |
| Working | Off at once. After 300 ms `MotifLoadingIndicator` in place of the icon | Mixing 20 designs |
| Error | "Retry" | Couldn't add designs. Check the free space on this phone. |
| Error with an empty grid | The ghost sticker in the middle, the same line and "Retry". The chips stay | |

- **After a tap** the new designs come in below the last one, where the footer was. The footer moves down behind them. A screen reader reads "20 designs added".
- **Gone:** "No designs yet". Feed is never empty without an error.
- **Covers:** AC-20, AC-21, AC-23, AC-25, AC-26.

### Feed: "Not for me"

```
| Save               |
| Add to collection  |
| Not for me         |   only in Feed, only when not saved
```

- **Snackbar:** "Hidden from Feed" with "Undo", for 10 seconds, or longer when the accessibility settings of the phone ask for it. A second "Not for me" replaces the first snackbar.
- **A failure:** "Couldn't hide this design", with no action. The design stays.
- **Two panes:** the snackbar is in the left pane.
- **Covers:** AC-27.

## Interactions

"Spatial" and "effects" are the specs of the theme's `MotionScheme.expressive()`. They are springs and have no fixed time, so only the fixed times are named.

| User action | What happens | Animation |
|---|---|---|
| "Continue" or Back | The title and the options change. The upper row, the bar and the sample card stay | The old content fades out, the new one fades in and slides 48 dp, from the end on "Continue" and from the start on Back. Default effects and default spatial |
| A step is done | The dot of the current step moves on | The circle turns into the cookie, fast spatial |
| Pick an option | Outline and check show. The sample card changes at once | The check grows from 0 to its size, fast spatial. The outline fades in, fast effects. The sample card jumps to its new values |
| Take a pick away | Outline and check go | The same in reverse |
| Move a slider | The sample card follows | None. It follows the finger |
| Let go of Calm to Energetic | The sticker hops once | It shrinks to 80% and comes back, with the press animation of the sample card |
| Tap a design of a pair | It is marked, then the next pair comes | The mark as a pick, 300 ms, then the change of a step |
| Tap "Quick mix" | New designs at the end | They are there at once, without a fade. Nothing above them moves |
| Tap a type | The grid shows that type | None |
| "Not for me" | The cell goes, the others close the gap | The cell fades out with fast effects, the others move with default spatial. "Undo" is the same in reverse |
| Confirm "Fill again" | Feed shows with 20 new designs | The fade between screens of today. The new page fades in, default effects |
| Leave onboarding | "Choose a model" or Feed | The fade between screens of today |

**With system animations off** every change above happens at once. The mark in "This or that" still stays for 300 ms, because it is feedback and not motion. The sticker of "Feel" does not hop. On Android Compose follows the setting by itself. Whether it follows "Reduce Motion" on iOS was not checked, see "Open points".

## Text

| Where | Text |
|---|---|
| Welcome | Motif. Press play. It works. Designs that match your taste. Your choices stay on this phone. No account needed. Start, Skip |
| Titles of the steps | What are you into? Which of these do you like? Pick your colors. How should it feel? Which one do you prefer? Here's your taste |
| Counter | Pick 1 to %s. %s of %s picked. %s of %s picked. Tap one to swap it out. Keep at least one. |
| Themes | Music, Travel, Food, Fitness, Money, Weather, Nature, Games, Books, Space, Fashion, Planning |
| Styles | Glassmorphism, Minimal, Brutalist, Playful, Editorial, Retro, Futuristic |
| Color tones | Warm, Cool, Earthy, Pastel, Neon, Mono, Midnight |
| Feel | Press the button in the card. Calm, Energetic, Soft, Sharp, Airy, Compact |
| This or that | %s of 5. Softer corners, Sharper corners, More space, Less space. Skip |
| Here's your taste | Tap a part to change it. Balanced. for %s. Looks good |
| Buttons of the steps | Continue, Done |
| Settings | Tastes. Themes, styles, colors and feel |
| Tastes | After a change, Feed starts again with new designs. Designs you didn't save leave it. Themes, Styles, Color tones, Feel. Nothing picked yet. Fill Feed again. New designs, same tastes. Start over. Reset everything I've taught Motif |
| Dialogs of Tastes | See the table above |
| Failures | Couldn't save your choice. Try again. Couldn't reset. Try again. Couldn't fill Feed again. Try again. In Feed: Couldn't fill Feed again. Your designs are still here. |
| Type bar | All, Cards, Buttons |
| Footer | Quick mix. Adds 20 new designs. Mixing 20 designs. Couldn't add designs. Check the free space on this phone. Retry |
| Feed that can't be read | Couldn't load your designs. Retry |
| Not for me | Not for me. Hidden from Feed. Undo. Couldn't hide this design |
| Only for a screen reader | Step %s of %s. Sample card. 20 designs added. Calm to Energetic, Soft to Sharp, Airy to Compact. Hidden designs have no text |

A title and a button have no full stop on the screen. The numbers go through `withPhoneDigits()`.

## Accessibility

- An option card is a checkbox with its name and its state. In "This or that" a card is a button, read as "Minimal, card" or "Minimal, button".
- An option is at least 96 x 48 dp. A pill of the taste line is 36 dp to the eye and 48 dp to the touch, and the lines are far enough apart that two touch areas don't overlap.
- A pick has a second sign: the outline and the check. A step has one: the shape of its dot. A type has the check of its chip.
- A slider reads both words and one of five values: "Calm", "rather calm", "in the middle", "rather energetic", "Energetic". The same holds for the other two.
- The title of a step is a heading, and the focus of a screen reader goes to it when the step changes.
- Contrast, calculated for the four own themes in light and dark mode: "Skip" in `primary` on the clouds has at least 4.98 to 1 on the background and the three container colors. The outline of a pick has at least 5.55 to 1 on `surfaceContainer`, the dot of a coming step at least 4.27 to 1 on `background`. `ColorCloudsTest` gets `primary` as a third text color, because it reads the mixed spots too.
- At 200% font size the texts scroll, the designs keep their own font size, and no button leaves the window.

## The palettes

Each tone keeps its palette of today and gets two more. Warm, cool, earthy and mono have one dark palette each (decision 16 of `requirements.md`). Pastel has only light ones, neon and midnight only dark ones. The names are for this document only and are not in `presets.json`.

| Tone | Name | `bg` | `surface` | `primary` | `accent` | `text` | Lowest contrast |
|---|---|---|---|---|---|---|---|
| warm | today | `#FFF4EC` | `#FFFFFF` | `#C8452B` | `#F2A541` | `#2B1712` | 15.84 |
| warm | Peach | `#FFD8C2` | `#FFF7F0` | `#C2410C` | `#E8587A` | `#3A150A` | 12.46 |
| warm | Ember, dark | `#3B1613` | `#5A2620` | `#FF8A4C` | `#D93A3A` | `#FFEFE2` | 10.79 |
| cool | today | `#EAF2F8` | `#FFFFFF` | `#1F6FB2` | `#3BB7B0` | `#10222F` | 14.52 |
| cool | Mint ice | `#D6F1EC` | `#FFFFFF` | `#0B7A75` | `#5B7FF0` | `#0C2B2A` | 12.82 |
| cool | Deep sea, dark | `#0E4467` | `#195A83` | `#6FD0F5` | `#6C63E0` | `#EFF9FF` | 6.94 |
| earthy | today | `#EFE8DC` | `#FBF7EF` | `#6B7A3A` | `#B5653A` | `#2A2418` | 12.77 |
| earthy | Clay | `#E3CDB6` | `#F7EBDD` | `#96472B` | `#C98A2B` | `#33201A` | 10.25 |
| earthy | Forest, dark | `#2B3526` | `#3E4A37` | `#CDAA62` | `#7F8F48` | `#F3EEDF` | 8.08 |
| pastel | today | `#FBEFF5` | `#FFFFFF` | `#8E7CC3` | `#F7B7C8` | `#33293F` | 12.35 |
| pastel | Mint sorbet | `#DDF5E8` | `#FFFFFF` | `#6DBB9A` | `#FFC9A3` | `#21382E` | 11.10 |
| pastel | Lemon | `#FFF6CC` | `#FFFFFF` | `#F29BB2` | `#9CD3F0` | `#43332C` | 11.13 |
| neon | today | `#0B0B14` | `#16162A` | `#39FF88` | `#FF3DCB` | `#F5F7FF` | 16.60 |
| neon | Club | `#14061F` | `#280F3D` | `#FF3D9A` | `#2E6BFF` | `#FDF2FF` | 15.76 |
| neon | Acid | `#07151A` | `#0F2A33` | `#F2FF3D` | `#FF6B1A` | `#F2FEFF` | 14.58 |
| mono | today | `#F4F4F4` | `#FFFFFF` | `#1A1A1A` | `#8A8A8A` | `#111111` | 17.32 |
| mono | Blackout, dark | `#141414` | `#282828` | `#F2F2F2` | `#8C8C8C` | `#F5F5F5` | 13.52 |
| mono | Concrete | `#BDBDBD` | `#DCDCDC` | `#333333` | `#6B6B6B` | `#141414` | 10.02 |
| midnight | today | `#14161F` | `#1F2330` | `#8FA3FF` | `#D98BA0` | `#EDEFF7` | 13.64 |
| midnight | Violet night | `#1B1333` | `#2C214D` | `#C7A0FF` | `#C2683A` | `#F3EDFF` | 12.83 |
| midnight | Teal night | `#0A1C24` | `#15303B` | `#5CC9BE` | `#A9762F` | `#E8F6F6` | 12.48 |

- **How it was calculated:** a small script outside the repository repeats `contrastRatio`, `blendColors` and `colorBehindText` of `domain/design`. It takes each of the 21 palettes with each whole percent of `surfaceAlpha` in the range of each of the 7 styles. All are far above 4.5 to 1, so the validator repairs nothing.
- **Text on the main button** has at least 4.75 to 1 in all 14 new palettes.
- **Text over the accent circle:** on glass the circle shines through behind the title. The rule of the project does not look at that. Without any blur, the worst case, the text on `sampler_01` still has at least 4.57 to 1 in the new palettes. For this the accents of the dark ones are deep.
- **Different enough:** each palette has another ground, another main color and another accent than the two beside it. The nearest palette of another tone is always further away than 0.10 in OKLab, as the mean of ground, main color and accent.
- **How it was looked at:** all 21 palettes on the three templates, drawn as web pages in Chrome, once with solid cards and once with glass. It is a copy of the templates and not the app itself, so fonts and blur are not exact. The pictures are `mixed.png` and `glass.png` in `docs/features/milestone-6-onboarding-feed/evidence/design/`, ignored by git.

## Names and theme texts

### The two words of a name (AC-41)

114 words, no word twice, none longer than 8 letters. The first word sounds like a color or a light, the second is a thing.

| Tone | First word |
|---|---|
| warm | Amber, Ember, Copper, Saffron, Sunlit, Toasted |
| cool | Arctic, Breezy, Glacial, Misty, Cobalt, Frosted |
| earthy | Mossy, Clay, Cedar, Rustic, Umber, Autumn |
| pastel | Powder, Petal, Sherbet, Blush, Lilac, Dreamy |
| neon | Electric, Laser, Vivid, Glowing, Blazing, Turbo |
| mono | Inky, Ashen, Slate, Chalk, Graphite, Silver |
| midnight | Velvet, Moonlit, Dusky, Twilight, Shadow, Indigo |

| Theme | Second word |
|---|---|
| music | Chorus, Rhythm, Encore, Ballad, Tempo, Melody |
| travel | Harbor, Passport, Compass, Voyage, Station, Lagoon |
| food | Pepper, Basil, Bakery, Supper, Noodle, Picnic |
| fitness | Sprint, Stride, Marathon, Relay, Warmup, Stamina |
| money | Ledger, Wallet, Budget, Penny, Savings, Vault |
| weather | Drizzle, Thunder, Rainbow, Forecast, Monsoon, Sunrise |
| nature | Meadow, Orchard, Canyon, Fern, Pebble, Willow |
| games | Quest, Arcade, Joystick, Puzzle, Dragon, Trophy |
| books | Chapter, Novel, Preface, Poem, Fable, Margin |
| space | Comet, Orbit, Nebula, Rocket, Saturn, Eclipse |
| fashion | Ribbon, Denim, Runway, Tailor, Collar, Fabric |
| planning | Agenda, Calendar, Notebook, Deadline, Weekday, Errand |

### The voice of the theme texts (AC-39)

A small, concrete moment from daily life, told with a wink. Short sentences. It never praises itself, has no exclamation mark, no brand and no name of a person. The second button is the lazy way out.

| Theme | Title (24) | Body (64) | Action (16) | Label (20) | Secondary (20) |
|---|---|---|---|---|---|
| travel | Pack Light | One bag, a window seat and no plans after Thursday. | Find a train | Book the trip | Just dreaming |
| travel | The Long Way Home | Skip the highway. The coast road has better bakeries. | Show the route | Take the coast road | Stay on the couch |
| money | Rainy Day Jar | You put away 40 this week. The umbrella can wait. | Add a little | Feed the jar | Not this week |
| money | Where Did It Go? | Mostly coffee. Eleven cups, two of them for a friend. | See the list | Split the bill | My treat |

### How the developer reads them

In two forms that belong together (decision 17):

1. **The file `docs/theme-texts.md`,** in the pull request that adds the texts. It has the shape of the table above, with the number of the row in front: one heading for each theme with its rows 1 to 6, then the 6 rows of the music player card, then the two tables of words. A test writes it from the file of theme texts and compares it, as `SamplePromptsTest` does with `docs/sample-prompts.md`. So it can't differ from what the app shows. The developer writes remarks at the rows in the pull request.
2. **13 sheets of pictures,** one for each theme and one for the music player card, named after the heading: `travel.png`, `music-player-card.png`. A sheet has six rows. Each starts with its name, such as "travel 3", which is row 3 under the heading "travel" in the file.

```
travel.png
            normal          widest           normal          widest
travel 1  [ card, sans ]  [ card, mono ]  [ buttons, sans ] [ buttons, mono ]
travel 2  [ card, sans ]  [ card, mono ]  [ buttons, sans ] [ buttons, mono ]
...
```

- **Each text twice:** in the sans font with a `space` of 20, and in the mono font with a `space` of 24, the widest case of the styles. Most odd line breaks show there. The sheet of the music player card has only the two columns of its card. All have the default colors of their template and the size of a preview, ~240 dp wide, so the text can be read.
- **What draws them:** a small test in `:core:render` with Robolectric and Compose, as the screenshot tests have. It takes the picture with `captureToImage` and writes a PNG by itself. It does not call `captureRoboImage`, so `recordRoborazziDebug` and `verifyRoborazziDebug` don't know the sheets, and it writes nothing into `src/screenshots/`, so they need no twin on iOS.
- **When:** only when an environment variable names a folder, as the benchmark of the engine does. Otherwise the test is skipped, and `./gradlew check` stays as fast as it is.
- **Where they are kept:** `docs/features/milestone-6-onboarding-feed/evidence/theme-texts/`, ignored by git, on the developer's computer. The pull request names the folder and the command. They are drawn again after a changed text.
- **Not covered:** the fonts of iOS are a little different, so a line can break elsewhere there.

## New in the design system

| Part | Where | What it is |
|---|---|---|
| `PickCard` | `:core:designsystem`, new | A card that is an option: picture, name, picked with outline and check sticker, off at the maximum |
| `StepDots` | the module of onboarding, new | The dots of the steps |
| `PaletteBlock` | the module of onboarding, new | One palette as ground, bar and dot |
| `TasteLine` | the module of onboarding, new | The pills of "Here's your taste" |
| `ChoiceChips` | `:core:designsystem`, moved | `TagChips` of Library, now also for Feed |
| `EdgeSafeSlider` | `:core:designsystem`, moved | From Detail, with a value without steps |
| `IconSticker` | `:core:designsystem`, moved | From Settings |
| The font size of `CellTitle` that keeps words whole | `:core:designsystem`, moved | From `:core:ui`, also for the name of an option |
| 14 icons in `MotifIcons` | `:core:designsystem`, new | Material Symbols, rounded: `music_note`, `travel`, `restaurant`, `fitness_center`, `savings`, `partly_cloudy_day`, `eco`, `sports_esports`, `menu_book`, `rocket_launch`, `checkroom`, `event_note`, `interests` for Tastes and `tune` for Feel |

`DesignGrid` gets a footer and the entry "Not for me". No color, font or shape is new in the theme.

## Decisions to check

1. The steps have the sample card on top and the question below it. Only the question and the options scroll.
2. In a window under 480 dp high "Continue" moves into the upper row.
3. Welcome shows the music player card, because a play button asks to be pressed. The steps use `sampler_01`, as the brief says.
4. Before a tone is picked, the designs have the default colors of `sampler_01`.
5. **"This or that" never asks about energy,** because two standing designs would look the same. AC-6 says so now.
6. **The energy slider shows itself by a sticker that hops** and by the press of the card. AC-4 says so now.
7. The designs of a pair have a name below them that says what differs.
8. The last button is "Looks good". The 5 designs there can't be opened or saved, because they are not stored yet.
9. **"Tastes" says that designs which were not saved leave Feed.** It stands in the overview and in the three dialogs, not in the four screens. AC-12 says so now.
10. "Tastes" is the first row of Settings.
11. After a tap on "Quick mix" Feed does not scroll by itself.
12. The two new pastel main colors have only 1.9 to 1 against their ground, so a button without a border is soft there. Its label has at least 8.3 to 1. The palette of today has 3.2 to 1.
13. After "Fill again" the app goes to Feed. After "Start over" and "Reset" it stays on "Tastes", because there the changed picks are the result.
14. The snackbar "Couldn't fill Feed again. Your designs are still here." also shows when a changed taste could not start Feed again. It is the same fresh start.
15. The words and the voice of the texts, as shown above.

## Open points

No question is left for the developer. What still has to be seen when it is built:

- Whether Compose follows "Reduce Motion" on iOS. If not, the app has to ask for it, and AC-11 holds on Android only until then.
- Seven small designs and the sample card on "Style", two of them with blur, while the user scrolls on the vivo.
- The 14 icons are picked by name and were not looked at.
- Two palettes of today have a main button whose text is a little below 4.5 to 1: warm with 4.44 and earthy with 4.31. The validator checks only the text on the card. AC-40 does not ask for the button, so nothing changes here.

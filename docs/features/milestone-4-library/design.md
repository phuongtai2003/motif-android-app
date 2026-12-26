# Milestone 4 design: navigation, the grid cell, Library, locks and Shuffle

Source: conversation and text drawings in the chat on 26 December 2026. There is no Figma file. The look is the one of Milestone 2 (`docs/features/milestone-2-app-look/design.md`, direction "Sticker pop"). The developer picked three things from drawings: Shuffle as a floating button, a lock on each panel heading next to the locks of the rows, and row cards with a sticker for the collections. The developer also chose the 4:5 cell of the brief over the card of Milestone 2 (decision 6 of `requirements.md`). Sizes that are a first guess are marked `~`.

## Feel

The rules of Milestone 2 hold. What they mean here:

| Mood | The rule it leads to |
|---|---|
| Colorful | Library shows all three accent roles: the title badge in primary, the stickers of the collections in secondary, the "New collection" button in tertiary |
| Energetic | A save button and a lock change their shape when they turn on, from a plain icon to a filled sticker. Nothing new moves by itself |
| A little cartoon-like | A sticker on every collection card and on the Template card. Rounded letters on titles. Corners of 28 dp |
| Native | Stock Material parts: `NavigationSuiteScaffold`, `FilterChip`, `ModalBottomSheet`, `AlertDialog`, `DropdownMenu`, `ExtendedFloatingActionButton`. System back. 48 dp touch targets |
| The design stays the hero | Nothing lies on a preview: no badge, no save button, no selection tint. The save button is below it. The selected cell is marked by an outline around the whole card |
| Honest | Save always says what happened: "Saved" or "Saved as a new design". The save mark in Detail tells whether the design on the screen is saved, not the one that was opened |

## Styles

Every color comes from `MaterialTheme.colorScheme`, every text style from `MaterialTheme.typography`.

| Use | Theme token |
|---|---|
| Bar and rail | The stock colors of `NavigationSuiteScaffold`: `surfaceContainer` for the bar and `surface` for the rail, with the selected item on `secondaryContainer` |
| Screen background of Library and of a collection | `background` with `ColorClouds`, as Feed |
| Cell card | `surfaceContainerLowest`, as the card of Feed today |
| Outline of the selected cell in two panes | `primary`, 3 dp, around the card |
| Save button, not saved | A plain icon in `onSurfaceVariant` |
| Save button, saved | `primaryContainer` with `onPrimaryContainer`, cookie shape, filled icon |
| Lock, open | A plain icon in `onSurfaceVariant` |
| Lock, locked | The container color of its panel with its on-color, cookie shape, filled icon. The Template card counts as a primary panel |
| Sticker of the Template card | `primaryContainer`, shape `Cookie9Sided` |
| Shuffle button | `primary` with `onPrimary` |
| Collection card | `surfaceContainer` |
| Sticker of a collection card | `secondaryContainer`, shape `Clover4Leaf` |
| "New collection" button | `tertiaryContainer` with `onTertiaryContainer` |
| Tag chip | The stock colors of `FilterChip`. The selected chip has a check icon |
| Sticker of an empty state and of the database error | `primaryContainer`, shape `Ghostish`, as the empty Feed |
| Error under the name field | `error` |
| "Try again" on the error screen, the confirming button of a dialog | `Button`: `primary` with `onPrimary` |
| "Start fresh" on the error screen | `OutlinedButton`: `primary` |
| Cancel in a dialog | `TextButton`: `primary` |

| Use | Theme token | Value |
|---|---|---|
| Cell card, collection card, Template card | `shapes.extraLarge` | 28 dp |
| Preview inside a cell | `shapes.large` | 16 dp |
| Preview | | 4:5. The design is laid out at 360 x 450 dp and scaled to the cell |
| Smallest cell | | 180 dp wide. The grid has at least 2 columns |
| Space around the grid, between cells | | 16 dp, 12 dp, as Feed today |
| Title of Library | `headlineMediumEmphasized`, rounded, on the tilted badge of Feed | |
| Title of a collection screen | `titleLargeEmphasized`, rounded | |
| Design title in a cell, card heading | `titleSmallEmphasized`, rounded | |
| Collection name on its card | `titleMediumEmphasized`, rounded | |
| Number of designs, empty text, text of the error screen | `bodyMedium`, in `onSurfaceVariant` | |
| Buttons, chips, items of the bar | `labelLarge` | |
| Save button and lock | | 40 dp to the eye, 48 dp to the touch |
| Sticker of a collection card | | 40 dp |
| Widest content of the Collections list, the sheet and the error screen | | 600 dp, in the middle of a wider pane |
| Left pane | | 400 dp from 840 dp, 600 dp from 1200 dp, 800 dp from 1600 dp |
| Motion | `MotionScheme.expressive()` | Effect specs for color, spatial specs for the shape of a save button and a lock |

## Screens

### Bar and rail

```
Compact (under 600 dp wide, 480 dp high or more)    Every other window
+------------------------------+                    +----+-------------------------+
|                              |                    |    |                         |
|           content            |                    |(F) |        content          |
|                              |                    |Feed|                         |
+------------------------------+                    |(L) |                         |
|   (F)            (L)         |                    |Lib.|                         |
|   Feed         Library       |                    +----+-------------------------+
+------------------------------+
```

- **Components:** `NavigationSuiteScaffold` with two items. Each item has an icon and its name. Icons: new, `MotifIcons.Feed` and `MotifIcons.Library`.
- **Which one:** the app picks it from the window, not the stock rule: a bar under 600 dp wide when the window is 480 dp high or more, a rail in every other window.
- **Where it shows:** on Feed, Library and a collection, and on Detail when it is the right pane. It does not show on a Detail that fills the window, on "Choose a model", on the Settings screens, on the test screen and on the database error.
- **States:** the selected item has the stock indicator and is read as selected.
- **Covers:** AC-21, AC-22, AC-23.

### Grid cell

```
+--------------------+
| +----------------+ |   card, neutral
| |                | |
| |                | |
| |     design     | |   preview, 4:5, the design's own background
| |                | |
| |                | |
| +----------------+ |
| Tidal Glass    (s) |   title, save button
+--------------------+
```

- **Components:** `Card` with a click. `DesignPreview`: new, in `:core:render`, draws the design at 360 x 450 dp and scales it. `StickerToggleButton`: new, in `:core:designsystem`, for the save button. `DesignGrid`: new, in `:core:ui`, the grid of Feed, "Saved" and a collection.
- **Gone:** the type sticker of the card of Milestone 2. The save button takes its place. The cell is still read with its type: "Tidal Glass, card".
- **Preview:** takes no touch and is hidden from screen readers, as today.
- **Long press:** a `DropdownMenu` at the cell with "Save" or "Remove from saved", and "Add to collection". In a collection it also has "Remove from this collection". A screen reader gets the same as actions of the cell.
- **States:** not saved, saved, and selected in two panes (outline). The title takes up to two lines and ends with three dots.
- **Covers:** AC-11, AC-25, AC-47.

### Feed

As today, with the new cell. The grid is `DesignGrid`. The bar or rail is new. The Settings button and the test screen button stay in the top bar.

- **States:** loading, empty and content, as today.
- **Covers:** AC-1, AC-11, AC-21, AC-31, AC-47.

### Library, "Saved"

```
+------------------------------+
| [ Library ]                  |   large top bar, title on the tilted badge
| [ *Saved*  | Collections ]   |   the view switch
| (*All) (glassmorphism) (warm)|   tag chips, scroll sideways
| +------------+ +------------+|
| |   design   | |   design   ||
| | Tidal G (s)| | Slow H. (s)||
| +------------+ +------------+|
| +------------+ +------------+|
+------------------------------+
|   Feed          *Library*    |
+------------------------------+
```

- **Components:** `LargeFlexibleTopAppBar` with the badge, as Feed. `ChoiceButtons` for the view switch. `FilterChip` in a row that scrolls sideways. `DesignGrid`. `ColorClouds` behind all of it.
- **Scrolling:** the view switch and the chips are the first rows of the grid and scroll away with it.
- **States:** loading shows the bar, the switch and the clouds. Empty shows the ghost sticker and "Nothing saved yet", with one line below it: "Tap the bookmark under a design to keep it." With an empty result no chips show. Content as drawn.
- **Covers:** AC-14, AC-46, AC-31.

### Library, "Collections"

```
+------------------------------+
| [ Library ]                  |
| [  Saved  | *Collections* ]  |
| +--------------------------+ |
| | (#)  Music app           | |   sticker, name
| |      4 designs           | |   number of designs
| +--------------------------+ |
| +--------------------------+ |
| | (#)  Calm moods          | |
| |      12 designs          | |
| +--------------------------+ |
|            (+ New collection)|   floating button
+------------------------------+
|   Feed          *Library*    |
+------------------------------+
```

- **Components:** `Card` with a click and a `Sticker` for each collection, as a row of Settings. `ExtendedFloatingActionButton` in `tertiaryContainer` with the plus icon.
- **States:** empty shows the ghost sticker and "No collections yet", with the line "Group saved designs by project or mood." The floating button is there in every state.
- **Two panes:** this list fills the whole width. It has no design to show beside it.
- **Two screens:** "Saved" and "Collections" are two screens that replace each other. A tap on the view switch starts the other view fresh, and Back on either shows Feed (decision 24 of `requirements.md`).
- **Covers:** AC-19, AC-18.

### A collection

```
+------------------------------+
| (<)  Music app          (:)  |   small top bar, menu: Rename, Delete
| +------------+ +------------+|
| |   design   | |   design   ||
| | Tidal G (s)| | Slow H. (s)||
| +------------+ +------------+|
+------------------------------+
|   Feed          *Library*    |
+------------------------------+
```

- **Components:** `TopAppBar` with `BackButton` and an `IconButton` that opens a `DropdownMenu`. `DesignGrid`. `ColorClouds`.
- **States:** empty shows the ghost sticker and "This collection is empty", with the line "Long-press a design and pick Add to collection."
- **Back:** the Back button and system Back show "Collections". With two panes the collection and its Detail leave together (decision 26).
- **Gone:** the screen of a collection that was deleted closes by itself.
- **A write that fails:** a snackbar says "Couldn't delete" or "Couldn't remove", and nothing changes (decision 33).
- **Covers:** AC-20.

### Sheet "Add to collection"

```
+------------------------------+
|            ----              |
|  Add to collection           |
|  (+)  New collection         |
|  [x]  Music app      4       |
|  [ ]  Calm moods     12      |
+------------------------------+
```

- **Components:** `ModalBottomSheet`. Each collection is a row with a `Checkbox`, the name and the number of designs. The whole row takes the tap. The first row opens the dialog below.
- **States:** with no collection only the first row and the text "No collections yet" show. A tap on a row changes the mark at once. There is no Done button: the sheet closes by a swipe, by Back or by a tap outside.
- **Height:** as high as its content, at most as high as the window, where the rows scroll. It has no half stop, so one Back always closes it (decision 31).
- **New collection:** the dialog opens over the sheet. The new collection is the first row and is not ticked by itself (decision 27).
- **Where it lies:** over the screen that opened it, also over two panes. The bar or the rail stays as it was.
- **Covers:** AC-16, AC-17.

### Dialogs

| Dialog | Content | Buttons |
|---|---|---|
| New collection | A text field "Name" with a counter up to 30, and an error line | Cancel, Create |
| Rename collection | The same field with the old name | Cancel, Save |
| Delete collection | "Delete "Music app"?" and "Its designs stay saved." | Cancel, Delete |
| Remove from saved | "Remove from saved?" and "It also leaves its 2 collections." Only when the design is in a collection | Cancel, Remove |
| Start fresh | "Remove all saved designs?" and "This can't be undone." | Cancel, Start fresh |

- **Components:** `AlertDialog` with an `OutlinedTextField`. Create and Save are off while the name is empty. The field takes at most 30 characters.
- **A name that can't be stored:** the dialog stays open with "Couldn't save." in its error line (decision 30).
- **Covers:** AC-15, AC-18, AC-20, AC-5.

### Detail

```
+------------------------------+
| (<) Tidal Glass   (s)(c)(e)  |   s save, c collections, e expand
| +--------------------------+ |
| |         design           | |   stage, as today
| +--------------------------+ |
|  [Phone][Foldable][Tablet]   |
| +--------------------------+ |
| | (#) Template      (lock) | |   new card, starts locked
| | Music player card        | |
| +--------------------------+ |
| | (#) Prompt               | |   as today
| +--------------------------+ |
| | (#) Colors        (lock) | |   locks all 5 rows
| | Background #0E2A33  (lk) | |   lock of the row
| | Primary  +-------------+ | |
| +----------| * Shuffle   |-+ |   floating button
|            +-------------+   |
+------------------------------+
```

- **Components:** `StickerToggleButton` for Save and for every lock. An `IconButton` for "Add to collection". `ExtendedFloatingActionButton` in `primary` with the shuffle icon and the word. A `SnackbarHost` for the messages. The Template card is a `Panel` as the others and the first of them, with the name of the component from the manifest.
- **Title:** gets smaller when it does not fit the top bar, for example at 360 dp wide and 200% font size.
- **Add to collection:** opens the sheet for the design on the screen. With changed values that design is saved as a new design first, with its snackbar (decision 23).
- **Save mark:** on when the design on the screen is a saved design. After a change by a slider, a color or Shuffle it is off, also when the opened design is saved. A tap then keeps the design on the screen as a new saved design, and the mark is on.
- **Locks:** a lock keeps a value from Shuffle only. Shuffle changes only rows that show (decision 39 of `requirements.md`). The slider or the picker of a locked row still works. The lock of a panel is on when every row of the panel that shows is locked. A tap on it locks all its rows, or opens them all when it was on.
- **Shuffle button:** stays in place while the panels scroll and while the design is expanded. The panels end with free space, so the button never covers the last row. Under 600 dp wide it shows the icon and the word. In a window under 480 dp high it shows only the icon. It does not show while the keyboard is open (decision 41).
- **Two panes and wide Detail:** the button sits at the bottom end of the Detail pane.
- **Folded half open:** the top bar, the stage and the size switch are above the fold. The panels and the Shuffle button are below it. Not while the design is expanded or the keyboard is open: then Detail is laid out as without a fold.
- **States:** a design that was not found shows the text of today, with no save button, no lock and no Shuffle button.
- **Covers:** AC-12, AC-13, AC-16, AC-28, AC-33 to AC-39, AC-49.

### Two panes

```
+----+----------------+-----------------------------------+
|    | [ Feed ]  (g)  | (<) Tidal Glass        (s)(c)(e)  |
|(F) | +-----++-----+ | +------------------+ +----------+ |
|Feed| |#####||     | | |                  | | Template | |
|(L) | |#sel#||     | | |      design      | | Prompt   | |
|Lib.| +-----++-----+ | |                  | | Colors   | |
|    | +-----++-----+ | +------------------+ |  Shuffle | |
+----+----------------+-----------------------------------+
```

- **Left pane:** Feed, "Saved" or a collection, with its own top bar. The selected cell has the outline.
- **Right pane:** Detail without the Back button. With no design in the grid it shows the ghost sticker and "Pick a design", when it is still empty after 500 ms (decision 25).
- **Selection:** the first design is selected by itself when none is. After that it only changes by a tap. A selected design that leaves the grid stays in the right pane, and no cell has the outline then (decision 20 of `requirements.md`).
- **Space:** none between the panes. Each pane has its own 16 dp.
- **Smaller window:** the selected design stays open and fills the window, with the Back button (decision 19).
- **Covers:** AC-24, AC-25, AC-26.

### Database error

```
+------------------------------+
|                              |
|             (#)              |   ghost sticker
|  Your designs can't be       |
|  opened                      |
|  Something is wrong with     |
|  your saved designs ...      |
|        [ Try again ]         |
|       ( Start fresh )        |
+------------------------------+
```

- **Components:** `Sticker`, two texts, a `Button` for "Try again" and an `OutlinedButton` for "Start fresh", in the middle of the window. No bar and no rail. Back leaves the app.
- **States:** after a try that failed, one more line shows: "Still can't be opened." (decision 13 of `requirements.md`)
- **Covers:** AC-5.

## Interactions

| User action | What happens | Animation |
|---|---|---|
| Tap an item of the bar or rail | Its destination shows, where the user left it | Fade, effect spec, as between screens today |
| Tap the selected item again | Its first screen shows | Fade |
| Tap a cell | Detail opens, or shows in the right pane | Fade |
| Tap a save button | The mark turns on or off | The button changes between a plain icon and a filled sticker, spatial spec |
| Long press a cell | The menu opens at the cell | Stock |
| Tap a chip | The grid shows the designs of that tag | Stock |
| Tap "Saved" or "Collections" | The other view shows | Fade |
| Tap a row of the sheet | The mark changes at once | Stock |
| Tap a lock | It turns on or off | As the save button |
| Tap the lock of a panel | All its rows lock, or all open | As the save button |
| Tap Shuffle | The values that are not locked change. Sliders, pills, the design and the prompt show the new values | None. The values jump |
| Tap Shuffle when nothing can change | A snackbar says "Everything is locked" | Stock |
| Tap Save on a changed design | A snackbar says "Saved as a new design" | Stock |

## Text

| Where | Text |
|---|---|
| Bar and rail | Feed, Library |
| Library title | Library |
| View switch | Saved, Collections |
| First chip | All |
| Save button | Save. Saved state: Saved |
| Menu of a cell | Save, Remove from saved, Add to collection, Remove from this collection |
| Empty "Saved" | Nothing saved yet. Tap the bookmark under a design to keep it. |
| Empty "Collections" | No collections yet. Group saved designs by project or mood. |
| Empty collection | This collection is empty. Long-press a design and pick Add to collection. |
| Number of designs | 1 design, %d designs |
| Floating button of "Collections" | New collection |
| Sheet | Add to collection, New collection, No collections yet |
| Name dialog | New collection, Rename collection, Name, Create, Save, Cancel |
| Name errors | Enter a name. You already have a collection with this name. Couldn't save. |
| Menu of a collection | More options, Rename, Delete |
| Delete dialog | Delete "%s"? Its designs stay saved. Delete |
| Remove dialog | Remove from saved? It also leaves its collection. It also leaves its %d collections. Remove |
| Detail top bar | Save, Saved, Add to collection |
| Template card | Template |
| Locks | Lock %s, with the name of the row, the panel or "template". State: Locked, Not locked |
| Shuffle | Shuffle |
| Snackbars of Detail | Saved. Saved as a new design. Removed from saved. Couldn't save. Everything is locked. |
| Snackbars of a collection | Couldn't delete. Couldn't remove. |
| Right pane with no design | Pick a design |
| Database error | Your designs can't be opened. Something is wrong with your saved designs or with the key that protects them. Try again first. If it still fails, Start fresh removes them and makes a new, empty library. Your models and settings stay. Try again, Start fresh. After a failed try: Still can't be opened. |
| Start fresh dialog | Remove all saved designs? This can't be undone. Start fresh, Cancel |

## Accessibility

- Every button and lock has 48 x 48 dp to the touch.
- A save button and a lock are toggles: a screen reader gets the name, the role and the state. The state is also the shape and the filled icon, not only the color.
- The selected item of the bar, the selected chip, the selected view and the selected cell are read as selected. Each has a second sign: the indicator, the check icon, the shape of the button group and the outline.
- A cell is one element for a screen reader: "Tidal Glass, card", with the save button as a second element and the menu entries as actions.
- The titles of Library, of a collection, of the sheet and of the error screen are headings.
- At 200% font size the title of a cell takes two lines, a collection card grows, and the bar keeps its labels.
- The outline of the selected cell has a contrast of at least 3 to 1 to the card in the four own themes. A test checks it.
- With system animations off, the shape of a save button and a lock changes without motion.

## New in the design system

- `StickerToggleButton` in `:core:designsystem`: a toggle that is a plain icon when off and a filled sticker with a filled icon when on. It uses the morph of `SwatchButton`.
- `DesignPreview` in `:core:render` and `DesignGrid` in `:core:ui`.
- Ten icons in `MotifIcons`, Material Symbols in the rounded style from the same source as the others: Feed, Library, Bookmark, BookmarkFilled, Lock, LockOpen, Shuffle, AddToCollection, Add and More.

## Open points

- **The type sticker leaves the cell.** The save button takes its place, so a cell no longer shows by a sign whether it is a card or a button. The text for a screen reader still says it.
- **No sign in Feed that a design has saved copies.** After "Saved as a new design", the cell of the opened design in Feed stays "not saved", because it is another design. The new one is in Library.
- **The first frame of the selected cell** in two panes after a start: the first design is selected by itself, so the outline is there from the start.
- **The icons** are picked by name: `grid_view`, `bookmarks`, `bookmark`, `lock`, `lock_open`, `shuffle`, `library_add`, `add` and `more_vert`. The developer can ask for others when the first pictures are there.

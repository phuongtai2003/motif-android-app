# Milestone 3 design: Choose a model, Settings and AI models

Source: conversation and text drawings in the chat on 24 December 2026. There is no Figma file. The look is the one of Milestone 2 (`docs/features/milestone-2-app-look/design.md`, direction "Sticker pop"). The developer picked three things from drawings: a "Use" button with a filled card for the pick, the wavy progress bar, and sticker cards for the rows of Settings. Sizes read from the drawings are marked `~`. In a second round on the same day the developer asked for a "Choose a model" screen at the start of the app, and picked the drawing with the cards of "AI models" and one button at the bottom.

## Feel

| Mood | The rule it leads to |
|---|---|
| Colorful | Settings and "AI models" each show all three accent roles. The picked model card is `primaryContainer`, "Recommended" is `tertiaryContainer`, the note and the sticker of a model that is not picked are `secondaryContainer` |
| Energetic | The progress bar is a wave that moves while bytes arrive and lies flat when the download stands still. A model that becomes picked changes its sticker from the clover to the cookie with a check, not only its color |
| A little cartoon-like | A shape sticker on every card. Rounded letters on the titles. Cards with corners of 28 dp |
| Native | Stock Material components: `Card`, `Button`, `FilledTonalButton`, `TextButton`, `AlertDialog`, `TopAppBar`. System back. 48 dp touch targets |
| Honest | A row always says what is on the phone: the saved bytes of the total, and one plain sentence for each error. No spinner without a text |

## Styles

Every color comes from `MaterialTheme.colorScheme`, every text style from `MaterialTheme.typography`.

| Use | Theme token |
|---|---|
| Screen background of Settings and "AI models" | `background` |
| Row card of Settings, model card that is not picked | `surfaceContainer` |
| Picked model card | `primaryContainer` with `onPrimaryContainer` |
| Sticker of the Appearance row | `tertiaryContainer` with `onTertiaryContainer`, shape `SoftBurst` |
| Sticker of the AI models row, sticker of a model card that is not picked | `secondaryContainer` with `onSecondaryContainer`, shape `Clover4Leaf` |
| Sticker of the picked model card | `primary` with `onPrimary`, shape `Cookie9Sided`, with the check icon |
| Settings button in Feed | `tertiaryContainer`, shape `Cookie9Sided`, as the Appearance button today |
| Sticker at the top of "Choose a model" | `primaryContainer` with `onPrimaryContainer`, shape `SoftBurst`, with the model icon |
| Bar at the bottom of "Choose a model" | `surfaceContainerHigh`, so a card that scrolls under it has a visible edge |
| "Not now" | `FilledTonalButton`: `secondaryContainer`. The Download buttons of the cards stay the loudest thing on the screen |
| "Open Motif" | `Button`: `primary` with `onPrimary` |
| "Recommended" mark | `tertiaryContainer` with `onTertiaryContainer` |
| "Slow on this phone" note | `secondaryContainer` with `onSecondaryContainer` |
| Download, Continue, Retry, Use | `Button`: `primary` with `onPrimary` |
| Stop | `FilledTonalButton`: `secondaryContainer` |
| Delete on a card, Cancel in a dialog | `TextButton`: `primary` |
| Progress bar | `primary` on a track of `surfaceContainerHighest` |
| Name, state text | `onSurface`, or `onPrimaryContainer` on the picked card |
| Size, the line about the model, the intro text | `onSurfaceVariant` |
| Error sentence | `error` |

| Use | Theme token | Value |
|---|---|---|
| Card | `shapes.extraLarge` | 28 dp |
| Mark and note | `shapes.small` | 8 dp |
| Screen title | `titleLargeEmphasized`, rounded | |
| Title of "Choose a model" | `headlineMediumEmphasized`, rounded | the style exists in the theme |
| Row title of Settings, model name | `titleMediumEmphasized`, rounded | new use, the style exists in the theme |
| Line under a title, intro text, state text, error sentence | `bodyMedium` | |
| Size and saved bytes | `bodyMedium` with `tnum` | digits of one width, so the text does not jump |
| Buttons, mark, note | `labelLarge` | |
| Space around the content | | 16 dp |
| Space between cards | | ~12 dp |
| Space inside a card | | 16 dp, 8 dp between its lines |
| Sticker | | 40 dp on a Settings row, 24 dp on a model card, ~56 dp at the top of "Choose a model" |
| Widest content | | 600 dp, in the middle of a wider window |
| Motion | `MotionScheme.expressive()` | effect specs for color, spatial specs for shape and size |

## Screens

### Feed: the Settings button

The Appearance button of Feed becomes the Settings button. Same place, same size, same `FilledTonalIconButton` in `tertiaryContainer` with the cookie shape. The palette icon becomes a gear icon. It is read as "Settings".

- **Components:** as today. Icon: new, `MotifIcons.Settings`.
- **Covers:** AC-26.

### Settings

```
+------------------------------------------+
| (<)  Settings                            |   small top bar
|                                          |
| +--------------------------------------+ |
| | (#)  Appearance                      | |   sticker with the palette icon
| |      Mode and color themes           | |
| +--------------------------------------+ |
| +--------------------------------------+ |
| | (@)  AI models                       | |   sticker with the model icon
| |      Download and pick a model       | |
| +--------------------------------------+ |
+------------------------------------------+
```

- **Components:** `TopAppBar` with `BackButton`, as Appearance. Each row is a `Card` with a click. Its sticker is a box of 40 dp with `stickerShape()` as its background and an `Icon` of 24 dp in it. Icons: `MotifIcons.Palette`, and new: `MotifIcons.Model`.
- **The whole card is one button.** It is read as "Appearance, Mode and color themes, button".
- **States:** content only. The screen holds no data, so it has no loading, empty or error state.
- **Wide screens:** one column, at most 600 dp wide, in the middle.
- **Covers:** AC-26, AC-29, AC-30, AC-31.

### AI models

```
+------------------------------------------+
| (<)  AI models                           |
|                                          |
| Models run on this phone. A download     |   intro text
| starts only when you tap Download, and   |
| only over Wi-Fi.                         |
| +--------------------------------------+ |
| | (v) Gemma 4 E2B       [Recommended]  | |   picked: filled card, check sticker
| | Fast, for most phones                | |
| | 2.5 GB · needs 8 GB of memory        | |
| | In use                    [ Delete ] | |
| +--------------------------------------+ |
| +--------------------------------------+ |
| | (*) Gemma 4 E4B  [Slow on this phone]| |   not picked: neutral card
| | Larger model, slower                 | |
| | 3.5 GB · needs 12 GB of memory       | |
| | ~~~~~~~~~~~~~~~~~~----------------   | |   wavy progress bar
| | Downloading · 1.9 of 3.5 GB          | |
| |                             [ Stop ] | |
| +--------------------------------------+ |
+------------------------------------------+
```

- **Components:** `TopAppBar` with `BackButton`. One `Card` for each model, in the order of the list. `Sticker` of `:core:designsystem`. `Button`, `FilledTonalButton`, `TextButton`. Progress bar: new, `MotifProgressBar` in `:core:designsystem`, which wraps Material's wavy linear progress bar. `AlertDialog` for the two questions.
- **Lines of a card, from the top:** the sticker with the name, and the mark or the note after the name, on a new line when the card is narrow. The line about the model. The size and the memory. The progress bar, only in the states that have one. The state text. The buttons, at the end of the card, the main one last.
- **The card is not a button.** Only its buttons can be tapped, so a tap by mistake never starts 2.5 GB.
- **Loading:** until the list of models has arrived, the screen shows the top bar and `MotifLoadingIndicator` in the middle. There is no empty state, because the list is never empty.
- **Wide screens:** one column, at most 600 dp wide, in the middle.
- **Covers:** AC-10 to AC-13, AC-15, AC-20 to AC-25, AC-27 to AC-31.

The states of a model card:

| State | Card | Progress bar | State text | Buttons |
|---|---|---|---|---|
| Not installed | neutral | none | "Not installed" | Download |
| Partial file | neutral | flat, at the saved part | "Paused · 1.9 of 3.5 GB" | Delete, Continue |
| Waiting for Wi-Fi | neutral | flat, at the saved part | "Waiting for Wi-Fi · 1.9 of 3.5 GB" | Stop |
| Downloading | neutral | wave, at the saved part | "Downloading · 1.9 of 3.5 GB" | Stop |
| Checking | neutral | wave, with no fixed part | "Checking the file" | Stop |
| Ready | neutral | none | "Ready" | Delete, Use |
| Ready and picked | filled, check sticker | none | "In use" | Delete |
| Error: no space | neutral | flat, if there is a partial file | "Not enough space. Free up 1.3 GB." in `error` | Delete if there is a partial file, Retry |
| Error: no access | neutral | flat, if there is a partial file | "The server refused the download." in `error` | Delete if there is a partial file, Retry |
| Error: check failed | neutral | none | "The file was damaged and was removed." in `error` | Retry |
| Error: server | neutral | flat, if there is a partial file | "The download failed. Try again." in `error` | Delete if there is a partial file, Retry |

- **Another model is busy:** Download, Continue and Retry of every other card are disabled. Use and Delete stay on.
- **The note** shows in every state of a model that has it. Such a model never has the "Recommended" mark.

Dialogs:

```
+--------------------------------------+      +--------------------------------------+
| Delete Gemma 4 E2B?                  |      | This phone has less memory           |
|                                      |      |                                      |
| This removes the 2.5 GB file from    |      | Gemma 4 E4B asks for 12 GB of        |
| this phone. You can download it      |      | memory. This phone has 8 GB. The     |
| again.                               |      | model may be slow or stop.           |
|                                      |      |                                      |
|               [ Cancel ]  [ Delete ] |      |      [ Cancel ]  [ Download anyway ] |
+--------------------------------------+      +--------------------------------------+
```

The size in the delete question is the one saved on the phone. For a partial file of 1.3 GB it reads "This removes the 1.3 GB file from this phone."

- **Components:** `AlertDialog` with two `TextButton`.
- **Covers:** AC-11, AC-24.

### Choose a model

The first screen of the app when no model is ready and the user has not answered yet. It is the list of "AI models" with a welcome in place of the top bar and one button at the bottom.

```
+------------------------------------------+
|                                          |   no top bar, no back button
|  (@)                                     |   sticker with the model icon
|  Choose your AI model                    |   large rounded title
|  Motif makes new designs with a model    |   intro text
|  that runs on this phone. A download     |
|  starts only when you tap Download, and  |
|  only over Wi-Fi.                        |
| +--------------------------------------+ |
| | (*) Gemma 4 E2B       [Recommended]  | |   the card of "AI models"
| | Fast, for most phones                | |
| | 2.5 GB · needs 8 GB of memory        | |
| | Not installed          [ Download ]  | |
| +--------------------------------------+ |
| +--------------------------------------+ |
| | (*) Gemma 4 E4B                      | |
| | Larger model, slower                 | |
| | 3.5 GB · needs 12 GB of memory       | |
| | Not installed          [ Download ]  | |
| +--------------------------------------+ |
|  You can do this later in Settings.      |   hint, last line of the list
|------------------------------------------|
| [              Not now                 ] |   bottom bar, always in view
+------------------------------------------+
```

After a download has started:

```
| +--------------------------------------+ |
| | (*) Gemma 4 E2B       [Recommended]  | |
| | Fast, for most phones                | |
| | 2.5 GB · needs 8 GB of memory        | |
| | ~~~~~~~-----------------------------  | |
| | Downloading · 0.4 of 2.5 GB          | |
| |                             [ Stop ] | |
| +--------------------------------------+ |
|  ...                                     |
|  The download goes on while you use      |
|  Motif.                                  |
|------------------------------------------|
| [             Open Motif               ] |
+------------------------------------------+
```

- **Components:** `Scaffold` with a bottom bar. The list is the same composable as on "AI models": one `Card` for each model with every state, button and question of that screen. `Sticker` with `MotifIcons.Model`. The bottom bar holds one button, as wide as the content: `FilledTonalButton` for "Not now", `Button` for "Open Motif". The bar is `surfaceContainerHigh`, one step stronger than the cards.
- **Nothing is chosen for the user.** No card is selected or filled when the screen opens. "Recommended" is a mark, not a choice.
- **The button at the bottom** reads "Not now" until a download runs or waits for Wi-Fi. From then on it reads "Open Motif", and it stays so, also after Stop.
- **The hint** is the last line of the list and scrolls with it. Only the button is fixed, so a low window keeps room for the cards.
- **The cards behave as on "AI models".** A paused card offers Continue and Delete, a ready card becomes "In use", and both questions show here too.
- **Loading:** until the list of models has arrived, `MotifLoadingIndicator` in the middle, with the button at the bottom already there.
- **Leaving:** "Not now" and "Open Motif" put Feed in place of this screen, so Back from Feed leaves the app. The back button of Android on this screen leaves the app.
- **Wide screens:** one column, at most 600 dp wide, in the middle. The button at the bottom is at most 600 dp wide too.
- **Covers:** AC-51 to AC-56.

### Notification

Not a screen of the app, but the user sees it.

- **Channel:** "Model downloads", low importance, so it makes no sound.
- **Content:** Android's own download icon, the title "Downloading Gemma 4 E2B", the text "1.9 of 3.5 GB", a progress bar, and one action, "Stop". While the file is checked, the text is "Checking the file" and the bar has no fixed part.
- **A tap** opens the app where it was.
- **Covers:** AC-14, AC-16.

### Test screen of Milestone 0

- **The model line** shows the name of the picked model and its size. With two or more ready models, `ChoiceButtons` under it let the developer pick one. They are disabled while a run is in progress.
- **No model:** the line says "No model yet. Download one in Settings > AI models." The text with the `adb push` command goes away.
- **While a run is in progress,** the screen stays on.
- **Covers:** AC-35, AC-36.

## Interactions

| User action | What happens | Animation |
|---|---|---|
| Opens the app with no ready model and no answer yet | "Choose a model" is the first screen. Feed does not show before it | The splash screen stays until the app knows which screen is first |
| Taps Download on "Choose a model" | The same as on "AI models". When the download runs or waits for Wi-Fi, the button at the bottom changes to "Open Motif" and the hint changes its text | The label and the color of the button change with the default effects spec |
| Taps "Not now" or "Open Motif" | Feed opens in place of the screen. The app does not ask again | The fade of the app |
| Presses Back on "Choose a model" | The app closes. The next start shows the screen again | Android's own |
| Taps the Settings button in Feed | Settings opens | The fade of the app, as for every screen |
| Taps a row of Settings | Its screen opens | The same fade |
| Taps Download | On Android 13 and later without the permission, the question about notifications shows first. Then the memory question, if the phone has too little. Then the card goes to "Downloading", or to the error "Not enough space" | The progress bar and the buttons appear with the default spatial spec |
| Bytes arrive | The bar grows and the text counts up, a few times a second | The bar's own motion |
| Taps Stop | The card goes to "Paused" with the saved bytes | The wave of the bar goes flat with the default effects spec |
| Taps Continue or Retry | The same as Download, without the two questions when they were answered | As Download |
| The check ends | The card goes to "Ready". If no model was picked, it goes to "In use" at once | As "Taps Use" |
| Taps Use | This card fills with `primaryContainer`, its sticker becomes the cookie with a check, and the card that was picked before goes back to neutral | Color: default effects spec. Sticker: the shapes change at once, as the color fades |
| Taps Delete | The question shows. After Delete the card goes to "Not installed" | None |
| "Remove animations" is on | Every change above happens at once | None |

## Text

Feed and Settings (`:feature:feed:impl`, `:feature:settings:impl`):

| Where | Text |
|---|---|
| Settings button of Feed, for a screen reader | Settings |
| Title of Settings | Settings |
| Row 1 | Appearance / Mode and color themes |
| Row 2 | AI models / Download and pick a model |

Choose a model (`:feature:settings:impl`). The cards use the texts of "AI models" below.

| Where | Text |
|---|---|
| Title | Choose your AI model |
| Intro | Motif makes new designs with a model that runs on this phone. A download starts only when you tap Download, and only over Wi-Fi. |
| Hint before an answer | You can do this later in Settings. |
| Hint after a download has started | The download goes on while you use Motif. |
| Button at the bottom | Not now · Open Motif |

AI models (`:feature:settings:impl`). The names of the models come from the list, not from the string resources.

| Where | Text |
|---|---|
| Title | AI models |
| Intro | Models run on this phone. A download starts only when you tap Download, and only over Wi-Fi. |
| Line about a model | Not a string resource: the `description` of the model in `models.json`, as its name. "Fast, for most phones" for Gemma 4 E2B, "Larger model, slower" for Gemma 4 E4B |
| Size and memory | %1$s · needs %2$d GB of memory |
| Mark | Recommended |
| Note | Slow on this phone |
| States | Not installed · Paused · %1$s of %2$s · Waiting for Wi-Fi · %1$s of %2$s · Downloading · %1$s of %2$s · Checking the file · Ready · In use |
| Errors | Not enough space. Free up %1$s. · The server refused the download. · The file was damaged and was removed. · The download failed. Try again. |
| Buttons | Download · Stop · Continue · Retry · Use · Delete · Cancel · Download anyway |
| Delete question | Delete %1$s? / This removes the %2$s file from this phone. You can download it again. |
| Memory question | This phone has less memory / %1$s asks for %2$d GB of memory. This phone has %3$d GB. The model may be slow or stop. |

A size is written in GB with one decimal place, counted with 1000: "2.5 GB". Below 0.1 GB it is written in MB: "40 MB". The size in "Not enough space. Free up %1$s." rounds up to the next step that the text can show, so 1.34 GB missing reads "1.4 GB". The size in the delete question is the one saved on the phone: the saved part of a partial file, or the full size of a ready model.

Notification (`:data:generation`):

| Where | Text |
|---|---|
| Channel | Model downloads |
| Title | Downloading %1$s |
| Text | %1$s of %2$s · Checking the file |
| Action | Stop |

Test screen (`:feature:benchmark:impl`):

| Where | Text |
|---|---|
| Model line | Model: %1$s (%2$.2f GB). New: today it says "Model file:" with the file name. The first value is now the name of the model |
| Label of the picker | Model |
| No model | No model yet. Download one in Settings > AI models. |

## Accessibility

- **Touch size:** every button, each row card of Settings and the Settings button of Feed have at least 48 x 48 dp.
- **Choose a model:** the title is a heading, and it is the first thing a screen reader reads. The button at the bottom is read as "Not now, button" or "Open Motif, button". A change of its label is not announced, because the card announces its own new state.
- **Top bars:** the titles "Settings", "AI models" and "Appearance" are headings.
- **Settings rows:** each card is one button with its title and its line as the name.
- **Model card:** the name is a heading. The picked card has the state "In use" for a screen reader, the others have none, so the pick is never told by color alone.
- **Buttons carry the model's name** for a screen reader: "Download Gemma 4 E2B", "Delete Gemma 4 E4B". On screen they stay short.
- **Progress bar:** it reports its value as a part of 100. The text under it is not announced at each change, so the screen reader does not talk all the time.
- **Errors:** the error sentence is announced once when it appears.
- **Contrast:** all colors are roles of the theme, which Milestone 2 tested for 4.5 to 1. The error text on `surfaceContainer` is a role pair of the theme as well.
- **Font size 200%:** the mark or the note moves under the name, the buttons move to a line of their own, and a long state text breaks into two lines. Nothing is cut. The screens scroll. On "Choose a model" the title, the intro and the cards scroll under the fixed button.
- **Dialogs:** stock `AlertDialog`, so the focus and the back button work as Android users expect.

## New in the design system

- `MotifProgressBar` in `ExperimentalMaterial.kt` of `:core:designsystem`: Material's wavy linear progress bar, with a part between 0 and 1 or with no fixed part, and a wave that can lie flat. It is an experimental part of Material, so only this file names it.
- Two icons in `MotifIcons`, from Google's Material Symbols in the rounded style, under the Apache License 2.0, as the eight icons of Milestone 2: `Settings` (the symbol "settings") and `Model` (the symbol "smart_toy").

## Open points

The developer answered the first three points on 25 December 2026 and keeps all three.

- The symbol "smart_toy", a small robot face, stays for "AI models".
- "Open Motif" stays as the label of the button at the bottom after a download has started. The drawing that the developer picked said "Continue", but a paused card already has a Continue button.
- The wording of the title, the intro and the two hints of "Choose a model" stays.
- The two lines about the models and the note are our words. They change when the measurement of E4B says something else.
- TalkBack is not used in the tests, as in Milestone 2. Tests read the names, roles and states only.

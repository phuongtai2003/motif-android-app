# Milestone 10: export, remix and practice, design

Status: Approved

How the new parts look and how one leads to the next. Criteria are in `requirements.md`. The developer gets this with pictures drawn by the app's own components.

## Feel

Nothing new to learn in the places that exist: one row of buttons in the Prompt sheet, one panel in Customize, one group in Appearance. Practice is the only new screen, and looks like Create: clouds behind it, a tilted title, white panels.

## Flow

```
                         ┌─ Prompt ──── Full │ Vague │ Compose │ SwiftUI ── Copy
Feed, Library ── REEL ───┤
                         └─ Customize ─ Remix ── new version ── bookmark ── Library

Practice ── a design ── write ── Check ── result ─┬─ Full prompt ── the Prompt sheet
                 ▲                                └─ Next design ─┐
                 └────────────────────────────────────────────────┘

Settings ── Appearance ── App icon
```

## Screens

**Prompt sheet**

```
┌───────────────────────────────────┐
│ ● Prompt                   [Copy] │
│ [Full][✓ Vague][Compose][SwiftUI] │  ChoiceButtons, inside the panel
│ Design a nice playful             │
│ screen called “…”.                │
│ These fit it just as…             │
│ ┌────┐ ┌────┐ ┌────┐              │  three designs, same parts and style
│ └────┘ └────┘ └────┘              │
└───────────────────────────────────┘
┌───────────────────────────────────┐
│ ✹ What it leaves open             │
│ (cream background) …              │  chips in the colors of the marked words
└───────────────────────────────────┘
```

- "Compose" has the heading "Compose code". It shows the first 20 lines of the file without its imports in a monospace font, and scrolls sideways. "Show all 168 lines" below opens the rest. A line above says "Copy adds the 44 imports."
- "SwiftUI" has the heading "SwiftUI code" and looks the same. It shows the file from its first line on, so the line about imports is missing.
- The menu "Include screen sizes" belongs only to "Full".
- In Customize the same panel has the same four buttons. There, marked words still lead to their control.

**Remix,** the first panel in Customize

```
│ ✿ Remix              │
│ ┌────────┐┌────────┐ │  versions, only when there are at least two
│ │Original││Warmer ✓│ │
│ └────────┘└────────┘ │
│ (Calmer)(Warmer)(Dar…│
│ [Or say what should…]│  text field with one button
```

**Practice**

```
┌──────────────────────┐   ┌──────────────────────┐
│ Practice  Another des…   │ Practice             │
│    ┌────────────┐    │   │ ┌───┐ 6 of 15        │
│    │ the design │    │   │ │   │ details found  │
│    └────────────┘    │   │ └───┘ last 10: 48%   │
│ ┌──────────────────┐ │   │ You named   (✓ …)(✓ …)
│ │ Write the prompt…│ │   │ You left out (…)(…)  │
│ │ 0/300     [Check]│ │   │ Your words …         │
│ └──────────────────┘ │   │ [Full prompt][Next …]│
│ Feed Create Library Pr.  │ Feed Create Library Pr.
└──────────────────────┘   └──────────────────────┘
```

- The design takes the room that is left, so with the keyboard it gets smaller but stays in sight.
- From 600 dp on: design and text box side by side, and the result in two columns.
- The place in the bar is the fourth, so that the three of today don't move.

**App icon** is the last group in Appearance: four icons with the name of the picked one on the right, as in the lists of themes.

## Other states

| State | What it shows |
|---|---|
| Remix without a Gemma model | One sentence and "Open AI models" |
| Gemma works on a remix | The wish, a progress bar and "Cancel". Shuffle and the controls wait |
| The reply changes nothing | The field in the error color: "The model didn't change anything. Try other words." |
| Another error of the model | The texts of Create |
| Versions and changes by hand | A tap on another version asks "Keep your changes?", as Back does |
| Gemma reads a guess | "Gemma reads your words" in the text box |
| Gemma fails on a guess | The result of the word list, without a message |
| Nothing found | "0 of 15", and only "You left out" |
| Everything found | Only "You named" |
| First guess | No line about the last guesses. From the second on |
| No design yet | "No designs yet", with the sticker of Practice |

## Styles

Only styles that exist. Found details have `primaryContainer` with a check, left-out ones an outline, so that color alone never carries the meaning. New is one icon for Practice. The icons of the app have the colors of `docs/motif.md`, F16.

## Interactions

- Changing between Full, Vague, Compose and SwiftUI keeps the sheet at the top, and the sheet grows with its usual motion.
- A new version moves into the row, and the design on the stage changes as after a Shuffle.
- The three designs in "Vague" can't be pressed. They stay the same while the sheet is open.

## Text

| Where | Text |
|---|---|
| Prompt sheet | "Full", "Vague", "Compose", "SwiftUI". "These fit it just as well:", "What it leaves open". "Compose code", "SwiftUI code", "Copy adds the {n} imports.", "Show all {n} lines", "Show less" |
| Vague prompt | "Design a nice {style} {type} called “{name}”." |
| Remix | "Calmer", "Warmer", "Darker", "Lighter", "Bolder", "More playful". "Or say what should change". "Making it “{wish}”". "Original" |
| Remix, no model | "Say “calmer” and the model finds new colors, font and shapes. It needs an AI model that makes every type." |
| Practice | "Another design". "Write the prompt that makes this design". "Check". "{n} of {m}", "details found". "You named", "You left out", "Your words". "Your last {n} guesses: {p}%". "You often leave out {details}." "Full prompt", "Next design" |
| App icon, Android | "When you leave Motif, it closes once and the home screen shows the new icon." If a phone's home screen drops the icon: "Some phones then take Motif off the home screen. You find it among all apps." |

## Accessibility

- Each chip of a result reads its state: "Found, cream background". The score is read first when the result appears.
- A version reads as "Warmer, version 2 of 3", an icon as "Blueberry, app icon", each with its selected state.
- Code is one text for the screen reader, with "Copy" before it.
- At 200% font size the four buttons stay in one row, and the chips wrap.

## Open points

None beyond the decisions in `requirements.md`.

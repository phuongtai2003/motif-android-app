# Milestone 9: the reel and arranged designs, design

Status: Approved

How the new screens look and how one leads to the next. Criteria are in `requirements.md`. The developer tried the reel as a prototype and approved it on 30 December 2026.

## Feel

One design at a time, nothing around it. The reel has no colors of its own: background and bar take those of the design. The rest of the app keeps its look.

## Flow

```
Feed ─────────┐                                   ┌─ Prompt ──── sheet with the prompt and Copy
Saved ────────┤          swipe up: next           │
Collection ───┼─ tap ─▶ REEL ◀──────────────▶ REEL ┼─ Save ────── bookmark, as in the grid
History ──────┤          swipe down: previous     │
Create ───────┘          (one design only)        └─ Customize ─ today's Detail
                                │
                  after the last design, only from Feed
                                ▼
              progress, or Load more and Quick mix
```

Back in the reel returns to the list, scrolled to the design shown last. Back in Customize returns to the same page of the reel, and asks first when something changed: "Keep your changes?" with "Save as new" and "Discard".

## Screens

**Reel, phone**

```
┌──────────────────────┐
│ 9:41                 │  status bar in the color of the design's text
│                      │
│   the design,        │  as wide as the page, a small control larger
│   on its background  │
│                      │
│ ←  Rhythm Forge  ▯ ≡ ⚙│  72 dp: Back, name, Save, Prompt, Customize
│    Phone screen, …   │  below the name: type, style, tone
└──────────────────────┘
```

- The navigation bar is hidden. The bar belongs to its design and moves with it.
- Under 480 dp high: 56 dp for the bar, and the design in two columns.
- In two panes the reel fills the right side, without Back. A swipe moves the mark in the list, and the list scrolls along.

**After the last design,** only when Feed opened the reel

```
│   (ghost shape)      │
│ That was the last one│
│ [Load more][Quick mix]│   only when the model stopped. Without a model: only Quick mix
```

New designs start by themselves before the end, so the page usually says "More are on the way" with the progress. It uses the footer of Feed, with the same progress, Cancel, reasons to stop and texts. The first new design takes this place. Other lists simply end.

**Prompt** is a bottom sheet with the prompt panel of Detail: marked words, Copy and its menu.

**Customize** is today's Detail. An arranged design has the panel "Blocks" instead of "Template": one row for each kind of block with its looks as connected buttons, and one lock for all looks.

**Feed** keeps its layout. "Screens" is the first type in the bar. A cell shows the top of a screen, and a component in the middle, small controls larger.

**Create** keeps its layout. The type chooser shows all 11 types in three columns with an icon each.

**An arranged design on other sizes:** higher than wide is one centered column. Wider than high is two columns, cut where both are most equal in height. Rows of keys, a list or a table are never cut.

## Other states

| State | What it shows |
|---|---|
| Reel opens | The background of the app until the design is read, no spinner |
| Design no longer there | The page of Detail that says so, with Back |
| Save fails | The message of Feed |
| Unsave from a list that it would leave | `RemoveFromSavedDialog`, and the page stays until the reel closes |
| Model without arrangements, in Create | "This model can't make a screen", with "Open AI models" |
| Nothing usable in two replies, in Create | The error of today, with "Retry" |

## Styles

Only styles that exist: `titleMedium` for the name, `bodySmall` for the line below it, `MotifIcons` for the bar. New is one icon for Prompt (three lines) and one for each new type. The saved bookmark sits on its cookie shape in `primaryContainer`, as in the grid.

## Interactions

- **Swipe:** one design for each swipe, however fast. A mouse wheel, the arrow keys and Page Up and Down do the same.
- **Parts of a design** can be pressed and show it, but do nothing. A drag always moves the page.
- **Rotation, fold, resize:** the same design stays.
- **Reduced motion:** the page changes without sliding.

## Text

| Where | Text |
|---|---|
| Bar | "{type}, {style}, {tone}" |
| Last page, stopped or without a model | "That was the last one", and the line of the footer of Feed |
| Last page, running | "More are on the way". "The next design takes this place as soon as it is ready." |
| Customize | "Blocks". "The arrangement stays. You can change how each block looks." |
| Create, empty field | "Describe a screen or a component" |

## Accessibility

- A page is read as one thing: name, type, style and tone. "Next design" and "Previous design" are actions of the screen reader.
- Each button of the bar has a name and is at least 48 dp. Its color has at least 4.5:1 on the design's background, because it is the repaired text color.
- At 200% font size the bar grows, and the name stays on one line. The design itself doesn't follow the font size, because it is a picture of a screen.

## Open points

None.

# Ready-made designs: how they are written

Status: Approved. Pictures: `3-one-theme.png` and `4-more-screens.png`.

12 themes with 24 designs each. A design is a type, a subject, a title and its lines, as in `blocks.md`:

```json
{ "type": "screen", "subject": "a table for tonight", "title": "Corner Table",
  "lines": ["label: Osteria Bruna, tonight", "title: The corner table is free", "stepper: Guests | 2",
            "choice: 18:30 | 19:15 | 20:45", "button: Keep the table"] }
```

## What a type is made of

| Type | Must have | May have | Lines |
|---|---|---|---|
| Screen, 4 a theme | 4 or more kinds, a heading or a big value among them | Everything | 5 to 10 |
| Card | Heading | Picture, caption, text, stars, player, tags, switch, button | 3 to 5 |
| Button | Button | Second button, caption | 1 to 2 |
| Input | Field | Caption, tags, button | 2 to 3 |
| Toggle | Switch or choice | Caption | 1 to 2 |
| Navigation bar | Navigation with 3 to 5 items | Nothing | 1 |
| List | List, checklist or table | Heading, caption | 3 to 6 |
| Chart | Bars, curve or ring | Heading, caption, big value | 2 to 4 |
| Loader | Loader | Caption | 1 to 2 |
| Date picker | Calendar | Caption, button | 1 to 3 |
| Empty state | Picture and heading | Text, button | 3 to 4 |

- The four screens of a theme differ in their main block, such as a player, a table, a ring and a chat.
- The first three lines show what the screen is about, because a cell in Feed shows only its top.

## The texts

- **Specific and a little dry:** "Two tacos and a problem", not "Welcome back!". One small joke at most, never at somebody's cost.
- **Numbers agree.** A bill of 74.00 for 4 people is 18.50 each. A curve ends at the number beside it.
- **Invented names only.** No brands, artists or real people. Cities are fine.
- **Nothing that hurts or worries:** no illness, no debt, no weight.
- **Title:** two words, unique in all files, such as "Corner Table".
- **Short enough for the widest font:** heading up to 32 letters, text up to 110, button, field and switch up to 26, 24 and 26, tag up to 17, cell of a table up to 16.
- Stars are whole numbers, because half a star isn't drawn.
- English only, as the app. Emoji only up to version 13.1, which Android 12 has.

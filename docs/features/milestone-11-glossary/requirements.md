# Style glossary (F11)

Status: Approved on 2 January 2027

A word such as "glassmorphism" opens a page that says what it means, what is typical for it, and which saved designs use it. It is part 8 of Milestone 11, one pull request, and starts after parts 6 and 11 of Milestone 12.

## Flow

1. The Prompt sheet of the reel shows one chip for each word of the design: its theme, its styles and its colors. Customize opens the same sheet.
2. A tap opens the glossary at that word.
3. Three buttons switch between "Styles", "Colors" and "Themes", and chips switch between the words of each.
4. A saved design opens in the reel, which then swipes through the designs with that word.
5. Back returns to where the user came from.

**From Library:** when a word is picked in Saved, "About glassmorphism" or "About music" opens the same page.

**What a page shows:**

| | Styles | Colors | Themes |
|---|---|---|---|
| Top | A sample, the name, two sentences | The same | The sticker of the theme, the name, two sentences |
| Middle | The usual values, such as "Corners, very rounded: 24 to 36 px", also for depth | Three palettes with their hex values | The same card in three styles |
| Below | The saved designs with that word | The same | The same |

A theme is a subject and has no values. So its page says which parts belong to it, and shows that the look comes from the style: one card with a text of this theme in Minimal, Retro and Playful, always these three. A tap on one opens the page of that style.

Pictures: `evidence/1-flow.png`, `2-library-empty-dark.png` and `3-theme.png`, only on the developer's Mac.

## Acceptance criteria

- **AC-1** The Prompt sheet, opened from the reel or from Customize, shows a chip for each theme, style and color word of the design. A tap opens the page of that word, and Back returns to the same place, also to the open sheet.
- **AC-2** In Saved, every picked word shows the button to its page.
- **AC-3** Each of the 26 words has a page with its two sentences. A style shows the ranges that Motif uses for new designs, in the words of the prompt. A color word shows its three palettes.
- **AC-4** A theme shows the same card in three styles, and a tap on one opens that style.
- **AC-5** The page lists all saved designs with that word, the newest first. Without one, a line says so.
- **AC-6** Everything works without a model and without network.
- **AC-7** With text at 200%, in landscape and on a tablet, everything can be read and reached.

## Texts

| Word | Definition |
|---|---|
| Glassmorphism | Panels like frosted glass. The colors behind them shine through, blurred, and a hairline edge holds each panel together. |
| Minimal | Only what is needed. Empty space and solid panels with hardly a border let one thing stand out. |
| Brutalist | Raw and loud. Thick borders, sharp corners and flat surfaces, with nothing softened or hidden. |
| Playful | Round, friendly and a little silly. Very rounded corners make everything look soft enough to press. |
| Editorial | Like a page of a good magazine. A serif font, sharp corners and wide margins let the words lead. |
| Retro | Like the screen of an old computer. A monospace font, clear borders and little space between things. |
| Futuristic | Like the dashboard of a spaceship. Half see-through panels with a thin line around them float over a soft glow. |
| Warm | Reds, oranges and creams, like late sun. They feel close, cozy and full of energy. |
| Cool | Blues and greens like water and ice. They feel calm, clean and a little distant. |
| Earthy | Browns, olive greens and sand. They feel natural, quiet and lived in. |
| Pastel | Colors with a lot of white in them. They feel light, gentle and young. |
| Neon | Glowing colors on a nearly black ground. They feel loud, electric and made for the night. |
| Mono | Black, white and the grays between. Without color, size and space do the work. |
| Midnight | Deep blue, violet and teal with soft lights. They feel late, quiet and a little mysterious. |
| Music | Songs, players and concerts. A cover, a play button and the time that is left belong here. |
| Travel | Trips, tickets and places. Two cities, a departure time and a gate or a seat belong here. |
| Food | Recipes, tables and markets. A picture of the dish, a short list and a time belong here. |
| Fitness | Runs, workouts and habits. One big number, a ring or a curve and a start button belong here. |
| Money | Savings, bills and budgets. One amount, a few rows and a bar with what is left belong here. |
| Weather | Sky, rain and seasons. A temperature, a small picture and the next hours belong here. |
| Nature | Plants, animals and places outside. A picture, calm words and something to look after belong here. |
| Games | Levels, scores and quests. A big button, the points and the next goal belong here. |
| Books | Stories, shelves and quotes. A title, a few lines of text and the page you are on belong here. |
| Space | Planets, rockets and the night sky. One big picture, a countdown and large numbers belong here. |
| Fashion | Clothes, colors and outfits. A picture, a size and a price belong here. |
| Planning | Days, tasks and lists. A date, boxes to check and a reminder belong here. |

"Glossary", "Styles", "Colors", "Themes", "The same card in three styles", "Your saved designs", "No saved design has this tag yet", "About %1$s"

## Constraints

- A new feature module, `:feature:glossary`, with its row in `CLAUDE.md` and `docs/project-overview.md`. No change of the database.
- Ranges and palettes come from `presets.json`, and the words for them from `tokens.json`, so that the glossary never says something else than the prompt. A word without a definition fails a test.
- Samples and the card in three styles come from `sampleDesign`, the list from `DesignGrid`, the reel from `DesignList.Saved`.

## Feasibility

Possible, without a new library. The themes add 12 texts and one row to the same screen, so it still fits one pull request. Try first: the page opened from the Prompt sheet, because no full screen opens from a sheet today.

**Same code as the running tickets:** the header of Library (447), and the lists that every new screen joins: `NavKeys.ios.kt`, `SharedModules.kt`, `settings.gradle.kts`.

## Out of scope

- A search, own words, and tappable words in the running text of the prompt.
- Tappable words in the bar of the reel: the line is too small for a finger.

## Decisions

- 2 January 2027: themes get pages too, not only styles and colors.

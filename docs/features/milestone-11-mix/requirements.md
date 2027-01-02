# Mix two designs (F12)

Status: Approved on 2 January 2027

In Customize, a design takes the look of another one: colors, motion, corners, border, depth, font, blur and see-through panels. Its texts, its order and its spacing stay. It is part 9 of Milestone 11, one pull request.

## Flow

1. The tab "Remix" in Customize has a new row, "Mix": "Take the look of another design. Texts, order and spacing stay."
2. A row shows "Its own", then the saved designs, then the newest designs of the Feed.
3. A tap gives the design the look of that one. The next tap replaces it, and "Its own" brings back the first look.
4. Save works as after every other change: a new design, and the original stays.

Pictures: `evidence/1-flow.png` and `3-result.png`, only on the developer's Mac.

## What moves and what stays

| Moves | Stays |
|---|---|
| The five colors | Texts, blocks and their order, or the template |
| Press animation and its duration | The look of each block, such as a marker behind the heading |
| Corner radius, border width, depth, font | Spacing |
| Surface opacity and blur, always together | The theme word |
| The style words and the color word | |

- **Spacing stays,** although the developer's answer doesn't name it: it decides where the parts stand and how large the page is drawn. So it belongs to the layout, which the design keeps. It has its own control.
- **Opacity and blur are one pair.** See-through panels show circles behind them, and only the blur makes these soft. A first try that took the opacity alone showed hard circles.

## Acceptance criteria

- **AC-1** A tap takes over everything in the left column. Everything in the right column stays.
- **AC-2** What is locked stays, also after several taps and after "Its own". When opacity or blur is locked, both stay.
- **AC-3** Texts keep a contrast of 4.5:1, and buttons stand out from what is behind them, whatever two designs are mixed.
- **AC-4** The prompt, the code in Compose and SwiftUI, and the style and color words change at once. A group of words changes only when one of its values could: with all colors locked, the color word stays.
- **AC-5** "Its own" brings back everything in the left column as the stored design has it. Changes to what stays, such as the spacing, are kept.
- **AC-6** Save stores a new design with the mix. Without Save nothing is stored, and the other design never changes.
- **AC-7** The row shows up to 10 saved and 10 Feed designs of any type, the newest first, never a hidden one and never the design itself. It works without a model and without network.

## Constraints

- No change of the database and no call of the model. The mix is a rule in `:domain:design`, and its state lives only in `DetailViewModel`, like every edit and lock.
- The picked design is the first one in the row whose tap would change nothing, so the row needs no state of its own.

## Feasibility

Possible, without a new library. All designs have the same tokens, so any two can be mixed, also a widget with a screen.

**Same code as the running tickets:** none. This part starts after part 8, which waits for the new Customize and the depth of Milestone 12.

## Out of scope

- Mixing three designs, or parts and texts of two designs.
- Picking which of these things move: a lock does that.
- A button for it in the Feed or the reel, and a search in the row.

## Decisions

- 2 January 2027: not only colors and motion, also corners, border and font, with blur and see-through panels (B in `evidence/2-how-much.png`).

# Designs that Gemma arranges (F17) and the reel (F23)
Status: Clarified

Today a design is one of three handwritten templates, and Gemma only fills in texts and colors. With this, Gemma arranges components and whole screens itself from blocks that the app knows, as in A2UI. Feed mixes them at random, steered by the tastes from onboarding. A tap opens a design in full screen, and a swipe shows the next one.

## Flow

**Create**
1. The user types any component or screen, such as "a loader for a bakery" or "buttons inside an elevator".
2. The sorting of today finds the type, now with "screen" as one more. Code offers Gemma only the blocks that fit the type.
3. Gemma writes one line for each block. Code drops broken lines, repairs colors and numbers, picks the look of each block, and stores the design.

**Feed**
1. For each design, code draws a type, a subject, a style and a color tone. Tastes weigh more, as today.
2. The subject comes from a list that we write, such as "a drum machine" for music. Gemma arranges and fills it.

**Reel**
1. A tap on a design in Feed or Library opens it in full screen, with name, Save and Prompt in a bar below.
2. A swipe up shows the next design of the same list, a swipe down the previous one.
3. The controls that change a design stay hidden until a tap on Customize.
4. Back returns to the list, at the design that was shown last.

- **No model, or a small one:** Feed shows ready-made arrangements, and Shuffle changes their looks and colors.
- **Nothing usable in the reply:** one retry, then an error in Create or a ready-made design in Feed.
- **End of the list:** opened from Feed, the next designs start by themselves before the end, as in Feed. The last page shows their progress, or offers Load more and Quick mix when they stopped or no model is there.

## Acceptance criteria

Screens and components:

- **AC-1** Any typed request gives a design or a clear error, never an empty or broken one.
- **AC-2** Of 20 different screens, Gemma 4 E2B gives a usable one for all 20, and 16 show what the request is about.
- **AC-3** Of 20 different components, 18 are of the right type and show what the request is about.
- **AC-4** Two requests of one type can differ in blocks and order, not only in texts.
- **AC-5** On the vivo, a screen takes under 15 seconds and a component under 8.
- **AC-6** Every text has a contrast of 4.5:1, whatever colors Gemma chose.
- **AC-7** Every design looks right on phone, foldable and tablet.
- **AC-8** Parts can be pressed, but open and send nothing.
- **AC-9** The prompt names every block in its order.
- **AC-10** Shuffle and Customize change tokens and looks, never the arrangement.

Random and by taste:

- **AC-11** A page of 20 has at least 5 different types, screens among them, and no subject twice.
- **AC-12** With tastes picked, most designs of a page match one of them in subject, style and tone. Some don't, so that there is something to discover.
- **AC-13** A type picked in the type bar limits the page to it.

Reel:

- **AC-14** A tap opens the design in full screen without any control for changing it.
- **AC-15** One swipe moves by exactly one design, in the order and with the filter of the list it came from.
- **AC-16** A design is always as high as the page, so a swipe never scrolls inside it.
- **AC-17** A tap on Customize opens the controls of today, and Back with changes asks whether to keep them as a new design.
- **AC-18** Swiping stays smooth on the vivo: 90% of the frames within 32 ms.

## Constraints

- Gemma never writes code, and nothing is drawn with a WebView. Both stay as in `docs/motif.md`.
- One level of grouping, and at most 14 lines. Code ignores what comes after them.
- What doesn't fit on a page of 360 x 740 dp is left out from the end, once, before the design is stored, because Gemma writes the most important block first. So the prompt (AC-9) names only what is shown.

## Feasibility

**Feasible.** Free drawing, without blocks, is **not feasible** with a model of this size.

Tested on 30 December 2026 with the real Gemma 4 E2B on a computer. Times are tokens x 45 ms, the speed measured on the vivo. A test page drew the results, not Compose.

| What Gemma did | Designs | Result | Time, average and longest |
|---|---|---|---|
| Typed screens, short lines | 40 | All can be drawn. Of the first 20, 10 work, 6 have a small flaw, 4 miss the point | 9 s, 20 s |
| Typed components, all blocks offered | 16 | Too much in most: a date picker had 12 lines | 5 s, 10 s |
| Typed components, only the blocks of the type | 12 | All have the right type, 1 has a broken label | 2 s, 4 s |
| Feed, Gemma invents the subject | 24 | Repeats itself: 9 of 10 screens were about blending flavors or sounds | 4 s, 8 s |
| Feed, code gives the subject | 24 | All different, 1 has the wrong subject | 4 s, 7 s |
| A2UI's own format | 8 | 2 can be read | 19 s, 27 s |
| Free drawing | 5 | 2 can be read, neither looks like its subject | 17 s, 20 s |

- **Time:** 2 of the 40 screens took 15 seconds or more, both with over 14 lines. The limit of 14 lines cuts that.
- **Biggest risk:** the content. Code repairs colors and layout, but not a big number without a meaning or keys in the wrong order.
- **Randomness must come from code,** not from Gemma: type, subject, offered blocks and looks.
- **Sameness:** each block needs several looks, otherwise all designs feel related.
- **Tastes:** `ComboPicker` already weighs style, tone and theme. New are the types, the subjects and the blocks.
- **Small models:** Qwen3 1.7B copied the example on 2 of 2 screens, so small models get ready-made designs.
- **Google's A2UI library** (`androidx.a2ui.compose`) is 1.0.0-alpha03, and its page names no iOS version. We take the idea, so there is no new library.
- **Reel:** Compose has `VerticalPager` in Foundation, which the project uses already. `DetailNavKey` holds only one design, so Detail must learn which list it came from.
- **Not checked:** the vivo, drawing in Compose, `VerticalPager` with Paging, the export (F7) of an arrangement.

## What changes against today's plan

| | Today | New |
|---|---|---|
| Component templates | 11 to 15 by hand | The three of today stay. The rest are ready-made arrangements |
| Screens | 8 kinds, 15 sections | About 30 blocks for screens and components |
| Detail | Design and controls together | Full screen first, controls after a tap |

The missing templates pay for part of the new work. A guess: Milestone 9 grows by two parts, one of them the reel.

## Out of scope

- Several screens that lead to each other, and parts that do something.

## Assumptions

- On wide windows the reel fills the right pane, where Detail is today.

## Decisions

- 2026-12-30: Gemma arranges our own blocks, instead of 8 fixed kinds or Google's library.
- 2026-12-30: also components, with random types and the tastes from onboarding.
- 2026-12-30: a full-screen reel without controls for changing a design.
- 2026-12-30: the developer tried the reel as a prototype and approved it. Pictures are emojis on a shape, as there.
- 2026-12-30: a small control, such as one switch, is drawn larger in the reel.

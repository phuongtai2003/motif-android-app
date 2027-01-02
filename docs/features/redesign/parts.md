# Light Table: the parts

Status: Approved on 2 January 2027

The look is in `design-system.md`, what Motif makes in `presets.md`. Each part has its own worktree and branch, is planned just before it is built, and starts on the developer's word. After each part both apps build and `./gradlew check` passes.

This is Milestone 12, "A new look". The backup is now Milestone 13, and F19 to F22 are 14. The parent ticket is #469. The criteria are in the tickets.

| Part | Goal | Depends on | Size | Ticket |
|---|---|---|---|---|
| 1 | Measure light and blur while Feed scrolls | The check for #444 on the real phone | Small | #470 |
| 2 | Give every screen the new colors, type and shapes | #446 | Big, one pull request | #471 |
| 3 | Light the designs in every list, and make the bar glass | 1, 2 | Medium | #472 |
| 4 | Open a design out of its cell | 3 | Medium | #473 |
| 5 | Draw Create again | 3 | Medium | #474 |
| 6 | Draw Customize and the prompt again | 3 | Big | #475 |
| 7 | Draw Library, Collections and Practice again | 3 | Medium | #476 |
| 8 | Draw Settings, the first start and the widget sheets again | 2 | Medium | #477 |
| 9 | Give designs a depth: recipe, drawing, prompt and code | 1 | Big, two pull requests | #478 |
| 10 | Put light and shadow into widgets | 9, #446 | Small | #479 |
| 11 | Make new designs with the new presets | 9, 10 | Medium | #480 |

```
#444 check ── 1 ──┐
#446 ──────── 2 ──┼── 3 ──┬── 4
                  │       ├── 5 ── #463 to #466
                  │       ├── 6 ───────────────┐
                  │       └── 7                │
                  └── 8 (only after 2)         ├── #461 ── #462
1 ─────────────────── 9 ── 10 ── 11 ───────────┘
```

Nothing with pictures of the app runs beside part 2. So it waits until #446 is merged, because the second pull request of #446 adds the weather sheet with its pictures. Parts 6 and 9 never run beside each other, because both change Customize.

## Why the app looks whole after each part

| After | The app |
|---|---|
| 1 | As today. Only results are merged |
| 2 | New colors, type, shapes, buttons and press **everywhere at once**, in the arrangement of today. The color clouds are gone. No screen stays in the old colors |
| 3 | Feed, Saved, collections and History change together, because they share the cell. The bar is on all four places |
| 4 | Only a movement is new |
| 5 to 8 | One screen after the other gets its new arrangement. Each is finished in one part, with all its states, light and dark, tablet and large text |
| 9, 10 | Designs look as today. Customize has one more slider, and it stands on 0 |
| 11 | New designs have light. Older ones stay beside them in Feed until they leave after 30 days, or at once with "Fill Feed again" |

## The parts

**1. Measure.** Throwaway code only, like #460. The pull request holds the numbers and the decision. It needs the real Android phone, so it starts after the check for #444, and the developer is asked again before the phone is used. At most 15 minutes, with today's build in the same session:

- Feed while scrolling: `dropShadow`, the flat gradient, and only a hairline.
- The bar: blur and solid.
- 20 designs with the new presets: drawn live, and kept as a picture. The renderer for this exists as a trial: the changes, the presets and the test that draws the sheets are in `evidence/plan/trial/`, only on the Mac.

The limits and the chosen forms are in `design-system.md`, section 4. Nobody can measure this for the iPhone, so it gets the same form as Android, and that is a known gap.

**2. Colors, type and shapes.** The nine values of each theme, type, shapes, calm motion, press and haptics, and the shared parts: buttons, chips, switches, progress, cookie, dialogs and empty states. It can't be split, because half of it would mix two looks on every screen.

**3. Lists and bar.** Cell, light, its color rule, header of Feed, type bar, loading and errors in Feed, glass bar and rail, ring around the picked design. Every cell keeps its drawn design as a picture from this part on, because light and blur are too slow without it. When it is drawn again and what it costs is in `design-system.md`, section 4. At the end the real Feed is measured once more on a real Android phone, with the limits of part 1, against the build before. Designs that come in for the first time are counted alone too. There blur was 13 to 16% slower than today in part 1, so if it fails again, the bar becomes solid.

**4. Opening.** The shared movement in Navigation 3, also back, also caught, also in two panes, and the focus of the screen reader. **Try first** on an emulator and a simulator, for one day at most. If it can't be caught or stutters, a fade with a scale from 96% stays, and the developer hears it before the part goes on.

**5. Create.** Box, chips instead of tiles, choosers, result, all states.

**6. Customize and prompt.** Tabs, the fixed row, the sheet instead of the panel, a phrase that opens its tab, side by side on big screens.

**7. Library and Practice.** Piles, the three empty states, one collection, History, the three steps of Practice.

**8. Settings and first start.** Appearance on the first page, AI models, tastes, the steps of onboarding, the sheets for widgets and for the design of the day, the database error.

**9. Depth.** First pull request: token, drawing, both prompts, lock, Shuffle, slider. Second: both code exports and the three looks. The proof that counts: old designs give the same pictures and the same prompts as before. Shadow and light inside a design need no cheaper form in cells, because these show the kept pictures of part 3. A changed depth draws the picture again.

**10. Widgets.** Light and shadow in the pictures for both home screens, the corner that stays clean, the line and the empty state of #446, and the size of the files on the iPhone.

**11. Presets.** Ranges, 10 palettes, looks by style, and the page that was half filled before the update. At the end 10 requests on a real Android phone for Gemma.

## The open tickets

| Ticket | Wait? | Why |
|---|---|---|
| #446 live weather | **No.** Finish it first | It is being built. Parts 2 and 10 wait for its merge |
| #460 does Gemma read pictures | **No.** Any time | It shows nothing |
| #463 colors from a picture, then #464, #465, #466 | **Until part 5** | They add to Create, which part 5 draws again |
| #461 glossary | **Until parts 6 and 11** | It adds chips to the prompt and shows the ranges of the styles |
| #462 mix | **Until #461**, as today | It adds a row to Customize and must take the depth along |

**The order:** the new look first, and #461 to #466 wait, each only until its own screen is new.

1. #446 and #460, beside each other. Part 1 beside them, after the check for #444.
2. Part 2 after the merge of #446. Then part 3, when part 1 is done too.
3. Part 5, then #463 to #466 one after the other. Beside them parts 4, 6, 7 and 8.
4. Parts 9, 10 and 11, beside the screens except part 6.
5. #461, then #462.

Milestone 11 stays open until #462 and #466 are done, after the last part of Milestone 12. The other way, first Milestone 11, would draw and record the glossary, the mix and the pictures in Create twice.

**What changed in those tickets:**

- **#461:** the chips stand only in the prompt sheet, because Customize has no prompt panel any more. A style page has a row for depth.
- **#462:** its row is in the tab Remix. Depth moves with corners, border and font.
- **#463:** "From the picture" is a choice of the chip "Colors", not of a tile. The button for the picture stays in the box.

## What it costs

- **Recorded pictures:** 792 for Android and 779 for iOS today. Part 2 changes all 692 of the app on each system. Parts 3 to 8 change most of them once more, and part 11 the 100 and 87 of the designs. They are looked at in sheets, each once.
- **A real Android phone:** parts 1, 3 and 11, at most 15 minutes each.
- **Libraries, fonts, network, database:** nothing new. The depth is one more value in the stored recipe, so no migration.

## Which part changes which other document

A rule changes only when it is already true for the next builder.

| Document | Change | With |
|---|---|---|
| `docs/motif.md`: progress, milestones, "App look", F15 | Done | This plan |
| `.claude/rules/preferences.md`: the look | Done | This plan |
| `.claude/rules/conventions.md`, and section 8 of `docs/motif.md` | Blur also for the bar and the round buttons, and kept pictures in memory | Done, part 1 |
| `CLAUDE.md`: the row of Appearance | It has no screen of its own | Part 8 |
| `docs/motif.md`: 6.2 and F12 | The token `depth` | Part 9 |

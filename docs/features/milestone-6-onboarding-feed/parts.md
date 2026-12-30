# Milestone 6 parts

Status: Agreed by the developer on 29 December 2026.

After each part both apps build and `./gradlew check` passes. A new screen gets its way in only when it is complete. Each part is planned just before it is built, in pull requests of about 400 changed lines.

| Part | Goal | Completes | Status |
|---|---|---|---|
| 1 | Palettes, theme texts, words for names | AC-39, 40, 43 | Built |
| 2 | Feed in pages, type bar, Quick mix | AC-16 to 25, 28, 29, 41 | Built |
| 3 | The app learns, and old designs go | AC-27, 30 to 33 | Built |
| 4 | Onboarding | AC-1 to 11, 34 | Built, the check by hand on iOS is open |
| 5 | Tastes in Settings, a fresh Feed on request | AC-12 to 15, 26, 35, 42 | Built, the check by hand on iOS is open |
| 6 | Measurements on the vivo, final test | AC-36 to 38 | Tested, the vivo is open. See `plan-part-6.md` |

The MVI work (`docs/features/mvi-everywhere/plan.md`) comes between parts 2 and 3.

## Part 3: the app learns and cleans up

- Version 2 of the database with an automatic migration, tested on Android and iOS. It also has to serve parts 4 and 5:
  - picked and learned weights apart, for each tag and kind
  - whether the save of a design was counted (AC-15)
  - an index for the type filter, if a test shows that it helps
- `:data:taste` with the learned weights. All five ViewModels that save go through one use case.
- "Not for me" with "Undo", in one pane and two.
- The delete after 30 days, after the first frame. A Detail without its design shows Feed.

## Part 4: onboarding

- Picks in the database, sliders and step in DataStore.
- `:feature:onboarding:api` and `impl`: Welcome, five steps, "Here's your taste".
- Into the design system: `EdgeSafeSlider`, `IconSticker` and the text sizing of `CellTitle`. New: `PickCard` and 12 icons. `component/` would pass 12 files, so the slider and the text sizing get folders of their own.
- A fresh start of Feed: the new page and the leaving of the old designs are one write, and the wish for it is stored.
- The new start screen comes last, with its nav keys. `frame_times.py` learns to leave Welcome.

**Try early:** after an update Android may bring back a saved back stack that starts with Feed, so Welcome might not show.

**Decide in the plan:** which designs are in Feed after a fresh start. The highest `feedId` is not safe, because older saved designs would come back once the newer ones are deleted. Also names: with one tone and one style picked, 19% of 200 designs in "All" and 27% in "Cards" share a name. More words for each tone would help.

## Part 5: Tastes in Settings

- The overview "Tastes" and its four screens, in `:feature:onboarding:impl`. Settings opens them by nav key.
- "Fill Feed again", "Start over" and "Reset", with their questions, the snackbar and "Retry".
- The row in Settings comes in with the last screen.

## Part 6: the end

- On the vivo, with the developer's OK: the scroll of Feed (AC-36), and the cold start before and after the milestone in one session (AC-37).
- An update over the build from before part 1, with saved designs, on both platforms.
- Every check from scratch.
- Saved pictures of the cells, only if AC-36 stays below 90%.

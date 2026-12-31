# Milestone 9 parts

Status: Approved

Criteria are in `requirements.md`, shared decisions in `plan.md`, the screens in `design.md`. After each part both apps build and `./gradlew check` passes. Each part runs in its own worktree and branch, and is planned just before it is built.

| Part | Goal | Completes | Depends on | Status |
|---|---|---|---|---|
| 1 | The reel: designs in full screen, one swipe apart | AC-14 to 17 | Nothing | Done |
| 2 | Blocks: draw, shuffle and describe an arrangement | AC-6 to 10 | The first pull request of part 1 | Done |
| 3 | Feed mixes ready-made screens and components | AC-11 to 13, and the 100 shuffles | Parts 1 and 2 | Done |
| 4 | Gemma arranges, in Create, Load more and at night | AC-1 to 5, AC-18 | Part 3 | To do |

Parts 1 and 2 can run at the same time once `ComponentType` has moved. After part 1 the reel works with the designs of today. Part 2 changes nothing that the user sees. After part 3 the new designs are there, also without a model. The milestone is done after part 4.

## Part 1: the reel

Three pull requests:

1. `ComponentType` moves to `:core:model`, with `DesignList`, `ReelNavKey` and the ids of a list. Hidden.
2. The reel with its bar, the Prompt sheet and Customize. Feed, Saved, collections, History and Create open it, on one pane and two.
3. `LoadMore` as the one owner of a running page, and the last page of the reel.

- **Try early:** a list that grows while the reel is open, and Back to a grid that has to scroll far.
- **Decide in the plan:** how the grid learns which design was shown last, and what a tap in the grid does in two panes while Customize has changes.

## Part 2: blocks

Three pull requests, all hidden:

1. The arrangement in `Recipe`, the kinds of blocks in Kotlin, the reader of lines, the fit into a page, the repair of colors, the prompt, and version 3 of the database.
2. The drawing of all blocks and looks, in one and two columns, with pictures on both platforms.
3. Looks in Shuffle and the panel "Blocks" in Detail.

- **Try early:** heights from the rule against real text, in all fonts of the designs.
- **Decide in the plan:** the final list of kinds and looks, and folders, because `model/` of `:domain:design` holds 12 files already.

## Part 3: ready-made arrangements and the mixed Feed

Two pull requests:

1. The subjects with their arrangements, sheets to look at, and the test with 100 shuffles each. The developer sees the sheets before the second one.
2. Pages with types and subjects, for a first Feed, Quick mix, a new day and a changed taste, and the chip "Screens".

- Every ready-made arrangement needs a value for each token that an arrangement can use, because a look that is picked later may need it.
- **Decide in the plan:** whether the onboarding shows arranged designs too. The recommendation is no, because its questions need equal designs that differ in one thing.

## Part 4: Gemma arranges

Two pull requests, and the final test:

1. The two steps with the real model, first tried on a computer with 20 components and 20 screens. Then Load more and the night use them.
2. Create: the type "screen" in the sorting, all types in the chooser, the new texts, and the message for small models.

- **Decide in the plan:** whether the sorting can name the parts in the same reply, which would save the second step.
- **Also there:** a picture that is no emoji, such as `art: bowl`, is left out while reading. Today the word is drawn.
- **At the end:** 15 minutes on a real Android phone for AC-5 and AC-18, then the brief and the history are updated.

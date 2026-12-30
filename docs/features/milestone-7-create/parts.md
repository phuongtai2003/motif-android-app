# Milestone 7 parts

Status: Agreed by the developer on 30 December 2026

Criteria and shared decisions are in `plan.md`. After each part both apps build and `./gradlew check` passes. Each part runs in its own worktree and branch. A choice that is still open goes with the recommended option, except the look of Create, which the developer picks.

| Part | Goal | Completes | Depends on | Status |
|---|---|---|---|---|
| 1 | A typed request is sorted into the app's lists | AC-1, 2 | Nothing | Done |
| 2 | The look of Create is agreed | `design.md` | Nothing | Done |
| 3 | A request becomes a saved design | AC-3 to 6 | Part 1, #322 | Done |
| 4 | The Create screen | AC-7 to 13 | Parts 2 and 3, Milestone 6 | Done |
| 5 | The chips can be changed | AC-14, 15 | Part 4 | Done |
| 6 | Measurements and the final test | AC-16, 17 | Part 5 | To do |

**At the same time:** parts 1 and 2 now, beside Milestone 6. Part 3 beside #323 and #324. Parts 4 to 6 one after the other, because each one uses the part before. Part 4 waits for #324, which measures the start of the app without Create.

## Part 1: sort a request

- `ReadDesignRequest`, its prompt and its parser in `:domain:generation`, `DesignWishes` in `:domain:design`.
- The 20 test requests, also as a run on the test screen, which part 6 needs on the vivo.
- Hidden from users: only the test screen of a debug build uses it.
- **Decide in the plan:** the wording. It has to keep "none" for what isn't said.

## Part 2: the look of Create

- The `android-sdlc:design` skill proposes several clearly different UIs as pictures, and the developer picks one. No code.
- Then `design.md` for that one: one pane and two, progress, each failure, no model, the chips and how one is changed, all texts.

## Part 3: from request to design

- `planDesign` and `SaveCreated` in `:domain:taste`, `CreateDesign` in `:domain:generation`, `saveCreated` in `:data:design`.
- `TasteRulesTest` learns the new write.
- Hidden from users: no screen calls it.

## Part 4: the Create screen

- `:feature:create:api` and `impl`, the third place in the bar and the rail, the nav key on iOS.
- The entry in the bar comes in with the last pull request.
- Shows the chips, which are the four tiles of `design.md`. They can be changed from part 5 on.

## Part 5: the chips

- Chips with a choice for each, and a design from changed chips without sorting again.
- Also changes the prompt in `:domain:generation`, because the model ignored a changed theme or color.

## Part 6: the end

- On the vivo, with the developer's OK: the 20 requests with their times, and one request in airplane mode.
- On iOS: a request with the engine on the CPU, and what is known about the GPU, in the brief.
- Every check from scratch. Then the brief, the history and issue 326 are closed.

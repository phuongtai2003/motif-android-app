# Milestone 8 parts

Status: Approved

Criteria and shared decisions are in `plan.md`. After each part both apps build and `./gradlew check` passes. Each part runs in its own worktree and branch, and is planned just before it is built.

| Part | Goal | Completes | Depends on | Status |
|---|---|---|---|---|
| 1 | Load more makes a page with the model | AC-1 to 10 | Nothing | Done |
| 2 | A new day starts with new designs, and History keeps the old ones | AC-11 to 13 | Part 1 | Done |
| 3 | New designs every night on Android | AC-14 to 19 | Part 2 | Done, AC-19 waits for a night on the vivo |
| 4 | New designs every night on an iPhone | AC-20 | Part 3 | Done, AC-21 waits for an iPhone |
| 5 | Feed loads the next page by itself | AC-22 to 27 | Part 1 | Built |

One after the other. Part 2 needs nothing that part 1 builds, but both change `FeedViewModel` and the grid. The milestone is done after part 4. AC-21, a night on a real iPhone, stays an open point until there is one.

## Part 1: Load more

Three pull requests, each about 400 changed lines without tests:

1. `FillFeedPage`, with the step it shares with `CreateDesign`, the wording and the rule about designs that look almost the same. Hidden: no screen calls it.
2. The order of requests in `ModelSession`, the pause in the background, and battery saver and heat on both platforms. Hidden as well.
3. The footer with progress and "Cancel", its texts, and pictures on both platforms. "Load more" comes in here.

- **Decide in the plan:** when two sets of colors are "nearly the same", and the look and texts of the footer.
- **At the end:** 10 minutes on the vivo for AC-10.

## Part 2: a new day and History

- The grid reports which designs were seen. `markSeen`, `StartNewDay` and `history` in shared code.
- History becomes the third view in Library, with its nav key on iOS.
- **Try early:** marks from a fast scroll, and a grid in two panes.
- **Decide in the plan:** whether History needs an index in the database. That would be version 3 with an automatic migration.
- `core/ui` holds 12 files, the most that the rules allow, so what is new there gets a subfolder.

## Part 3: the night on Android

- First `DailyDropWorker` with `MakeNightlyDesigns`, so that the vivo can try it for a night while the rest is built. Then the switch in Settings and the notification.
- `FolderRulesTest` and `conventions.md` learn that the worker's name stays.
- **Decide in the plan:** what happens to the night's designs when Feed has to start again because of changed tastes. And where `MakeNightlyDesigns` goes, because `usecase/` of `:domain:generation` has 12 files after part 1.
- **At the end:** the vivo for AC-19.

## Part 4: the night on an iPhone

- `BGProcessingTask` calls the same `MakeNightlyDesigns`, and the switch and the notification come to iOS. Kotlin registers the job too, so the Swift code stays as it is.
- `IosProjectRulesTest` learns the two new keys in `Info.plist`.
- **Decide in the plan:** what the switch does on a simulator, where iOS refuses the job.
- **At the end:** the brief and the history are updated, with AC-21 as an open point.
- **Later, with an iPhone and a signing team:** a night on the charger, and whether iOS leaves the model enough memory in the background.

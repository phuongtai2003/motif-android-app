# Milestone 10 parts

Status: Approved

Criteria are in `requirements.md`, shared decisions in `plan.md`, the screens in `design.md`. After each part both apps build and `./gradlew check` passes. Each part runs in its own worktree and branch, and is planned just before it is built.

| Part | Goal | Completes | Depends on | Size | Status |
|---|---|---|---|---|---|
| 1 | Four app icons | AC-20 to 22 | Nothing | Small | Done, a real phone waits |
| 2 | Vague beside full | AC-5 to 7 | Nothing | Small | Done |
| 3 | Remix in Customize | AC-8 to 14 | Nothing | Medium | Done |
| 4 | Compose export | AC-1 to 4 | Part 2 | Big | Done |
| 5 | Practice | AC-15 to 19 | Part 2 | Big | Done |
| 6 | SwiftUI export | AC-23 to 26 | Part 4 | Big | In work |

Parts 1, 2 and 3 can run at the same time, and so can 4 and 5 after part 2. Each part is useful on its own. The milestone is done when all six are.

## Part 1: four app icons (F16)

One pull request.

- **Try first:** two icons on the emulator and on two launchers, with the old version installed before. Does the icon stay on the home screen, does the app list show Motif once, does the nightly job still run? If the home screen loses the icon, show the developer before going on.
- **Then:** the entries in the manifest, three more icon sets for iPhone, `AppIcon` in the stored appearance, and the group in Appearance.
- **At the end:** 10 minutes on a real Android phone, asked for then.

## Part 2: vague beside full (F10)

One pull request.

- The list of details and the vague prompt in `:domain:design`, the buttons "Full" and "Vague" in the Prompt sheet and in Customize, and the three other designs.
- **Decide in the plan:** the words for each detail, because part 5 scores them.

## Part 3: remix (F8)

Two pull requests:

1. The request, the reader and the checks in `:domain:generation`, `addRemix` and the versions in the repository. Hidden. It starts with better wording for "calmer" on a computer, and ends with AC-12.
2. The panel in Customize with its versions, all states, and both platforms.

- **Decide in the plan:** what Customize does with the marks of two panes when another version is shown, and how the panel behaves while the keyboard is open in a low window.

## Part 4: Compose export (F7)

Three pull requests:

1. The exporter with colors, shapes, panel, page and the blocks for reading, and the tests that compile the exported files. Hidden.
2. The blocks with numbers and for touching, two blocks in a row, and the three templates. Hidden.
3. "Code" in the Prompt sheet and in Customize.

- **Try early:** two blocks in one row, blur behind a panel, and the longest design, because its code goes through the clipboard.
- **Decide in the plan:** whether the exported test files live in `:core:render` or in a test module of their own, because of the build time.

## Part 5: practice (F9)

Two pull requests:

1. `:domain:practice` and `:data:practice`: word list, score, reading with Gemma, version 5 of the database, and which design comes next. Ends with AC-16. Hidden.
2. `:feature:practice` and the fourth place in the bar and the rail, with all states on both platforms.

- **Decide in the plan:** how many words the list holds, and where it lives, in Kotlin or as a file.
- **At the end:** 10 minutes on a real Android phone for AC-13 and a look at Practice there, asked for then. After that the brief and the history are updated.

## Part 6: SwiftUI export (F7)

Three pull requests:

1. The exporter for SwiftUI with its values, panel, page and the blocks for reading, and the check that compiles the exported files on a Mac. Hidden.
2. All other blocks and the three templates. Hidden.
3. "SwiftUI" beside "Compose" in the Prompt sheet and in Customize.

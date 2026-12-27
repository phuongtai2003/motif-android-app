# Milestone 4 parts

The milestone is too big for one pull request: four new modules, a new database, a new destination, and changes to Feed, Detail and the app's shell. It is cut into six parts. Each part is cut again into small pull requests, stacked on each other, as in Milestone 3. The plan of a part names its pull requests for good. The lists below are a first cut.

A part is planned just before it is built, because the parts before it change the code it builds on.

## Overview

| Part | Goal | Depends on | Size | Status |
|---|---|---|---|---|
| 1 | The designs live in an encrypted database | Nothing | L | Built, tested and security tested on 26 December 2026 |
| 2 | The 4:5 cell, Save, and Library with "Saved", behind a bar or a rail | 1 | L | Built, tested and security tested on 26 December 2026 |
| 3 | Two panes on a wide window, and Detail on a foldable | 2 | M | Built, tested and security tested on 26 December 2026 |
| 4 | Collections | 2. Built after 3, because its screens are panes too | M | Built, tested and security tested on 26 December 2026, in sixteen pull requests |
| 5 | Presets, locks and Shuffle | 2. Built after 4, because both change Detail | L | Built, tested and security tested on 27 December 2026, in eleven pull requests |
| 6 | The final test and the docs | 1 to 5 | S | Built, tested and security tested on 27 December 2026, in six pull requests |

Parts 3, 4 and 5 don't need each other, but all three change Detail or the app's shell. So they are built one after the other, the one with the most unknowns first.

## Part 1: the encrypted database

Goal: the 10 sample designs are read from an encrypted Room database, and the app looks the same as before.

Build:
- The new libraries: Room 3, SQLCipher and `androidx.sqlite`.
- `:core:database`: the entities and DAOs of `designs`, `collections` and `collection_designs`, the schema file of version 1, the passphrase with its key in the Android Keystore, and the encrypted open.
- `RoomDesignRepository` in `:data:design` in place of the repository in memory. The sample recipes become the first content of the database.
- The database error screen with "Start fresh", as a third start screen of the app.
- The keep rule for R8, and the check that the native library is aligned for 16 KB pages.
- Architecture rules: who may name Room, SQLCipher and the Keystore.
- The start time of the app before the database, measured once, for AC-41.

Leave out: the save button, Library, the new cell, the bar, collections on the screen. The two collection tables exist and stay empty.

Touches: `:core:database` (new), `:data:design`, `:domain:design`, `:core:testing`, `:app`, `:architecture-tests`, `gradle/libs.versions.toml`, `build-logic`.

Completes: AC-1, AC-2, AC-3, AC-5, AC-6, AC-7, AC-9, AC-10.

Also shows, before its part: AC-8 with `smoke.yaml` on the release build, because a missing keep rule only shows there.

Hidden by: nothing to hide. Feed and Detail look and work as before.

Done when: on the emulator, Feed shows the 10 designs after a new install and after a restart, the database file does not start with `SQLite format 3`, `smoke.yaml` passes on the debug and on the release build, and a damaged passphrase file leads to the error screen and "Start fresh" to a new database.

Pull requests, as built:

| Name | Holds |
|---|---|
| 1a | The libraries, `:core:database` with entities, DAOs, the schema file and DAO tests. Nothing uses it yet |
| 1b | The passphrase, the Keystore key, the encrypted open and the keep rule |
| 1b-2 | The architecture rules of the database |
| 1c | The open at the start of the app, the database error screen and "Start fresh". Feed still reads from memory |
| 1d | `RoomDesignRepository`, the first content, and Feed and Detail on the database |
| 1e | The docs, every check again from scratch, and the reports. The checks on the emulators ran with 1c and 1d |

## Part 2: the cell, Save and Library

Goal: the user saves a design in Feed or in Detail and finds it in Library, which is reached by a bar or a rail.

Build:
- `DesignPreview` in `:core:render`, `StickerToggleButton` in `:core:designsystem`, and `:core:ui` with `DesignGrid` and the 4:5 cell. Feed uses it.
- Save in the domain and the data layer: the mark, and the copy of a changed design with its parent.
- The save button of a cell and of Detail, with the snackbars of Detail.
- `NavigationSuiteScaffold` in `:app` with Feed and Library, the rule for bar or rail, and one back stack for each destination in `Navigator`.
- `:feature:library:api` and `:feature:library:impl` with "Saved" and its tag filter. The view switch shows "Collections" only from part 4 on.
- A new flow: save a design, find it in Library, restart, find it again.

Leave out: panes, collections, the long-press menu, locks and Shuffle. A wide window still shows one pane.

Touches: `:core:ui` (new), `:feature:library` (new), `:core:render`, `:core:designsystem`, `:core:navigation`, `:domain:design`, `:data:design`, `:feature:feed:impl`, `:feature:detail:impl`, `:app`, `.maestro`.

Completes: AC-11, AC-12, AC-13, AC-14, AC-21, AC-22, AC-23, AC-46, AC-47 and AC-50. AC-47 passes without its sentence about the long press, which part 4 shows (decision 16 of `requirements.md`). It also changes AC-5: the error screen gets "Try again" (decision 13).

Also shows, before its part: the half of AC-4 and AC-30 that is about saved designs, and AC-8 with the new save flow on the release build.

Hidden by: the view switch of Library is not drawn while there is only one view. Nothing else is unfinished.

Done when: the new flow passes on the emulator, every Feed picture is recorded again with the new cell, and the existing flows pass with the bar.

Pull requests, as planned in `plan-part-2.md`:

| Name | Holds |
|---|---|
| 2a | The plan documents, and "Try again" on the database error screen |
| 2b | Save in domain and data: the mark, the copy with its parent, the result of a write |
| 2c | `StickerToggleButton`, four icons, `TitleBadge`, and `DesignPreview` |
| 2d | `:core:ui` with `DesignGrid`, the 4:5 cell with its save button, and `AtLeastColumns` |
| 2e | Feed on `DesignGrid`, with Save. Every Feed picture again. One measurement of a scroll |
| 2f | Save in Detail, with its snackbars |
| 2g | `:feature:library` with "Saved". It can't be reached before 2i |
| 2h | The tag filter of "Saved" |
| 2i | The back stack of each destination, the bar and the rail |
| 2j | The save flow, the docs, every check from scratch and the reports |

## Part 3: two panes and the foldable

Goal: on a window from 840 dp wide, Feed or "Saved" sits beside Detail, and Detail follows the fold of a foldable.

Build:
- The adaptive libraries. `ListDetailSceneStrategy` in `:app`, with Feed and "Saved" as left panes and Detail as the right pane.
- The widths of the left pane: 400, 600 and 800 dp. First step: show that the library can set them. If not, an own small scene strategy.
- The first design is selected by itself. The selected cell has its outline. The right pane without a design shows "Pick a design".
- Detail without a Back button as a pane, and its layout for a foldable that is half open.
- The place for the opt-in of the adaptive library that `ExperimentalRulesTest` allows.
- A foldable emulator, with the developer's OK, and one run on it.

Leave out: collections and locks. The collection screen becomes a pane in part 4.

Touches: `:app`, `:core:navigation`, `:core:ui`, `:feature:feed:impl`, `:feature:library:impl`, `:feature:detail:impl`, `:architecture-tests`, `gradle/libs.versions.toml`.

Completes: AC-24, AC-25, AC-26, AC-27, AC-28.

Also shows, before its part: AC-29 without the locks, and the pictures of AC-31 for Feed, "Saved" and Detail.

Hidden by: nothing to hide.

Done when: screenshot tests hold Feed and "Saved" with Detail at 840, 1280 and 1600 dp, one run on a wide emulator window shows two panes and a turn keeps the selected design, and one run on the foldable emulator shows the design above the fold.

Pull requests, as planned in `plan-part-3.md`:

| Name | Holds |
|---|---|
| 3a | The plan documents, the pane libraries, the rule for one or two panes, and the scene strategy with the tests that prove it. The app does not use it yet |
| 3b | The selected cell of `DesignGrid`, the first design selected by itself, and the two new functions of `Navigator` |
| 3c | Feed and "Saved" select a design, with their pictures as panes |
| 3d | Detail as a pane, without a Back button, with its pictures as a pane |
| 3e | Detail around the fold of a foldable that is half open |
| 3f | The panes turn on: the strategy in `NavDisplay`, the rail beside Detail, the pictures of the shell |
| 3g | The panes flow, the docs, every check from scratch, the runs on the emulators and the reports |

## Part 4: collections

Goal: the user groups saved designs in collections.

Build:
- Collections in the domain and the data layer: make, rename, delete, put a design in and take it out, the rule for names.
- The "Collections" view of Library with its floating button, and the view switch.
- The collection screen with its menu, as a left pane on a wide window.
- The sheet "Add to collection", the name dialog, the delete dialog and the "Remove from saved" dialog.
- The long-press menu of a cell, and "Add to collection" in the top bar of Detail.
- A new flow: make a collection, put a design in, restart, find it again.

Leave out: locks and Shuffle.

Touches: `:core:model`, `:core:database`, `:domain:design`, `:data:design`, `:core:navigation`, `:core:designsystem`, `:core:ui`, `:feature:library`, `:feature:feed:impl`, `:feature:detail:impl`, `:core:testing`, `:app`, `:architecture-tests`, `.maestro`.

Completes: AC-4, AC-15, AC-16, AC-17, AC-18, AC-19, AC-20, AC-30.

Hidden by: 4e1, 4e2, 4g1, 4g2, 4g3 and 4h1 can't be reached when they are merged. Between 4f and 4h2 a collection can be made and filled, but not looked at.

Done when: the new flow passes on the emulator, and a release build shows an open collection again after Android ended the process.

Pull requests, as planned in `plan-part-4.md`:

| Name | Holds |
|---|---|
| 4a | The plan documents, `CollectionId`, the three nav keys, and the shell with the tests that prove it: a sheet over one and two panes, and Back from a collection. "Pick a design" waits |
| 4b | `CollectionDao` with its tests. The schema does not change |
| 4c | Collections in the domain: the repository, the name rule, two use cases, the fake |
| 4d | Collections in the data layer, and the number of collections of each design |
| 4e1 | Three icons and the name dialog. Nothing opens it yet |
| 4e2 | The sheet "Add to collection". Nothing opens it yet |
| 4f | The long-press menu of a cell, the "Remove from saved" dialog, and Feed and "Saved" open the sheet |
| 4g1 | `FittingTitle` in the design system, and the ViewModel of a collection. Nothing uses it yet |
| 4g2 | The screen of a collection, with Rename and Delete. Nothing opens it yet |
| 4g3 | The pictures of a collection in eight sizes, and a bar with room for two lines of a long name |
| 4h1 | The ViewModel of "Collections". Nothing uses it yet |
| 4h2 | The view switch, and the "Collections" view with "New collection". From here a collection can be looked at |
| 4h3 | The pictures of "Collections" in eight sizes. One look on the emulator |
| 4i | "Add to collection" and the "Remove from saved" dialog in Detail |
| 4i2 | One Back closes the sheet, and a failed delete or remove says so. From the look on the emulator and your answers to it |
| 4j | The collections flow, the docs, every check from scratch and the reports |

## Part 5: presets, locks and Shuffle

Goal: in Detail the user locks what to keep and shuffles the rest within a style and a color tone.

Build:
- `presets.json` in `:data:design` with the 7 styles and 7 tones of the brief, its reader, and the types in `:domain:design`.
- The shuffle in `:domain:design`: locks, the pick of a style and a tone, the template of the same type, the contrast rule, the tags.
- In Detail: the Template card, the lock of each row and of each panel, the Shuffle button and its snackbar.
- Save after a shuffle keeps the new tags and the template.
- The size pictures of Detail, recorded again with the locks.
- Two fixes from part 2 (decision 17 of `requirements.md`): the title of a cell no longer breaks inside a word at 200% font size, and `saveCopy` answers `Failed` for a stored component type it does not know.
- A fix from part 3 (decision 34): a grid keeps its place after a turn.

Leave out: the feel sliders, the taste profile and more palettes (Milestones 5 and 8).

Touches: `:domain:design`, `:data:design`, `:feature:detail:impl`, `:core:designsystem`, `:core:ui`, `:core:testing`, `:architecture-tests`, a test of `:app`, `.maestro`.

Completes: AC-33, AC-34, AC-35, AC-36, AC-37, AC-38, AC-39, AC-45, AC-48, AC-49, and with its pictures and tests AC-29, AC-31 and AC-32.

Hidden by: nothing to hide. 5a to 5e change no screen. 5f shows the Shuffle button, which works with the locks of a new design. 5g shows the locks.

Done when: 100 shuffles for each template with random locks pass, a flow locks the colors, shuffles and finds the colors unchanged, and a slider drag is measured once on the emulator's release build.

Pull requests, as built. The number is the one on GitHub:

| Name | Holds |
|---|---|
| 5a, #175 | The plan documents, the preset types with their rules, `presets.json` and its reader |
| 5b, #176 | The shuffle with locks in the domain, with its use case |
| 5b2, #177 | 100 shuffles of each sample design with the real templates and presets |
| 5c, #178 | `saveCopy` answers `Failed` for a component type it does not know |
| 5d, #179 | Three icons, and own colors for `StickerToggleButton` |
| 5e, #180 | The locks and Shuffle in the state and the ViewModel of Detail. No screen changes |
| 5f, #181 | The Shuffle button. From here Shuffle works |
| 5g, #183 | The lock of each row and each panel, the Template card, and the shuffle flow |
| 5h, #184 | The title of a cell gets smaller, down to 9 sp, before it breaks inside a word |
| 5i, #185 | A grid keeps its place after a turn |
| 5j, #186 | The 48 dp test of "Try again", the runs on the emulators, the docs, every check from scratch and the reports |

## Part 6: the final test and the docs

Goal: the whole milestone is shown to work, and the docs say what was built.

Build:
- Every unit, screenshot and architecture test and every flow again from scratch.
- The flows on the release build.
- On the vivo, with the developer's OK: the start time, a scroll of Feed, a drag of a slider, and the database with a StrongBox key.
- `docs/motif.md`, `docs/project-overview.md` and `.claude/rules/conventions.md`.
- The test report and the security report of the milestone.
- Three extras that the developer asked for on 27 December 2026 (decision 49 of `requirements.md`): a collection name refuses invisible characters, `shuffle.yaml` checks that Shuffle changed the prompt, and `appearance.yaml` sets its default picks itself.

Leave out: other new code, except fixes that the reports ask for.

Touches: `docs`, `.claude/rules`, `.maestro`, and for the name rule `:domain:design` and `:feature:library:impl`.

Completes: AC-8, AC-40, AC-41, AC-42, AC-43, AC-44, AC-51.

Hidden by: nothing to hide.

Done when: the test report has a result for every criterion, and the security report has no open problem that must be fixed.

Pull requests, as planned in `plan-part-6.md`:

| Name | Holds |
|---|---|
| 6a | The plan documents, and a collection name that refuses invisible characters |
| 6b | `shuffle.yaml` fails when the prompt is the same before and after Shuffle |
| 6c | `appearance.yaml` sets its default picks itself |
| 6d | The three docs, read against the code |
| 6e | Every check from scratch, the thirteen flows, the block on the vivo, the two reports of the milestone, and the numbers in the docs |

## What each criterion belongs to

| Part | Criteria |
|---|---|
| 1 | AC-1, AC-2, AC-3, AC-5, AC-6, AC-7, AC-9, AC-10 |
| 2 | AC-11, AC-12, AC-13, AC-14, AC-21, AC-22, AC-23, AC-46, AC-47, AC-50 |
| 3 | AC-24, AC-25, AC-26, AC-27, AC-28 |
| 4 | AC-4, AC-15, AC-16, AC-17, AC-18, AC-19, AC-20, AC-30 |
| 5 | AC-29, AC-31, AC-32, AC-33 to AC-39, AC-45, AC-48, AC-49 |
| 6 | AC-8, AC-40, AC-41, AC-42, AC-43, AC-44, AC-51 |

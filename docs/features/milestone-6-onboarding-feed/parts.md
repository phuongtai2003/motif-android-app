# Milestone 6 parts

Status: Agreed by the developer on 29 December 2026. Offered were: these six parts, onboarding before Feed, or four bigger parts.

The milestone is too big for one pull request: four new modules, a second version of the database, a new start of the app, and changes to Feed, Library, Detail and Settings. It is cut into six parts. Each part is cut again into small pull requests of about 400 changed lines, without pictures and generated files, stacked on each other as in Milestones 4 and 5. The plan of a part names its pull requests for good. The lists below are a first cut.

A part is planned just before it is built, because the parts before it change the code it builds on. The layer folders are merged before part 1, and the places below are named by them.

Two rules hold for every part:

- **Both apps stay whole.** After each part both apps build, `./gradlew check` passes, and every flow passes on both platforms.
- **Nothing half done can be reached.** A new screen gets its way in only when it is complete.

## Overview

| Part | Goal | Depends on | Size | Status |
|---|---|---|---|---|
| 1 | The material: 21 palettes, the theme texts and the words for names | Nothing | S, about 4 pull requests | Built on 29 December 2026 in four pull requests. The test report and the security report say ready |
| 2 | Feed reads pages, has the type bar and grows with "Quick mix" | 1 | L, 17 pull requests | Built on 29 December 2026: the 15 of the plan, one for faster flows and one for the problems of the review. The test report and the security report say ready |
| 3 | The app learns from saves and "Not for me", and old designs go away | 2 | M, about 7 | To do |
| 4 | Onboarding, from Welcome to a Feed in the user's taste | 3 | L, about 13 | To do |
| 5 | Tastes in Settings, and a fresh Feed on request | 4 | M, about 6 | To do |
| 6 | The measurements on the vivo, the final test and the docs | 1 to 5 | S, about 3. About 5 more if AC-36 asks for saved pictures | To do |

**Why this order:** the palettes and texts come first, because every new design needs them and because the developer's reading should hold nothing up. Feed comes second, because it holds the biggest risk and because onboarding ends in it. The app learns before onboarding, because both write to the same new table. Settings reuses the screens of onboarding, so it comes after it.

## What the app does between the parts

| After part | A new install | An existing install |
|---|---|---|
| 1 | As today: "Choose a model", then the ten samples | As today. Shuffle in Detail also uses the 14 new palettes |
| 2 | "Choose a model", then Feed fills itself with 20 designs. No samples | The samples stay, first in Feed. "Quick mix" adds new designs after them |
| 3 | The same. "Quick mix" follows saves and "Not for me" a little | The same. Unsaved designs older than 30 days go away, also the samples |
| 4 | Welcome, the steps, "Choose a model", then Feed in the user's taste | Welcome once. After the last step Feed starts again. After "Skip" it stays |
| 5 | As the requirements say | As the requirements say |

- **Feed without tastes makes sense.** In parts 2 and 3 no taste is stored. Every tag then has the same weight and the sliders are in the middle. That is what the requirements ask for after "Skip", so no code is written only for the time in between.
- **After part 4 the tastes can't be changed yet.** Part 5 brings Settings > Tastes. No text of onboarding promises it before.

## Database

**One new version, 2, in part 3.** Its table `tag_weights` is used at once by saves and "Not for me". Part 4 adds the picks to the same table. Part 2 needs no change: `feedId`, `position`, `componentType` and `hiddenAt` are in version 1.

Version 2 has to hold what parts 4 and 5 need too, so the plan of part 3 checks this list before the schema file is written:

- Picked and learned are stored apart, for each tag and its kind.
- A design knows whether its save was counted. Without that, AC-15 can't be kept for a save from before this version or from before a "Reset". This may need a new column.
- An index for the type filter, if a test shows that it helps.
- Nothing for saved pictures: `thumbnailPath` is in version 1.

## Folders

`FolderRulesTest` allows 12 production files in one folder and source set. Counted on `project/layer-folders-6-shared`:

| Folder | Files today | This milestone | What to do |
|---|---|---|---|
| `core/testing` | 12 | At least one fake of the tastes | **Passes 12.** Split it by subject, such as fakes and fixtures, in a small pull request of its own at the start of part 2. 61 files import from it |
| `core/designsystem/component` | 9 | `ChoiceChips` in part 2. `PickCard`, `IconSticker`, `EdgeSafeSlider`, its helper `SystemGestures` and the text sizing in part 4. That is 15 | **Passes 12.** In part 4 the slider and its helper start a folder `slider/`, and the text sizing starts a folder `text/`, to which `FittingTitle` moves. `component/` then has 11 |
| `domain/design/model` | 10 | The types of the theme texts and of the words | At most 12, and then full. The types of the tastes go into `:domain:taste` |
| `core/ui` | 9 | One or two files for the paged grid | Fits, with little room left. The footer goes into `component/` of Feed |

No other folder of today comes near 12. In `:feature:onboarding:impl` each screen gets its own folder from the start.

## Part 1: palettes, texts and words

Goal: the material for new designs is in the app, and the developer has read it.

Build:
- The 14 new palettes in `presets.json`, with `PresetsFileTest` and the list in 6.8 of the brief.
- A file with the theme texts beside `presets.json`, its types and its reader: 6 sets for each of the 12 themes on the sample card and on the buttons, and 6 for the music player card. The 114 words of the names.
- `docs/theme-texts.md`, written and compared by a test, and the test in `:core:render` that draws the 13 sheets on request.

Leave out: everything that uses the texts and the words. No screen shows them yet.

Touches: `data/design/assets`, `:data:design`, `:domain:design`, `:core:render` (tests), `docs`.

Completes: AC-39, AC-40, AC-43.

Hidden by: nothing to hide. Only Shuffle in Detail changes, with more colors.

Done when: the tests of AC-39 and AC-40 pass, the 13 sheets are drawn, and the developer has read the texts and words. To try: Shuffle in Detail shows new colors.

Pull requests:

| Name | Holds |
|---|---|
| 1a | The plan documents, and the 14 palettes |
| 1b | The types, the reader and the rules of the texts and words, the test that draws the sheets, and the 6 sets of the music player card |
| 1c | **The one to read:** the texts of the 12 themes, the words and `docs/theme-texts.md`, with the 13 sheets on the developer's computer. The tests of these texts and of the document are the only code |
| 1d | The end of the part: every check, and the reports |

Part 2 can be built on top of 1c while the developer reads. A changed text changes no code.

## Part 2: a Feed that grows

Goal: Feed fills itself, shows one type or all, and grows by 20 designs with each "Quick mix".

**The probe comes first, before the plan of this part.** It needs nothing of part 1, so it can run while the developer reads the texts. It runs in a copy outside the repository, on Android and on iOS: 200 designs, scroll to 150, turn, come back from Detail, and end the process. It answers whether the grid keeps its place while Paging drops pages.

- **If it does,** `maxSize` is 100, as in 4.2 of the brief.
- **If not,** `maxSize` is left out. Pages that were read then stay in memory, and an index means the same design as before. AC-28 holds with it, and AC-22 too, because pages are still read one by one.
- **The end of the process is only looked at.** No criterion asks for the place after it. The result goes into the plan.

Build:
- The Paging libraries, a paged read of Feed with the type filter, and `DesignGrid` for pages. Library keeps its list.
- The type bar with `ChoiceChips`, moved from Library.
- `:domain:taste` with the combo picker, the position by feel, the press by energy, and the plan of a page. The values come from the same rules as Shuffle. Shuffle in Detail does not change.
- "Quick mix" with its footer: ready, working, error and "Retry".
- An empty Feed or type fills itself. **In the same pull request the samples stop going into a new database.** They stay as test data of `:data:design`, so `docs/sample-prompts.md` stays too.
- The flows, see "Flows" below.
- One measurement of a Feed scroll on the emulator, as an early sign for AC-36.

Leave out: stored tastes, learned weights, "Not for me", the delete after 30 days, a Feed that starts again.

Touches: `:core:testing`, `:core:database` (queries only), `:domain:design`, `:data:design`, `:domain:taste` (new), `:core:ui`, `:core:designsystem`, `:feature:feed:impl`, `:feature:library:impl`, `:shared`, `:architecture-tests`, `gradle/libs.versions.toml`, `.maestro`.

Completes: AC-16, AC-17, AC-18, AC-19, AC-20, AC-21, AC-22, AC-23, AC-24, AC-25, AC-28, AC-29, AC-41.

Also shows, before its part: AC-26 for a quick mix, AC-32 for a new install, and AC-35 for the pictures of Feed.

Hidden by: nothing to hide. Until "Quick mix" works, its footer is not drawn.

Done when: on a new install Feed shows 20 designs, "Quick mix" adds 20 without moving the others, "Buttons" shows and adds only buttons, and a turn keeps the place after 100 designs. All of it works in airplane mode.

Pull requests:

| Name | Holds |
|---|---|
| 2a | `:core:testing` in folders. Only moves and imports |
| 2b | The plan documents, the libraries, and the paged read in the database and the repository. Nothing uses it yet |
| 2c | `DesignGrid` for pages, with its place |
| 2d | Feed on pages, still with the samples |
| 2e | `ChoiceChips` and the type bar |
| 2f | `:domain:taste` with the position by feel and the press by energy |
| 2g | The combo picker with its weights |
| 2h | The plan of a page: variety, theme texts and names |
| 2i | A page is stored in one go, and the use case for "Quick mix" |
| 2j | The footer. From here Feed grows |
| 2k | Feed fills itself, and the samples go. Every flow that breaks by it changes here |
| 2l | The pictures of Feed in all sizes, and the measurement |
| 2m | The end of the part: every check and flow, and the reports |

## Part 3: the app learns and cleans up

Goal: saves and "Not for me" change what "Quick mix" makes, and old unsaved designs go away.

Build:
- Version 2 of the database with an automatic migration, its schema file, and a migration test for Android and one for iOS.
- `:data:taste` with the learned weights. Use cases in `:domain:taste` join a save with its weights.
- All five view models that save go through them: Feed, "Saved", a collection, "Add to collection" and Detail, also for a saved copy.
- "Not for me" in the menu of Feed, with "Undo".
- The delete after 30 days, after the first frame. Feed leaves these designs out from its first frame on.
- A Detail or a kept place whose design was deleted shows Feed.

Leave out: the picks, and the button "Reset". The weight already counts a pick, but nothing stores one yet.

Touches: `:core:database`, `:data:taste` (new), `:data:design`, `:domain:taste`, `:domain:design`, `:core:ui`, `:core:testing`, `:feature:feed:impl`, `:feature:library:impl`, `:feature:detail:impl`, `:shared`, `:architecture-tests`.

Completes: AC-27, AC-30, AC-31, AC-32, AC-33.

Also shows, before its part: AC-15 without picks and "Reset".

Hidden by: nothing to hide.

Done when: an app with saved designs and collections of version 1 is updated and has all of them, a saved design and an old unsaved one are treated as AC-31 says, and "Not for me" hides a design that "Undo" brings back.

Pull requests:

| Name | Holds |
|---|---|
| 3a | The plan documents, version 2 and its migration tests |
| 3b | `:data:taste` and the learned weights |
| 3c | Every way to save teaches the app, and taking the save away takes it back |
| 3d | "Not for me" with "Undo", in one pane and two |
| 3e | The delete after 30 days |
| 3f | Detail and a kept place without their design |
| 3g | The end of the part: every check and flow, and the reports |

## Part 4: onboarding

Goal: the first start asks for the user's taste and ends in a Feed that matches it.

Build:
- The picks in the table of version 2, and the sliders, the step and the answers of "This or that" in DataStore.
- `:feature:onboarding:api` and `:feature:onboarding:impl`: Welcome, the five steps, and "Here's your taste".
- From Detail and Settings into the design system: `EdgeSafeSlider` and `IconSticker`. New there: `PickCard` and 12 icons.
- The fresh start of Feed: the new page and the leaving of the old designs are one write. The wish for it is stored, so that "Retry" and the next start can try again.
- The new start screen in `:shared`, before "Choose a model", with its nav keys for iOS.
- The new flow of AC-34.

Leave out: Settings > Tastes. The wish is set only by the last step of onboarding.

Touches: `:feature:onboarding` (new), `:domain:taste`, `:data:taste`, `:data:design`, `:core:designsystem`, `:core:testing`, `:feature:detail:impl`, `:feature:settings:impl`, `:feature:feed:impl`, `:shared`, `:architecture-tests`, `settings.gradle.kts`, `.maestro`, `scripts/frame_times.py`.

Completes: AC-1, AC-2, AC-3, AC-4, AC-5, AC-6, AC-7, AC-8, AC-9, AC-10, AC-11, AC-34.

Also shows, before its part: AC-26 for the first page after onboarding, and AC-35 for the pictures of onboarding.

Hidden by: no screen leads to onboarding until 4l.

Done when: the new flow goes in airplane mode from Welcome to 5 matching designs and to a Feed that grows, on Android and on iOS. An existing install sees Welcome once, and "Skip" leaves its Feed as it was.

Pull requests:

| Name | Holds |
|---|---|
| 4a | The plan documents, and the parts that move into the design system, with the two new folders |
| 4b | `PickCard` and the 12 icons |
| 4c | The picks, the sliders and the step: types, rules and storage |
| 4d | The two modules, the frame of the steps, Welcome and "Themes" |
| 4e | "Style" and "Color tone" with the sample card |
| 4f | "Feel" |
| 4g | The pairs and what an answer changes, without a screen |
| 4h | The screen "This or that" |
| 4i | "Here's your taste" with its line and 5 designs |
| 4j | The last step stores 20 designs, and Feed starts again |
| 4k | The pictures of all steps in all sizes |
| 4l | Onboarding turns on: the start screen, the nav keys, the flows and `frame_times.py` |
| 4m | The end of the part: every check and flow, and the reports |

One risk for the plan: after an update Android may bring back the saved back stack, and it starts with Feed. `rememberSavedBackStack` takes the start screen only when nothing was saved. This comes from reading the code and was not tried. Try it early, or Welcome may not show on the first start after the update (AC-1).

## Part 5: Tastes in Settings

Goal: the user changes the tastes, asks for a fresh Feed, starts over or resets what the app has learned.

Build:
- The row "Tastes" in Settings, its overview, and the four screens with the content of the steps. They live in `:feature:onboarding:impl`, because one `impl` module can't use another. Settings opens them by a nav key.
- A changed taste, "Fill Feed again" and "Reset" set the wish of part 4. "Start over" sets it with its last step.
- The snackbar and "Retry" when a fresh start can't be written.
- The two icons for Tastes and Feel.

Leave out: a type bar or paging in Library, and Feed days.

Touches: `:feature:onboarding`, `:feature:settings:impl`, `:feature:feed:impl`, `:domain:taste`, `:data:taste`, `:core:designsystem`, `:shared`.

Completes: AC-12, AC-13, AC-14, AC-15, AC-26, AC-35, AC-42.

Hidden by: the row "Tastes" comes in with the last screen.

Done when: a changed style gives a new Feed in that style, "Fill Feed again" gives 20 new designs at the top of "All", and "Reset" leaves saves and collections as they are.

Pull requests:

| Name | Holds |
|---|---|
| 5a | The plan documents, the overview "Tastes" and its nav keys. Nothing opens it yet |
| 5b | The four screens |
| 5c | "Start over" and "Reset", with their questions |
| 5d | "Fill Feed again", and a fresh start that fails |
| 5e | The row in Settings turns it on, with the pictures in all sizes |
| 5f | The end of the part: every check and flow, and the reports |

## Part 6: the measurements, the final test and the docs

Goal: the whole milestone is shown to work, and the docs say what was built.

Build:
- On the vivo, with the developer's OK: the scroll of Feed (AC-36), and the cold start of the build from before part 1 and of the final build, in one session (AC-37).
- Every check from scratch, and every flow on both platforms.
- An update over the build from before part 1, with saved designs and collections, on Android and on a simulator.
- `docs/motif.md`, `docs/project-overview.md` and `.claude/rules/conventions.md`.
- The test report and the security report of the milestone.

**Only if AC-36 stays below 90% after its retry:** saved pictures of the cells, in this part and before the final test. A first cut has about 5 pull requests: how to take a picture on Android and on iOS, the files and their delete with the design, the cells of Feed, the cells of Library, and the second measurement. The first step tries whether the blur of Haze is in the picture on Android. No new version of the database is needed.

The measurement comes here and not after part 2, because a Feed full of blur needs the picks of part 4. The emulator run in part 2 gives an early sign.

Leave out: other new code, except fixes that the tests ask for.

Touches: `docs`, `.claude/rules`. With saved pictures also `:core:render`, `:core:ui`, `:data:design` and `:domain:design`.

Completes: AC-36, AC-37, AC-38.

Hidden by: nothing to hide.

Done when: the test report has a result for every criterion, and the security report has no open problem that must be fixed.

Pull requests:

| Name | Holds |
|---|---|
| 6a | The plan documents, and the measurements with their numbers |
| 6b | The three docs, read against the code |
| 6c | Every check and flow from scratch, and the two reports of the milestone |

## Flows

No flow is changed twice for the same reason. Each file changes in one part only, apart from the shared start.

| Part | What changes |
|---|---|
| 2 | The flows that name a sample stop doing it, and read the name of a design from the screen instead. These are the nine of the requirements and `turn-ios.yaml` with `shared/assert-same-detail.yaml`, which name "Lemon Press" and "Concrete Hour". `start-fresh-ios.yaml` then looks for a Feed that filled itself. The shared start gets a name that fits both parts, such as `shared/start-in-feed.yaml`, so all eleven flows that use it get their new line here |
| 4 | The shared start also taps "Skip" on Welcome, in one file. `choose-model.yaml` goes through Welcome first. `engine-reuse.yaml` and `model-benchmark.yaml` get the shared start, because they have none today and Welcome also shows on a device with a model. The new flow of AC-34 comes in. `frame_times.py` learns to leave Welcome |

- **Flows with fixed values need more than a new name.** `blur.yaml` expects a blur of 24 dp, `slider.yaml` corners of 32 dp, `shuffle.yaml` the colors of "Tidal Glass", and `slider-ends.yaml` fixed heights. With a random design they have to set or read their values first.
- **`frame_times.py slider` needs a title.** The developer's phone may still have "Tidal Glass". On a new install, pass the title of a design that is there.
- `.claude/rules/flows.md` changes together with the flows.

## What each criterion belongs to

| Part | Completes | Number | Shows before its part |
|---|---|---|---|
| 1 | AC-39, AC-40, AC-43 | 3 | |
| 2 | AC-16, AC-17, AC-18, AC-19, AC-20, AC-21, AC-22, AC-23, AC-24, AC-25, AC-28, AC-29, AC-41 | 13 | AC-26, AC-32, AC-35 |
| 3 | AC-27, AC-30, AC-31, AC-32, AC-33 | 5 | AC-15 |
| 4 | AC-1, AC-2, AC-3, AC-4, AC-5, AC-6, AC-7, AC-8, AC-9, AC-10, AC-11, AC-34 | 12 | AC-26, AC-35 |
| 5 | AC-12, AC-13, AC-14, AC-15, AC-26, AC-35, AC-42 | 7 | |
| 6 | AC-36, AC-37, AC-38 | 3 | |
| All | | 43 | |

Three criteria end later than most of their code: AC-15 names "Reset", AC-26 names the fresh start from Settings, and AC-35 asks for every new screen. All three are complete in part 5.

## Decisions to check

1. **Feed comes before onboarding.** The other order was looked at: onboarding right after part 1. It shows the new start sooner. But its last step needs the combo picker and the stored page, so part 2 would move into it. And without a Feed that grows, the picks would change only one page. The biggest risk would also come last.
2. **The app learns in a part of its own.** It could join part 2, which would then have about 20 pull requests. It could join part 4, but then the migration of saved designs would sit in the same part as a new start of the app.
3. **The samples go in part 2, not in part 4.** Feed fills itself from then on, so a new install needs none.
4. **`:core:testing` is split in part 2.** Part 1 adds nothing there.

## Open for the plans

- **Which designs are in Feed after a fresh start.** Taking the highest `feedId` is not safe: when all newer designs were deleted after 30 days, older saved ones would come back into Feed. Part 4 decides how they leave.

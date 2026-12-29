# Milestone 6: tastes, onboarding and the paged Feed

Status: Clarified

## Summary

Today a new install opens "Choose a model" and then a Feed with the same ten sample designs for everybody. The app knows nothing about the user's taste, and Feed never grows.

After this milestone the app asks for the user's taste in a short visual journey, shows 5 designs that match it, and fills Feed with designs in that taste. Feed gets a bar of component types, reads its designs in pages, and grows by a page when the user taps "Quick mix". Saves and "Not for me" teach the app what the user likes.

It is for the developer, who is the app's only user, on Android and on iOS. The brief is `docs/motif.md`: section 11 row 6 (line 1288), F1 and F2 (lines 112 to 123), 4.1, 4.2, 6.8 and section 9.

No model is asked. Every design of this milestone comes from the presets and from shuffle, also in airplane mode with no model on the phone.

All questions are answered. The answers are under "Decisions".

## Flow

Main path, a new install:

1. The user opens the app and sees Welcome, with a component to press and the buttons "Start" and "Skip".
2. The user picks 1 to 5 themes, then 1 to 3 styles, then 1 to 3 color tones. From the step "Style" to the step "Feel" a sample card stays on screen and changes with each pick.
3. The user moves three sliders: Calm to Energetic, Soft to Sharp, Airy to Compact.
4. "This or that" shows two designs, five times. The user taps the one they prefer, or skips the round.
5. "Here's your taste" shows a one-line summary and 5 designs. A tap on a part of the summary opens its step again.
6. "Choose a model" follows, as today. The user downloads a model or taps "Not now".
7. Feed shows one page of 20 designs. The first 5 are those of step 5, and the other 15 were made together with them.
8. The user scrolls to the end and taps "Quick mix". 20 more designs appear at the end, and nothing above them moves.
9. The user taps "Buttons" in the bar. Only buttons show, and "Quick mix" now adds only buttons.
10. The user saves one design, and says "Not for me" to another after a long press. The next "Quick mix" follows both a little.

Other paths:

- **Skip on Welcome:** no pick is stored, every tag has the same weight, the sliders stay in the middle, and "Choose a model" follows if it was never answered. Onboarding does not come again. An empty Feed then fills itself with one page.
- **The app is closed in the middle:** the next start opens the same step with the picks made so far.
- **An existing user after the update:** sees Welcome once. "Choose a model" does not come again when it was answered. After the last step Feed starts again with 20 new designs (decision 11). After "Skip" Feed looks as before the update: the sample designs that are still there come first, and "Quick mix" adds new ones after them. Saved designs and collections are untouched in every case.
- **Tastes changed later:** Settings > Tastes has the themes, styles, color tones and feel as separate screens, with "Start over" and "Reset everything I've taught Motif". The next time Feed shows, it starts again with the new tastes (decision 11).
- **A fresh page without a new taste:** Settings > Tastes also has "Fill Feed again". After a yes Feed shows with 20 new designs, and the designs that were not saved leave it (decision 18).
- **A type with no designs:** the app fills it with one page at once.
- **A quick mix that can't be written,** for example because the storage is full: the footer says so and has "Retry". Designs that were written stay. When Feed was to start again, the designs of before stay too, and a snackbar says so.
- **Wide window:** Feed is the left pane, as today. The first design is selected by itself, and new designs at the end don't change the selection.
- **The database can't be opened:** the error screen of Milestone 4 comes first, before onboarding.

## Acceptance criteria

Onboarding:

- **AC-1** Given a new install, or the first start of an existing install after the update, when the app starts, then Welcome shows, with "Start", "Skip" and the text "Your choices stay on this phone. No account needed."
- **AC-2** Given the steps Themes, Style and Color tone, then they offer the 12 themes, 7 styles and 7 tones of 4.1. "Continue" is off below 1 pick. At the maximum (5, 3 and 3) no further option can be picked until one is taken away.
- **AC-3** Given the steps 2 to 6, then each shows progress dots and a Back button, and Back keeps the picks.
- **AC-4** Given the steps Style, Color tone and Feel, when the user picks an option or moves a slider, then the sample card (`sampler_01`) shows it at once. "Calm to Energetic" changes only the press, so there the next press of the card shows it, and a sticker beside the slider plays the same motion once when the slider is let go.
- **AC-5** Given any step, when the app is ended and opened again, then the same step shows with the picks that were made. In "This or that" the round starts again.
- **AC-6** Given "This or that", then it shows 5 pairs. The two designs of a pair have the same template and differ in one thing that can be seen: style, color tone, or the slider "Soft to Sharp" or "Airy to Compact". "Calm to Energetic" is not asked, because two designs that stand still would look the same. At least one pair holds a style or a tone that the user did not pick.
- **AC-7** Given a tap on a design of a pair, then the preferred style or tone gets 0.5 learned weight, or the slider moves 0.1 to the preferred side and stays between 0 and 1. Given "Skip" in this step, then the answers so far count and the pairs that are left change nothing. Given a round that is done again, after Back or a restart, then only the answers of the last round count.
- **AC-8** Given "Here's your taste", then a line names the picks and 5 designs show. Each has a picked style, a picked tone and a radius and spacing that follow the sliders (AC-17). Any two of the 5 differ in template, palette or style. A tap on a part of the line opens its step, and the way back shows 5 new designs. The 5 stay the same after a turn.
- **AC-9** Given the last step or "Skip", then "Choose a model" shows if it was never answered, and Feed follows it. Given the last step, then the 5 designs of AC-8 and 15 more are written in one go, and the 5 are the first of Feed, also on an existing install (decision 11). The 5 are not written before that.
- **AC-10** Given only the smallest number of picks and a skipped "This or that", then onboarding takes at most 10 taps and no typing.
- **AC-11** Given a selected option, then it is marked by more than color, has at least 48 x 48 dp to the touch, and a test reads its name, role and state as a screen reader gets them. Given system animations are off, then the steps change without a transition.

Tastes in Settings:

- **AC-12** Given Settings > Tastes, then the user can change themes, styles, tones and feel, each on its own screen and with the limits of AC-2. The overview says that a change starts Feed again and that designs which were not saved leave it. A change is stored at once, and the last pick of a list can't be taken away. Designs that exist don't change. Given a changed taste, when Feed shows the next time, then it starts again with one page in the new taste: the designs of before leave Feed, the unsaved ones are deleted after 30 days (AC-31), and the saved ones are in Library (decision 11). The same page has "Fill Feed again", "Start over" and "Reset everything I've taught Motif" (AC-42, AC-13, AC-14).
- **AC-13** Given "Start over" and a yes, then the steps 2 to 5 run again, with nothing picked and the sliders in the middle. The new picks replace the old ones after step 5. Given a way out before that, then the old picks stay. The learned weights stay in both cases.
- **AC-14** Given "Reset everything I've taught Motif" and a yes, then the picks and the learned weights are gone and the sliders are in the middle. Saves and collections stay, and Feed starts again as in AC-12.

Weights and the combo picker:

- **AC-15** Given a tag, then its weight is `max(0.1, 1 + (10 if picked) + learned)` (decision 10, the brief has 3). A save adds 1 to `learned` for each theme, style and tone of the design, and taking the save away takes the 1 back. This holds for each way to save: a cell, Detail, a saved copy and "Add to collection". Given a save from before this milestone or from before a "Reset", which added nothing, then taking it away takes nothing back. "Not for me" takes away 0.25, and its "Undo" gives it back.
- **AC-16** Given 1,000 combinations with a fixed random seed, then 80% (plus or minus 4 points) follow the weights and the others are picked evenly. This holds for the style, the tone and, for a template with theme texts, the theme. The template is picked evenly (decision 12), and never the one of the design before when the chosen type has more than one.
- **AC-17** Given a new design, then `radius` and `space` are inside the range of its style, at most 15% of that range away from the slider's position, and then rounded to a whole number. The press follows the energy table of 6.8. The recipe passes the validator with no repair, so its text has a contrast of at least 4.5 to 1.
- **AC-18** Given a new design, then its template and its component type belong together, its source is `SHUFFLE`, and its tags name its style, its tone and the theme of its texts. A music player card always has the theme `music`.
- **AC-19** Given a page of 20 designs, then the style and the tone of each are picked first (AC-16), and repeats are avoided only inside them. So no two have the same template, palette and style, and none has the template and palette of one of the last 30 designs, while the picked tone and the chosen type have another choice. When they have none, the pair of template and palette that was used longest ago comes again. One tone runs out after 9 designs in "All", 6 in "Cards" and 3 in "Buttons". A quick mix always adds 20 designs.

Feed:

- **AC-20** Given Feed, then a bar above the grid shows "All" and one chip for each component type that has a template. Today these are "All", "Cards" and "Buttons". One chip is selected at a time, "All" at the start, and it is marked by more than color.
- **AC-21** Given a selected type, then the grid shows only that type, and "Quick mix" adds only that type. The selected type stays after a turn of the device.
- **AC-22** Given Feed with 200 designs, then it reads pages of 20 and does not load all 200 at the start. A scroll to the end reaches every one of them.
- **AC-23** Given the end of the designs, then a footer over all columns shows "Quick mix" and no other button. A tap adds 20 designs at the end, and the designs on screen stay where they are. A second tap while it works adds nothing.
- **AC-24** Given a scroll to the end without a tap, then no design is made.
- **AC-25** Given a Feed or a selected type with no design, then one page of designs is made at once. So the grid is never empty while the database can be written.
- **AC-26** Given a quick mix that can't be written, then the footer says so and shows "Retry", and the app goes on. The same holds for the first page after onboarding. Given a Feed that was to start again (AC-12, AC-14, AC-42) while designs of before are in it, then these stay, a snackbar says so too, and "Retry" tries the whole fresh start again.
- **AC-27** Given a long press on a design in Feed that is not saved, then the menu also has "Not for me". A tap hides the design from Feed and shows a snackbar with "Undo", which puts it back in its place. Given two panes and the design open on the right, then it stays open there, no cell has the outline, and the outline comes back with "Undo".
- **AC-28** Given a turn, a fold, a new window size or a return from Detail, then the grid shows the design that was at its top before, also after 100 designs.
- **AC-29** Given two panes, then the rules of Milestone 4 for the selected design still hold (AC-25 and decisions 20 and 21 there).

Existing data:

- **AC-30** Given a database of version 1 with saved designs, copies and collections, when the new version opens it, then each saved design, each collection and its content is still there. A test for Android and one for iOS show it, and the schema file of version 2 is in the repository.
- **AC-31** Given designs that are older than 30 days, then those that are not saved and are not the parent of a saved design are deleted, after Feed showed its first frame. Feed leaves them out from its first frame on, so nothing disappears while the user looks. Every other design stays in the database.
- **AC-32** Given a new install or "Start fresh", then no sample designs are put into the database. Given an existing install, then the samples that are there are treated as any other design of Feed (AC-9, AC-12, AC-31), and they don't come back after they are deleted.
- **AC-33** Given a Detail or a place kept by the system whose design was deleted, then the app shows Feed and does not crash.

The project:

- **AC-34** Given airplane mode and no model, then a new install goes from Welcome to 5 designs that match the picks and to a Feed that grows with "Quick mix". A new flow shows it on Android and on iOS.
- **AC-35** Given every new screen, then pictures hold it at 360, 600 and 1280 dp wide, at 915 x 412 landscape and at 200% font size, in light and dark mode, and no text or control is cut. The sample card is beside the options when the window is at least 600 dp wide or under 480 dp high, and the content is at most 1000 dp wide (4.3 of the brief).
- **AC-36** Given the release build on the test phone and a Feed with 100 designs, made with only the styles glassmorphism and futuristic picked, which blur and so cost the most, and given that "Not for me" has hidden every design of another style in the part that the script scrolls, then `scripts/frame_times.py feed` finds at least 90% of the frames within 32 ms. This number decides about saved pictures (decision 7). With 90% or more nothing is built. With less, after one retry, saved pictures of the cells are built in this milestone, and the measurement runs once more.
- **AC-37** Given the release build on the test phone, then the cold start is measured before and after this milestone in one session, and the test report holds both medians.
- **AC-38** Given the end of the milestone, then `./gradlew check` passes, every flow passes on both platforms, and `docs/motif.md`, `docs/project-overview.md` and `.claude/rules/conventions.md` say what was built.

Texts and palettes:

- **AC-39** Given the file of theme texts, then each of the 12 themes has 6 sets for the sample card and 6 for the buttons, and the music player card has 6 sets of its own. A test shows that each set has exactly the slots of its template, that no text is empty, has a line break or is longer than the slot allows, and that no set is there twice. A second test keeps `docs/theme-texts.md` equal to that file, with one numbered row for each set.
- **AC-40** Given `presets.json`, then each of the 7 tones has 3 palettes, no two are the same, and the text of each has a contrast of at least 4.5 to 1 with every style.
- **AC-41** Given a new design, then its name has two words, the first from a list for its tone and the second from a list for its theme (decision 13). No word has more than 8 letters.

Extras of the design phase:

- **AC-42** Given Settings > Tastes, when the user taps "Fill Feed again", then a question says that designs which were not saved leave Feed and can't be found again. Given "Cancel", then nothing changes. Given a yes, then Feed shows at its top with "All" selected and starts again with one page in the taste of now, as in AC-12: the designs of before leave Feed, the unsaved ones are deleted after 30 days (AC-31), and the saved ones are in Library. The picks, the sliders and the learned weights stay. Given a changed taste for which Feed was going to start again anyway, then it starts again once, with one page. Given a page that can't be written, then AC-26 holds.
- **AC-43** Given the theme texts, when the developer reads them in the pull request, then 13 sheets show every set drawn on its template: one sheet for each theme with its 6 sets on the sample card and on the buttons, and one for the 6 sets of the music player card. Each set is drawn in the sans font and in the mono font, which is the widest, and has the name of its row in `docs/theme-texts.md`, such as "travel 3". The sheets are drawn only on request, are not in the repository, not in the app and not among the pictures that `verifyRoborazziDebug` compares.

## Constraints

- **The layer folders are merged first** (decision 1). New code goes into `model/`, `repository/`, `rule/`, `usecase/` and `di/` in the domain, and into the folders of that plan elsewhere.
- **A folder holds at most 12 production files.** `domain/design/model/` starts with 10, so it has room for two. The types of the tastes go into the new module `:domain:taste`.
- Everything stays on this phone. No network, no account.
- Saved designs, collections and the parents of saved designs are never deleted or changed by this milestone.
- Domain modules may use `androidx.paging`. Only `:core:database` names Room, so `room3-paging` goes there. Data modules can't depend on each other, so a use case in the domain joins designs and weights.
- A new way to store a shuffled design keeps the template and its component type together (`docs/project-overview.md:603`).
- No code writes a log (`DatabaseRulesTest`).
- DataStore and picture files are not encrypted. The brief says to ask before that changes (line 82).
- `emulator-5554` holds the model file, so no clear and no uninstall there. Every use of the vivo needs the developer's OK.
- **The flows change.** Eleven flows answer "Choose a model" first, and nine name the sample "Tidal Glass", which a new install no longer has: `blur`, `collections`, `panes`, `save`, `shuffle`, `slider`, `slider-ends`, `smoke` and `start-fresh-ios`. They need a new shared start and must stop naming a sample. `turn-ios.yaml` and `shared/assert-same-detail.yaml` name other samples. `choose-model.yaml`, `engine-reuse.yaml`, `model-benchmark.yaml` and `scripts/frame_times.py` break once Welcome exists. `parts.md` says which part changes each of them.
- **The length of a theme text** is the one of its slot in the manifest: title 24, body 64 and action 16 characters for the sample card, label 20 and secondary 20 for the buttons, title 24 and subtitle 32 for the music player card. By calculation the texts of all buttons then fit on one line in a cell, also in the wide mono font. A title takes up to two lines and a body up to three.
- **The developer reads the theme texts once,** in the pull request that adds them and before it is merged. The builder writes them, in English like the sample designs, with no real brand or person. They are about 370 short texts. The developer reads them in `docs/theme-texts.md` and on the sheets of AC-43.
- **The look of the 14 new palettes** was shown in the design phase on 29 December 2026 (decision 16). Their values are in `design.md`. `PresetsFileTest` expects exactly one palette for "neon" today and changes with them, and so does the list in 6.8 of the brief.

## What belongs here and what does not

Line 360 of the brief gives the parts of 4.2 to "Milestones 6 and 8" and does not split them. This is the split, from the rows 6 and 8 of section 11:

| Part | Milestone | Why |
|---|---|---|
| Type bar, paging, "Quick mix", never empty, footer with an error | 6 | Row 6. None of it needs a model |
| `ComboPicker`, weights, "Not for me" | 6 | Row 6, and line 422 names Milestone 6 |
| Delete after 30 days | 6 | Line 1233 names Milestone 6 |
| "Load more" with Gemma, progress, Cancel, pause in the background, battery and heat | 8 | Row 8, and decision 5. All of it is about slow work of the model |
| Nightly job, notification | 8 | Row 8 |
| Feed days, "seen", History | 8 | Decision 6 |
| Saved pictures of cells (thumbnails) | 6 if the measurement of AC-36 asks for them, otherwise 8 | Decision 7 |

Older documents hand more work to a milestone whose number has changed since. Checked one by one:

| Hand-over | From | Belongs to |
|---|---|---|
| Template and type kept together, delete after 30 days, position by feel and the 15% | Milestone 4 | This milestone (AC-17, AC-18, AC-31) |
| Typed text in the saved state and in the log, time limit of a reply, a waiting Delete of a model, Qwen with several templates | Milestones 3 and 4 | Milestone 7. All of them need a request to the model |

## Where the brief disagrees with itself or with the code

| # | Places | The problem | Handled by |
|---|---|---|---|
| 1 | `docs/motif.md:115` and `:331`, `Shuffle.kt:79` | The first designs must match the picks. Shuffle keeps the texts or takes the template's default texts, so a theme changes nothing that can be seen, and half of the grid would say "Midnight Player" or "Weekend Plans" | Decision 2, AC-39 |
| 2 | `:1125` and `presets.json` | The same template with nearly the same colors as one of the last 30 designs is invalid. There are 3 templates and 7 palettes, so 21 combinations. With one picked tone there are 3 | Decision 4, AC-19. With 21 palettes there are 63, and 9 with one tone |
| 3 | `:390` | "At most twice per page" needs 10 templates and there are 3. The brief gives no rule for fewer | AC-16, AC-19 |
| 4 | `:861` and `:1291` | More palettes come "before the end of Phase 1", which is Milestone 9. The Feed that needs them comes now | Decision 4 |
| 5 | `:360`, `:424`, `:1288` | The footer always has "Load more" and "Quick mix". Row 6 names only "Quick mix". Without the model both would do the same | Decision 5 |
| 6 | `:149` and `:869`, `Shuffle.kt:98` | Shuffle in Detail picks any style and tone at random. 6.8 says shuffle stays near the sliders | Decision 8: the rule of 6.8 is for new designs only |
| 7 | `:836` and `:867`, `Shuffle.kt:96` | Feel picks a position inside the range of the style, but no style has a range for the press, and the energy table never gives `linear`. Shuffle picks `linear` too | Assumption: the energy table is right for new designs |
| 8 | `:115`, `:332` and the enum `OnboardingStep` | F1 ends with 5 designs. 4.1 ends with "Choose a model", which is no step | AC-9: "Choose a model" stays its own screen after the last step |
| 9 | `:396` and `DatabaseRulesTest` | "Log each start" of generation, but no code may log | Milestone 8. Nothing here generates |
| 10 | `:1211` and F5 | "Save the thumbnail again when its tokens change". A stored design never changes | Nothing to build |
| 11 | `:1233`, `EncryptedDesignStorage.kt:51` | The delete can empty the table, and the next start then puts the samples back | AC-32 |
| 12 | `:115` and `:1262` | Feed shall match the picks, but a pick only raises a weight from 1 to 4. With one picked tone only 35% of the new designs get it | Decision 10: a pick adds 10, so it is 55% |
| 13 | `:869` and `presets.json` | 15% of a narrow range holds no whole number. "Brutalist" has corners from 0 to 2, and a slider at one quarter allows 1.2 to 1.8 | AC-17: the value is rounded after the 15% |
| 14 | `:1125`, `:1264` | Avoiding the last 30 designs would push the picks away: one tone has 9 pairs of template and palette, so other tones would have to fill the rest | AC-19: the taste comes first, then the variety |
| 15 | `Recipe.kt`, `CellTitle.kt` | A design needs a name, which its cell and Detail show. Theme texts fill only the slots | Decision 13, AC-41 |

## Feasibility

**Verdict: feasible, on Android and on iOS.** The three parts that were in doubt on iOS ran in the simulator on 29 December 2026, in a copy of `main` outside the repository. One risk is left: the place of the grid when Paging drops pages.

| Need | What we found | OK, risk or blocked |
|---|---|---|
| Paging on iOS | `paging-common`, `paging-compose` and `paging-testing` 3.5.3 are stable and have files for `iosarm64` and `iossimulatorarm64` on Google's Maven. They build with the Kotlin and Compose versions of the project | OK |
| Room with Paging on iOS | `room3-paging` 3.0.3, the version of the project's Room. The DAO needs `@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)`. A test on the encrypted driver read 65 designs in pages, and 33 with the type filter | OK, tried |
| A paged grid on iOS | The grid of the project with `collectAsLazyPagingItems` went from 20 to 60 items on a scroll. The test itself ended red: its last check looked for a cell that had already scrolled away | OK, loading was seen |
| 20 at the start | With `initialLoadSize = 20` and `prefetchDistance = 10`, 40 designs were read at once in the test. That still meets AC-22 | OK |
| The place of the grid | `DesignGrid` takes a list and saves its place as an index. With `maxSize = 100` and no placeholders, Paging drops pages, and an index then means another design | **Risk.** The first probe of the plan: 200 designs, scroll to 150, turn, and end the process. Fallback: no `maxSize` |
| New table `tag_weights` | Version 2 with an automatic migration kept a saved design and its collection on iOS | OK on iOS, tried. Android was not tried |
| A thumbnail on iOS | `rememberGraphicsLayer()` and `toImageBitmap()` gave a picture of 540 x 675 px, and the background blur is in it. As WebP it has about 11 KB, as PNG about 31 KB | OK, tried in the simulator |
| A thumbnail on Android | The API exists. Whether the blur of Haze is in the picture was not tried | Risk, only if AC-36 asks for saved pictures |
| Start time | The vivo needs 420 ms and the limit is 300 ms, which the developer accepted in Milestone 5. The check for onboarding reads DataStore at the start, and the delete waits for the first frame | Risk, measured by AC-37 |
| Tokens from tastes | `presets.json`, its reader, the validator and shuffle exist. The position by feel is new | OK |

**New libraries, all named in the brief and approved by the developer (decision 9):** `androidx.paging:paging-common`, `paging-compose` and `paging-testing` 3.5.3, and `androidx.room3:room3-paging` 3.0.3.

**New modules:** `:domain:taste`, `:data:taste`, `:feature:onboarding:api` and `:feature:onboarding:impl`.

## Tech choices

| Decision | Options | Recommended | Why |
|---|---|---|---|
| Where the fill lives | `:domain:generation`, as line 500 says for `FillFeedPage`; `:domain:taste` | `:domain:taste` | It asks no model. In Milestone 8 `FillFeedPage` can call it when there is no model |
| Where picks are stored | Room, as section 9 says; DataStore with the sliders | Picks and learned weights in Room, sliders and step in DataStore | The brief says so, and Room is encrypted |
| Database change | Automatic migration; written by hand | Automatic | One new table and at most a new index. It worked in the trial |
| Shuffle | One function for Detail and Feed; two | One set of rules for values, with the feel as an optional input | One place decides what a valid design is |
| Lists of Library | Paging; the list of today | The list of today | Library is small, and 4.2 asks for paging only in Feed |

## Out of scope

- Every call of the model, "Load more", the nightly job and the notification (Milestone 8).
- Create and typed requests (Milestone 7).
- More templates and whole screens (Milestone 9).
- Feed days, "seen" designs and History (Milestone 8, decision 6).
- A change of Shuffle in Detail (decision 8).
- Saved pictures of cells, unless AC-36 asks for them (decision 7).
- Paging in Library, and a type bar in Library.
- Encryption of DataStore.
- An iPhone. The iOS app is shown on simulators only.

## Assumptions

- After "Skip" on a new install "Choose a model" shows, because it was never answered. Otherwise it would show at the next start.
- The samples end with this milestone, as decision 6 in "Decisions to check" of `docs/features/milestone-4-library/plan-part-1.md` says. A saved sample stays.
- After "Start fresh" on the database error screen the picks are gone, the sliders stay, and Feed fills itself with one page. Onboarding does not run again, and Settings > Tastes is the way back.
- "Not for me" is only in Feed. A saved design does not offer it.
- Without a rule in the brief: a pair needs a second style or tone, so with one pick the other side is one that was not picked.
- New designs follow the energy table, so they never get `linear`. The user can still pick it in Detail.
- Tags of a template that are no theme, style or tone, such as "calm", get no weight.
- A template without theme texts brings texts of its own with one fixed theme, as the music player card does. So a new template of Milestone 9 works before it has theme texts.
- The 6 sets of the music player card are its default, the four of the sample designs and one new one.
- The sets of a theme take turns, so one comes again only after the other five.
- The sample card shows a text of the first picked theme, and the style and the tone that were picked last.
- Back of the phone goes one step back in onboarding, and leaves the app on Welcome.
- Another type in the bar starts at the top of its designs. After a restart "All" is selected.
- "Undo" goes with its snackbar. After that a hidden design can't come back to Feed, and it is deleted after 30 days. A hidden design that is still open on the right can be saved and is then in Library.
- A "Not for me" that can't be written leaves the design in Feed and says so in the snackbar.
- Shuffle in Detail also uses the 14 new palettes, because it reads the same file. When it changes the template, the theme tag stays although the texts are those of the new template.
- Feed starts again once, when it shows the next time, also after several changes in Settings. When the tastes are the same as before by then, nothing happens, unless "Fill Feed again" was confirmed. "All" is selected again.
- The old designs leave Feed only together with the new page. When that can't be written, they stay, and the footer says so with "Retry".
- "Fill Feed again" stores the wish for a fresh start, the same one that a changed taste stores. So both together lead to one fresh start, and when the app is ended before the new page is written, the next start of Feed makes it.
- "Fill Feed again" works without any pick, then with the same weight for every tag. It asks also when every design in Feed is saved.
- The rule about the last 30 designs (AC-19) also counts designs that left Feed, so a fresh page differs from the one before.
- A wish that can't be stored changes nothing. The app stays on "Tastes" and says so in a snackbar.
- A design that is open on the right stays there when Feed starts again, by decision 20 of Milestone 4.
- On a foldable that is half open, onboarding does not lay itself around the fold.
- A copy that Save makes from Detail is not part of Feed, as today. Its save counts for the weights.
- The delete after 30 days counts from `createdAt`, also for the samples of an existing install.
- "About a minute" is checked by the number of taps (AC-10), not with a clock.

## Decisions

1. **The layer folders are built and merged before this milestone starts.** By the developer on 29 December 2026. Offered were: layer folders first, Milestone 6 first, "it is done elsewhere", or drop the layer folders. On that day the plan `docs/features/layer-folders/plan.md` was not built, and no branch held the move.
2. **The designs get handwritten texts for each theme.** By the developer on 29 December 2026. Offered were: written texts per theme, the default texts of the templates, or no step "Themes" until Milestone 7. There are about 6 short sets for each of the 12 themes, for the sample card and the buttons. The music player card keeps music texts. The developer reads the texts once. (AC-18, AC-39)
3. **An existing install sees onboarding once, with "Skip".** By the developer on 29 December 2026. Offered were: yes, once, or no, with Settings > Tastes as the only way in. "Choose a model" does not come again when it was answered. (AC-1, AC-9)
4. **Each tone gets 3 palettes now.** By the developer on 29 December 2026. Offered were: 3 palettes for each tone now, repeats until Milestone 9, or palettes and two or three more templates. That is 14 new palettes in `presets.json`. The rule about the last 30 designs becomes "avoid it while there is another choice". (AC-19, AC-40)
5. **The end of the grid has only "Quick mix".** By the developer on 29 December 2026. Offered were: only "Quick mix", both buttons, or only "Load more", filled by shuffle. "Load more" joins in Milestone 8. (AC-23)
6. **Feed days and History move to Milestone 8.** By the developer on 29 December 2026. Offered were: move them, or build them now. This replaces decision 4 of Milestone 4 as far as the time goes.
7. **Saved pictures of cells are measured first.** By the developer on 29 December 2026. Offered were: measure first, build them now as plain files, or build them now and encrypt them. The limit is the one of AC-36, so its number decides and nobody has to be asked again. If they are built, they are plain files, as section 9 of the brief says. This replaces decision 5 of Milestone 4 as far as the time goes. (AC-36)
8. **Shuffle in Detail stays as it is.** By the developer on 29 December 2026. Offered were: as it is, only the feel follows the sliders, or everything follows the tastes. The 15% rule of 6.8 is for new designs only. (AC-17)
9. **The four libraries may be added.** By the developer on 29 December 2026. Offered were: yes, or own code for paging. They are `paging-common`, `paging-compose`, `paging-testing` and `room3-paging`, in the versions under "Feasibility".
10. **A pick adds 10 to the weight of its tag.** By the developer on 29 December 2026. Offered were: add 10, add 3 as in the brief, or 4 of 5 designs use only picks. By calculation 55% of the new designs then have the picked tone with 1 pick, 71% with 2 and 80% with 3, and the same for styles. This replaces the 3 in section 9 of the brief. (AC-15, AC-16)
11. **Feed starts again when the tastes are new.** By the developer on 29 December 2026. Offered were: after onboarding and after each change in Settings > Tastes, only after onboarding and "Start over", or never. The unsaved designs of before leave Feed and can't be found again, because History comes in Milestone 8. The saved ones stay in Library. (AC-9, AC-12, AC-14, AC-32)
12. **Music player cards come as often as the other templates,** also without the pick "music". By the developer on 29 December 2026. Offered were: as often as the others, or only when the picker lands on the theme "music". (AC-16, AC-18)
13. **A new design is called by two words from short lists,** 6 for each tone and 6 for each theme, such as "Velvet Harbor". By the developer on 29 December 2026. Offered were: two words from lists, one fixed name for each set of texts, or the main text of the design. The developer reads the words together with the theme texts. (AC-41)
14. **The themes are cards with an icon.** By the developer on 29 December 2026. Offered were: cards with an icon and the name, or plain chips. They need 12 new icons. (AC-2)
15. **The type bar stays while Feed scrolls.** By the developer on 29 December 2026. Offered were: it stays, or it scrolls away as the chips of Library. (AC-20)
16. **Warm, cool, earthy and mono get one dark palette each.** By the developer on 29 December 2026, with the picture of all 21 palettes on the screen. Offered were: one dark palette each, or only light ones in these tones. The values are in `design.md`. (AC-40)
17. **The theme texts are also shown as pictures for the read-through.** By the developer on 29 December 2026. Offered were two extras, this one and the one of decision 18, and the developer wants both in this milestone. The pictures are only for the review and not in the app. (AC-39, AC-43)
18. **Settings > Tastes gets a button "Fill Feed again".** By the developer on 29 December 2026. Offered as in decision 17. It gives a fresh page without a change of taste, and the designs that were not saved leave Feed. (AC-42)

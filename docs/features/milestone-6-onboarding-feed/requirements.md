# Milestone 6: tastes, onboarding and the paged Feed

Status: Clarified

The app asks for the user's taste, shows 5 matching designs and fills Feed in that taste. Feed gets a type bar, pages and "Quick mix". Saves and "Not for me" teach the app. No model is asked, and everything works in airplane mode. The look is in `design.md`, the order in `parts.md`.

## Flow

1. Welcome, then themes, styles, color tones and three sliders. A sample card shows each pick.
2. "This or that", five pairs, can be skipped.
3. "Here's your taste": a summary and 5 designs. A tap on a part opens its step.
4. "Choose a model", as today, then Feed with 20 designs. The 5 come first.
5. "Quick mix" at the end adds 20 more, also for a chosen type only.

Other ways:

- **Skip on Welcome:** no picks, equal weights, sliders in the middle. An empty Feed fills itself.
- **Closed in the middle:** the same step comes back with its picks.
- **An existing install:** sees Welcome once. After the last step Feed starts again, after "Skip" it stays. Saved designs are untouched.
- **Tastes changed in Settings:** Feed starts again the next time it shows.
- **The database can't be opened:** the error screen comes first.

## Acceptance criteria

Onboarding:

- **AC-1** Welcome shows on a new install and once after the update, with "Start", "Skip" and "Your choices stay on this phone. No account needed."
- **AC-2** Themes, Style and Color tone offer 12, 7 and 7 options with 1 to 5, 1 to 3 and 1 to 3 picks. "Continue" is off below 1. At the maximum nothing more can be picked.
- **AC-3** Steps 2 to 6 show progress dots and Back, and Back keeps the picks.
- **AC-4** The sample card (`sampler_01`) shows each pick at once. Energy changes only the press, so a sticker beside its slider plays the motion once.
- **AC-5** After a restart the same step shows with its picks. "This or that" starts again.
- **AC-6** "This or that" shows 5 pairs with the same template and one visible difference: style, tone, corners or space. At least one side was not picked. Energy is not asked.
- **AC-7** A choice gives the style or tone 0.5 learned weight, or moves the slider by 0.1 (0 to 1). "Skip" keeps the answers so far. Only the last round counts.
- **AC-8** "Here's your taste" names the picks and shows 5 designs with a picked style and tone. Any two differ in template, palette or style. They stay after a turn, and a changed step gives 5 new ones.
- **AC-9** After the last step the 5 and 15 more are stored in one go, and the 5 are first in Feed. "Choose a model" shows only if it was never answered.
- **AC-10** The shortest way takes at most 10 taps and no typing.
- **AC-11** A pick is marked by more than color, has 48 x 48 dp, and has a name, role and state. With system animations off, steps change without a transition.

Tastes in Settings:

- **AC-12** Settings > Tastes changes themes, styles, tones and feel, each on its own screen and stored at once. The last pick can't be taken away. A changed taste starts Feed again once, the next time it shows. The page says that unsaved designs then leave Feed.
- **AC-13** "Start over" asks, then runs steps 2 to 5 again. New picks replace the old ones only at the end. Learned weights stay.
- **AC-14** "Reset everything I've taught Motif" asks, then removes picks and learned weights. Saves and collections stay, and Feed starts again.
- **AC-42** "Fill Feed again" asks, then shows Feed at its top on "All" with 20 new designs in the same taste. Together with a changed taste Feed starts again only once.

Weights and new designs:

- **AC-15** Weight is `max(0.1, 1 + (10 if picked) + learned)`. A save adds 1 for the theme, style and tone of the design, however it is saved, and taking it away takes the 1 back. A save that was never counted takes nothing back. "Not for me" takes 0.25, and "Undo" gives it back.
- **AC-16** Of 1,000 combinations with a seed, 80% (plus or minus 4 points) follow the weights and the rest is even. Templates come evenly, never the same one twice in a row.
- **AC-17** `radius` and `space` stay in the range of the style, at most 15% of it from the slider's position, then rounded. The press follows 6.8 of the brief. The validator repairs nothing.
- **AC-18** Template and type belong together, the source is `SHUFFLE`, and the tags are style, tone and theme. A music player card has the theme `music`.
- **AC-19** Style and tone come first, and variety only inside them. No two designs of a page share template, palette and style, and none repeats template and palette of the last 30 while there is another choice. A quick mix always adds 20.
- **AC-41** A name is two words, one for the tone and one for the theme, each with at most 8 letters.

Feed:

- **AC-20** A bar shows "All" and one chip for each type with a template. One is selected, marked by more than color.
- **AC-21** The selected type filters grid and "Quick mix", and stays after a turn.
- **AC-22** With 200 designs Feed reads pages, not all at once.
- **AC-23** The footer has only "Quick mix". It adds 20 at the end, nothing on screen moves, and a second tap while it works does nothing.
- **AC-24** Scrolling makes no design.
- **AC-25** An empty Feed or type gets one page at once.
- **AC-26** A mix that can't be written shows an error with "Retry" in the footer. When Feed was to start again, the old designs stay, a snackbar says so, and "Retry" tries the whole fresh start.
- **AC-27** "Not for me" is in the menu of an unsaved design in Feed. It hides the design, and "Undo" in the snackbar brings it back to its place. An open Detail on the right stays.
- **AC-28** After a turn, a fold, a resize or a return from Detail the same design is at the top, also after 100.
- **AC-29** The rules for the selected design in two panes stay.

Existing data:

- **AC-30** After the update from database version 1 every saved design and collection is there. Tested on Android and iOS.
- **AC-31** Designs older than 30 days are deleted after the first frame, unless they are saved or the parent of a saved one. Feed leaves them out from its first frame.
- **AC-32** A new install gets no samples. Old samples are treated as any other design and never come back.
- **AC-33** A Detail or place whose design was deleted shows Feed.

Project:

- **AC-34** In airplane mode without a model, a new install goes from Welcome to 5 matching designs and a Feed that grows. Shown by tests of the ViewModels and by hand once on each platform.
- **AC-35** Pictures of each new screen at 360, 600 and 1280 dp, 915 x 412 and 200% font size, light and dark. Nothing is cut. The sample card is beside the options from 600 dp wide or under 480 dp high, and the content is at most 1000 dp wide.
- **AC-36** On the vivo with the release build, 100 designs in glassmorphism and futuristic scroll with 90% of the frames within 32 ms. With less, after one retry, saved pictures of the cells are built.
- **AC-37** The cold start is measured before and after the milestone in one session.
- **AC-38** `./gradlew check` passes and the docs say what was built.

Built in part 1:

- **AC-39** Each theme has 6 sets of texts for the sample card and for the buttons, and the music player card has 6. Tests check slots, length and repeats, and keep `docs/theme-texts.md` equal.
- **AC-40** Each tone has 3 different palettes with a text contrast of 4.5:1 in every style.
- **AC-43** On request a test draws the texts on 13 sheets.

## Constraints

- Saved designs, their parents and collections are never changed or deleted.
- Picks and learned weights are in Room, sliders and step in DataStore.
- Only `:core:database` names Room. A use case joins designs and weights, because data modules can't depend on each other.
- New modules: `:domain:taste`, `:data:taste`, `:feature:onboarding:api` and `impl`. New libraries: Paging 3.5.3 and `room3-paging` 3.0.3.
- Every use of the vivo needs the developer's OK.

## Details

- "Not for me" is only in Feed. After its snackbar is gone, the design can't come back. A failure leaves the design and says so.
- "Start fresh" removes the picks and keeps the sliders. Onboarding doesn't run again.
- A wish for a fresh start is stored, so the next start can make the page. When the wish can't be stored, nothing changes and a snackbar says so.
- Old designs leave Feed only together with the new page.
- A design that is open on the right stays open when Feed starts again.
- The sample card shows a text of the first theme, and the style and tone that were picked last.
- With one pick, the other side of a pair is one that was not picked.
- The 30 days count from `createdAt`.
- Back leaves the app on Welcome, and goes one step back elsewhere.
- Onboarding does not lay itself around a fold.

## Out of scope

Model calls, Load more, the nightly job, feed days and History (8), Create (7), new templates (9), Shuffle in Detail, and paging or a type bar in Library.

## Decisions

All by the developer on 29 December 2026.

1. Handwritten texts for each theme, and names of two words.
2. An existing install sees onboarding once, with "Skip".
3. Three palettes for each tone. Warm, cool, earthy and mono have one dark one.
4. The footer has only "Quick mix" until Milestone 8.
5. Saved pictures of cells only if AC-36 asks for them, as plain files.
6. Shuffle in Detail stays as it is.
7. A pick adds 10 to its weight, so 55% of new designs have the one picked tone.
8. Feed starts again when the tastes are new.
9. Music player cards come as often as the others.
10. Themes are cards with an icon. The type bar stays while Feed scrolls.
11. "Fill Feed again" gives a fresh page without a change of taste.

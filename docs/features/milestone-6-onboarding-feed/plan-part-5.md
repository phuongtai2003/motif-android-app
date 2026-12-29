# Milestone 6, part 5: Tastes in Settings, plan

Status: Built, the check by hand on iOS is open. The developer asked on 29 December 2026 to take the recommended options and reviews them later

Issue #323. After it, the user can change their taste in Settings, get a fresh Feed on request, start over, and reset what Motif learned.

## Criteria

AC-12 to AC-15, AC-26, AC-35 and AC-42. The look is in `design.md`, "Settings > Tastes".

## Approach

- **One use case makes each change.** `ChangeTaste(TasteChange)` checks the change against what is stored, stores the wish for a fresh Feed with it, and runs one change at a time, as `RateDesign` does for saves.
- **The four screens are one screen,** with the step in its nav key. They reuse the steps of onboarding. "Start over" has a ViewModel of its own that writes nothing before the end.
- **Feed looks for the wish each time it shows,** not only when its ViewModel starts.
- **The shape that lost:** `OnboardingViewModel` with a mode for each way in. It stores each pick at once, "Start over" must not, and the four screens have no steps.

## Signatures

```kotlin
// :core:database
TasteDao: observeTagWeights(): Flow<List<TagWeightEntity>>
          replacePicks(kindsOfAnswers, picks: List<TagWeightEntity>), forgetEverything(), each one transaction
          // forgetEverything empties tag_weights and design_lessons

// :domain:taste
interface TasteRepository {                               // new functions
    fun observePicks(): Flow<Picks>                       // no picks when the database can't be read
    suspend fun replacePicks(picks: Picks): TasteWriteResult   // and removes the answers. Learned weights stay
    suspend fun forgetEverything(): TasteWriteResult      // picks, answers, learned weights, lessons
}
interface TasteSettingsRepository { fun observeFeel(): Flow<Feel> }   // new function

sealed interface TasteChange {
    data class Toggle(val tag: Tag) : TasteChange
    data class Slide(val feel: Feel) : TasteChange
    data class StartOver(val picks: Picks, val feel: Feel) : TasteChange
    data object Reset : TasteChange
}
class OneTasteChangeAtATime { suspend fun <T> run(work): T }           // in rule/, a single, also the last parameter of StartFeedAgain
class ChangeTaste(tasteRepository, tasteSettingsRepository, oneAtATime) {   // a single
    suspend operator fun invoke(change: TasteChange): TasteWriteResult
}

// :feature:onboarding:api
enum class TastePart { THEMES, STYLES, TONES, FEEL }
@Serializable data object TastesNavKey : NavKey
@Serializable data class ChangeTasteNavKey(val part: TastePart) : NavKey
@Serializable data object StartOverNavKey : NavKey

// :feature:onboarding:impl
internal data class ShownTaste(options, picks, feel, sample?, styleSamples)   // at the root, made by DesignMaterial.shownTaste(picks, feel)
OnboardingUiState: `taste: ShownTaste` in place of its five fields, `picks` and `feel` stay as getters

changetaste/  ChangeTasteUiState(part, taste: ShownTaste?)
              Intent: Toggle(tag), ShowFeel(feel), KeepFeel, GoBack.  Effect: ShowSaveFailure, GoBack
startover/    StartOverUiState(step, taste: ShownTaste?, isFinishing), canContinue
              Intent: Toggle(tag), ShowFeel(feel), Continue, Back.  Effect: ShowSaveFailure, GoBack
tastes/       TastesUiState(picks: Picks?, feel, question: TasteQuestion?)
              enum TasteQuestion { FILL_AGAIN, START_OVER, RESET }
              Intent: Change(part), Ask(question), Dismiss, Confirm, GoBack
              Effect: ShowPart(part), ShowStartOver, ShowFeed, ShowFillFailure, ShowResetFailure, GoBack

// :feature:feed:impl
FeedIntent.Shown;  FeedEffect.ShowTop

// :core:designsystem, folder settings/
SettingsTopBar(title, onBack), SettingsRow(title, description, onClick, sticker), both moved from :feature:settings:impl
MotifIcons.Interests, MotifIcons.Tune, MotifIcons.Style
```

## Behavior

**`ChangeTaste`**
- One change at a time, and never cut off when its screen closes. `OneTasteChangeAtATime` is one lock for `ChangeTaste` and `StartFeedAgain`, so a change waits for a fresh start and the other way round.
- Order: the wish, then the change. When the wish can't be stored, nothing changes. When the change fails, the wish is taken back, unless it was there before.
- `Toggle` reads the stored picks. It does nothing, and answers `Written`, when the tag is the last pick of its kind or its kind is full. Unreadable picks are `Failed`.
- `Slide` does nothing when the feel is the one that is stored.
- `StartOver` and `Reset` store the sliders first, then the database. When the database fails, the sliders go back. `Reset` puts the sliders in the middle.
- After `Reset`, taking a save away takes nothing back, because its lesson is gone too.

**Feed**
- `FeedScreen` sends `Shown` when it is resumed (`LifecycleResumeEffect`), so not during a back gesture. `FeedViewModel` no longer looks for the wish in `init`.
- `Shown` and `StartAgain` without a wish change nothing, also not `mix`.
- After a fresh start Feed shows "All" from the top: new cells, `selectedType` null, and `ShowTop`. `FeedScreen` counts it as part of the `key` of the grid, and saves the counter with the place. When it fails, type and place stay.
- `StartFeedAgain` plans the page, takes the wish away, then writes the page. When the wish can't be taken away, the old designs stay. When the page can't be written, the wish comes back.
- A wish that is found during a mix waits for its end.

**The four screens** (`ChangeTasteScreen`)
- `SettingsTopBar` with "Themes", "Styles", "Color tones" or "Feel". Below it the body of `StepFrame` with the title of the step. No dots, no bottom bar.
- Picks are read with `observePicks`, so a mark shows when it is stored, and a failed one needs no way back. `ShowFeel` is local, `KeepFeel` stores. After a failure the stored feel shows again.
- Counter with one pick: "%1$s of %2$s picked. Keep at least one." Onboarding and "Start over" keep the counter they have.

**"Start over"**
- Starts without picks and with the sliders in the middle. Four dots, "Continue", on Feel "Done". Picks live only in the ViewModel: a turn keeps them, the end of the process doesn't, and the old taste is still there.
- Back goes one step back, on Themes back to Tastes. "Done" stores and goes back to Tastes. A failure says "Couldn't save your choice. Try again." and stays.
- Taps on "Continue" go through `withoutDoubleTaps`.

**Tastes**
- Description: "After a change, Feed starts again with new designs. Designs you didn't save leave it."
- Four `SettingsRow` with the texts of `design.md`. Stickers: Themes `Interests` cookie, Styles `Style` clover, Color tones `Palette` burst, Feel `Tune` cookie.
- Names in the order of the picks. Without picks "Nothing picked yet". Feel is `feelSummary`.
- "Fill Feed again" is a tonal button with "New designs, same tastes" as its second line.
- The question is in the state, so a turn keeps it. `Confirm` closes it first, so a second tap does nothing. "Reset" in its dialog has the color `error`.
- "Fill again" stores the wish, then shows Feed: in one pane as the only screen, in two panes with the open design beside it.
- The content is at most 600 dp wide, as in Settings.

**Settings:** first row "Tastes", "Themes, styles, colors and feel", with `Interests` in a cookie of `primaryContainer`.

## Steps

Six stacked pull requests on `milestone-6/4g-starts-with-welcome`. Each names #323. Check for each step: the tests of the changed modules. For each pull request also `spotlessApply`, `:architecture-tests:test`, and `koverVerify` of a changed domain or data module.

### 5a: a change of taste is stored
- [x] 1. `TasteDao`, `TasteRepository`, `TasteSettingsRepository`, their classes in `:data:taste` and fakes. T-1, T-2
- [x] 2. `TasteChange`, `ChangeTaste`, `TasteDomainModule`. T-3 to T-5

### 5b: Feed starts again when it shows
- [x] 3. `FeedContract`, `FeedViewModel`, `FeedScreen`. T-6, T-7

### 5c: shared parts
- [x] 4. Move without a change of looks: `SettingsTopBar` and `SettingsRow` to `:core:designsystem`. Icons `ic_interests`, `ic_tune`, `ic_style` (Material Symbols, `#FFFFFFFF`)
- [x] 5. `ShownTaste`. `StepFrame` gives its body to `component/SampleAndOptions.kt`, and `StepDots` gets its steps from the caller. `step/StepOptions.kt` draws the four steps of picks for all three screens. `namesOf` moves to `TasteNames.kt`

### 5d: change themes, styles, tones and feel
- [x] 6. `ChangeTasteNavKey`, `TastePart`, `NavKeys.ios.kt`, `NavKeysTest`, ABI dump. Contract, ViewModel, screen, preview, entry, Koin, `MotifApp.kt`. T-8, T-9, T-12
- [x] 7. `PictureLook` gets a dark twin of each size, and onboarding the pictures for it. T-13

### 5e: "Start over"
- [x] 8. `StartOverNavKey` and the same files. T-10, T-12

### 5f: the Tastes page
- [x] 9. `TastesNavKey` and the same files, with `tastes/component/TasteQuestions.kt`. T-11, T-12
- [x] 10. The row in Settings. T-14, T-15
- [x] 11. The line of `:feature:onboarding` in `docs/project-overview.md`, the ticks here and in `parts.md`. Says "Closes #323"

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-13, 14 | Picks, answers and saves / replaced / only the new picks in their order, learned stays. Forgotten / nothing left, lessons too | `TasteDaoTest`, `RoomTasteRepositoryTest` |
| T-2 | AC-12 | A pick, a slider / stored / the flows give the new value. Unreadable / no picks, middle | `RoomTasteRepositoryTest`, `DataStoreTasteSettingsRepositoryTest` |
| T-3 | AC-12 | Each change / made / stored, wish there. The last pick, a full kind, the same feel / nothing stored, no wish. The wish fails / nothing changed. The change fails / no wish, or the one from before | `ChangeTasteTest` |
| T-4 | AC-13, 14 | The database fails / start over, reset / the old sliders. The caller is cancelled / the change is whole | `ChangeTasteTest` |
| T-5 | AC-15 | A saved design / reset, then unsaved / weight 1. Saved again / 2 | `ChangeTasteTest` with `RateDesign` |
| T-6 | AC-12, 26, 42 | A wish while Feed waits / shown / one fresh page, "All". Shown again / no second one. Two reasons / one fresh start. Failed / type stays, snackbar, "Retry" and the next show try again. No wish / `mix` as before | `FeedViewModelTest` |
| T-7 | AC-26, 42 | Feed scrolled down on "Cards" / fresh start / first new design at the top, "All" selected. Paused and resumed / asks again. A page that can't be written / "Retry" in the footer | `FeedScreenTest` |
| T-8 | AC-12 | Each part / opened / its options and stored picks. A tap / stored at once. The last pick / stays, "Keep at least one." A failure / message, old state | `ChangeTasteViewModelTest`, `ChangeTasteScreenTest` |
| T-9 | AC-12 | A slider moved and let go / stored once. A failure / the stored value shows | `ChangeTasteViewModelTest` |
| T-10 | AC-13 | Steps to the end / nothing stored before "Done", then the new picks, wish, back. Left in the middle / the old taste. A failure / message, stays, a second try works. Dots "Step 2 of 4" | `StartOverViewModelTest`, `StartOverScreenTest` |
| T-11 | AC-12, 14, 42 | Each row, button and dialog / tapped / its effect or question. Cancel / nothing stored. "Reset" / rows empty, wish. Failures / their text. Without picks / "Nothing picked yet" | `TastesViewModelTest`, `TastesScreenTest` |
| T-12 | AC-35 | Tastes, the four screens, "Start over" on Feel / 412 x 915, 360, 600 and 1280 dp, 915 x 412, 200% font, each light and dark / nothing cut. Tastes without picks and its three dialogs at 412 x 915, light and dark | `TastesScreenshotTest`, `ChangeTasteScreenshotTest`, `StartOverScreenshotTest` |
| T-13 | AC-35 | The seven steps of onboarding / dark at the five other sizes | `OnboardingScreenshotTest` |
| T-14 | AC-12 | Settings / the first row / Tastes. The pictures of Settings again | `SettingsScreenTest`, `SettingsScreenScreenshotTest` |
| T-15 | AC-12, 13, 42 | The app with fakes / Settings, Tastes, a new theme, back to Feed / one fresh page. "Fill again" / Feed at once. "Start over" to the end / Tastes. In two panes the open design stays open | `TastesWayTest` in `:shared` |
| T-16 | AC-12 to 14, 42 | By hand once on each platform: a change, "Fill again", "Start over", "Reset" | Emulator, simulator |

## Decisions

All taken without asking, for the developer's review.

1. **Every stored change starts Feed again,** also when a pick is taken back later. Comparing with the taste that Feed was made from would need one more stored value.
2. **"Reset" also puts the sliders in the middle.** They are something the user taught Motif, and "Calm and soft" after a reset would look like a mistake.
3. **"Start over" begins empty,** not with the old picks, and also removes the answers of "This or that". They were about the old picks.
4. **"Start over" is not stored on the way.** When the app is closed in the middle, the old taste stays.
5. **"Keep at least one." shows as soon as one pick is left,** not only after a tap on it.
6. **A fresh start always shows "All" from the top,** also after a changed taste, not only after "Fill again".
7. **Feed tries a failed fresh start again each time it shows,** without "Retry".
8. **Each new screen has a dark picture at every size,** and the steps of onboarding too, as the other features have.
9. **The files of onboarding stay at the root of the module,** beside the folders of the three new screens. Moving them would hide the change.

## Needs approval

Six branches `milestone-6/5a-...` to `5f-...`, and the Mac for the iOS tests and pictures. No new library, no new version of the database, no use of the vivo.

## Risks

- **What makes "Reset" safe:** it empties only `tag_weights` and `design_lessons`. No design or collection is touched (T-1).
- **After one failed read of the database** `observePicks` shows no picks until the screen opens again. A tap on a pick that is stored but not shown then takes it away.
- **When the phone ends the app between taking the wish away and writing the page,** Feed keeps its old designs until the next change or "Fill Feed again".

## Checks

- [x] Review: four problems, all fixed. The place of Feed after the end of the process, a pick stored during a fresh start, a wish during "Quick mix", and a wish that can't be taken away (2026-12-29, `50a2171`)
- [ ] Testing: no criterion fails on both platforms, and T-16 passes on the Android emulator (2026-12-29, `481bd6c`). Open: T-16 on iOS, and the 119 iOS pictures in git
- [x] Security testing: ready, checked before the four fixes of the review (2026-12-29)

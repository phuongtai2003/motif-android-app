# Milestone 6, part 4: onboarding, plan

Status: Built on 29 December 2026, AC-34 in airplane mode on iOS was not tried. The developer asked on 29 December 2026 to take the recommended options and reviews them later

Issue #322. After it, Motif asks for the user's taste before the first Feed, shows 5 matching designs and starts Feed with them.

## Criteria

AC-1 to AC-11 and AC-34. The look is in `design.md`, screens 1 to 7. Of AC-26 the retry of a fresh start, because onboarding can already fail there.

## Approach

- **One screen, one ViewModel, one nav key.** The step is part of the state, so the frame with dots and sample card can stay while the options change. What makes designs is in `:domain:taste`.
- **Picks and answers are in Room** (`tag_weights`, no new version of the database). Sliders, step and the wish for a fresh Feed are in one new DataStore file. The 5 designs are only in the state of the screen.
- **A fresh Feed takes the place in Feed away from all old designs** (`feedId` and `position` become NULL) and adds the new page, in one transaction. So nothing old can come back, whatever is deleted later.
- **The shape that lost:** a nav key and a ViewModel for each step. The sample card would move with each step, and seven ViewModels would share the picks.

## Signatures

```kotlin
// :core:database
DesignDao: startFeedAgain(designs), one transaction of emptyFeed() and insertAtEndOfFeed(designs)
TasteDao: setPickedAt(kind, tag, pickedAt?), replaceAnswers(kinds, answers), removePicksAndAnswers(kindsOfAnswers), each one transaction
// :domain:design
interface DesignRepository { suspend fun startFeedAgain(recipes: List<Recipe>): FeedWriteResult }

// :domain:taste, model
enum class TagKind(val mostPicks: Int) { THEME(5), STYLE(3), TONE(3) }
data class Picks(val tags: List<Tag> = emptyList()) {   // oldest first
    fun namesOf(kind: TagKind): List<String>; fun canAdd(kind: TagKind): Boolean; fun toggled(tag: Tag): Picks
}
enum class OnboardingStep { WELCOME, THEMES, STYLES, TONES, FEEL, THIS_OR_THAT, YOUR_TASTE, DONE }
enum class FeelChange(val sharpness: Float, val density: Float) {
    SOFTER_CORNERS(-0.1f, 0f), SHARPER_CORNERS(0.1f, 0f), MORE_SPACE(0f, -0.1f), LESS_SPACE(0f, 0.1f)
}
fun Feel.changedBy(change: FeelChange): Feel            // stays in 0 to 1
sealed interface PairAnswer {
    data class OfTag(val tag: Tag) : PairAnswer
    data class OfFeel(val change: FeelChange) : PairAnswer
}
data class PairSide(val recipe: Recipe, val answer: PairAnswer)
data class TastePair(val first: PairSide, val second: PairSide)
sealed interface TasteWriteResult { data object Written; data object Failed }

// :domain:taste, repository
interface TasteRepository {                             // new functions
    suspend fun picks(): Picks?
    suspend fun setPicked(tag: Tag, isPicked: Boolean): TasteWriteResult
    suspend fun replaceAnswers(tags: List<Tag>): TasteWriteResult
    suspend fun removePicks(): TasteWriteResult          // and the answers. Learned weights stay
}
interface TasteSettingsRepository {                     // DataStoreTasteSettingsRepository in :data:taste
    fun observeStep(): Flow<OnboardingStep>
    suspend fun feel(): Feel
    suspend fun wantsFreshFeed(): Boolean
    // setStep(step), setFeel(feel), setFeelChange(change?), setWantsFreshFeed(isWanted), each with a TasteWriteResult
}
suspend fun TemplateRepository.designMaterial(): DesignMaterial

// :domain:taste, rule
fun planPage(material: DesignMaterial, wish: PageWish, random: Random, firstDesigns: List<Recipe> = emptyList()): List<Recipe>
fun planTaste(material: DesignMaterial, picks: Picks, tastes: Tastes, random: Random): List<Recipe>   // 5
fun sampleDesign(material: DesignMaterial, picks: Picks, feel: Feel): Recipe
fun welcomeDesign(material: DesignMaterial): Recipe
fun tastePairs(material: DesignMaterial, picks: Picks, feel: Feel, random: Random): List<TastePair>   // 5
// :domain:taste, usecase
class ReadTastes { suspend operator fun invoke(): Tastes? }                                           // weights and feel
class StartFeedAgain { suspend operator fun invoke(firstDesigns: List<Recipe> = emptyList()): FeedWriteResult }
class MakeTasteDesigns { suspend operator fun invoke(picks: Picks): List<Recipe> }

// :feature:onboarding:api and impl
@Serializable data object OnboardingNavKey : NavKey
internal data class OnboardingUiState(step?, isChangingTaste, options?, picks, feel, sample?, styleSamples, round?, tasteDesigns, isFinishing)
internal data class ThisOrThatRound(val pairs: List<TastePair>, val answers: List<PairAnswer>, val isShowingAnswer: Boolean)
OnboardingIntent: Start, SkipAll, Toggle(tag), Continue, Back, ShowFeel(feel), KeepFeel, Answer(side), SkipRound, Change(step), Finish
OnboardingEffect: ShowSaveFailure, ShowFeed, ShowChooseModel

// :feature:feed:impl
FeedIntent.StartAgain, FeedEffect.ShowStartAgainFailure
// :shared
StartScreen.ONBOARDING
```

## Behavior

**Stored taste**
- An answer is a row of its own in `tag_weights`, with the kind `STYLE_ANSWER` or `TONE_ANSWER` and `learned` 0.5, or 1.0 when the same tag won twice. The weight of a tag adds picked, learned and answered. A new round replaces these rows, so only the last round counts, and saves are never touched.
- The answer about corners or space is kept beside the sliders as a `FeelChange`. `feel()` returns the sliders with it. `setFeel` stores what the user sees and removes it, so a moved slider always wins.
- When the DataStore file is damaged or can't be read, the step is `DONE`, the feel is the middle and no fresh Feed is wanted. An empty file means `WELCOME`.

**Steps**
- `Toggle` changes the state at once and then stores it, one after the other (`Mutex`). When the write fails, the mark goes back and `ShowSaveFailure` is sent. A pick above `mostPicks` changes nothing.
- The step is stored when it changes. A failed write says nothing, except at the end.
- After a restart a stored step that needs a pick which is not there falls back to the step of that pick (after "Start fresh").
- `SkipAll` on Welcome removes picks and answers, puts the sliders in the middle, stores `DONE` and wants no fresh Feed.
- `Back` goes one step back, from `YOUR_TASTE` to a new round. In a step that was opened from "Here's your taste", `Back` and "Done" both return there. On Welcome, Back belongs to the system.
- `ShowFeel` moves the sample card while the finger is down, `KeepFeel` stores the sliders when it is lifted.
- `Answer`: the mark shows for 300 ms, then the next pair. A second tap meanwhile does nothing. The answer counts from the tap, also when the user skips meanwhile. The round is stored at its end or at `SkipRound`, not before.
- The 5 designs are made when "Here's your taste" opens and picks, feel or answers changed since the last time.

**The end**
1. The wish for a fresh Feed is stored. If that fails: `ShowSaveFailure`, nothing changes.
2. `StartFeedAgain(tasteDesigns)` plans 15 more, stores all 20 and takes the wish back. If that fails, the wish stays, and Feed tries again and shows the error.
3. `DONE` is stored. If that fails: `ShowSaveFailure`, the screen stays, and a second try is harmless.
4. "Choose a model" or Feed, by `IsModelChoicePending`. The same after `SkipAll`.

While it works, every other intent is ignored.

**Feed with a wish**
- `FeedViewModel` looks for the wish when it starts. While it works, `mix` is `WORKING` and the old designs stay.
- Failed with designs in Feed: snackbar "Couldn't fill Feed again. Your designs are still here." with "Retry" (`StartAgain`). Failed with an empty Feed: the error that is there today.
- An empty Feed with a wish is filled by `StartFeedAgain`, not by `AddQuickMix`.

**Samples**
- `sampleDesign`: `sampler_01`, first set of the first picked theme, last picked style and tone, first palette of the tone. Before a pick: the template's own values. `newTokens` with a fixed seed, so nothing jumps when another value changes.
- `planTaste` gives `planPage`'s planner only the picked styles and tones, so every design has them.
- `tastePairs` in the order style, tone, feel, style, tone. Both sides share template, texts and every other token. A style or tone pair has a picked one against one that was not picked, on random sides, and the second pair of a kind shows another one that was not picked. The feel pair shows both ends of the style's range, corners or space by chance, and always space when the range of `radius` is below 8.

**Start**
- `MainViewModel` shows `ONBOARDING` after the database opened and before "Choose a model", unless the step is `DONE`. Once `DONE` is stored it moves on to the next start screen, so that a turn after the end doesn't bring Welcome back.
- **A saved back stack that doesn't fit the start is thrown away:** when it has `OnboardingNavKey` and the start doesn't, or the other way round, Feed's stack becomes the start key alone and Feed is selected.

## Steps

Seven stacked pull requests. Each names #322. Check for each step: the tests of the changed modules. For each pull request also `spotlessApply`, `:architecture-tests:test`, and `koverVerify` of a changed domain or data module.

### 4a: tastes, sliders and step are stored
- [x] 1. `TasteDao` and `RoomTasteRepository` with picks and answers. `TagKind.mostPicks`, `Picks`, `TasteWriteResult`, `FakeTasteRepository`. One line in `docs/motif.md`, section 9: the answers. T-1, T-2
- [x] 2. `OnboardingStep`, `FeelChange`, `TasteSettingsRepository`, `FakeTasteSettingsRepository`, `DataStoreTasteSettingsRepository` with a store for each platform like `:data:settings` (file `tastes`, `core:datastore` on iOS). `docs/project-overview.md`: the line of `:data:taste`. T-3
- [x] 3. `ReadTastes`, used by `AddQuickMix`. T-4

### 4b: Feed can start again
- [x] 4. `startFeedAgain` in `DesignDao`, `DesignRepository` and its fake. T-5
- [x] 5. `planPage` with `firstDesigns`, `StartFeedAgain`. T-6, T-7
- [x] 6. Feed with a wish: contract, ViewModel, screen, text. T-8
- [x] 7. Six more words for each tone in `theme-texts.json`, `docs/theme-texts.md` made again. T-9

### 4c: what onboarding shows
- [x] 8. `sampleDesign`, `welcomeDesign`. T-10
- [x] 9. `planTaste`, `MakeTasteDesigns`. T-11
- [x] 10. `TastePair`, `PairAnswer`, `tastePairs`. T-12

### 4d: shared parts of the screens
- [x] 11. Move, without a change of looks: `EdgeSafeSlider` with `SystemGestures` to `:core:designsystem` `slider/` (new: `onValueChangeFinished`), `WholeWordsAutoSize` to `text/`, `IconSticker` to `component/`. Their tests move along
- [x] 12. `PickCard`, `PaletteBlock`, the 12 theme icons (`ic_music_note` and so on, Material Symbols, `#FFFFFFFF`). T-13
- [x] 13. `:core:render`: `LiveDesign(recipe, size)` beside `DesignPreview(recipe, size)`, both with the normal font size

### 4e: Welcome and the steps up to Feel
- [x] 14. `:feature:onboarding:api` and `impl`: build files, `settings.gradle.kts`, `docs/project-overview.md`, nav key in `NavKeys.ios.kt` and `NavKeysTest`, ABI dump. Contract and ViewModel for the steps up to `FEEL`. T-14, T-15
- [x] 15. `OnboardingScreen.kt`, `OnboardingPreview.kt`, `step/` (one file a step), `component/` (`StepFrame`, `StepDots`, `SampleCard`, `TasteNames` with the texts and icons of the tags). T-16, T-17, T-18

### 4f: This or that, and Here's your taste
- [x] 16. The round and the end in the ViewModel. T-19, T-20, T-21
- [x] 17. `ThisOrThatStep.kt`, `YourTasteStep.kt`, `TasteLine.kt`. T-16 to T-18, T-22

### 4g: the app starts with Welcome
- [x] 18. `OnboardingEntry.kt`, Koin module, `SharedModules.kt`, `MotifApp.kt`, `StartScreen`, `MainViewModel`, `BackStacks.kt`. T-23, T-24, T-25
- [x] 19. `frame_times.py` taps "Skip" on Welcome. T-26
- [x] 20. The ticks here and in `parts.md`. Says "Closes #322"

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-2, 7 | Picks in an order / read / same order. Two rounds / only the second is there, saves stay. Removed / learned stays | `TasteDaoTest`, `RoomTasteRepositoryTest` |
| T-2 | AC-2, 7 | Picked, learned and answered / weights / the sum. 5 themes, 3 styles / one more / refused | `RoomTasteRepositoryTest`, `PicksTest` |
| T-3 | AC-1, 5, 7 | Empty file / `WELCOME`. Step, feel, wish / opened again / the same. Sharper twice / +0.1 once, never above 1. Slider moved after it / the slider. Unreadable file / `DONE`. Failed write / `Failed` | `DataStoreTasteSettingsRepositoryTest`, `FeelChangeTest` |
| T-4 | AC-9 | Calm sliders / quick mix / slow, smooth presses. Unreadable weights / `Failed` | `ReadTastesTest`, `AddQuickMixTest` |
| T-5 | AC-9 | Old designs, one saved / start again / only the new ones in Feed, in order. The newer ones deleted / the old saved one stays out. A failed write / the old Feed | `DesignDaoTest`, `RoomDesignRepositoryTest` |
| T-6 | AC-9 | 5 first designs / the page / 20, the 5 first, no template, palette and style twice | `PagePlanTest` |
| T-7 | AC-9 | A wish / started again / page written, wish gone. Failed / the wish stays | `StartFeedAgainTest` |
| T-8 | AC-9, 26 | A wish / Feed opens / one fresh page, old ones until then. Failed / snackbar, "Retry" works. Empty Feed / the error, and one page after Retry, no second fresh start | `FeedViewModelTest`, `FeedScreenTest` |
| T-9 | names | One tone, one style, 200 designs / shared names / at most half of the 19% and 27% of before | `ThemeTextsFileTest`, `NewDesignsTest`, measured once |
| T-10 | AC-4 | No pick, each pick, each slider / the sample / only the tokens of that pick change. Energy / only the press | `SampleDesignTest` |
| T-11 | AC-8, 34 | 1 and 3 picks of each, 200 seeds / 5 designs / picked style and tone, any two differ | `TastePlanTest` |
| T-12 | AC-6 | The real presets, each style, 200 seeds / 5 pairs / order, same template, one difference, one side not picked, corners only from 8 | `TastePairsTest` |
| T-13 | AC-11 | `PickCard` picked, free, off / read and measured / checkbox with name and state, 48 x 48 dp, check mark. Pictures | `PickCardTest`, `PickCardScreenshotTest` |
| T-14 | AC-2, 3, 5 | Each step / Continue, Back / order, picks kept, off without a pick. A new ViewModel / same step and picks. A pick is missing / its step | `OnboardingViewModelTest` |
| T-15 | AC-1, 2 | Skip / nothing picked, `DONE`, no wish. A failed pick / the mark goes back, message. Two quick taps at the maximum / one counts | `OnboardingViewModelTest` |
| T-16 | AC-1 to 4, 8, 11 | Each step / shown / texts, dots "Step 2 of 5", heading with focus, live card only in Feel, slider reads five values | `OnboardingScreenTest` |
| T-17 | AC-11 | No animations / Continue / the next step at once | `OnboardingScreenTest` |
| T-18 | look | Each step at 412 x 915 light and dark, and light at 360, 600 and 1280 dp, 915 x 412 and 200% font size, both platforms | `OnboardingScreenshotTest` |
| T-19 | AC-6, 7 | Answers / 300 ms / next pair, a second tap ignored. Skip after two / two stored. A second round / only its answers. Restart / first pair | `ThisOrThatTest` |
| T-20 | AC-8 | Taste, a turn / same 5. A changed pick, "Done" / 5 new. Nothing changed / same 5 | `YourTasteTest` |
| T-21 | AC-9, 10, 34 | The shortest way with real assets and no model / at most 10 intents, 5 matching designs first in Feed, 20 in all, then a quick mix adds 20. Failed page / the wish, onboarding ends. Answered model choice / Feed | `YourTasteTest` |
| T-22 | AC-8 | The summary for sliders at 0.34, 0.35, 0.65, 0.66 / words / as in `design.md` | `TasteLineTest` |
| T-23 | AC-1 | Step `WELCOME`, database unreadable / start / error first, then onboarding. `DONE` stored / the start screen moves on | `MainViewModelTest` |
| T-24 | AC-1 | A saved stack Feed and Detail, start is onboarding / restored / Welcome. A saved stack with onboarding, start is Feed / Feed. A turn in the middle / the same step | `StartAgainTest` in `:shared` |
| T-25 | AC-34 | The app with fakes / Welcome to Feed by taps / Feed shows | `StartAgainTest` |
| T-26 | tools | Welcome on the screen / leave / "Skip", then "Not now" | `test_frame_times.py` |
| T-27 | AC-1, 34 | By hand once on each platform, airplane mode, no model: new install to a Feed that grows. An update over the build of `main` with a saved design | Emulator, simulator |

## Decisions

All taken without asking, for the developer's review.

1. **Old designs leave Feed for good** when it starts again, by losing `feedId`. They stay in the database for their 30 days.
2. **The answers of "This or that" are rows of their own in `tag_weights`.** Added to `learned`, a second round could not take the first one back.
3. **Part of AC-26 is built here,** the retry of a fresh start in Feed.
4. **Twelve words for each tone in place of six.**
5. **"Skip" on Welcome also clears picks** that were made before going back to Welcome.
6. **A pair about feel shows both ends of the range,** because a step of 0.1 can't be seen.
7. **Dark pictures at one size only,** 412 x 915. AC-35 belongs to part 5.
8. **After a restart in a step that was opened from "Here's your taste", the button says "Continue"** and leads through the steps that follow.

## Needs approval

Seven branches `milestone-6/4a-...` to `4g-...`, and the Mac in a worktree of its own for iOS and the `Motif_No_Model` emulator. No new library, no new version of the database, no use of the vivo.

## Risks

- **What makes the fresh start safe:** it only sets `feedId` and `position` to NULL and inserts. No row is deleted (T-5).
- **iOS and "Reduce Motion":** looked at once in T-27.

## Checks

- [x] Review: three problems, all fixed. Buttons ignore a second tap for 300 ms after a step changed, a damaged `tastes` file counts as `DONE`, a pick that finds no room is taken out (2026-12-29, `c7d3763`)
- [x] Testing: no criterion fails on both platforms (2026-12-29, `c46cc11`), T-27 passes on Android. On the iOS simulator the update and "Reduce Motion" pass (2026-12-30, `d6b7e421`). Not tried: AC-34 on iOS in airplane mode, which needs an iPhone
- [x] Security testing: ready (2026-12-29, `89606c6`)

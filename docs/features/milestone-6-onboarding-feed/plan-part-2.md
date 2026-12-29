# Milestone 6, part 2: a Feed that grows plan

Status: Built on 29 December 2026

Part 2 of `parts.md`, in fifteen stacked pull requests, 2a to 2o. After it Feed reads pages, shows one type or all, fills itself on a new install, and grows by 20 designs with each "Quick mix".

Written against `main` at `33636846`, where part 1 is merged. Code follows the rules in `.claude/rules/`.

## Approach

- **Room holds the designs, Paging reads them, and only a tap or an empty Feed makes new ones.**
- **Paging with placeholders and `maxSize = 120`.** The probe, which ran with 100, showed that an index then always means the same design.
- **A new module `:domain:taste` plans a page in pure functions with a `Random`,** so a seed tests every rule.
- **The flows stop naming samples before the samples go,** so each first passes on the old Feed.

## Criteria

- **AC-16** Given 1,000 combinations with a fixed random seed, then 80% (plus or minus 4 points) follow the weights and the others are picked evenly. This holds for the style, the tone and, for a template with theme texts, the theme. The template is picked evenly (decision 12), and never the one of the design before when the chosen type has more than one.
- **AC-17** Given a new design, then `radius` and `space` are inside the range of its style, at most 15% of that range away from the slider's position, and then rounded to a whole number. The press follows the energy table of 6.8. The recipe passes the validator with no repair, so its text has a contrast of at least 4.5 to 1.
- **AC-18** Given a new design, then its template and its component type belong together, its source is `SHUFFLE`, and its tags name its style, its tone and the theme of its texts. A music player card always has the theme `music`.
- **AC-19** Given a page of 20 designs, then the style and the tone of each are picked first (AC-16), and repeats are avoided only inside them. So no two have the same template, palette and style, and none has the template and palette of one of the last 30 designs, while the picked tone and the chosen type have another choice. When they have none, the pair of template and palette that was used longest ago comes again. One tone runs out after 9 designs in "All", 6 in "Cards" and 3 in "Buttons". A quick mix always adds 20 designs.
- **AC-20** Given Feed, then a bar above the grid shows "All" and one chip for each component type that has a template. Today these are "All", "Cards" and "Buttons". One chip is selected at a time, "All" at the start, and it is marked by more than color.
- **AC-21** Given a selected type, then the grid shows only that type, and "Quick mix" adds only that type. The selected type stays after a turn of the device.
- **AC-22** Given Feed with 200 designs, then it reads pages of 20 and does not load all 200 at the start. A scroll to the end reaches every one of them.
- **AC-23** Given the end of the designs, then a footer over all columns shows "Quick mix" and no other button. A tap adds 20 designs at the end, and the designs on screen stay where they are. A second tap while it works adds nothing.
- **AC-24** Given a scroll to the end without a tap, then no design is made.
- **AC-25** Given a Feed or a selected type with no design, then one page of designs is made at once. So the grid is never empty while the database can be written.
- **AC-28** Given a turn, a fold, a new window size or a return from Detail, then the grid shows the design that was at its top before, also after 100 designs.
- **AC-29** Given two panes, then the rules of Milestone 4 for the selected design still hold: the first design is selected by itself. Only a tap changes the selection, also when the type filter hides the selected design, and then no cell has the outline.
- **AC-41** Given a new design, then its name has two words, the first from a list for its tone and the second from a list for its theme (decision 13). No word has more than 8 letters.

Complete in a later part:

- **AC-26,** for a quick mix and for a Feed that fills itself: when it can't be written, the footer says so and shows "Retry", and the app goes on.
- **AC-32,** for a new install and "Start fresh": no sample designs are put into the database. On an existing install the samples stay, first in Feed.
- **AC-35,** for Feed: pictures at 360, 600 and 1280 dp wide, at 915 x 412 landscape and at 200% font size, light and dark, with no text or control cut.

## What the probe showed

It ran on 29 December 2026 in a copy outside the repository, now deleted: a debug build on the `Motif_No_Model` emulator and on a new iPhone 18 Pro simulator, with 200 designs in Feed. Shown is the design at the top.

| Settings | Turn, turn back, return from Detail | After a save near 150 | After the process ended (Android) |
|---|---|---|---|
| `maxSize = 100`, no placeholders, as in 4.2 of the brief | Same design, but on Android 940 rows read to get to 150 | **149 became 78** | Lost: 15 |
| No `maxSize`, no placeholders, the fallback of `parts.md` | Same design | **One row off** (149 became 147), on iOS too | Lost: 15 |
| **`maxSize = 100`, placeholders, `jumpThreshold = 60`** | Same pixel, 180 rows read | **Same pixel** | Same pixel |

- **Why:** every write to `designs` makes Room read again around the user's place. Without placeholders the list then starts at another design, so each index changes.
- **"Quick mix" at the end** added 20, and nothing on the screen moved, on both platforms.
- **After a turn the top row holds the design.** In landscape it may not be the first in its row. The turn back shows the old place.
- **The first read is 40, not 20.** In a pane of 800 dp one cell was blank for a moment after "Quick mix" with 20, and none with 40.
- **iOS** drew blank cells for a moment after a turn at 150, and the place stayed. It keeps no place when the app ends, which no criterion asks for.
- **The four libraries build** with the project's versions, for Android and the simulator.
- **The rules of a page fit together.** In a simulation with one tone the first repeat comes after exactly 9, 6 and 3 designs, but only when the template with the most unused palettes goes first.

Not tried: a release build with Paging and R8, an iPad, and a fold.

## Architecture

```mermaid
flowchart LR
    Screen["FeedScreen, FeedFooter (change, new)"]
    Grid[":core:ui PagedDesignGrid (new)"]
    VM["FeedViewModel (change)"]
    Mix[":domain:taste AddQuickMix (new)"]
    Plan["planPage, pickCombo, newTokens (new)"]
    Repo["DesignRepository (change)"]
    Texts["TemplateRepository.themeTexts() (change)"]
    Room["DesignDao: feedPages, insertAtEndOfFeed (change)"]

    Screen --> Grid
    Screen --> VM
    VM -- "feed(type), observeFirstOfFeed(type)" --> Repo
    VM --> Mix --> Plan
    Mix --> Repo
    Mix --> Texts
    Repo --> Room
```

## Files

The steps name every file and mark the new ones. The shape after this part:

- `core/testing`: `fake/` (9 files) and `fixture/` (3). `MainDispatcherRule` stays.
- `core/ui`: 11 files, with `PagedDesignGrid.kt` and `DesignGridFrame.kt`.
- `domain/taste`, a new module: `di/`, `model/` (3 files), `rule/` (5) and `usecase/` (1).
- `feature/feed/impl/.../component`, a new folder: `TypeBar.kt`, `FeedFooter.kt`, `FeedProblem.kt`.
- `data/design`: `SampleDesigns.kt` moves to `src/commonTest`.

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Screen as FeedScreen
    participant VM as FeedViewModel
    participant Mix as AddQuickMix
    participant Repo as DesignRepository
    User->>Screen: tap "Quick mix"
    Screen->>VM: onQuickMix()
    VM->>VM: ignored when WORKING, else WORKING
    VM->>Mix: invoke(selectedType)
    Mix->>Repo: newestOfFeed(200)
    Mix->>Mix: planPage: 20 recipes
    Mix->>Repo: addToFeed(recipes), one transaction
    alt written
        Repo-->>VM: Written, so ADDED
        Repo-->>Screen: Room makes Paging read again, 20 more at the end
    else storage full
        Repo-->>VM: Failed, so FAILED: "Retry" calls onQuickMix() again
    end
```

## Data and API

```kotlin
// :domain:design
interface DesignRepository {                       // observeDesigns() goes in 2d
    fun feed(type: ComponentType?): Flow<PagingData<Design>>
    fun observeFirstOfFeed(type: ComponentType?): Flow<DesignId?>
    suspend fun newestOfFeed(count: Int): List<Design>
    suspend fun addToFeed(recipes: List<Recipe>): FeedWriteResult
}
sealed interface FeedWriteResult { data object Written; data object Failed }
interface TemplateRepository { suspend fun themeTexts(): ThemeTexts }

// :core:database
data class FeedRow(@Embedded val design: DesignEntity, val collectionCount: Int)
fun feedPages(componentType: String?): PagingSource<Int, FeedRow>
suspend fun insertAtEndOfFeed(designs: List<DesignEntity>)      // @Transaction

// :domain:taste
data class Feel(val energy: Float = 0.5f, val sharpness: Float = 0.5f, val density: Float = 0.5f)
enum class TagKind { THEME, STYLE, TONE }
data class Tag(val kind: TagKind, val name: String)
data class Tastes(val weights: Map<Tag, Double> = emptyMap(), val feel: Feel = Feel())   // no weight means 1.0
data class DesignMaterial(val templates: List<TemplateManifest>, val presets: Presets, val texts: ThemeTexts)
data class PageWish(val type: ComponentType?, val tastes: Tastes, val newestFirst: List<Design>)
fun planPage(material: DesignMaterial, wish: PageWish, random: Random): List<Recipe>
class AddQuickMix { suspend operator fun invoke(type: ComponentType?, random: Random = Random.Default): FeedWriteResult }

// :feature:feed:impl
enum class MixState { READY, WORKING, ADDED, FAILED }
// FeedUiState: types, selectedType (null is "All"), firstDesign, mix. isLoading is calculated
fun FeedViewModel.cellsOf(type: ComponentType?): Flow<PagingData<DesignCell>>
```

- **Paging:** `pageSize = 20`, `initialLoadSize = 40`, `prefetchDistance = 10`, `maxSize = 120`, `enablePlaceholders = true`, `jumpThreshold = 60`. It is set once, in `RoomDesignRepository`. `maxSize` must not be lower than the first read of 40 and the 80 designs that a hint 60 places further reads after it, or Feed can crash (see "Changes to the plan").
- **The query:** `feedId IS NOT NULL AND hiddenAt IS NULL`, the type if given, by `feedId, position`. The number of collections is a subquery, because `PagingData` can't be combined with a second flow.
- **The type of a stored design** comes from its template, inside `addToFeed` (AC-18).

## Behavior

**Making one design,** in this order. One draw for the whole design decides whether it follows the weights (80%) or is even (20%).

1. Pick the style and the tone.
2. Take the templates of the type, without the one of the design before when there is another. "The design before" is the newest one of the chosen type.
3. From their pairs with the 3 palettes of the tone take the best one: first a pair that does not repeat template, palette and style in this page, then one that is not among the last 30 designs or was used longest ago, then the template with the most unused palettes. The rest is random.
4. Pick the theme among those that have texts for this template. Only "music" has some for the music player card.
5. Take the set of texts that this theme and template used longest ago.
6. Take a name of tone word and theme word that is not among the newest 200, while there is one.
7. Make the tokens. Tags are theme, style and tone.

"Never the template before" wins over "no repeated pair", because AC-16 says never (decision 6).

**Tokens:**

| Token | Value |
|---|---|
| Colors | The palette |
| `radius`, `space` | Position in the range of the style: 0 on the slider is the largest value, 1 the smallest. Moved by a random amount of up to 15% of the range, kept inside it, then rounded |
| `pressEase`, `pressDuration` | Energy below 0.35: `smooth`, 400 to 600 ms. From 0.35 to 0.65: `smooth`, 200 to 350 ms. Above: `spring`, with the duration of the template |
| All others | Random in the range of the style, by the function that Shuffle uses |

No taste is stored yet: `Tastes()` has weight 1 for all tags and sliders in the middle.

**Feed:**

- **The ViewModel** holds the type and the state of the mix, and one cached flow for each type. After a restart "All" is selected.
- **Another type starts at its top.** The grid is inside `key(selectedType)`. The type also sets a mix that is `ADDED` or `FAILED` back to `READY`.
- **It fills itself** through one function, `fillIfEmpty()`. It runs when `observeFirstOfFeed` reports `null`, when a type is picked, and when a mix ends as `ADDED`. It does nothing while the mix is `WORKING` or `FAILED`. Before it adds a page it reads `observeFirstOfFeed(type).first()` anew and never trusts the last reported value: Room reports a written page a moment later, so the old `null` would fill Feed twice.
- **Loading is not stored.** `isLoading` is true when `firstDesign` is `null` and the mix is not `FAILED`, so a Feed that loads and has failed can't be written down.
- **A tap while it works does nothing.** A type picked while it works is filled after that, if it is empty.
- **A cell that is not read yet** is an empty card of the same size, without name, tap or semantics.
- **A design that can't be read,** or whose template is gone, has no cell, as today. `feed(type)` leaves out the first kind and `cellsOf` the second, both with `filter` on the `PagingData`. `observeFirstOfFeed` gives the id of the first row without reading its content. So a broken row at the start never looks like an empty Feed, which would fill itself again and again.
- **Two panes:** the first design comes from `firstDesign`, because the first cell may not be loaded.

**Type bar:** `ChoiceChips` is `TagChips` of Library, moved. It keeps the check and the role of a radio button. One row that scrolls sideways, 48 dp high, below the title in the top bar. It stays while the grid scrolls, and the cells end at its lower edge. Labels: All, Cards, Buttons, Inputs, Toggles, Navigation bars, Lists, Charts, Loaders, Date pickers, Empty states. Only types with a template show.

**Footer,** the last item over all columns, ~112 dp high in every state:

| State | Button | Line below |
|---|---|---|
| Ready, added | "Quick mix" with `MotifIcons.Shuffle` | Adds 20 new designs |
| Working | Off at once. After 300 ms `MotifLoadingIndicator` in place of the icon | Mixing 20 designs |
| Failed | "Retry" | Couldn't add designs. Check the free space on this phone. |
| Failed with an empty grid | The ghost sticker in the middle, the same line and "Retry". The chips stay | |

- Loading without a design: bar, chips and clouds, and after 300 ms `MotifLoadingIndicator` in the middle.
- The button is a `Button`, the line `bodyMedium` in `onSurfaceVariant`. The 20 goes through `withPhoneDigits()`.
- New cells come in without a fade. Feed does not scroll by itself.
- A screen reader reads "20 designs added", from a live region of the screen, because the footer moves out of view. On iOS this is not tried yet.

## Steps

One builder for each package, one at a time, in this worktree: 2a and 2b, 2c to 2e, 2f to 2h, 2i and 2j, 2k and 2l, 2m and 2n. The lead checks each package before the next one starts. 2a targets `main`, each other one the branch before it. Branches are named like `milestone-6/2a-testing-folders`.

Rules for the builder:

- One Gradle command at a time. A build with Xcode counts as one.
- Name the device in every `adb` and `maestro` command. Use `Motif_No_Model` on port 5556 and iOS simulators, never the phone or `Pixel_10_Pro_XL`.
- Each pull request ends with `spotlessApply`, a look at what it changed, `:architecture-tests:test`, `assembleDebug` and `:shared:linkDebugFrameworkIosSimulatorArm64`.
- Record changed pictures on both platforms, and look at each once.
- In "Files", a Kotlin file has no `.kt`, and "the Feed files" are `FeedContract`, `FeedViewModel`, `FeedScreen`, `FeedEntry`, `strings.xml` and their tests. In "Check", "unit" is `./gradlew <module>:testAndroidHostTest` and "pictures" is `./gradlew <module>:verifyRoborazziDebug`. Other names are tasks.
- One commit for each step on the branch of its pull request, with the step ticked in this file. No attribution lines. The lead pushes and opens the pull request after its check, and the developer merges.
- When a step does not work as written, stop and report the output.

### 2a: the documents, and `:core:testing` in folders

- [x] 1. `plan-part-2.md` and `parts.md` as the first commit.
- [x] 2. The 9 fakes, with `SilentDesignStorage`, go to `fake/`, the other 3 files to `fixture/`. Only packages and the imports of 61 files change.
  Files: `core/testing/...`, and every test that imports it
  Check: `./gradlew test`, this once for all modules, because all are touched

### 2b: the paged read

- [x] 3. The four libraries: `paging-common`, `paging-compose`, `paging-testing` 3.5.3 and `room3-paging` with the version of Room.
  Files: `gradle/libs.versions.toml`, `build.gradle.kts` of `core/database`, `domain/design`, `data/design`, `core/testing`
- [x] 4. `feedPages` with `@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)`, `feed(type)` and `observeFirstOfFeed(type)` (AC-21, AC-22). T-1, T-2. The fakes answer with `PagingData.from`.
  Files: `FeedRow` (new), `DesignDao`, `DesignRepository`, `RoomDesignRepository`, `FakeDesignRepository`, `FakeDesignDao`, `DesignDaoTest`, `RoomDesignRepositoryTest`
  Check: unit `:core:database`, `:data:design`, then `:core:database:iosSimulatorArm64Test`

### 2c: the grid for pages

- [x] 5. What both grids share goes to `DesignGridFrame.kt`: columns, padding, clipping, and the question "Remove from saved?". `DesignGrid` keeps its signature and its pictures.
- [x] 6. `PagedDesignGrid` takes `LazyPagingItems<DesignCell>` and an optional footer, and keeps its place with `rememberGridStateAtLastScroll`. A key that is not loaded is its index (AC-28). T-3.
  Files: `core/ui/build.gradle.kts`, `PagedDesignGrid`, `DesignGridFrame` (new), `DesignGrid`, `DesignGridCell`, `PagedDesignGridTest` (new, `androidHostTest`)
  Check: unit `:core:ui`, pictures `:core:ui`

### 2d: Feed on pages

- [x] 7. Feed shows `PagedDesignGrid`, still with the samples. `SelectFirstDesign` takes a `DesignId?` (AC-28, AC-29). `observeDesigns` and `observeFeed` are deleted, and the tests that used them read `feedPages`. T-4.
  Files: `feature/feed/impl/build.gradle.kts`, the Feed files, `SelectFirstDesign`, `LibraryEntry` and `CollectionEntry` of Library, `DesignRepository`, `DesignDao` and their tests
  Check: unit `:feature:feed:impl`, `:feature:library:impl`, `:core:ui`, `:core:database`, `:data:design`, then `:core:database:iosSimulatorArm64Test`, because `EncryptedDriverTest` reads `observeFeed` today. No picture changes. Then `turn-ios.yaml` once on the iPhone

### 2e: the type bar

- [x] 8. `TagChips` becomes `ChoiceChips` in `:core:designsystem`. Library uses it, with its own "All". Its pictures stay as they are.
  Files: `ChoiceChips` (new), `TagChips` (deleted), `LibraryScreen`
- [x] 9. The type bar in Feed (AC-20, AC-21). T-5, T-6. All 22 pictures of Feed change on each platform.
  Files: `TypeBar` (new), the Feed files, pictures
  Check: unit `:feature:feed:impl`, pictures `:feature:library:impl`

### 2f: `:domain:taste` and the tokens of a new design

- [x] 10. `newValue` of `Shuffle.kt` goes to `StyleValues.kt` with the same order of random calls, so `ShuffleTest` passes unchanged.
- [x] 11. The module with `Feel`, `Tastes` and `newTokens` (AC-17). T-7.
  Files: `settings.gradle.kts`, `domain/taste/build.gradle.kts`, `Feel`, `Tastes`, `NewTokens` (new), `Shuffle`, `docs/project-overview.md` ("Modules")
  Check: unit `:domain:taste`, `:domain:design`

### 2g: the combo picker

- [x] 12. Steps 1 to 4 of "Making one design" (AC-16, AC-19). T-8, T-9.
  Files: `WeightedPick`, `ComboPicker`, `DesignMaterial` (new), their tests, `TemplateFixtures`
  Check: unit `:domain:taste`

### 2h: the plan of a page

- [x] 13. Texts, names and `planPage` (AC-18, AC-19, AC-41). T-10. `themeTexts()` in the repository, its fake and `AssetTemplateRepository`.
  Files: `DesignNames`, `PagePlan` (new), `TemplateRepository`, `AssetTemplateRepository`, `FakeTemplateRepository`
- [x] 14. The same rules on the real files (AC-17). T-11. `:data:design` gets `:domain:taste` for its tests only.
  Files: `data/design/build.gradle.kts`, `data/design/src/commonTest/.../NewDesignsTest` (new)
  Check: unit `:domain:taste`, `:data:design`

### 2i: a page is stored in one go

- [x] 15. `insertAtEndOfFeed` reads the highest `feedId` (1 when there is none) and the highest `position` in it, and inserts all rows, in one transaction. `addToFeed` gives them the source `SHUFFLE` and maps `SQLiteException` to `Failed` with `writeOr`. `newestOfFeed` also counts hidden designs (AC-18, AC-26). T-12.
- [x] 16. `AddQuickMix` and its Koin module, listed in `SharedModules.kt` and in `MotifApplicationTest`. T-13.
  Files: `FeedWriteResult`, `AddQuickMix`, `TasteDomainModule` (new), `DesignDao`, `DesignRepository`, `RoomDesignRepository`, the two fakes, `SharedModules`, `shared/build.gradle.kts`, `MotifApplicationTest`, `app/build.gradle.kts`
  Check: unit `:core:database`, `:data:design`, `:domain:taste`, `:app:testDebugUnitTest`, then `:shared:iosSimulatorArm64Test`

### 2j: the footer

- [x] 17. The footer with its four states, the fade and the text for a screen reader (AC-23, AC-24, AC-26). T-14, T-15.
  Files: `FeedFooter` (new), the Feed files, pictures of the footer ready and failed, light and dark, on both platforms
  Check: unit `:feature:feed:impl`, pictures `:feature:feed:impl`

### 2k: the flows that open and save read the names

- [x] 18. `shared/answer-choose-model.yaml` becomes `shared/start-in-feed.yaml` and also waits for a cell (`".*, (card|button)"`). Eleven flows get the new line.
- [x] 19. `shared/read-first-names.yaml` reads the names of the first two cells into `output.first` and `output.second`, without the type that iOS adds.

  | Flow | What changes |
  |---|---|
  | `ai-models.yaml`, `appearance.yaml` | Only the line of the shared start |
  | `smoke.yaml` | Opens the first design and sees its name and "Back". "Play" goes to `shuffle.yaml`, where a music card is sure |
  | `save.yaml` | The first two names in place of "Tidal Glass" and "Slow Harbor". For "Lemon Press" it scrolls to "Quick mix" and reads a name there |
  | `collections.yaml` | The first two names |
  | `panes.yaml` | The first two names, and `CELL` with the type that was read |
  | `turn-ios.yaml`, `shared/assert-same-detail.yaml` | Scrolls to "Quick mix", opens a design whose name it read, and passes it as `TITLE` |

  Check: each changed flow once on both platforms. The two with only a new line run once on Android

### 2l: the flows with fixed values

- [x] 20. `shared/open-music-card.yaml` opens the first card. When it has no "Play", it unlocks the template, taps "Shuffle" until "Play" shows, at most 15 times, and locks the template again.

  | Flow | What changes |
  |---|---|
  | `blur.yaml` | Opens a music card. Drags "Blur" to the right first and sees 1 dp or more, then takes the pictures `blur-on` and `blur-0` |
  | `slider.yaml` | Drags "Corner radius" to the right, sees "very rounded corners" in the prompt, then goes on as today |
  | `shuffle.yaml` | Opens a music card and taps "Play". Compares the first and the last color of "Colors" before and after "Shuffle" |
  | `slider-ends.yaml` | The height no longer comes from the length of the prompt. Slow steps scroll the slider to just above "Shuffle", which has a fixed place. Measure again on both devices, portrait and landscape |

  Check: each of the four once on both platforms

### 2m: Feed fills itself, and the samples go

- [x] 21. An empty Feed or type fills itself (AC-25). "No designs yet" goes, and `FeedProblem.kt` shows the failure with an empty grid. T-16.
- [x] 22. A new database gets no samples (AC-32). `EncryptedDesignStorage` loses its templates and its clock, `DesignDao.count` goes, and `SampleDesigns.kt` moves to `src/commonTest`. `DesignSource.SAMPLE` stays for existing installs. T-17.
  Files: `FeedProblem` (new), the Feed files, `EncryptedDesignStorage`, `DesignDataModule`, `SampleDesigns` (moved), `DesignDao`, their tests, the pictures `emptyLight` and `emptyDark`
  Check: unit `:feature:feed:impl`, `:data:design`, `:core:database`
- [x] 23. `start-fresh-ios.yaml`: Feed has a cell and "Quick mix" at its end, and the same first name after the restart. New is `quick-mix.yaml`, for both platforms, T-18.
  Check: `scripts/ios_error_screen.sh`. Then `quick-mix.yaml` and `smoke.yaml` on each platform, on a cleared app

### 2n: the pictures in all sizes, and the measurement

- [x] 24. The footer and the failure with an empty grid at the sizes of `FeedSizesScreenshotTest` (AC-35). T-19. A last cell with the longest name, "Electric Passport", is in them.
  Files: `FeedSizesScreenshotTest` on both platforms, `FeedPicture`, pictures
  Check: pictures `:feature:feed:impl`, then `:feature:feed:impl:verifyRoborazziIosSimulatorArm64`
- [x] 25. An early sign for AC-36: the release build on `Motif_No_Model` with `-gpu host`, 100 designs, `python3 scripts/frame_times.py feed`. The number goes into this plan and has no limit yet. Uninstall the debug build first, on this emulator only.

  | Device | Build | Commit | Frames | Within 32 ms | p90 |
  |---|---|---|---|---|---|
  | `Motif_No_Model`, Android 17 (API 37), 1344 x 2992, `-gpu host` | Release with R8, a new install with 100 designs: 20 from its own fill and 4 times "Quick mix" | `a447ce7d` | 86 | 94.2% | 30 ms |

  This is one run on an emulator on 29 December 2026, so it is an early sign and no proof. The script scrolled 5 times near the start of Feed. It did not go through all 100 designs, and nothing was measured before this part to compare with.

- [x] 26. The rules that changed.
  Files: `.claude/rules/conventions.md` ("Lists of designs", "Shared components", the design of the slider measurement), `.claude/rules/flows.md` (each changed flow, the new one, and the number of flows), `docs/project-overview.md` ("Where to find things", "Known gaps"), `docs/motif.md` (the paging numbers of 4.2)

### 2o: the end of the part

- [x] 27. The `review` phase, by a reviewer who built nothing: stored data, the grid that Feed and Library share, and the timing of a fill. What it proves is fixed before the next step.
- [x] 28. The `testing` phase, from scratch on the last commit and on both platforms: `./gradlew check --rerun-tasks`, both picture tasks, the Python tests, all flows, T-20 and T-21.
  Files: `test-report-part-2.md` (new)
- [x] 29. The `security-testing` phase. It starts the release build on `Motif_No_Model` and fills Feed there, because R8 removed `parseThemeTexts` until now.
  Files: `security-report-part-2.md` (new)
- [x] 30. The number of tests in `docs/project-overview.md`, the status in `parts.md`, and the ticks here.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-22 | unit | Given 200 rows, then 40 are read first, 20 with each step, and all 200 in order at the end. Given a row that can't be read, then only that one is missing | `RoomDesignRepositoryTest`, `DesignDaoTest` |
| T-2 | AC-21 | unit | Given a type, hidden rows and rows in no feed, then only its visible rows come, each with its number of collections | `DesignDaoTest` |
| T-3 | AC-28, AC-23 | UI | Given 200 designs scrolled to 150, when the grid turns and turns back, gets another number of columns as in a fold, is made again, or a design is saved or 20 are added, then the same design is at the same place | `PagedDesignGridTest` |
| T-4 | AC-29 | UI | Given two panes, then the first design of Feed is selected, also when its page is not loaded | `SelectFirstDesignTest`, `FeedViewModelTest` |
| T-5 | AC-20 | UI | Then "All", "Cards" and "Buttons" show, and "All" has the check and is a selected radio button | `FeedScreenTest` |
| T-6 | AC-21 | unit | Given a picked type, then the cells are of that type, and `AddQuickMix` gets it | `FeedViewModelTest` |
| T-7 | AC-17 | unit | Given each style, sliders at 0, 0.25, 0.5 and 1, and 1,000 seeds, then radius and space are in range and at most 15% away before rounding, and the press follows the table at 0.34, 0.35, 0.65 and 0.66 | `NewTokensTest` |
| T-8 | AC-16 | unit | Given 1,000 combinations with a seed and one very heavy style, tone and theme, then each comes in 80% plus its even share, within 4 points. Templates are even, never twice in a row | `ComboPickerTest` |
| T-9 | AC-19 | unit | Given only one tone, then the first repeated pair comes after 9, 6 and 3 designs, and it is the one used longest ago, or the next one when that would also repeat the style | `ComboPickerTest` |
| T-10 | AC-18, AC-19, AC-41 | unit | Given a page, then it has 20 recipes of the type, the three tags, names from the right lists, and no name of the newest 200 | `PagePlanTest` |
| T-11 | AC-17, AC-18, AC-19 | unit | Given the real files and 50 pages, then `validateRecipe` repairs nothing, a music card has the theme "music", and no triple repeats in a page while there is another choice | `NewDesignsTest` |
| T-12 | AC-18, AC-26, AC-32 | unit | Given ten samples, then a new page comes after them with the source `SHUFFLE` and the types of its templates. Given a full disk, then `Failed` and no row | `DesignDaoTest`, `RoomDesignRepositoryTest` |
| T-13 | AC-23 | unit | Given a type, then 20 designs of it are stored in one call | `AddQuickMixTest` |
| T-14 | AC-23, AC-24, AC-26 | unit | Given a slow write, when "Quick mix" is tapped twice, then one page is added. Given a failure, then `FAILED`, and "Retry" adds the page. Without a tap nothing is added | `FeedViewModelTest` |
| T-15 | AC-23, AC-26 | UI and picture | Given each state, then the footer shows its button and its line over all columns | `FeedScreenTest`, `FeedScreenScreenshotTest` |
| T-16 | AC-25 | unit | Given an empty Feed or type, then one page is made, also when the written page is reported late. Given a type picked while a mix works, then it is filled after that. Given a failure, then no second try before "Retry". Given only a design without a template, then no page is made | `FeedViewModelTest` |
| T-17 | AC-32 | unit | Given a new database or "Start fresh", then no row is written | `EncryptedDesignStorageTest` |
| T-18 | AC-21, AC-23, AC-25, AC-28 | e2e | Given a new install, then Feed has designs. "Quick mix" five times, then a turn and a return from Detail keep the name at the top. "Buttons" shows no card, also after "Quick mix" | `quick-mix.yaml` |
| T-19 | AC-35 | picture | The footer and the failure in all sizes, light and dark, on both platforms | `FeedSizesScreenshotTest` |
| T-20 | AC-25, AC-23 | e2e | Given airplane mode and a cleared app, then the flow passes | `quick-mix.yaml` |
| T-21 | AC-32 | manual | Given an older install with one save, when the new build goes over it, then the samples are first, the save is there, and "Quick mix" adds after them | Emulator |

## Decisions to check

1. **Placeholders stay on.** 4.2 of the brief has them off, and `parts.md` offered only "with or without `maxSize`". Both lose the place after a save. The price: an empty card for a moment in a very fast scroll.
2. **The first read is 40 designs, not 20.** AC-22 still holds.
3. **Fifteen pull requests, not thirteen.** 2k and 2l change the flows before the samples go. The first cut mixed about ten changed flows with a change of behavior. The documents move from 2b to 2a.
4. **Names don't repeat among the newest 200 designs.** No criterion asks for it, but two cells with one name are hard to tell apart.
5. **Texts take turns within the newest 200 designs,** because no counter is stored. A rare theme can repeat a set early.
6. **"Never the template before" (AC-16) wins over "no repeat of the last 30" (AC-19)** when both can't hold. In the simulation that was 1.8% of the designs without a taste, and 3.9% in "Cards" with one style and one tone picked.
7. **New designs go into the highest feed that exists,** so into feed 1. Part 4 decides about a new one.
8. **A type with only unreadable designs stays empty.** It counts as filled, so it shows no cell, only the footer. That needs a damaged row or a template that was removed, and "Quick mix" helps out of it. In such a database the place can also be off by one design for each unreadable one, because `filter` of Paging does not count it (`PageStore.kt`, read and not tried). With two panes such a design at the start of Feed opens by itself, and Detail says that it was not found.

## Needs approval

- **Four libraries and the module `:domain:taste`,** both already in `requirements.md`: `paging-common`, `paging-compose`, `paging-testing` 3.5.3 and `room3-paging` 3.0.3.
- **More than 15 minutes of device time** each for 2k, 2l and 2m: eleven flows change and run on both platforms.
- **The rules** in `.claude/rules/` change as step 26 says.
- **Hard to undo:** a new install gets no samples. No table changes.

## Risks

**This part is safe only if** an index means the same design before and after every write. The probe saw it on both platforms, and T-3 keeps it.

| Risk | What we do |
|---|---|
| R8 removes something that Paging or the texts need | Step 25 starts a release build before the end of the part, and step 29 fills Feed in one |
| `slider-ends.yaml` can't be made stable with random designs | 2l stops and reports. The other three flows don't depend on it |
| Feed scrolls slower with paging, placeholders and the fade | Step 25 gives an early number. If it is bad, the fade goes first |

## Changes to the plan

- **Step 4: `feed(type)` leaves out a row that can't be read with `flatMap`, not with `filter`.** So each row is read once and not twice. In Paging 3.5.3 both keep the same places (`PageEvent.kt`), so decision 8 still holds.
- **Step 4: `FakeDesignRepository` takes a list of templates,** as `FakeTemplateRepository` does, because a `Design` does not name its type. Without it `feed(type)` could not answer for one type.
- **Step 6: `PagedDesignGridTest` reads from a source that suspends at each read, as Room does.** With one that answers at once, Paging 3.5.3 throws an `IndexOutOfBoundsException` after a jump (`PageFetcherSnapshotState.kt`, line 456): it has already dropped the page that the last hint names. With `maxSize = 100` the app could reach the same crash without a jump and with a source that suspends, so `maxSize` changed in step 7.
- **Step 7: the fakes tell more.** The pages of `FakeDesignRepository` say that everything is loaded, or `asSnapshot` waits for ever on the cached flow of the ViewModel. `FakeCollectionDao` tells `FakeDesignDao` the number of collections, because Feed now reads it in its own query. One test of `RoomDesignRepositoryTest` went with `observeDesigns`: the test of `feed` for a row that can't be read checks the same titles.
- **Step 7: `maxSize` is 120, not 100.** A cell up to 60 places after the last loaded one is no jump. Paging then reads up to 80 designs after the page that the hint names. That page can have 40, and with 100 Paging dropped it. When the grid was no longer on the screen, the next write to `designs` threw in the scope that reads the pages. In the app that is `viewModelScope`, so it would end the app. A test in `RoomDesignRepositoryTest` fails with 100 and passes with 120. A jump can still crash with 120, but only with a source that answers at once: with reads that suspend, a jump to index 150 and a sweep over all targets passed (run once, not kept). The table of the probe and `PagedDesignGridTest` keep their 100.
- **Step 8: `ChoiceChips` takes any kind of choice,** with a function for its text, and an optional padding at its ends. So Library passes its tags and Feed its types, both with `null` for "All".
- **Step 9: the half of T-6 for `AddQuickMix` comes with the footer in step 17,** because nothing makes designs before that.
- **Step 10: `StyleValues.kt` also has `StylePreset.rangeOf(token)`,** which `newValue` and `newTokens` share.
- **Step 12: `rule/` of `:domain:taste` has 6 files, not 5.** `LastUse.kt` says how long ago something was used. Pairs, sets of texts and names all follow it.
- **Step 12: `DesignMaterial` refuses a template without texts and a tone without words,** so the picker needs no fallback.
- **Step 14: T-11 plans its 50 pages four times:** "All" without a taste, and "All", "Cards" and "Buttons" with one style and one tone picked. Without a taste no page has the same template, palette and style twice, so the rule about it would not be tried.
- **Step 16: all of `AddQuickMix` runs on `Dispatchers.Default`, not only `planPage`.** The newest 200 designs come out of the database as JSON, and reading them would hold up the main thread too.
- **Step 16: `DESIGNS_IN_A_PAGE` is public,** because the texts of the footer name it. `NewDesignsTest` uses it in place of its own 20.
- **Step 17: the footer lays out all its lines and shows one.** So it has the same height in each state, also with large text, where the line of the failure is the longest.
- **Step 17: more pictures changed than the four new ones.** `feedLight` and `feedDark` show the end of their three designs, and on iOS the swipe of `scrolledLight` and `scrolledDark` ends at the end of the grid. All four have the footer now.
- **Step 19: `output.first` is found by its place, not by counting.** Maestro counts the names of one row by their height, so a name of two lines or the selected cell can change their order. Where Feed has three columns, as in the window of `panes.yaml`, `output.second` can be the third design.
- **Step 19: the flows look for a cell as `"<name>, .*"`,** also in `CELL` of `panes.yaml`. The name alone is not enough, because it is also the title of Detail, and on Android the first sample shows the name of the second one as its song. The type is not read, because Android gives only the name.
- **Step 19: the name at the end of Feed is the one of the last cell.** iOS also names cells that are behind the top bar, and a tap there opens nothing.
- **Step 20: `slider-ends.yaml` needs no measured height.** Maestro 2.14.0 can start a swipe at a point inside an element, so each drag starts at 1% or 99% of the slider itself, wherever the slider is. On the `Motif_No_Model` that is 78 and 1266 of 1344 pixels, inside the 90 pixels of the back gesture on each side. The same drag beside the slider leads back to Feed. The end of a drag is now 10% or 90% of the screen and no longer its middle.
- **Step 20: `blur.yaml` drags "Surface opacity" to the left first.** Five of the seven styles have a solid surface, and behind one no blur shows, so both pictures would be the same.
- **Step 20: `shuffle.yaml` also compares every color of the prompt.** The first and the last color of the panel are only two of the four that it checked before.
- **Step 20: `shared/scroll-to-control.yaml` is new.** All four flows scroll a control above "Shuffle" with it.
- **Step 21: only the newest check of `fillIfEmpty()` can start a page.** A newer check and the start of a mix cancel the one before. So a check that read "empty" before a page was written, or before a mix failed, ends without an effect.
- **Step 21: `AfterLoadingWait.kt` is new.** The footer and the empty grid both wait 300 ms before they show `MotifLoadingIndicator`.
- **Step 21: `emptyLight` and `emptyDark` change here and not in step 22,** because they now show `FeedProblem`.
- **Step 22: T-17 checks that the storage only opens the database.** It has no way to write a row any more, because it gets the `DatabaseGate` and nothing else.
- **Step 23: three new files in `shared/`.** `scroll-to-quick-mix.yaml` leads to the end of Feed, `add-quick-mix.yaml` taps there and sees the grid grow, and `assert-only-buttons.yaml` looks for a card on each screen down to the end.
- **Step 23: `quick-mix.yaml` reads the name of the top design in Detail.** The first cell that Maestro finds can be one behind the top bar, on both platforms. The place itself is compared as a picture, as in `turn-ios.yaml`.
- **Step 23: `smoke.yaml` on a cleared app on iOS is the run inside `ios_error_screen.sh`,** which starts it on a new simulator.
- **Step 24: 32 new pictures on each platform,** the footer and the failure at eight sizes, light and dark. The footer is pictured in its state "ready". `FeedProblem` shows the longest line, the one of the failure.
- **Step 26: `frame_times.py` takes a name on the first screen of Feed,** because it does not scroll. Its example drags "Corner radius" now: a button has no "Blur".
- **After step 26: the footer also shows without a cell, as decision 8 says.** Until then `PagedDesignGrid` drew it only when there was a cell, so a type with only designs that can't be read or have no template had no "Quick mix". The ViewModel now reads the first design and says in `firstHasNoCell` when it can have no cell. Only then does the grid show a footer without cells, and only after its pages were read. "Not loading and no cells" is not enough: when an empty Feed fills itself, the first design is known before the new pages are, and the footer would show for a moment.
- **After step 26: a footer without cells has its own key.** With the same key the grid follows the footer when the first cells come in, and Feed would start at its end.
- **After step 26: the tests of the Feed screen have the rule `EmptyMainThread`.** When a test closes its screen, work can stay on the main thread, and Robolectric drops it with the next test. The dispatcher of Compose is one for all tests and then waits for that work for ever, so Paging shows no new pages. The rule runs that work first.
- **After step 26: one more pull request between 2n and 2o, for faster flows.** The developer asked for shorter testing times and approved it on 29 December 2026. A `visible` or `notVisible` in `while` or `when` waited up to 7 seconds at the end of each loop. Now a script compares the upper or the lower of two names. No check was taken out. Ten of the flows took 499 seconds on Android, and 850 before.
- **After step 26: Android and iOS run at the same time.** All changed flows, eleven on each platform, passed like that in 17.5 minutes. One after the other they add up to 28. Step 28 does the same, with `quick-mix.yaml` last.
- **After step 26: the testing budget changed.** While building, a changed flow runs once on Android only, and an iOS-only flow once on iOS. All flows run on both platforms at the end of a part. The faster flows still ran on both, because they were the trial for it.
- **Step 27, problem 1: a picked type begins with new pages.** Until then the ViewModel kept the pages of each type. After a long scroll they no longer held the start, and Paging lost the first wishes of the new grid, so "All" showed only empty cards. Now `FeedUiState` holds the pages of the selected type, so the type and its pages change in one step, and `cellsOf` is gone. The next type cancels the job of the old pages. A turn, a return and a save keep them. `quick-mix.yaml` ends with "All" and looks for the first design.
- **Step 27, problem 2: no fade in the grid.** A design has another key than the empty card before it, so `animateItem` took each design that was read again for a new one. After a save in Detail and after a fast scroll the cards vanished and faded in. "Risks" already named the fade as the first thing to go.
- **Step 27, problem 3: a Feed that can't be read says so.** `FeedProblem` shows "Couldn't load your designs." and "Retry" when any page fails (`loadState.hasError`), also a later one. It takes the place of the grid, so after "Retry" Feed starts at its top. No new picture, because the line is shorter than the one in the pictures.
- **Step 27, problem 4: a quick mix that can't read the newest designs fails.** Until then the read error ended the app. `newestOfFeed` gives `null` when the database can't be read, and `AddQuickMix` then ends as `Failed` without a write.
- **Steps 28 to 30: the reports are in the pull request, not in files.** The rules changed with #316, which also removed the end-to-end flows. They ran one last time before that.
- **Step 29: one more try, a damaged database.** The app can end at each start without a way to "Start fresh". The gap is older than this part and gets its own pull request.

# Milestone 1, part 1: renderer and blur plan

Status: Approved

Approved by the developer on 22 December 2026, with all 8 decisions and the 4 approvals.

Part 1 of `parts.md`. It completes AC-5, AC-6, AC-20, AC-21 and AC-22.

## Approach

- A new presentation module, `:core:render`, turns a recipe into pixels. `DesignView` converts the recipe's raw values into `DesignTokens` and `Slots` once, then calls the template that `TemplateRegistry` holds for the recipe's template id. Templates never see raw values or the app theme.
- Blur is Haze 2.3.0, wrapped in `:core:designsystem`. The rest of the app only knows three names: `GlassBackdrop` (a scope), `glassSource()` (marks what gets blurred) and `glassBlur(radius, shape)` (blurs what is behind). Swapping the blur library later touches one file.
- `Design` now carries its `Recipe`. A new `TemplateRepository` gives the manifest, so Detail can fill in missing values from the template's defaults. In this part the repository returns the one manifest from code. Part 2 swaps it for asset files without touching Detail.
- Detail replaces its title panel with a stage that shows the live design. No controls, prompt or size switch yet.
- Blur is the only unknown, so it is checked on the phone in this part, before anything is built on it.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    app[":app<br/>unchanged"]
    feedImpl[":feature:feed:impl<br/>changed: tests only"]
    detailImpl[":feature:detail:impl<br/>CHANGED: stage with DesignView,<br/>ViewModel resolves the recipe"]
    render[":core:render<br/>NEW: DesignTokens, Slots, DesignView,<br/>TemplateRegistry, part(), MusicCard03"]
    designsystem[":core:designsystem<br/>CHANGED: GlassBackdrop, glassSource,<br/>glassBlur, blur in GlassSurface,<br/>circles in MotifBackground"]
    domDesign[":domain:design<br/>CHANGED: Design has a Recipe,<br/>TemplateRepository, Recipe.resolved,<br/>musicCard03 moves here"]
    domGen[":domain:generation<br/>changed: imports musicCard03<br/>from :domain:design"]
    dataDesign[":data:design<br/>CHANGED: sample recipes,<br/>InMemoryTemplateRepository"]
    testing[":core:testing<br/>changed: FakeTemplateRepository,<br/>sampleDesign()"]
    arch[":architecture-tests<br/>changed: render and Haze rules"]
    haze(["Haze 2.3.0<br/>NEW library: haze, haze-blur"])

    app --> detailImpl
    app --> feedImpl
    app --> dataDesign
    detailImpl --> render
    detailImpl --> domDesign
    detailImpl --> designsystem
    feedImpl --> domDesign
    feedImpl --> designsystem
    render --> domDesign
    render --> designsystem
    designsystem --> haze
    dataDesign --> domDesign
    domGen --> domDesign
    testing --> domDesign
```

Layers stay as in `conventions.md`: `:core:render` is presentation and depends on domain and on core modules. Only `:core:designsystem` depends on Haze.

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Feed as FeedScreen
    participant Entry as detailEntry
    participant VM as DetailViewModel
    participant Designs as DesignRepository
    participant Templates as TemplateRepository
    participant Screen as DetailScreen
    participant View as DesignView (:core:render)
    participant Tpl as MusicCard03
    participant Glass as glassSource / glassBlur (Haze)

    User->>Feed: tap "Tidal Glass"
    Feed->>Entry: navigate(DetailNavKey(id))
    Entry->>VM: create(key)
    VM->>Designs: observeDesign(id)
    alt design exists
        Designs-->>VM: Design(id, recipe)
        VM->>Templates: template(recipe.template)
        alt manifest found
            Templates-->>VM: TemplateManifest
            VM->>VM: recipe.resolved(manifest), missing values get defaults
            VM-->>Screen: state(design, recipe, isLoading = false)
            Screen->>View: DesignView(recipe, highlightedToken = null)
            View->>View: recipe.toDesignTokens(), Slots(recipe.slots)
            View->>Tpl: TemplateRegistry[recipe.template](tokens, slots)
            Tpl->>Glass: background marks glassSource()
            Tpl->>Glass: card calls glassBlur(t.blur, shape)
            Glass-->>User: card shows the blurred background
        else unknown template id
            Templates-->>VM: null
            VM-->>Screen: state(design = null, isLoading = false)
            Screen-->>User: "This design no longer exists"
        end
    else no such design
        Designs-->>VM: null
        VM-->>Screen: state(design = null, isLoading = false)
        Screen-->>User: "This design no longer exists"
    end
    User->>Tpl: press the play button
    Tpl-->>User: button scales with t.press and toggles Play / Pause
```

## Data and API

`:domain:design`

```kotlin
data class Design(val id: DesignId, val recipe: Recipe) {
    val title: String get() = recipe.title
}

interface TemplateRepository {
    suspend fun templates(): List<TemplateManifest>
    suspend fun template(id: String): TemplateManifest?
}

fun Recipe.resolved(manifest: TemplateManifest): Recipe   // fills missing tokens and slots from the manifest
val musicCard03: TemplateManifest                         // moved from :domain:generation, values unchanged
```

`:core:designsystem`

```kotlin
@Composable fun GlassBackdrop(content: @Composable () -> Unit)            // one blur scope
@Composable fun Modifier.glassSource(): Modifier                          // what is behind the glass
@Composable fun Modifier.glassBlur(radius: Dp, shape: Shape): Modifier    // no-op at 0 dp or outside a GlassBackdrop
```

`:core:render`

```kotlin
@Immutable data class DesignTokens(/* as in brief 6.3 */)
@Immutable class Slots(private val values: Map<String, String>) { operator fun get(name: String): String }

fun Recipe.toDesignTokens(): DesignTokens
val LocalHighlightedToken: ProvidableCompositionLocal<String?>
@Composable fun Modifier.part(vararg tokens: String): Modifier

@Composable fun DesignView(recipe: Recipe, highlightedToken: String?, modifier: Modifier = Modifier)
internal val templateRegistry: Map<String, @Composable (DesignTokens, Slots) -> Unit>
@Composable internal fun MusicCard03(t: DesignTokens, s: Slots)
```

`:feature:detail:impl`

```kotlin
internal data class DetailUiState(
    val design: Design? = null,
    val recipe: Recipe? = null,     // resolved: what the stage draws. Part 4 edits it
    val isLoading: Boolean = true,
)
```

## Behavior

- **Conversion.** Colors: `#RRGGBB` to `Color`. `surfaceAlpha` 14 becomes 0.14f. Sizes become `Dp`. `font`: `sans`, `serif`, `mono` become `FontFamily.SansSerif`, `Serif`, `Monospace`. `press` follows the table in brief 6.3. `onPrimary` comes from `readableTextColor(primary)` in `Contrast.kt`.
- **Never crash on a thin recipe.** Detail always passes a resolved recipe. `DesignView` still guards itself: a token missing from the recipe gets a neutral fallback (`borderWidth` 0, `blur` 0 and so on), a missing slot is an empty text, and an unknown template id draws nothing.
- **Blur structure.** Haze can't blur a panel that sits inside its own source. So a glass template has the background (with the accent circle) as one child marked `glassSource()`, and the card as its sibling. `DesignView` wraps each design in its own `GlassBackdrop`, so a design's blur never mixes with the app's.
- **App glass.** `MotifBackground` opens the app's `GlassBackdrop`, and its gradient is the source. It gains two soft circles in the theme's primary color, because blurring a smooth gradient shows nothing. `GlassSurface` calls `glassBlur(20.dp, shape)`. A `GlassSurface` used outside `MotifBackground`, as in some tests, draws as it does today.
- **Template rules of brief 6.5 hold.** `t.name` and `s["name"]` only, each `.part(...)` on its own line, state in `remember`. The template's "Play" and "Pause" descriptions stay in the template file, not in `strings.xml`, because the file is also the export source later.
- **Stage.** A rounded, clipped box that fills the space under the top row. The design is drawn at the stage's own size. Scaling to Phone, Foldable and Tablet comes in part 5.
- **Rotation.** The ViewModel survives, and the template's own state (playing or paused) uses `remember`, so it resets on rotation. That is what the brief's template example does.
- **Sample data.** Six `music_card_03` recipes with different values. "Tidal Glass" is the recipe of brief 6.7 with `blur` 24. "Paper Lantern" has `blur` 0, for the blur comparison.

## Steps

- [x] 1. Glass blur in the design system (AC-21, AC-22)
      Files: `gradle/libs.versions.toml` (change: `haze = "2.3.0"`, `haze`, `haze-blur`), `core/designsystem/build.gradle.kts` (change), `core/designsystem/K/core/designsystem/GlassBlur.kt` (new), `GlassSurface.kt` (change), `MotifBackground.kt` (change), `architecture-tests/T/architecture/GlassRulesTest.kt` (new: only `core.designsystem` imports `dev.chrisbanes.haze`), Feed and benchmark screenshot baselines (re-recorded)
      Check: `./gradlew :core:designsystem:test :architecture-tests:test recordRoborazziDebug verifyRoborazziDebug`
- [x] 2. A design carries a recipe (AC-5)
      Files: `domain/design/K/domain/design/Design.kt` (change), `Recipe.kt` (change: `resolved`), `TemplateRepository.kt` (new), `TemplateManifests.kt` (new: `musicCard03`), `domain/generation/K/domain/generation/BenchmarkCases.kt` (change: manifest removed, import), the generation files and tests that name `musicCard03` (change: import), `domain/design/T/domain/design/DesignTest.kt` (change), `RecipeResolvedTest.kt` (new), `core/testing/K/core/testing/FakeTemplateRepository.kt` (new), `SampleDesigns.kt` (new: `sampleDesign(id, title)`), `FakeDesignRepository.kt` (unchanged API), Feed and Detail tests that build a `Design` (change)
      Check: `./gradlew :domain:design:test :domain:generation:test :feature:feed:impl:test :feature:detail:impl:test`
- [x] 3. Sample recipes and the template repository in data (AC-5)
      Files: `data/design/K/data/design/InMemoryDesignRepository.kt` (change), `InMemoryTemplateRepository.kt` (new), `DesignDataModule.kt` (change: second `@Binds`), `data/design/build.gradle.kts` (change: test dependencies), `data/design/T/data/design/InMemoryDesignRepositoryTest.kt` (new)
      Check: `./gradlew :data:design:test`
- [x] 4. The render module (AC-5)
      Files: `settings.gradle.kts` (change), `core/render/build.gradle.kts` (new: `motif.android.library`, `motif.android.compose`), `core/render/K/core/render/DesignTokens.kt`, `Slots.kt`, `RecipeTokens.kt` (`toDesignTokens`), `Part.kt`, `DesignView.kt`, `TemplateRegistry.kt` (all new), `core/render/T/core/render/RecipeTokensTest.kt` (new), `architecture-tests/T/architecture/RenderRulesTest.kt` (new: render imports nothing from `feature` or `data`, templates import neither `MaterialTheme` nor `MotifTheme`)
      Check: `./gradlew :core:render:test :architecture-tests:test`
- [x] 5. The `music_card_03` template (AC-6, AC-20)
      Files: `core/render/K/core/render/templates/MusicCard03.kt` (new), `MusicCard03Preview.kt` (new), `TemplateRegistry.kt` (change: entry), `core/render/T/core/render/TemplateRegistryTest.kt` (new: every manifest id has an entry)
      Check: `./gradlew :core:render:test`
- [x] 6. Detail draws the design (AC-5, AC-6)
      Files: `feature/detail/impl/build.gradle.kts` (change: `projects.core.render`), `feature/detail/impl/K/feature/detail/impl/DetailUiState.kt`, `DetailViewModel.kt`, `DetailScreen.kt` (change), `feature/detail/impl/T/feature/detail/impl/DetailViewModelTest.kt` (change), `DetailScreenTest.kt` (new), `DetailScreenScreenshotTest.kt` (new, light and dark), `feature/detail/impl/src/test/resources/robolectric.properties` (new), baselines in `feature/detail/impl/src/test/screenshots/` (new)
      Check: `./gradlew :feature:detail:impl:test recordRoborazziDebug verifyRoborazziDebug`
- [x] 7. End-to-end flow and docs (AC-6)
      Files: `.maestro/smoke.yaml` (change: tap Play, see Pause), `.maestro/blur.yaml` (new: opens "Tidal Glass" and "Paper Lantern" and takes a screenshot of each), `docs/project-overview.md` (change: `:core:render`, Haze, known gaps), `docs/motif.md` (change: blur decision in "Still open", sections 6.5, 6.6 step 5 and 8), `.claude/rules/conventions.md` (change: `GlassBackdrop`, `glassSource`, `glassBlur` in the Theme line)
      Check: `./gradlew check`, then on the phone `maestro test .maestro/smoke.yaml .maestro/blur.yaml`

## Changes to the plan

- **Step 7: Maestro passed on the emulator, not on the phone.** On the vivo, Maestro's helper stopped answering and its install was declined on the phone, so the same steps were run there through `adb` (see the test report).
- **Record and verify are two calls.** `recordRoborazziDebug verifyRoborazziDebug` in one Gradle call compares with the old baselines and fails. Steps 1 and 6 were checked with two calls.
- **Rounded corners.** Haze 2.3.0 only reads from `BlurredEdgeTreatment` whether it is bounded, not its shape. `glassBlur` puts `clip(shape)` before `hazeBlur`.
- **`Slots` returns an empty text** for a missing name, as this plan says. The brief's `getValue` would crash, so 6.3 of the brief was changed too.
- **Step 2 and step 3 belong together.** `:data:design` does not compile between them, because `Design` has a new constructor.
- **Smoke flow.** It checked that "Slow Harbor" is not visible in Detail, but that is now the song title inside "Tidal Glass". It checks "Paper Lantern" instead.
- **T-10** checks the manifests of `:domain:design`, because `:core:render` can't see the `internal` repository in `:data:design`.
- **Stage background.** `design.md` gives the stage a `surface` color at 30%. The design covers the whole stage until part 5 scales it, so only the border and the clip are there now.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-5 | unit | Given a recipe with every token, when it is converted, then each `DesignTokens` value matches: hex to color, 14 to 0.14f, 28 to 28.dp, each font, and `onPrimary` is the readable one | `core/render/T/core/render/RecipeTokensTest.kt` |
| T-2 | AC-5 | unit | Given `pressEase` `spring`, `smooth` and `linear`, then `press` is the spring of brief 6.3, or a tween with `pressDuration` and the right easing | same |
| T-3 | AC-5 | unit | Given a recipe with no tokens at all, when it is converted, then it doesn't throw and uses the fallbacks. Given `Slots` without a name, then it returns an empty text | same |
| T-4 | AC-5 | unit | Given a recipe with 2 of 12 tokens and 1 of 2 slots, when `resolved(manifest)` runs, then the other 10 tokens and the other slot are the manifest's defaults and the 3 given values are kept | `domain/design/T/domain/design/RecipeResolvedTest.kt` |
| T-5 | AC-5, AC-6 | unit | Given a design whose recipe has only 4 tokens, when Detail's ViewModel loads it, then the state's recipe has all 12. Given an unknown design id or an unknown template id, then `design` is null and loading is over | `feature/detail/impl/T/.../DetailViewModelTest.kt` |
| T-6 | AC-6 | UI | Given `DetailScreen` with a `music_card_03` recipe, then the slot texts are shown, and when "Play" is clicked, then "Pause" is shown | `feature/detail/impl/T/.../DetailScreenTest.kt` |
| T-7 | AC-6 | UI | Given `DetailScreen` with no design, then the not-found text is shown and no design | same |
| T-8 | AC-6 | screenshot | Detail with "Tidal Glass" in light and in dark mode, 412 x 915 | `feature/detail/impl/T/.../DetailScreenScreenshotTest.kt` |
| T-9 | AC-5 | unit | Every sample design passes `validateRecipe` with no repair, ids are unique, and there is one with `blur` 24 and one with `blur` 0 | `data/design/T/data/design/InMemoryDesignRepositoryTest.kt` |
| T-10 | AC-6 | unit | Every manifest the template repository returns has an entry in `templateRegistry` | `core/render/T/core/render/TemplateRegistryTest.kt` |
| T-11 | AC-22 | architecture | Only files in `core.designsystem` import `dev.chrisbanes.haze` | `architecture-tests/T/architecture/GlassRulesTest.kt` |
| T-12 | AC-22 | architecture | `core.render` imports nothing from `feature` or `data`. Files in `core.render.templates` import neither `MaterialTheme` nor anything from `core.designsystem` except the glass functions | `architecture-tests/T/architecture/RenderRulesTest.kt` |
| T-13 | Milestone 0 stays comparable | unit | The existing prompt, parser and benchmark tests pass unchanged after `musicCard03` moves | `domain/generation/T/...` (existing) |
| T-14 | AC-6 | e2e, phone | Feed, tap "Tidal Glass", see the design, tap "Play", see "Pause", Back, see Feed | `.maestro/smoke.yaml` |
| T-15 | AC-20 | e2e, phone | Open "Tidal Glass" (`blur` 24) and "Paper Lantern" (`blur` 0) and take a screenshot of each. Then: the circle's edge is soft behind the first card and sharp behind the second | `.maestro/blur.yaml`, then a look at the two images |
| T-16 | AC-21 | manual, phone | Feed in light mode and in dark mode (`adb shell cmd uimode night yes`), screenshot of each. Then: the background circles are blurred where a cell covers them and sharp beside it | `adb exec-out screencap` |
| T-17 | all | build | `./gradlew check` passes | |

AC-20 also says "moving the `blur` slider to 0 makes it sharp". The slider arrives in part 4, so here two recipes show it, and part 5's final test repeats it with the slider.

## Decisions to check

1. **`Design(id, recipe)`, with `title` read from the recipe.** The title is no longer a second field that could disagree with the recipe. Every test that built `Design(id, "title")` moves to `sampleDesign(id, title)` in `:core:testing`.
2. **`TemplateRepository` now, with an in-memory version.** It costs one interface and one small class in this part, and Detail's ViewModel does not change again when part 2 reads asset files.
3. **`musicCard03` moves from `:domain:generation` to `:domain:design`.** The renderer and Detail need it, and they must not depend on generation (AC-11). Its values don't change.
4. **Two soft circles in `MotifBackground`.** Without something behind the panels, the app's blur can't be seen or proven (AC-21). This changes the look of every screen a little, and the Feed and benchmark baselines are recorded again.
5. **Glass functions read a `CompositionLocal`** (`GlassBackdrop`) instead of taking a state parameter. A template then stays `(t: DesignTokens, s: Slots)` and needs only one extra line, `.glassSource()`.
6. **A screenshot test for Detail already in this part**, though the full set of sizes is part 5. It is the cheapest proof that the renderer draws, and it shows early whether Haze runs under Robolectric.
7. **The brief is updated for Haze in this part**, not in part 5, so the brief and the code never disagree: "Still open", 6.5 (the example template gets a source), 6.6 step 5 and section 8.
8. **Play and Pause descriptions stay inside the template file.** `conventions.md` wants user-facing text in `strings.xml`, but a template is content and later the export source (brief 6.5).

## Needs approval

- **Haze 2.3.0**, artifacts `dev.chrisbanes.haze:haze` and `haze-blur`. You chose Haze in decision 2 of the requirements. This line names the exact artifacts.
- **New module `:core:render`.**
- **The look change in `MotifBackground`** (decision 4 above).
- **Installing Maestro** from mobile.dev's Homebrew tap, when testing starts. Already approved in decision 1 of the requirements.

## Risks

| Risk | What we do |
|---|---|
| Haze's API was read from its docs pages, not from the library. Names such as `hazeBlur`, `HazeInput.Backdrop` and the `HazeBlurStyle` builder may differ in detail | The builder reads the real signatures from the resolved library before writing `GlassBlur.kt`. The wrapper's own three functions don't change |
| The docs don't say whether `hazeBlur` follows a rounded `clip`. | Checked on the phone in step 5. If corners stay square, the builder uses Haze's mask or edge treatment inside `glassBlur` |
| Haze may not draw, or may fail, under Robolectric. Its docs ask for SDK 35 or newer, and the project runs 37 | Screenshot baselines are recorded whatever Haze draws there. If it throws, `glassBlur` is skipped when `LocalInspectionMode` is on or in tests through a missing `GlassBackdrop`. Blur itself is proven on the phone |
| Haze's default style may add its own tint or noise over a design | `glassBlur` sets the radius and turns tint and noise off. The template draws its own surface color |
| The vivo may block Maestro's helper apps or ask on screen | If so, you tap Allow once on the phone. Fallback: the `Pixel_10_Pro_XL` emulator for the flow, and `adb` screenshots from the vivo for blur |
| Six blurred cells in Feed could cost frames | Looked at on the phone in T-16. If scrolling stutters, Feed cells drop the blur and Detail keeps it |
| Changing `Design` touches many tests at once | Step 2 is only that change, and four modules' tests run before the next step |

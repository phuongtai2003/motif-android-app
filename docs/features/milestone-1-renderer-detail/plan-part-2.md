# Milestone 1, part 2: template files and two more templates plan

Status: Approved

Approved through the developer's instruction of 23 December 2026: "recheck the plan, update if necessary and build with opus 5.6". The decisions below were not reviewed one by one. They are listed again in the pull request.

Part 2 of `parts.md`. It completes AC-1, AC-2, AC-3, AC-4, AC-23, AC-26 and AC-30.

## Approach

- A template's manifest lives in one place: a JSON file in the assets of `:data:design`, as the brief says (6.1). `AssetTemplateRepository` parses the files once, off the main thread. The `musicCard03` constant leaves production code. The benchmark asks the repository for `music_card_03`, and a test pins the file to the values Milestone 0 measured.
- `sharedTokens` in code stays the rule for token names, types and ranges. The validator and Milestone 0's prompt read it without loading a file. `tokens.json` adds the prompt wording, and a test checks that both agree. No Milestone 0 logic changes.
- Two new templates, `sampler_01` and `cta_button_01`, follow the rules of brief 6.5. Tests read the template source files and the manifest files, so a template that breaks a rule the Compose export needs fails the build now, not in Milestone 7.
- Every manifest prompt names every token of its template. Otherwise a slider would change the design but not the prompt.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    detailImpl[":feature:detail:impl<br/>changed: tests only"]
    benchImpl[":feature:benchmark:impl<br/>changed: tests only"]
    render[":core:render<br/>CHANGED: Sampler01, CtaButton01,<br/>registry, template file tests,<br/>template screenshots"]
    domDesign[":domain:design<br/>CHANGED: TemplateManifest gets type<br/>and prompts, ComponentType,<br/>TokenWording, repository gets tokenWording"]
    domGen[":domain:generation<br/>CHANGED: RunModelBenchmark reads<br/>the manifest from TemplateRepository"]
    dataDesign[":data:design<br/>CHANGED: AssetTemplateRepository,<br/>JSON parsers, 10 sample designs"]
    assets[("assets<br/>NEW: tokens.json,<br/>templates/music_card_03.json,<br/>sampler_01.json, cta_button_01.json")]
    testing[":core:testing<br/>changed: musicCard03 fixture,<br/>FakeTemplateRepository"]

    detailImpl --> render
    detailImpl --> domDesign
    benchImpl --> domGen
    render --> domDesign
    domGen --> domDesign
    dataDesign --> domDesign
    dataDesign --> assets
    testing --> domDesign
    render -. "tests read the files" .-> assets
```

## Main flow

```mermaid
sequenceDiagram
    participant VM as DetailViewModel
    participant Repo as AssetTemplateRepository
    participant Assets as assets/templates/*.json
    participant Parser as parseTemplateManifest
    participant Manifest as TemplateManifest.init
    participant View as DesignView
    participant Registry as templateRegistry

    VM->>Repo: template("sampler_01")
    alt first call
        Repo->>Assets: list and read every file (Dispatchers.IO)
        Assets-->>Repo: JSON text
        Repo->>Parser: parseTemplateManifest(text)
        Parser->>Manifest: TemplateManifest(...)
        alt file breaks a rule
            Manifest-->>Repo: IllegalArgumentException that names the template
            Note over Repo: A broken file is a build mistake.<br/>The tests of this part read every file,<br/>so it fails on the computer, not on the phone.
        else valid
            Manifest-->>Repo: manifest
            Repo->>Repo: keep the list in memory
        end
    else later calls
        Repo->>Repo: answer from memory
    end
    Repo-->>VM: TemplateManifest or null
    VM->>VM: recipe.resolved(manifest)
    VM-->>View: state.recipe
    View->>Registry: templateRegistry["sampler_01"]
    Registry-->>View: Sampler01(tokens, slots)
```

## Data and API

`:domain:design`

```kotlin
enum class ComponentType { CARD, BUTTON, INPUT, TOGGLE, NAVIGATION, LIST, CHART, LOADER, DATE_PICKER, EMPTY_STATE }

data class TemplateManifest(
    val id: String,
    val type: ComponentType,
    val component: String,
    val styles: List<String>,
    val slots: Map<String, SlotSpec>,
    val tokens: Map<String, TokenValue>,
    val prompt: String,
    val responsivePrompt: String,
    val vaguePrompt: String,
)   // init also checks: every {placeholder} in prompt is one of tokens, and every token value fits its TokenSpec

data class TokenWording(val unit: String, val phrases: List<TokenPhrase>)
data class TokenPhrase(val text: String, val max: Int? = null, val option: String? = null)

interface TemplateRepository {
    suspend fun templates(): List<TemplateManifest>
    suspend fun template(id: String): TemplateManifest?
    suspend fun tokenWording(): Map<String, TokenWording>
}
```

`:data:design`

```kotlin
internal fun parseTemplateManifest(json: String): TemplateManifest
internal fun parseTokenWording(json: String): Map<String, TokenWording>
internal class AssetTemplateRepository @Inject constructor(@ApplicationContext context: Context) : TemplateRepository
```

`:domain:generation`

```kotlin
class RunModelBenchmark(engine, generateRecipe, generateRecipeBatch, repository, templateRepository: TemplateRepository, timeSource)
```

### `tokens.json`

`type`, `min`, `max` and `options` repeat `sharedTokens`, as in brief 6.2, and a test keeps them equal. In a phrase text, `{value}` is this token's value with its unit, `{name}` is the color name, and `{otherToken}` is another token's value with its unit.

```json
{
  "bg": { "type": "color", "phrases": [{ "text": "{name} ({value})" }] },
  "surface": { "type": "color", "phrases": [{ "text": "{name} ({value})" }] },
  "primary": { "type": "color", "phrases": [{ "text": "{name} ({value})" }] },
  "accent": { "type": "color", "phrases": [{ "text": "{name} ({value})" }] },
  "text": { "type": "color", "phrases": [{ "text": "{name} ({value})" }] },
  "surfaceAlpha": {
    "type": "number", "promptUnit": "%", "min": 5, "max": 100,
    "phrases": [
      { "max": 30, "text": "mostly see-through ({value} opacity)" },
      { "max": 75, "text": "semi-transparent ({value} opacity)" },
      { "max": 99, "text": "almost solid ({value} opacity)" },
      { "max": 100, "text": "fully solid" }
    ]
  },
  "radius": {
    "type": "number", "promptUnit": "px", "min": 0, "max": 40,
    "phrases": [
      { "max": 4, "text": "sharp corners" },
      { "max": 16, "text": "slightly rounded corners ({value})" },
      { "max": 40, "text": "very rounded corners ({value})" }
    ]
  },
  "blur": {
    "type": "number", "promptUnit": "px", "min": 0, "max": 32,
    "phrases": [
      { "max": 0, "text": "no background blur" },
      { "max": 10, "text": "a light background blur ({value})" },
      { "max": 20, "text": "a medium background blur ({value})" },
      { "max": 32, "text": "a strong background blur ({value})" }
    ]
  },
  "space": {
    "type": "number", "promptUnit": "px", "min": 8, "max": 32,
    "phrases": [
      { "max": 12, "text": "tight padding ({value})" },
      { "max": 22, "text": "comfortable padding ({value})" },
      { "max": 32, "text": "generous padding ({value})" }
    ]
  },
  "borderWidth": {
    "type": "number", "promptUnit": "px", "min": 0, "max": 4,
    "phrases": [
      { "max": 0, "text": "no border" },
      { "max": 1, "text": "a hairline border ({value})" },
      { "max": 2, "text": "a thin border ({value})" },
      { "max": 4, "text": "a thick border ({value})" }
    ]
  },
  "font": {
    "type": "option", "options": ["sans", "serif", "mono"],
    "phrases": [
      { "option": "sans", "text": "a clean sans-serif font" },
      { "option": "serif", "text": "an elegant serif font" },
      { "option": "mono", "text": "a monospace font" }
    ]
  },
  "pressEase": {
    "type": "option", "options": ["spring", "smooth", "linear"],
    "phrases": [
      { "option": "spring", "text": "a springy press animation" },
      { "option": "smooth", "text": "a smooth press animation ({pressDuration})" },
      { "option": "linear", "text": "a plain, linear press animation ({pressDuration})" }
    ]
  },
  "pressDuration": {
    "type": "number", "promptUnit": "ms", "min": 80, "max": 600,
    "phrases": [{ "max": 600, "text": "{value}" }]
  }
}
```

### Manifests

`music_card_03.json`: id, component, styles, slots and tokens exactly as in brief 6.4 (they are what Milestone 0 measured). New values:

- `type`: `card`
- `prompt`: "Design a music player card. Put it on a {bg} background with a large {accent} circle behind the card. The card surface is {surface}, {surfaceAlpha}, with {blur}, {radius} and {space}. Use a gradient from {primary} to {accent} for the square album art. Set the title and subtitle in {text} with {font}. Add a round {primary} play button with {pressEase}."
- `responsivePrompt`: "Keep the card at most 320px wide and centered on larger screens."
- `vaguePrompt`: "Design a nice modern music player card."

`sampler_01.json`

- `type`: `card`, `component`: "sample card", `styles`: `["minimal", "glassmorphism"]`
- `slots`: `title` (24, "Weekend Plans"), `body` (64, "Three friends, two bikes and a ferry that leaves at nine."), `action` (16, "Count me in")
- `tokens`: `bg` #EEF1F6, `surface` #FFFFFF, `surfaceAlpha` 70, `primary` #3D5AFE, `accent` #FF7A59, `text` #1B1F2A, `radius` 20, `blur` 16, `space` 20, `borderWidth` 1, `font` sans, `pressEase` spring, `pressDuration` 220
- `prompt`: "Design a sample card that shows a whole visual style. Put it on a {bg} background with a large {accent} circle behind the card. The card surface is {surface}, {surfaceAlpha}, with {blur}, {radius} and {space}. Give the card {borderWidth}. Start it with a short bar that fades from {primary} to {accent}. Set a bold title and two lines of body text in {text} with {font}. Add three small {accent} dots and a full-width {primary} button with {pressEase}. Borders use the text color."
- `responsivePrompt`: "Keep the card at most 320px wide and centered on larger screens."
- `vaguePrompt`: "Design a nice card with a title, some text and a button."

`cta_button_01.json`

- `type`: `button`, `component`: "call-to-action button pair", `styles`: `["playful", "minimal"]`
- `slots`: `label` (20, "Get started"), `secondary` (20, "Maybe later")
- `tokens`: `bg` #FFF4EC, `surface` #FFFFFF, `surfaceAlpha` 100, `primary` #C8452B, `accent` #F2A541, `text` #2B1712, `radius` 28, `space` 16, `borderWidth` 2, `font` sans, `pressEase` smooth, `pressDuration` 180
- `prompt`: "Design a pair of call-to-action buttons, stacked and centered on a {bg} background. The main button is filled with {primary} and has a small {accent} dot before its label. The second button is {surface}, {surfaceAlpha}, with a {text} label. Both buttons have {radius}, {borderWidth}, {space} and {font}. Pressing a button plays {pressEase}. Borders use the text color."
- `responsivePrompt`: "Keep the buttons at most 320px wide and centered on larger screens."
- `vaguePrompt`: "Design a nice call-to-action button."

## Behavior

- **Parsing.** A manifest file has the shape of brief 6.4. A token's JSON value is read by its `TokenSpec`: a string for a color or an option, a whole number for a number. A missing key, an unknown token or a wrong value throws with the template's id in the message. Unknown extra keys are ignored.
- **Loading.** `AssetTemplateRepository` reads every file under `assets/templates/` and `assets/tokens.json` on `Dispatchers.IO`, once, and keeps the result. Two callers at the same time must not parse twice.
- **Benchmark.** `RunModelBenchmark` asks for `music_card_03`. If it is missing, it emits `BenchmarkProgress.Failed(FailureReason.UNKNOWN, ...)` before loading the model. `benchmarkCases` names the component "music player card" as text.
- **Border of 0.** In Compose, a border of `0.dp` is a hairline, not nothing. A template draws its border only when `t.borderWidth > 0.dp`.
- **`sampler_01`.** As drawn in `design.md`: the background with one accent circle is the glass source. The card is its sibling: surface with `surfaceAlpha`, `glassBlur`, radius, border in the text color, padding and gaps from `space`. Inside: a short bar with a gradient from primary to accent, the title in bold, the body, three accent dots, and a full-width button in primary with the `onPrimary` label that scales on press with `t.press` and toggles a checked look. The card is at most 320 dp wide and centered. It reads all 13 shared tokens.
- **`cta_button_01`.** Two buttons stacked and centered on the background, at most 320 dp wide, each at least 48 dp high. The first is filled with primary, has a small accent dot before its `onPrimary` label, and a border in the text color. The second is the surface color with `surfaceAlpha`, a border in the text color and a label in the text color. Both use radius, `space` as padding, the font and the press animation. No blur and no glass source.
- **Sizes.** Templates use `fillMaxWidth`, `widthIn` and weights, never a fixed page width (brief 4.3). Text wraps at 200% font size instead of being cut.
- **Sample designs.** 10 in this order: Tidal Glass, Slow Harbor, Paper Lantern, Velvet Signal (`music_card_03`), Quiet Orchard, Amber Static, Concrete Hour (`sampler_01`), Sunday Market, Night Shift, Lemon Press (`cta_button_01`). "Tidal Glass" keeps `blur` 24 and "Paper Lantern" keeps `blur` 0. "Concrete Hour" is brutalist: radius 0, border 4, mono. Each passes `validateRecipe` with no repair.
- **Template source rules (AC-26).** Checked from the file text: imports start with `androidx.compose.animation.`, `androidx.compose.foundation.`, `androidx.compose.material3.`, `androidx.compose.runtime.` or `androidx.compose.ui.`, or are the project's `DesignTokens`, `Slots`, `part`, `glassSource` and `glassBlur`. No import ends in `.*`, and the word `MaterialTheme` appears nowhere, so a wildcard import can't bring the app theme in (the part 1 test found that gap in the Konsist rule). Every `.part(` starts its line. `t` and `s` are never assigned to another name. Every `t.x` is a `DesignTokens` property, and every `s["x"]` is a slot of the manifest.

## Steps

- [x] 1. The manifest gains its type and prompts (AC-1, AC-3)
      Files: `domain/design/K/domain/design/TemplateManifest.kt` (change), `ComponentType.kt` (new), `TemplateManifests.kt` (change: new values on the constant, which stays for now), `domain/design/T/domain/design/TemplateManifestTest.kt` (new), tests that build a `TemplateManifest` (change)
      Check: `./gradlew :domain:design:test :domain:generation:test`
- [x] 2. Files, parsers and the asset repository (AC-1, AC-3)
      Files: `data/design/src/main/assets/tokens.json` (new), `data/design/src/main/assets/templates/music_card_03.json` (new), `domain/design/K/domain/design/TokenWording.kt` (new), `TemplateRepository.kt` (change), `data/design/K/data/design/TemplateJson.kt` (new), `AssetTemplateRepository.kt` (new), `InMemoryTemplateRepository.kt` (delete), `DesignDataModule.kt` (change), `data/design/build.gradle.kts` (change: `kotlinx-serialization-json`, test dependency on `:core:testing`), `core/testing/K/core/testing/FakeTemplateRepository.kt` (change), `data/design/T/data/design/TemplateFilesTest.kt` (new), `TokenWordingFileTest.kt` (new)
      Check: `./gradlew :data:design:test assembleDebug`
- [x] 3. One source for the manifest (Milestone 0 stays comparable)
      Files: `domain/generation/K/domain/generation/usecase/RunModelBenchmark.kt` (change), `BenchmarkCases.kt` (change), `core/testing/K/core/testing/TemplateFixtures.kt` (new: `musicCard03`), `domain/design/K/domain/design/TemplateManifests.kt` (delete), `domain/design/build.gradle.kts` (change: test dependency on `:core:testing`), `data/design/K/data/design/InMemoryDesignRepository.kt` (change: template ids as text), every test that imports `musicCard03` (change: import), `domain/generation/T/.../usecase/RunModelBenchmarkTest.kt` and `feature/benchmark/impl/T/.../BenchmarkViewModelTest.kt` (change)
      Check: `./gradlew test`
- [x] 4. Template checks in the renderer (AC-3, AC-4, AC-26, AC-30)
      Files: `core/render/build.gradle.kts` (change: `motif.android.screenshot`, test dependencies), `core/render/src/test/resources/robolectric.properties` (new), `core/render/T/core/render/TemplateFiles.kt` (new: reads the manifest files and template sources for tests), `TemplateRulesTest.kt` (new), `TemplateScreenshotTest.kt` (new), `TemplateRegistryTest.kt` (change), `core/render/K/core/render/templates/MusicCard03Preview.kt` (change: its recipe is a named value a test can compare), baselines in `core/render/src/test/screenshots/` (new)
      Check: `./gradlew :core:render:test`, `./gradlew recordRoborazziDebug`, then `./gradlew verifyRoborazziDebug`
- [x] 5. The `sampler_01` template (AC-1, AC-2)
      Files: `data/design/src/main/assets/templates/sampler_01.json` (new), `core/render/K/core/render/templates/Sampler01.kt` (new), `Sampler01Preview.kt` (new), `TemplateRegistry.kt` (change), baselines (new)
      Check: as step 4
- [x] 6. The `cta_button_01` template (AC-1)
      Files: `data/design/src/main/assets/templates/cta_button_01.json` (new), `core/render/K/core/render/templates/CtaButton01.kt` (new), `CtaButton01Preview.kt` (new), `TemplateRegistry.kt` (change), baselines (new)
      Check: as step 4
- [x] 7. Ten sample designs (AC-23)
      Files: `data/design/K/data/design/InMemoryDesignRepository.kt` (change), `data/design/T/data/design/InMemoryDesignRepositoryTest.kt` (change), `feature/detail/impl/T/feature/detail/impl/DetailScreenTest.kt` (change: one case per new template)
      Check: `./gradlew :data:design:test :feature:detail:impl:test`, then on the phone: open one design of each template
- [x] 8. Docs
      Files: `docs/project-overview.md` (change: module table, known gaps), `docs/motif.md` (change: 6.2 phrase rule with `{otherToken}`, 6.4 the real prompt of `music_card_03`, 7.1 the benchmark note)
      Check: `./gradlew check`

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-3 | unit | Given a manifest whose prompt has a `{placeholder}` that is not one of its tokens, or a token value outside its range or of the wrong kind, then creating it fails with the template id in the message. A valid one is created | `domain/design/T/domain/design/TemplateManifestTest.kt` |
| T-2 | AC-1 | unit | Every file under `assets/templates` parses, its file name is its id, and the ids are `music_card_03`, `sampler_01` and `cta_button_01` | `data/design/T/data/design/TemplateFilesTest.kt` |
| T-3 | AC-1 | unit | A manifest with a missing key, an unknown token or a text where a number belongs fails to parse with a clear message | same |
| T-4 | Milestone 0 | unit | `music_card_03.json` has the same id, component, styles, slots and tokens as the `musicCard03` fixture that the prompt tests of Milestone 0 use | same |
| T-5 | AC-27 groundwork | unit | In every manifest, every token except `pressDuration` is a `{placeholder}` of the prompt, and `pressDuration` only comes with `pressEase` | same |
| T-6 | AC-1, AC-3 | unit | `tokens.json` has all 13 shared tokens and no other. Type, range and options equal `sharedTokens`. Number phrases rise by `max` and end at the token's largest value. Every option has a phrase. `{otherToken}` in a phrase names a shared token | `data/design/T/data/design/TokenWordingFileTest.kt` |
| T-7 | Milestone 0 | unit | The benchmark asks the template repository for `music_card_03` and fails cleanly without loading the model when it is missing. Every existing benchmark, prompt and parser test passes | `domain/generation/T/.../usecase/RunModelBenchmarkTest.kt` and existing tests |
| T-8 | AC-3 | unit | The ids of the manifest files and the keys of `templateRegistry` are the same set | `core/render/T/core/render/TemplateRegistryTest.kt` |
| T-9 | AC-3 | unit | In every template source, every `.part(...)` name is a token of its manifest | `core/render/T/core/render/TemplateRulesTest.kt` |
| T-10 | AC-2 | unit | Every token of a manifest is read by its template source (`t.press` stands for `pressEase` and `pressDuration`, and `t.onPrimary` needs `primary`). `Sampler01.kt` reads every `DesignTokens` property | same |
| T-11 | AC-26 | unit | Every template source follows the source rules listed under Behavior. Each rule was seen failing on a planted mistake | same |
| T-12 | brief 6.5 | unit | Each preview draws the defaults of its manifest file | same |
| T-13 | AC-4 | screenshot | Each template at 280, 600 and 1200 dp wide, and at 360 dp with 200% font size. The builder opens every image: nothing is cut off or overlapping | `core/render/T/core/render/TemplateScreenshotTest.kt` |
| T-14 | AC-30 | screenshot | Each template with every number token at its smallest value, and at its largest, at 360 dp. No error, nothing cut off | same |
| T-15 | AC-23 | unit | There are 10 sample designs with unique ids: 4, 3 and 3 per template. Each names a template that has a file, and passes `validateRecipe` with no repair. One music card has `blur` 24 and one has `blur` 0 | `data/design/T/data/design/InMemoryDesignRepositoryTest.kt` |
| T-16 | AC-23 | UI | Given `DetailScreen` with a `sampler_01` design and with a `cta_button_01` design, then their slot texts are shown | `feature/detail/impl/T/.../DetailScreenTest.kt` |
| T-17 | AC-23 | manual, phone | Feed lists 10 designs and scrolls. One design of each template opens and reacts to a press | `adb` screenshots |
| T-18 | all | build | `./gradlew check` passes | |

## Decisions to check

1. **`sharedTokens` stays in code, `tokens.json` repeats the ranges.** The brief puts ranges in `tokens.json`. Keeping the code as the rule means no Milestone 0 code changes, and T-6 stops the two from drifting.
2. **The benchmark reads its manifest from the repository.** It adds one constructor parameter to `RunModelBenchmark`. The alternative was a second copy of the manifest in production code.
3. **The `musicCard03` fixture moves to `:core:testing`.** The prompt tests of Milestone 0 keep their pinned texts, and T-4 ties the fixture to the file.
4. **The parsers live in `:data:design`.** The asset format is a storage detail. Render tests read the same files as raw JSON.
5. **Every prompt names every token.** The brief's example prompt for `music_card_03` leaves out surface, opacity, text color, spacing and font. The file's prompt adds them, and brief 6.4 is updated to match.
6. **`{otherToken}` in a phrase.** It lets "a smooth press animation (220ms)" carry the duration, and the springy phrase leave it out, with no special case in code.
7. **Ten sample designs instead of six**, so the manual check after this milestone has 10 prompts, and Feed scrolls, which shows how blur behaves while scrolling.
8. **`Dispatchers.IO` is used directly** in `AssetTemplateRepository`. The brief plans a `:core:common` module for dispatchers. One call does not justify a module yet.

## Needs approval

Nothing new. `kotlinx-serialization-json` is already in the catalog and joins `:data:design`. `motif.android.screenshot` joins `:core:render`.

## Risks

| Risk | What we do |
|---|---|
| A render test reads files of another module by path | The path is found from the project root, the way `GradleRulesTest` does. If the files move, the test fails loudly |
| Text-based source rules can be fooled, or flag good code | Each rule is tried on a planted mistake first. The rules are the ones the export will rely on, so strict is right |
| Robolectric may not apply 200% font size or a 1200 dp width the way a phone does | The builder opens every baseline. Part 6 repeats the large-font check on the phone |
| The new prompts read badly once phrases are filled in | Part 4 compiles them for all 10 samples into one file, where they are read and corrected |
| Moving the fixture touches many test files at once | Step 3 does only that, and all tests run before step 4 |

## Changes to the plan

- **Checked on the emulator, not on the phone (step 7 and T-17).** The vivo was locked and refused the install with `INSTALL_FAILED_ABORTED: User rejected permissions`. The planning session ran the same check on the `Pixel_10_Pro_XL` emulator with Maestro instead: Feed scrolls through the 10 designs, and "Quiet Orchard" (`sampler_01`) and "Sunday Market" (`cta_button_01`) open and are drawn from the asset files. The smoke flow passes there too, 11 of 11 steps. The phone check is part of the final test of the milestone.
- **`:domain:design` tests use `:core:testing`.** No cycle and no broken architecture rule, so nothing was copied.
- **`MusicCard03Preview.kt` changed in step 3**, not step 4, because it used the constant that step 3 deletes. `TemplateFixtures.kt` holds the constant from then on.
- **`:feature:benchmark:impl` gets a test dependency on `:domain:design`.** Its ViewModel test now creates a `RunModelBenchmark` with a `TemplateRepository`.
- **Gradle test inputs.** `:data:design` and `:core:render` name the asset files as inputs of their tests. Without that, Gradle would skip the tests after a change in a JSON file only.
- **T-9 and T-10 are stricter.** The part names, and the tokens a template reads, must equal the tokens of its manifest, not only be part of them. The same holds for slots. So a control can't exist without an effect, or an outline without a part.
- **`t` and `s` may only be used as `t.name` and `s["name"]`.** This also catches passing them to another function, which the export could not handle.
- **`.part(...)` must fill its whole line**, because the export removes the line.
- **The screenshot test draws a second frame.** With `blur` 0, a design was blank in the first frame when another screenshot test had run before it. It happens with `glassSource()` when nothing reads the blur, and not with a plain Compose layer.
- **At the largest values the test picks a readable text color.** White text on the fully opaque white music card would hide a cut-off title.
- **`GlassSurface` keeps its clip.** With one clip, 4 baselines of Feed and the benchmark screen change slightly at the corners (0.03% of the pixels in Feed). `glassBlur` also doesn't clip when there is no backdrop, so the outer clip is needed there.

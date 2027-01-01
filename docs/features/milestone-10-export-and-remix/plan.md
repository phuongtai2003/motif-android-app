# Milestone 10: export, remix and practice, overall plan

Status: Approved

A design becomes Compose code, a remix, a vague prompt or an exercise, and the app icon takes the colors of a theme. This plan holds what the parts share. The parts are in `parts.md`, and each one gets its own plan with steps and test cases just before it is built. The screens are in `design.md`, the tested texts for Gemma in `prompts.md`.

## Criteria

AC-1 to AC-22 in `requirements.md`.

## Approach

**One list of details.** Code turns a recipe into its details, such as "cream background", "slightly rounded corners" or "list". "Vague" shows them as what is left open, and Practice scores a guess against them. So both always agree with the full prompt, because the words come from the same wording.

**The export is written next to the drawing.** Each look of each block gets a short piece of Compose code as people would write it, beside the code that draws it. The exporter puts the colors, shapes and fonts of the design on top, one call for each block in the middle, and only the pieces it needs below. The three templates get their piece the same way.

**The compiler proves the export.** The exported code of sample designs is stored as Kotlin files in the tests. One test compares the exporter's text with the files, the compiler compiles them, and a picture shows each one beside the app's drawing. So a piece that doesn't compile breaks the build.

**A remix is a design like any other.** Gemma names only what should change. Code checks the values, leaves locked ones alone, repairs the colors as Create does, and stores a design with the source `REMIX` and the first version as its parent. So prompt, code, Save, Library and the clean-up after 30 days already work with it.

**Code scores a guess, Gemma helps.** A word list in code reads the guess first. With a Gemma model, Gemma reads it too, and code adds what it found. Code takes a color from Gemma only when its word stands in the guess.

**Practice gets the usual three modules.** `:feature:practice`, `:domain:practice` and `:data:practice`, as the brief planned.

```mermaid
graph LR
    recipe[Recipe] --> details[Details] --> vague[Vague]
    details --> score[Score of a guess]
    words[Word list in code] --> score
    gemma[Gemma] --> score
    recipe --> exporter[Exporter] --> code[Code]
    recipe --> remix[Remix by Gemma] --> checks[Checks and colors] --> new[New design, same parts]
```

What lost:

- **Exporting the app's own source,** as the brief says in 6.6. It works for templates. For blocks it gives long code full of types of the app, with calculated places.
- **Letting Gemma write the code.** It is slow, and nothing proves that it compiles.
- **Remix as one more kind of Shuffle** that only changes the open design. Simpler, but then "calmer" and back again isn't possible, and the brief asks for versions.
- **Only Gemma reads guesses,** as the brief says. Tested: it invents details that nobody wrote, and Practice would need a model.
- **A table for versions.** `parentId` and `source` are already there.

## Signatures

```kotlin
// :core:model
enum class AppIcon { LIME_SODA, BUBBLEGUM, TANGERINE, BLUEBERRY }

// :domain:settings
data class Appearance(/* as today, */ val icon: AppIcon = AppIcon.LIME_SODA)

// :domain:design
enum class DetailKind { TYPE, BACKGROUND, PANELS, MAIN_COLOR, SECOND_COLOR, TEXT_COLOR, FONT, CORNERS, SPACE, BORDER, GLASS, MOTION, PART }
data class PromptDetail(val kind: DetailKind, val text: String, val block: BlockKind? = null)
fun detailsOf(recipe: Recipe, manifest: TemplateManifest, wording: Map<String, TokenWording>): List<PromptDetail>
fun vaguePromptOf(recipe: Recipe, manifest: TemplateManifest, wording: Map<String, TokenWording>, styles: Set<String>): VaguePrompt
interface DesignRepository {
    /* as today, and */
    fun observeVersions(id: DesignId): Flow<List<DesignVersion>>
    suspend fun addRemix(of: DesignId, recipe: Recipe, wish: String): DesignWriteResult
}
data class DesignVersion(val design: Design, val wish: String?)   // null is the first version

// :core:render
data class ComposeCode(val imports: List<String>, val body: String) { val file: String }
fun composeCodeOf(recipe: Recipe): ComposeCode

// :domain:generation
class RemixDesign { suspend operator fun invoke(recipe: Recipe, wish: String, locked: Set<String>): RemixResult }
sealed interface RemixResult {
    data class Remixed(val recipe: Recipe) : RemixResult
    data object NothingChanged : RemixResult
    data class Failed(val reason: FailureReason) : RemixResult
}

// :domain:practice
class CheckGuess { suspend operator fun invoke(guess: String, design: Design): GuessResult }
data class GuessResult(val found: List<PromptDetail>, val missed: List<PromptDetail>)
interface GuessRepository {
    suspend fun add(id: DesignId, result: GuessResult)
    fun observeLast(count: Int): Flow<List<PastGuess>>
    suspend fun guessedDesigns(): Set<DesignId>
}

// :feature:practice:api
@Serializable data object PracticeNavKey : NavKey
```

`guess_attempts` has id, designId, found, total, missedKinds and createdAt. That is version 5 of the database, with an automatic migration. Nothing else changes in the database.

## Behavior

**Code**

- Values are literals: `Color(0xFFFFF4EC)`, `10.dp`, `FontFamily.Serif`. Names say what a thing is: `Title`, `ListItem`, `FilledButton`.
- One column with a greatest width of 360 dp, centered. Top, middle and bottom share the free room as in the app. What doesn't fit scrolls.
- Parts that can be pressed keep their state. Buttons get `onClick = {}`.
- The function is named after the design. A name that is no Kotlin name becomes `MotifDesign`.

**Vague**

- The three other designs come from Shuffle with everything unlocked, in the style that the prompt names. They are drawn once for each opening of the sheet, and differ from each other in their background.

**Remix**

- It starts from what the user sees, also with changes by hand.
- A wish has at most 100 characters. Numbers are clamped as in a recipe, and the space to at least 12 dp, as in our styles.
- When the wish names only a shape or a font, colors in the reply are ignored. Tested: otherwise "rounder corners" brings new colors too.
- One reply of at most 90 tokens. No second try, because the user can tap again.
- It runs as a request of the user, so before Load more and the night.
- The name stays. The row shows the wish.

**Practice**

- Designs come at random from the newest 100 that Feed had and that aren't hidden.
- Scored are type, each color with its role, font, corners, space, border, glass and each kind of block once. Motion isn't, because nobody can see it. Templates have no blocks to score.
- A color counts when a color named in the guess is near it, whatever part the guess gives it to.
- "Often left out" are up to three kinds that were missed in at least half of the last 10 guesses.

**App icon**

- The activity gets the new name `MotifActivity`. `MainActivity` becomes the entry of Lime Soda, so that icons on home screens stay (AC-22). Each other icon is one more entry, switched off at first.
- The pick is stored at once. Android switches the entries when the user leaves the app, and always switches the new one on before the old one off. iPhone switches at once.
- Icons that the phone tints stay as they are, because they have one shape for all colors.

## Decisions

The five in `requirements.md`, and:

1. **Details come from code,** not from the sentences of the prompt, because a sentence holds several.
2. **Tuned for six wishes.** Buttons are only for wishes that worked in the trial. "Calmer" is weak and gets better wording in part 3.
3. **`MainActivity` is renamed,** although `scripts/frame_times.py` and an architecture rule name it. Both change with it.
4. **The rules for templates in 6.5 stay,** but the export no longer depends on them.

The parts change the lines of the brief that say otherwise: 6.6, F9, F16 and the table in section 9.

## Needs approval

- **Version 5 of the database,** with an automatic migration and a test.
- **Three new modules,** for Practice.
- **A fourth place in the bar.**
- **A real Android phone, twice:** about 10 minutes at the end of part 1, because launchers differ, and about 10 minutes at the end of part 5 for AC-13. Both only with the developer's own OK then.
- No new library, no network, no new permission.

## Risks

- **Launchers and the changed icon.** Some may take it off the home screen. Part 1 tries it first. If it happens, the developer decides before the rest is built: keep it with a clear sentence, or only on iPhone.
- **74 looks need a piece of code each.** About the work of writing their sentences plus their pictures. The pieces can come in two pull requests, and "Code" appears only after the second one.
- **The export drifts from the drawing** when a look changes later. The picture beside the app's drawing shows that, but only if someone looks. An architecture test demands a piece for each look.
- **Remix was judged by code and by one look at the sheets,** one run each. AC-12 repeats it with new designs.
- **The word list was written after the first 20 guesses,** so only the 12 later ones count. AC-16 uses 20 new ones.
- **Two parts change Customize and the Prompt panel.** The order in `parts.md` keeps them apart.

## How it is proven

| Criteria | Proof |
|---|---|
| AC-1, AC-4 | Unit tests of the exporter, ViewModel tests |
| AC-2 | Exported files in the tests, compiled in each build, for each look and with texts full of special characters |
| AC-3 | Pictures: exported code beside the app's drawing, looked at once |
| AC-5 to AC-7 | Unit tests, 100 random designs each |
| AC-8 to AC-11, AC-14 | Unit tests with `FakeModelEngine` and saved replies of the real model, database tests, ViewModel tests |
| AC-12, AC-16 | The real model on a computer, once at the end of the part |
| AC-13 | A real Android phone, once |
| AC-15, AC-17 to AC-19 | Unit, database and ViewModel tests |
| AC-20 to AC-22 | The emulator, the iOS simulator and a real Android phone, with the old version installed first |

Pictures of all new states on both platforms, light and dark.

## Checks

The tests of each changed module, `spotlessApply`, `:architecture-tests:test` and `koverVerify`. At the end of each part `./gradlew check` and `verifyRoborazziDebug` once.

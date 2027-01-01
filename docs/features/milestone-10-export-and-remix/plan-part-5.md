# Milestone 10, part 5: practice, plan

Status: Approved

Issue #424. A fourth place in the bar shows a design. You write the prompt that would make it, "Check" says which of its details you named and which you left out, and "Next design" goes on.

## Criteria

AC-15 to AC-19 of `requirements.md`, and AC-13, which a real phone has to show.

## Approach

- **The details of the design are the questions.** For each one, code asks whether the guess names it. What the guess says about other things costs nothing.
- **A list of phrases reads the guess,** without a model and without network. The longest phrase wins, and its words count for nothing else. So "radio button" isn't a button, "white space" isn't white, and "sans-serif" isn't a serif font, without a rule for each.
- **With a model that arranges, it reads the guess too, and only adds.** It copies the words it means, and code drops an answer whose words don't stand in the guess. A failure of any kind leaves the result of the list, without a message.
- **Tried on 1 January 2027** with Gemma 4 E2B on a computer:
  - 24 trial guesses, two of them in Vietnamese, which name 165 details: 149 found with the model (90%, 2 wrong), 138 without it (84%, 1 wrong).
  - AC-16, 20 guesses by someone who hadn't seen the phrases, for 20 other designs, which name 153 details: 134 found with the model (88%, 1 wrong), 118 without it (77%, 0 wrong). A first round of 20 guesses had 7 wrong ones and led to the rule about the next word.
- What lost: a list with regular expressions, which found 85% and is hard to read. The model alone found 55%. The model with the design's details in its prompt invented 48 of them.

## What counts

- **Counted:** the type, each color with its part, corners, space, border, see-through panels, font, and each kind of block once. That makes 12 to 19 details for a screen and 8 to 17 for a component.
- **Not counted,** because nobody can see it: the press animation, "no border", "fully solid panels" and the blur. Also a part whose word is the type, and the component of a template.
- **A color word counts for the color of the design that is nearest to it,** if it is near (Lab distance below 24) or stands in the app's own name for that color. Others with the same name count with it. Some words are a light or dark form of a color: "lilac" counts for a pale violet, "navy" for a dark blue. The word right after the color can limit the parts: "text" means the text color, "background" or "card" the background and panels, "button" or "accent" the two main colors. Any other word allows all of them. The exact name that the app gives a color, such as "dark red", wins over the nearest one.
- A tone word belongs to a color only when nothing but tone or color words stands between them. "Dark" without a color counts for a dark background, "light background" for a light one.
- "Round" counts for every rounded corner, "border" for a hairline or thin one. A thick border needs "thick".

## The phrases

About 500, in Kotlin in `:domain:practice`, English only. A file would need a parser and a check, and nobody but a developer changes them.

| Group | Phrases | Examples |
|---|---|---|
| Colors, dark and light | 75 | cream, olive, navy, pale |
| 11 types | 50 | page, widget, search bar |
| 29 kinds of blocks | 260 | headline, donut, to-do list, big number |
| Font, corners, space, border, glass | 140 | typewriter, rounded, airy, thin line, frosted |

Some phrases allow up to two words in between, such as "thin black border". Plurals count too. No phrase and no tone reaches over punctuation, except hyphens, slashes and apostrophes.

## Signatures

```kotlin
// :domain:design
data class PromptDetail(val kind: DetailKind, val text: String, val block: BlockKind? = null)
fun colorDistance(first: String, second: String): Double // becomes public
DesignRepository.newestNotHidden(count: Int): List<Design>?

// :domain:practice
data class GuessResult(val found: List<PromptDetail>, val missed: List<PromptDetail>)
data class PastGuess(val design: DesignId, val found: Int, val total: Int, val missedKinds: Set<DetailKind>)
data class PastGuesses(val count: Int, val averagePercent: Int, val oftenLeftOut: List<DetailKind>)
data class CheckedGuess(val result: GuessResult, val past: PastGuesses?, val isStored: Boolean)
class CheckGuess { suspend operator fun invoke(guess: String, design: Design): CheckedGuess }
class PickPracticeDesign { suspend operator fun invoke(other: DesignId?, random: Random = Random.Default): Design? }
class FindPracticeDesign { suspend operator fun invoke(id: DesignId): Design? }
interface GuessRepository {
    suspend fun add(guess: PastGuess): GuessWriteResult
    suspend fun last(count: Int): List<PastGuess>?
    suspend fun guessedDesigns(): Set<DesignId>?
}

// :feature:practice
@Serializable data object PracticeNavKey : NavKey
PracticeUiState(design, text, check: RunningCheck?, checked: CheckedGuess?, isLoading)
PracticeIntent: ChangeText, Check, ShowAnotherDesign, ShowPrompt
PracticeEffect: ShowPrompt(id), GuessNotStored
```

Table `guess_attempts`: id, designId, found, total, missedKinds, createdAt. Version 5, automatic migration. No foreign key, so the average outlives the 30 days of a design. The guess itself isn't stored.

## Behavior

Pictures: `/mnt/project-files/milestone-10/part-5/pictures/`.

- **Which design:** a random one of the newest 100 that Feed had, without hidden and guessed ones. Guessed ones come back only when no other is left. Never the same twice in a row, unless it is the only one.
- **"Another design"** skips without counting. It also stops a running check, which covers the seconds in which a model loads.
- **Text:** at most 300 characters, as on Create. "Check" needs at least one letter.
- **With the keyboard** the bar hides and the design shrinks, but stays in sight. In a low window the title hides too.
- **While a model reads,** the text box says "The model reads your words". Without one the result is there at once.
- **Result:** "6 of 15 details found", "You named", "You left out", "Your words". An empty group is left out.
- **"Your last 2 guesses: 48%"** says how many there really are, at most 10, and the average of their percentages, this one included. It comes with the second guess.
- **"Often left out":** up to three kinds that were missed in at least half of these guesses and at least twice, the most missed first. "Parts" counts as missed when more than half of the parts are.
- **"Full prompt"** opens the sheet that exists. It can't be opened before "Check".
- **No designs:** "No designs yet". The first design of Feed replaces it by itself.
- **Saving fails:** the result shows without the average, with "Your guess couldn't be saved".
- **From 600 dp on** two columns. Practice fills the window, and never stands beside another screen.

**Rotation and app kill (AC-19):** the text and its design are in the saved state of the ViewModel, the first use of it in Motif. "Check" and "Another design" clear both there, so a guess never counts twice. An app kill while a model reads loses the guess.

## Steps

**Pull request 1, `milestone-10/5a-practice-score`,** hidden

- [x] 1. `PromptDetail.block`, `colorDistance`, `newestNotHidden`. `domain/design/.../prompt/PromptDetail.kt`, `rule/ColorDistance.kt`, `repository/DesignRepository.kt`, `DesignDao.kt`, `RoomDesignRepository.kt`, both fakes
- [x] 2. Table and migration (AC-18). `core/database`: `GuessAttemptEntity`, `GuessDao`, `MotifDatabase` 5, schema 5, `OldSchemas.kt`, `MigrationTest`, both `DatabaseModule`
- [x] 3. Phrases, colors and score (AC-15). `:domain:practice`: `words/GuessPhrases.kt`, `words/GuessReader.kt`, `words/NamedColors.kt`, `rule/ScoredDesign.kt`, `rule/PastGuessesRule.kt`, `model/`
- [x] 4. Reading with a model (AC-16). `reading/GuessPrompt.kt`, `reading/GuessReply.kt`, `usecase/CheckGuess.kt`, `usecase/PickPracticeDesign.kt` (AC-17), `di/`
- [x] 5. `:data:practice` with `RoomGuessRepository`, `FakeGuessRepository`, `settings.gradle.kts`, `SharedModules.kt`, `project-overview.md`
- [x] 6. AC-16: a worker that hasn't seen the phrases writes 20 new guesses and marks their details, the real code reads them with and without the real model

**Pull request 2, `milestone-10/5b-practice-screen`,** closes #424

- [x] 7. `:feature:practice:api` and `impl`: contract, ViewModel, screen, result, previews, texts (AC-15 to AC-19)
- [x] 8. The fourth place. `AppDestination`, `NavigationPlace`, `MotifScreens`, `NavKeys.ios.kt`, both graph tests, ABI dump
- [x] 9. Android pictures, iOS twins
- [x] 10. Brief (F9, screens, table), parts and plan ticked
- [x] 11. 10 minutes on a real Android phone for AC-13 and a look at Practice, asked for then: three remixes took 2.1, 3.1 and 2.6 seconds

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-15 | Unit | Guesses with "radio button", "white space", "sans-serif", "outline button", "thin black border", plurals, other case: the exact meanings | `GuessReaderTest` |
| T-2 | AC-15 | Unit | Colors: near, far, same name, two alike, dark against light: which parts count | `NamedColorsTest` |
| T-3 | AC-15 | Unit | A screen, a template, a single button, solid and see-through panels: what is counted | `ScoredDesignTest` |
| T-4 | AC-15 | Unit | No model, a failed one and a reply of nonsense give the result of the phrases | `CheckGuessTest` |
| T-5 | AC-16 | Unit | Replies with words that aren't in the guess, invented fonts, missing lines: only what the guess says is added | `GuessReplyTest` |
| T-6 | AC-16 | Real model | 20 new guesses: 80% and at most 5 wrong with it, 65% without | Script, report in the pull request |
| T-7 | AC-17 | Unit | Guessed, hidden and current designs, all guessed, only one, none | `PickPracticeDesignTest` |
| T-8 | AC-17 | Data | `newestNotHidden` leaves out hidden designs and those Feed never had | `RoomDesignRepositoryTest` |
| T-9 | AC-18 | Unit | 1, 2, 10 and 12 guesses: average and the kinds left out | `PastGuessesRuleTest` |
| T-10 | AC-18 | Data | Stored and read back in order, a failing database, no guess text in the table | `RoomGuessRepositoryTest` |
| T-11 | AC-18 | Migration | Version 4 with designs becomes 5 and keeps them | `MigrationTest` |
| T-12 | AC-15, 18 | ViewModel | Check, result, next. "Another design" during a check. A failed save. The first design arrives | `PracticeViewModelTest` |
| T-13 | AC-19 | ViewModel, UI | Recreated from saved state: same design and text. After "Check": no text | `PracticeViewModelTest`, `PracticeScreenTest` |
| T-14 | All | Pictures | Guess, reading, result, nothing, everything, empty, component, dark, 200%, wide, low with keyboard. Bar and rail with four places | `PracticeScreenshotTest` |
| T-15 | All | Graph | Practice is built on both platforms and opens the sheet | `MotifGraphTest`, `IosGraphTest` |

By hand on the emulator and the iOS simulator, once: two guesses, the sheet, rotation with text, an app kill on Android.

## Decisions

1. **Nothing is subtracted for a wrong statement.** Otherwise long guesses lose, although the full prompt is long.
2. **The blur and the animation don't count,** although "What it leaves open" lists them. You can't see them in a design that stands still.
3. **The app says "the model",** not "Gemma" as in `design.md`, because only `models.json` names a model.
4. **Other languages only count with the model.** The phrases are English, like the app.
5. **No list of past guesses.** Only the average and what is often left out, as AC-18 says.

## Approved with the plan

- **AC-19 on iPhone:** the text survives rotation and leaving the app. When iOS ends the app, it starts fresh with an empty text, as Create and the rest of the app do today, because Compose keeps its saved state only in memory there.
- Three new modules and version 5 of the database, as in `plan.md`.

## Risks

- **Saved state in a ViewModel is new here.** Step 7 starts with it. If Koin or Navigation don't pass it on, the screen keeps the text with `rememberSaveable`.
- **"Practice" fills its place in the bar at 200% font size.** A picture shows it.
- **Issues 422 and 423 change Customize and the Prompt sheet.** `main` is merged in before each final check.

## Checks

For each pull request: review (stored data, and a model that reads typed text), testing, security testing, then the approver.

- [x] Review: 4 problems in reading a guess, fixed (1 January 2027, 326cb0b)
- [x] Security testing of pull request 1: ready (1 January 2027, fed998e)
- [x] Testing of pull request 1: ready on Android and iOS (1 January 2027, 3b0e725)
- [x] Approver of pull request 1: approved (1 January 2027, 3b0e725)
- [x] Review of pull request 2: two problems, fixed (1 January 2027, 27b534f)
- [x] Security testing of pull request 2: ready (1 January 2027, ee3a3fc)
- [x] Testing of pull request 2: ready on Android and iOS, and tried by hand with the real model on the emulator and the iOS simulator (1 January 2027, ee3a3fc). That led to four small changes, tested in 2bd6dee

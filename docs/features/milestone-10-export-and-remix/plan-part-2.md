# Milestone 10, part 2: a vague prompt beside the full one, plan

Status: Approved

Issue #421. The Prompt panel gets the buttons "Full" and "Vague". "Vague" shows a short prompt, three other designs that fit it just as well, and the details it leaves open.

## Criteria

AC-5 to AC-7 of `requirements.md`.

## Approach

- **A detail is one marked phrase of the full prompt or one kind of part.** Its words come from the phrase in `tokens.json` without the article and the value, so "a hairline border (1px) in the text color" becomes "hairline border". No second list of words that could say something else than the prompt.
- **The three other designs come from Shuffle with everything unlocked, but with the style that the prompt names.** Shuffle runs until three differ from the design and from each other, at most 100 times. Tried on all 311 designs in all 7 styles, 10,885 draws: three were always found, after 22 tries at the latest, in under 1 ms on a computer.
- **Both ViewModels hold the picked view,** so that the sheet and Customize draw the same panel from their state.
- What lost: a field `detail` beside each phrase in `tokens.json`. It allows nicer words, but the two texts can drift apart.

## Signatures

```kotlin
// :domain:design, new folder prompt/
enum class DetailKind { TYPE, BACKGROUND, PANELS, MAIN_COLOR, SECOND_COLOR, TEXT_COLOR, CORNERS, SPACE, BORDER, GLASS, FONT, MOTION, PART }
data class PromptDetail(val kind: DetailKind, val text: String)
fun detailsOf(recipe: Recipe, manifest: TemplateManifest, wording: Map<String, TokenWording>): List<PromptDetail>
data class VaguePrompt(val text: String, val leftOpen: List<PromptDetail>)
fun vaguePromptOf(recipe: Recipe, manifest: TemplateManifest, wording: Map<String, TokenWording>, styles: Set<String>): VaguePrompt

// :domain:design, usecase/
class FindOtherDesigns(templateRepository: TemplateRepository) {
    suspend operator fun invoke(recipe: Recipe, random: Random = Random.Default): List<Recipe>
}

// :feature:detail:impl
enum class PromptView { FULL, VAGUE }
PromptUiState(..., vague: VaguePrompt?, otherDesigns: List<Recipe>, view: PromptView = FULL)
DetailUiState(..., vague: VaguePrompt?, otherDesigns: List<Recipe>, promptView: PromptView = FULL)
PromptIntent.SelectView(view), DetailIntent.SelectPromptView(view)
```

`TemplateManifest.vaguePrompt` goes, with its line in the three template files: nothing reads it, and its texts name more than AC-5 allows.

`PromptDetail.block` of `plan.md` comes with part 5, which is the first to need it.

## The words

**The vague prompt:** "Design a nice {style} {type} called “{name}”." Without a style in the tags, the word is left out. The type is its name in lower case, such as "screen" or "date picker", and "navigation bar" for a navigation.

**The details,** sorted by kind:

| Kind | Words | Example |
|---|---|---|
| TYPE | the type as above | screen |
| BACKGROUND | {color} background | cream background |
| PANELS | {color} panels | white panels |
| MAIN_COLOR, SECOND_COLOR | {color} main color, {color} second color | red main color |
| TEXT_COLOR | {color} text | dark brown text |
| CORNERS, SPACE, BORDER | the phrase | sharp corners, tight padding, no border |
| GLASS | the phrase of the opacity and "panels", and the phrase of the blur | mostly see-through panels, strong background blur |
| FONT, MOTION | the phrase | clean sans-serif font, springy press animation |
| PART | one for each kind of block, below | heading |

Only what the full prompt says is a detail: no panels in the design, no "white panels". Templates say "surface" instead of "panels", and their only part is the component, such as "music player card".

| Block | Words | Block | Words | Block | Words |
|---|---|---|---|---|---|
| HEADING | heading | TAGS | tags | FIELD | text field |
| TEXT | text | CHAT | chat | SWITCH | switch |
| CAPTION | caption | BARS | bar chart | SLIDER | slider |
| BIG_VALUE | big number | CURVE | line chart | STEPPER | stepper |
| TWO_SIDES | two sides | RING | ring | KEYS | keypad |
| LINES | centered lines | PROGRESS | progress bar | CHOICE | choices |
| PICTURE | picture | PLAYER | player | CALENDAR | calendar |
| LIST | list | STARS | star rating | NAVIGATION | navigation bar |
| CHECKLIST | checklist | BUTTON | button | LOADER | loader |
| TABLE | table | SECOND_BUTTON | second button | | |

**Left open** is every detail whose words aren't the type: a vague prompt for a "button" doesn't leave "button" open.

## Behavior

- **The panel:** heading "Prompt" with "Copy", below it the two buttons, then the text. Same in the sheet and in Customize. "Full" keeps the button with the menu, "Vague" has a plain "Copy" that copies only the short prompt.
- **Below the vague prompt** "These fit it just as well:" with the three designs side by side, each as a whole page, without touch. They are one element for the screen reader: "Three designs with the same texts and other colors". Without other designs, both are left out.
- **A second panel** "What it leaves open" with one group of chips each for colors, shape, font and motion, and parts. Colors as the marked words, parts in `surfaceContainerHighest`. Chips can't be pressed.
- **It always opens with "Full".** The view survives rotation, not an app kill, like the other state of Customize.
- **The sheet** draws the three designs once.
- **In Customize** the vague prompt and its list follow each change. The three designs change only after Shuffle, and both come in one update. A marked word stays marked while "Vague" is shown.
- **Different** means: the backgrounds are at least 12 apart (the distance of `looksAlmostLike`), and font, corners or looks aren't equal.

## Steps

One pull request, branch `milestone-10/2-vague-beside-full`. Check: the tests of the changed module.

- [x] 1. Details and vague prompt (AC-5, AC-7). `domain/design/.../prompt/PromptDetail.kt`, `prompt/DetailWords.kt`, `prompt/VaguePrompt.kt` (new), `rule/PromptCompiler.kt` (`tokenPhrase` becomes `internal`)
- [x] 2. Three other designs (AC-6). `usecase/FindOtherDesigns.kt` (new), `di/DesignDomainModule.kt`
- [x] 3. `vaguePrompt` goes. `model/TemplateManifest.kt`, `blocks/ArrangementManifest.kt`, `data/design/.../mapper/TemplateJson.kt`, `data/design/assets/templates/*.json`, the fixtures and previews that set it, F10 in `docs/motif.md`
- [x] 4. State. `prompt/PromptContract.kt`, `PromptViewModel.kt` (reads the design once), `DetailContract.kt`, `DetailViewModel.kt`, `di/DetailFeatureModule.kt`
- [x] 5. The panel. `component/prompt/PromptPanel.kt`, `CopyButton.kt`, `VaguePrompt.kt`, `LeftOpenPanel.kt` (new), `PromptScreen.kt`, `DetailScreen.kt`, `strings.xml`, `PromptPreview.kt` with a second preview for "Vague"
- [ ] 6. Android pictures, iOS twins, `spotlessApply`, `:architecture-tests:test`, `koverVerify`. Open: record the iOS pictures on a Mac, until then the architecture rule for iOS pictures fails

## Test cases

| ID | Covers | Level | Given, when, then | File |
|---|---|---|---|---|
| T-1 | AC-5 | Unit | A screen with theme, style and tone, a navigation, and a design without a style: the exact text | `VaguePromptTest` |
| T-2 | AC-7 | Unit | A screen with see-through panels, a template, and a single button: the exact list, in order | `PromptDetailTest` |
| T-3 | AC-7 | Unit | 100 random designs with the real files: one detail for each marked token of the full prompt and for each kind of part, none twice, none that is the type | `VaguePromptOfDesignsTest` in `:data:design` |
| T-4 | AC-6 | Unit | The same 100: three designs, same template, texts, parts, name and style, backgrounds and font, corners or looks differ in each pair | as T-3 |
| T-5 | AC-5 to 7 | ViewModel | The sheet opens with "Full". Vague, Full, Vague and the switch for screen sizes keep the same three designs | `PromptViewModelTest` |
| T-6 | AC-6, AC-7 | ViewModel | Customize: a changed color changes the list and keeps the three designs. Shuffle brings a new text, list and three new designs | `DetailViewModelTest` |
| T-7 | AC-5 | UI | "Vague" sends its intent. "Copy" there copies the short prompt and has no menu. The designs and chips have no click | `PromptScreenTest` |
| T-8 | AC-5 to 7 | Pictures | Sheet with "Vague": light, dark, 200% font size, a button. Customize with "Vague": phone, wide. Android and iOS | `PromptScreenshotTest`, `DetailScreenScreenshotTest` |

By hand on the emulator, once: open the sheet, "Vague", copy, back to "Full", the same in Customize with Shuffle.

## Decisions

1. **The buttons stand inside the panel,** not above it as in `design.md`. Above it, they end up right below "Phone, Foldable, Tablet" in Customize and look like one more row of sizes.
2. **The three designs keep the style,** other than "everything unlocked" in `plan.md`. The prompt says "playful", so a retro design doesn't fit it.
3. **"Red main color" instead of "red buttons",** because many designs use it for a chart, stars or a heading.
4. **The name stands in quotes,** as in the full prompt. Names such as "What now?" would end the sentence otherwise.
5. **"Fully solid panels" and "no background blur" are listed,** because the full prompt says them. Practice shouldn't score them, since nobody would write them. Part 5 decides.
6. **The looks and texts of a part aren't details of their own.** "Heading" stands for all that the prompt says about the heading.

## Needs approval

Nothing beyond the decisions. No library, no stored data, no network.

## Risks

- **Issue 422 (Remix) changes Customize too.** Whoever merges second records the pictures of Customize again and checks that a new version brings three fitting designs.
- **Most pictures of Customize change** on both platforms, because the panel gets a row of buttons. iOS pictures need the developer's Mac.

## Checks

Review and security testing are left out: no stored data, no network, no shared code beyond one function that becomes `internal`.

- [ ] Testing

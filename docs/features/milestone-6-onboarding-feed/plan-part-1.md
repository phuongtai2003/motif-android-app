# Milestone 6, part 1: palettes, texts and words plan

Status: Approved by the developer and built on 29 December 2026

Part 1 of `parts.md`, in four stacked pull requests, 1a to 1d. It completes AC-39, AC-40 and AC-43 of `requirements.md`.

After this part Shuffle in Detail also uses 14 new palettes. The app also holds 372 short texts for new designs and the 114 words of their names, which no screen shows yet. **You read them in 1c, and 1c is not merged before that.**

Written on 29 December 2026 against `project/layer-folders-6-shared` at `ae97b09d`, which is merged before this part starts. Kotlin code follows `preferences.md`, `conventions.md` and `clean-code.md` in `.claude/rules/`.

## Approach

- **One new file, `theme-texts.json`,** beside `presets.json`. It holds the texts and the words, because both belong to the same 12 themes. A theme then has everything it needs in one place.
- **A theme lists its sets by template.** The music player card needs no rule of its own: only the theme "music" has sets for it, so its theme is always "music" (AC-18). A new template of Milestone 9 works the same way with sets in one theme.
- **The rules of AC-39 are checked in a test, with the validator of the app.** The file is compiled into the app, so it can't change after the build. A check at the start of the app would find nothing new, and could only crash it.
- **The sheets come from a test in `:core:render`** that reads the JSON file from its folder, as the tests there already read the template manifests. So no module gets a new dependency. The probe below shows that it works.

## Criteria

- **AC-39** Given the file of theme texts, then each of the 12 themes has 6 sets for the sample card and 6 for the buttons, and the music player card has 6 sets of its own. A test shows that each set has exactly the slots of its template, that no text is empty, has a line break or is longer than the slot allows, and that no set is there twice. A second test keeps `docs/theme-texts.md` equal to that file, with one numbered row for each set.
- **AC-40** Given `presets.json`, then each of the 7 tones has 3 palettes, no two are the same, and the text of each has a contrast of at least 4.5 to 1 with every style.
- **AC-43** Given the theme texts, when the developer reads them in the pull request, then 13 sheets show every set drawn on its template: one sheet for each theme with its 6 sets on the sample card and on the buttons, and one for the 6 sets of the music player card. Each set is drawn in the sans font and in the mono font, which is the widest, and has the name of its row in `docs/theme-texts.md`, such as "travel 3". The sheets are drawn only on request, are not in the repository, not in the app and not among the pictures that `verifyRoborazziDebug` compares.

## What the probe showed

It ran on 29 December 2026 in a copy of the branch outside the repository, with two workers and without a simulator or an emulator. The copy is deleted. It had the 14 palettes, a file of texts in the planned shape with the four examples of `design.md` and two sets of the longest length, and the sheet test.

| Question | Answer |
|---|---|
| Can a test in `:core:render` draw the sheets? | Yes. 13 files in 9 seconds. A theme is 2144 x 3634 px and about 550 KB, the music player card 1176 x 3634 px and 860 KB. The blur is in the picture |
| Do the longest texts fit? | Yes, in both fonts. Every button text stays on one line, a title takes up to two and a body up to three. Nothing is cut |
| What happens without the variable? | The test is skipped: 52 tests, 1 skipped, none failed |
| Does Gradle see the variable? | Only with `--rerun`. Without it Gradle says `UP-TO-DATE` and draws nothing. The configuration cache does not keep an old value, in either direction |
| `verifyRoborazziDebug` and `recordRoborazziDebug`? | Verify passes. A record with the variable set changed none of the 18 pictures of `:core:render` |
| `PictureRulesTest` and the other rules? | All 181 tests of `:architecture-tests` pass, with the sheets in the evidence folder |
| What do the palettes break? | One test of the 81 in `:data:design`: "neon has the colors of the brief". `ShuffleOfSamplesTest`, with 1,000 shuffles, passes |

A script also repeated the numbers of `design.md`: the lowest contrast of all 21 palettes is right, all 21 differ, and the 114 words have no word twice and none over 8 letters. `./gradlew check`, iOS and the whole project were not run.

## Architecture

```mermaid
flowchart LR
    Json["data/design/assets/theme-texts.json (new)"]
    Presets["presets.json: 21 palettes (change)"]
    Gen["generateAssetConstants: THEME_TEXTS_JSON (change)"]
    Reader[":data:design parseThemeTexts (new)"]
    Types[":domain:design ThemeTexts, TextTheme (new)"]
    Doc["docs/theme-texts.md (new)"]
    Sheets[":core:render ThemeTextSheetsTest (new)"]
    Png["evidence/theme-texts/*.png, ignored by git"]
    Part2["part 2: TemplateRepository.themeTexts()"]

    Json --> Gen --> Reader --> Types
    Presets --> Gen
    Reader -- "ThemeTextsDocumentTest" --> Doc
    Json -- "read as a file" --> Sheets --> Png
    Reader -.-> Part2
```

## Data and API

```json
{
  "toneWords": { "warm": ["Amber", "Ember", "..."], "cool": ["..."] },
  "themes": {
    "music": {
      "words": ["Chorus", "Rhythm", "..."],
      "sets": {
        "sampler_01": [{ "title": "...", "body": "...", "action": "..." }],
        "cta_button_01": [{ "label": "...", "secondary": "..." }],
        "music_card_03": [{ "title": "Midnight Player", "subtitle": "Low Tide Radio" }]
      }
    },
    "travel": { "words": ["..."], "sets": { "sampler_01": ["..."], "cta_button_01": ["..."] } }
  }
}
```

Each set is one line in the file, so a changed text is one changed line.

```kotlin
// domain/design/.../model/ThemeTexts.kt
data class ThemeTexts(val toneWords: Map<String, List<String>>, val themes: List<TextTheme>)
data class TextTheme(val name: String, val words: List<String>, val sets: Map<String, List<Map<String, String>>>)

// data/design/.../mapper/ThemeTextsJson.kt
internal fun parseThemeTexts(json: String): ThemeTexts
```

- **A set is a `Map<String, String>`,** the type of `Recipe.slots`. So part 2 puts it into a recipe as it is.
- **`init` refuses only what would break a random pick:** no tone, no theme, a blank name, or an empty list of words or sets.
- **How it fits part 2:** a theme can be picked for a template when its `sets` have that template (AC-16, AC-18). The name is a word of `toneWords[tone]` and a word of the theme (AC-41). AC-17 and AC-19 need nothing from this file.
- **The way in for the rest of the app is `TemplateRepository`,** which already gives the presets. Part 2 adds `themeTexts()` to it, to `AssetTemplateRepository` and to `FakeTemplateRepository`. Part 1 doesn't, because nothing would call it.

## Behavior

**Where each rule is checked:**

| Rule | Where | Why |
|---|---|---|
| The shape of the JSON, no empty list | When the file is read | The code relies on it, as with `presets.json` |
| Exactly the slots, not empty, no line break, not too long | Test | It needs the manifests. The test gives each set to `validateRecipe` and expects no repair, so the rule is the one of the app |
| 12 themes, 6 sets each, no set twice, the words | Test | It is about the content. The code works with any number |

**`docs/theme-texts.md`** works as `docs/sample-prompts.md`. The test makes the text from the file and compares it. When it differs, the test writes `data/design/build/theme-texts.md` and names the `cp` command. The file has:

1. A short intro: what it is, and that nobody edits it by hand.
2. One heading for each theme in the order of the file, with the table of `design.md`: number, Title, Body, Action, Label, Secondary. Row 3 of "travel" is "travel 3".
3. The heading "music player card", with number, Title and Subtitle.
4. The two tables of words.

**The sheets** have the names of these headings, with a hyphen for a space: `travel.png`, `music-player-card.png`. The columns say "sans" and "mono". Sans has a `space` of 20 and mono of 24. The rest is the default of the template. A template that only one theme has gets a sheet and a heading of its own.

```
MOTIF_THEME_SHEETS="$PWD/docs/features/milestone-6-onboarding-feed/evidence/theme-texts" \
  ./gradlew :core:render:testAndroidHostTest --tests "*ThemeTextSheetsTest*" --rerun
```

The path has to be absolute. Without the variable the test is skipped by an assumption, so `./gradlew test` and `check` report one skipped test from now on.

**How the texts are written.** The builder writes them theme by theme, in the voice of `design.md`: a small, concrete moment from daily life, told with a wink, in short sentences. It never praises itself, has no exclamation mark, no brand and no name of a person. The second button is the lazy way out. On top of that:

- American English, as the rest of the app: "highway" and not "motorway", "color" and not "colour" (decided by the developer on 29 December 2026).
- Limits: title 24, body 64, action 16, label 20, secondary 20, subtitle 32 characters.
- Card and buttons never show together, so each has to make sense alone.
- Six different moments in a theme. No title, label or opening of a body is used twice in the whole file.
- At most one question as a title in each theme. No word in a title over 16 letters.
- No currency sign, and nothing about body weight, illness, politics or religion.
- The four examples of `design.md` are rows 1 and 2 of "travel" and of "money". The sets of the music player card are its default, the four of the sample designs, and one new one.
- The builder then looks at each sheet once and rewrites what reads badly or breaks oddly.

**How you read them.** The pull request 1c says where the sheets are, how to draw them again, and names the rows that the builder is least sure about. The document is new in that pull request, so you can write a remark at any row. One comment with a list such as "travel 3: too cute" is as good. The builder changes the file, copies the document and draws the sheets again. Your OK in the pull request ends the stop.

**What the palettes change.** In each tone the palette of today stays first, because the sample card of part 4 shows the first one. `docs/sample-prompts.md`, all pictures, the flows and the tests of Shuffle with a seed stay as they are: they use fixed designs, or small presets of their own.

## Steps

One builder for each pull request, one at a time, in one worktree `.claude/worktrees/m6-part-1`. Only 1a targets `main`. `...` stands for the package folder of the module under `src/commonMain/kotlin`.

Rules for the builder:

- One Gradle command at a time. No comments in code. No attribution lines in commits and pull requests.
- Each pull request ends with `./gradlew spotlessApply`, a look at what it changed, and the check of its last step.
- A step that does not work as written: stop and report with the output.

### Pull request 1a: `milestone-6/1a-palettes`

About 60 changed lines, without the documents of the milestone.

- [x] 1. The documents of the milestone as the first commit.
      Files: `docs/features/milestone-6-onboarding-feed/requirements.md`, `design.md`, `parts.md`, `plan-part-1.md`
- [x] 2. The 14 palettes of the table in `design.md`, "The palettes", in the order of the table (AC-40). A script outside the repository compares the file with that table once. In `PresetsFileTest`, "neon" compares its first palette, and T-1 is new.
      Files: `data/design/assets/presets.json`, `data/design/src/commonTest/.../PresetsFileTest.kt` (change)
      Check: `./gradlew :data:design:testAndroidHostTest`
- [x] 3. Section 6.8 of the brief: the new list of tones, and "Each tone has 3 palettes since Milestone 6" in place of the line that asks for 3 to 5.
      Files: `docs/motif.md`
      Check: `./gradlew :data:design:check`

### Pull request 1b: `milestone-6/1b-theme-texts`

About 350 changed lines. After it the file holds the words of the tones, and the theme "music" with its words and the 6 sets of the music player card.

- [x] 4. The types, the file, its constant and its reader. The helpers of `TemplateJson.kt` are used again. `list` there becomes `internal` if the reader needs it.
      Files: `domain/design/.../model/ThemeTexts.kt` (new), `data/design/.../mapper/ThemeTextsJson.kt` (new), `data/design/assets/theme-texts.json` (new), `data/design/build.gradle.kts`, `TemplateJson.kt` (change)
      Check: `./gradlew :data:design:testAndroidHostTest`
- [x] 5. The rules for each set (AC-39). Test T-2.
      Files: `data/design/src/commonTest/.../ThemeTextsFileTest.kt` (new)
      Check: `./gradlew :data:design:testAndroidHostTest --rerun`
- [x] 6. The test that draws the sheets (AC-43), from the setup that the probe tried: Robolectric with a window of 1080 x 1960 dp at xhdpi, one `setContent`, one sheet after the other, a second frame for the blur, `captureToImage`, and a PNG written by the test. It draws one sheet so far, the music player card. Test T-5.
      Files: `core/render/src/androidHostTest/.../ThemeTextSheetsTest.kt` (new)
      Check: the command under "Behavior", then `./gradlew :core:render:verifyRoborazziDebug` without the variable.
- [x] 7. The command of the sheets in the table of commands, and the place of the new file.
      Files: `.claude/rules/conventions.md`, `docs/motif.md` (6.1), `docs/project-overview.md` ("Modules", "Where to find things")
      Check: `./gradlew :domain:design:check :data:design:check :core:render:check :architecture-tests:test`

### Pull request 1c: `milestone-6/1c-texts-to-read`

**The one to read.** About 480 changed lines: 200 of texts and words, 180 of the document that comes from them, 100 of tests. No production code.

- [x] 8. The other 11 themes with their words, and all 144 sets for the sample card and the buttons (AC-39). Tests T-3 and T-4.
      Files: `data/design/assets/theme-texts.json`, `ThemeTextsFileTest.kt` (change)
      Check: `./gradlew :data:design:testAndroidHostTest`
- [x] 9. The document and the test that compares it (AC-39). The document becomes an input of the tests in the build file, as `docs/sample-prompts.md` is. Test T-6.
      Files: `data/design/src/androidHostTest/.../ThemeTextsDocumentTest.kt` (new), `docs/theme-texts.md` (new), `data/design/build.gradle.kts`, `.claude/rules/conventions.md` (change)
      Check: `./gradlew :data:design:testAndroidHostTest --rerun`
- [x] 10. The 13 sheets are drawn, and the builder looks at each once (AC-43). They are put into the evidence folder of the main checkout, where you find them.
      Files: `docs/features/milestone-6-onboarding-feed/evidence/theme-texts/` (not in git)
      Check: the command under "Behavior" with the path of the main checkout, then `./gradlew :data:design:check :architecture-tests:test`
- [x] 11. **Stop: you read the texts and the words.** Remarks are built in, the document and the sheets are made again, and your OK is noted in "Changes to the plan". Only then is 1c merged.

### Pull request 1d: `milestone-6/1d-part-1-reports`

- [x] 12. Every check from scratch, on the last commit: `./gradlew check --rerun-tasks`, `verifyRoborazziDebug`, `verifyRoborazziIosSimulatorArm64`, the Python tests, and every flow once on both platforms. This is the `testing` phase.
      Files: `evidence/part-1/`, `test-report-part-1.md`, `security-report-part-1.md`
- [x] 13. The number of tests in `docs/project-overview.md`, the status of part 1 in `parts.md`, and the ticks of this plan.

1d can wait for your OK while part 2 is built on 1c. A changed text changes no code.

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-40 | unit | Given `presets.json`, then each of the 7 tones has 3 palettes, and all 21 differ. The test of today, "the text of every palette can be read with every style", covers the contrast and does not change | `PresetsFileTest` |
| T-2 | AC-39 | unit | Given each set of the file, then its keys are the slots of its template, and `validateRecipe` repairs nothing. And no template has the same set twice, also not in two themes | `ThemeTextsFileTest` |
| T-3 | AC-39 | unit | Given the file, then it has the 12 themes of the brief in their order, each with 6 sets for `sampler_01` and 6 for `cta_button_01`, and only "music" also has 6 for `music_card_03` | `ThemeTextsFileTest` |
| T-4 | AC-41, early | unit | Given the words, then each tone of `presets.json` and each theme has 6, none has more than 8 letters, and no word is there twice | `ThemeTextsFileTest` |
| T-5 | AC-43 | run on request | Given the variable, then 13 sheets are in its folder, with each set in sans and in mono and with the name of its row. Given no variable, then the test is skipped, no file is written, and `verifyRoborazziDebug` passes | `ThemeTextSheetsTest` |
| T-6 | AC-39 | unit | Given the file, then `docs/theme-texts.md` is equal to what the test makes of it, with one numbered row for each set | `ThemeTextsDocumentTest` |

T-1 to T-4 also run on the iOS simulator. No new picture, no new flow and no measurement, because no screen changes.

## Decisions to check

1. **One file for texts and words,** with the shape above. The other way is two files, `theme-texts.json` and `names.json`. Then a theme is listed in two places.
2. **The rules are checked by a test and not when the app reads the file.** A text that is too long can't get past `./gradlew check`.
3. **The way in is `TemplateRepository`, and it opens in part 2.** Until then only tests call the reader.
4. **The document is new in 1c, with its test.** In 1b most of the document would be empty, and you would see only a part of the rows as new.
5. **Palettes that you saw drawn are not drawn again in the app.** You decided on them on 29 December. Shuffle in Detail shows them.
6. **The sheet of the music player card is `music-player-card.png`,** after its heading and the name in the manifest.
7. **The skipped test is shown as skipped.** The benchmark of the engine passes and only prints that it did nothing. Skipped is more honest, but reports can no longer say "none was skipped".
8. **T-4 belongs to AC-41 of part 2.** It is here because you may change a word while you read. Then a word that is too long shows at once.
9. **The refusals of `init` and of the reader have no test of their own.** The testing budget asks for the criteria only, and the real file is read in T-2.
10. **`domain/design/model/` gets one file, not two.** It then has 11 of 12.

## Needs approval

- **Build file of `:data:design`:** one more generated constant and one more input for its tests. Nothing else in the build changes.
- **The document rules:** `.claude/rules/conventions.md` gets one command and one line about `docs/theme-texts.md`.
- No new library, no change of the database, no new module and no use of the vivo.

## Risks

**The fact that makes this part safe:** no production code reads the new texts, and the palettes only add choices to Shuffle. `ShuffleOfSamplesTest` passed with all 21 palettes in the probe, and it runs again in step 2.

| Risk | What we do |
|---|---|
| 372 texts by one writer start to sound the same | The rules above, and the builder's own look at the sheets. You are the real check |
| Many remarks, so 1c stays open for long | Part 2 goes on above it. Only `theme-texts.json` and the document change, so a rebase is easy |
| Someone draws the sheets without `--rerun` and gets nothing | The command in `conventions.md` has it, with the reason |
| The document and the sheets number the rows apart, because two tests read the file | Both take the order of the file. In step 10 the builder compares one row of each sheet with the document |
| A line breaks elsewhere on iOS, because its fonts differ | Not covered, as `design.md` says. The longest texts had room to spare on the buttons, but the longest title and subtitle of the music player card are tight in mono |
| The branch of the layer folders changes before its merge | The builder checks the paths of step 2 and 4 on `main` first |

## Changes to the plan

- **1a is a little longer than planned:** 81 lines added and 17 removed without the documents of the milestone, not about 60 in all. Each palette has its own line, in `presets.json` and again in section 6.8 of the brief.
- **1b also changes `TemplateFiles.kt` of `:core:render`:** `projectRoot` there is `internal` now, so that the test of the sheets finds the JSON file without a second copy of that code.
- **The sheets of 1b have slightly other sizes than those of the probe:** 1168 x 3688 px for the music player card and 2144 x 3688 px for a theme, because the test was written anew.
- **1c, after the look at the 13 sheets:** 7 rows were rewritten because a title or a body left one short word alone on its last line in mono: music 3 and 4, travel 3, fitness 4, games 1, space 2 and planning 1. The document and the sheets were made again.
- **The sheets in the main checkout are drawn from the worktree,** because the test and the texts are not on `main` yet.
- **The developer's OK of step 11:** given on 29 December 2026 for all texts and words as they are in 1c, without a remark.
- **1d targets `main`,** because 1a to 1c were merged before it was opened.
- **`save.yaml` and `collections.yaml` ran on `Motif_No_Model`,** not on `Pixel_10_Pro_XL` as `flows.md` says. The second one held two saved designs from before, and both flows need a device with none.

# Milestone 1, part 3: prompt compiler plan

Status: Approved

Approved through the developer's instruction of 23 December 2026: "recheck the plan, update if necessary and build with opus 5.6". The decisions below were not reviewed one by one. They are listed again in the pull request.

Part 3 of `parts.md`. It completes AC-12, AC-27 and AC-31. No screen changes in this part.

## Approach

- The compiler is one pure function in `:domain:design`. It takes a recipe, its manifest and the wording of `tokens.json`, and returns the prompt as a list of segments: plain text, and phrases that each know their token. Detail needs the segments in part 4, so a tapped phrase can outline its part. Copy uses the joined text.
- Color names are worked out from hue, saturation and lightness with one small table of hue names and tone words. A fixed list of named colors gives odd answers for the colors between its entries.
- A file in the repository, `docs/sample-prompts.md`, holds the compiled prompt of each of the 10 sample designs. A test compares it with what the compiler makes from the real asset files. The file is what the developer pastes into another AI tool for the manual check after this milestone, and it shows every wording change in a pull request.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

## Architecture

```mermaid
flowchart TD
    domDesign[":domain:design<br/>CHANGED: compilePrompt, CompiledPrompt,<br/>PromptSegment, colorName"]
    dataDesign[":data:design<br/>changed: tests only<br/>(real files through the compiler)"]
    assets[("assets<br/>tokens.json, templates/*.json<br/>wording may be corrected")]
    prompts[["docs/sample-prompts.md<br/>NEW: 10 compiled prompts"]]

    dataDesign --> domDesign
    dataDesign --> assets
    dataDesign -. "test compares" .-> prompts
```

## Main flow

```mermaid
sequenceDiagram
    participant Caller as Caller (test now, DetailViewModel in part 4)
    participant Compile as compilePrompt
    participant Wording as TokenWording
    participant Names as colorName

    Caller->>Compile: compilePrompt(recipe, manifest, wording, includeScreenSizes)
    loop each piece of manifest.prompt
        alt plain text
            Compile->>Compile: Plain(text)
        else {token}
            Compile->>Compile: value = recipe.tokens[token] or manifest.tokens[token]
            Compile->>Wording: phrase for this value
            alt number
                Wording-->>Compile: first phrase with value <= max
            else option
                Wording-->>Compile: phrase of that option
            else color
                Wording-->>Compile: the one phrase
                Compile->>Names: colorName(hex)
                Names-->>Compile: "soft violet"
            end
            Compile->>Compile: fill {value}, {name} and {otherToken}, then Phrase(text, token)
        end
    end
    opt includeScreenSizes
        Compile->>Compile: Plain(" " + manifest.responsivePrompt)
    end
    alt wording has no phrase for a token or value
        Compile-->>Caller: IllegalStateException that names the token
        Note over Compile,Caller: A build mistake, not a user error.<br/>The file tests of part 2 and this part rule it out.
    else
        Compile-->>Caller: CompiledPrompt(segments)
    end
```

## Data and API

`:domain:design`

```kotlin
data class CompiledPrompt(val segments: List<PromptSegment>) {
    val text: String get() = segments.joinToString("") { it.text }
}

sealed interface PromptSegment {
    val text: String
    data class Plain(override val text: String) : PromptSegment
    data class Phrase(override val text: String, val token: String) : PromptSegment
}

fun compilePrompt(
    recipe: Recipe,
    manifest: TemplateManifest,
    wording: Map<String, TokenWording>,
    includeScreenSizes: Boolean,
): CompiledPrompt

fun colorName(hex: String): String
```

## Behavior

**Filling a phrase**

- `{value}`: a number with its unit ("28px", "14%", "220ms"), or a color's hex in capitals.
- `{name}`: the color name.
- `{otherToken}`: that token's value with its unit, an option's name, or a color's hex. This is how "a smooth press animation (220ms)" gets its duration, and why the springy phrase has none.
- A token missing from the recipe takes the manifest's default. The compiler never changes the recipe.
- When a plain text ends in " a " and the next phrase starts with a vowel, the "a" becomes "an": "with an off-white (#F4F4F4) label".

**Color names**

Hue, saturation and lightness come from the hex value (HSL).

1. Neutral when saturation is under 0.12, or lightness is under 0.05 or over 0.985:

| Lightness | Name |
|---|---|
| 0.97 and up | white |
| 0.90 and up | off-white |
| 0.70 and up | light gray |
| 0.40 and up | gray |
| 0.20 and up | dark gray |
| 0.08 and up | charcoal |
| below | black |

2. Two special ranges, checked before the hue table: hue 15 to 65 with lightness 0.88 and up is "cream". Hue 5 to 50 with lightness under 0.42 is "brown", or "dark brown" under 0.22.

3. Otherwise a tone word and a hue name:

| Hue from | Name |
|---|---|
| 0 | red |
| 15 | orange |
| 40 | amber |
| 50 | yellow |
| 65 | lime |
| 90 | green |
| 150 | teal |
| 180 | cyan |
| 195 | blue |
| 245 | violet |
| 285 | purple |
| 300 | magenta |
| 330 | pink |
| 345 | red |

| Lightness | Tone word |
|---|---|
| 0.85 and up | pale |
| 0.62 and up | soft |
| 0.40 and up | "bright" when saturation is 0.75 and up, "muted" when it is under 0.35, else no word |
| 0.22 and up | deep |
| below | dark |

Names the tests pin: #6C5CE7 "soft violet" (the brief's own example), #FF8FB1 "soft pink", #2FA8A0 "teal", #1B1740 "dark violet", #39FF88 "bright green", #FFFFFF "white", #F4F4F4 "off-white", #8A8A8A "gray", #1A1A1A "charcoal", #111111 "black", #EFE8DC "cream", #2A2418 "dark brown". The builder may move a border in the tables when a sample color reads wrong, as long as these names hold, and says which border moved.

**The prompts file**

- `docs/sample-prompts.md`: a short intro, then for each sample design a heading with its title and template id, and the prompt with the screen sizes sentence.
- The test builds the same text from `InMemoryDesignRepository`, the asset files and `compilePrompt`. When it differs, the test fails, says how to update, and writes the new text to `data/design/build/sample-prompts.md` so it can be copied over.
- The builder reads all 10 prompts as a person would. Wording that reads badly is corrected in `tokens.json` or in a manifest's `prompt`. Token names, ranges, defaults and code stay as they are.

## Steps

- [x] 1. Color names (AC-12)
      Files: `domain/design/K/domain/design/ColorNames.kt` (new), `domain/design/T/domain/design/ColorNamesTest.kt` (new)
      Check: `./gradlew :domain:design:test`
- [x] 2. The compiler (AC-12)
      Files: `domain/design/K/domain/design/CompiledPrompt.kt` (new), `PromptCompiler.kt` (new), `domain/design/T/domain/design/PromptCompilerTest.kt` (new)
      Check: `./gradlew :domain:design:test`
- [x] 3. The real files through the compiler (AC-27, AC-31)
      Files: `data/design/T/data/design/SamplePromptsTest.kt` (new), `PromptCoverageTest.kt` (new), `docs/sample-prompts.md` (new), `data/design/src/main/assets/tokens.json` and `templates/*.json` (change: wording only, if needed)
      Check: `./gradlew :data:design:test`, then read `docs/sample-prompts.md`
- [x] 4. Docs
      Files: `docs/motif.md` (change: 6.2, how a color gets its name and the a/an rule), `docs/project-overview.md` (change: `:domain:design` row, where the prompts file is), `.claude/rules/conventions.md` (change: how to update `docs/sample-prompts.md`)
      Check: `./gradlew check`

## Test cases

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-12 | unit | The pinned color names above. Every hue border and tone border has a case on each side | `domain/design/T/domain/design/ColorNamesTest.kt` |
| T-2 | AC-12 | unit | `colorName` gives a name for every one of 4096 colors spread over the color space, and never an empty one | same |
| T-3 | AC-12 | unit | Given `radius` 4, 5, 16 and 17, then the phrases are "sharp corners", "slightly rounded corners (5px)", "slightly rounded corners (16px)" and "very rounded corners (17px)" | `domain/design/T/domain/design/PromptCompilerTest.kt` |
| T-4 | AC-12 | unit | A color gives its name and hex in capitals. An option gives that option's phrase. A size is written in px, an opacity in %, a duration in ms | same |
| T-5 | AC-12 | unit | Given `pressEase` `smooth` with `pressDuration` 220, then the phrase holds "220ms". Given `spring`, then the prompt holds no "ms" | same |
| T-6 | AC-12 | unit | A token missing from the recipe uses the manifest's default. A token that is twice in the prompt gives two phrases with that token | same |
| T-7 | AC-12 | unit | The joined text of the segments equals the manifest's prompt with every placeholder replaced, and each `Phrase` carries the right token name | same |
| T-8 | AC-13 groundwork | unit | With `includeScreenSizes` on, the text ends with the manifest's `responsivePrompt`. With it off, it does not hold that sentence | same |
| T-9 | AC-12 | unit | " a " before a phrase that starts with a vowel becomes " an ", and stays " a " before a consonant | same |
| T-10 | AC-12 | unit | Wording without a phrase for a token throws with the token's name | same |
| T-11 | AC-27 | unit | For each manifest file with its defaults: every token has a `Phrase`, except `pressDuration`, whose value is inside the `pressEase` phrase unless that is `spring`. For each number token at its smallest and largest value, and for each option, a phrase is found | `data/design/T/data/design/PromptCoverageTest.kt` |
| T-12 | AC-27 | unit | In every manifest, no sentence starts with a placeholder, and no compiled prompt holds "{" or "}" | same |
| T-13 | AC-31 | unit | The text built from the 10 sample designs equals `docs/sample-prompts.md` | `data/design/T/data/design/SamplePromptsTest.kt` |
| T-14 | AC-31 | manual | The builder reads the 10 prompts: each one is correct grammar, names the right colors for what the design shows, and holds no doubled words | `docs/sample-prompts.md` |
| T-15 | all | build | `./gradlew check` passes | |

## Decisions to check

1. **Color names from rules, not from a fixed list.** The brief says "a small table in code". The hue and tone tables are that table. The result is the brief's own example, "soft violet", for #6C5CE7.
2. **Segments instead of one text.** It costs two small types and saves Detail from searching the text for phrases.
3. **The a/an rule lives in the compiler.** The alternative is to write every manifest prompt so that no color follows "a", which makes the sentences clumsy.
4. **The prompts file is in `docs/`, not in a test folder**, because the developer uses it for the manual check, and it should be easy to find.
5. **A missing phrase throws.** It can only come from a broken asset file, and tests read every file. A sealed result type would make every caller handle a case that can't happen in a shipped build.
6. **The compiler is a top-level function, like `validateRecipe`**, not a use case class. It has no dependencies to inject.

## Needs approval

Nothing.

## Risks

| Risk | What we do |
|---|---|
| A color name sounds wrong for a sample color, for example a dark teal called "dark cyan" | The builder reads all 10 prompts and may move a table border, keeping the pinned names. The developer's manual check is the real judge, and `tokens.json` is the place to tune |
| HSL treats very light and very dark colors as strongly saturated | The neutral rule also catches lightness under 0.05 and over 0.985, and "cream" catches the light warm backgrounds |
| The prompts file goes stale | The test fails on any difference and names the copy command |

## Changes to the plan

- **Borders of the color names.** The tables under "Behavior" are the first version. The code and `ColorNamesTest` have the final one. All pinned names hold. Moved, because a sample color read wrong:

| Border | From | To | Sample color | Name before | Name now |
|---|---|---|---|---|---|
| Neutral below this saturation | 0.12 | 0.15 | #D9D4CC | soft orange | light gray |
| Neutral above this lightness | 0.985 | 0.97 | #FFF5FF | pale magenta | white |
| Orange from hue | 15 | 10 | #FF5E3A | bright red | bright orange |
| Yellow from hue | 50 | 48 | #FFD60A | bright amber | bright yellow |
| Green from hue | 90 | 85 | #E9F0E1 | pale lime | pale green |
| Teal from hue | 150 | 160 | #2F6B4F | deep teal | deep green |
| Blue from hue | 195 | 190 | #0E2A33 | dark cyan | dark blue |
| Brown up to hue | 50 | 55 | #2A2500 | dark yellow | dark brown |
| Pale from lightness | 0.85 | 0.80 | #C0E0DE | soft teal | pale teal |

- **Border wording.** The sentence "Borders use the text color." is gone from two manifests. The `borderWidth` phrases say "in the text color" themselves, so a design with no border no longer talks about its color.
- **`data/design/build.gradle.kts`** has the prompts file as a test input. Without it, Gradle would skip the test after an edit to that file.
- **`Contrast.kt` and `TemplateManifest.kt`:** `channels` and `placeholder` are `internal` instead of `private`, so the new code reuses them.

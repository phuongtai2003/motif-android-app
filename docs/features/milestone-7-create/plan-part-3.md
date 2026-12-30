# Milestone 7, part 3: from request to design, plan

Status: Approved by the developer on 30 December 2026

Issue #343. A typed request and its wishes become one saved design. Users see nothing yet: no screen calls it before part 4.

## Criteria

AC-3 to AC-6 of `plan.md`.

## Approach

- `CreateDesign` plans a whole design in code, asks the model for name, texts and colors, and saves the result through `RateDesign`.
- **The plan comes from Quick mix.** `planDesign` cuts the lists of templates, styles, tones and themes down to the wishes, as `planTaste` does for picks, and lets the same planner make one design. So a wish can't lose against a taste.
- **The planned design becomes the template of the model call:** its sizes, colors and texts are the defaults of a copy of the template. The check then sees the real opacity, a wrong color falls back to the planned one, and the example in the prompt has colors of the right tone. The shape that lost is `fixedTokens` in `GenerationRequest`, as in `plan.md`: it does only the first of the three and needs a second path through prompt and check.

## Signatures

```kotlin
// :domain:taste
data class PlannedDesign(val recipe: Recipe, val theme: String, val style: String, val tone: String)
fun planDesign(material: DesignMaterial, wishes: DesignWishes, tastes: Tastes, random: Random): PlannedDesign
DesignRating.SaveCreated(recipe: Recipe, userPrompt: String)

// :domain:design
DesignRepository.saveCreated(recipe: Recipe, userPrompt: String): DesignWriteResult
fun strongestTextColor(background: String): String      // out of Shuffle.kt, always 4.5:1

// :domain:generation, which now depends on :domain:taste
class CreateDesign(templateRepository, readTastes, generateRecipe, rateDesign) {
    suspend operator fun invoke(text: String, wishes: DesignWishes, random: Random = Random.Default): CreateDesignResult
}
sealed interface CreateDesignResult { /* as in plan.md */ }
```

`planDesign` takes no older designs, unlike `plan.md`: the model writes the texts and colors anew, so there is nothing to compare.

## The wording

Only for a request with a typed text. The benchmark keeps today's prompt. From "Reply with one line" on, everything stays.

```
Choose names and colors for a UI design.
User request: "{text}"
Goal: a {card or button} for this request, style {style}, colors {tone} ({hint of the tone, as in sorting}).
The name and the texts are about the topic of the request. If it names none, they are about {theme}.
The name and the texts never describe the style, the colors or the design itself.
Reply with one line of minified JSON. ...
```

## Behavior

- **Template, with a wished theme:** the one made for the fewest themes, of the wished type if there is one. So "a music player" gets the player although sorting finds no type for it.
- **Template, without a wished theme:** the one made for the most themes. Otherwise "a card about my cat" would be a music player half of the time.
- **Several wished styles:** each design takes one of them.
- **Tags:** style and tone of the plan, and the theme only if it was wished. A cat card must not teach "travel" or stand under it in Library.
- **From the model:** name, texts and the five colors, nothing else. An empty name or text counts as a bad reply. A text that is too long is cut, as today.
- **Contrast:** the fallback for the text color is the one of Shuffle, which never misses 4.5:1. The accent of a created design moves toward the background until the text also has 4.5:1 over the accent circle behind a see-through card.
- **No template for the wished type:** `NoTemplate`, before the model is asked.
- **Tastes that can't be read** count as none. The request still works.
- **Stored:** source `PROMPT`, the text as typed, saved, not in Feed.
- **Cancel:** stops the model, and nothing is stored. A write that has begun ends.

## Steps

Check for each step: the tests of the changed modules. For each pull request also `spotlessApply`, `:architecture-tests:test` and `koverVerify`.

### Pull request 1: `milestone-7/3a-plan-from-wishes`
- [x] 1. `PagePlan.kt`, because `rule/` holds 12 files already. T-1, T-2, T-3
- [x] 2. `DesignRepository.kt`, `RoomDesignRepository.kt`, `FakeDesignRepository.kt`, `DesignRating.kt`, `RateDesign.kt`, `TasteRulesTest.kt`, and `saveCreated` in the rule about saves of `conventions.md`. T-4, T-5

### Pull request 2: `milestone-7/3b-create-a-design`, on top of the first, "Closes #343"
- [x] 3. `Contrast.kt`, `Shuffle.kt`, `RecipeValidator.kt`, `ShortRecipe.kt`, `SortingPrompt.kt`. T-6, T-7
- [x] 4. `model/CreateDesignResult.kt`, `usecase/CreateDesign.kt` (both new), `GenerationDomainModule.kt`, `build.gradle.kts`, `MotifApplicationTest.kt`. T-8, T-9
- [x] 5. T-10. `docs/motif.md`: 18 of 20 is for Gemma 4 E2B (F4), Create shows an error after two bad replies (7.4), "requests go first" (7.2) and "one of the last 30" (7.6) come with Milestone 8. The ticks here and in `parts.md`
- [x] 6. Fix from the review: `Contrast.kt`, `CreateDesign.kt` soften an accent that makes the text hard to read. `RecipeValidator.kt` never cuts a text inside an emoji.

### Pull request 3: `milestone-7/3c-readable-button-labels`, on top of the second, asked for by the developer on 30 December 2026
- [ ] 7. `RecipeTokens.kt`: the label on the main button is black or white where near-black or near-white is too weak. New pictures on both platforms.

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-3 | Tastes far from the wishes / 200 plans each for all wishes, each single one and two styles / every wish holds. No wishes / the tastes show | `WishPlanTest` |
| T-2 | AC-3 | Music wished, with and without a type / planned / the player. No theme / never the player. Tags with and without a wished theme | `WishPlanTest` |
| T-3 | AC-3, 4 | The real JSON files / a plan for each theme with each type that has a template / it has that theme, and sizes in the range of its style | `NewDesignsTest` |
| T-4 | AC-5 | `SaveCreated` / rated / saved once, and its tags get the weight of a save. A failed write / nothing learned | `RateDesignTest`, `TasteRulesTest` |
| T-5 | AC-5 | A recipe and a text / stored / the row has both, is in saved and not in the feed. A refused write / `Failed`, no row. The row in a real in-memory database / read back the same | `RoomDesignRepositoryTest`, `DesignDaoTest` |
| T-6 | AC-4 | Every gray as background / text color chosen / 4.5:1. A see-through surface / checked / 4.5:1 on the blended color | `ContrastTest`, `RecipeValidatorTest` |
| T-7 | AC-4 | A text with quotes and line breaks / prompt built / one line in quotes. No text / the prompt of today. A blank name, a blank text, a size in the reply / the first two are bad replies, the size is dropped | `ShortRecipeTest` |
| T-8 | AC-3 to 6 | A good reply / created / stored with its name, texts and colors, the planned sizes, the text and 4.5:1. A bad reply, then a good one / created. Sorting, then creating / one load | `CreateDesignTest` |
| T-9 | AC-6 | Two bad replies, a chart, a failed write, no model, a cancel during the reply / created / its own reason each, nothing stored, and for the chart no model call | `CreateDesignTest` |
| T-10 | AC-4 | 20 typed requests for cards and buttons / sorted and created with the code and the real Gemma 4 E2B in the cloud / 20 designs, looked at once as pictures | By hand, result in the pull request |

## Decisions

1. **An open type stays open:** "something about hiking" can become a card or a button.
2. **The tastes' tone shows even if the topic suggests another:** a black and white taco button for someone who picked "mono".

## Needs approval

- The pull requests on the branches above. No new library or module, and no change of the database.
- The Mac for the iOS tests of the changed modules. The vivo is not used.

## Risks

- **The wording holds.** T-10 on 30 December 2026 (Linux, CPU, engine 0.21.0): 20 of 20 typed requests became a saved design at the first try, each with at least 5.9:1 for its text. Before that, eight wordings were compared on 122 designs, also without a broken reply. With today's wording a delete button came out as "Forest Clear", because the taste was nature.
- **A topic outside the lists can mix with a taste.** "A card for my grandma's birthday" became "Grandma's Day Trip", because travel was picked.
- **Sorting misses "minimal" in "minimal card",** so that card came out editorial. The tile of part 5 corrects it.
- **The button of a card can have the color of the card.** In "a card for the next train to Kyoto, black and white" both are white, and only its text shows. No check looks at `primary`.
- **The label on the main button can miss 4.5:1.** It is near-black or near-white, which is too weak on 5 of the 142 primary colors that the model picked (lowest 4.2). The fix also changes designs that exist already, so it has its own pull request (step 7).
- **Shared code changes:** the contrast fallback and the check for empty texts also reach the benchmark of the test screen.

## Checks

- [x] Review: three problems, two fixed in step 6, the third in step 7 (2026-12-30, `42e10ca`)
- [ ] Testing: Android passes (2026-12-30, `b59a4fa`), iOS is running
- [x] Security testing: ready (2026-12-30, `b59a4fa`). Open: the log of the model library on a real Android phone

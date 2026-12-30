# Milestone 7: Create, overall plan

Status: Approved by the developer on 30 December 2026

The user types what they want, and the app makes one design from it with the model on the phone, in airplane mode. This plan holds what all parts share. The parts are in `parts.md`, and each one gets its own plan with steps and test cases just before it is built.

## Criteria

F4 of the brief, cut into points that can be tested.

Sorting:

- **AC-1** Of 20 test requests, two for each component type, Gemma 4 E2B finds the right type in 18.
- **AC-2** A value outside the app's lists, "none" or a broken reply leaves that wish empty. Only a failure of the engine ends the request, with its reason.

Making the design:

- **AC-3** A wish always wins over the tastes. The tastes fill only what the request leaves open.
- **AC-4** The design has one of the app's templates, sizes in the range of its style, and name, texts and colors from the model. Its text has 4.5:1 on the colors and the opacity that it really gets.
- **AC-5** The design is saved at once, together with the typed text, and teaches like any other save. The text is in no log and nowhere else on the phone.
- **AC-6** A second bad reply, a type without a template and a failed write each give their own reason, and nothing is stored.

The screen:

- **AC-7** Create is in the bar and the rail. It takes 1 to 300 characters and shows which step runs. A second tap does nothing.
- **AC-8** "Cancel" stops the model and keeps the text.
- **AC-9** Each failure has its own text, and "Retry" where trying again can help.
- **AC-10** Without a model on the phone, Create says so and opens "AI models".
- **AC-11** In airplane mode a typed request ends with the saved design open in Detail, on Android and iOS.
- **AC-12** Text and running request survive a turn, a resize and a visit to Feed or Library.
- **AC-13** Pictures of each state at the sizes of the other screens, light and dark, with 200% font size, on both platforms.

The chips:

- **AC-14** Chips show the component, theme, styles and tone that the request was sorted into. Each can be changed or set back to open.
- **AC-15** After a change the next design follows the chips, and the request isn't sorted again. A changed text is.

The end:

- **AC-16** On the vivo, sorting takes under 3 seconds once the model is loaded.
- **AC-17** Every check passes from scratch on both platforms, and the brief says what iOS does with the engine's cache and GPU.

## Approach

Two use cases, called one after the other by `CreateViewModel`: `ReadDesignRequest` turns the text into wishes, and `CreateDesign` turns text and wishes into a saved design.

`CreateDesign` first plans a complete design in code, as Quick mix does. The model then replaces only the name, texts and colors. So sizes and motion always fit the style, and Milestone 8 can use the same plan as its fallback.

- **One use case that reports its steps lost.** The chips skip the sorting, and F13 replaces it with a picture. Both would need a way around it.
- **A new domain module lost.** `:domain:generation` depends on `:domain:taste`, which never needs it back.

```mermaid
graph LR
    text[Typed text] --> read[ReadDesignRequest]
    read --> wishes[DesignWishes, shown as chips]
    wishes --> create[CreateDesign]
    text --> create
    tastes[Tastes] --> create
    create --> saved[Saved design, open in Detail]
```

## Signatures

```kotlin
// :domain:design
data class DesignWishes(
    val component: ComponentType? = null,
    val theme: String? = null,
    val styles: List<String> = emptyList(),
    val tone: String? = null,
)
interface DesignRepository { suspend fun saveCreated(recipe: Recipe, userPrompt: String): DesignWriteResult }

// :domain:taste
data class PlannedDesign(val recipe: Recipe, val theme: String, val style: String, val tone: String)
fun planDesign(
    material: DesignMaterial, wishes: DesignWishes, tastes: Tastes, newestFirst: List<Design>, random: Random,
): PlannedDesign
sealed interface DesignRating { data class SaveCreated(val recipe: Recipe, val userPrompt: String) : DesignRating }

// :domain:generation
class ReadDesignRequest { suspend operator fun invoke(text: String): ReadRequestResult }
sealed interface ReadRequestResult {
    data class Read(val wishes: DesignWishes) : ReadRequestResult
    data class Failed(val reason: FailureReason) : ReadRequestResult
}
class CreateDesign { suspend operator fun invoke(text: String, wishes: DesignWishes): CreateDesignResult }
sealed interface CreateDesignResult {
    data class Created(val id: DesignId) : CreateDesignResult
    data class NoTemplate(val component: ComponentType) : CreateDesignResult
    data class Failed(val reason: FailureReason) : CreateDesignResult
    data object NotStored : CreateDesignResult
}
data class GenerationRequest(/* as today */ val fixedTokens: Map<String, TokenValue> = emptyMap())

// :feature:create:api
@Serializable data object CreateNavKey : NavKey
```

## Behavior

- **Both calls use the same `EngineSettings`.** `ModelSession` loads the model again when they differ, and the first load of Gemma 4 E2B took 12 seconds on the vivo (Milestone 3).
- **The typed text is data.** It goes into a prompt in quotes, as one line, without quotes or line breaks of its own.
- **Which template:** one of the wished type that has texts for the wished theme. Among those, one made for a few themes comes before one for all, so a request about a song gets the music player card and not the sample card.
- **The planned sizes go in before the check.** Today the check uses the template's opacity, and the contrast would be wrong for the final design.
- **The tags are theme, style and tone of the plan,** not those of the model. Otherwise a save would teach the wrong thing.
- **The request runs in the ViewModel.** When it ends while Feed or Library shows, Detail opens the next time Create shows.
- **Leaving the app** closes the model after the current reply, as today. The second call then loads it again.

## How it is proven

| Criteria | Proof |
|---|---|
| AC-1 | The 20 requests on a computer with the real model, and again on the test screen |
| AC-2 to AC-6 | Unit tests with `FakeModelEngine`, and an in-memory database for AC-5 |
| AC-7 to AC-10, AC-12, AC-14, AC-15 | ViewModel tests, and Compose tests where the screen decides |
| AC-13 | Screenshot tests |
| AC-11, AC-16 | By hand, once on each platform, and on the vivo |
| AC-17 | `check` and both picture comparisons |

## Decisions

1. **A new design is saved at once.** Left unsaved it would be in no list and gone after 30 days. Taking the save away works as everywhere.
2. **A type without a template gets a clear answer** before the model writes anything: "Motif can't make a chart yet." Only cards and buttons have templates until Milestone 9, so eight of the ten types end there.
3. **18 of 20 counts for Gemma 4 E2B only.** The other models are measured and may miss it. The chips are the way to correct them.
4. **After two bad replies Create shows an error,** not a shuffled design. The brief says both (F4 and 7.4).
5. **Two rules move to Milestone 8:** "the user's requests go first", because nothing else asks the model before, and "too close to one of the last 30 designs", because the same wish twice should work twice.
6. **The typed text isn't kept when the system ends the app,** like the edits in Detail. Saved state would put it outside the encrypted database.
7. **English requests only.** Other languages may work, but nothing tests them.

The brief still says otherwise for 3, 4 and 5. Part 3 changes those lines.

## Needs approval

- `:domain:generation` may depend on `:domain:taste`. New modules `:feature:create:api` and `impl`, as the brief plans.
- No new library, and no change of the database: `userPrompt` and the source `PROMPT` are there already.
- The vivo for part 6.

## Risks

- **Sorting is what the milestone stands on,** so it was tried on 29 December 2026: 20 requests written for this test, one run for each model, on a Linux computer, engine 0.21.0. Gemma 4 E4B was not tried.

  | Model | Right type | Slowest |
  |---|---|---|
  | Gemma 4 E2B | 19 | 2.7 s |
  | Qwen2.5 1.5B | 17 | 2.7 s |
  | Qwen3 1.7B | 7 of the first 8, then stopped | 8.2 s |
  | Qwen3 0.6B | 1 | 1.2 s |

  With another wording Gemma had 18, and guessed a tone in 14 requests that named none, which would override the tastes. So the wording has to be tested for "none" too.
- **Qwen3 0.6B can't sort.** With it, a request depends on the chips.
- **Milestone 6 still changes `:domain:taste`** (picks and sliders in #322). The plan of part 3 checks these signatures again.
- **The GPU of an iPhone can't be tried** without a real one.

## Checks

- [x] Review and security testing: in the plans of the parts
- [x] Testing, 30 December 2026: AC-1 to AC-17 pass. On iOS, AC-11 only on a simulator, which has no airplane mode

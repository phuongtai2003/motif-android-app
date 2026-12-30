# Milestone 7, part 1: sort a request, plan

Status: Built on 30 December 2026, approved by the developer on the same day

Issue #341. Motif can turn a typed request into its own component type, theme, styles and tone. Users see nothing yet: only the test screen of a debug build uses it.

## Criteria

AC-1 and AC-2 of `plan.md`.

## Approach

- `ReadDesignRequest` builds one prompt, asks `ModelSession` once and reads the reply. It copies the shape of `GenerateRecipe`, without the retry: a broken reply means empty wishes.
- Themes, styles and tones come from `TemplateRepository`, component types from `ComponentType`. So a new theme in the JSON files is known without a change here.
- The 20 requests are a list in the code, like `benchmarkCases`, and the test screen runs them through `ReadDesignRequest`.
- **The shape that lost:** a reply that is forced into a JSON schema. It needs other `EngineSettings` than the design call, so the model would load a second time for each request.

## Signatures

```kotlin
// :domain:design, model
data class DesignWishes(/* as in plan.md */)

// :domain:generation, model
sealed interface ReadRequestResult { Read(wishes: DesignWishes); Failed(reason: FailureReason) }
data class SortingCase(val text: String, val component: ComponentType)
val sortingCases: List<SortingCase>                       // 20
data class SortingRow(val number: Int, val case: SortingCase, val result: ReadRequestResult, val millis: Long) { val isRight: Boolean }
BenchmarkProgress: RequestSorted(row: SortingRow), SortingFinished

// :domain:generation, rule, internal
data class WishChoices(val themes: List<String>, val styles: List<String>, val tones: List<String>)
fun buildSortingPrompt(text: String, choices: WishChoices): String
fun parseWishes(reply: String, choices: WishChoices): DesignWishes

// :domain:generation, usecase
class ReadDesignRequest(session, templateRepository) { suspend operator fun invoke(text: String): ReadRequestResult }
class RunSortingBenchmark(session, readDesignRequest, timeSource) { operator fun invoke(): Flow<BenchmarkProgress> }

// :feature:benchmark:impl
BenchmarkIntent.SortRequests
BenchmarkUiState(/* as today */ val requestCount: Int, val sortingRows: List<SortingRow>)
```

## The wording

One wording, tried on the real Gemma 4 E2B (see "Risks"). `{...}` is filled in by code, and the hints in brackets belong to the names.

```
Sort a request for a UI design. Write down only what the request says. Never guess.
component: card (one thing with its details, such as a song, a flight or the weather), button, input (a text or search field), toggle (an on and off switch), navigation (a bar or tabs), list (many rows), chart, loader (a waiting animation), date picker (chooses a day), empty state (a screen without content).
theme, what it is about: {themes}.
styles, at most 2, only when the request names a look: {styles}.
tone, only when the request names colors or a time of day: warm (red, orange, yellow), cool (blue, ice), earthy (brown, green), pastel (soft, light colors), neon (glowing colors), mono (black and white), midnight (dark, night).
Everything that the request does not say is "none". That is also so for the component.
Reply with one line of minified JSON and nothing else.
Examples:
Request: "rows of recipes, retro"
{"component":"list","theme":"food","styles":["retro"],"tone":"none"}
Request: "a switch in soft pink"
{"component":"toggle","theme":"none","styles":["none"],"tone":"pastel"}
Request: "minimal calendar to plan my week"
{"component":"date picker","theme":"planning","styles":["minimal"],"tone":"none"}
Request: "something about hiking"
{"component":"none","theme":"nature","styles":["none"],"tone":"none"}
Request: "{text}"
```

## Behavior

- **The text** becomes one line: line breaks and runs of spaces turn into one space, and double quotes into single ones.
- **The reply:** the first JSON object counts, also inside a code fence. Names match without case and outer spaces. Unknown names go, a style counts once, and the first two styles stay. A tone without a hint is listed by its name alone.
- **Settings and seed:** `EngineSettings()`, the same as for designs, but no seed: the model always takes its most likely word, so the same text gives the same wishes.
- **A failed engine** gives `Failed` with its reason, also when no model is picked. A cancel is passed on.
- **The test screen:** a tonal button "Sort 20 requests" below "Run", on when "Run" is. It loads the model first, so no row holds the load. The switches don't matter for it. "Cancel" and leaving the app stop it, and a new run of either kind clears the rows.
- **A row** shows "#3 · 2.1 s · right", the request, and what was found: "card, travel". A wrong one says "wrong, expected card", a failed one its reason. The end shows "Right type: 19 of 20" and the slowest and median time. Nothing is saved to a file.

## Steps

Check for each step: the tests of the changed modules. For each pull request also `spotlessApply`, `:architecture-tests:test` and `koverVerify`.

### Pull request 1: `milestone-7/1a-sort-a-request`
- [x] 1. `DesignWishes.kt` (new) in `:domain:design`. In `:domain:generation`, all new: `model/ReadRequestResult.kt`, `rule/SortingPrompt.kt`, `rule/WishParser.kt`. T-1, T-2
- [x] 2. `usecase/ReadDesignRequest.kt` (new), `GenerationDomainModule.kt`. T-3
- [x] 3. `model/SortingCases.kt` (new). T-4, then T-8 with the prompts that the code builds

### Pull request 2: `milestone-7/1b-sorting-on-the-test-screen`, on top of the first, "Closes #341"
- [x] 4. `model/SortingRow.kt`, `usecase/RunSortingBenchmark.kt` (both new), `Benchmark.kt`, `GenerationDomainModule.kt`. T-5
- [x] 5. `BenchmarkContract.kt`, `BenchmarkViewModel.kt`, `BenchmarkScreen.kt`, `strings.xml`. T-6, T-7
- [x] 6. Pictures on both platforms. T-9, then T-10. The ticks here and in `parts.md`

### Pull request 3: `milestone-7/1c-sort-without-randomness`
- [x] 7. A reply without a seed has no randomness: `ModelEngine.kt`, `ModelSession.kt`, `ReadDesignRequest.kt`, `Sampling.kt` (new, in `:data:generation`), `LiteRtModelEngine` of both platforms, `FakeModelEngine.kt`. T-11

## Test cases

| ID | Covers | Given / when / then | Test file |
|---|---|---|---|
| T-1 | AC-2 | A whole reply, one in a code fence, other case / parsed / all four wishes. "none", unknown names, a missing key, a number, text for a list, a cut off reply, no JSON / parsed / only that wish is empty, or all. Three styles, one twice / parsed / two different ones | `WishParserTest` |
| T-2 | AC-2 | A text with quotes and line breaks / prompt built / it is one line in the last quotes. Every type and every theme, style and tone of the app's lists is in the prompt | `SortingPromptTest` |
| T-3 | AC-2 | A good and a broken reply / sorted / `Read`, one call each. A failed load, a failed reply, no model / sorted / `Failed` with that reason. Sorting, then `GenerateRecipe` / the model was loaded once | `ReadDesignRequestTest` |
| T-4 | AC-1 | The 20 requests / two for each type, all different, 1 to 300 characters | `SortingCasesTest` |
| T-5 | AC-1 | 20 replies, one wrong, one failed / run / 20 rows in order with their times, 18 right, then `SortingFinished`. A failed load / `Failed`, no row | `RunSortingBenchmarkTest` |
| T-6 | AC-1 | The button / tapped / rows and "finished". During a run / a second tap does nothing. Cancel / rows stay | `BenchmarkViewModelTest` |
| T-7 | AC-1 | Right, wrong and failed rows, the end / shown / their texts. No model / the button is off | `BenchmarkScreenTest` |
| T-8 | AC-1 | The prompts from the code, without randomness / real Gemma 4 E2B in the cloud, on the CPU / at least 18 of 20 types right | By hand, result in the pull request |
| T-9 | AC-1 | The finished sorting, light and dark, and the six pictures of the screen again, because of the new button | `BenchmarkScreenScreenshotTest`, both platforms |
| T-10 | AC-1 | The test screen with Gemma 4 E2B / "Sort 20 requests" / at least 18 right | By hand on the Mac's emulator that holds the model |
| T-11 | AC-1 | A request / sorted / the engine gets no seed. A seed, no seed / top K chosen / that of the settings, 1 | `ReadDesignRequestTest`, `SamplingTest` |

## Decisions

1. **Only the type is judged,** as AC-1 says. Theme, styles and tone are shown in each row, not counted.
2. **No result file for sorting.** Part 6 reads times and numbers from the screen of the vivo.
3. **No own text box on the test screen.** The Create screen of part 4 brings one.

## Needs approval

- Three pull requests on the branches above. The third was asked for on 30 December 2026. No new library, module or change of the database.
- The Mac for the iOS pictures and T-10. The vivo is not used.

## Risks

- **AC-1 has room for one more miss.** Without randomness the real Gemma 4 E2B got 19 of the 20 types right and no reply was broken (30 December 2026, Linux, CPU, engine 0.21.0). With randomness it got 18, there and on the Mac's emulator. "A music player" gets a type that isn't on the list. The GPU of a phone can answer differently. Part 6 measures the vivo.
- **The 20 requests changed by one.** The test of 29 December had three cards and one empty state, and AC-1 asks for two each. A weather card, which was always right, made room for "the screen for an empty shopping cart". With the old list and other seeds the wording got 19, 18 and 19.
- **"none" was the weak point, and is better now.** 36 other requests, one run each, so that the wording isn't fitted to the 20:

  | Right, both with randomness | Wording of 29 December | This one |
  |---|---|---|
  | Type | 28 of 30 | 28 of 30 |
  | No type, when none is said | 1 of 6 | 5 of 6 |
  | No style, when none is said | 19 of 29 | 29 of 29 |
  | No tone, when none is said | 24 of 27 | 26 of 27 |

  Five other wordings were worse at "none" or no better at the type.
- **"A music player" gets no type,** in every run, and so do other players. The tastes would then pick the type, and the user can set it with the tile. Naming players in the prompt or in an example didn't help.
- **Dark mode** is read as the tone "midnight", and "earthy" beside rain is missed.

## Checks

- [x] Review: skipped, nothing is stored, only the test screen uses it and no user sees it
- [x] Testing: AC-1 and AC-2 pass on both platforms (2026-12-30, `f8cfb65`)
- [x] Security testing: ready. No log, file or network code is new, and text from two of the requests was not in the log of the emulator (2026-12-30, `f8cfb65`)

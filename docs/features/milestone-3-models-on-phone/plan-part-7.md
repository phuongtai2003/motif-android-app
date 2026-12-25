# Milestone 3, part 7: smaller models plan

Status: Approved

Approved by the developer on 25 December 2026, together with every point of "Needs approval". The developer first approved the plan only. On the same day, asked whether part 6 or part 7 comes first, the developer said: "Part 7 first, then part 6", and the part was built: pull requests 7a to 7d are #118 to #121, the reports of the first round are #122, and 7e is on top of them. The answers of the developer are at the end, under "Answers of the developer". The reports are `test-report-part-7.md` and `security-report-part-7.md`.

Part 7 of `parts.md`, in five pull requests: 7a to 7e. It was added on 25 December 2026, after part 5, when the developer asked for more models, for phones with less memory (decisions 19 to 22 of `requirements.md`). It completes AC-61 to AC-67 and the first half of AC-68, and it changes AC-1 and AC-27.

The builder follows `.claude/rules/preferences.md`, `conventions.md` and `clean-code.md`. That means: no comments, names that say what the code does, small functions, at most two levels of nesting, expected failures as sealed results, and `CancellationException` is never caught. Scratch files stay inside the project folder. Nothing is written to the system temp folder.

## Approach

- **The list stays the only place that names a model.** A smaller model is one more entry of `models.json`. The prompt, the parser, the engine settings and the download do not change.
- **Measure before the list is final.** The four candidates go into the list first, because the app can only run a model of the list. Then each one runs the benchmark on an emulator with 4 GB, on one with 6 GB and on the vivo. A candidate that fails leaves the list again (decision 20).
- **The mark follows the phone.** Today the list says which one model is recommended. From 7a on the list says which models may be recommended, and one function picks the first of them that fits the memory of the phone. The repository puts the answer on each `ModelItem`, so both screens show the same mark.
- **The recommended card comes first** on "Choose a model" and "AI models", so a phone with little memory does not open with two models that are too large for it ("Decisions to check" 1).
- **No module, no library, no permission and no nav key is added.** If no candidate passes, the part ends with the mark by memory and the report, and the list stays at two models.

Paths below use `K` for `src/main/kotlin/dev/taiphuong/motif` and `T` for `src/test/kotlin/dev/taiphuong/motif`.

| Letter | Path |
|---|---|
| `D`, `DT` | `domain/generation/K/domain/generation`, `domain/generation/T/domain/generation` |
| `G`, `GT` | `data/generation/K/data/generation`, `data/generation/T/data/generation` |
| `L` | `data/generation/src/main/assets/models.json` |
| `CT` | `core/testing/K/core/testing` |
| `S`, `ST` | `feature/settings/impl/K/feature/settings/impl`, `feature/settings/impl/T/feature/settings/impl` |
| `RT` | `architecture-tests/T/architecture` |
| `E` | `docs/features/milestone-3-models-on-phone/evidence/part-7` (git-ignored) |

## Architecture

```mermaid
flowchart TD
    list["models.json<br/>CHANGED: four more entries,<br/>recommended = may be recommended"] --> catalog["ModelCatalog<br/>CHANGED: reads canBeRecommended"]
    memory["PhoneMemory"] --> repository
    catalog --> repository["HuggingFaceModelRepository<br/>CHANGED: sets ModelItem.isRecommended"]
    rule["recommendedFor(phoneMemoryGb)<br/>NEW, :domain:generation"] --> repository
    repository --> viewModel["AiModelsViewModel<br/>CHANGED: recommended card first"]
    viewModel --> chooseModel["Choose a model"]
    viewModel --> aiModels["AI models"]
    chooseModel --> card["ModelCard<br/>CHANGED: mark from ModelItem"]
    aiModels --> card
    list --> names["ModelRulesTest<br/>CHANGED: reads the names of the list"]
```

## Main flow

```mermaid
sequenceDiagram
    actor User
    participant Screen as Choose a model
    participant ViewModel as AiModelsViewModel
    participant Repository as HuggingFaceModelRepository
    participant Memory as PhoneMemory
    User->>Screen: opens the app on a phone with 4 GB
    ViewModel->>Repository: models
    Repository->>Memory: totalGb()
    Memory-->>Repository: 4
    Repository->>Repository: recommendedFor(4): the first model that may be recommended and asks for 4 GB or less
    alt a model fits
        Repository-->>ViewModel: items, one with isRecommended
        ViewModel-->>Screen: that card first, with "Recommended"
        User->>Screen: Download
        Note over Screen: no memory question, the model fits
    else no model fits
        Repository-->>ViewModel: items, none recommended
        ViewModel-->>Screen: the order of the list, no mark
        User->>Screen: Download
        Screen-->>User: the memory question of AC-11
    end
```

## Data and API

```kotlin
// D/Model.kt
data class ModelInfo(
    // ... as today
    val canBeRecommended: Boolean = false,   // was isRecommended
    val isSlow: Boolean = false,
)

fun List<ModelInfo>.recommendedFor(phoneMemoryGb: Int): ModelInfo? =
    firstOrNull { it.canBeRecommended && it.memoryGb <= phoneMemoryGb }

// D/ModelRepository.kt
data class ModelItem(
    val info: ModelInfo,
    val state: ModelState,
    val isPicked: Boolean,
    val isRecommended: Boolean = false,      // new
)
```

`models.json` keeps its keys. `"recommended": true` now means that the model may carry the mark. The entries of 7b, in this order after Gemma 4 E4B, with the values of the table "The candidates" in `requirements.md`:

| Name | File | Size | `minDeviceMemoryInGb` until 7c | `recommended` until 7c |
|---|---|---|---|---|
| Qwen2.5 1.5B | `Qwen2.5-1.5B-Instruct_multi-prefill-seq_q8_ekv4096.litertlm` | 1,597,922,856 bytes | 6 | no |
| Qwen3 1.7B | `Qwen3-1.7B_dynamic_wi4b32_afp32.litertlm` | 977,184,032 bytes | 6 | no |
| SmolLM2 360M | `SmolLM2_360M_instruct.litertlm` | 373,719,040 bytes | 6 | no |
| Qwen3 0.6B | `Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm` | 343,490,560 bytes | 6 | no |

## Behavior

- **The mark is a hint.** It picks nothing and downloads nothing, as today.
- **Gemma 4 E4B never carries the mark** (decision 14): its entry has no `recommended` key. A slow model can't carry it either. `ModelInfo` still refuses "may be recommended" together with slow.
- **The memory of the phone** is read as for the memory question (AC-11): rounded up to a whole GB. An emulator with 4,096 MB counts as 4 GB.
- **On `emulator-5554`,** which has 4 GB, Gemma 4 E2B loses its mark with 7a, although it runs there. The list asks for 8 GB for it, the Gallery's value. It keeps "In use".
- **The order:** only the recommended card moves, to the first place. The other cards keep the order of the list. The picker of the test screen keeps the order of the list.
- **The result of the measurement** (7c), for each candidate, from its three runs:

| Result | In the list |
|---|---|
| On the emulator with 6 GB: Android kills the app, or fewer than 8 of 10 recipes are valid, or a word is garbled, or a reply holds thinking text | Not listed |
| The same on the emulator with 4 GB, but fine with 6 GB | Listed with 6 GB |
| Fine on both | Listed with 4 GB |
| On the vivo a recipe takes 15 seconds or more | Listed with "Slow on this phone", may not be recommended |
| Everything else | May be recommended |

- **A Qwen3 file that writes its thinking:** for Qwen3 0.6B the file `qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm` of `litert-community/Qwen3-0.6B-int4` (347,251,840 bytes) is measured in its place, once. Qwen3 1.7B has no such file and leaves the list. Whether the engine can turn the thinking off is looked up in the documentation and the source of LiteRT-LM 0.21.0, not taken from memory. A change of the engine settings for one model is out of scope.
- **The line of a smaller model** (AC-65): "Small model, for phones with 4 GB of memory", with the memory of the list. A file under 500 MB starts with "Very small model".

## Devices

- **`Motif_No_Model`** on port 5556 is the device of the measurement. It runs with 4,096 MB by default and is started with `-memory 6144` for the second round. Push, install, clear and delete are allowed there, each behind the guard `adb -s emulator-5556 emu avd name` answering `Motif_No_Model`.
- **`emulator-5554`** (`Pixel_10_Pro_XL`) holds the real E2B file and a build with the debug key. Never uninstall the app and never clear its data there. It is used for the flows at the end of the part only.
- **The vivo** is used in 7c, for one run of each candidate that passed on the emulator. Its serial is read at run time, is never written into a file, a commit or a pull request, and every `adb` and `maestro` call names its device.

## Steps

Each pull request ends with `./gradlew spotlessApply`, a read of what it changed, and `./gradlew check`. The steps name this once as "the usual end". A pull request that grows past about 400 changed lines of code and tests is cut again.

### Pull request of the plan: `milestone-3/7-plan`

Docs only, on top of 5f (#116). It is #117.

- [x] 1. The requirements, the cut of the part and this plan in the docs
      Files: `docs/features/milestone-3-models-on-phone/requirements.md` (change), `parts.md` (change), `plan-part-7.md` (new)
      Check: the tables of `parts.md` and of this plan say the same

### Pull request 7a: `milestone-3/7a-recommended-by-memory`

Hidden by: nothing to hide. On a phone with 8 GB or more nothing changes.

- [x] 2. The list says which models may be recommended, and one function picks the one for a phone (AC-64)
      Files: `D/Model.kt` (change: `canBeRecommended`, `recommendedFor`), `D/ModelRepository.kt` (change: `ModelItem.isRecommended`), `DT/ModelInfoTest.kt` (change: the new name), `DT/RecommendedModelTest.kt` (new: T-1 to T-3), `G/ModelCatalog.kt` (change), `GT/ModelCatalogTest.kt` (change: the new name), `CT/ModelFixtures.kt` (change)
      Check: `./gradlew :domain:generation:test :data:generation:testDebugUnitTest`
- [x] 3. The repository puts the mark on the item (AC-64)
      Files: `G/HuggingFaceModelRepository.kt` (change: `readModels`), `GT/HuggingFaceModelRepositoryTest.kt` (change: T-4), `CT/FakeModelRepository.kt` (change: the same rule with its `memoryGb`)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 4. The card shows the mark of the item, and the recommended card comes first (AC-64, AC-65)
      Files: `S/ModelCard.kt` (change: `MarkOrNote` takes the item), `S/AiModelsViewModel.kt` (change: the order), `ST/ModelCardTest.kt` (change: T-5), `ST/AiModelsViewModelTest.kt` (change: T-6, T-7), `ST/ShowAiModels.kt` and `ST/ShowChooseModel.kt` (change: the recommended item of the pictures)
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, then `./gradlew verifyRoborazziDebug`: all 157 pictures unchanged, then the usual end

### Pull request 7b: `milestone-3/7b-candidates-in-list`

Hidden by: nothing to hide. The four candidates show on both screens, not measured yet, with 6 GB and no mark.

- [x] 5. The four candidates in the list (AC-61)
      Files: `L` (change), `GT/ModelCatalogTest.kt` (change: T-8, T-9. The test "exactly one model is recommended" goes, because T-1 to T-3 hold the rule now)
      Check: `./gradlew :data:generation:testDebugUnitTest`
- [x] 6. The architecture rule reads the names of the list (AC-68)
      Files: `RT/ModelRulesTest.kt` (change: T-10. The rule looks for the file names and for the leading letters of each name of `models.json`, in place of the fixed word "gemma")
      Check: `./gradlew :architecture-tests:test`, and one planted file that names a new model fails the rule and is removed again
- [x] 7. The flows still pass with six cards
      Files: `.maestro/ai-models.yaml` (change, only if a name is no longer in view without a scroll)
      Check: `maestro test --device emulator-5556 .maestro/ai-models.yaml` on `Motif_No_Model`, then the usual end

### Pull request 7c: `milestone-3/7c-measured-list`

Hidden by: nothing to hide.

- [x] 8. The four files on the computer, checked (AC-61)
      Files: none in git. The files go to `models/` of the main checkout, which git ignores
      Check: for each file, its number of bytes and its `shasum -a 256` are those of the list. The output goes to `E/files.txt`
- [x] 9. The runs on the emulator with 4 GB and with 6 GB (AC-62)
      Files: none in git. The result files, the memory and the log go to `E/emulator-4gb/` and `E/emulator-6gb/`
      Check: "Work on a device", steps 1 to 5
- [x] 10. The runs on the vivo (AC-62)
      Files: none in git. The result files go to `E/vivo/`
      Check: "Work on a device", step 6. Before it, the coordinator asks the developer for the phone
- [x] 11. The result in the list (AC-63, AC-65)
      Files: `L` (change: what stays, its memory, `slow`, `recommended` and its line), `GT/ModelCatalogTest.kt` (change: T-8 and T-9 with the final values), `E/measurement.md` (new: one table with every number, and for each candidate which row of "Behavior" it met)
      Check: `./gradlew :data:generation:testDebugUnitTest`, then the usual end. The files of the candidates that left the list are deleted from both devices and from `models/`

### Pull request 7d: `milestone-3/7d-long-list`

Hidden by: nothing to hide.

- [x] 12. Both screens with the longer list (AC-67)
      Files: `CT/ModelFixtures.kt` (change: small models for tests), `ST/ShowAiModels.kt` and `ST/ShowChooseModel.kt` (change: a state with five cards), `ST/AiModelsScreenTest.kt` and `ST/ChooseModelScreenTest.kt` (change: T-11, T-12), `ST/AiModelsScreenScreenshotTest.kt` and `ST/ChooseModelScreenScreenshotTest.kt` (change: T-13), the new baselines
      Check: `./gradlew :feature:settings:impl:testDebugUnitTest`, `./gradlew recordRoborazziDebug`, a look at each new picture, then `./gradlew verifyRoborazziDebug` in its own call
- [x] 13. The two flows name the final list (AC-67)
      Files: `.maestro/ai-models.yaml`, `.maestro/choose-model.yaml` (change: scroll to each model of the list), `.claude/rules/conventions.md` (change: their two lines)
      Check: both flows once on `Motif_No_Model`
- [x] 14. One real download of a small model (AC-66)
      Files: none in git. The output goes to `E/download/`
      Check: "Work on a device", step 7
- [x] 15. The end of the part: every test again
      Files: none in git. The output goes to `E/end-of-part/`
      Check: `./gradlew check --rerun-tasks`, `./gradlew verifyRoborazziDebug`, `./gradlew assembleRelease` and `python3 -m unittest discover -s scripts -p "test_*.py"` on the last commit, each with its output saved, and every flow once ("Work on a device", step 8)

### Pull request 7e: `milestone-3/7e-rule-reads-spaced-keys`

Hidden by: nothing to hide. Added after the security test, for its note 1 (answer 12).

- [x] 16. The rule reads every model of the list (AC-2, AC-68)
      Files: `RT/ModelRulesTest.kt` (change: white space around the colon of a key, as many names as files, T-22)
      Check: T-22 fails with the old pattern and passes with the new one, then the four commands of step 15 again on the last commit, with the output in `E/end-of-part-7e/`

## Work on a device

The builder runs steps 1 to 7 and writes the output of each command into `E`. The tester runs step 8.

| Step | What | Shows |
|---|---|---|
| 1 | `Motif_No_Model` started without a window. The guard, then `MemTotal` of `/proc/meminfo`. `./gradlew assembleDebug`, install, and `adb push` of the four files into `models/` of the app's external files folder, with the `chmod 2775` of `docs/project-overview.md` | The device has 4 GB and the four files, each with the size of the list |
| 2 | For each candidate: pick it on the test screen, run the benchmark once, and pull the result file. During the run `dumpsys meminfo` of the app, and after it the events log for a kill of the app | AC-62 for 4 GB: backend, valid recipes, repairs, slowest recipe, memory, killed or not |
| 3 | `python3 scripts/check_runs.py` on the result files. The tester reads the saved replies | The text rules. The speed rule of the script fails on a CPU and has no verdict here |
| 4 | The emulator stopped and started again with `-memory 6144`. `MemTotal` again | The device has 6 GB. If the option does not work, work stops here, and the developer decides |
| 5 | Steps 2 and 3 again | AC-62 for 6 GB |
| 6 | The vivo: the debug build installed over the old one, the files of the candidates that passed with 6 GB pushed, one run each, `check_runs.py` with its speed rule. Then the pushed files that leave the list are deleted | AC-62 for the vivo, and the 15 seconds of AC-63 |
| 7 | `Motif_No_Model` with 4 GB: the app data cleared behind the guard, the build of 7d installed, Download tapped on the recommended card, then the test screen | AC-66: the real download from Hugging Face, the model is ready and picked, and a run names it |
| 8 | Every flow once: `smoke.yaml`, `slider.yaml`, `slider-ends.yaml`, `blur.yaml`, `appearance.yaml`, `ai-models.yaml`, `model-benchmark.yaml` and `engine-reuse.yaml` on `emulator-5554`, and `choose-model.yaml` on `Motif_No_Model` | The end of the part |

`appearance.yaml` needs the default picks. On `emulator-5554` the tester writes down the three picks of the developer, sets the defaults by taps, runs the flow, and puts the three picks back by taps, with a screenshot before and after.

## Test cases

"unit" is a JVM or Robolectric test. "UI" is a Compose test with Robolectric. "device" is a run of "Work on a device".

| ID | Covers | Level | Given / when / then | Test file |
|---|---|---|---|---|
| T-1 | AC-64 | unit | Given a list with a model for 8 GB, one for 12 GB that may not be recommended, and smaller ones for 6 and 4 GB, when the phone has 12 or 8 GB, then the model for 8 GB is recommended | `RecommendedModelTest` |
| T-2 | AC-64 | unit | Given the same list, when the phone has 6 GB, then the model for 6 GB is recommended, and with 4 GB the model for 4 GB | `RecommendedModelTest` |
| T-3 | AC-64 | unit | Given the same list, when the phone has 3 GB, then no model is recommended | `RecommendedModelTest` |
| T-4 | AC-64 | unit | Given the repository and a phone memory, then exactly the item of the model that `recommendedFor` gives has `isRecommended`, and with too little memory no item has it | `HuggingFaceModelRepositoryTest` |
| T-5 | AC-27, AC-64 | UI | Given an item with `isRecommended`, then its card shows "Recommended". Given an item of a model that may be recommended but is not, then the card shows no mark | `ModelCardTest` |
| T-6 | AC-65 | unit | Given models where the third is recommended, then the state holds it first and the others in the order of the list | `AiModelsViewModelTest` |
| T-7 | AC-65 | unit | Given no recommended model, then the state holds the order of the list | `AiModelsViewModelTest` |
| T-8 | AC-1, AC-61, AC-65 | unit | Given `models.json`, then it holds Gemma 4 E2B, Gemma 4 E4B and the smaller models in the order of AC-65, each with the values of `requirements.md` | `ModelCatalogTest` |
| T-9 | AC-63 | unit | Given `models.json`, then Gemma 4 E2B may be recommended, Gemma 4 E4B may not, and every smaller model has 4 or 6 GB | `ModelCatalogTest` |
| T-10 | AC-2, AC-68 | unit | Given a production file that names a model of the list or its file, then the rule fails. Given the code of today, then it passes | `ModelRulesTest` |
| T-11 | AC-67 | UI | Given "AI models" with five cards, then the last card is reached by scrolling and its button can be tapped | `AiModelsScreenTest` |
| T-12 | AC-67 | UI | Given "Choose a model" with five cards, then the last card is reached by scrolling, and the button at the bottom is shown the whole time | `ChooseModelScreenTest` |
| T-13 | AC-67 | UI | Pictures of both screens with five cards, light and dark, and the 157 pictures of today unchanged | `AiModelsScreenScreenshotTest`, `ChooseModelScreenScreenshotTest` |
| T-14 | AC-61 | manual | Given each candidate file on the computer, then its size and its SHA-256 are those of the list | `E/files.txt` |
| T-15 | AC-62 | device | Given each candidate on the emulator with 4 GB, then one run of the benchmark, with its numbers | `E/emulator-4gb/` |
| T-16 | AC-62 | device | The same with 6 GB | `E/emulator-6gb/` |
| T-17 | AC-62, AC-63 | device | Given each candidate that passed with 6 GB, then one run on the vivo, and `check_runs.py` on it | `E/vivo/` |
| T-18 | AC-63 | manual | Given `E/measurement.md`, then each candidate meets one row of the table in "Behavior", and the list says the same | `E/measurement.md`, `L` |
| T-19 | AC-66 | device | Given the emulator with 4 GB and no model, when Download is tapped on the recommended card, then the model becomes ready, is picked, and a run of the test screen names it | `E/download/` |
| T-20 | AC-67 | e2e | `ai-models.yaml` and `choose-model.yaml` pass with the final list | `.maestro/` |
| T-21 | AC-46 | unit | `./gradlew check --rerun-tasks` passes, and no `api.api` and no `settings.gradle.kts` changes, and no module, library or permission is added | all |
| T-22 | AC-2, AC-68 | unit | Given the list with white space between a key and its colon, then the rule still reads every name and file name. Given a list where a name is not read, then the rule fails | `ModelRulesTest` |

AC-68, second half (`docs/motif.md`), is part 6.

## Points of the earlier reports

| Point | From | Where it goes |
|---|---|---|
| Check the other fields of the list: the repository is `owner/name`, the revision is 40 hex characters | security part 1, "For part 3" 3 | `ModelInfo.init` does it since part 3. T-8 reads the real list through it |
| A file with the right name and size is ready without a check (decision 6) | security part 4, "For part 5" 3 | The pushed files of the measurement are checked on the computer first: T-14 |
| The hosts of a download: `huggingface.co`, then `us.aws.cdn.hf.co` | security part 4 | The four candidates answered with a redirect to the same host on 25 December 2026. Step 7 of "Work on a device" reads the hosts of the real download again |
| A hostile file in the real engine | security part 3, "Not checked" | Still open. The candidates come from the same Hugging Face account as the Gemma 4 files, and each is pinned by revision and SHA-256. The security test of this part says what that does and does not prove |
| The five points "For part 6" | security part 5 | Part 6. A small model on the vivo makes none of them easier |

## Decisions to check

1. **The recommended card comes first.** The developer did not ask for this. Without it, a phone with 4 GB opens "Choose a model" with Gemma 4 E2B and Gemma 4 E4B on top, and the model for this phone is below them. It costs one line and two tests. The other way: the order of the list on every phone. The developer chose the first way (answer 5).
2. **The order of the smaller models is by file size.** So Qwen2.5 1.5B (1.60 GB) is before Qwen3 1.7B (0.98 GB), and it gets the mark on a phone where both fit. If the measurement shows that the smaller file writes more valid recipes, the report says so, and the developer can turn the two around.
3. **The candidates are in the list before they are measured** (7b), with 6 GB and no mark. The app can only run a model of the list, and the stack is merged as one.
4. **The memory of a smaller model is 4 or 6 GB, from the emulator.** No smaller size is measured, so no model is offered to a phone with 3 GB.
5. **One run for each candidate and device,** not three as for E4B. The gate is 8 of 10 valid recipes, and the testing budget asks for one measurement.
6. **The speed has a verdict on the vivo only.** A run on the computer's CPU says little about an old phone (decision 21). The report shows the emulator times next to those of Gemma 4 E2B on an emulator with 4 GB: in part 5 its middle recipe took 2.9 seconds there and its slowest 3.3, on the CPU. That is faster than the GPU of the vivo, about 3.9 seconds, so these times say nothing about a weak phone.
7. **The key `recommended` keeps its name in `models.json`** and changes its meaning. A new key would break the format that decision 12 took from the Gallery's list for nothing.
8. **The rule of AC-2 reads the list,** so the next model needs no change of the rule.
9. **The builder measures, and the tester checks the numbers** against the saved files, without a second measurement.
10. **A security test runs at the end of the part.** The part adds files of other makers that run in the engine, and four download addresses.

## Needs approval

- **Downloads to the computer:** the four candidate files from Hugging Face, 3.29 GB in all, into `models/`. One more of 0.35 GB if Qwen3 0.6B writes its thinking.
- **`Motif_No_Model`:** started without a window, with 4 GB and with `-memory 6144`. The debug build installed, the four files pushed, the app data cleared once for step 7, each behind the guard.
- **The vivo:** the debug build installed over the old one, which needs a tap on the phone. Up to four files pushed, 3.29 GB at most, one run each, and the files that leave the list deleted again. The E2B and E4B files there are not touched.
- **One real download through the app** on `Motif_No_Model`: the model that is recommended with 4 GB, 1.6 GB of traffic at most.
- **`emulator-5554`:** a debug build installed over the old one, and for `appearance.yaml` the defaults set by taps and the developer's three picks put back by taps. Nothing is uninstalled or cleared there.
- **Device time:** about 45 minutes in 7c on the emulator and about 15 minutes on the vivo, and about 25 minutes in 7d. The budget is 15 minutes for a pull request.
- **Git:** as in part 5. One branch and one pull request for each of 7a to 7e, with no attribution line. Each is on top of the one before. The requirements, the plan and the changed `parts.md` have their own pull request, `milestone-3/7-plan`, on top of 5f (#116), and 7a is on top of it. The reports of the part get their own pull request on top of 7d, and 7e is on top of the reports.
- **The brief changes in part 6:** `docs/motif.md` says "Gemma 4 on the phone" in section 1. After this part the list also holds models of other makers.
- **Nothing else:** no library, no permission, no module.

## Risks

- **No candidate passes.** A small model may not write valid recipes with a prompt that was tuned for Gemma 4. Then the list stays at two models. The report holds the numbers, and the developer decides about other candidates or a sign-in for Gemma 3 1B.
- **LiteRT-LM 0.21.0 does not load a file.** The model cards ask for 0.18.0 or newer. A file that does not load leaves the list. The library is not updated in this part.
- **An emulator is not a phone.** It has no vendor apps that take memory, and its CPU is the computer's. A model that passes with 4 GB here can still be killed on a real phone with 4 GB. The memory question of AC-11 and the report say so.
- **`-memory 6144` does not give 6 GB.** Step 4 reads `MemTotal`. If it fails, the developer decides between a third emulator and one size only.
- **The vivo is not free.** Then 7c waits at step 10, and nothing is recommended on the word of the emulator alone.
- **The vivo holds a build with another key.** Then the install is refused. Nothing is uninstalled there, because that would delete the model files, and the developer decides.
- **The mark moves on the developer's emulator.** `emulator-5554` has 4 GB, so after 7c its first card is a small model, and Gemma 4 E2B has no mark. The flows are changed for that in 7b and 7d.
- **Hugging Face changes or removes a file.** Each entry is pinned by revision, and the SHA-256 refuses another file. A removed file shows as "Server error" on its card.
- **A pull request grows past 400 lines.** It is cut again and gets a name such as 7d2. 7d is the most likely, because of the pictures' tests.
- **The evidence folder is git-ignored,** and a builder in a worktree loses it with the worktree. Each number goes into the description of its pull request at once, and the files are copied to the main checkout.

## Answers of the developer

Answers 1 to 11 are from 25 December 2026, answers 12 to 14 from 26 December 2026. Answers 1 to 4 came before the plan was written, answers 5 and 6 with the plan.

1. **Which smaller models to measure:** "Open models, no login". Qwen3 0.6B, SmolLM2 360M, Qwen3 1.7B and Qwen2.5 1.5B (decision 19).
2. **The gate:** "Same rules as for E4B" (decision 20).
3. **The test device:** "Emulators, 4 and 6 GB", and one run on the vivo (decision 21).
4. **The "Recommended" mark:** "By phone memory" (decision 22).
5. **The order of the cards:** "Recommended first". The card with the mark comes first, and the other cards keep the order of the list (decision 23).
6. **The plan and "Needs approval":** approved. Right after it the developer wrote: "only approve plan, don't implement yet". So no step after step 1 has started, and no file was downloaded.
7. **SmolLM2 360M,** after the runs on the emulator (25 December 2026): "Remove it". It leaves the list and gets no run on the vivo.
8. **The odd words of Qwen3 0.6B** ("MoorlightRadio", "AfterHugeMusic", "NorwegianLamp", "Sumo Party"), 25 December 2026: "Keep it, not garbled". It stays and gets its run on the vivo.
9. **The order of the smaller models,** 25 December 2026: "Keep: Qwen2.5 1.5B first".
10. **The vivo,** 25 December 2026: "Ready, start now".
11. **The order again, after the runs on the vivo,** 25 December 2026: "Keep Qwen2.5 1.5B first". Qwen3 1.7B is faster on the GPU of the vivo and its download is smaller, but Qwen2.5 1.5B needs fewer repairs and fits the requests better.
12. **Note 1 of the security report** (the rule can lose a model of the list), 26 December 2026: "Fix now in 7e".
13. **Note 2 of the security report** (4 GB for the three models without a try on a real phone with 4 GB), 26 December 2026: "Keep 4 GB".
14. **The odd words on the vivo** ("Sunrise Melod" and "Coffin Play" from Qwen3 1.7B, "DuskLarva" and "Earthful Records" from Qwen3 0.6B), 26 December 2026: "Keep both models".

## Changes to the plan

- **Step 1:** the docs have a pull request of their own, `milestone-3/7-plan`, and are not the first commit of 7a. The developer asked on 25 December 2026 for the plan to be pushed before anything is built.
- **Step 2:** `S/ModelCard.kt` already reads the new name `canBeRecommended` in this step, so that the commit builds. Step 4 changes it to the mark of the item.
- **Step 3:** `CT/FakeModelRepository.kt` also takes its list of models, for T-6 and T-7. `ST/AiModelsViewModelTest.kt` changes in this step, because the fake now sets the mark.
- **Step 4:** `ST/ChooseModelSizesScreenshotTest.kt` also names the recommended item, so that its picture stays the same.
- **Step 6:** `architecture-tests/build.gradle.kts` also names `models.json` as an input of the test task, because the rule reads it now. Without it, Gradle would not run the rules again after a change of the list alone. T-21 is worded for that.
- **Step 7:** `.maestro/ai-models.yaml` did not change. Both Gemma names are in view without a scroll with six cards, because no model has the mark on an emulator with 4 GB until 7c.
- **Step 9:** no "nothink" file was needed. No reply of a Qwen3 model held thinking text, because the app already turns the thinking off.
- **Step 11:** SmolLM2 360M left the list by the decision of the developer (answer 7), although it met the written rows of "Behavior". Every one of its replies copied the example of the prompt.
- **Steps 12 and 13:** the final list has five models and not six, because SmolLM2 360M left it (answer 7). So the fixtures, T-11, T-12, T-13 and the flows use five cards.
- **Step 12:** `ST/ShowChooseModel.kt` did not change, because it already takes any list. Both screens share the state `fiveModels` of `ST/ShowAiModels.kt`. `ST/AiModelsViewModelTest.kt` now uses the new `tinyModel` of `CT/ModelFixtures.kt` in place of its own. The pictures are 412 x 1400 dp, so that all five cards are in view.
- **Step 13:** the flows look for Qwen2.5 1.5B last, with a scroll up. It is the only model whose place against the others depends on the memory of the device.
- **Step 14:** the hosts of the real download were not seen. Neither the log nor `dumpsys dnsresolver` names them, and the plan allows one download only. The transfer stopped getting bytes three times. Each time it ended after its read timeout of 60 seconds, and WorkManager went on from the saved bytes.
- **Step 15:** ticked before its runs, because they must run on the last commit of the part. The builder runs the four commands, and the tester runs every flow.

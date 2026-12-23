# Milestone 0: Gemma speed and quality test

Status: Clarified

## Summary

A bare test screen for the developer. It answers one question before anything is built on Gemma: can this phone make valid recipes fast enough? The screen loads Gemma 4 E2B through LiteRT-LM, asks for 10 recipes for one template, checks each reply, and shows and saves the timings.

It is the go or no-go gate for Milestones 5 and 6. The brief says: at least 8 of 10 recipes are valid, with one retry allowed, and each takes under 15 seconds. If not, stop and report the numbers. The saved file is compared again later, when the model or the prompt changes (brief section 12).

## Flow

Main path:

1. Once, the developer copies the model file to the phone with `adb`.
2. The developer opens the app and taps "Model benchmark" on Feed. Only debug builds show this entry.
3. The screen shows whether the model file was found, with its name and size.
4. The developer taps Run. The screen shows the engine loading, then the load time and the backend in use (GPU or CPU).
5. The 10 requests run one at a time. Each row appears when its recipe is finished: time, valid or invalid, whether the retry was used, and how many values had to be repaired.
6. At the end, a summary shows the valid count, the slowest and the median time, and PASS or FAIL against the gate.
7. The result is saved to a file. The screen shows its path, so the developer can pull it with `adb`.

Other paths:

- **Model file missing:** the screen shows the expected path and the `adb` command. Run is off.
- **GPU fails to start:** the app tries the CPU, and the screen says which backend ran and why.
- **Engine can't start at all** (bad file, out of memory): the screen shows the reason. Nothing is saved.
- **Invalid reply:** the app asks once more and includes the specific error. If it is still invalid, the row counts as invalid.
- **Cancel:** the run stops, the rows so far stay on screen marked as cancelled, and nothing is saved.
- **App goes to the background:** the run is cancelled and the engine is closed.

## Acceptance criteria

- **AC-1** Given the model file is not at the expected path, when the screen opens, then it shows that path and the `adb push` command, and Run is disabled.
- **AC-2** Given the model file is present, when the developer taps Run, then the engine loads off the main thread, a progress indicator keeps moving, and afterwards the load time and the backend are shown.
- **AC-3** Given the GPU backend fails to start, when Run is tapped, then the app starts the CPU backend, the run continues, and the screen shows that the CPU was used and the GPU error.
- **AC-4** Given the engine is loaded, when the run proceeds, then exactly 10 fixed requests for the template `music_card_03` are sent one at a time, each in a new conversation, and each row appears as soon as its request is finished.
- **AC-5** Given a finished request, then its row shows the request number, the total time in seconds, valid or invalid, whether the retry was used, the number of repaired values, and the error text if it is invalid.
- **AC-6** Given a reply can't be parsed or names another template, then the app sends one retry that includes the specific error. A recipe that is valid after the retry counts as valid with retry, and the row's time covers both attempts.
- **AC-7** Given a reply wrapped in code fences or followed by extra text, then the first complete JSON object is used. Values are repaired as in brief 7.6: numbers are clamped, bad colors and options fall back to the template's defaults, unknown tokens and slots are dropped, slot text is trimmed and cut, and unreadable text color is fixed.
- **AC-8** Given all 10 requests are finished, then the summary shows the valid count, the count that needed a retry, the slowest and the median time, and PASS only when at least 8 are valid and every request, including its retry, took under 15 seconds.
- **AC-9** Given a finished run, then a JSON file with a time-stamped name is saved in the app's external files folder under `benchmarks/`. It holds the date, phone model, Android version, model file name and size, backend, engine settings, engine load time, every row and the summary. The screen shows the path.
- **AC-10** Given a run in progress, when the developer taps Cancel, goes back, or the app goes to the background, then the run stops, the engine is closed, finished rows stay on screen marked as cancelled, and no file is saved.
- **AC-11** Given the engine fails on both backends, then the screen shows a readable reason and the app doesn't crash.
- **AC-12** Given the "Multi-token prediction" switch is on before Run, then the engine starts with speculative decoding, and the saved file records the switch.
- **AC-13** Given a finished or cancelled run, when the developer taps Run again, then a new run starts with a newly loaded engine. Only one engine exists at a time.
- **AC-14** Given the built app, then its merged manifest has no `INTERNET` permission.
- **AC-15** Given a release build, then Feed shows no "Model benchmark" entry.
- **AC-16** Given a finished request and the library reports its numbers, then the saved row also holds the output token count, tokens a second and the time to first token. When the library can't report them, these fields are empty and the run goes on.
- **AC-17** Given the "JSON format" switch is on before Run, then every request is sent with a JSON schema of the recipe, and the saved file records the switch. The switch is off by default.

## Constraints

- The app stays offline. Milestone 0 adds no network use.
- The model file is not in the APK and not in git.
- One engine and one request at a time. Loading and inference run off the main thread.
- Engine settings from brief 7.2: about 512 output tokens, thinking off, temperature 1.0, topK 64, topP 0.95.
- LiteRT-LM is pinned to an exact version.
- The measured code (prompt, parser, validation) must be the code later milestones use. Otherwise the saved numbers can't be compared later.
- The architecture rules in `.claude/rules/` apply.

## Feasibility

**Feasible.** A phone is attached and the model file is downloaded. The file still has to be pushed to the phone.

Rows that name "the library file" were checked on 21 December 2026 by reading the published `litertlm-android-0.21.0.aar`, not the docs page.

| Need | What we found | Result |
|---|---|---|
| LiteRT-LM library | `com.google.ai.edge.litertlm:litertlm-android:0.21.0` is on Google Maven. Its POM depends on Kotlin 2.4.0 and coroutines 1.11.0. The project uses 2.4.21 and 1.11.0. | OK |
| Load a model and get text | The official Android page shows `Engine`, `EngineConfig(modelPath, backend, cacheDir)`, `initialize()`, `createConversation(ConversationConfig)`, and a blocking `sendMessage` that returns a `Message` with `text`. | OK |
| Output cap, thinking off, sampler | `maxOutputToken`, `ThinkingConfig` with a budget of 0, and `SamplerConfig(topK, topP, temperature)` are on the page. A seed is not on the page, but the library file has one as the fourth value of `SamplerConfig`. | OK |
| JSON-only replies | The page shows no JSON mode. The library file has `ResponseFormat.json(schema)` as a value of `sendMessage`, and the flag `ExperimentalFlags.enableConversationConstrainedDecoding`. Neither is documented. Until it is measured on the phone, valid JSON depends on the prompt, the parser and the retry. | Risk |
| Timing numbers | The gate uses wall-clock time, which the app measures itself. The page shows no benchmark API. The library file has `Conversation.getBenchmarkInfo()` (tokens a second, time to first token, token counts) behind `ExperimentalFlags.enableBenchmark`, not documented. | OK |
| Speculative decoding | `ExperimentalFlags.enableSpeculativeDecoding` exists and is set before the engine starts. The library file also has `SpeculativeDecodingConfig` on `EngineConfig`. Model files downloaded before 5 May 2026 don't support it. Ours was downloaded on 21 December 2026. | OK |
| GPU, with CPU fallback | The GPU needs two `uses-native-library` manifest lines. The page does not describe a fallback, so the app catches the start error and tries the CPU. | Risk |
| Library's minimum SDK and ABIs | The library file declares minimum SDK 24 and no permission. It has native code for `arm64-v8a` and `x86_64`. | OK |
| Model file | Hugging Face `litert-community/gemma-4-E2B-it-litert-lm`, Apache 2.0. `gemma-4-E2B-it.litertlm` is listed as 2.48 GB (the model card says 2583 MB). The repo also has a `-gpu` file (2.39 GB) and chip-specific files (Tensor G5 and G6, Qualcomm QCS8275). No login is needed: the file was downloaded on 21 December 2026 into the git-ignored `models/` folder (2,481,831,936 bytes). | OK |
| Speed | Published for a Galaxy S26 Ultra: 52.1 tokens a second on GPU and 46.9 on CPU, first token after 0.3 s and 1.8 s, memory 676 MB and 1733 MB. A recipe is short, so a flagship should need a few seconds. No numbers are published for the attached phone. | Risk: this phone's speed is unknown |
| Where the app reads the model | The app's external files folder needs no permission. Whether `adb push` can write there on this phone is not checked. `/data/local/tmp/` is the fallback. | Not checked |
| A phone | A vivo V2352A is attached: Snapdragon 8s Gen 3 (SM8635), 12 GB memory, Android 16, `arm64-v8a`, 118 GB free. The app is already installed on it. | OK |
| Existing code | New screen and modules only. Feed gets one debug-only entry. No stored data changes. | OK |

## Tech choices

| Decision | Options | Recommended | Why |
|---|---|---|---|
| Inference library | LiteRT-LM 0.21.0 | LiteRT-LM 0.21.0 | Named in the brief. **New library** |
| Parsing the reply | kotlinx-serialization-json, Gson (arrives with LiteRT-LM), `org.json` | kotlinx-serialization-json 1.13.0 | The project already uses kotlinx-serialization, and it runs in plain unit tests. **New artifact** |
| Where the code lives | A throwaway spike, or the final modules with only what one template needs | Final modules | The test is run again in later milestones, and the numbers only compare if the code is the same |
| The one template | `music_card_03` from brief 6.4, or `sampler_01` | `music_card_03` | The brief gives its full manifest. `sampler_01` is designed in Milestone 1 |
| The 10 requests | Random, or a fixed list of theme, style and tone | Fixed list | Two saved files can be compared |
| Result file | JSON or CSV | JSON | Rows and summary are nested, and the parser is already there |
| `@Inject` in pure Kotlin domain modules | `javax.inject:javax.inject:1` | `javax.inject:javax.inject:1` | `conventions.md` already says domain modules use `javax.inject`. Hilt brings it only into Android modules. **New artifact** |

## Out of scope

- Drawing a recipe. Milestone 1 builds the renderer.
- Loading `tokens.json`, `presets.json` and manifests from assets. Milestone 0 has one template written in code.
- Downloading the model inside the app (Milestone 5).
- The generation queue, the feed and the nightly job (Milestone 6).
- The duplicate check against the last 30 designs, which needs the database (Milestone 3).
- Gemma 4 E4B, the NPU backend and image input.

## Assumptions

- A recipe is valid when it parses and names the right template. Repairs don't make it invalid, but they are counted and shown.
- The token ranges in the prompt are the shared ranges of brief 6.2. Presets narrow them from Milestone 4 on.
- The test screen stays in debug builds after Milestone 0, so the test can be run again later.
- The screen stays on during a run, and rotating the phone doesn't stop it.
- The generic file `gemma-4-E2B-it.litertlm` is used. The repo has no file for this phone's chip (SM8635).

## Open questions

None.

## Decisions

All were decided by the developer on 21 December 2026.

1. **Phone:** the developer first named a Google Pixel, then attached a vivo V2352A and said it can be used. The run happens on the vivo. A run on a Pixel can follow later and be compared through the saved files.
2. **Model file:** Claude downloads `gemma-4-E2B-it.litertlm` (2.48 GB) from Hugging Face into the git-ignored `models/` folder. If Hugging Face asks for a login, the developer downloads it.
3. **15-second limit:** it covers one recipe including its retry.
4. **No phone connected:** build and test everything that runs on the computer now. The phone was attached right after the plan was approved, so the run on the phone is part of this build.
5. **Shape of the code:** a use case class `GenerateRecipe` in domain and a small `ModelEngine` interface, instead of the `DesignGenerator` interface of brief 7.1. The prompt builder and the JSON parser live in `domain/generation`.
6. **Extras:** both are built. Token speed numbers in the saved file (AC-16) and the "JSON format" switch (AC-17). They use parts of the library that its docs page doesn't describe.
7. **New dependencies:** LiteRT-LM 0.21.0, `kotlinx-serialization-json` 1.13.0 and `javax.inject` 1 are approved.

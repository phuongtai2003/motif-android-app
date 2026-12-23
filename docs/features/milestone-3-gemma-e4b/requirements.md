# Gemma 4 E4B as the local model

Status: Clarified

Written on 23 December 2026, while Milestone 2 is being built. Nothing is built yet.

## Summary

Motif's local model changes from Gemma 4 E2B to the larger Gemma 4 E4B, for the developer, who asked for it. The expected gain is better names, texts and colors. The cost is a file that is 1.0 GB larger and replies that take about 2.5 times as long.

The app has one model at a time. E4B replaces E2B only when it passes the same speed and validity gate on the vivo V2352A that E2B passed in Milestone 0, and when the developer finds its recipes better. Otherwise E2B stays.

**Where it goes:** the change is small enough for Milestone 3, as its first pull request and separate from the database work. No screen of Milestone 3 or 4 calls the model. Milestone 5 is the first one that does, and it builds the download, so the model must be settled before then.

## Flow

1. The developer copies `gemma-4-E4B-it.litertlm` to the phone with `adb`, as with E2B.
2. The developer opens "Model benchmark" in a debug build. The screen shows the E4B file with its size.
3. The benchmark runs three times with the default settings, and once with "Multi-token prediction" on.
4. The recipes of E2B and E4B are put side by side, without the model names. The developer picks the better one of each pair.
5. E4B passes: the change is merged, and the brief gets the new numbers.

Other paths:

- **Model file missing:** the screen shows the E4B path and the `adb push` command, and Run is off.
- **Too slow, invalid, crashing or not better:** the pull request is closed, E2B stays, and the brief records the numbers and the reason.

## Acceptance criteria

- **AC-1** Given the E4B file is in the app's `models/` folder, when the test screen opens, then it shows "Model file: gemma-4-E4B-it.litertlm (3.49 GB)" and Run is enabled.
- **AC-2** Given only the E2B file is on the phone, when the test screen opens, then it shows the expected E4B path and the `adb push` command with the E4B name, and Run is disabled.
- **AC-3** Given the vivo V2352A and the default settings, when the benchmark runs three times, then every run uses the GPU, has at least 8 of 10 valid recipes, and every recipe takes under 15 seconds, including its retry.
- **AC-4** Given one more run with "Multi-token prediction" on, then the test report compares its median with the three default runs. The switch becomes the default only when it is at least 20% faster and that run also passes the gate.
- **AC-5** Given the saved replies of the three default runs, then every color is written as `#RRGGBB`, no word is garbled, and no run has more than 2 repairs (E2B had 2 in 10 recipes).
- **AC-6** Given the 10 benchmark requests, when the developer compares the E2B and the E4B recipe of each without knowing which is which, then E4B is picked in at least 6 of 10.
- **AC-7** Given a run on the phone, then Android does not kill the app, the memory during the run is in the test report, and the app is back under 400 MB within 30 seconds after the run.
- **AC-8** Given a load on the phone, then the test report has the load time, the longest time the screen stood still, and the size of the app's cache folder.
- **AC-9** Given AC-3 or AC-6 fails after the one round of changes that the plan allows, then E2B stays the model on `main`, and `docs/motif.md` records the numbers and the reason.
- **AC-10** Given E4B is merged, then `docs/motif.md` and `docs/project-overview.md` name E4B with its file size, speed and memory, and E2B appears only as history or comparison.

## Constraints

- The app stays offline, and the model file is not in the APK or in git.
- The prompt, the parser, the validation and the 10 benchmark requests don't change. Otherwise the E4B numbers can't be compared with the saved E2B runs.
- LiteRT-LM stays at 0.21.0, which is still the newest version on Google Maven.
- The change waits for pull request 2c of Milestone 2, which rebuilds the test screen and its pictures.

## Feasibility

**Feasible if** E4B passes the gate on the vivo. The code change is small. The speed on this phone is only an estimate, and the phone is not connected now.

Checked on 23 December 2026.

| Need | What we found | Result |
|---|---|---|
| The model as a LiteRT-LM file | `litert-community/gemma-4-E4B-it-litert-lm` on Hugging Face, Apache 2.0, not gated. `gemma-4-E4B-it.litertlm` is 3,486,040,064 bytes, SHA-256 `5fe10535721076d52470ace26f54952b1648fbbaf5e56f707e5432a74dc5bd1d`, at revision `b36a48015f01c40eb6f973fc4dd3b7e67d1f734e` of 17 December 2026. The model card and the brief still give the size of an older file, about 3.65 GB. | OK |
| The same API | The official Android guide uses the same `Engine` calls for every model. In the app only `MODEL_FILE_NAME` in `LiteRtModelEngine.kt` picks the file. | OK |
| Speed | Google's numbers for a Galaxy S26 Ultra on GPU: E4B 22.1 tokens a second, E2B 52.1. The vivo writes 21.5 a second with E2B. The same ratio gives about 9 tokens a second, so about 9 seconds for a recipe of 75 tokens, against 3.7 seconds today, and about 11 seconds on a warm phone. | Risk: passes the 15 seconds only without a retry. E2B needed no retry in 50 recipes with this prompt |
| Multi-token prediction | Google reports E4B 1.7 times faster with it on GPU for free-form text. For E2B Google reports 1.3 times, but the vivo showed no gain in Milestone 0. | Not checked on the vivo |
| Memory | Google's own Gallery app asks for 12 GB of phone memory for E4B and 8 GB for E2B. The vivo has 12 GB, so it is exactly at the limit. On CPU, E4B needs about 3.3 GB on Google's test phone. | Risk |
| CPU fallback | Google reports 17.7 tokens a second on CPU for the S26 Ultra, with 5.3 seconds to the first token. On the vivo it would probably miss the gate. The app would still work, slowly. | Risk |
| Correct text on this kind of GPU | Open reports say that E4B drops or repeats digits on Adreno GPUs with long prompts: LiteRT-LM issues 3012, 4001 and 4749. Issue 3012 found short prompts clean, and ours is short. Hex colors are digits, so AC-5 checks them. | Risk |
| Loading | Issue 4996 (open) reports that loading E4B on a Galaxy S25 takes about 9 seconds and freezes the whole screen for about 2 of them. E2B loads in 4.2 to 5.2 seconds on the vivo. | Risk, measured by AC-8 |
| Emulator | The `Pixel_10_Pro_XL` emulator has 4 GB of memory and no GPU for the model. E4B can't be measured there. | Blocked, so the phone is needed |
| Existing data | No stored design depends on the model. The saved benchmark files name their model, so old and new runs can't be mixed up. | OK |

What the slower model means for later milestones, with the estimate of 9 seconds:

| Later part | E2B | E4B, estimated |
|---|---|---|
| Create, one design (Milestone 5) | about 4 s | about 9 s, or 19 s with a retry |
| Model download (Milestone 5) | 2.48 GB | 3.49 GB |
| Load more, 20 designs (Milestone 6) | about 75 s | about 3 min |
| Nightly job, 20 designs in at most 9 min (Milestone 6) | fits | fits, also when every design needs a retry (about 6 min) |

## Tech choices

| Decision | Options | Recommended | Why |
|---|---|---|---|
| One model or two | Replace E2B, or let the user pick | Replace | A picker needs a second download, a setting and twice the tests. `ModelEngine` already makes a later change cheap |
| Which file | `gemma-4-E4B-it.litertlm`, or `gemma-4-E4B-it-gpu.litertlm` (3.36 GB) | The first | The model card describes the `-gpu` file as the one made for the Web, and the app also needs a CPU fallback |
| When | Milestone 3, a milestone of its own, or Milestone 5 | Milestone 3, first pull request | One small pull request. The result is known before Milestone 5 builds the download and its prompt for 3 templates |
| Gate | The gate of Milestone 0, or a softer one | The same | The brief's limit is still what the user would wait for in Create |

No new library.

## Out of scope

- The model download inside the app, and its file check (Milestone 5).
- A model picker, or E2B as a fallback on phones with less memory.
- Any change to the prompt, the reply format or the templates.
- The NPU, image input, and the larger Gemma 4 models.
- Android's built-in Gemini Nano, which Google recommends for production apps on supported phones.

## Assumptions

- "Better" means better names, texts and colors in the recipes. The developer did not give a reason for the change.
- The vivo V2352A stays the test phone.
- The limits in AC-4 (20%), AC-5 (2 repairs), AC-6 (6 of 10) and AC-7 (400 MB, 30 seconds) were proposed in the plan and approved with it.

## Open questions

None.

## Decisions

1. The local model becomes Gemma 4 E4B (developer, 23 December 2026).
2. It is planned now and built later: in the next milestone, or inside Milestone 3 if it is small (developer, 23 December 2026).
3. The plan is approved, with its decisions: the first pull request of Milestone 3, the gate of Milestone 0, the blind comparison, and E4B in place of E2B (developer, 23 December 2026).
